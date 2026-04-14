package com.cowoker.agent.util

import java.io.File

fun resolveFilePath(path: String): File {
    val workingDir = File(System.getProperty("user.dir"))

    // 절대경로 탐색
    val directFile = File(path)
    if (directFile.exists()) {
        return directFile.canonicalFile
    }

    // 상대 경로 탐색
    val trimmedPath = path.trimStart('/')
    if (trimmedPath != path) {
        val relativeFile = File(workingDir, trimmedPath)
        if (relativeFile.exists()) {
            return relativeFile.canonicalFile
        }
    }

    return File(workingDir, path).canonicalFile
}

fun walkDirectory(dir: File, base: File): List<String> {
    val entries = dir.listFiles() ?: return emptyList()
    val files = mutableListOf<String>()
    for (entry in entries) {
        val relativePath = entry.relativeTo(base).path
        if (entry.isDirectory && !shouldExclude(relativePath)) {
            files.add("$relativePath/")
            files.addAll(walkDirectory(entry, base))
        } else {
            files.add(relativePath)
        }
    }
    return files
}

private fun shouldExclude(path: String): Boolean {
    val excludedDirs = setOf(".git", ".devenv", "build", "node_modules", ".idea")
    return excludedDirs.any { path.startsWith(it) || path.contains("/$it/") }
}
