package day.implementation

import day.Part

interface Implementation {
    val parts: List<Part>
    val hasTests: Boolean
}
