# Kensa Maven Plugin

Maven plugin for the Kensa BDD testing framework — assembles multiple test executions into a single browsable site report (site mode, v0.8+).

## Documentation

- **[Quickstart](https://kensa.dev/docs/intro)**
- **[Maven plugin reference](https://kensa.dev/docs/build-plugins/maven-plugin)**
- **[Site mode](https://kensa.dev/docs/build-plugins/site-mode)** — multi-execution aggregated reports
- **[Configuration reference](https://kensa.dev/docs/api/configuration)**

## Coordinates

```xml
<plugin>
  <groupId>dev.kensa</groupId>
  <artifactId>kensa-maven-plugin</artifactId>
  <version>VERSION</version>
</plugin>
```

See [Maven Central](https://central.sonatype.com/artifact/dev.kensa/kensa-maven-plugin) for the latest version.

## kensa-core compatibility

The plugin and `dev.kensa:kensa-core` version independently (since plugin v0.9.0). Each plugin release ships a default kensa-core it was tested against; override `<kensaCoreVersion>` to pin a different one within the supported range.

| Plugin     | Default kensa-core | Min kensa-core | Notes                                |
| ---------- | ------------------ | -------------- | ------------------------------------ |
| 1.0.4      | 1.0.5              | 1.0.0          | Default kensa-core bumped to 1.0.5 (Java text blocks and Kotlin raw strings render in full #337; Kotest `InstancePerRoot` #332 and `suspend` tests #333; throwing getters are render errors #307; inline code in `@Notes` #321). No Maven changes |
| 1.0.3      | 1.0.4              | 1.0.0          | `prepare-forked-output` (with `<extensions>true</extensions>`) and `merge-forked-output` goals for forked Surefire and Failsafe JVMs, need kensa-core 1.0.4 (kensa#294). Default kensa-core bumped to 1.0.4 (#303, #299, #304, #306, #305, #298, #295, report contrast) |
| 1.0.2      | 1.0.3              | 1.0.0          | Default kensa-core bumped to 1.0.3 (`$name` references in strings #275; list sugar #283; #281, #289, #279 fixes); no Maven changes |
| 1.0.1      | 1.0.2              | 1.0.0          | Default kensa-core bumped to 1.0.2 (`thenContinually` window from the action #243; dark-mode diagrams #255; #234, #232, #260, #230, #268 fixes; 1.0.1 restored diagram styling #254); no Maven changes |
| 1.0.0      | 1.0.0              | 1.0.0          | Built with Kotlin 2.4.21. Minimum consumer Kotlin is now 2.4.21; default kensa-core 1.0.0 (Java throwing lambdas #253, `Named` labels fix #250); min kensa-core raised to 1.0.0 |
| 0.9.19     | 0.9.6              | 0.9.6          | Built with Kotlin 2.4.20 — minimum consumer Kotlin is now 2.4.20; default kensa-core 0.9.6 (MCP log tools #228, amber accent, #242 fix); min kensa-core raised to 0.9.6 |
| 0.9.18     | 0.9.5              | 0.8.0          | Site shell now copies `kensa-embed.js` and `favicon.png` from the core jar (#8); cores older than 0.9.5 still assemble |
| 0.9.17     | 0.9.5              | 0.8.0          | Default kensa-core bumped to 0.9.5 (report embed mode and `kensa-embed.js` #224; link unfurl pages; `withLinkBaseUrl` / `KENSA_LINK_BASE_URL` #224; sticky test name #223; badge filter #225); no Maven changes |
| 0.9.16     | 0.9.4              | 0.8.0          | Default kensa-core bumped to 0.9.4 (`suite_summary` MCP tool and compact listings #221; `#/issue/<key>` and `#/epic/<id>` report links #222; `SetupStep.setup(scope)` #210, `SetupSteps(list)` #213, one-line setup-step builders #212; polling-block wording, in-pane deep-link scrolling, `?theme=` on report URLs); no Maven changes |
| 0.9.15     | 0.9.3              | 0.8.0          | Default kensa-core bumped to 0.9.3 (`withCoroutineContextProviders` for polling checks #220; report deep-link anchors #219; MCP `captured_interactions` empty-group fix #218); no Maven changes |
| 0.9.14     | 0.9.2              | 0.8.0          | Default kensa-core bumped to 0.9.2 (`run.json` run marker and MCP run-state tools #217; CLI wrapper arch detection, pinning and checksums #216; issue-filter deep-link fix #215); no Maven changes |
| 0.9.13     | 0.9.0              | 0.8.0          | Default kensa-core bumped to 0.9.0 (the API freeze ahead of 1.0: implementation packages `internal`, `COMPATIBILITY.md`; `@Epic` and the report overview page #194/#195; replay links on issue badges; fixes #185, #189–#193); no Maven changes |
| 0.9.12     | 0.8.16             | 0.8.0          | Built with Kotlin 2.4.10 — minimum consumer Kotlin is now 2.4.10; default kensa-core 0.8.16 (container chains, `by fixtures(fx)` delegate, qualified enum constants #180, diagram glyphs #179); no Maven changes |
| 0.9.11     | 0.8.15             | 0.8.0          | Default kensa-core bumped to 0.8.15 (`kensa mcp` CLI server; negative matcher assertions; #174/#176/#177); no Maven changes |
| 0.9.10     | 0.8.14             | 0.8.0          | Default kensa-core bumped to 0.8.14 (path-expression rendering fixes #168–#172; protected phrase word boundaries #166; parameterised header hover #165; from 0.8.13: #162/#163); no Maven changes |
| 0.9.9      | 0.8.12             | 0.8.0          | Default kensa-core bumped to 0.8.12 (value class params in `@ExpandableSentence`/`@RenderedValue` #160; array parameter types #161; multi-assertion polling blocks from 0.8.11); no Maven changes |
| 0.9.8      | 0.8.10             | 0.8.0          | Default kensa-core bumped to 0.8.10 (`@Fixture` factory functions; `@RenderedValue` fixes #149/#150); no Maven changes |
| 0.9.7      | 0.8.8              | 0.8.0          | Version bump only — paired Gradle-plugin site-mode resolution fix; no Maven changes |
| 0.9.6      | 0.8.8              | 0.8.0          | Default kensa-core bumped to 0.8.8   |
| 0.9.5      | 0.8.7              | 0.8.0          | Default kensa-core bumped to 0.8.7 (the Kotlin 2.4.0 floor is a Gradle-apply-time change only) |
| 0.9.4      | 0.8.5              | 0.8.0          | Default kensa-core bumped to 0.8.5 (listener short-circuits when no Kensa tests ran); the `outputSourceSets` split is Gradle-only |
| 0.9.3      | 0.8.4              | 0.8.0          | Multi-submodule site aggregation; default kensa-core bumped to 0.8.4 |
| 0.9.2      | 0.8.3              | 0.8.0          | Default kensa-core bumped to 0.8.3   |
| 0.9.1      | 0.8.1              | 0.8.0          | Site-mode: `<sourceTitles>` mojo parameter, per-source component diagrams |
| 0.9.0      | 0.8.0              | 0.8.0          | First decoupled release              |
| 0.7.x      | 0.7.x              | —              | Same-version pairing (no override)   |

> v0.8.0 was withdrawn — its POM declared an unpublished `dev.kensa:site-common` dep. Use 0.9.0 or later.

Override the kensa-core version on the mojo configuration:

```xml
<configuration>
  <kensaCoreVersion>0.8.1</kensaCoreVersion>
</configuration>
```

No upper bound — newer kensa-cores are assumed compatible until proven otherwise. A version below the minimum fails fast at execution time.

## Site-mode source titles

Set per-source labels for the aggregated site sidebar via `<sourceTitles>` on the mojo configuration. Entries here override the title the test runtime wrote into each source's `configuration.json` (and rewrite that file so the standalone per-source HTML page title matches).

```xml
<configuration>
  <expectedSourceIds>
    <expectedSourceId>uiTest</expectedSourceId>
    <expectedSourceId>scenarioTest</expectedSourceId>
  </expectedSourceIds>
  <sourceTitles>
    <uiTest>UI Tests</uiTest>
    <scenarioTest>Scenario Tests</scenarioTest>
  </sourceTitles>
</configuration>
```

Sources without an entry keep whatever `Kensa.konfigure { titleText = "..." }` set in code.

## Forked test JVMs

Surefire and Failsafe can run tests in several JVMs (`forkCount`, `reuseForks=false`). Without help each JVM wipes the output of the others. Declare the plugin as a build extension and run `prepare-forked-output` before the tests (needs kensa-core 1.0.4 or newer):

```xml
<plugin>
  <groupId>dev.kensa</groupId>
  <artifactId>kensa-maven-plugin</artifactId>
  <version>VERSION</version>
  <extensions>true</extensions>
  <executions>
    <execution>
      <goals><goal>prepare-forked-output</goal></goals>
    </execution>
  </executions>
</plugin>
```

The goal runs in `process-test-classes`, so builds that run no tests leave the previous report alone. It clears the output directory and appends `-Dkensa.output.partial=true -Dkensa.output.root=...` to the `argLine` property. The extension merges the per-JVM output into one report when the build ends, including a build whose tests failed. It is on whether or not the tests fork.

- A hard-coded `<argLine>` replaces that property, so the flags never arrive. Write `<argLine>-Xmx512m @{argLine}</argLine>`; the goal warns when an `<argLine>` refers to no property.
- The extension merges when the build ends, after the `verify` phase. Anything in the same build that reads the merged report (a check, a publish step, `assemble-site`) needs `merge-forked-output` bound before it; `assemble-site` would otherwise read an unmerged bundle in site mode.
- Because the plugin is a build extension, its `<version>` must resolve before the build starts: a property set only in a profile will not do.
- Without `<extensions>true</extensions>`, bind `merge-forked-output` after the tests, or run `mvn kensa:merge-forked-output`. Whichever of the two runs second does nothing. The goal warns when neither is set up.
- The report is `<outputRoot>/kensa-output`. `<outputRoot>` (`-Dkensa.output.root`) defaults to `${project.build.directory}`, or to the `kensa.output.root` the Surefire or Failsafe `systemPropertyVariables` already set. Surefire applies `systemPropertyVariables` after the `argLine`, so the two must agree; the goal follows the former and warns when an explicit `<outputRoot>` differs.
- To give Surefire and Failsafe separate reports, use one `prepare-forked-output` execution each with its own `<propertyName>` (for example `itArgLine`) and `<outputRoot>`, and refer to `@{itArgLine}` in Failsafe's `<argLine>`. Run `merge-forked-output` per root.
- With a kensa-core older than 1.0.4, or when skipped, the goal logs one warning and changes nothing, except that it defines the `argLine` property (empty) if nothing has, so `@{argLine}` never reaches the JVM as literal text. An unfinished fork is a warning, never a build failure.
