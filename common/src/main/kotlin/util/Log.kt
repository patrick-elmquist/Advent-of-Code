@file:Suppress("NOTHING_TO_INLINE", "unused")

package util

import ext.minMax
import geometry.Vec2i


var loggingEnabled = true

fun stop(): Nothing = error("Manual break, remove stop() to proceed")

/**
 * Abuse the util.not operator fun for quick logging
 * If you are reading this, for the love geometry.of god, don't use this in production code
 * Example : !"Log this"
 */
inline operator fun String.not() {
    if (loggingEnabled) println(this)
}

/** Logs and returns the receiver. Label is optional: x.out("x") -> "x: 42" */
inline fun <T> T.out(label: String? = null): T {
    log(if (label == null) toString() else "$label: $this")
    return this
}

/** Logs each element on its own line, returns the receiver. */
inline fun <T, I : Iterable<T>> I.outEach(label: String? = null): I {
    if (label != null) log("$label:")
    forEach { log("  $it") }
    return this
}

/** Logs a derived value (e.g. size) but returns the receiver untouched. */
inline fun <T> T.outOf(label: String? = null, transform: (T) -> Any?): T {
    transform(this).out(label)
    return this
}

inline fun out(vararg items: Any?) {
    items.joinToString().out()
}

fun log(msg: Any) {
    if (loggingEnabled) println("$msg")
}

class MermaidBuilder(private val type: String) {
    private val builder = StringBuilder(type).appendLine()
    private val rows = mutableListOf<String>()
    private val indent = "    "
    fun addRow(vararg items: String) {
        val line = items.joinToString(separator = " --> ", prefix = indent)
        rows += line
    }

    fun build(): String {
        return buildString {
            appendLine(type)
            rows.sorted().forEach { appendLine(it) }
        }
    }

    override fun toString(): String = build()
}

fun printMermaidGraph(type: String = "stateDiagram-v2", block: MermaidBuilder.() -> Unit) {
    val scope = MermaidBuilder(type)
    scope.apply(block)
    log(scope.build())
}

fun <T> Map<Vec2i, T>.print(
    width: IntRange? = null,
    height: IntRange? = null,
    block: (Vec2i, T?) -> Any? = { _, c -> c },
): String {
    val builder = StringBuilder()
    val xRange = width ?: minMax { it.key.x }
    val yRange = height ?: minMax { it.key.y }
    for (y in yRange) {
        for (x in xRange) {
            val point = Vec2i(x, y)
            if (loggingEnabled) {
                val char = block(point, get(point))
                print(char)
                builder.append(char)
            }
        }
        if (loggingEnabled) {
            println()
            builder.appendLine()
        }
    }
    return builder.toString()
}

fun <T> Map<Vec2i, T>.printPadded(
    width: IntRange? = null,
    height: IntRange? = null,
    block: (Vec2i, T?) -> String,
) {
    val xRange = width ?: minMax { it.key.x }
    val yRange = height ?: minMax { it.key.y }
    print("    ")
    for (x in xRange) {
        print(" $x ".padEnd(6))
    }
    println()
    for (y in yRange) {
        print(" $y:".padStart(4))
        for (x in xRange) {
            val point = Vec2i(x, y)
            if (loggingEnabled) {
                print(block(point, get(point)))
            }
        }
        if (loggingEnabled) {
            println()
        }
    }
}

/**
 * Generate the output needed for rendering a graph in Graphviz
 * ```
 *   brew install graphviz
 *   dot -Tpdf graph.dot -o graph.pdf && open graph.pdf
 * ```
 */
fun exportDirectedDot(edges: List<Pair<String, String>>, outputPath: String = "graph.dot", copyToClipboard: Boolean = true) {
    val edgeSet = edges.toSet()
    val visited = mutableSetOf<Pair<String, String>>()

    val dot = buildString {
        appendLine("digraph G {")
        appendLine("  rankdir=TB;") // Top-to-bottom like Mermaid stateDiagram-v2 (use LR for left-to-right)
        appendLine("  node [shape=box, style=\"rounded,filled\", fillcolor=\"#eef4ff\", fontname=\"Menlo\", fontsize=10];")
        appendLine("  edge [color=\"#66666699\", arrowsize=0.7];")

        for ([a, b] in edgeSet) {
            if ((a to b) in visited) continue
            if ((b to a) in edgeSet) {
                appendLine("  \"$a\" -> \"$b\" [dir=both];")
                visited += (a to b)
                visited += (b to a)
            } else {
                appendLine("  \"$a\" -> \"$b\";")
                visited += (a to b)
            }
        }
        appendLine("}")
    }

    out(dot)
    if (copyToClipboard) {
        ProcessBuilder("pbcopy").start().apply {
            outputStream.bufferedWriter().use { it.write(dot) }
            waitFor()
            out("copied to clipboard")
        }
    }
}
