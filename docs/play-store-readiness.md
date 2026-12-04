# Google Play readiness — audited October 16, 2026

December 3: phone/watch speech selects an English TTS voice only when its
installed provider clearly tags it as male; otherwise it retains the device
voice. Watch prompts use reduced utterance volume without changing system media
volume. Spoken timed Therapy requests go through the existing phone review and
confirmation path. The ordinary watch connection remains foreground/unlocked;
saved selection and read-only readiness recovery do not queue or replay actions.
Recheck provider/network disclosures and physical watch usability before release.
No Play submission or approval is claimed.

November 16: combined ten-second TV/noise analysis and explicitly reviewed, bounded sound-summary memory change microphone duty and retained data. See the [service amendment](speech-automatic-background-design-2026-11-09.md) and [actual validation record](acceptance/combined-automatic-2026-11-16.md). Recheck foreground-service declarations, privacy/Data safety, data export/deletion and real battery/physical results before release. No target SDK, aid transport or signing identity change. This development update does not prepare a Play submission.


November 15: Automatic TV context no longer overrides Noisy/Very Noisy severity.
A one-shot Therapy timer reuses existing exact-alarm access, receiver and bounded
mediaPlayback service to send the saved Wake program after 5–60 minutes. No new
permission, microphone use, dependency, recipient or target SDK change. See the
[timer design](architecture/therapy-timer.md) and
[validation record](acceptance/automatic-and-therapy-timer-2026-11-15.md). Review
locked-screen expiry/cancellation and existing alarm/foreground-service policy
coverage before release. No Play submission is prepared by this update.

November 13: explicit Watching TV adds an optional TV program choice and listening
context to speech-aware Automatic. It does not recognize televisions or alter
models, permissions, capture schedule, data recipients or aid fitting. See the
[service review](speech-automatic-background-design-2026-11-09.md) and
[TV validation record](acceptance/tv-automatic-2026-11-13.md). No store submission
is prepared by this development update.

November 11: owner-directed watch-microphone Automatic adds an explicit Wear
microphone foreground session and selected-watch phone receiver. Models/native
adapters are shared between APKs; no raw audio crosses Data Layer. Review the
[watch background/data-flow design](watch-automatic-background-design-2026-11-11.md)
and [watch checklist](watch-noise-completion-checklist.md) before release. This
development update does not prepare or approve a Play submission.

November 10: phone Automatic now replaces the spectral-suppression head with
local RNNoise neural analysis. This introduces pinned native libraries; older
statements that the masking update has no new dependency no longer describe
the latest phone build. See the [service review](speech-automatic-background-design-2026-11-09.md)
and [phone checklist](phone-noise-completion-checklist.md). No store submission
is prepared by this development update.

November 9 owner-directed change: normal phone Automatic now uses a separately
trained local speech-masking head and speech-focused features, without calibration
or wearer learning. The owner explicitly removed the preview/acceptance enable
lock and authorized live program changes. This is not detector or physical
acceptance. See the [service/data-flow review](speech-automatic-background-design-2026-11-09.md)
and [user guide](speech-aware-automatic.md). The existing shared validated executor,
manual/Therapy priority and cooldown remain. Saved fitting and six legacy
assignments are retained. No new runtime dependency or manifest permission is
added. Real field accuracy, intended-speaker handling, sustained battery testing,
physical aid reception and release-specific review remain open; no submission
or Play approval is asserted.

November 8 speech/noise follow-up: a separately disclosed foreground-only,
five-minute display experiment reuses the pinned local event model in bounded
three-second captures. It does not select programs or qualify the experimental
classifier. It saves consent only, not audio/transcripts/answer history. See
[validation and actual data flow](acceptance/speech-and-noise-tryout-2026-11-08.md).

November 8: ordinary Automatic now has an explicitly disclosed, eight-hour
microphone/media-playback foreground service with notification Off, screen-off
sampling and memory-only graph. See [separate design review](automatic-noise-background-design-2026-11-08.md).
This supersedes foreground-only statements for ordinary phone Automatic only.
Review the new service use in Play Console, privacy disclosures, battery and
locked-screen behavior before release. No submission or Play approval is claimed.

November 4 threshold-learning follow-up: ordinary foreground Automatic reuses
valid level measurements to suggest bounded threshold adjustments. Up to 240
scalar levels/timestamps remain in phone memory; no extra microphone windows,
raw audio storage, transcript history or learning upload is added. Explicit
review/approval is required to replace saved thresholds. Program assignments
and fitting are preserved. Review updated in-app data disclosures and final
release configuration; this is not physical acceptance or Play approval.

