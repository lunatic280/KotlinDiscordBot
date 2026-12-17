package com.DiscordBot.KotlinDiscordBot

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

/**
 * 봇의 Spring 컨텍스트와 예약 작업을 함께 활성화한다.
 * 전체 컨텍스트를 띄우면 JDA 연결과 지갑 평가 작업도 시작될 수 있다.
 */
@SpringBootApplication
@EnableScheduling
class KotlinDiscordBotApplication

// Spring Boot Discord bot 애플리케이션을 시작하는 진입점 함수입니다.
fun main(args: Array<String>) {
	runApplication<KotlinDiscordBotApplication>(*args)
}
