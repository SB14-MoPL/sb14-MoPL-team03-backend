# 문서 안내 (MoPL Backend)

| 문서 | 설명 | 언제 읽는지 |
|---|---|---|
| [README.md](../README.md) | 프로젝트 개요, 기술 스택, 빠른 시작 | 저장소를 처음 열었을 때 |
| [CONTRIBUTING.md](../CONTRIBUTING.md) | 브랜치 전략, 커밋·이슈·코드 컨벤션, PR 체크리스트 | 작업 시작과 PR 올리기 전 |
| [온보딩 가이드](./ONBOARDING.md) | 개발 환경 설정, 실행, TDD·PR 절차, 문제 해결 | 팀에 처음 합류했을 때 |
| [작업 가이드](./harness/README.md) | 이슈 처리 순서, 기준 자료 위치, 공통 정책과 검사, 결정 기록 양식 | 이슈를 시작하거나 세션을 옮길 때 |
| [아키텍처 문서](./architecture.md) | 7개 모듈, 패키지 구조, 네이밍, MySQL/Redis 저장 위치 | 새 모듈·패키지를 만들 때 |
| [도메인 문서](./domain/README.md) | 모듈별 목적, 용어, 모델, 업무 규칙, 정하지 않은 것 | 기능 이슈를 시작할 때 |
| [API 안내](./api/README.md) | API 기준본 보는 법, 수정 순서, 공통 형식, v4 변경점 | API 스펙을 확인하거나 바꿀 때 |
| [OpenAPI 명세](./api/openapi.json) | REST API 계약 기준본 | 엔드포인트·DTO 필드를 맞출 때 |
| [실시간 통신 규약](./api/realtime.md) | STOMP 채널, 방 이벤트, 재생 명령, SSE 규약 | 시청룸·채팅·DM·알림 구현 시 |
| [DB 안내](./db/README.md) | 테이블 목록(17개), ERD, 주요 스키마 규칙(DDL은 `src/main/resources/db/migration` Flyway 관리) | 엔티티·DDL·DB 제약을 확인할 때 |