November 4, 2026 owner-directed update: ordinary level-based Automatic is now
available through Automatic on/off using saved thresholds and assignments;
calibration is optional and the acceptance lock/development trial are removed.
See [current behavior](noise-quick-start.md) and
[change/validation record](acceptance/automatic-noise-voice-2026-11-04.md).
Earlier lock/trial statements below are historical. The archived semantic
classifier remains unqualified; actual physical acceptance and Play release
requirements remain outstanding. Enabling Automatic is not acceptance evidence.

October 30 development update: a separate semantic environment monitor adds
bundled YAMNet/LiteRT 1.4.2 inference, local settings, foreground intermittent
phone/watch sampling and foreground shake-triggered bounded speech commands.
No new permission or background service is introduced. Monitoring PCM stays in
memory and is discarded; compact watch classifications use the existing selected
Data Layer connection and may traverse Google's encrypted server routing. Speech
provider fallback remains separately disclosed and may use a network. New
environment/voice choices are local preferences; no raw monitoring audio,
transcripts or analytics are stored/uploaded. Recheck the final release and all
dependencies before making Data safety claims. See the
[feature and outstanding acceptance](automatic-program-switching.md).
Calibration is optional for this new semantic path; physical acceptance and
model-accuracy qualification still block real automatic dispatch. The recorded
restaurant errors are not release-qualified classification. Revalidate new native
libraries, licenses, privacy/health intent, accessibility and battery on devices;
earlier signed artifacts do not cover this change. No submission is prepared.

November 1 follow-up: the [primary-preserving environmental monitor](acceptance/environment-primary-preserving-fallback-2026-11-01.md)
adds a second pinned 98 KB head, a combined phone/watch profile and expanded
CC BY 3.0/4.0 source credits. It preserves all primary estimates and fills only
complete abstentions with confident Small Group results. Both automatic gates
remain false. Earlier signed bundles do not contain this model/profile and are
not current submission candidates; no new signed release or submission is prepared.

Follow-up noise hardening adds debug-only, command-free microphone acceptance
screens, cancellation between model frames and stricter Conversation evidence.
Short Pixel 9a capture/cancellation/layout tests passed with unchanged preferences;
all three user-reported quiet-room windows abstained. This does not qualify
Quiet or six-way classification. Watch connection/runtime, OS permission/privacy,
Data Layer, battery, accessibility and physical aid acceptance remain open. See
[the measured follow-up](acceptance/noise-hardening-2026-10-30.md). The production
permission set and automatic qualification gates are unchanged.

**Status: development only; not ready for store submission.** This is a
source/build audit, not a Play review or medical-device classification.
Recheck the official links before every submission. The requirements below
guide phone, Chromebook and Wear development from this point forward.

Build migration update: [pinned Gradle variants and upload signing](gradle-release-builds.md)
are implemented. Signed phone/Wear bundles passed artifact checks and release
lint; target-36 navigation/insets/Back checks passed on Android 13 and 17.
Development transport/research screens are separated from release sources.
See [migration evidence](acceptance/gradle-api36-2026-10-16.md). The [production Data Layer connection](production-watch-connection.md) and in-app
privacy/data controls are now implemented for validation. Hardware pairing
acceptance, verified policy publication and policy/medical work remain release blockers.

## Current blockers and completion evidence

