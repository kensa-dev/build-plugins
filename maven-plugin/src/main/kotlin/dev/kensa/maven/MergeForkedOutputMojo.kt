package dev.kensa.maven

import org.apache.maven.execution.MavenSession
import org.apache.maven.plugin.AbstractMojo
import org.apache.maven.plugins.annotations.LifecyclePhase
import org.apache.maven.plugins.annotations.Mojo
import org.apache.maven.plugins.annotations.Parameter
import org.apache.maven.plugins.annotations.ResolutionScope
import org.apache.maven.project.MavenProject
import java.io.File

/**
 * Merges the partial output that `prepare-forked-output` set the test JVMs up to write. Does
 * nothing when there is none, which is the case once the build extension has merged it. An
 * unfinished fork is reported as a warning, never a failure.
 */
@Mojo(
    name = MERGE_GOAL,
    defaultPhase = LifecyclePhase.POST_INTEGRATION_TEST,
    requiresDependencyResolution = ResolutionScope.TEST,
    threadSafe = true,
    requiresProject = true,
)
class MergeForkedOutputMojo : AbstractMojo() {

    /** The same root `prepare-forked-output` was given. */
    @Parameter(property = "kensa.output.root")
    var outputRoot: File? = null

    @Parameter(defaultValue = "\${project}", readonly = true, required = true)
    private lateinit var project: MavenProject

    @Parameter(defaultValue = "\${session}", readonly = true, required = true)
    private lateinit var session: MavenSession

    @Parameter(defaultValue = "\${project.testClasspathElements}", readonly = true, required = true)
    private lateinit var testClasspath: List<String>

    private val logger get() = MavenLogAdapter(log)

    override fun execute() {
        val bundleDir = bundleDirOf(resolveOutputRoot(outputRoot, project, TestPluginSettings(project), logger))
        ForkedOutputJvm.mergeIfPartial(bundleDir, testClasspath, logger)
        ForkedSession.forget(session, bundleDir)
    }
}
