# AGENTS.md

## Project mission

동시 주문 환경에서 위험 한도를 안전하게 관리하고, Kafka 체결 이벤트를 멱등하게 거래 원장에 반영하는 금융 백엔드 플랫폼이다.

## Working agreements

- Java 21과 Spring Boot 3.5.x를 사용한다.
- 모듈러 모놀리스로 시작하며 패키지 경계를 우회하지 않는다.
- 기능 변경은 실패 또는 요구사항을 표현하는 테스트에서 시작한다.
- 금액에는 부동소수점 자료형을 사용하지 않는다.
- 트랜잭션 경계, 락 범위, 이벤트 의미, 멱등성 기준은 사람이 결정하고 ADR에 기록한다.
- MySQL 동작을 검증해야 하는 테스트는 H2로 대체하지 않고 Testcontainers를 사용한다.
- 동시성 테스트의 스레드 수나 기대값을 낮춰 실패를 숨기지 않는다.
- 원장 엔트리는 append-only로 취급하며 수정 대신 보정 엔트리를 사용한다.
- 관련 없는 파일을 수정하지 않는다.

## Architecture boundaries

최상위 기능 패키지는 `account`, `order`, `risk`, `execution`, `ledger`, `settlement`, `outbox`, `common`을 사용한다. 다른 모듈의 내부 구현에 직접 의존하지 않고 공개된 애플리케이션 경계를 사용한다.

## Technology adoption

- Redis/Redisson 분산락은 Phase 2에서 조건부 UPDATE·비관적 락·낙관적 락과 동일 조건으로 비교한다. 포트폴리오 실험과 다중 인스턴스 시나리오에는 반드시 포함하되 결과를 미리 정하지 않는다.
- Kafka는 Phase 3부터 체결 이벤트의 핵심 전달 경로로 사용한다. AWS 배포에서는 Amazon MSK를 목표로 하며 비용 한도를 먼저 확인한다.
- Kubernetes, 검색 엔진, RAG/MCP는 핵심 정합성 기능이 완료되기 전에는 추가하지 않는다.

## Validation commands

```shell
./gradlew test
docker compose config
```

Windows에서는 `gradlew.bat test`를 사용한다.
