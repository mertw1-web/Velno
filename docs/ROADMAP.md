# Minecraft Nexus development roadmap

Delivery is gated by working behavior rather than calendar dates. See [Architecture](ARCHITECTURE.md) for module boundaries and the Java Edition scope assumption. This planning change adds no implementation.

## 1. First prototype: offline version picker on both platforms

**User story:** Open Nexus, select a synthetic version, close the app and see the same version selected after relaunch. This tests the shared model and a real platform boundary without relying on third-party accounts or downloads.

Build in small increments:

1. Pin Kotlin, Gradle and Compose versions compatible with both targets. Add Android and Windows entry points and record clean build commands. Build a debug APK and a desktop app on appropriate CI runners.
2. Add three invented version records, a catalog interface, a profile-store interface and an in-memory fake. Unit-test first run, selection, duplicate IDs, missing versions and save failure before wiring UI.
3. Draw one branded library screen. Provide explicit empty/error states, keyboard focus and touch selection. Show a selection as saved only after the store confirms it.
4. Wire one schema-versioned profile file per host. Use Android private storage and the Windows per-user app-data directory. Implement atomic replacement. Test missing and corrupt files and deterministic failure via a fake store rather than changing device permissions.
5. Run the same acceptance script on an Android emulator or device and a Windows desktop: start offline with no profile, select the second entry, fully exit, reopen and confirm selection. With a corrupt profile, verify a warning and recovery by explicit selection. Record OS, build, results, startup time and package size.

**Exit gate:** both builds run, common tests and both persistence contract suites pass, and the restart scenario passes on each OS. No login, network, JVM provisioning, game launch, mods or installer service in this milestone.

## 2. Read-only live version library

Replace only the fixture adapter with a publisher-manifest adapter. Add bounds and validation for remote input, caching and explicit offline/stale status. Keep synthetic fixtures as the CI source of truth. **Gate:** a successful refresh populates the library; interrupted, malformed and unavailable responses preserve the last good catalog. Confirm no request blocks first render.

## 3. Account and entitlement slice

Validate public-client registration, permitted sign-in flow and service access before building UI. Implement one account, then switching and removal; add vault adapters and redaction tests. **Gate:** with an authorized test account, exercise consent, entitlement check, token renewal and logout on both platforms. In CI simulate cancellation, revoked credentials, locked vault and service outage. No secrets in profile files, crash reports or test fixtures. If provider access is not available, keep the library working and mark play unavailable.

## 4. One Windows vanilla launch; separate Android feasibility track

Limit the first installer to one documented Java Edition release, Windows architecture and compatible user-supplied Java runtime. Implement verified artifact caching, per-instance staging, cancellation and a launch capability check. **Gate:** an entitled tester reaches the title screen, exits cleanly and can relaunch using verified cached files. Inject a corrupt artifact, out-of-space failure and interrupted install; confirm the previous installation remains usable. Expand supported versions only with fixtures and actual launch evidence.

Android investigation can begin after milestone 1; it does not block the Windows path. Evaluate runtime licensing, distribution policy, supported ABIs, graphics translation, input, storage and lifecycle on a named device. **Go/no-go gate:** document a permitted runtime distribution method and demonstrate an entitled vanilla launch, input, suspend/resume and clean shutdown on that device before committing to a supported execution backend. Otherwise ship only the explicitly labelled management features on Android. Never advertise Windows launch success as Android compatibility.

## 5. Per-instance mods

Start with local import for one documented loader/version combination on a proven launch backend. Expose source, compatibility and user consent; implement disable and rollback before online discovery. **Gate:** a synthetic inventory covers conflicts, duplicates and unknown metadata; disabling restores the prior configuration without modifying other instances. Smoke-test with a permitted test mod. Defer provider integrations until API and distribution terms are reviewed.

## 6. Public preview readiness

Select a project license, review independent branding and third-party notices, document contributor builds and supported host/game combinations, and establish signing and release procedures per platform. Repeat cold-start and memory measurements on the milestone 1 devices; set explicit regression budgets based on those results. Test migrations with backups and publish recovery steps. **Gate:** clean builds from documented instructions, passing host smoke tests, accessibility checks, redacted diagnostic export and an honest capability matrix with known limitations. Auto-update, cloud sync and broad mod discovery are not preview prerequisites.
