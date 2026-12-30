# Kensa Gradle Plugin

Gradle plugin for the Kensa BDD testing framework — wires the Kotlin compiler plugin into your build and (in v0.8+) supports site mode for aggregating multiple test sourcesets into one browsable report.

## Documentation

- **[Quickstart](https://kensa.dev/docs/intro)**
- **[Gradle plugin reference](https://kensa.dev/docs/build-plugins/gradle-plugin)**
- **[Site mode](https://kensa.dev/docs/build-plugins/site-mode)** — multi-sourceset aggregated reports
- **[Configuration reference](https://kensa.dev/docs/api/configuration)**

## Coordinates

```kotlin
plugins {
    id("dev.kensa.gradle-plugin") version "<version>"
}
```

See the [Gradle Plugin Portal](https://plugins.gradle.org/plugin/dev.kensa.gradle-plugin) for the latest version.

## kensa-core compatibility

The plugin and `dev.kensa:kensa-core` version independently (since plugin v0.9.0). Each plugin release ships a default kensa-core it was tested against; override to pin a different one within the supported range.

| Plugin     | Default kensa-core | Min kensa-core | Notes                                |
| ---------- | ------------------ | -------------- | ------------------------------------ |
| 1.0.4      | 1.0.5              | 1.0.0          | Default kensa-core bumped to 1.0.5 (Java text blocks and Kotlin raw strings render in full #337; Kotest `InstancePerRoot` #332 and `suspend` tests #333; throwing getters are render errors #307; inline code in `@Notes` #321). No plugin-side change; Kotlin floor stays 2.4.21, Gradle 9.9.4 |
| 1.0.3      | 1.0.4              | 1.0.0          | Partial output and merge for a `Test` task that forks (`maxParallelForks`, `forkEvery`), needs kensa-core 1.0.4 (kensa#294); the report folder is a declared task output. Default kensa-core bumped to 1.0.4 (`failOnReportErrors` #303; UI-test driver hooks #299; interaction report JSON #304; parse error detail #306; Java locals #305; timing panel #298; `PerSuite` tab #295; report contrast). Kotlin floor stays 2.4.21, Gradle 9.9.3 |
| 1.0.2      | 1.0.3              | 1.0.0          | Default kensa-core bumped to 1.0.3 (`$name` references in strings #275; `having` / `including` / `containing` sugar #283; parser heap growth #281; `@Sources` object inherited members #289; report scrollbars follow the theme #279). No plugin-side change; Kotlin floor stays 2.4.21, Gradle 9.9.2 |
| 1.0.1      | 1.0.2              | 1.0.0          | Default kensa-core bumped to 1.0.2 (`thenContinually` window measured from the action #243; dark-mode diagrams #255; primary participant shape #234; stable interaction ids #232; same-millisecond interaction order #260; `@ExpandableRenderedValue` on a field or property #230; nested And/But colour #268; 1.0.1 restored diagram styling #254). No plugin-side change; Kotlin floor stays 2.4.21, Gradle 9.8.2 |
| 1.0.0      | 1.0.0              | 1.0.0          | Built with Kotlin 2.4.21. Apply-time minimum consumer Kotlin is now 2.4.21. Default kensa-core bumped to 1.0.0 (Java throwing lambdas #253, `CapturedOutputs.highlight`, `Named` labels fix #250). Min kensa-core raised to 1.0.0, as older cores carry a 2.4.20 compiler plugin; stay on 0.9.19 until your project reaches Kotlin 2.4.21 |
| 0.9.19     | 0.9.6              | 0.9.6          | Built with Kotlin 2.4.20 — apply-time minimum consumer Kotlin is now 2.4.20. Default kensa-core bumped to 0.9.6 (log source manifest and MCP log tools #228; amber accent; dark mode follows the OS; chained call after an argument-less expandable #242). Min kensa-core raised to 0.9.6, as older cores carry a 2.4.10 compiler plugin; stay on 0.9.18 until your project reaches Kotlin 2.4.20 |
| 0.9.18     | 0.9.5              | 0.8.0          | Site shell now copies `kensa-embed.js` and `favicon.png` from the core jar, so an aggregated site serves the embed sizer and the unfurl icon at its root (#8). Cores older than 0.9.5 still assemble |
| 0.9.17     | 0.9.5              | 0.8.0          | Default kensa-core bumped to 0.9.5 (report embed mode `#/embed/<testId>` with `theme=auto` and `kensa-embed.js` #224; link unfurl pages with Open Graph tags under `embed/`; `withLinkBaseUrl` / `KENSA_LINK_BASE_URL` #224; sticky test name #223; filter by issue or epic from the badge #225). No plugin-side change; Kotlin floor stays 2.4.10, Gradle 9.7.0 |
| 0.9.16     | 0.9.4              | 0.8.0          | Default kensa-core bumped to 0.9.4 (`suite_summary` MCP tool and compact MCP listings #221; `#/issue/<key>` and `#/epic/<id>` report links #222; `SetupStep.setup(scope)` #210, `SetupSteps(list)` #213, one-line `setupStep { }` / `setupActions(…)` #212; polling blocks no longer repeat the wrapper keyword; deep links scroll the report's own pane, `?theme=` on report URLs). No plugin-side change; Kotlin floor stays 2.4.10, Gradle 9.7.0 |
| 0.9.15     | 0.9.3              | 0.8.0          | Default kensa-core bumped to 0.9.3 (user thread locals carried into `thenEventually`/`thenContinually` checks via `withCoroutineContextProviders` #220; hover anchors on test and invocation headers copy deep links #219; MCP `captured_interactions` skips empty attribute groups #218). No plugin-side change |
| 0.9.14     | 0.9.2              | 0.8.0          | Default kensa-core bumped to 0.9.2 (`run.json` run marker with live counts and the MCP run-state tools #217; CLI wrapper arch detection, `KENSA_VERSION` pinning and checksum verification #216; issue-filter deep-link fix #215). No plugin-side change |
| 0.9.13     | 0.9.0              | 0.8.0          | Default kensa-core bumped to 0.9.0 (the API freeze ahead of 1.0: implementation packages `internal`, `COMPATIBILITY.md` policy and support matrix; `@Epic` and the report overview page #194/#195; replay links on issue badges; fixes #185, #189–#193). The plugin pairs core and adapters for you — an explicit adapter pin below 0.9.0 against a 0.9.0 core can fail at runtime |
| 0.9.12     | 0.8.16             | 0.8.0          | Built with Kotlin 2.4.10 — apply-time minimum consumer Kotlin is now 2.4.10; Gradle 9.7.0. Default kensa-core bumped to 0.8.16 (chained references through `@RenderedValueContainer`; `by fixtures(fx)` property delegate; qualified enum constants #180; diagram glyph shapes #179) |
| 0.9.11     | 0.8.15             | 0.8.0          | Default kensa-core bumped to 0.8.15 (`kensa mcp` CLI server; negative matcher assertions; expandable hover popup #176 and parameter tokenisation #177; Safari diagram rendering #174) |
| 0.9.10     | 0.8.14             | 0.8.0          | Default kensa-core bumped to 0.8.14 (path-expression rendering fixes #168–#172; protected phrase word boundaries #166; parameterised header hover #165; from 0.8.13: parser crash on rendered subscript keys #163, `Named` argument labels #162) |
| 0.9.9      | 0.8.12             | 0.8.0          | Default kensa-core bumped to 0.8.12 (value class params in `@ExpandableSentence`/`@RenderedValue` #160; array parameter types in parameterized tests #161; multi-assertion polling blocks from 0.8.11) |
| 0.9.8      | 0.8.10             | 0.8.0          | Default kensa-core bumped to 0.8.10 (`@Fixture` factory functions; `@RenderedValue` fixes #149/#150). Site mode warns when `sourceTitles` overrides a code-side title |
| 0.9.7      | 0.8.8              | 0.8.0          | Fix site-mode `:assembleKensaSite` failing to resolve kensa-core on aggregator roots (variant ambiguity on `org.gradle.dependency.bundling`); no kensa-core change |
| 0.9.6      | 0.8.8              | 0.8.0          | Default kensa-core bumped to 0.8.8   |
| 0.9.5      | 0.8.7              | 0.8.0          | Built against Kotlin 2.4.0 — apply-time minimum Kotlin is now 2.4.0; default kensa-core bumped to 0.8.7 |
| 0.9.4      | 0.8.5              | 0.8.0          | Splits compiler-plugin source sets (`sourceSets`) from output source sets (new `outputSourceSets`); default kensa-core bumped to 0.8.5 (listener short-circuits when no Kensa tests ran) |
| 0.9.3      | 0.8.4              | 0.8.0          | Multi-module site aggregation across a Gradle multi-project build; default kensa-core bumped to 0.8.4 |
| 0.9.2      | 0.8.3              | 0.8.0          | Default kensa-core bumped to 0.8.3   |
| 0.9.1      | 0.8.1              | 0.8.0          | Site-mode ergonomics: `sourceTitles` DSL, auto-assemble, per-source component diagrams |
| 0.9.0      | 0.8.0              | 0.8.0          | First decoupled release              |
| 0.7.x      | 0.7.x              | —              | Same-version pairing (no override)   |

> v0.8.0 was withdrawn from the Gradle Plugin Portal — its POM declared an unpublished `dev.kensa:site-common` dep. Use 0.9.0 or later.

Override the kensa-core version:

```kotlin
kensa {
    kensaCoreVersion.set("0.8.1")
}
```

No upper bound — newer kensa-cores are assumed compatible until proven otherwise. A version below the minimum fails fast at apply time.

## Site-mode source titles

Set per-source labels for the aggregated site sidebar via the `sourceTitles` map. Entries here override the title the test runtime wrote into each source's `configuration.json` (and also rewrite that file so the standalone per-source HTML page title matches).

```kotlin
kensa {
    site = true
    sourceSets = setOf("test", "uiTest")
    sourceTitles["uiTest"] = "UI Tests"
    sourceTitles["test"] = "Unit Tests"
}
```

Bulk-set the whole map via a literal when that reads better:

```kotlin
kensa {
    site = true
    sourceSets = setOf("test", "uiTest")
    sourceTitles = mapOf(
        "uiTest" to "UI Tests",
        "test"   to "Unit Tests",
    )
}
```

Sources without an entry keep whatever `Kensa.konfigure { titleText = "..." }` set in code (each Gradle `Test` task forks its own JVM, so per-sourceset base classes with their own `konfigure` work cleanly in site mode without any build DSL).

`gradle test` (or any other configured `Test` task) automatically triggers `assembleKensaSite` as a finalizer — you don't need to chain `assembleKensaSite` on the command line. Standalone `gradle assembleKensaSite` aggregates whatever bundles already exist without re-running tests.
