package dev.kensa.maven

import org.slf4j.Logger
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile

internal object ForkedCore {
    const val MAIN_CLASS = "dev.kensa.output.ForkedOutput"
    private val classEntry = MAIN_CLASS.replace('.', '/') + ".class"

    /** Looks for the class itself, so a kensa-core older than 1.0.4 is found out whatever its jar is called. */
    fun isOnClasspath(entries: Iterable<String>): Boolean = entries.map(::File).any { file ->
        when {
            file.isDirectory -> File(file, classEntry).isFile
            file.isFile -> runCatching { ZipFile(file).use { it.getEntry(classEntry) != null } }.getOrDefault(false)
            else -> false
        }
    }
}

/** Runs kensa-core's `ForkedOutput` main in a child JVM, because the plugin itself carries no kensa-core. */
internal class ForkedOutputJvm(private val classpath: List<String>, private val log: Logger) {

    fun prepare(bundleDir: File): String? =
        run("prepare", bundleDir.absolutePath, ProcessHandle.current().pid().toString()).failure

    /**
     * Merges the partial output under [bundleDir] and removes it. Returns why the report is incomplete,
     * or null. Partials are kept only when the merge itself could not run, so nothing is lost.
     */
    fun merge(bundleDir: File): String? {
        val outcome = run("merge", bundleDir.absolutePath)
        outcome.stdout.lines().filter { it.isNotBlank() }.forEach(log::info)
        if (outcome.exitCode in 0..1) File(bundleDir, "partials").deleteRecursively()
        return outcome.failure
    }

    private class Outcome(val exitCode: Int, val stdout: String, val stderr: String) {
        val failure: String? get() = if (exitCode == 0) null else stderr.trim().ifEmpty { "ForkedOutput exited with $exitCode" }
    }

    private fun run(vararg args: String): Outcome {
        val out = Files.createTempFile("kensa-forked", ".out").toFile()
        val err = Files.createTempFile("kensa-forked", ".err").toFile()
        try {
            val java = File(System.getProperty("java.home"), "bin/java").path
            val process = ProcessBuilder(
                java, "-Djava.awt.headless=true", "-cp", classpath.joinToString(File.pathSeparator), ForkedCore.MAIN_CLASS, *args,
            ).redirectOutput(out).redirectError(err).start()
            return Outcome(process.waitFor(), out.readText(), err.readText())
        } catch (e: java.io.IOException) {
            return Outcome(-1, "", "could not start ${ForkedCore.MAIN_CLASS}: ${e.message}")
        } finally {
            out.delete()
            err.delete()
        }
    }

    companion object {
        /** A no-op unless a run left partials behind, so whichever of the merge goal and the extension runs second does nothing. */
        fun mergeIfPartial(bundleDir: File, classpath: List<String>, log: Logger) {
            if (!File(bundleDir, "partials").isDirectory) return
            ForkedOutputJvm(classpath, log).merge(bundleDir)?.let { log.warn("Kensa: the report in $bundleDir is incomplete. ${it.removePrefix("Kensa: ")}") }
        }
    }
}
