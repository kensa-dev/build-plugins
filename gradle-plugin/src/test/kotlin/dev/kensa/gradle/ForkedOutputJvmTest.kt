package dev.kensa.gradle

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.gradle.process.ExecOperations
import org.gradle.process.ExecResult
import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.lang.reflect.Proxy
import java.nio.file.Path

class ForkedOutputJvmTest {

    @Test
    fun `a merge that cannot run keeps the partials`(@TempDir dir: Path) {
        val bundle = bundleWithPartials(dir)

        val failure = ForkedOutputJvm(execExiting(2), emptyClasspath()).merge(bundle)

        failure shouldContain "exited with 2"
        bundle.resolve("partials").isDirectory shouldBe true
    }

    @Test
    fun `a merge that finished removes the partials`(@TempDir dir: Path) {
        val bundle = bundleWithPartials(dir)

        ForkedOutputJvm(execExiting(0), emptyClasspath()).merge(bundle) shouldBe null

        bundle.resolve("partials").exists() shouldBe false
    }

    @Test
    fun `a merge that found an unfinished fork removes the partials and reports it`(@TempDir dir: Path) {
        val bundle = bundleWithPartials(dir)

        ForkedOutputJvm(execExiting(1), emptyClasspath()).merge(bundle) shouldContain "exited with 1"

        bundle.resolve("partials").exists() shouldBe false
    }

    private fun bundleWithPartials(dir: Path): File =
        dir.resolve("kensa-output").toFile().also { File(it, "partials/fork-1").mkdirs() }

    private fun emptyClasspath() = ProjectBuilder.builder().build().files()

    private fun execExiting(code: Int): ExecOperations {
        val result = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(ExecResult::class.java)) { _, method, _ ->
            if (method.name == "getExitValue") code else null
        } as ExecResult
        return Proxy.newProxyInstance(javaClass.classLoader, arrayOf(ExecOperations::class.java)) { _, method, _ ->
            if (method.name == "javaexec") result else null
        } as ExecOperations
    }
}
