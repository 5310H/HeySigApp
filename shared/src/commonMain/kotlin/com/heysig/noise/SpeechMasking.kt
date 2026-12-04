package com.heysig.noise

import kotlin.math.*

enum class MaskingSeverity(val label: String) {
    QUIET("Quiet"), CLEAR("Speech stands out"), MODERATE("Speech partly masked"), HEAVY("Speech heavily masked"), UNKNOWN("Not sure yet")
}
data class MaskingEvidence(val severity: MaskingSeverity=MaskingSeverity.UNKNOWN,
    val soundType: SoundType=SoundType.UNKNOWN, val score: Double=0.0, val reason: String="Uncertain sound; keep current program",
    /** Not a program decision: a separate neural absence-of-speech check must agree. */
    val quietCandidate:Boolean=false,
    val scene:AutomaticScene?=null,
    val soundContext:AutomaticSoundContext?=null)

/** No calibration, enrollment, transcript or wearer learning. Fixed, development-trained weights. */
class SpeechMaskingHead private constructor(private val bias: DoubleArray,private val weights: List<DoubleArray>) {
    val featureCount: Int get() = weights.first().size
    fun classify(pcm: ShortArray, pooled: DoubleArray?, frames: List<Map<String,Double>>): MaskingEvidence {
        if(pcm.size!=48000) return MaskingEvidence(reason="Masking requires a complete three-second capture")
        val measurement=NoiseAccumulator(16000,3).apply { add(pcm,pcm.size) }.measurement()
        val acoustic=MaskingSignal.features(pcm)
        val features=if(featureCount==2058) acoustic+NoiseCancellationSignal.features(pcm) else acoustic
        return classifyFeatures(pooled,features,frames,measurement,QuietRoomSignal.lowFrequencyFraction(pcm))
    }
    /** Identical scalar boundary for native capture and reproducible developer-corpus reporting. */
    fun classifyFeatures(pooled:DoubleArray?,speechFeatures:DoubleArray,frames:List<Map<String,Double>>,measurement:NoiseMeasurement,
        quietLowFrequencyFraction:Double?=null):MaskingEvidence {
        fun hold(why:String)=MaskingEvidence(reason=why)
        if(measurement.sampleRate!=16000 || measurement.sampleCount!=48000L ||
            !measurement.rmsDbfs.isFinite() || measurement.rmsDbfs !in -120.0..0.0 ||
            !measurement.peakDbfs.isFinite() || measurement.peakDbfs !in measurement.rmsDbfs..0.0 ||
            speechFeatures.size!=featureCount-2048 || speechFeatures.any { !it.isFinite() || it !in 0.0..1.0 } ||
            pooled?.size!=2048 || pooled.any { !it.isFinite() || it !in 0.0..1.0 } ||
            pooled.sumOf { it*it } !in .99..1.01 || frames.size !in 3..32 || frames.any { f ->
                !f.keys.containsAll(EnvironmentClassifier.requiredLabels) || f.values.any { !it.isFinite() || it !in 0.0..1.0 }
            }) return hold("Incomplete or invalid masking evidence")
        if(measurement.flags.isNotEmpty()) return hold("Interrupted, clipped or isolated sound; keep current program")
        fun event(vararg labels:String)=frames.map { f -> labels.maxOf { f.getValue(it) } }.average()
        val speech=event("Speech","Conversation","Narration, monologue")
        val babble=event("Hubbub, speech noise, speech babble","Crowd","Chatter")
        val type=SoundTypeClassifier.classify(frames)
        val isolated=measurement.peakDbfs-measurement.rmsDbfs>24
        if(!isolated && event("Music")<.15 && measurement.rmsDbfs<=-65 && event("Silence")>=.6 && max(speech,babble)<.15)
            return MaskingEvidence(MaskingSeverity.QUIET,type,reason="Quiet evidence; requires repeated checks")
        // Quiet room tone need not be near digital zero or have a high Silence
        // score after bounded model-input gain. This remains UNKNOWN until the
        // neural speech/residual observer independently supplies low activity.
        if(QuietRoomReturn.candidate(measurement,frames,speechFeatures.take(4).toDoubleArray(),quietLowFrequencyFraction)) return MaskingEvidence(soundType=type,
            reason="Low-level room sound; verifying absence of speech",quietCandidate=true)
        if(isolated) return hold("Interrupted, clipped or isolated sound; keep current program")
        if(event("Music")>=.15) return hold("Music or mixed media; keep current program")
        if(max(speech,babble)<.15) return hold("No reliable speech evidence; keep current program")
        val x=DoubleArray(featureCount) { if(it<2048) pooled[it]*20 else 0.0 }
        speechFeatures.copyInto(x,2048)
        val logits=DoubleArray(3) { c -> bias[c]+x.indices.sumOf { weights[c][it]*x[it] } }
        val peak=logits.max();val scores=logits.map { exp(it-peak) };val total=scores.sum()
        val ordered=scores.indices.sortedByDescending { scores[it] };val top=scores[ordered[0]]/total
        if(top<.65 || top-scores[ordered[1]]/total<.15) return hold("Masking estimates disagree; keep current program")
        return MaskingEvidence(listOf(MaskingSeverity.CLEAR,MaskingSeverity.MODERATE,MaskingSeverity.HEAVY)[ordered[0]],type,top,
            if(featureCount==2058) "Speech and noise-suppression estimate; not measured intelligibility or target-speaker identity" else "Experimental masking estimate, not measured intelligibility or target-speaker identity")
    }
    companion object {
        fun decode(text:String): SpeechMaskingHead {
            require(text.length in 20..300000)
            val lines=text.trimEnd('\n').split('\n');require(lines.size==6)
            val count=when(lines[0]) { "HSGMASK1" -> 2052; "HSGMASK2" -> 2058; else -> error("Unknown masking head") }
            require(lines[1]==count.toString())
            fun row(line:String,size:Int)=line.split(',').map { it.toDouble().also { n -> require(n.isFinite() && abs(n)<10000) } }.toDoubleArray().also { require(it.size==size) }
            return SpeechMaskingHead(row(lines[2],3),(3..5).map { row(lines[it],count) })
        }
    }
}

