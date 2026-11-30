package dev.kensa.gradle

import org.gradle.api.Action
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Task
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileCollection
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import org.gradle.work.DisableCachingByDefault
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipFile
import javax.inject.Inject

internal object ForkedCore {
    const val MAIN_CLASS = "dev.kensa.output.ForkedOutput"
    private val classEntry = MAIN_CLASS.replace('.', '/') + ".class"

    /** Looks for the class itself, so a kensa-core older than 1.0.4 is found out whatever its jar is called. */
    fun isOnClasspath(files: Iterable<File>): Boolean = files.any { file ->
        when {
            file.isDirectory -> File(file, classEntry).isFile
            file.isFile -> runCatching { ZipFile(file).use { it.getEntry(classEntry) != null } }.getOrDefault(false)
            else -> false
        }
    }
}

internal class ForkedOutputJvm(private val exec: ExecOperations, private val classpath: FileCollection) {

    fun prepare(outputDir: File): String? =
        run("prepare", outputDir.absolutePath, ProcessHandle.current().pid().toString())

    fun merge(outputDir: File): String? {
        val failure = run("merge", outputDir.absolutePath)
        outputDir.resolve("partials").deleteRecursively()
        return failure
    }

    private fun run(vararg args: String): String? {
        val errors = ByteArrayOutputStream()
        val result = exec.javaexec {
            it.mainClass.set(ForkedCore.MAIN_CLASS)
            it.classpath = classpath
            it.jvmArgs("-Djava.awt.headless=true")
            it.args(*args)
            it.errorOutput = errors
            it.isIgnoreExitValue = true
        }
        return if (result.exitValue == 0) null else errors.toString().trim().ifEmpty { "${args.first()} exited with ${result.exitValue}" }
    }
}

internal abstract class PrepareForkedOutput @Inject constructor(
    private val exec: ExecOperations,
    private val forked: KensaForkedArgsProvider,
) : Action<Task> {
    override fun execute(task: Task) {
        if (!forked.forks.get()) return
        if (!forked.supported()) {
            task.logger.warn(
                "Kensa: ${task.path} runs in several JVMs, which needs kensa-core 1.0.4 or newer. " +
                    "The report will be incomplete until kensa-core is updated."
            )
            return
        }
        val dir = forked.bundleDir.get().asFile
        ForkedOutputJvm(exec, forked.classpath).prepare(dir)?.let { throw GradleException("Kensa: could not prepare $dir: $it") }
    }
}

internal abstract class MergeForkedOutput @Inject constructor(
    private val exec: ExecOperations,
    private val forked: KensaForkedArgsProvider,
) : Action<Task> {
    override fun execute(task: Task) {
        if (!forked.active()) return
        val dir = forked.bundleDir.get().asFile
        ForkedOutputJvm(exec, forked.classpath).merge(dir)?.let { throw GradleException(it) }
    }
}

/**
 * Runs after a forking Test task has failed, when its own merge never ran. Does nothing when the
 * task left no partials, which covers a task that was up to date, cached or did not fork.
 */
@DisableCachingByDefault(because = "Has no outputs of its own, it finishes the output of a Test task")
internal abstract class MergeForkedOutputTask : DefaultTask() {

    @get:Inject
    abstract val exec: ExecOperations

    @get:Internal
    abstract val bundleDir: DirectoryProperty

    @get:Internal
    abstract val classpath: ConfigurableFileCollection

    @TaskAction
    fun merge() {
        val dir = bundleDir.get().asFile
        if (!dir.resolve("partials").isDirectory) return
        ForkedOutputJvm(exec, classpath).merge(dir)?.let { logger.warn("Kensa: the report in $dir is incomplete. ${it.removePrefix("Kensa: ")}") }
    }
}
