package day.util

import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PropertiesTest {
    @TempDir
    lateinit var directory: File

    @Test
    fun `prefers the project properties file`() {
        val project = file("project.properties", "session=project")
        file(".gradle/local.properties", "session=home")

        assertEquals("project", Properties.getProperty(Properties.Key.Session, project, directory))
    }

    @Test
    fun `uses home properties when project file is missing or empty`() {
        val missing = File(directory, "missing.properties")
        val empty = file("empty.properties", "")
        file(".gradle/local.properties", "session=home")

        assertEquals("home", Properties.getProperty(Properties.Key.Session, missing, directory))
        assertEquals("home", Properties.getProperty(Properties.Key.Session, empty, directory))
    }

    @Test
    fun `does not fall back when the selected file lacks the property`() {
        val project = file("project.properties", "another=value")
        file(".gradle/local.properties", "session=home")

        assertNull(Properties.getProperty(Properties.Key.Session, project, directory))
    }

    @Test
    fun `returns null when no nonempty file exists`() {
        val missing = File(directory, "missing.properties")
        file(".gradle/local.properties", "")

        assertNull(Properties.getProperty(Properties.Key.Session, missing, directory))
    }

    private fun file(name: String, contents: String): File =
        File(directory, name).apply {
            parentFile.mkdirs()
            writeText(contents)
        }
}
