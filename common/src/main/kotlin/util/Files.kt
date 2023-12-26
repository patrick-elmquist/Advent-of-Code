package util

import day.Day
import day.Year
import java.io.File

object Files {
    private const val DEFAULT_ROOT = "./"
    private const val PATH_RESOURCES = "inputs/%d/day%s/"
    private const val FILENAME_FORMAT_INPUT = "input-day-%s.txt"
    private const val FILENAME_FORMAT_TEST = "test-day-%s-%d.txt"
    private const val FILENAME_PROPERTIES = "local.properties"

    fun propertiesFile(): File = File(FILENAME_PROPERTIES)

    fun inputFile(year: Year, day: Day, root: String? = null): File =
        File("${root ?: DEFAULT_ROOT}${resolvePath(year, day)}/${resolveInputFile(day)}")

    fun testFile(year: Year, day: Day, n: Int, root: String? = null): File =
        File("${root ?: DEFAULT_ROOT}${resolvePath(year, day)}/${resolveTestFile(day, n)}")

    fun isNonEmpty(file: File): Boolean =
        file.exists() && file.isFile && file.length() > 0L

    private fun resolvePath(year: Year, day: Day) =
        PATH_RESOURCES.format(year.number, day.zeroPad())

    private fun resolveInputFile(day: Day) =
        FILENAME_FORMAT_INPUT.format(day.zeroPad())

    private fun resolveTestFile(day: Day, n: Int) =
        FILENAME_FORMAT_TEST.format(day.zeroPad(), n)

    private fun Day.zeroPad(length: Int = 2) =
        number.toString().padStart(length = length, padChar = '0')
}

