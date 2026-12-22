# KotlinDiscordBot

Discord에서 모의 거래를 하고, PUBG 팀 전적을 조회하고, 로컬 llm에 질문할 수 있는 Kotlin 봇입니다. Spring Boot가 JDA 클라이언트와 자산 평가 작업을 함께 실행합니다.

**모의 거래에는 가상 잔액을 사용합니다.** 빗썸에서 시세를 조회하며 실제 거래소에 주문을 보내지 않습니다.

## 첫 모의 거래

1. `/등록`으로 Discord 계정에 모의 지갑을 만듭니다. 초기 현금은 10억 원입니다. 같은 계정은 여러 서버에서 같은 지갑을 사용합니다.
2. `/코인검색`에서 코인이름에 `이더리움`을 입력해 시세를 확인합니다.
3. `/코인구매`에서 코인이름을 `이더리움`, 코인개수를 `2`로 지정합니다. 구매 시점에 가격을 다시 조회하므로 검색 때 본 값과 다를 수 있습니다.
4. `/내재산`으로 현금과 보유 수량을 확인합니다. 현금은 거래 즉시 바뀌고 총재산은 1분 주기의 평가 작업에서 갱신됩니다. 다음 평가 전까지 두 금액의 기준 시점이 다를 수 있습니다.

## 슬래시 명령

한국어로 표시되는 이름과 코드에서 사용하는 기본 이름을 함께 적었습니다. 표의 옵션은 모두 필수입니다.

| 표시 이름 | 기본 명령 | 옵션 | 동작과 조건 |
| --- | --- | --- | --- |
| `/ping` | `/ping` | 없음 | `Pong!` 응답으로 명령 수신을 확인합니다. |
| `/등록` | `/registration` | 없음 | 회원과 기본 지갑을 함께 생성합니다. |
| `/코인검색` | `/searchcoin` | `name` | 등록 없이 한글 이름으로 시세를 조회합니다. |
| `/코인구매` | `/buy` | `name`, `count` | 등록한 회원의 잔액에서 매수 금액을 차감합니다. |
| `/코인판매` | `/sell` | `name`, `count` | 보유 수량 안에서 매도하고 대금을 지갑에 더합니다. |
| `/내재산` | `/wallet` | 없음 | 내 지갑의 잔액, 보유 종목과 수량, 최근 평가액을 표시합니다. |
| `/랭킹` | `/ranking` | 없음 | 전체 지갑 중 저장된 총재산 상위 10개를 표시합니다. |
| `/배그등록` | `/pubgregistration` | `playerid` | 회원 계정에 Steam PUBG 플레이어 이름을 연결합니다. |
| `/내매치검색` | `/battlegroundrecordresearch` | 없음 | 미리 연결한 플레이어의 최근 경기 팀 기록을 표시합니다. |
| `/다른사용자검색` | `/battlegroundanotherplayersearch` | `player` | 회원 등록 없이 플레이어 이름으로 팀 기록을 조회합니다. |
| `/제미나이질문` | `/askgemini` | `prompt` | 질문을 Gemma에 전송하고 답변을 최대 4,000자까지 표시합니다. |
| `/올라마질문` | `/askollama` | `prompt` | Ollama가 답변을 생성하는 동안 같은 메시지를 갱신합니다. 앞 2,000자까지 표시합니다. |
| `/주소등록` | `/registrationurl` | `url` | **구현 중**입니다. 안내만 제공하며 주소 저장과 페이지 감시는 수행하지 않습니다. |

- **거래**는 [마켓 목록](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/coin/util/Market.kt)에 있는 한글 이름과 양의 정수 수량을 받습니다. 같은 이름이 여러 마켓에 있으면 먼저 선언한 항목을 선택합니다.
- **PUBG**의 `playerid`에는 게임에서 쓰는 이름을 입력합니다. 등록 단계에서는 계정 소유권을 확인하지 않습니다. 두 조회 명령은 매치 목록의 첫 경기를 기준으로 팀 순위, 처치 수와 피해량을 채널에 표시합니다.
- **AI 질문**은 선택한 모델에 전달되며 답변은 채널에 표시됩니다. 질문에 개인정보나 인증 정보를 넣지 마세요. `/제미나이질문`은 기본 모델이 HTTP 503을 반환하면 대체 모델을 한 번 호출하며 두 시도에 합쳐 30초의 제한을 둡니다.

### Ollama로 PUBG 전적 묻기

`/올라마질문`의 `prompt`에 `ExamplePlayer의 배그 최근 경기 순위, 킬, 피해량을 알려줘`처럼 입력합니다. `ExamplePlayer`는 실제 Steam PUBG 닉네임으로 바꾸고 대소문자를 그대로 적으세요.

모델이 `get_pubg_match` 도구를 호출하면 봇이 PUBG API에서 최근 한 경기의 팀 순위와 해당 플레이어의 처치 수, 피해량을 조회합니다. 도구 호출 여부는 모델에 따라 달라집니다. 직접 조회하려면 `/다른사용자검색`을 사용하세요.

봇 한 인스턴스에서 `/올라마질문`은 두 건까지 동시에 처리합니다. 두 건이 진행 중이면 새 요청에 재시도를 안내합니다. 답변 스트림을 받는 시간은 최대 120초입니다.

