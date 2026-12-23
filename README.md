# Render Spring AI

Spring Boot 4 기반의 최소 MVC + Thymeleaf 예제입니다. 메인 페이지에서 **Hello Render!** 문구를 표시합니다.

## 기술 스택

- Java 17
- Spring Boot 4.0.0
- Spring MVC
- Thymeleaf
- Gradle (Groovy DSL)
- Docker multi-stage build

## 로컬 실행

Java 17과 Gradle 8.14 이상이 설치된 환경에서 실행합니다.

```bash
gradle bootRun
```

브라우저에서 http://localhost:8080 에 접속합니다.

## Docker 빌드 및 실행

```bash
docker build -t render-spring-ai .
docker run --rm -p 8080:8080 -e PORT=8080 render-spring-ai
```

## Render 배포

1. Render에서 **New → Web Service**를 선택하고 GitHub 저장소를 연결합니다.
2. Runtime은 **Docker**로 선택합니다.
3. Dockerfile 경로를 저장소 루트의 `Dockerfile`로 지정합니다.
4. 별도 Build Command나 Start Command는 지정하지 않습니다. Dockerfile의 멀티 스테이지 빌드와 ENTRYPOINT를 사용합니다.
5. 배포 시 Render가 전달하는 `PORT` 환경 변수로 애플리케이션이 실행됩니다.

Render 배포용 GitHub Actions 워크플로우는 추가하지 않았습니다.
