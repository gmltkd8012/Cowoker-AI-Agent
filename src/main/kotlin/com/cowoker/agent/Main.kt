package com.cowoker.agent

import ai.koog.prompt.executor.clients.google.GoogleLLMClient
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import com.cowoker.agent.agent.WeeklyReportAgent
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

/**
 * 주간 업무 보고서 생성 Agent
 *
 * 사용법:
 *   ./gradlew run --args="<repoPath> [author] [YYYY-MM-DD]"
 *
 * 예시:
 *   ./gradlew run --args="/Users/heesang/my-project"
 *   ./gradlew run --args="/Users/heesang/my-project Heesang"
 *   ./gradlew run --args="/Users/heesang/my-project Heesang 2024-01-15"
 *
 * 환경설정:
 *   local.properties 에 API_KEY=<Gemini API Key> 추가 필요
 */
suspend fun main() = runBlocking {
    val apiKey = System.getProperty("API_KEY")
        ?: System.getenv("API_KEY")
        ?: error("API_KEY가 설정되지 않았습니다. 환경변수 API_KEY 또는 local.properties에 추가하세요.")

    val llmClient = GoogleLLMClient(apiKey = apiKey)
    val executor = MultiLLMPromptExecutor(llmClient)
    val weeklyReportAgent = WeeklyReportAgent(executor)

    while (true) {
        println("=" .repeat(60))
        println("Cowoker AI Agent - 주간 업무 보고서 생성기")
        println("=" .repeat(60))
        val input = readlnOrNull()?.trim() ?: continue
        if (input.isEmpty()) continue
        if (input == "/exit") break

        weeklyReportAgent.analyze("")
    }
}
