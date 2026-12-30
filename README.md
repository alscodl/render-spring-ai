# Lunch Mate — 오늘 뭐 먹지?
<img width="976" height="906" alt="image" src="https://github.com/user-attachments/assets/1e6bc5a3-16da-4617-889a-d45be94849fa" />
<img width="1093" height="681" alt="image" src="https://github.com/user-attachments/assets/8084409c-5332-4f47-8abb-f84bc68f13aa" />

Spring Boot와 Groq의 OpenAI 호환 API를 연결해 점심 메뉴를 추천하는 웹 애플리케이션입니다.

사용자가 음식 취향, 기분, 예산, 제외할 음식 및 추가 요청을 입력하면 **GPT-OSS 120B**가 조건에 맞는 점심 메뉴와 대안 메뉴를 한국어로 추천합니다.

## 기술 스택

- Java 17
- Spring Boot 4.0.0
- Spring MVC
- Thymeleaf
- Gradle (Groovy DSL)
- Java HTTP Client: Spring의 `RestClient`로 Groq API 직접 호출
- Groq OpenAI-compatible Chat Completions API
- Docker multi-stage build
- GitHub Actions + GHCR

> Spring AI 및 별도의 Groq SDK를 사용하지 않습니다. 백엔드에서 Groq API로 직접 HTTP POST 요청을 보냅니다.

## AI API 설정

Groq API 키를 발급한 뒤 실행 환경의 환경변수로 등록합니다.

| 환경변수 | 필수 | 기본값 | 설명 |
|---|---|---|---|
| `GROQ_API_KEY` | 필수 | 없음 | Groq API 인증 키 |
| `GROQ_MODEL` | 선택 | `openai/gpt-oss-120b` | 사용할 Groq 모델 ID |
| `PORT` | Render 제공 | `8080` | 웹 서버 포트 |

Groq API 호출 주소:

`https://api.groq.com/openai/v1/chat/completions`

인증은 `Authorization: Bearer <GROQ_API_KEY>` 헤더로 처리합니다. API 키는 브라우저에 전달하지 않으며 서버에서만 사용합니다.

## 로컬 실행

Java 17과 Gradle 8.14 이상이 설치된 환경에서 실행합니다.

Windows PowerShell:

```powershell
$env:GROQ_API_KEY="발급받은_API_키"
gradle bootRun
```

macOS / Linux:

```bash
export GROQ_API_KEY="발급받은_API_키"
gradle bootRun
```

브라우저에서 http://localhost:8080 에 접속합니다.

## API

### `POST /api/menu/recommend`

요청 예시:

```json
{
  "style": "한식",
  "mood": "든든하고 맛있는 메뉴",
  "budget": "1인 1만 원 내외",
  "avoid": "해산물",
  "memo": "혼밥하기 좋은 메뉴"
}
```

응답 예시:

```json
{
  "recommendation": "오늘의 추천 메뉴 ..."
}
```

## Docker 실행

```bash
docker build -t lunch-mate .
docker run --rm -p 8080:8080 -e PORT=8080 -e GROQ_API_KEY="발급받은_API_키" lunch-mate
```

## Render 배포

1. Render에서 기존 GitHub 저장소를 연결하고 Docker 런타임을 사용합니다.
2. Environment 설정에 `GROQ_API_KEY`를 추가하고 Groq에서 발급한 키를 입력합니다.
3. 필요하면 `GROQ_MODEL`을 `openai/gpt-oss-120b`로 설정합니다. 기본값이 이미 지정되어 있어 생략해도 됩니다.
4. 저장 후 재배포합니다.

**주의:** `GROQ_API_KEY`는 GitHub 코드나 프런트엔드에 입력하지 말고 Render의 환경변수에만 저장합니다.

## GitHub Actions

`.github/workflows/publish-ghcr.yml`은 main 브랜치에 push되거나 수동 실행할 때 Docker 이미지를 빌드해 GHCR에 게시합니다.