| Area | Current finding | Required completion evidence |
|---|---|---|
| Target SDK | Gradle compiles both apps with 36; phone targets 36 and Wear targets 35. Insets and Back handling migrated. | Record runtime/device evidence; new phone submissions/updates currently require 36, Wear 35. Recheck the dated requirement before upload. |
| Release build | Pinned wrapper/Gradle/AGP/Kotlin, debug/release separation, preserved debug keys and a separate local upload key are implemented. | Validate signed AABs, release lint and artifact contents, reproduce on a standard build host, back up upload signing and complete Play App Signing enrollment. |
| Watch setup | Debug retains the separate ADB/Linux relay. Release now implements selected-node Wear OS Data Layer setup with foreground-only command grants; hardware acceptance is pending. | Accept the documented no-developer-tools setup on real paired devices. Test connection failure/recovery and confirmations without replay before submission. |
| Privacy | In-app privacy notices, speech disclosure, per-device deletion/export and bounded production result history are implemented. Public policy identity/contact/hosting are not yet supplied; see the policy draft and data inventory. | An accurate public non-PDF privacy policy, an in-app entry, retention/deletion details, publisher identity/contact and the release-specific Data safety form. |
| Health functionality | Controls hearing-aid programs/levels; no health-app declaration or regulatory assessment is recorded. | Complete Health apps declaration. Establish intended use, supported devices/countries and whether regulation applies; provide required evidence if regulated. Do not use a non-medical disclaimer as a substitute for assessment. |
| Microphone | Noise uses RECORD_AUDIO and bounded foreground capture. Speech is delegated to an installed recognition service. | Feature-specific explanation, affirmative user action, runtime permission, denial/revocation and privacy-switch tests. Verify actual recognition providers and network handling. |
| Quality/accessibility | Development UI; round-watch clipping and state-preservation risks need production work. | Core Android and Wear quality checklist, usable round layouts, large fonts, at least 48dp Wear touch targets, black watch background, swipe-back/state retention and appropriate launch assets. |
| Device safety/claims | Acoustic playback completion does not prove hearing-aid reception. Default noise thresholds are illustrative; optional measured calibration and command-free automatic preview are implemented. Automatic remains source-locked pending physical acceptance. | Bounded/validated controls, compatible-device and fitting acceptance, honest last-sent status, cancellation/recovery and endurance evidence. No unsupported medical/compatibility claims. |
| Testing/account | Local logic/APK checks and limited hardware acceptance exist. Play Console account/test status is unknown. | Internal/pre-launch/device tests; complete account verification, app content/rating/access declarations and applicable closed-test/production-access requirements. |
| Rights and dependencies | App includes protocol research and platform speech services. | Dependency/license inventory, provenance and distribution-rights review for shipped code/assets, and accurate manufacturer-affiliation wording. No proprietary research artifacts or secrets in releases. |

The current official target-SDK table sets API 36 for new mobile apps/updates
and API 35 for Wear as of August 31, 2026. The Wear quality page still contains
an older target-SDK paragraph; use the dedicated target-SDK policy for the
current submission floor. [Target API requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en-TJ).

