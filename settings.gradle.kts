pluginManagement {
	repositories {
		// Spring Boot의 SNAPSHOT 플러그인은 프로젝트 의존성을 해석하기 전에 여기서 찾는다.
		maven { url = uri("https://repo.spring.io/snapshot") }
		gradlePluginPortal()
	}
}
rootProject.name = "KotlinDiscordBot"
