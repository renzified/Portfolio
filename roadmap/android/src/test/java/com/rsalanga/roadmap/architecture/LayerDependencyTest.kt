package com.rsalanga.roadmap.architecture

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MVVM-A1: UI code depends on the domain interfaces, never on `:roadmap:shared:data`. The app
 * module has to depend on `:data` to load its Koin module, so the compiler can't stop a screen
 * from importing a `RepositoryImpl`; this test does. Only the composition root (the
 * Application class, and `di/` once it exists) may import the data layer.
 */
class LayerDependencyTest {

    private val root = File("src/main/java/com/rsalanga/roadmap")
    private val compositionRoot = setOf("RoadmapApplication.kt")

    @Test
    fun `only the composition root imports the data layer`() {
        val violations = root.walk()
            .filter { it.extension == "kt" }
            .filterNot { it.name in compositionRoot || it.relativeTo(root).path.startsWith("di") }
            .flatMap { file ->
                file.readLines()
                    .filter { it.startsWith("import com.rsalanga.roadmap.shared.data.") }
                    .map { "${file.relativeTo(root)} -> ${it.removePrefix("import ")}" }
            }
            .toList()
        assertTrue(
            "Forbidden imports:\n" + violations.joinToString("\n") {
                "  $it"
            },
            violations.isEmpty()
        )
    }
}
