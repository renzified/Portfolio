package com.rsalanga.knowledgebase.fragment.mvvm.architecture

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FMVVM-A1: the dependency rule, checked on every `./gradlew test`. In a single Gradle module the
 * compiler can't stop `feature/` from importing `data/`, so this test does. (With separate
 * `:domain` / `:data` modules the build graph enforces it and this test can go.)
 */
class LayerDependencyTest {

    private val root = File("src/main/java/com/rsalanga/knowledgebase/fragment/mvvm")

    private fun importsIn(layer: String): List<Pair<String, String>> = File(root, layer).walk()
        .filter { it.extension == "kt" }
        .flatMap { file ->
            file.readLines()
                .filter { it.startsWith("import ") }
                .map { file.relativeTo(root).path to it.removePrefix("import ").trim() }
        }
        .toList()

    private fun assertNoImports(layers: List<String>, forbidden: (String) -> Boolean) {
        val violations = layers.flatMap(::importsIn).filter { (_, import) -> forbidden(import) }
        assertTrue(
            "Forbidden imports:\n" + violations.joinToString("\n") { (f, i) -> "  $f -> $i" },
            violations.isEmpty()
        )
    }

    @Test
    fun `source tree has the expected layers`() {
        listOf("domain", "data", "feature").forEach { assertTrue(File(root, it).isDirectory) }
    }

    @Test
    fun `domain depends on nothing but Kotlin, coroutines and PagingData`() =
        assertNoImports(listOf("domain")) { import ->
            val allowed = import.startsWith("kotlin.") ||
                import.startsWith("kotlinx.coroutines.") ||
                import.startsWith("com.rsalanga.knowledgebase.fragment.mvvm.domain.") ||
                import == "androidx.paging.PagingData" // FMVVM-D1 listed exception
            !allowed
        }

    @Test
    fun `UI layer never imports the data layer`() =
        assertNoImports(listOf("feature", "shell", "navigation", "catalog")) { import ->
            import.startsWith("com.rsalanga.knowledgebase.fragment.mvvm.data.")
        }

    @Test
    fun `data layer never imports the UI layer`() = assertNoImports(listOf("data")) { import ->
        listOf("feature", "shell", "navigation", "catalog").any {
            import.startsWith("com.rsalanga.knowledgebase.fragment.mvvm.$it.")
        }
    }
}
