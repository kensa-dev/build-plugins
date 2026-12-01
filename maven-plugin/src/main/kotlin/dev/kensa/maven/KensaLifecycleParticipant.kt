package dev.kensa.maven

import org.apache.maven.AbstractMavenLifecycleParticipant
import org.apache.maven.execution.MavenSession
import org.slf4j.LoggerFactory
import java.io.File

/**
 * Merges the partial output of forked test JVMs when the build ends, passed or failed. Only loaded
 * when the plugin is declared with `<extensions>true</extensions>`. It is registered in
 * `META-INF/plexus/components.xml` because Maven 3.8 and older do not find a Sisu index there.
 */
class KensaLifecycleParticipant : AbstractMavenLifecycleParticipant() {

    private val log = LoggerFactory.getLogger(KensaLifecycleParticipant::class.java)

    override fun afterProjectsRead(session: MavenSession) {
        ForkedSession.markExtensionActive(session)
    }

    override fun afterSessionEnd(session: MavenSession) {
        ForkedSession.registered(session).forEach { (bundleDir, classpath) ->
            runCatching { ForkedOutputJvm.mergeIfPartial(File(bundleDir), classpath, log) }
                .onFailure { log.warn("Kensa: could not merge the report in $bundleDir: ${it.message}") }
        }
    }
}
