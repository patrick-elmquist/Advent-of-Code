package util

import java.io.File

object Files {
    private const val DEFAULT_ROOT = "./"
    private const val PATH_RESOURCES = "inputs/%d/day%s/"
    private const val FILENAME_FORMAT_INPUT = "input-day-%s.txt"
    private const val FILENAME_FORMAT_TEST = "test-day-%s-%d.txt"
    private const val FILENAME_PROPERTIES = "local.properties"

    fun propertiesFile(): File = File(FILENAME_PROPERTIES)

    fun inputFile(year: Int, day: Int, root: String? = null): File =
        File("${root ?: DEFAULT_ROOT}${resolvePath(year, day)}/${resolveInputFile(day)}")

    fun testFile(year: Int, day: Int, n: Int, root: String? = null): File =
        File("${root ?: DEFAULT_ROOT}${resolvePath(year, day)}/${resolveTestFile(day, n)}")

    fun isNonEmpty(file: File): Boolean =
        file.exists() && file.isFile && file.length() > 0L

    private fun resolvePath(year: Int, day: Int) =
        PATH_RESOURCES.format(year, day.zeroPad())

    private fun resolveInputFile(day: Int) =
        FILENAME_FORMAT_INPUT.format(day.zeroPad())

    private fun resolveTestFile(day: Int, n: Int) =
        FILENAME_FORMAT_TEST.format(day.zeroPad(), n)

    private fun Int.zeroPad(length: Int = 2) =
        this.toString().padStart(length = length, padChar = '0')
}

