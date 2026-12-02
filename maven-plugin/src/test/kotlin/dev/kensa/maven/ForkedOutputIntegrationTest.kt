package dev.kensa.maven

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.apache.maven.shared.invoker.DefaultInvocationRequest
import org.apache.maven.shared.invoker.DefaultInvoker
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties
import kotlin.io.path.exists
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readText

class ForkedOutputIntegrationTest {

    private class Build(val exitCode: Int, val log: String)

    private val classes = listOf("Alpha", "Beta", "Gamma", "Delta").map { "fixture.${it}Test" }

    @Test
    fun `forkCount 2 merges every class into one complete bundle`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-DforkCount=2")

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
    }

    @Test
    fun `reuseForks false merges the output of a JVM per class`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-DreuseForks=false")

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
        probes(dir).single() shouldContain "partial=true"
    }

    @Test
    fun `a single fork still produces a correct bundle`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test")

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
    }

    @Test
    fun `a failing test fails the build and the extension still merges the bundle`(@TempDir dir: Path) {
        copyFixture(dir)
        addFailingTest(dir)

        val build = run(dir, "test", "-DforkCount=2")

        build.exitCode shouldNotBe 0
        build.log shouldContain "There are test failures"
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 5, passed = 4, failed = 1)
    }

    @Test
    fun `a build that runs no tests leaves the previous report alone`(@TempDir dir: Path) {
        copyFixture(dir)
        run(dir, "test", "-DforkCount=2").let { withClue(it.log) { it.exitCode shouldBe 0 } }

        listOf("compile", "test-compile").forEach { goal ->
            val build = run(dir, goal)

            withClue(build.log) { build.exitCode shouldBe 0 }
            assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
        }
    }

    @Test
    fun `surefire and failsafe executions each merge their own bundle`(@TempDir dir: Path) {
        copyFixture(dir, "forked-output-failsafe")

        val build = run(dir, "verify", "-DforkCount=2")

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/unit/kensa-output"), classes = 2, passed = 2, failed = 0, names = listOf("fixture.AlphaTest", "fixture.BetaTest"))
        assertMergedBundle(dir.resolve("target/it/kensa-output"), classes = 2, passed = 2, failed = 0, names = listOf("fixture.GammaIT", "fixture.DeltaIT"))
    }

    @Test
    fun `a failing failsafe test fails verify and both bundles are still merged`(@TempDir dir: Path) {
        copyFixture(dir, "forked-output-failsafe")
        addFailingTest(dir, "FailingIT")

        val build = run(dir, "verify", "-DforkCount=2")

        build.exitCode shouldNotBe 0
        assertMergedBundle(dir.resolve("target/unit/kensa-output"), classes = 2, passed = 2, failed = 0, names = listOf("fixture.AlphaTest", "fixture.BetaTest"))
        assertMergedBundle(dir.resolve("target/it/kensa-output"), classes = 3, passed = 2, failed = 1, names = listOf("fixture.GammaIT", "fixture.DeltaIT", "fixture.FailingIT"))
    }

    @Test
    fun `a build over two modules merges each module's own bundle`(@TempDir dir: Path) {
        Files.writeString(
            dir.resolve("pom.xml"),
            """
            <project xmlns="http://maven.apache.org/POM/4.0.0">
              <modelVersion>4.0.0</modelVersion>
              <groupId>dev.kensa.it</groupId>
              <artifactId>aggregator</artifactId>
              <version>1.0.0</version>
              <packaging>pom</packaging>
              <modules><module>one</module><module>two</module></modules>
            </project>
            """.trimIndent()
        )
        listOf("one", "two").forEach { module ->
            copyFixture(dir.resolve(module))
            val pom = dir.resolve("$module/pom.xml")
            Files.writeString(pom, Files.readString(pom).replace("<artifactId>forked-output</artifactId>", "<artifactId>$module</artifactId>"))
        }

        val build = run(dir, "test", "-DforkCount=2")

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("one/target/kensa-output"), classes = 4, passed = 4, failed = 0)
        assertMergedBundle(dir.resolve("two/target/kensa-output"), classes = 4, passed = 4, failed = 0)
    }

    @Test
    fun `an old kensa-core is left as it was with one warning`(@TempDir dir: Path) {
        copyFixture(dir)

        val root = dir.resolve("old-root")

        val build = run(dir, "test", "-Dkensa.output.root=$root", core = oldCoreVersion)

        withClue(build.log) { build.exitCode shouldBe 0 }
        build.log.occurrences("older than 1.0.4") shouldBe 1
        probes(dir).forEach { it shouldContain "partial=null" }
        Files.exists(root.resolve("kensa-output/partials")) shouldBe false
        Files.exists(root.resolve("kensa-output/run.json")) shouldBe true
    }

    @Test
    fun `an old kensa-core leaves an argLine that refers to the property defined`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", profiles = listOf("user-argline"), core = oldCoreVersion)

        withClue(build.log) { build.exitCode shouldBe 0 }
        probes(dir).shouldNotBeEmpty().forEach { it shouldContain "marker=kept" }
    }

    @Test
    fun `an old kensa-core leaves an argLine that refers to a named property defined`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-Dkensa.forked.argLine.property=kensaFlags", profiles = listOf("custom-property-argline"), core = oldCoreVersion)

        withClue(build.log) { build.exitCode shouldBe 0 }
        probes(dir).shouldNotBeEmpty().forEach { it shouldContain "marker=kept" }
    }

    @Test
    fun `a skipped goal leaves an argLine that refers to the property defined`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-Dkensa.forked.skip=true", profiles = listOf("user-argline"))

        withClue(build.log) { build.exitCode shouldBe 0 }
        probes(dir).shouldNotBeEmpty().forEach { it shouldContain "marker=kept" }
    }

    @Test
    fun `a named property carries the flags when the core is current`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-DforkCount=2", "-Dkensa.forked.argLine.property=kensaFlags", profiles = listOf("custom-property-argline"))

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
        probes(dir).forEach { it shouldContain "marker=kept" }
    }

    @Test
    fun `without the extension or a merge goal the run is warned about and left unmerged`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-DforkCount=2", "-Dkensa.extension=false")

        withClue(build.log) { build.exitCode shouldBe 0 }
        build.log shouldContain "will not be merged"
        Files.isDirectory(dir.resolve("target/kensa-output/partials")) shouldBe true
    }

    @Test
    fun `the merge goal can be run by hand after the build`(@TempDir dir: Path) {
        copyFixture(dir)
        run(dir, "test", "-DforkCount=2", "-Dkensa.extension=false").let { withClue(it.log) { it.exitCode shouldBe 0 } }

        val merge = run(dir, "dev.kensa:kensa-maven-plugin:$pluginVersion:merge-forked-output", "-Dkensa.extension=false")

        withClue(merge.log) { merge.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
    }

    @Test
    fun `a bound merge goal merges without the extension and without a warning`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "verify", "-DforkCount=2", "-Dkensa.extension=false", profiles = listOf("merge-goal"))

        withClue(build.log) { build.exitCode shouldBe 0 }
        build.log shouldNotContain "will not be merged"
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
    }

    @Test
    fun `the extension and a bound merge goal together merge once`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "verify", "-DforkCount=2", profiles = listOf("merge-goal"))

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
    }

    @Test
    fun `an argLine that refers to the property keeps its own flags and gains the kensa ones`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-DforkCount=2", profiles = listOf("user-argline"))

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/kensa-output"), classes = 4, passed = 4, failed = 0)
        probes(dir).forEach { it shouldContain "marker=kept" }
    }

    @Test
    fun `a hard-coded argLine that drops the property is warned about`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", profiles = listOf("hardcoded-argline"))

        withClue(build.log) { build.exitCode shouldBe 0 }
        build.log shouldContain "will not reach the test JVMs"
    }

    @Test
    fun `a kensa output root set through systemPropertyVariables is followed`(@TempDir dir: Path) {
        copyFixture(dir)

        val build = run(dir, "test", "-DforkCount=2", profiles = listOf("user-root"))

        withClue(build.log) { build.exitCode shouldBe 0 }
        assertMergedBundle(dir.resolve("target/user-root/kensa-output"), classes = 4, passed = 4, failed = 0)
        Files.exists(dir.resolve("target/kensa-output")) shouldBe false
    }

    private fun assertMergedBundle(bundle: Path, classes: Int, passed: Int, failed: Int, names: List<String> = expectedClassNames(classes)) {
        bundle.resolve("partials").exists() shouldBe false
        bundle.resolve("results").listDirectoryEntries().map { it.name.removeSuffix(".json") }
            .filter { it.startsWith("fixture.") && it != "fixture.ProbeTest" }
            .shouldContainExactlyInAnyOrder(names)

        val run = bundle.resolve("run.json").readText()
        run.intOf("classes") shouldBe classes
        run.intOf("passed") shouldBe passed
        run.intOf("failed") shouldBe failed
        run shouldNotContain "\"finishedAt\":null"
        run shouldContain "\"finishedAt\":\""

        val indices = bundle.resolve("indices.json").readText()
        names.forEach { indices shouldContain it }
        bundle.resolve("index.html").exists() shouldBe true
    }

    private fun expectedClassNames(count: Int): List<String> =
        (classes + "fixture.FailingTest").take(count)

    private fun String.intOf(key: String): Int =
        Regex("\"$key\"\\s*:\\s*(\\d+)").find(this)?.groupValues?.get(1)?.toInt() ?: error("no $key in $this")

    private fun String.occurrences(text: String): Int = windowed(text.length).count { it == text }

    private fun probes(dir: Path): List<String> =
        dir.resolve("target").listDirectoryEntries("probe-*.txt").map { it.readText() }

    private fun addFailingTest(dir: Path, name: String = "FailingTest") {
        Files.writeString(
            dir.resolve("src/test/java/fixture/$name.java"),
            """
            package fixture;

            import dev.kensa.junit.KensaTest;
            import org.junit.jupiter.api.Test;

            public class $name implements KensaTest {

                @Test
                void fails() {
                    throw new AssertionError("on purpose");
                }
            }
            """.trimIndent()
        )
    }

    private fun run(
        dir: Path,
        vararg goals: String,
        profiles: List<String> = emptyList(),
        core: String = forkedCoreVersion,
    ): Build {
        val lines = mutableListOf<String>()
        val request = DefaultInvocationRequest()
            .setBaseDirectory(dir.toFile())
            .setGoals(goals.filterNot { it.startsWith("-D") })
            .setProfiles(profiles)
            .setProperties(Properties().apply {
                setProperty("kensa.plugin.version", pluginVersion)
                setProperty("kensa.test.core.version", core)
                goals.filter { it.startsWith("-D") }.forEach {
                    val (key, value) = it.removePrefix("-D").split("=", limit = 2)
                    setProperty(key, value)
                }
            })
            .setBatchMode(true)
            .setJavaHome(File(System.getProperty("java.home")))
            .setOutputHandler { lines.add(it) }
        val invoker = DefaultInvoker().setLocalRepositoryDirectory(mavenLocalRepo)
        System.getProperty("maven.home")?.takeIf { it.isNotBlank() }?.let { invoker.setMavenHome(File(it)) }
        val result = invoker.execute(request)
        return Build(result.exitCode, lines.joinToString("\n"))
    }

    private fun copyFixture(dest: Path, name: String = "forked-output") {
        val src = File("src/it/$name")
        require(src.exists()) { "fixture not found: ${src.absolutePath}" }
        src.walkTopDown().forEach { source ->
            val target = dest.resolve(source.relativeTo(src).path)
            if (source.isDirectory) Files.createDirectories(target) else {
                Files.createDirectories(target.parent)
                Files.copy(source.toPath(), target)
            }
        }
    }

    private companion object {
        val pluginVersion: String = System.getProperty("plugin.version") ?: error("System property 'plugin.version' must be set")
        val forkedCoreVersion: String = System.getProperty("kensa.forked.core.version") ?: error("System property 'kensa.forked.core.version' must be set")
        val oldCoreVersion: String = System.getProperty("kensa.old.core.version") ?: error("System property 'kensa.old.core.version' must be set")
        val mavenLocalRepo = File(System.getProperty("user.home"), ".m2/repository")
    }
}
