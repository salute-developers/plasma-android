@file:Suppress(
    "NestedBlockDepth",
    "UndocumentedPublicClass",
    "UndocumentedPublicFunction",
    "UndocumentedPublicProperty",
)

package com.sdds.plugin.themebuilder.documentation

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File
import java.util.zip.ZipFile

abstract class UnzipCodeSnippetsTask : DefaultTask() {

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val docsArtifacts: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val snippetsOutDir: DirectoryProperty

    @TaskAction
    fun run() {
        val snippetsOut = snippetsOutDir.asFile.get()

        snippetsOut.mkdirs()

        docsArtifacts.files.forEach { artifact ->
            extractFromArtifact(artifact, snippetsOut)
        }

        logger.lifecycle(
            "Extracted docs snippets from ${docsArtifacts.files.size} artifact(s) into ${project.relativePath(
                snippetsOut,
            )}",
        )
    }

    private fun extractFromArtifact(
        artifact: File,
        snippetsOut: File,
    ) {
        ZipFile(artifact).use { zip ->
            zip.entries().asSequence()
                .filter { it.name.startsWith(DOCS_PREFIX) }
                .forEach { entry ->
                    val relative = entry.name.removePrefix(DOCS_PREFIX)
                    if (relative.isEmpty()) return@forEach
                    val target = checkedTarget(snippetsOut, relative, entry.name, "Documentation snippet")

                    if (entry.isDirectory) {
                        target.mkdirs()
                    } else {
                        target.parentFile.mkdirs()
                        zip.getInputStream(entry).use { input ->
                            target.outputStream().use(input::copyTo)
                        }
                    }
                }
        }
    }

    private companion object {
        const val DOCS_PREFIX = "META-INF/sdds-docs/"
    }
}
