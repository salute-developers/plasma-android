package com.sdds.plugin.themebuilder.documentation

import org.gradle.api.GradleException
import java.io.File

/**
 * Validates documentation entry paths before they are used for file system access.
 *
 * Accepts only paths relative to an extraction root, so that archive entries cannot resolve outside it (Zip Slip).
 * Backslashes are treated as separators before splitting, otherwise `..\..\evil` looks like a single legal segment
 * and escapes the root on Windows. Redundant `.` segments are dropped instead of failing the build.
 *
 * @param path Path relative to an extraction root, as declared by an archive entry or documentation source.
 * @param description Origin of [path], used in the failure message.
 * @return Normalized path built from non-empty relative segments other than `.`.
 */
internal fun normalizeRelativePath(path: String, description: String): String {
    val normalized = path.replace('\\', '/')
    val segments = normalized.split('/').filter(String::isNotEmpty).filterNot { it == CURRENT_DIR_SEGMENT }
    if (normalized.startsWith("/") || segments.isEmpty() || segments.any { it == PARENT_DIR_SEGMENT }) {
        throw GradleException("$description has an invalid relative path: $path")
    }
    return segments.joinToString("/")
}

/**
 * Resolves [relativePath] inside [root], rejecting anything that escapes it.
 *
 * Both [root] and the result are canonicalized, so symlinks are resolved and a link pointing outside [root]
 * is rejected as well.
 *
 * @param root Extraction root that must contain the result.
 * @param relativePath Path to resolve, validated by [normalizeRelativePath].
 * @param source Exact origin of [relativePath], used in the failure message.
 * @param description What is being resolved, used in the failure message.
 * @return Canonical file located inside [root].
 */
internal fun checkedTarget(
    root: File,
    relativePath: String,
    source: String,
    description: String = "Documentation entry",
): File {
    val rootDir = root.canonicalFile
    val target = File(rootDir, normalizeRelativePath(relativePath, "$description '$source'")).canonicalFile
    if (!target.path.startsWith(rootDir.path + File.separator)) {
        throw GradleException("$description '$source' escapes the extraction root '${rootDir.path}'")
    }
    return target
}

private const val CURRENT_DIR_SEGMENT = "."

private const val PARENT_DIR_SEGMENT = ".."
