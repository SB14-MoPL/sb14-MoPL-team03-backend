# 협업 규칙 (MoPL)

처음이라면 [온보딩 가이드](./docs/ONBOARDING.md)부터 읽으세요.

## 브랜치 전략

| 브랜치 | 용도 | 병합 대상 | 머지 방식 |
|---|---|---|---|
| `main` | 배포 버전 (직접 커밋 금지) | `dev` → `main` | **Merge commit** (일반 머지) |
| `dev` | 개발 통합 브랜치 (기본 브랜치) | `feature/*`, `fix/*` PR | **Merge commit** (일반 머지) |
| `feature/#이슈번호-기능` | 기능 개발 | → `dev` | Merge commit |
| `fix/#이슈번호-내용` | 버그 수정 | → `dev` | Merge commit |
| `refactor/` `test/` `docs/` `chore/` `infra/` + `#이슈번호-내용` | 해당 유형의 작업 | → `dev` | Merge commit |
| `hotfix/#이슈번호-내용` | 배포 후 긴급 수정 | → `dev` 및 `main` | Merge commit |

- `dev`·`main` 보호 규칙: PR 필수, CI `build`(포맷·테스트·ArchUnit) 통과 필수, **CodeRabbit 자동 리뷰 + 팀원 1인 이상 Approve** 필수.

## 작업 흐름

1. 이슈를 자신에게 할당하고 `dev` 최신 커밋에서 브랜치를 생성합니다.
2. 기능을 구현하면 테스트를 함께 작성합니다. TDD는 적용하지 않으며, 작성 순서와 커밋 단위는 정하지 않습니다.
3. `dev`로 PR을 열고 본문에 `close #이슈번호`를 적습니다.
4. CI 통과, CodeRabbit 코멘트 확인, 팀원 1인 이상 Approve 후 **Create a merge commit**으로 병합합니다.

## Git Hooks (자동 등록)

`./gradlew compileJava` 또는 `./gradlew build`를 한 번 실행하면 `.githooks`가 자동 등록됩니다.

| hook | 시점 | 동작 |
|---|---|---|
| `pre-commit` | 커밋 전 | 스테이징된 Java 파일 자동 포맷 (`spotlessApply`) |
| `commit-msg` | 커밋 시 | `<type>: <요약>` 형식 검사 (`#이슈번호` 누락 시 경고 출력) |
| `pre-push` | push 전 | 포맷·컴파일 검사 실패 시 push 중단. Docker 불필요 (전체 테스트는 PR CI에서 실행) |

급할 때만 `git push --no-verify`로 건너뛸 수 있습니다. 이 경우에도 PR CI는 그대로 검사합니다.

## 커밋 컨벤션

```text
<type>: <요약> #이슈번호

<본문: 무엇을, 왜>
```

| type | 사용 |
|---|---|
| `feat` | 기능 추가 |
| `fix` | 버그 수정 |
| `refactor` | 동작 변경 없는 구조 개선 |
| `test` | 테스트 추가·수정 |
| `docs` | 문서 |
| `chore` | 빌드·설정·의존성 |
| `style` | 포맷 변경 (코드 동작 변경 없음) |
| `infra` | CI/CD·배포 |

커밋 예시:

```text
feat: 회원가입 이메일 중복 검사 구현 #7
test: 회원가입 이메일 중복 실패 테스트 추가 #7
refactor: 회원가입 검증 로직 메서드 분리 #7
```

## 이슈 규칙

- 제목 형식: `[Feat] 회원가입`, `[Fix] ...`, `[Chore] ...`
- 라벨: 유형(`feat` `fix` `bug` `refactor` `test` `docs` `chore` `style` `infra` `adr`)

## 패키지 구조와 모듈 경계

```text
com.sprint.mopl
├── global/             common · config · exception · metric · storage · web (도메인 로직 금지)
└── <module>/           api · adapter/{web, listener, batch, infra} · application · domain
```

- 모듈 목록, 네이밍, 의존 방향은 [아키텍처 문서](./docs/architecture.md)를 따릅니다.
- `ArchitectureTest`가 빌드할 때 아래 규칙을 검사합니다.
  - 다른 모듈은 `api` 패키지만 참조합니다.
  - `domain`은 `application`·`adapter`에 의존하지 않습니다.
  - `application`은 `adapter/web`·`adapter/listener`에 의존하지 않습니다. 조회용 `adapter/infra`는 쓸 수 있습니다.
  - `adapter/web`·`adapter/listener`는 `adapter/infra`에 직접 의존하지 않습니다.
  - `global`은 모듈에 의존하지 않습니다.
  - 모듈 간 순환 의존을 금지합니다.
