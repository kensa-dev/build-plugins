package dev.kensa.maven

import dev.kensa.site.SiteAssemblerLogger
import org.apache.maven.execution.MavenSession
import org.apache.maven.model.Plugin
import org.apache.maven.project.MavenProject
import org.codehaus.plexus.util.xml.Xpp3Dom
import java.io.File

internal const val KENSA_OUTPUT_DIR = "kensa-output"
internal const val MERGE_GOAL = "merge-forked-output"
private const val OUTPUT_ROOT_PROPERTY = "kensa.output.root"
private val testPlugins = setOf("maven-surefire-plugin", "maven-failsafe-plugin")

/** What the project's own Surefire and Failsafe configuration says about Kensa's output and the argLine. */
internal class TestPluginSettings(project: MavenProject) {

    private val configurations: List<Pair<String, Xpp3Dom>> = project.buildPlugins
        .filter { it.artifactId in testPlugins }
        .flatMap { plugin -> plugin.configurations().map { plugin.artifactId to it } }

    val outputRoots: Set<String> = configurations
        .mapNotNull { (_, dom) -> dom.getChild("systemPropertyVariables")?.getChild(OUTPUT_ROOT_PROPERTY)?.value?.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

    /** The `<argLine>` values that name no property at all, so no flag added to a property can reach them. */
    val argLinesWithoutProperty: List<Pair<String, String>> = configurations
        .mapNotNull { (artifact, dom) -> dom.getChild("argLine")?.value?.trim()?.takeIf { it.isNotEmpty() }?.let { artifact to it } }
        .filterNot { (_, argLine) -> "@{" in argLine || "\${" in argLine }

    private fun Plugin.configurations(): List<Xpp3Dom> =
        listOfNotNull(configuration as? Xpp3Dom) + executions.mapNotNull { it.configuration as? Xpp3Dom }
}

/**
 * The directory both goals work in, given as the `kensa.output.root` the test JVMs see. An explicit
 * [configured] root wins; otherwise the one the project already gives Surefire or Failsafe, so the
 * goals look where the JVMs write; otherwise the build directory.
 */
internal fun resolveOutputRoot(configured: File?, project: MavenProject, settings: TestPluginSettings, log: SiteAssemblerLogger): File {
    val inPlugins = settings.outputRoots.map { File(it).let { f -> if (f.isAbsolute) f else File(project.basedir, it) } }
    return when {
        configured != null -> configured.also {
            if (inPlugins.any { it != configured }) {
                log.warn("Kensa: systemPropertyVariables sets kensa.output.root to ${inPlugins.joinToString()} but the Kensa goal uses $configured. The test JVMs write to the former, so the report will not be merged.")
            }
        }
        inPlugins.size == 1 -> inPlugins.single()
        inPlugins.size > 1 -> File(project.build.directory).also {
            log.warn("Kensa: Surefire and Failsafe set different kensa.output.root values (${inPlugins.joinToString()}). Give each a prepare-forked-output execution with its own <outputRoot>; using $it.")
        }
        else -> File(project.build.directory)
    }
}

internal fun bundleDirOf(root: File): File = File(root, KENSA_OUTPUT_DIR)

internal fun isMergeConfigured(project: MavenProject, session: MavenSession): Boolean =
    session.goals.any { it.endsWith(MERGE_GOAL) } ||
        project.buildPlugins.any { plugin -> plugin.artifactId == "kensa-maven-plugin" && plugin.executions.any { MERGE_GOAL in it.goals } }
