# Minecraft Nexus architecture

Status: proposed design, not an inventory of implemented features. See [the roadmap](ROADMAP.md) for delivery gates.

## Product boundary

Build an independent launcher with Android and Windows front ends. Plan for **Java Edition** because its version manifests, JVM requirements and mod loaders shape the design. Bedrock installation and cross-edition compatibility are not assumed. Running the Nexus app and running the game are separate capabilities: both platforms must support the first prototype; Android game execution needs an explicit feasibility decision. Never present an unavailable launch action as working.

Use an original Nexus wordmark, artwork, layout and interaction design. Use #6C5CE7 → #0984E3 for a selection accent, not behind small text without contrast testing. The library screen pairs a version list with a profile summary: side by side on wide windows, stacked on narrow screens. Give selection and errors text labels, not just color. Support keyboard navigation, visible focus, screen readers and touch targets. Identify Nexus as unofficial; review naming and publisher usage guidelines before release. Do not ship game artwork, binaries or third-party mods as project assets.

## Stack and dependency direction

Choose **Kotlin Multiplatform (KMP)** with Android and desktop JVM targets. Kotlin data types, coroutines and Gradle tooling serve both without requiring a second implementation of selection or installation rules. Use Compose for Android and Compose Multiplatform Desktop for Windows: share stable view state, tokens and simple controls; let each host own windowing, navigation and lifecycle. The desktop app's packaged JVM runs the launcher, not necessarily the selected game version. This stack trades desktop package size for one language and a small cross-platform test surface; measure package size before committing to distribution.

Use Gradle Kotlin DSL, a pinned wrapper and a version catalog for repeatable builds; kotlinx.serialization for explicitly versioned JSON models; coroutines/Flow for cancellable I/O and observable state. Choose Ktor Client only at the network milestone, with host-selected engines. Do not add a database, native runtime bridge, dependency injection framework or network engine for the first prototype.

| Logical boundary (not all separate Gradle projects) | Owns | Must not know about |
|---|---|---|
| `core` / commonMain | Version IDs, catalog validation, profiles, typed outcomes and use cases | Compose, paths, OS APIs, HTTP DTOs |
| `ui` / commonMain | Screen state, events, accessible components and theme | Tokens, filesystem, process handles |
| `data` adapters | Fixture or remote catalogs, JSON mapping and cache policy | Windows registry, Android activities |
| `app-android` | Composition root, app-private storage, lifecycle, Keystore, system browser | Windows libraries |
| `app-windows` | Composition root, user data directories, Windows credential services, desktop process execution | Android SDK/NDK |

Dependency rule: UI and adapters depend on core; neither core nor UI depends on a concrete adapter. Hosts wire constructors manually. Keep platform dependencies in host modules or platform source sets, never in `commonMain`. Start with packages for catalog and profiles; split accounts, installs and mods into build modules only when implemented. Enforce isolation by compiling and testing both targets in CI.

## First vertical slice: choose and remember a version

Bundle a hand-authored fixture of three synthetic versions. `CatalogSource.list()` returns validated summaries; `ProfileStore.load()/save()` handles one profile with a schema version and selected ID. Both hosts implement the store under their own application data root. A selection goes from UI event → validation against catalog → atomic store update → confirmed UI state. On save failure keep the last confirmed selection and offer retry. On restart reload it. Missing file means first use; corrupt data or an unknown selection shows a recoverable warning, not a silent overwrite. Replace invalid data only after explicit user selection. All of this works offline; no accounts, game files, mod loader or launch button needed.

## Later features and their contracts

- **Accounts:** expose account summaries and sign-in state to UI; an account service obtains short-lived sessions by opaque account ID. Use supported Microsoft public-client OAuth through the system browser (authorization code with PKCE, validated redirect and state). No embedded password form or shipped client secret. Confirm app registration, applicable Xbox/Minecraft service permissions, entitlement and profile access before offering play. Expired or revoked authorization returns to sign-in; service outages are not proof of ownership. Store refresh credentials only via a vault port: Android Keystore protects a non-exportable encryption key for private ciphertext; Windows Credential Manager stores credentials for the current OS user. If the vault is unavailable, do not persist secrets. Logout clears credentials and cached session state. Never log tokens, auth URLs with codes, or unredacted launch arguments.
- **Versions and installation:** normalize publisher manifest data into a version catalog. Resolve inheritance, platform rules, Java requirement, libraries, natives and assets into an immutable install plan for a specific host. Unsupported rules fail closed. Store immutable verified artifacts in a shared local cache and writable saves/configs per instance. Download over HTTPS to staging, check publisher-provided sizes/digests, then commit a ready marker last. Reject absolute paths, traversal and links escaping the instance root; cap extraction sizes. Lock per instance; cancellation, disk exhaustion or interrupted download must leave the previous ready installation usable. Digests detect corruption, not whether a mod is safe.
- **Execution:** a `LaunchBackend` reports capability and a reason if unsupported. On Windows, resolve a compatible Java runtime, build an argument vector without a shell, launch as the current user, and capture redacted diagnostics. On Android, scoped storage, ABI, graphics, input, native libraries and background lifecycle require a separate backend. Do not fall back to desktop process launching. Keep Android in management-only mode until a supported runtime and distribution path pass the roadmap gate.
- **Mods:** start with user-selected local files, a per-instance inventory, loader/game compatibility metadata and reversible enable/disable operations. Unknown compatibility is not a match. Stage changes, detect conflicts and preserve a previous configuration. Mods are executable code with game-process privileges: require explicit consent, never load them into the launcher process, and do not claim sandboxing. External providers, dependency resolution and redistribution terms are later decisions.

## Quality and operations

Keep startup local: render the cached library before any refresh. Parse and hash off the UI thread, stream large artifacts to disk, limit parallel downloads and coalesce progress events. Benchmark cold start, peak memory and cache reuse on named reference devices using release builds; record baselines before setting regression budgets. Keep telemetry off by default and diagnostics opt-in and redacted.

Use common unit tests for deterministic policies, shared contract suites for adapter behavior, host tests for persistence and vault failure, and one restart smoke test per OS. Use synthetic fixtures, never live credentials, in CI. Document decisions with context, trade-offs and reversal criteria; keep fixture schemas, build instructions and test commands next to the code when introduced. Before public distribution select an open-source license for original code and audit notices for fonts, dependencies and any redistributable runtime. An open-source launcher license does not grant rights to distribute the game.
