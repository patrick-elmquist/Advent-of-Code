package day.util

import day.Challenge
import day.DayOfEvent
import java.io.File

object Files {
    private const val DEFAULT_ROOT = "./"
    private const val PATH_RESOURCES = "inputs/%d/day%s/"
    private const val FILENAME_FORMAT_INPUT = "input-day-%s.txt"
    private const val FILENAME_FORMAT_TEST = "test-day-%s-%d.txt"
    private const val FILENAME_PROPERTIES = "local.properties"

    fun propertiesFile(): File = File(FILENAME_PROPERTIES)

    fun inputFile(challenge: Challenge, root: String? = null): File =
        File("${root ?: DEFAULT_ROOT}${resolvePath(challenge)}/${resolveInputFile(challenge)}")

    fun testFile(challenge: Challenge, n: Int, root: String? = null): File =
        File("${root ?: DEFAULT_ROOT}${resolvePath(challenge)}/${resolveTestFile(challenge, n)}")
            .also { file ->
                // Test files are read while the day is being declared, before
                // the input is fetched. Scaffold only on a day's first run.
                if (!inputFile(challenge, root).exists()) {
                    file.parentFile.mkdirs()
                    file.createNewFile()
                }
            }

    fun isNonEmpty(file: File): Boolean =
        file.exists() && file.isFile && file.length() > 0L

    private fun resolvePath(challenge: Challenge) =
        PATH_RESOURCES.format(challenge.year.number, challenge.day.zeroPad())

    private fun resolveInputFile(challenge: Challenge) =
        FILENAME_FORMAT_INPUT.format(challenge.day.zeroPad())

    private fun resolveTestFile(challenge: Challenge, n: Int) =
        FILENAME_FORMAT_TEST.format(challenge.day.zeroPad(), n)

    private fun DayOfEvent.zeroPad(length: Int = 2) =
        number.toString().padStart(length = length, padChar = '0')
}