/** Noise suppression is corroboration, not a replacement for original speech evidence.
 * These heads share the encoder and are not statistically independent detectors.
 */
class CancellationAwareMaskingHead(private val original:SpeechMaskingHead,private val cancellation:SpeechMaskingHead) {
    init { require(original.featureCount==2052 && cancellation.featureCount==2058) }
    val featureCount:Int get()=2058
    fun classify(pcm:ShortArray,pooled:DoubleArray?,frames:List<Map<String,Double>>):MaskingEvidence {
        if(pcm.size!=48000) return MaskingEvidence(reason="Masking requires a complete three-second capture")
        val measurement=NoiseAccumulator(16000,3).apply { add(pcm,pcm.size) }.measurement()
        return classifyFeatures(pooled,MaskingSignal.features(pcm)+NoiseCancellationSignal.features(pcm),frames,measurement)
    }
    fun classifyFeatures(pooled:DoubleArray?,features:DoubleArray,frames:List<Map<String,Double>>,measurement:NoiseMeasurement):MaskingEvidence {
        if(features.size!=10) return MaskingEvidence(reason="Incomplete noise-suppression evidence")
        return agreeCancellationEvidence(original.classifyFeatures(pooled,features.copyOfRange(0,4),frames,measurement),
            cancellation.classifyFeatures(pooled,features,frames,measurement))
    }
}

fun agreeCancellationEvidence(original:MaskingEvidence,cancellation:MaskingEvidence):MaskingEvidence {
    if(original.severity==MaskingSeverity.UNKNOWN) return original
    if(original.severity!=cancellation.severity || original.soundType!=cancellation.soundType ||
        listOf(original.score,cancellation.score).any { !it.isFinite() || it !in 0.0..1.0 } ||
        (original.severity!=MaskingSeverity.QUIET && min(original.score,cancellation.score)<.65))
        return MaskingEvidence(soundType=original.soundType,reason="Speech and noise-reduction estimates disagree; keep current program")
    return original.copy(score=min(original.score,cancellation.score),reason=if(original.severity==MaskingSeverity.QUIET)
        original.reason else "Speech and noise-reduction estimates agree; requires repeated fresh checks")
}

