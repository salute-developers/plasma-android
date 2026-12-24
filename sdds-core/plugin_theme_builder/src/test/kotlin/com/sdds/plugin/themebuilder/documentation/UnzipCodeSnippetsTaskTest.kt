package com.sdds.plugin.themebuilder.documentation

import org.gradle.api.GradleException
import org.gradle.testfixtures.ProjectBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class UnzipCodeSnippetsTaskTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `run распаковывает только sdds documentation файлы из артефактов`() {
        val project = ProjectBuilder.builder()
            .withProjectDir(temporaryFolder.newFolder("project"))
            .build()
        val task = project.tasks.create("unzipDocs", UnzipCodeSnippetsTask::class.java)
        val artifact = createJar(
            "docs.jar",
            "META-INF/sdds-docs/assets/examples/kotlin/Sample.kt" to "kotlin sample",
            "META-INF/sdds-docs/meta/samples.json" to "[]",
            "META-INF/other/Ignored.kt" to "ignored",
        )
        val output = temporaryFolder.newFolder("output")
        task.docsArtifacts.from(artifact)
        task.snippetsOutDir.set(output)

        task.run()

        assertEquals(
            "kotlin sample",
            output.resolve("assets/examples/kotlin/Sample.kt").readText(),
        )
        assertEquals("[]", output.resolve("meta/samples.json").readText())
        assertTrue(!output.resolve("META-INF/other/Ignored.kt").exists())
        assertTrue(!output.resolve("Ignored.kt").exists())
    }

    @Test
    fun `run пропускает корневую директорию документации`() {
        val project = ProjectBuilder.builder()
            .withProjectDir(temporaryFolder.newFolder("project"))
            .build()
        val task = project.tasks.create("unzipDocs", UnzipCodeSnippetsTask::class.java)
        val artifact = createJar(
            "root-dir.jar",
            "META-INF/sdds-docs/" to "",
            "META-INF/sdds-docs/assets/" to "",
            "META-INF/sdds-docs/assets/kotlin/Sample.kt" to "sample",
        )
        val output = temporaryFolder.newFolder("output")
        task.docsArtifacts.from(artifact)
        task.snippetsOutDir.set(output)

        task.run()

        assertEquals("sample", output.resolve("assets/kotlin/Sample.kt").readText())
    }

    @Test
    fun `run отклоняет записи выходящие за пределы выходной директории`() {
        val project = ProjectBuilder.builder()
            .withProjectDir(temporaryFolder.newFolder("project"))
            .build()
        val task = project.tasks.create("unzipDocs", UnzipCodeSnippetsTask::class.java)
        val artifact = createJar(
            "zip-slip.jar",
            "META-INF/sdds-docs/../../evil.txt" to "evil",
        )
        // Два перехода вверх из output должны попадать внутрь temporaryFolder.root, где проверяется evil.txt
        val output = temporaryFolder.newFolder("nested", "output")
        task.docsArtifacts.from(artifact)
        task.snippetsOutDir.set(output)

        val error = runCatching { task.run() }.exceptionOrNull()

        assertTrue(error is GradleException)
        assertTrue(!temporaryFolder.root.resolve("evil.txt").exists())
        assertTrue(!output.resolve("evil.txt").exists())
    }

    @Test
    fun `run принимает избыточные точки в путях записей`() {
        val project = ProjectBuilder.builder()
            .withProjectDir(temporaryFolder.newFolder("project"))
            .build()
        val task = project.tasks.create("unzipDocs", UnzipCodeSnippetsTask::class.java)
        val artifact = createJar(
            "dot-segments.jar",
            "META-INF/sdds-docs/./assets/kotlin/Sample.kt" to "sample",
            "META-INF/sdds-docs/assets/./extra.txt" to "extra",
        )
        val output = temporaryFolder.newFolder("output")
        task.docsArtifacts.from(artifact)
        task.snippetsOutDir.set(output)

        task.run()

        assertEquals("sample", output.resolve("assets/kotlin/Sample.kt").readText())
        assertEquals("extra", output.resolve("assets/extra.txt").readText())
    }

    @Test
    fun `run отклоняет записи с обратными слэшами выходящие за пределы выходной директории`() {
        val project = ProjectBuilder.builder()
            .withProjectDir(temporaryFolder.newFolder("project"))
            .build()
        val task = project.tasks.create("unzipDocs", UnzipCodeSnippetsTask::class.java)
        val artifact = createJar(
            "zip-slip-backslash.jar",
            "META-INF/sdds-docs/..\\..\\evil.txt" to "evil",
        )
        // После нормализации обратных слэшей путь тоже содержит два перехода вверх из output
        val output = temporaryFolder.newFolder("nested", "output")
        task.docsArtifacts.from(artifact)
        task.snippetsOutDir.set(output)

        val error = runCatching { task.run() }.exceptionOrNull()

        assertTrue(error is GradleException)
        assertTrue(error?.message.orEmpty().contains("invalid relative path"))
        assertTrue(!temporaryFolder.root.resolve("evil.txt").exists())
        assertTrue(!output.resolve("evil.txt").exists())
    }

    private fun createJar(name: String, vararg entries: Pair<String, String>): File =
        temporaryFolder.newFile(name).also { file ->
            ZipOutputStream(file.outputStream()).use { output ->
                entries.forEach { (path, content) ->
                    output.putNextEntry(ZipEntry(path))
                    output.write(content.toByteArray())
                    output.closeEntry()
                }
            }
        }
}
