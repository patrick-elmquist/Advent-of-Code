@file:Suppress("unused")

package util

import java.io.File

fun stop(): Nothing = error("Manual break, remove stop() to proceed")

/**
 * Logs "<source expression> = <value>" and returns the value.
 * The expression is read from the call site's source file (hacky).
 * Example: input.lines().size.dbg()  ->  input.lines().size = 42
 */
fun <T> T.dbg(): T {
    val label = callSiteLine()?.let(::labelBeforeDbg)
    log(if (label == null) "$this" else "$label = $this")
    return this
}

/**
 * Logs each argument as "name=value", names are read from the call site.
 * Example: dbg(a, b + 1)  ->  a=1, b + 1=3
 */
fun dbg(vararg items: Any?) {
    val names = callSiteLine()?.let(::dbgArgNames)?.takeIf { it.size == items.size }
    log(
        items.withIndex().joinToString { (i, v) ->
            val name = names?.get(i)
            if (name == null || name.startsWith("\"")) "$v" else "$name=$v"
        },
    )
}

private val sourceCache = mutableMapOf<String, List<String>?>()

private fun callSiteLine(): String? = runCatching {
    val frame = Throwable().stackTrace.first {
        it.className != "util.DbgKt" && !it.className.startsWith("java.")
    }
    val clazz = Class.forName(frame.className)
    val location = clazz.protectionDomain.codeSource.location.path
    val moduleDir = location.substringBefore("/build/")
    val pkg = clazz.packageName.replace('.', '/')
    val path = "$moduleDir/src/main/kotlin/$pkg/${frame.fileName}"
    sourceCache.getOrPut(path) { File(path).takeIf { it.exists() }?.readLines() }
        ?.getOrNull(frame.lineNumber - 1)
}.getOrNull()

private fun labelBeforeDbg(line: String): String? {
    val end = line.lastIndexOf(".dbg()").takeIf { it > 0 } ?: return null
    return line.substring(0, end).trim()
        .replace(Regex("^(val|var)\\s+\\w+\\s*=\\s*"), "")
        .replace(Regex("^\\w+\\s*=\\s*"), "")
        .removePrefix("return ")
        .trim()
        .takeIf { it.isNotEmpty() }
}

private fun dbgArgNames(line: String): List<String>? {
    val start = Regex("(?<![\\w.])dbg\\(").find(line)?.range?.last?.plus(1)
        ?: return null
    val args = mutableListOf<String>()
    val current = StringBuilder()
    var depth = 0
    var inString = false
    var i = start
    while (i < line.length) {
        val c = line[i]
        when {
            inString -> {
                current.append(c)
                if (c == '\\') current.append(line.getOrNull(++i) ?: ' ')
                else if (c == '"') inString = false
            }
            c == '"' -> { inString = true; current.append(c) }
            c in "([{" -> { depth++; current.append(c) }
            c in ")]}" -> {
                if (depth == 0) {
                    args += current.toString().trim()
                    return args
                }
                depth--
                current.append(c)
            }
            c == ',' && depth == 0 -> {
                args += current.toString().trim()
                current.clear()
            }
            else -> current.append(c)
        }
        i++
    }
    return null
}
