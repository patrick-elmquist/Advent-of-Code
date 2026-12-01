package util

import day.Challenge
import util.Properties.Key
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

object Network {
    private const val URL_FORMAT_INPUT = "https://adventofcode.com/%d/day/%d/input"

    suspend fun fetchInputFile(challenge: Challenge): Result<File> {
        val inputFile = Files.inputFile(challenge)
        if (!inputFile.exists()) {
            // First run of a day, scaffold the files to paste examples into
            inputFile.parentFile.mkdirs()
            Files.testFile(challenge, 1).createNewFile()
        }
        if (Files.isNonEmpty(inputFile)) {
            return Result.success(inputFile)
        } else {
            println("Fetching ${inputFile.name}")
        }
        val session = Properties.getProperty(Key.Session)
            ?: return Result.failure(IllegalStateException("Could not find session data"))

        val client = HttpClient(Java) {
            install(Logging) {
                level = LogLevel.NONE
            }
        }

        val url = URL_FORMAT_INPUT.format(challenge.year.number, challenge.day.number)
        val response = client.get(url) {
            header("Cookie", "session=$session")
        }

        return withContext(Dispatchers.IO) {
            when (response.status) {
                HttpStatusCode.OK -> {
                    inputFile.writeBytes(response.body<ByteArray>())
                    Result.success(inputFile)
                }
                HttpStatusCode.NotFound -> {
                    println("⚠️ 404 - Challenge input is not available yet")
                    println()
                    // Creating a dummy file to be able to run the prepared day when empty
                    inputFile.createNewFile()
                    Result.success(inputFile)
                }
                else -> {
                    println("Unknown error: ${response.status}")
                    Result.failure(IllegalStateException("Unknown error: ${response.status}"))
                }
            }
        }
    }
}
