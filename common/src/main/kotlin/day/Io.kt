package day

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.java.Java
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

private const val DEFAULT_ROOT = "./"
private const val YEAR = 2023
private const val PATH_RESOURCES = "inputs/$YEAR/day%s/"
private const val URL_FORMAT_INPUT = "https://adventofcode.com/$YEAR/day/%d/input"
private const val FILENAME_FORMAT_INPUT = "input-day-%s.txt"
private const val FILENAME_FORMAT_TEST = "test-day-%s-%d.txt"
private const val FILENAME_PROPERTIES = "local.properties"
private const val PROPERTY_KEY_SESSION = "session"

fun inputFileFor(day: Int): File =
    inputFileFor(day = day, root = DEFAULT_ROOT)

fun inputFileFor(day: Int, root: String): File =
    File("$root${resolvePath(day)}/${resolveInputFile(day)}")

fun testFileFor(day: Int, n: Int): File =
    testFileFor(day = day, n = n, root = DEFAULT_ROOT)

fun testFileFor(day: Int, n: Int, root: String): File =
    File("$root${resolvePath(day)}/${resolveTestFile(day, n)}")

suspend fun makeSureInputFileIsAvailable(day: Int): Boolean {
    val filename = resolveInputFile(day)
    val inputFile = File("$DEFAULT_ROOT${resolvePath(day)}/$filename")
    if (inputFile.isNonEmptyFile) {
        return true
    } else {
        println("Fetching $filename")
    }
    val session = readSessionFromProperties()
    if (session == null) {
        println("Could not find session data")
        return false
    }
    val client = HttpClient(Java) {
        install(Logging) {
            level = LogLevel.NONE
        }
    }
    val response = client.get(URL_FORMAT_INPUT.format(day)) {
        header("Cookie", "session=$session")
    }
    if (response.status == HttpStatusCode.NotFound) {
        println("404 - Challenge input is not available yet")
        // Creating a dummy file to be able to run the prepared day when empty
        withContext(Dispatchers.IO) {
            inputFile.createNewFile()
        }
        return true
    }
    inputFile.writeBytes(response.body<ByteArray>())
    return true
}

private fun resolveInputFile(day: Int) = FILENAME_FORMAT_INPUT.format(day.zeroPad())

private fun readSessionFromProperties(): String? {
    val propertiesFile = File(FILENAME_PROPERTIES)
    return if (propertiesFile.isNonEmptyFile) {
        propertiesFile.inputStream().use { reader ->
            Properties().apply { load(reader) }.getProperty(PROPERTY_KEY_SESSION)
        }
    } else {
        println("Could not find local.properties file")
        null
    }
}

private fun resolvePath(day: Int) = PATH_RESOURCES.format(day.zeroPad())

private fun resolveTestFile(day: Int, n: Int) = FILENAME_FORMAT_TEST.format(day.zeroPad(), n)

private val File.isNonEmptyFile: Boolean
    get() = with(this) { exists() && isFile && length() > 0L }

private fun Int.zeroPad(length: Int = 2) = toString().padStart(length = length, padChar = '0')