- 읽기 전용 조회(`~QueryRepository`)의 타 모듈 조인은 예외입니다. `ArchitectureTest`도 `~QueryRepository`가 다른 모듈의 QueryDSL Q클래스를 쓰는 것은 허용합니다.

## 로컬 실행 & 프론트엔드 서빙

```bash
cp .env.example .env
./gradlew bootRun      # Docker Desktop 실행 필요 (MySQL 8.4, Redis 7.2 자동 기동)
./gradlew clean build                     # 포맷 + 테스트 + ArchUnit + JaCoCo 리포트
./gradlew clean build -PenforceCoverage   # (선택) 커버리지 80% 이상 강제 검증 포함
```

- 로컬에서 `compose.yaml` 대신 외부 DB와 Redis(`.env`)를 쓰려면 `--spring.docker.compose.enabled=false` 옵션으로 실행합니다.
- Redis는 로그인 세션·시청룸 참여와 재생·공개 채팅에 씁니다. 키 이름은 직접 적지 않고 `global.common.RedisKeys`로 만들며, 기준은 [Redis 키 표](./docs/architecture.md#redis-키-표)입니다.
- `SB14-MoPL/sb14-MoPL-team03-frontend` (`dev` 커밋 `f70356b`)에서 `npm ci && npm run build` 후 생성된 `dist/` 내용으로 `src/main/resources/static/` 폴더를 통째로 교체하며, 앱을 켜면 http://localhost:8080 에서 바로 열립니다.

## DB 마이그레이션 (Flyway)

- 테이블은 `src/main/resources/db/migration/`의 SQL로만 만들고 고칩니다. 앱을 켜면 자동으로 적용되고, Hibernate는 엔티티와 테이블이 맞는지 검사만 합니다.
- 파일 이름은 `V{번호}__{설명}.sql`입니다. (예: `V2__add_users_nickname.sql`)
- `dev`에 병합된 파일은 고치지 않고 새 버전 파일을 추가합니다.
- 외래 키는 쓰지 않습니다. 참조 대상이 있는지와 삭제할 때의 정합성은 코드에서 검증하고, 참조 컬럼에 필요한 인덱스는 직접 만듭니다.
- 테스트에서만 쓰는 엔티티의 테이블은 `src/test/resources/db/testmigration/`에 둡니다.

## 새 기능 체크리스트

PR을 올리기 전에 확인합니다.

- [ ] 요청·응답 DTO 이름과 필드가 [API 명세](./docs/api/README.md)와 같다
- [ ] 엔티티는 용도에 맞는 부모를 상속한다: 수정 시각 불필요 `BaseEntity`, 수정 시각 필요 `BaseUpdatableEntity`. 논리 삭제가 필요하면 엔티티에 `deletedAt`을 직접 둔다. 열이 달라 그대로 상속할 수 없는 테이블은 [DB 안내](./docs/db/README.md#주요-규칙)를 본다
- [ ] 목록 조회는 `CursorRequest`·`CursorPageResponse`를 사용했다
- [ ] 다른 모듈은 `api` 패키지로만 사용했다
- [ ] 다른 모듈의 Aggregate는 객체가 아닌 ID로 참조했다
- [ ] 논리 삭제 대상 조회에서 `deletedAt is null` 조건을 걸었다
- [ ] 구현한 기능의 테스트를 작성했다
- [ ] `./gradlew build`가 로컬에서 통과한다

## 코드 컨벤션

- 변수·메서드: camelCase / 클래스: PascalCase / 상수: UPPER_SNAKE_CASE
- 패키지: 단수 소문자
- API 응답은 [API 명세](./docs/api/README.md)와 필드명·타입을 정확히 맞춥니다.
- 흐름, 관계, 상태는 Mermaid로 그리고, 내용이 바뀌면 같은 PR에서 그림도 고칩니다.
- 민감 정보(API 키, DB 비밀번호)는 환경 변수로만 다루고 커밋하지 않습니다.

## 팀 규칙

- 30분 이상 막히면 팀원·멘토·주강사에게 공유합니다.
- 디스코드 메시지를 확인하면 이모지로 표시합니다.
- 코드 리뷰는 요청 후 24시간 안에 합니다.
