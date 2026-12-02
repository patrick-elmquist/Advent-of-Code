package day.util

import org.junit.jupiter.api.io.TempDir
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isNull
import java.io.File
import kotlin.test.Test

class PropertiesTest {
    @TempDir
    lateinit var directory: File

    @Test
    fun `prefers the project properties file`() {
        val project = file("project.properties", "session=project")
        file(".gradle/local.properties", "session=home")

        expectThat(
            Properties.getProperty(Properties.Key.Session, project, directory),
        ).isEqualTo("project")
    }

    @Test
    fun `uses home properties when project file is missing or empty`() {
        val missing = File(directory, "missing.properties")
        val empty = file("empty.properties", "")
        file(".gradle/local.properties", "session=home")

        expectThat(
            Properties.getProperty(Properties.Key.Session, missing, directory),
        ).isEqualTo("home")
        expectThat(
            Properties.getProperty(Properties.Key.Session, empty, directory),
        ).isEqualTo("home")
    }

    @Test
    fun `does not fall back when the selected file lacks the property`() {
        val project = file("project.properties", "another=value")
        file(".gradle/local.properties", "session=home")

        expectThat(
            Properties.getProperty(Properties.Key.Session, project, directory),
        ).isNull()
    }

    @Test
    fun `returns null when no nonempty file exists`() {
        val missing = File(directory, "missing.properties")
        file(".gradle/local.properties", "")

        expectThat(
            Properties.getProperty(Properties.Key.Session, missing, directory),
        ).isNull()
    }

    private fun file(name: String, contents: String): File =
        File(directory, name).apply {
            parentFile.mkdirs()
            writeText(contents)
        }
}