Google's health policy covers health-related functionality, external-hardware
disclosures, privacy and medical-device evidence. Our conclusion that this
controller needs health-policy review is an assessment based on its hearing-aid
functions; its legal classification has not been determined.
[Health Content and Services](https://support.google.com/googleplay/android-developer/answer/16679511?hl=en).

## Verified current data flows — inputs to the privacy review

| Flow | Current implementation | Release review needed |
|---|---|---|
| Noise microphone | PCM is processed in memory into scalar statistics, with no recording file or upload in PhoneNoiseSampler/NoiseAccumulator. Optional calibration saves 18 scalar values and microphone/capture configuration locally. Capture stops on leaving the Activity. | Verify final merged permissions, background behavior and all dependencies. Test denial/revocation and Android microphone privacy controls. |
| Voice recognition | ACTION_RECOGNIZE_SPEECH invokes an installed service that may use a network connection. | Identify supported provider behavior and accurately explain it; do not advertise offline-only speech without evidence. |
| Phone state | Private preferences contain fitting, last-sent state, snapshots, noise settings and voice preferences. | Final retention/delete/export controls, backup behavior and any additional SDK data flows. |
| Watch commands | Text and alternatives cross a pinned TLS connection to the development relay, then an authenticated ADB-forwarded loopback connection to the app. | Release uses package/signer-restricted Google Data Layer messages, which may use encrypted Google-server routing. Verify SDK/provider behavior and physical setup; see production-watch-connection.md. |
| Request history | Relay SQLite stores command-body digests and final reply text; final replies can include settings or echoed speech. Phone/watch keep request IDs/results/preferences. | Bounded retention/deletion and truthful disclosure of any text/settings retained. Do not claim that speech-derived content can never be persisted. |

Google requires truthful disclosures of personal/sensitive data handling and
relevant SDK behavior. The Data safety form must describe the actual release;
local processing, off-device processing and exemptions must be assessed from
the form's definitions, not guessed from permission names.
[User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en),
[Data safety guidance](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en-GB),
[disclosure and consent guidance](https://support.google.com/googleplay/android-developer/answer/11150561?hl=en).

## Engineering sequence and release gates

1. Keep functional prototype testing separate from submission preparation.
   Preserve current device signing/settings during development. Run
   bundle validation followed by `python3 tools/check-play-readiness.py` to inspect decoded release manifests;
   a clean result from that script would not establish full compliance.
2. Initial Gradle phone/Wear variant separation is complete. Keep the
   development receiver, ADB provisioning, research screen and relay out of
   production. Accept the implemented Data Layer companion setup on physical devices before submission.
3. Initial SDK migration, signed AAB validation and local upload signing are
   complete, with [device/build evidence](acceptance/gradle-api36-2026-10-16.md).
   Add exact Android 16 and full release-device acceptance, reproduce on a
   standard build host, back up the key and complete Play App Signing enrollment.
4. Validate the implemented in-app privacy, disclosures, optional speech and data
   management. Publish the verified policy and finish watch physical acceptance/accessibility.
5. Complete intended-use/device/country review, health declaration, medical
   assessment and verified privacy/Data safety/store-listing content.
6. Run release-variant tests: clean install/upgrade, no-ADB operation, denial and
   revoked permissions, speech-off operation, phone/watch disconnects,
   round/large-font screens, process death, Stop, battery/audio interruptions,
   physical aid compatibility and noise acceptance before enabling Automatic.
7. Run Play Console test tracks and pre-launch checks, review findings, then
   prepare the actual submission for owner review. No upload, publication or
   declaration has been performed by this audit.

Android's release guidance requires production build configuration, signing
and removal of development configuration. Play uses app bundles for new apps
and Play App Signing. [Release preparation](https://developer.android.com/studio/publish/preparing),
[App Bundles](https://developer.android.com/guide/app-bundle),
[Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en).

Wear submissions must meet applicable Wear quality requirements. A layout
appearing on one watch does not verify the full checklist.
[Wear quality](https://developer.android.com/docs/quality-guidelines/wear-app-quality),
[core quality](https://developer.android.com/docs/quality-guidelines/core-app-quality).

For personal developer accounts created after November 13, 2023, the current
production-access requirement includes at least 12 testers continuously opted
in for 14 days and an application for production access. Account applicability
is unknown here; do not assume this applies to every publisher.
[Testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en).

## Evidence still requiring owner or external input

Publisher/account type and creation date; intended distribution countries;
publisher contact and privacy-policy hosting; supported aid models/fittings;
medical-device assessment and any applicable approvals; upload-key custody and
Play Console declaration/test results. These are release prerequisites, not
reasons to stop implementing or testing the authorized development work.

## October 17 hands-free background design change

The owner requested locked-phone commands and watch listening controls.
See [the separately reviewed design](architecture/hands-free-session.md).
New phone permissions are FOREGROUND_SERVICE, FOREGROUND_SERVICE_MICROPHONE,
POST_NOTIFICATIONS, WAKE_LOCK and VIBRATE; microphone access remains explicitly opt-in.
Watch adds VIBRATE for gesture acknowledgement.
No background boot restart/listener component is added. A live, non-sticky,
bounded microphone foreground session owns capture and selected-watch control.
The single validated executor is shared with foreground controls. Off releases
the microphone; End also ends foreground/watch authority. The wake engine now
introduces native dependencies: validate pinned bytes, 16 KB ELF and APK ZIP
alignment and actual supported devices, rather than retaining the previous
no-native-libraries assumption. New microphone foreground-service declarations
and updated data-flow disclosures are required before Play submission.

Current Android constraints consulted October 17:
https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
and https://developer.android.com/develop/background-work/services/fgs/service-types
The Play foreground-service declaration requirements are at
https://support.google.com/googleplay/android-developer/answer/13392821
These sources do not establish approval for this implementation.

## October 21 automatic sleep scope change

The owner requested automatic bedtime/morning program changes while locked.
The [design](architecture/automatic-sleep.md) uses explicit revision-bound review,
SCHEDULE_EXACT_ALARM special access and a short-lived mediaPlayback service with
FOREGROUND_SERVICE_MEDIA_PLAYBACK. Microphone capture is not expanded. Reminder
mode remains available; migration never enables automatic playback. IDs, signers
and production packaging are unchanged. Reassess foreground-service suitability
and declarations, alarm access, health/regulatory intent, actual data flows,
release lint/signed artifacts and physical locked-phone/no-replay acceptance
before submission. Earlier bundle validation does not validate these components.
This remains development work.
