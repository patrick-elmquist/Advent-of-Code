package util

import java.util.Properties

object Properties {

    fun getProperty(key: Key): String? {
        val propertiesFile = Files.propertiesFile()
        return if (Files.isNonEmpty(propertiesFile)) {
            propertiesFile.inputStream().use { reader ->
                Properties().apply { load(reader) }.getProperty(key.value)
            }
        } else {
            println("Could not find local.properties file")
            null
        }
    }

    enum class Key(val value: String) {
        Session("session")
    }
}