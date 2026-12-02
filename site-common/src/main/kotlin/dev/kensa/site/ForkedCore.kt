package dev.kensa.site

import java.io.File
import java.util.zip.ZipFile

object ForkedCore {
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
