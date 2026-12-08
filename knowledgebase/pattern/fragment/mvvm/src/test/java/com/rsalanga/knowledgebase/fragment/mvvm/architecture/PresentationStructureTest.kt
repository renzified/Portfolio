package com.rsalanga.knowledgebase.fragment.mvvm.architecture

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FMVVM-U2 / U7: the presentation structure, checked on every `./gradlew test`.
 * - Every `XViewModel`, `XUiState`, `XFragment` and `XScreen` lives in a file named after it.
 * - A destination package never imports a sibling destination. It may import its area's
 *   `common/`, its own parent or child packages and a parent's `components/` (a flow and its
 *   steps), reusable sections in `feature/section/`, and anything outside `feature/`.
 * - `core/designsystem/` never imports `feature/` or `domain/`.
 */
class PresentationStructureTest {

    private val base = "com.rsalanga.knowledgebase.fragment.mvvm"
    private val root = File("src/main/java/com/rsalanga/knowledgebase/fragment/mvvm")
    private val declaration = Regex(
        """^(?:(?:internal|public|data|sealed|abstract|open)\s+)*""" +
            """(?:class|interface|fun)\s+(\w+(?:ViewModel|UiState|Fragment|Screen))\b"""
    )

    private fun files(dir: String) = File(root, dir).walk().filter { it.extension == "kt" }.toList()

    private fun packageOf(file: File) = file.readLines().first { it.startsWith("package ") }
        .removePrefix("package ").trim()

    private fun imports(file: File) = file.readLines()
        .filter { it.startsWith("import $base.") }
        .map { it.removePrefix("import ").trim().substringBeforeLast('.') }

    private fun assertNone(violations: List<String>) = assertTrue(
        "Violations:\n" + violations.joinToString("\n") {
            "  $it"
        },
        violations.isEmpty()
    )

    @Test
    fun `each ViewModel, UiState, Fragment and Screen has its own file`() = assertNone(
        listOf("feature", "catalog", "shell").flatMap(::files).flatMap { file ->
            file.readLines()
                .mapNotNull { declaration.find(it)?.groupValues?.get(1) }
                .filter { it != file.nameWithoutExtension }
                .map { "${file.relativeTo(root)} declares $it" }
        }
    )

    @Test
    fun `destinations never import a sibling destination`() = assertNone(
        files("feature").flatMap { file ->
            val own = packageOf(file)
            val area = own.removePrefix("$base.feature.").substringBefore('.')
            imports(file)
                .filter { it.startsWith("$base.feature.") }
                .filterNot { target ->
                    target.startsWith(own) || own.startsWith(target) || // flow ↔ step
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
                .filter { it.startsWith("$base.feature") || it.startsWith("$base.domain") }
                .map { "${file.relativeTo(root)} -> $it" }
        }
    )
}
