package com.rsalanga.knowledgebase.fragment.mvvm.architecture

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FMVVM-O1 – O5: the domain and data file structure, checked on every `./gradlew test`.
 * See docs/15-domain-and-data-structure.md.
 */
class LayerStructureTest {

    private val root = File("src/main/java/com/rsalanga/knowledgebase/fragment/mvvm")
    private val topLevelType = Regex(
        """^(?:(?:internal|public|data|sealed|enum|value|abstract|open|fun)\s+)*""" +
            """(?:class|interface|object)\s+(\w+)"""
    )

    private fun files(dir: String) = File(root, dir).walk().filter { it.extension == "kt" }.toList()

    private fun path(file: File) = file.relativeTo(root).invariantSeparatorsPath

    private fun types(file: File) = file.readLines().mapNotNull {
        topLevelType.find(it)?.groupValues?.get(1)
    }

    private fun assertNone(violations: List<String>) = assertTrue(
        "Violations:\n" + violations.joinToString("\n") {
            "  $it"
        },
        violations.isEmpty()
    )

    @Test
    fun `every top-level type has its own file`() = assertNone(
        (files("domain") + files("data")).flatMap { file ->
            types(file).filter {
                it != file.nameWithoutExtension
            }.map { "${path(file)} declares $it" }
        }
    )

    @Test
    fun `domain areas hold only model, repository and usecase packages`() = assertNone(
        files("domain").map(::path)
            .filterNot { it.startsWith("domain/common/") }
            .filterNot { Regex("""^domain/\w+/(model|repository|usecase)/\w+\.kt$""").matches(it) }
            .map { "$it is outside model/, repository/ or usecase/" }
    )

    @Test
    fun `domain packages hold the matching kind of type`() = assertNone(
        files("domain").flatMap { file ->
            val p = path(file)
            types(file).mapNotNull { name ->
                when {
                    name.endsWith("UseCase") && "/usecase/" !in p -> "$p: $name belongs in usecase/"

                    name.endsWith(
                        "Repository"
                    ) && "/repository/" !in p -> "$p: $name belongs in repository/"

                    "/usecase/" in p && !name.endsWith("UseCase") -> "$p: $name is not a use case"

                    else -> null
                }
            }
        }
    )

    @Test
    fun `data models and data sources sit in remote, local or mapper`() = assertNone(
        files("data").flatMap { file ->
            val p = path(file)
            val misplaced = when {
                file.name.endsWith("Mappers.kt") -> "/mapper/" !in p

                else -> types(file).any { name ->
                    val remote = name.endsWith("Dto") || name.endsWith("RemoteDataSource")
                    val local = name.endsWith("Entity") || name.endsWith("Dao")
                    (remote && "/remote/" !in p) || (local && "/local/" !in p)
                }
            }
            if (misplaced) listOf("$p is in the wrong sub-package") else emptyList()
        }
    )

    @Test
    fun `repository implementations sit at the root of their data area`() = assertNone(
        files("data").filter {
            it.name.endsWith("RepositoryImpl.kt") ||
                it.name.endsWith("Repository.kt")
        }
            .map(::path)
            .filterNot { Regex("""^data/\w+/\w+\.kt$""").matches(it) }
            .map { "$it should be directly in data/<area>/" }
    )
}
