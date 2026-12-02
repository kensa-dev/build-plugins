package dev.kensa.gradle

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class ForkedOutputFunctionalTest {

    private companion object {
        const val SINGLE_ROOT = "systemProperty(\"kensa.output.root\", layout.buildDirectory.dir(\"kensa-single\").get().asFile.absolutePath)"
    }

    private val forkedCoreVersion: String = System.getProperty("kensa.forked.core.version")
        ?: error("System property 'kensa.forked.core.version' not set; configure it on the functionalTest task.")

    private val oldCoreVersion: String = System.getProperty("kensa.old.core.version")
        ?: error("System property 'kensa.old.core.version' not set; configure it on the functionalTest task.")

    @Test
    fun `maxParallelForks merges every class into one complete bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3")

        runner(projectDir, "test").build()

        projectDir.shouldHaveCompleteBundle("build/kensa/test/kensa-output", classes = 6)
        projectDir.probe() shouldBe mapOf("partial" to "true", "headless" to "true")
    }

    @Test
    fun `forkEvery merges every class into one complete bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "forkEvery = 1")

        runner(projectDir, "test").build()

        projectDir.shouldHaveCompleteBundle("build/kensa/test/kensa-output", classes = 6)
    }

    @Test
    fun `a task that does not fork gets no partial flag and keeps its own output`(@TempDir projectDir: Path) {
        writeFixture(
            projectDir,
            testConfig = SINGLE_ROOT,
        )

        val result = runner(projectDir, "test").build()

        projectDir.probe() shouldBe mapOf("partial" to "null", "headless" to "true")
        projectDir.shouldHaveCompleteBundle("build/kensa-single/kensa-output", classes = 6)
        Files.exists(projectDir.resolve("build/kensa")) shouldBe false
        result.output shouldNotContain "kensa-core 1.0.4"
    }

    @Test
    fun `a stale file in the output folder is gone after a forked run`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3")
        val output = projectDir.resolve("build/kensa/test/kensa-output")
        Files.createDirectories(output.resolve("results"))
        Files.writeString(output.resolve("stale.txt"), "old")
        Files.writeString(output.resolve("results/ghost.json"), "{}")

        runner(projectDir, "test").build()

        Files.exists(output.resolve("stale.txt")) shouldBe false
        Files.exists(output.resolve("results/ghost.json")) shouldBe false
        projectDir.shouldHaveCompleteBundle("build/kensa/test/kensa-output", classes = 6)
    }

    @Test
    fun `a failing test in a forked run still leaves a merged bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3", failing = true)

        val result = runner(projectDir, "test").buildAndFail()

        result.task(":test")?.outcome shouldBe TaskOutcome.FAILED
        projectDir.shouldHaveCompleteBundle("build/kensa/test/kensa-output", classes = 6, failed = 1)
    }

    @Test
    fun `site mode with a forked task assembles a complete source bundle and the manifest`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3", site = true)

        val result = runner(projectDir, "test").build()

        result.task(":assembleKensaSite")?.outcome shouldBe TaskOutcome.SUCCESS
        projectDir.shouldHaveCompleteBundle("build/kensa-site/sources/test", classes = 6)
        Files.readString(projectDir.resolve("build/kensa-site/manifest.json")) shouldContain "\"id\": \"test\""
    }

    @Test
    fun `site mode with a failing forked task merges before the site is assembled`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3", site = true, failing = true)

        val result = runner(projectDir, "test").buildAndFail()

        result.task(":assembleKensaSite")?.outcome shouldBe TaskOutcome.SUCCESS
        projectDir.shouldHaveCompleteBundle("build/kensa-site/sources/test", classes = 6, failed = 1)
        Files.readString(projectDir.resolve("build/kensa-site/manifest.json")) shouldContain "\"id\": \"test\""
    }

    @Test
    fun `a forked task runs under the configuration cache and reuses it`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3")

        runner(projectDir, "test", "--configuration-cache").build()
        runner(projectDir, "test", "--configuration-cache").build()
        Files.walk(projectDir.resolve("build/kensa")).use { it.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
        val third = runner(projectDir, "test", "--configuration-cache").build()

        third.output shouldContain "Reusing configuration cache"
        projectDir.shouldHaveCompleteBundle("build/kensa/test/kensa-output", classes = 6)
    }

    @Test
    fun `a second run with no changes is up to date and leaves the bundle untouched`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3")
        runner(projectDir, "test").build()
        val output = projectDir.resolve("build/kensa/test/kensa-output")
        val before = output.snapshot()

        val second = runner(projectDir, "test").build()

        second.task(":test")?.outcome shouldBe TaskOutcome.UP_TO_DATE
        output.snapshot() shouldBe before
    }

    @Test
    fun `a forked task on a core without partial output warns and carries on`(@TempDir projectDir: Path) {
        writeFixture(projectDir, coreVersion = oldCoreVersion, testConfig = "maxParallelForks = 3", classes = 1)

        val result = runner(projectDir, "test").build()

        result.output shouldContain "needs kensa-core 1.0.4 or newer"
        result.task(":test")?.outcome shouldBe TaskOutcome.SUCCESS
        projectDir.probe()["partial"] shouldBe "null"
    }

    @Test
    fun `a non-forking task with a script output root is restored from cache with its bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = SINGLE_ROOT, cache = true)
        runner(projectDir, "test", "--build-cache").build()
        projectDir.deleteTree("build")

        val second = runner(projectDir, "test", "--build-cache").build()

        second.task(":test")?.outcome shouldBe TaskOutcome.FROM_CACHE
        projectDir.shouldHaveCompleteBundle("build/kensa-single/kensa-output", classes = 6)
    }

    @Test
    fun `a forked task is restored from cache with its bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3", cache = true)
        runner(projectDir, "test", "--build-cache").build()
        projectDir.deleteTree("build")

        val second = runner(projectDir, "test", "--build-cache").build()

        second.task(":test")?.outcome shouldBe TaskOutcome.FROM_CACHE
        projectDir.shouldHaveCompleteBundle("build/kensa/test/kensa-output", classes = 6)
    }

    @Test
    fun `a non-forking task in site mode is restored from cache with its source bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, site = true, cache = true)
        runner(projectDir, "test", "--build-cache").build()
        projectDir.deleteTree("build")

        val second = runner(projectDir, "test", "--build-cache").build()

        second.task(":test")?.outcome shouldBe TaskOutcome.FROM_CACHE
        projectDir.shouldHaveCompleteBundle("build/kensa-site/sources/test", classes = 6)
    }

    @Test
    fun `a forked task in site mode is restored from cache with its source bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, testConfig = "maxParallelForks = 3", site = true, cache = true)
        runner(projectDir, "test", "--build-cache").build()
        projectDir.deleteTree("build")

        val second = runner(projectDir, "test", "--build-cache").build()

        second.task(":test")?.outcome shouldBe TaskOutcome.FROM_CACHE
        projectDir.shouldHaveCompleteBundle("build/kensa-site/sources/test", classes = 6)
    }

    @Test
    fun `a non-forking task with no known output root runs and caches without a declared bundle`(@TempDir projectDir: Path) {
        writeFixture(projectDir, cache = true)

        val first = runner(projectDir, "test", "--build-cache").build()
        val second = runner(projectDir, "test", "--build-cache").build()

        first.task(":test")?.outcome shouldBe TaskOutcome.SUCCESS
        second.task(":test")?.outcome shouldBe TaskOutcome.UP_TO_DATE
        projectDir.probe()["partial"] shouldBe "null"
        Files.exists(projectDir.resolve("build/kensa")) shouldBe false
    }

    private fun runner(projectDir: Path, vararg args: String): GradleRunner =
        GradleRunner.create()
            .withProjectDir(projectDir.toFile())
            .withArguments(args.toList() + listOf("--stacktrace"))
            .withPluginClasspath()

    private fun Path.shouldHaveCompleteBundle(bundle: String, classes: Int, failed: Int = 0) {
        val dir = resolve(bundle)
        val expected = (1..classes).map { "fixture.Case${it}Test" }
        expected.forEach { Files.exists(dir.resolve("results/$it.json")) shouldBe true }
        val indices = Files.readString(dir.resolve("indices.json"))
        expected.forEach { indices shouldContain "\"testClass\":\"$it\"" }
        val run = Files.readString(dir.resolve("run.json"))
        run shouldNotContain "\"finishedAt\":null"
        run shouldContain "\"classes\":$classes"
        run shouldContain "\"failed\":$failed"
        Files.exists(dir.resolve("partials")) shouldBe false
    }

    private fun Path.deleteTree(relative: String) {
        Files.walk(resolve(relative)).use { it.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
    }

    private fun Path.probe(): Map<String, String> =
        Files.readAllLines(resolve("build/probe.txt")).associate { it.substringBefore('=') to it.substringAfter('=') }

    private fun Path.snapshot(): Map<String, Pair<Long, Int>> =
        Files.walk(this).use { paths ->
            paths.filter(Files::isRegularFile).toList().associate {
                relativize(it).toString() to (Files.getLastModifiedTime(it).toMillis() to Files.readAllBytes(it).contentHashCode())
            }
        }

    private fun writeFixture(
        projectDir: Path,
        coreVersion: String = forkedCoreVersion,
        testConfig: String = "",
        site: Boolean = false,
        failing: Boolean = false,
        classes: Int = 6,
        cache: Boolean = false,
    ) {
        val cacheConfig = if (cache) {
            "\nbuildCache { local { directory = file(\"local-build-cache\") } }"
        } else ""
        projectDir.resolve("settings.gradle.kts").toFile().writeText("rootProject.name = \"fixture\"" + cacheConfig)
        projectDir.resolve("build.gradle.kts").toFile().writeText(
            """
            plugins {
                id("dev.kensa.gradle-plugin")
                id("org.jetbrains.kotlin.jvm") version "2.4.21"
            }

            repositories {
                mavenLocal()
                mavenCentral()
            }

            kensa {
                kensaCoreVersion = "$coreVersion"
                site = $site
            }

            dependencies {
                testImplementation("dev.kensa:kensa-framework-junit6:$coreVersion")
                testImplementation("dev.kensa:kensa-assertions-kotest:$coreVersion")
                testImplementation(platform("io.kotest:kotest-bom:6.1.6"))
                testImplementation("io.kotest:kotest-assertions-core-jvm")
                testImplementation(platform("org.junit:junit-bom:6.0.3"))
                testImplementation("org.junit.jupiter:junit-jupiter-api")
                testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
                testRuntimeOnly("org.junit.platform:junit-platform-launcher")
            }

            tasks.test {
                useJUnitPlatform()
                systemProperty("java.awt.headless", "true")
                $testConfig
            }
            """.trimIndent()
        )
        val sources = projectDir.resolve("src/test/kotlin/fixture")
        Files.createDirectories(sources)
        for (index in 1..classes) {
            val answer = if (failing && index == 1) 41 else 42
            Files.writeString(
                sources.resolve("Case${index}Test.kt"),
                """
                package fixture

                import dev.kensa.StateCollector
                import dev.kensa.junit.KensaTest
                import dev.kensa.kotest.WithKotest
                import io.kotest.matchers.shouldBe
                import org.junit.jupiter.api.Test

                class Case${index}Test : KensaTest, WithKotest {
                    @Test
                    fun answers() {
                        then(theAnswer()) { shouldBe(42) }
                    }

                    private fun theAnswer() = StateCollector { $answer }
                }
                """.trimIndent()
            )
        }
        Files.writeString(
            sources.resolve("ProbeTest.kt"),
            """
            package fixture

            import org.junit.jupiter.api.Test
            import java.io.File

            class ProbeTest {
                @Test
                fun record() {
                    File("build").mkdirs()
                    File("build/probe.txt").writeText(
                        "partial=" + System.getProperty("kensa.output.partial") + "\nheadless=" + System.getProperty("java.awt.headless")
                    )
                }
            }
            """.trimIndent()
        )
    }
}
