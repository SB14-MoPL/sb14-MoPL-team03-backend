# 온보딩 가이드

처음 합류했다면 이 문서를 위에서부터 그대로 따라 하세요. 막히면 30분 안에 디스코드에 공유합니다.

## 1. 준비물 설치

| 도구 | 버전 | 확인 명령 |
|---|---|---|
| JDK | 25 | `java -version` |
| IntelliJ IDEA | 최신 | |
| Docker Desktop | 최신 (실행 상태여야 함) | `docker info` |
| Git | 최신 | `git --version` |

JDK 25가 없으면 IntelliJ `File → Project Structure → SDK → Download JDK`에서 25를 받습니다.

## 2. 프로젝트 받기

```bash
git clone https://github.com/SB14-MoPL/sb14-MoPL-team03-backend.git
cd sb14-MoPL-team03-backend
cp .env.example .env
```

IntelliJ에서 `Open` → 폴더 선택 → **Gradle 프로젝트로 열기**. 오른쪽 아래 진행바(Gradle 동기화)가 끝날 때까지 기다립니다.

- `File → Project Structure → Project SDK`가 **25**인지 확인
- `Settings → Build Tools → Gradle → Gradle JVM`도 **25**

## 3. 실행

**Docker Desktop을 먼저 켭니다.**

- 앱 실행: IntelliJ 상단 실행 목록에서 **MoplApplication (local)** → ▶
  - 처음 실행하면 MySQL과 Redis 이미지를 받느라 1~2분 걸립니다.
  - 확인: http://localhost:8080/actuator/health → `{"status":"UP"}`
- 전체 테스트: 실행 목록에서 **All Tests** → ▶ (테스트용 MySQL과 Redis 컨테이너가 자동으로 뜹니다)

터미널을 쓰고 싶다면:

```bash
./gradlew bootRun   # 앱 실행
./gradlew test      # 테스트
./gradlew build     # 포맷 검사 + 테스트 + 구조 규칙 검사 (PR 올리기 전에 실행)
```

## 4. 작업 시작하기

