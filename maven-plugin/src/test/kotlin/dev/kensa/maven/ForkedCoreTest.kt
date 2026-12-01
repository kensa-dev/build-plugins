package dev.kensa.maven

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream

class ForkedCoreTest {

    private val entry = "dev/kensa/output/ForkedOutput.class"

    @Test
    fun `a jar holding the class is found whatever it is called`(@TempDir dir: Path) {
        val jar = jarWith(dir.resolve("renamed-shaded.jar"), entry)

        ForkedCore.isOnClasspath(listOf(jar.toString())) shouldBe true
    }

    @Test
    fun `a classes directory holding the class is found`(@TempDir dir: Path) {
        Files.createDirectories(dir.resolve("dev/kensa/output"))
        Files.write(dir.resolve(entry), byteArrayOf(1))

        ForkedCore.isOnClasspath(listOf(dir.toString())) shouldBe true
    }

    @Test
    fun `a jar of an older core without the class is not found`(@TempDir dir: Path) {
        val jar = jarWith(dir.resolve("kensa-core-1.0.3.jar"), "dev/kensa/output/ResultWriter.class")

        ForkedCore.isOnClasspath(listOf(jar.toString())) shouldBe false
    }

    @Test
    fun `missing and unreadable entries are not found`(@TempDir dir: Path) {
        val notAJar = Files.writeString(dir.resolve("broken.jar"), "not a zip")

        ForkedCore.isOnClasspath(listOf(dir.resolve("absent.jar").toString(), notAJar.toString())) shouldBe false
    }

    private fun jarWith(path: Path, name: String): Path {
        JarOutputStream(Files.newOutputStream(path)).use {
            it.putNextEntry(JarEntry(name))
            it.write(1)
            it.closeEntry()
        }
        return path
    }
}
