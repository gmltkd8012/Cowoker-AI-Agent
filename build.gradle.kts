import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

group = "com.cowoker.agent"
version = "1.0.0"

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val apiKey: String = localProperties.getProperty("API_KEY", "")

dependencies {
    // Koog 프레임워크 (AI 에이전트)
    implementation(libs.koog.agents)
    implementation(libs.koog.tools)

    // Koog - Google Gemini LLM 클라이언트
    implementation(libs.koog.google)

    // Koog - A2A (Agent-to-Agent) 프로토콜
    implementation(libs.koog.a2a.server)
    implementation(libs.koog.a2a.client)
    implementation(libs.a2a.transport.server)
    implementation(libs.a2a.transport.client)

    // Ktor (A2A HTTP 전송)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.client.cio)

    // kotlinx-serialization (JSON 처리)
    implementation(libs.kotlinx.serialization.json)

    // kotlinx-datetime (타임스탬프)
    implementation(libs.kotlinx.datetime)

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)

    // 로깅
    implementation(libs.kotlin.logging)
    implementation(libs.logback.classic)

    // 테스트
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("com.cowoker.agent.MainKt")
    applicationName = "cowoker-agent"
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.withType<JavaExec>().configureEach {
    systemProperty("API_KEY", apiKey)
    jvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}