1. [이슈 목록](https://github.com/SB14-MoPL/sb14-MoPL-team03-backend/issues)에서 내 이슈를 찾아 **Assignees에 나를 지정**합니다.
2. 최신 dev에서 브랜치를 만듭니다.
   ```bash
   git checkout dev
   git pull
   git checkout -b feature/#7-user-signup     # feature/#이슈번호-영문요약
   ```
3. 클래스를 둘 위치는 [패키지 구조와 모듈 경계](../CONTRIBUTING.md#패키지-구조와-모듈-경계)에서 확인합니다.

## 5. 개발하기

기능을 구현하면 **테스트를 함께 작성**합니다. TDD는 적용하지 않으며, 작성 순서와 커밋 단위는 정하지 않습니다. 커밋 예시는 [커밋 컨벤션](../CONTRIBUTING.md#커밋-컨벤션)에 있습니다.

- 통합 테스트(실제 DB 필요)는 클래스에 `@IntegrationTest`를 붙입니다. 예시: `src/test/java/com/sprint/mopl/support/IntegrationTestInfraTest.java`
- 엔티티는 테이블에 맞는 부모 클래스를 상속합니다.
  - `BaseEntity`: 생성 시각만 있는 테이블 (예: 팔로우, 구독)
  - `BaseUpdatableEntity`: 수정 시각도 있는 테이블 (예: 회원, 댓글)
  - `playlist_items`처럼 열이 달라 그대로 상속할 수 없는 테이블도 있습니다. [DB 안내](./db/README.md#주요-규칙)를 확인합니다.
  - 논리 삭제용 부모 클래스는 없습니다. 필요한 엔티티에 `deletedAt`과 삭제 메서드를 직접 둡니다. (예: 작품, 플레이리스트)

### 커밋할 때 자동으로 일어나는 일

- **코드 자동 정리**: 커밋 직전에 포매터가 Java 파일을 정리합니다. 따로 할 일은 없습니다.
- **메시지 검사**: 첫 줄이 `type: 요약` 형식이 아니면 커밋이 거부됩니다. `#이슈번호`가 없으면 경고만 나옵니다.
  - type: `feat` `fix` `refactor` `test` `docs` `chore` `style` `infra`

## 6. PR 올리기

```bash
./gradlew build                          # 로컬에서 먼저 통과 확인
git push -u origin feature/#7-user-signup
```

GitHub에서 **Compare & pull request** → base가 `dev`인지 확인 → 템플릿을 채웁니다.

- 본문에 `close #7`를 적으면 머지될 때 이슈가 자동으로 닫힙니다.
- 아직 작업 중이면 **Draft**로 엽니다.
- PR을 열면 자동으로:
  - CI가 빌드·테스트를 돌리고 커버리지를 코멘트로 남깁니다. ❌가 뜨면 `Details`에서 원인을 확인합니다.
  - 유형 라벨이 붙습니다.
  - CodeRabbit이 리뷰 코멘트를 남깁니다.

## 7. 리뷰 반영과 머지

- 리뷰 코멘트를 반영해 커밋을 추가하고 다시 push합니다.
- **CodeRabbit 확인 + 팀원 1명 이상 승인 + CI 통과** 후 `Create a merge commit`으로 머지합니다. 다른 머지 방식은 막혀 있습니다.
- PR의 커밋이 그대로 `dev` 히스토리에 남으니 컨벤션(`feat: ...`)을 지킵니다.
- 머지 후 원격 브랜치는 자동 삭제됩니다. 로컬도 정리합니다.
  ```bash
  git checkout dev && git pull
  git branch -d feature/#7-user-signup
  ```

> 이슈는 `close #7`가 적힌 PR이 기본 브랜치(`dev`)에 머지될 때 자동으로 닫힙니다.

### dev가 바뀌어 충돌이 났다면

```bash
git fetch origin
git merge origin/dev
# 충돌 파일을 고친 뒤
git add .
git commit
git push
```

혼자 해결이 어려우면 머지를 멈추고(`git merge --abort`) 디스코드에 공유합니다.

## 8. 자주 겪는 문제

| 증상 | 해결 |
|---|---|
| `Cannot connect to the Docker daemon` | Docker Desktop을 켜고 다시 실행 |
| 앱 실행 시 DB나 Redis 연결 실패, health가 `DOWN` | MySQL이나 Redis 컨테이너가 정상적으로 뜨지 않은 상태. `docker compose down` 후 다시 실행 |
| 포트 3306 또는 6379 사용 중 | 로컬에 설치된 MySQL, Redis나 다른 프로젝트의 컨테이너를 종료 (`docker ps`로 확인) |
| 커밋이 `커밋 메시지 형식이 맞지 않습니다`로 거부됨 | 첫 줄을 `feat: 요약 #이슈번호` 형식으로 |
| CI에서 `spotlessCheck` 실패 | `./gradlew spotlessApply` 후 커밋 |
| push가 `[pre-push] 포맷 또는 컴파일 오류`로 거부됨 | `./gradlew spotlessApply` 후 수정 커밋 |
| CI에서 `ArchitectureTest` 실패 | 모듈 경계나 계층 규칙을 어긴 것. [패키지 구조와 모듈 경계](../CONTRIBUTING.md#패키지-구조와-모듈-경계)를 보고 실패 메시지에 나온 참조를 고침 |
| IntelliJ에서 클래스가 빨간색 | Gradle 탭 → 🔄 Reload All Gradle Projects |
| Java 버전 오류 | Project SDK와 Gradle JVM을 25로 |

## 참고 문서

- [문서 안내](./INDEX.md)
- [개발 규칙](../CONTRIBUTING.md)
- [아키텍처](./architecture.md) · [DB 스키마](./db/README.md)
- [API 명세](./api/README.md) · [실시간 규약](./api/realtime.md)
- [요구사항 정의서 v4](https://app.notion.com/p/v4-ea8ff2cbac808269892d01467d9394b4)
- 참고 (코드잇 원본): [모두의 플리 안내](https://codeit.notion.site/2a16fd228e8d8110a676fb33f5a0c221) · [Swagger UI](https://project.sb.sprint.learn.codeit.kr/sb/mopl/api/swagger-ui.html)
