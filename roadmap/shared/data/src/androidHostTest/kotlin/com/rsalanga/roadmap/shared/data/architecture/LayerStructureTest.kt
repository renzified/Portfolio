package com.rsalanga.roadmap.shared.data.architecture

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MVVM-O1 – O5 (knowledgebase/pattern/compose/mvvm, chapter 15) for `:roadmap:shared:domain` and
 * `:roadmap:shared:data`, checked on every `./gradlew test`. JVM-only (java.io), so it lives in
 * androidHostTest rather than commonTest.
 */
class LayerStructureTest {

    private val domain = File("../domain/src/commonMain/kotlin/com/rsalanga/roadmap/shared/domain")
    private val data = File("src/commonMain/kotlin/com/rsalanga/roadmap/shared/data")
    private val topLevelType = Regex(
        """^(?:(?:internal|public|data|sealed|enum|value|abstract|open|expect|fun)\s+)*""" +
            """(?:class|interface|object)\s+(\w+)"""
    )

    private fun files(root: File) = root.walk().filter { it.extension == "kt" }.toList()

    private fun path(root: File, file: File) = file.relativeTo(root).invariantSeparatorsPath

    private fun types(file: File) = file.readLines().mapNotNull {
        topLevelType.find(it)?.groupValues?.get(1)
    }

    private fun assertNone(violations: List<String>) = assertTrue(
        "Violations:\n" + violations.joinToString("\n") { "  $it" },
        violations.isEmpty()
    )

    @Test
    fun `source trees exist`() {
        assertTrue(domain.absolutePath, domain.isDirectory)
        assertTrue(data.absolutePath, data.isDirectory)
    }

    @Test
    fun `every top-level type has its own file`() = assertNone(
        (files(domain) + files(data)).flatMap { file ->
            types(file).filter {
                it != file.nameWithoutExtension
            }.map { "${file.name} declares $it" }
        }
    )

    @Test
    fun `domain areas hold only model, repository and usecase packages`() = assertNone(
        files(domain).map { path(domain, it) }
            .filterNot { it.startsWith("common/") }
            .filterNot { Regex("""^\w+/(model|repository|usecase)/\w+\.kt$""").matches(it) }
            .map { "$it is outside model/, repository/ or usecase/" }
    )

    @Test
    fun `domain packages hold the matching kind of type`() = assertNone(
        files(domain).flatMap { file ->
            val p = path(domain, file)
            types(file).mapNotNull { name ->
                when {
                    name.endsWith("UseCase") && "/usecase/" !in p -> "$p: $name belongs in usecase/"

                    name.endsWith(
                        "Repository"
                    ) && "/repository/" !in p -> "$p: $name belongs in repository/"

                    "/usecase/" in p && !name.endsWith("UseCase") -> "$p: $name is not a use case"

                    "/repository/" in p && !name.endsWith(
                        "Repository"
                    ) -> "$p: $name is not a repository"

                    else -> null
                }
            }
        }
    )

    @Test
    fun `data models and data sources sit in remote, local or mapper`() = assertNone(
        files(data).flatMap { file ->
            val p = path(data, file)
            val misplaced = when {
                file.name.endsWith("Mappers.kt") -> "/mapper/" !in p

                else -> types(file).any { name ->
                    val remote = name.endsWith("Dto") || name.endsWith("RemoteDataSource")
                    val local =
                        name.endsWith("Entity") || name.endsWith("Dao") || name.endsWith("Database")
                    (remote && "/remote/" !in p) || (local && "/local/" !in p)
                }
            }
            if (misplaced) listOf("$p is in the wrong sub-package") else emptyList()
        }
    )

    @Test
    fun `repository implementations sit at the root of their data area`() = assertNone(
        files(data).filter { it.name.endsWith("RepositoryImpl.kt") }
            .map { path(data, it) }
            .filterNot { Regex("""^\w+/\w+\.kt$""").matches(it) }
            .map { "$it should be directly in data/<area>/" }
    )
}
