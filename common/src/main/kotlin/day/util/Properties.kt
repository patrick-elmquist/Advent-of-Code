package day.util

import java.io.File
import java.util.Properties

object Properties {

    fun getProperty(key: Key): String? = getProperty(
        key,
        Files.propertiesFile(),
        File(System.getProperty("user.home"))
    )

    internal fun getProperty(key: Key, projectFile: File, home: File): String? {
        val propertiesFile = listOf(
            projectFile,
            File(home, ".gradle/local.properties")
        ).firstOrNull(Files::isNonEmpty)
        return if (propertiesFile != null) {
            propertiesFile.inputStream().use { reader ->
                Properties().apply { load(reader) }.getProperty(key.value)
            }
        } else {
            println("Could util.not find local.properties in project or ~/.gradle folder")
            null
        }
    }

    enum class Key(val value: String) {
        Session("session")
    }
}