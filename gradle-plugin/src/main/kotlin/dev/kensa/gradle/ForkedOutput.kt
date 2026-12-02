package dev.kensa.gradle

import dev.kensa.site.ForkedCore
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
import javax.inject.Inject

internal class ForkedOutputJvm(private val exec: ExecOperations, private val classpath: FileCollection) {

    fun prepare(outputDir: File): String? =
        run("prepare", outputDir.absolutePath, ProcessHandle.current().pid().toString()).failure

    /**
     * Merges the partial output under [outputDir] and removes it. Returns why the report is incomplete,
     * or null. Partials are kept only when the merge itself could not run, so nothing is lost.
     */
    fun merge(outputDir: File): String? {
        val outcome = run("merge", outputDir.absolutePath)
        if (outcome.exitCode in 0..1) outputDir.resolve("partials").deleteRecursively()
        return outcome.failure
    }

    private class Outcome(val exitCode: Int, val stderr: String, private val command: String) {
        val failure: String? get() = if (exitCode == 0) null else stderr.trim().ifEmpty { "$command exited with $exitCode" }
    }

    private fun run(vararg args: String): Outcome {
        val errors = ByteArrayOutputStream()
        val result = exec.javaexec {
            it.mainClass.set(ForkedCore.MAIN_CLASS)
            it.classpath = classpath
            it.jvmArgs("-Djava.awt.headless=true")
            it.args(*args)
            it.errorOutput = errors
            it.isIgnoreExitValue = true
        }
        return Outcome(result.exitValue, errors.toString(), args.first())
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
        ForkedOutputJvm(exec, forked.classpath).merge(dir)?.let { task.logger.warn("Kensa: the report in $dir is incomplete. ${it.removePrefix("Kensa: ")}") }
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
