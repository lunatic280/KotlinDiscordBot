plugins {
    kotlin("jvm") version "2.2.21"
    kotlin("plugin.spring") version "2.2.21"
    id("org.springframework.boot") version "4.0.10"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("plugin.jpa") version "2.2.21"
    kotlin("kapt") version "2.2.21"
}

group = "com.DiscordBot"
version = "0.0.1-SNAPSHOT"
description = "Kotlin Discord Bot"

val libdaveVersion = "ce725965e"
val youtubeSourceVersion = "1.18.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://repo.spring.io/snapshot") }
    maven { url = uri("https://maven.lavalink.dev/snapshots") }
    maven { url = uri("https://maven.lavalink.dev/releases") }
}

dependencies {
    implementation("net.dv8tion:JDA:6.4.1")

    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-web")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    kapt("org.springframework.boot:spring-boot-configuration-processor")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("org.postgresql:postgresql")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito:mockito-core:5.20.0")
    testRuntimeOnly("com.h2database:h2")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.json:json:20240303")
    implementation("org.jsoup:jsoup:1.17.2")
    implementation("org.apache.poi:poi-ooxml:5.2.5")
    implementation("dev.arbjerg:lavaplayer:2.2.6")
    implementation("dev.lavalink.youtube:v2:$youtubeSourceVersion")
    // JDA 음성 세션의 어댑터, JNI 구현, 운영체제별 네이티브 라이브러리를 같은 버전으로 맞춘다.
    implementation("moe.kyokobot.libdave:adapter-jda:$libdaveVersion")
    implementation("moe.kyokobot.libdave:impl-jni:$libdaveVersion")
    runtimeOnly("moe.kyokobot.libdave:natives-linux-aarch64:$libdaveVersion")
    runtimeOnly("moe.kyokobot.libdave:natives-linux-x86-64:$libdaveVersion")
    runtimeOnly("moe.kyokobot.libdave:natives-win-x86-64:$libdaveVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.8.0")
    implementation("com.google.cloud:google-cloud-speech:4.39.0")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation(kotlin("test"))

    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("io.micrometer:micrometer-registry-prometheus")

    implementation(
        platform("org.springframework.ai:spring-ai-bom:2.1.0")
    )

    implementation("org.springframework.ai:spring-ai-starter-model-ollama")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")

}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

// Hibernate가 프록시로 상속할 수 있도록 JPA 타입의 final 제한을 해제한다.
allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

// 전체 컨텍스트 기동과 실제 PUBG API 호출은 live 태그로 일반 테스트에서 분리한다.
tasks.named<Test>("test") {
    useJUnitPlatform {
        excludeTags("live")
    }
}

// 같은 테스트 클래스와 의존성을 쓰되 명시적으로 liveTest를 실행할 때만 live 태그를 선택한다.
tasks.register<Test>("liveTest") {
    group = "verification"
    description = "Runs live integration tests (tag: live)."
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    useJUnitPlatform {
        includeTags("live")
    }
    testLogging {
        showStandardStreams = true
        events("passed", "failed", "skipped")
    }
}