## 로컬 실행

[빌드 설정](build.gradle.kts)은 Java 21, Kotlin 2.2.21, Spring Boot 4.0.10, Spring AI 2.1.0, JDA 6.4.1을 사용합니다. 빌드에는 저장소에 포함된 Gradle Wrapper를 사용합니다.

### 1. 준비

- JDK 21과 PostgreSQL을 준비합니다. 이 저장소에는 초기 스키마 마이그레이션이 포함되어 있지 않습니다.
- `/올라마질문`을 사용하려면 봇에서 접근할 수 있는 Ollama 서버에 도구 호출을 지원하는 모델을 준비합니다. 봇은 일반 질문에도 PUBG 도구 정보를 함께 전달합니다.
- Discord 개발자 포털에서 봇을 준비하고 대상 서버에 초대합니다. [JdaConfig](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/config/JdaConfig.kt)는 `GUILD_MEMBERS`와 `GUILD_VOICE_STATES`를 요청합니다. 봇 설정에서 Server Members Intent를 확인하세요.
- 저장소 루트에서 아래 명령으로 로컬 설정을 만듭니다. 기존 파일은 유지됩니다.

```bash
cp -n src/main/resources/application.yaml.example src/main/resources/application.yaml
```

### 2. 환경변수

[설정 예제](src/main/resources/application.yaml.example)를 기준으로 셸 또는 IDE 실행 환경에 값을 주입합니다. 실제 토큰과 DB 접속 정보는 Git에 커밋하지 마세요.

| 변수 | 용도 |
| --- | --- |
| `DISCORD_TOKEN` | 봇 연결에 필요한 토큰 |
| `DISCORD_GUILD_ID` | 개발 중 명령을 등록할 서버 ID. 비워 두면 전역 명령을 갱신합니다. |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL JDBC URL과 접속 정보 |
| `DDL_AUTO` | 기본값 `validate`는 기존 스키마를 검사합니다. 빈 개발 DB에서 최초 생성이 필요하면 **별도로 만든 로컬 DB에만** `update`를 적용하고 생성 후 `validate`로 되돌립니다. |
| `PUBG_API_KEY` | PUBG 전적 조회에 사용합니다. |
| `GEMMA_API_KEY`, `GEMMA_BASE_URL` | 모델 호출에 사용하는 키와 API 기본 주소입니다. 주소는 설정 예제의 기본값을 사용할 수 있습니다. |
| `SPRING_AI_OLLAMA_BASEURL` | Spring AI가 연결할 Ollama 서버 주소입니다. 기본값은 `http://localhost:11434`입니다. 봇을 컨테이너에서 실행하면 `localhost`는 봇 컨테이너를 가리킵니다. |
| `SPRING_AI_OLLAMA_CHAT_MODEL` | Ollama 서버에 설치한 모델 이름을 태그까지 지정합니다. 서버에서 `ollama list`로 확인할 수 있습니다. |

### 3. 빌드와 기동

```bash
sh gradlew compileKotlin
sh gradlew bootRun
```

`bootRun`은 Discord에 연결하고 슬래시 명령을 갱신하며 주기적으로 지갑 데이터를 변경합니다. 개발용 봇과 서버, DB를 사용하세요. 예제의 `web-application-type`은 `none`입니다. Discord에서 `/ping`을 실행해 응답을 확인할 수 있습니다.

## 코드 읽기

| 경로 | 확인할 흐름 |
| --- | --- |
| [SlashCommandListener](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/SlashCommandListener.kt) | 명령의 기본 이름으로 `SlashCommand` 구현체를 찾아 이벤트를 전달합니다. |
| [MemberService](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/member/service/MemberService.kt) | 가입 시 회원과 지갑을 하나의 트랜잭션에서 저장합니다. |
| [CoinService](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/coin/service/CoinService.kt) | 시세를 받은 뒤 거래를 처리합니다. 추가 매수는 수량과 원가를 누적하고, 일부 매도는 매도 비율만큼 원가를 차감합니다. |
| [WealthUpdateScheduler](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/money/WealthUpdateScheduler.kt) | 중복 종목을 제거해 시세를 한 번에 조회하고 현금과 보유 자산을 합산합니다. |
| [PubgUtils](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/pubg/utils/PubgUtils.kt) | 참가자 ID로 팀과 개인 기록을 연결해 팀 전적을 구성합니다. |
| [GemmaService](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/gemma/service/GemmaService.kt) | 모델 호출과 대체 모델 전환, 답변 추출 및 단계별 시간 측정을 처리합니다. |
| [AskOllamaCommand](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/ollama/command/AskOllamaCommand.kt) | 동시 요청 수를 제한하고 답변 조각을 모아 Discord 원본 메시지를 갱신합니다. |
| [OllamaService](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/ollama/service/OllamaService.kt) | Spring AI의 `ChatClient.Builder`로 클라이언트를 만들고 질문과 조회 도구를 전달해 답변을 `Flow<String>`으로 받습니다. |
| [PubgTools](src/main/kotlin/com/DiscordBot/KotlinDiscordBot/ollama/tools/pubg/PubgTools.kt) | 닉네임을 검증하고 `PubgService`가 조회한 팀 기록에서 해당 플레이어의 전적을 추려 모델에 전달합니다. |