/** Speech envelope modulation and pitch periodicity; scalars only, no saved waveform. */
object MaskingSignal {
    fun features(pcm:ShortArray):DoubleArray {
        require(pcm.size==48000)
        val x=DoubleArray(pcm.size) { pcm[it]/32768.0 }
        try {
            val energies=DoubleArray(150) { f -> (0 until 320).sumOf { val v=x[f*320+it];v*v }/320 }
            val sorted=energies.sorted();val depth=(10*log10(max(sorted[(149*.9).toInt()],1e-12)/max(sorted[(149*.1).toInt()],1e-12))/60).coerceIn(0.0,1.0)
            val envelope=energies.map { sqrt(it) };val mean=envelope.average();val centered=envelope.map { it-mean }
            val total=centered.sumOf { it*it }*150/2
            var power=0.0
            for(f in 4..16) { var real=0.0;var imag=0.0
                for(i in centered.indices) { val angle=2*PI*f*i/50;real+=centered[i]*cos(angle);imag-=centered[i]*sin(angle) }
                power+=real*real+imag*imag
            }
            var periodicity=0.0;var count=0
            for(start in 0..pcm.size-640 step 1600) {
                val average=(0 until 640).sumOf { x[start+it] }/640;var best=0.0
                for(lag in 64..320 step 8) { var dot=0.0;var a=0.0;var b=0.0
                    for(i in 0 until 640-lag) { val left=x[start+i]-average;val right=x[start+i+lag]-average;dot+=left*right;a+=left*left;b+=right*right }
                    val denominator=sqrt(a*b);if(denominator>1e-10) best=max(best,dot/denominator)
                }
                periodicity+=best;count++
            }
            val crossings=(1 until x.size).count { (x[it]>0)!=(x[it-1]>0) }.toDouble()/(x.size-1)
            return doubleArrayOf(depth,(power/max(1e-12,total)).coerceAtMost(1.0),periodicity/count,crossings)
        } finally { x.fill(0.0) }
    }
}

/** Legacy TV fields remain readable so saved choices survive upgrades; Automatic uses noise roles only. */
data class MaskingChoices(val everyday:Int?,val noisy:Int?,val veryNoisy:Int?,
    val television:Int?=null,val watchingTv:Boolean=false) {
    init {
        require(listOf(everyday,noisy,veryNoisy,television).all { it==null || it in 1..6 })
        require(!watchingTv || television!=null) { "Choose your TV program before using Watching TV" }
    }
    fun target(severity:MaskingSeverity)=when(severity) {
        MaskingSeverity.QUIET -> everyday
        MaskingSeverity.CLEAR -> everyday
        MaskingSeverity.MODERATE -> noisy
        MaskingSeverity.HEAVY -> veryNoisy
        MaskingSeverity.UNKNOWN -> null
    }
    fun target(evidence:MaskingEvidence):Int?=when(evidence.scene) {
        null -> target(evidence.severity)
        AutomaticScene.VERY_NOISY -> veryNoisy
        AutomaticScene.NOISY -> noisy
        // Legacy evidence and saved corrections must never route Automatic to TV.
        AutomaticScene.TV -> target(evidence.severity)
        AutomaticScene.NORMAL -> everyday
        AutomaticScene.UNKNOWN -> null
    }
}
data class MaskingState(val severity:MaskingSeverity?=null,val count:Int=0,val lastCapture:Long?=null,
    val lastSuccess:Long?=null,val pending:Int?=null,val token:Long=0,val halted:Boolean=false,val candidateTarget:Int?=null)
data class MaskingDecision(val state:MaskingState,val proposed:Int?=null,val reason:String)

