package dev.kensa.maven

import org.apache.maven.execution.MavenSession
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * What the prepare goal tells the lifecycle participant. The two can live in different class
 * loaders, so the shared state holds only JDK types, in the repository session's data map.
 */
internal object ForkedSession {
    private const val EXTENSION = "dev.kensa.maven.forked.extension"
    private const val PREPARED = "dev.kensa.maven.forked.prepared"

    fun markExtensionActive(session: MavenSession) {
        session.repositorySession.data.set(EXTENSION, null, true)
    }

    fun isExtensionActive(session: MavenSession): Boolean = session.repositorySession.data.get(EXTENSION) == true

    fun register(session: MavenSession, bundleDir: File, classpath: List<String>) {
        prepared(session)[bundleDir.absolutePath] = classpath
    }

    fun forget(session: MavenSession, bundleDir: File) {
        prepared(session).remove(bundleDir.absolutePath)
    }

    fun registered(session: MavenSession): Map<String, List<String>> = prepared(session).toMap()

    @Suppress("UNCHECKED_CAST")
    private fun prepared(session: MavenSession): MutableMap<String, List<String>> {
        val data = session.repositorySession.data
        while (true) {
            (data.get(PREPARED) as? MutableMap<String, List<String>>)?.let { return it }
            data.set(PREPARED, null, ConcurrentHashMap<String, List<String>>())
        }
    }
}
