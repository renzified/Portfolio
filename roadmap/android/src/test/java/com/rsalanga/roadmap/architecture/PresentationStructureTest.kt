package com.rsalanga.roadmap.architecture

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MVVM-U2 / U4 / U7 (knowledgebase/pattern/compose/mvvm, chapter 14), checked on every
 * `./gradlew test`:
 * - every `XViewModel`, `XUiState`, `XRoute` and `XScreen` lives in a file named after it;
 * - a destination never imports a sibling destination or another area;
 * - `core/designsystem/` never imports `feature/` or domain types.
 */
class PresentationStructureTest {

    private val base = "com.rsalanga.roadmap"
    private val root = File("src/main/java/com/rsalanga/roadmap")
    private val declaration = Regex(
        """^(?:(?:internal|public|data|sealed|abstract|open)\s+)*""" +
            """(?:class|interface|fun)\s+(\w+(?:ViewModel|UiState|Route|Screen))\b"""
    )

    private fun files(dir: String) = File(root, dir).walk().filter { it.extension == "kt" }.toList()

    private fun packageOf(file: File) = file.readLines().first { it.startsWith("package ") }
        .removePrefix("package ").trim()

    private fun imports(file: File) = file.readLines()
        .filter { it.startsWith("import ") }
        .map { it.removePrefix("import ").trim().substringBeforeLast('.') }

    private fun assertNone(violations: List<String>) = assertTrue(
        "Violations:\n" + violations.joinToString("\n") { "  $it" },
        violations.isEmpty()
    )

    @Test
    fun `source tree has a feature package`() = assertTrue(File(root, "feature").isDirectory)

    @Test
    fun `each ViewModel, UiState, Route and Screen has its own file`() = assertNone(
        listOf("feature", "shell").flatMap(::files).flatMap { file ->
            file.readLines()
                .mapNotNull { declaration.find(it)?.groupValues?.get(1) }
                .filter { it != file.nameWithoutExtension }
                .map { "${file.relativeTo(root)} declares $it" }
        }
    )

    @Test
    fun `destinations never import a sibling destination or another area`() = assertNone(
        files("feature").flatMap { file ->
            val own = packageOf(file)
            val area = own.removePrefix("$base.feature.").substringBefore('.')
            imports(file)
                .filter { it.startsWith("$base.feature.") }
                .filterNot { target ->
                    target.startsWith(own) ||
                        own.startsWith(target) || // flow <-> step
                        own.startsWith(target.removeSuffix(".components")) || // a flow's components
                        target.startsWith("$base.feature.$area.common") ||
                        target.startsWith("$base.feature.section.")
                }
                .map { "${file.relativeTo(root)} -> $it" }
        }
    )

    @Test
    fun `design system knows no feature or domain types`() = assertNone(
        files("core/designsystem").flatMap { file ->
            imports(file)
                .filter { it.startsWith("$base.feature") || it.startsWith("$base.shared.domain") }
                .map { "${file.relativeTo(root)} -> $it" }
        }
    )
}
