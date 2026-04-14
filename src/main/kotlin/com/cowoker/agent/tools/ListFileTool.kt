package com.cowoker.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import com.cowoker.agent.util.resolveFilePath
import com.cowoker.agent.util.walkDirectory

@Tool("listFile")
@LLMDescription("주어진 경로에서 모든 파일과 디렉터리를 재귀적으로 탐색합니다.")
fun listFiles(
    @LLMDescription("탐색할 디렉터리의 경로")
    path: String
): String {
    require(path.isNotBlank()) { "디렉터리 경로가 비어있습니다." }
    val basePath = resolveFilePath(path)

    if (!basePath.exists()) {
        return "오류: 경로를 찾을 수 없습니다: $path"
    }

    if (!basePath.isDirectory) {
        return "오류: 경로가 디렉토리가 아닙니다: $path"
    }

    if (!basePath.canRead()) {
        return "오류: 디렉터리의 읽기 권한이 없습니다: $path"
    }
    val files = walkDirectory(basePath, basePath)
    return if (files.isEmpty()) {
        "디렉토리에서 파일을 찾을 수 없습니다: $path"
    } else {
        "Found ${files.size} items:\n" + files.sorted().joinToString("\n")
    }
}
