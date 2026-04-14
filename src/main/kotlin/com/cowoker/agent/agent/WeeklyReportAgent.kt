package com.cowoker.agent.agent

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.tool
import ai.koog.agents.features.eventHandler.feature.EventHandler
import ai.koog.prompt.executor.clients.google.GoogleModels
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import ai.koog.prompt.executor.llms.all.simpleGoogleAIExecutor
import ai.koog.prompt.llm.LLModel
import com.cowoker.agent.tools.codeSearchTool
import com.cowoker.agent.tools.listFiles
import com.cowoker.agent.tools.readFile
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

class WeeklyReportAgent(
    private val executor: MultiLLMPromptExecutor,
) {
    companion object {
        private val SYSTEM_PROMPT = ""
    }

    private val registry = ToolRegistry {
        tool(::readFile)
        tool(::listFiles)
        tool(::codeSearchTool)
    }

    suspend fun analyze(url: String): String {
        val agent = AIAgent(
            promptExecutor = executor,
            llmModel = GoogleModels.Gemini2_5Flash,
            systemPrompt = SYSTEM_PROMPT,
            toolRegistry = registry,
            installFeatures = {
                install(EventHandler) {
                    onToolCallStarting { println("  [읽는 중] ${it.toolName}"); it.toolName }
                    onToolCallCompleted { println("  [완료] ${it.toolName}\n"); it.toolName }
                }
            },
        )

        return agent.run("")
    }
}
