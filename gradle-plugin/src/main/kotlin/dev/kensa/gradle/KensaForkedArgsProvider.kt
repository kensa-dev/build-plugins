package dev.kensa.gradle

import dev.kensa.site.ForkedCore
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.process.CommandLineArgumentProvider

/**
 * Puts the test JVMs of a forking Test task into Kensa's partial output mode. It adds no argument
 * unless the task forks and the test classpath carries a kensa-core that knows the mode, so the
 * arguments of every other task stay as they are. Everything is `@Internal` except [declaredOutput],
 * the bundle directory core writes, so Gradle restores it with the task from the build cache.
 */
abstract class KensaForkedArgsProvider : CommandLineArgumentProvider {

    @get:Internal
    abstract val forks: Property<Boolean>

    @get:Internal
    abstract val classpath: ConfigurableFileCollection

    @get:Internal
    abstract val bundleDir: DirectoryProperty

    @get:Internal
    abstract val outputRoot: DirectoryProperty

    @get:Internal
    abstract val emitOutputRoot: Property<Boolean>

    @get:Internal
    abstract val bundleDirKnown: Property<Boolean>

    @get:OutputDirectory
    @get:Optional
    abstract val declaredOutput: DirectoryProperty

    internal fun supported(): Boolean = ForkedCore.isOnClasspath(classpath.files)

    internal fun active(): Boolean = forks.get() && supported()

    internal fun declaresOutput(): Boolean = if (forks.get()) supported() else bundleDirKnown.get()

    override fun asArguments(): Iterable<String> {
        if (!active()) return emptyList()
        val args = mutableListOf("-Dkensa.output.partial=true")
        if (emitOutputRoot.get()) args.add("-Dkensa.output.root=${outputRoot.get().asFile.absolutePath}")
        return args
    }
}
