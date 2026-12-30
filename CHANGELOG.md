<h2 class="github">Changelog</h2>

### v1.0.4

**Default kensa-core → 1.0.5.** 1.0.5 is a fix release: Java text blocks containing quotes and one-line Kotlin raw strings render in full (kensa-dev/kensa#337); Kotest specs using `InstancePerRoot` report every test (#332), and a `suspend` test keeps its Kensa context when it changes thread (#333); a getter or `@RenderedValue` function that throws is a render error (#307), so a build with `failOnReportErrors` on can now fail where it passed; inline code renders in `@Notes` (#321). Site-mode reports pick up the matching UI shell, including inline code. No plugin configuration change; Kotlin floor stays 2.4.21. Gradle 9.9.4.

### v1.0.3

**Default kensa-core → 1.0.4.** 1.0.4 adds opt-in `failOnReportErrors` (#303), UI-test driver hooks (#299), a public report JSON for captured interactions (#304) and readable parse errors with a column (#306); Java local variables no longer break the parse (#305); the overview timing panel shows overlap and the test JVM count honestly (#298); a `PerSuite` tab renders once under parallel classes (#295); the report has better contrast.

**One complete Kensa report from tests that run in several JVMs** (kensa-dev/kensa#294). Needs kensa-core 1.0.4; with an older core the plugin logs one warning and the run is as before.

- **Gradle:** nothing to configure. A `Test` task with `maxParallelForks > 1` or `forkEvery` has its test JVMs write partial output, which the plugin merges into one report when the task ends, failed or not. Outside site mode such a task writes to `build/kensa/<task>/kensa-output` unless the script sets `kensa.output.root`; an output folder set in code is ignored for a forking task.
- **Gradle:** the report folder is a declared task output wherever the plugin knows it, so a `Test` task restored from the build cache brings its report back.
- **Maven:** declare the plugin with `<extensions>true</extensions>` and run the new `prepare-forked-output` goal. It adds the flags to the `argLine` property, so a hard-coded `<argLine>` must include `@{argLine}`. The report is merged when the build ends, failed or not; `merge-forked-output` does the same for a POM without the extension. See the Maven plugin README.

### v1.0.2

**Default kensa-core → 1.0.3.** 1.0.3 renders a `$name` reference inside a string, single-line or triple-quoted, as `${name}` already did (#275); adds `having`, `including` and `containing` to `RefinedSugar`, with vararg forms of `has`, `have` and `with` (#283); stops the source parser growing the test JVM's heap over a long suite (#281); reads members an `@Sources` object inherits from a sealed or abstract parent from that object (#289); and makes the report's scrollbars follow the theme (#279). Site-mode reports pick up the matching UI shell, including the scrollbar fix. No plugin configuration change; Kotlin floor stays 2.4.21. Gradle 9.9.2.

### v1.0.1

**Default kensa-core → 1.0.2.** Covers kensa-core 1.0.1 and 1.0.2. 1.0.1 restores sequence diagram styling and highlighting by returning PlantUML to 1.2026.6 (#254). 1.0.2 adds a `thenContinually` window measured from the action, `whenever(action.marking(moment))` with `thenContinually(5.seconds since moment)` (#243), and fixes sequence diagrams in dark mode (#255), a primary participant losing its shape (#234), unstable builder-captured interaction ids (#232), interaction order within one millisecond (#260), `@ExpandableRenderedValue` on a field or property (#230) and the keyword colour of a nested And or But (#268). Site-mode reports pick up the matching UI shell, including the diagram and keyword fixes. No plugin configuration change; Kotlin floor stays 2.4.21. Gradle 9.8.2.

### v1.0.0

**Built with Kotlin 2.4.21; default kensa-core → 1.0.0.** The apply-time minimum consumer Kotlin is now 2.4.21, matching the compiler plugin in kensa-core 1.0.0. Stay on 0.9.19 until your project reaches Kotlin 2.4.21. The minimum kensa-core is now 1.0.0, since older cores ship a compiler plugin built for 2.4.20, so a `kensaCoreVersion` override below it fails at apply time. kensa-core 1.0.0 lets Java lambdas throw checked exceptions through `Action.of`, `StateCollector.of` and `SetupStep.of` (#253), adds `CapturedOutputs.highlight`, adds `partial: true` to the MCP `list_failures` tool, and keeps `Named` parameter labels when another argument contains a comma (#250). The report UI is unchanged from 0.9.6. Gradle 9.8.1.

### v0.9.19

**Built with Kotlin 2.4.20; default kensa-core → 0.9.6.** The apply-time minimum consumer Kotlin is now 2.4.20, matching the compiler plugin in kensa-core 0.9.6. Stay on 0.9.18 until your project reaches Kotlin 2.4.20. The minimum kensa-core is now 0.9.6, since older cores ship a compiler plugin built for 2.4.10; a `kensaCoreVersion` override below it fails at apply time, and site assembly now requires `kensa-embed.js` and `favicon.png` in the core jar. 0.9.6 adds a log source manifest in `run.json` and three MCP log tools (#228), shows file-less log tabs, uses the amber accent, makes dark mode follow the OS until chosen, and fixes a chained call after an argument-less expandable rendering as its parameter (#242). Site-mode reports pick up the matching UI shell.

### v0.9.18

**Site-mode shell gains `kensa-embed.js` and `favicon.png`.** kensa-core 0.9.5 writes both beside `kensa.js` in every bundle; site assembly copied only `kensa.js` and `logo.svg`, so an aggregated site served neither at its root (#8). Both are now extracted from the resolved core jar and tracked as task outputs. A core older than 0.9.5 still assembles without them. Default kensa-core stays 0.9.5.

### v0.9.17

**Default kensa-core → 0.9.5.** 0.9.5 adds report embed mode, `#/embed/<testId>` with `theme=auto` and the `kensa-embed.js` iframe sizer (#224); link unfurl pages, a static Open Graph page per class and method under `embed/` when a `linkBaseUrl` is set; `withLinkBaseUrl` / `KENSA_LINK_BASE_URL` so copied links use the report's published address (#224); the sticky test name in the report header (#223); and filter by issue or epic from the badge right-click menu (#225). Site-mode reports pick up the matching UI shell. No plugin configuration change; Kotlin floor stays 2.4.10 and Gradle 9.7.0.

### v0.9.16

**Default kensa-core → 0.9.4.** 0.9.4 adds the `suite_summary` MCP tool and compact MCP listings (#221), `#/issue/<key>` and `#/epic/<id>` report links (#222), `SetupStep.setup(scope)` with an imperative `SetupScope` (#210), a `SetupSteps(list)` constructor (#213) and one-line `setupStep { }` / `setupActions(…)` builders (#212). Report UI: polling blocks no longer repeat the wrapper keyword; deep links scroll the report's own content pane instead of the embedding page; `?theme=dark|light` on a report URL sets the initial theme. Site-mode reports pick up the matching UI shell. No plugin configuration change; Kotlin floor stays 2.4.10 and Gradle 9.7.0.

### v0.9.15

**Default kensa-core → 0.9.3.** 0.9.3 lets user thread locals travel into `thenEventually` / `thenContinually` checks: `withCoroutineContextProviders` registers `() -> CoroutineContext` providers, invoked on the test thread each time a polling block assembles its context, so a `ThreadLocal.asContextElement()` provider (a tracking-id holder, MDC) is visible on the polling threads (#220). Hover anchors on test and invocation headers copy deep links into the report (#219), and the MCP `captured_interactions` tool skips empty attribute groups instead of failing the call (#218). Site-mode reports pick up the matching UI shell, including the deep-link anchors. No plugin configuration change; Kotlin floor stays 2.4.10 and Gradle 9.7.0.

### v0.9.14

**Default kensa-core → 0.9.2.** 0.9.2 writes a `run.json` marker into every output bundle — start, finish, and live counts of classes and passed/failed/disabled methods as classes complete — and adds the MCP run-state tools built on it: `run_status`, `await_results`, bundle freshness on every listing, `captured_interactions`, per-method `failure_evidence` and a rendered `get_test` (#217). The CLI wrapper now detects the architecture, pins with `KENSA_VERSION` and verifies downloads against the release's `checksums.txt` (#216). Report links naming both a test and an `issue:` filter keep the linked test selected (#215). Site-mode reports pick up the matching UI shell, including the link fix. No plugin configuration change; Kotlin floor stays 2.4.10 and Gradle 9.7.0.

### v0.9.13

**Default kensa-core → 0.9.0.** The API freeze ahead of 1.0: the supported surface is now sealed by the compiler, with the policy and support matrix in kensa-core's `COMPATIBILITY.md`. 0.9.0 also adds `@Epic` (#194), the report overview page (#195) and replay links on issue badges, and fixes parallel invocations of the same test method losing data, value renderers being bypassed for parameterised arguments (#189), empty string parameters rendering as `null` (#185), dead issue links from an unconfigured tracker (#191), `kensa.disable.output` ignoring most values (#192) and fixtures/outputs not resolving inside polling blocks (#190). Site-mode reports pick up the matching UI shell, including the new overview page.

**Compatibility — let the plugin pair core and the adapters.** kensa-core 0.9.0 makes its implementation packages `internal`, and Kotlin mangles the JVM names of `internal` functions, so a pre-0.9.0 `kensa-junit5` / `kensa-testng` / `kensa-kotest` against a 0.9.0 core can fail at runtime rather than at compile time. The plugin already keeps core and adapters in lockstep via `kensaCoreVersion`; if you pin adapter versions explicitly, move them to 0.9.0 together. Kotlin consumers importing from the implementation packages (`dev.kensa.parse`, `dev.kensa.state`, `dev.kensa.output`, `dev.kensa.service`, `dev.kensa.util`) will no longer compile — those types were never supported API. No plugin configuration change; Kotlin floor stays 2.4.10 and Gradle 9.7.0.

### v0.9.12

**Default kensa-core → 0.8.16.** 0.8.16 adds chained references through `@RenderedValueContainer` (now honoured on test-method parameters as well as fields, with the chain allowed to precede a call taking arguments), the `by fixtures(fx)` property delegate for exposing per-invocation fixture values from shared parameterised-test data, and fixture-token rendering for fixture-delegated properties. It also renders qualified enum constants cleanly (#180), fixes delegated Kotlin properties in rendered paths, restores natural diagram glyph shapes by collapsing label whitespace at source including participant and group labels (#179), and corrects the Setup group colour for labels with stray whitespace. Site-mode reports pick up the matching UI shell.

**Kotlin 2.4.10, Gradle 9.7.0 — consumer Kotlin floor rises.** The plugin is built with Kotlin 2.4.10 and its minimum supported consumer Kotlin version tracks that, so projects on an older Kotlin are rejected at configuration time with a clear message. Stay on 0.9.11 until your project reaches Kotlin 2.4.10, or upgrade both together; pairing `kensaCoreVersion` via your version catalog keeps runtime and compiler plugin in lockstep as ever.

### v0.9.11

**Default kensa-core → 0.8.15.** 0.8.15 adds the `kensa mcp` CLI server, negative matcher assertions (`noneMatching` in the kotest/hamkrest test-support cores plus direct `thenContinually(spec)` overloads), Given/When/Then keyword recognition in expandable sentence names (#173), tokenised expandable-sentence parameter names (#177), a content-sized expandable hover popup (#176), Safari sequence/component-diagram rendering (#174), and test-card corner fixes (#175). Site-mode reports pick up the matching UI shell.

**Compatibility — upgrade this plugin if you're on 0.9.8 or earlier.** The compiler-plugin hook signatures changed in kensa-core 0.8.12, so a pre-0.8.12 compiler plugin (the default in 0.9.8 and earlier, or an explicit `kensaCoreVersion` override below 0.8.12) compiling against an 0.8.12+ `kensa` runtime fails with an internal compiler error (`IndexOutOfBoundsException: Index 3 out of bounds for length 3` in `KensaIrGenerationExtension`). 0.9.9 and 0.9.10 already bundle the 0.8.12/0.8.14 compiler plugins with the new signatures, so they pair fine with an 0.8.15 runtime. Either take this release, or set `kensaCoreVersion` to match your runtime; pairing it via your version catalog (`kensaCoreVersion = libs.versions.kensa.get()`) keeps the two in lockstep.

### v0.9.10

**Default kensa-core → 0.8.14.** Rolls up two kensa-core releases since 0.9.9's default of 0.8.12. 0.8.13 fixes a parser crash on `@RenderedValue` identifiers used as `fixtures[...]`/`outputs[...]` subscript keys (#163), shows `Named` parameterized-argument labels (#162), renders opaque lambda/builder arguments by type name, and cuts test-explorer re-renders in large reports. 0.8.14 fixes protected phrases matching inside longer camel words (#166), the parameterised header hover truncating (#165), factory calls inside a `fixtures[...]` subscript leaking the accessor word, and a sweep of path-expression rendering gotchas: `!!` non-null assertions (#168), Kotlin stdlib extension functions resolving instead of rendering `null` (#169), output keys with non-word characters (#170), explicit type arguments (#171), and factory fixture navigation paths resolving to the navigated value (#172). Site-mode reports pick up the matching UI shell. No consumer configuration change.

### v0.9.9

**Default kensa-core → 0.8.12.** Rolls up two kensa-core releases since 0.9.8's default of 0.8.10. 0.8.11 adds multi-assertion `thenEventually` / `thenContinually` blocks and fixes `/*+ ... */` sentence hints in Java test sources (#151). 0.8.12 fixes `@ExpandableSentence` and `@RenderedValue` with value class parameters and return types (#160), fixes array parameter types in parameterized tests (#161), and drops the reflective method lookup from instrumented calls. Site-mode reports pick up the matching UI shell. No consumer configuration change.

### v0.9.8

**Default kensa-core → 0.8.10.** 0.8.10 adds `@Fixture` **factory functions** — a `@Fixture("Key")`-annotated function whose no-name `fixture { }` body the Kensa compiler plugin rewrites to inject the key and the factory's value parameters, giving each `(key, args)` a distinct memoized identity. No consumer configuration change: the plugin already applies the compiler plugin to your `sourceSets`, so factory fixtures work as soon as you're on this default. 0.8.10 also fixes two `@RenderedValue` rendering bugs (#149 chained reference to a parameterised method; #150 top-level `@RenderedValue` `ClassNotFoundException`).

**Warn when `sourceTitles` overrides a code-side title in site mode.** When a `kensa.sourceTitles[...]` entry shadows a title the test runtime already wrote to that source's `configuration.json`, the plugin now logs a warning naming the source, so an unintended override is visible rather than silent.

### v0.9.7

**Fix site-mode `:assembleKensaSite` failing to resolve kensa-core (#5).** The `kensaShellResources` configuration resolved `dev.kensa:kensa-core` with no attributes; kensa-core publishes two variants differing only by `org.gradle.dependency.bundling`, so resolution failed with *"Cannot choose between the available variants"* on aggregator roots (which apply no JVM plugin and so lack the Java ecosystem's default `external` preference). The configuration now pins `bundling=external` to select the plain, non-shadowed jar.

### v0.9.6

** default kensa-core → 0.8.8

### v0.9.5

**Bump to Kotlin 2.4.0 which raises the consumer `MIN_KOTLIN_VERSION` check to 2.4.0.

### v0.9.4

**Split compiler-plugin source sets from output source sets (Gradle).** The single `sourceSets` property had drifted to mean three things at once — *(a)* which Kotlin compilations the Kensa compiler plugin instruments, *(b)* where `dev.kensa:kensa-core` is added at runtime, *(c)* which Test tasks emit Kensa output. (c) is now a separate property.

- New `outputSourceSets: SetProperty<String>` on the `kensa { }` extension. Defaults to `setOf("test")`. Source sets listed here are the Test tasks that emit on-disk reports (`build/kensa/index.html`, JSON indices, the `Kensa Output : …` banner) and, in site mode, contribute per-source bundles to the assembled site. A source set listed in `outputSourceSets` gets `kensa-core` on its runtime classpath even if the compiler plugin is not applied to it.
- `sourceSets` is now strictly **compiler-plugin source sets**. Default unchanged (`setOf("test")`).
- Site-mode wiring (`KensaSourceArgsProvider`, `finalizedBy(assembleKensaSite)`, `expectedSourceIds`) now reads `outputSourceSets`.

Three patterns now expressible cleanly:

| Pattern | `sourceSets` | `outputSourceSets` |
|---|---|---|
| No compiler-plugin features used | `emptySet()` | `setOf("test")` |
| Expandable support code in `main` only | `setOf("main")` | `setOf("test")` |
| Expandable code in main + test sets | `setOf("main", "test")` | `setOf("test")` |

**Migration:** if you previously set `sourceSets = setOf("test", "acceptanceTest")` to wire both Test tasks for Kensa output, also set `outputSourceSets = setOf("test", "acceptanceTest")` — `sourceSets` no longer drives output wiring. Users on default config need no changes.

Paired upstream change: the default `kensa-core` is bumped to **0.8.5**, whose JUnit Platform `TestExecutionListener` short-circuits `writeAllResults()` when no Kensa tests ran in a plan. So `kensa-core` flowing transitively onto a non-Kensa test classpath (e.g. via the `main → testRuntimeClasspath` path) no longer prints the banner or writes empty reports.

### v0.9.3

**Multi-submodule site aggregation (Gradle).** Apply `dev.kensa.gradle-plugin` with `kensa { site = true }` to the rootProject of a multi-project build and any subprojects that also apply the plugin auto-register their source sets. A single `:assembleKensaSite` at the root produces an aggregated manifest at `<rootDir>/build/kensa-site/` with namespaced ids (`web__test`, `libs-billing__uiTest`). Title overrides via `kensa.sourceTitles["<slug>__<sourceSet>"]` on the root; contributor-local titles via `kensa.sourceTitles["<sourceSet>"]`. kensa-core version mismatch across modules fails fast. Single-project and standalone subproject behavior is unchanged.

### v0.9.2
- Update kensa-core to 0.8.3.

### v0.9.1

**Site-mode ergonomics.** Four changes that make `gradle test` / `mvn verify` produce an up-to-date aggregated report without re-running tests, and move per-source titles off system properties.

New / changed:
- **`gradle test` auto-builds the site.** Each configured Test task is now `finalizedBy(assembleKensaSite)` — running any of them automatically refreshes the aggregated site as a finalizer. Finalizer runs once after all participating Test tasks complete, regardless of pass/fail (a partial site is helpful when triaging failures). Maven side already does this via `post-integration-test` lifecycle binding.
- **`gradle assembleKensaSite` no longer re-runs tests.** Switched from `dependsOn` to `mustRunAfter` — standalone invocation aggregates whatever bundles are on disk and emits the existing "expected but not present" warning for missing sources. Order is still enforced if you invoke both explicitly.
- **`kensa { sourceTitles["id"] = title }` (Gradle) / `<sourceTitles>` (Maven) for per-source labels.** Build-declared titles overwrite the per-source `configuration.json` so the standalone HTML `<title>` matches the manifest sidebar label. Replaces the previous `tasks.named<Test>("...") { systemProperty("kensa.source.title", ...) }` pattern. The Gradle DSL also accepts `sourceTitles = mapOf("id" to title, …)` and `sourceTitles.put("id", title)` for bulk-set / explicit-method styles.

Precedence when multiple paths set a source's title:
1. Build DSL — `kensa { sourceTitles.put(id, ...) }` / `<sourceTitles>`
2. Code via `Kensa.konfigure { titleText = ... }` (e.g. a per-sourceset base class — works in site mode because each Gradle Test task forks its own JVM)
3. `kensa.source.title` system property (legacy; soft-deprecated)
4. Default `"Index"` / source id fallback

Internal:
- **Test task input hygiene.** The plugin now passes `kensa.output.root` / `kensa.source.id` via `CommandLineArgumentProvider` with `@OutputDirectory` on the per-source bundle dir and `@Internal` on the site root path. The per-source bundle dir is a tracked Test output, so UP-TO-DATE checks become accurate. Absolute paths no longer enter the Test task cache key — friendly to shared / remote Gradle build caches.

Migration:
- Drop `systemProperty("kensa.source.title", ...)` calls from your `Test` task wiring in favour of `kensa { sourceTitles.put(id, "...") }`. Code-side `Kensa.konfigure { titleText = ... }` users keep working unchanged.

Default kensa-core paired with this release is **0.8.1** (was 0.8.0). 0.8.1 carries the site-mode fix that surfaces per-source aggregate component diagrams correctly in the HTML UI. Override the default via `kensa { kensaCoreVersion.set(...) }` if you want to pin elsewhere.

### v0.9.0

**Plugin versioning is now independent of kensa-core.** Previously the Gradle and Maven plugins were released in lockstep with kensa-core, sharing a version number. Plugin-only fixes no longer require a kensa-core release; kensa-core releases no longer require a plugin release.

- New `kensa { kensaCoreVersion.set("X.Y.Z") }` extension property (Gradle) and `<kensaCoreVersion>` mojo parameter (Maven). Defaults to the version this plugin release was tested against (read from the bundled `kensa-core-version.txt`). Override to pin a different kensa-core within the supported range.
- Apply-time minimum-version check: a `kensa-core` below `MIN_KENSA_CORE_VERSION` (currently 0.8.0) is rejected with an actionable error. No upper bound — newer kensa-cores are assumed compatible until proven otherwise.
- Compatibility matrix lives in the plugin READMEs and at [kensa.dev](https://kensa.dev/docs/build-plugins). Same-version pairing (`plugin X.Y.Z` ↔ `kensa-core X.Y.Z`) is no longer implied; consult the matrix.
- CI: a kensa release no longer auto-bumps `version.txt` or stages a draft plugin release. It only bumps `kensa-core-version.txt` (the default the plugin pairs with) and runs verification.

Fixed:
- **site-common is now bundled into both plugin jars.** v0.8.0 declared `dev.kensa:site-common` as a runtime POM dep but never published it, breaking real consumers. New publish smoke test in CI catches this class of bug before tagging.

### v0.8.0 — withdrawn
> Pulled from the Gradle Plugin Portal. The published POM declared `dev.kensa:site-common` as a runtime dep but that artifact was never published to a public repo, so the plugin failed to resolve for real consumers. Use v0.9.0 or later.

New features:
  - **Site mode** — aggregate per-sourceset (Gradle) or per-execution (Maven) test bundles into a single multi-source HTML site.
    - **Gradle**: new `site` and `siteRoot` properties on the `kensa { }` extension; `assembleKensaSite` task auto-registered when `site = true`. Wires `kensa.output.root` and `kensa.source.id` system properties onto the configured `Test` tasks. [Docs](https://kensa.dev/docs/build-plugins/gradle-plugin).
    - **Maven**: new `assemble-site` mojo (defaults to `post-integration-test`). Per-execution bundles are driven by Surefire/Failsafe `systemPropertyVariables`. [Docs](https://kensa.dev/docs/build-plugins/maven-plugin).
    - Site shell (`kensa.js`, `logo.svg`) is resolved from the `dev.kensa:kensa-core` jar at task/mojo execution time — UI changes ride along on a kensa-core republish, no plugin republish required. [Docs](https://kensa.dev/docs/build-plugins/site-mode).
  - Pairs against `kensa-core` 0.8.0 — see the kensa CHANGELOG for the new Field Assertion DSL, hamkrest variants, experimental UI test framework, component diagrams, and other runtime additions.

Changed:
  - **Kotlin stdlib no longer pinned in the plugin POMs.** The Gradle plugin now enforces a minimum Kotlin version at `apply` time and otherwise lets the consuming project's Kotlin version flow through. Reduces classpath conflicts in projects on a different Kotlin minor.
  - The `kensa-core` version this release pairs with is read from a sibling `kensa-core-version.txt` file, decoupling plugin versioning from kensa-core.

### v0.5.30
- Initial release - tracking Kensa version
