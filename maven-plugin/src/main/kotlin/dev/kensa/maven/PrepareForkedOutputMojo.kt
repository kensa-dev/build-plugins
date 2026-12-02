package dev.kensa.maven

import dev.kensa.site.ForkedCore
import org.apache.maven.execution.MavenSession
import org.apache.maven.plugin.AbstractMojo
import org.apache.maven.plugin.MojoExecutionException
import org.apache.maven.plugins.annotations.LifecyclePhase
import org.apache.maven.plugins.annotations.Mojo
import org.apache.maven.plugins.annotations.Parameter
import org.apache.maven.plugins.annotations.ResolutionScope
import org.apache.maven.project.MavenProject
import java.io.File

/**
 * Puts the test JVMs of Surefire or Failsafe into Kensa's partial output mode, whether or not they
 * fork, so several JVMs no longer wipe each other's report. It clears the output directory, then
 * adds `-Dkensa.output.partial=true -Dkensa.output.root=...` to the [propertyName] property, which
 * the plugin's `argLine` must refer to as `@{argLine}`. Needs kensa-core 1.0.4 or newer on the
 * test classpath; with an older one it warns once and changes nothing.
 *
 * The report is merged when the build ends, after `verify`, if the plugin is declared with
 * `<extensions>true</extensions>`, or by the `merge-forked-output` goal. Whatever in the same build
 * reads the merged report, `assemble-site` included, needs that goal bound before it. The plugin
 * `<version>` must resolve before the build starts when it is an extension.
 */
@Mojo(
    name = "prepare-forked-output",
    defaultPhase = LifecyclePhase.PROCESS_TEST_CLASSES,
    requiresDependencyResolution = ResolutionScope.TEST,
    threadSafe = true,
    requiresProject = true,
)
class PrepareForkedOutputMojo : AbstractMojo() {

    /**
     * The `kensa.output.root` the test JVMs write under; the bundle is `<outputRoot>/kensa-output`.
     * Defaults to the root the Surefire or Failsafe configuration already sets through
     * `systemPropertyVariables`, else to `${project.build.directory}`. A root set here must match it.
     */
    @Parameter(property = "kensa.output.root")
    var outputRoot: File? = null

    /** The project property the flags are appended to. Give Surefire and Failsafe different ones to give them different roots. */
    @Parameter(property = "kensa.forked.argLine.property", defaultValue = "argLine", required = true)
    lateinit var propertyName: String

    /** Skips the goal, as `skipTests` and `maven.test.skip` do. */
    @Parameter(property = "kensa.forked.skip", defaultValue = "false")
    var skip: Boolean = false

    @Parameter(defaultValue = "\${project}", readonly = true, required = true)
    private lateinit var project: MavenProject

    @Parameter(defaultValue = "\${session}", readonly = true, required = true)
    private lateinit var session: MavenSession

    @Parameter(defaultValue = "\${project.testClasspathElements}", readonly = true, required = true)
    private lateinit var testClasspath: List<String>

    private val logger get() = MavenLogAdapter(log)

    override fun execute() {
        definePropertyIfAbsent()
        if (skip || isSet("skipTests") || isSet("maven.test.skip")) {
            log.info("Kensa: tests are skipped, leaving the output as it is")
            return
        }
        if (!ForkedCore.isOnClasspath(testClasspath.map(::File))) {
            log.warn(
                "Kensa: kensa-core on the test classpath of ${project.artifactId} is older than 1.0.4, which cannot merge the output " +
                    "of several test JVMs. Leaving the run as it was; update kensa-core to get one complete report."
            )
            return
        }

        val settings = TestPluginSettings(project)
        val bundleDir = bundleDirOf(resolveOutputRoot(outputRoot, project, settings, logger))
        val root = bundleDir.parentFile

        ForkedOutputJvm(testClasspath, logger).prepare(bundleDir)?.let { throw MojoExecutionException("Kensa: could not prepare $bundleDir: $it") }
        appendFlags(root)
        ForkedSession.register(session, bundleDir, testClasspath)

        settings.argLinesWithoutProperty.forEach { (artifact, argLine) ->
            log.warn("Kensa: the <argLine> of $artifact ($argLine) refers to no property, so the flags added to @{$propertyName} will not reach the test JVMs. Write it as <argLine>$argLine @{$propertyName}</argLine>.")
        }
        if (!ForkedSession.isExtensionActive(session) && !isMergeConfigured(project, session)) {
            log.warn(
                "Kensa: the report in $bundleDir will not be merged. Declare kensa-maven-plugin with <extensions>true</extensions>, " +
                    "or bind its $MERGE_GOAL goal after the tests, or run mvn kensa:$MERGE_GOAL."
            )
        }
    }

    /**
     * Surefire reads `@{argLine}` literally when the property is undefined, so the property is always
     * defined, here as empty, whichever way the goal returns. An existing value is kept.
     */
    private fun definePropertyIfAbsent() {
        if (session.userProperties.containsKey(propertyName) || project.properties.containsKey(propertyName)) return
        project.properties.setProperty(propertyName, "")
    }

    private fun isSet(name: String): Boolean =
        (session.userProperties.getProperty(name) ?: project.properties.getProperty(name)).let { it != null && it != "false" }

    private fun appendFlags(root: File) {
        val flags = listOf("-Dkensa.output.partial=true", "-Dkensa.output.root=${root.absolutePath}")
            .joinToString(" ") { if (it.any(Char::isWhitespace)) "\"$it\"" else it }
        val properties = if (session.userProperties.containsKey(propertyName)) session.userProperties else project.properties
        properties.setProperty(propertyName, listOfNotNull(properties.getProperty(propertyName)?.trim()?.ifEmpty { null }, flags).joinToString(" "))
    }
}