/** Pure preview/live policy. Completion/dispatch is owned by the existing validated executor. */
fun observeMasking(previous:MaskingState,evidence:MaskingEvidence,capturedAt:Long,deliveredAt:Long,
                   settings:NoiseSettings,choices:MaskingChoices,safety:NoiseSafety,lastRequested:Int?):MaskingDecision {
    fun hold(why:String)=MaskingDecision(previous.copy(severity=null,count=0,lastCapture=null,candidateTarget=null),reason=why)
    safety.blocked()?.let { return hold(it) }
    if(lastRequested==null) return hold("Choose a daytime program first")
    if(lastRequested==settings.sleepProgram || lastRequested in safety.protectedPrograms) return hold("Therapy has priority")
    if(previous.halted || previous.pending!=null) return hold("Previous command unresolved; restart explicitly")
    if(evidence.scene?.matches(evidence.severity)==false) return hold("Contradictory TV/noise evidence")
    if(!evidence.score.isFinite() || evidence.score !in 0.0..1.0 ||
        (evidence.severity !in listOf(MaskingSeverity.UNKNOWN,MaskingSeverity.QUIET) && evidence.score<.65)) return hold("Invalid or weak masking evidence")
    if(!isFreshNoiseSample(capturedAt,deliveredAt,settings.freshnessSeconds) || previous.lastCapture?.let { capturedAt<=it }==true) return hold("Delayed or repeated sample; checking again")
    val requestedTarget=choices.target(evidence) ?: return hold(if(evidence.severity==MaskingSeverity.UNKNOWN) evidence.reason else "No program chosen for this situation; keeping current program")
    if(requestedTarget==settings.sleepProgram || requestedTarget in safety.protectedPrograms) return hold("Therapy stays under manual control")
    val noisyStep=evidence.severity==MaskingSeverity.HEAVY &&
        requestedTarget==choices.veryNoisy &&
        choices.noisy!=null && choices.noisy!=choices.everyday &&
        choices.noisy!=choices.veryNoisy &&
        lastRequested!=choices.noisy && lastRequested!=choices.veryNoisy
    val target=if(noisyStep) choices.noisy else requestedTarget
    if(target==settings.sleepProgram || target in safety.protectedPrograms) return hold("Therapy stays under manual control")
    // A confirmed clear return is a safety-improving downshift, so do not make
    // the user wait through the upward-change cooldown. It still needs two
    // consecutive fresh clear/quiet captures below.
    val universalReturn=target==choices.everyday && evidence.severity in listOf(MaskingSeverity.QUIET,MaskingSeverity.CLEAR)
    if(previous.lastSuccess?.let { deliveredAt<it }==true)
        return hold("Delayed sound check; checking again")
    if(!universalReturn && previous.lastSuccess?.let { deliveredAt-it<settings.cooldownSeconds*1000L }==true)
        return hold("Waiting for your cooldown; confirmations cleared")
    val fresh=previous.lastCapture?.let { capturedAt-it<=settings.freshnessSeconds*1000L }==true
    // Quiet and clear speech can agree on Universal without identical labels.
    // Never merge confirmations across different targets (including TV).
    // Heavy evidence has generated false Very Noisy proposals in offline
    // crowd controls. Require five repeated fresh captures before that route;
    // keep the user's ordinary confirmation setting for Noisy and other routes.
    val needed=when {
        universalReturn -> 2
        target==choices.veryNoisy -> maxOf(5,settings.confirmations)
        else -> maxOf(2,settings.confirmations)
    }
    val sameTarget=if(previous.candidateTarget!=null) previous.candidateTarget==target else previous.severity?.let { choices.target(it)==target }==true
    val count=if(fresh && sameTarget) minOf(needed,previous.count+1) else 1
    val next=previous.copy(severity=evidence.severity,count=count,lastCapture=capturedAt,candidateTarget=target)
    if(count<needed) return MaskingDecision(next,reason=if(noisyStep)
        "Confirming Noisy before Very Noisy: $count of $needed" else "Checking again: $count of $needed")
    if(target==lastRequested) return MaskingDecision(next,reason="Current program already matches")
    require(previous.token<Long.MAX_VALUE)
    return MaskingDecision(next.copy(pending=target,token=previous.token+1),target,
        if(noisyStep) "Confirmed Noisy step before Very Noisy" else "Confirmed proposal")
}
fun completeMasking(previous:MaskingState,token:Long,success:Boolean,now:Long):MaskingState {
    require(now>=0)
    if(previous.pending==null || previous.token!=token) return previous
    if(previous.lastCapture?.let { now<it }==true) return previous.copy(pending=null,halted=true)
    return MaskingState(lastSuccess=if(success) now else previous.lastSuccess,token=token,halted=!success)
}
/** Evidence record, not an enable lock. Owner explicitly requested live operation before acceptance. */
object SpeechMaskingValidation {
    const val DETECTOR_ACCEPTED=false
    const val PHYSICAL_ACCEPTED=false
    fun qualified()=DETECTOR_ACCEPTED && PHYSICAL_ACCEPTED
}
