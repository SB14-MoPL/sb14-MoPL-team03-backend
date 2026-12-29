# MoPL (모두의 플리)

![Coverage](https://raw.githubusercontent.com/SB14-MoPL/sb14-MoPL-team03-backend/coverage-badge/coverage.svg)

영화·드라마·스포츠 등 다양한 콘텐츠를 큐레이팅하고 공유하며, 실시간 같이 보기·채팅·DM·알림을 제공하는 소셜 플랫폼 백엔드입니다.

## 팀원 (SB14 Team 03)

- **팀장**: 김어진
- **팀원**: 김예준, 박성욱, 정수환, 조준희

## 기술 스택

- **Language / Framework**: Java 25, Spring Boot 4.2.0, Gradle 9.7.1
- **Database**: MySQL 8.4 (Spring Data JPA, QueryDSL), Redis 7.2 (Spring Data Redis)
- **Auth / Realtime**: Spring Security (JWT + 쿠키 CSRF `XSRF-TOKEN`), WebSocket (STOMP), SSE
- **Batch / Monitoring**: Spring Batch, Spring Actuator
- **Quality / CI**: Spotless (Palantir Java Format), ArchUnit, JaCoCo (80%+), Testcontainers, GitHub Actions, CodeRabbit

## 빠른 시작

```bash
# 1. 환경 변수 템플릿 복사
cp .env.example .env

# 2. 로컬 실행 (Docker Desktop 실행 필요 — MySQL 8.4, Redis 7.2 자동 기동)
./gradlew bootRun

# 3. 전체 검증 (포맷 + 컴파일 + 테스트 + ArchUnit + JaCoCo 리포트)
./gradlew clean build
```

> `gradlew` 실행을 위해 로컬에 JDK 17 이상이 필요하며, 컴파일·테스트용 JDK 25는 Gradle Toolchain(Foojay)이 최초 빌드 시 자동으로 내려받습니다.

## 참고 문서

- 전체 문서 목록: [문서 안내](./docs/INDEX.md)
- 처음 합류했다면: [온보딩 가이드](./docs/ONBOARDING.md)
- 협업 규칙 및 컨벤션: [CONTRIBUTING.md](./CONTRIBUTING.md)
- 아키텍처·DB: [아키텍처](./docs/architecture.md) · [DB 스키마](./docs/db/README.md)
- API 명세: [API 기준본](./docs/api/README.md) · [실시간 규약](./docs/api/realtime.md)
- 요구사항: [요구사항 정의서 v4](https://app.notion.com/p/v4-ea8ff2cbac808269892d01467d9394b4)
- 참고 (코드잇 원본): [모두의 플리 안내](https://codeit.notion.site/2a16fd228e8d8110a676fb33f5a0c221) · [Swagger UI](https://project.sb.sprint.learn.codeit.kr/sb/mopl/api/swagger-ui.html)
