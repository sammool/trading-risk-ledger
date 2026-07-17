# Trading Risk Ledger

동시 주문 환경에서 계좌 위험 한도를 안전하게 관리하고, 체결 결과를 이벤트 기반 거래 원장에 정확하게 반영하는 금융 백엔드 플랫폼입니다.

## 해결하려는 문제

1. 같은 계좌에서 주문이 동시에 접수되어도 가용 현금을 초과 예약하지 않는다.
2. HTTP 재시도와 Kafka의 최소 한 번 전달 환경에서도 주문과 원장을 중복 반영하지 않는다.
3. DB 커밋과 이벤트 발행 사이의 불일치를 Transactional Outbox로 복구한다.
4. 원장과 조회용 잔고의 불일치를 탐지하고 원장을 기준으로 복구한다.

## 기술 방향

- Java 21, Spring Boot 3.5.16, Spring Data JPA, MySQL 8.0.39, Flyway
- Redis·Redisson 분산락 비교 실험 및 다중 인스턴스 동시성 검증
- Apache Kafka, Transactional Outbox, 멱등 Consumer, Retry·DLQ
- Spring Batch, Testcontainers, k6
- Micrometer, Prometheus, Grafana, 구조화 로그
- Docker Compose, AWS, Amazon MSK, Terraform, GitHub Actions

Redis 분산락은 사용 자체를 정답으로 두지 않고 DB 기반 전략과 동일한 조건에서 비교합니다. Kafka는 체결과 원장 반영을 분리하는 핵심 이벤트 경로로 사용하며, AWS 배포 목표는 Amazon MSK입니다.

## 현재 상태

**Phase 0 — 문제 정의와 저장소 구성**

- [x] 프로젝트 목적과 성공 기준 문서화
- [x] 모듈러 모놀리스 ADR
- [x] Java 21·Spring Boot 프로젝트와 Gradle Wrapper
- [x] Docker Compose MySQL
- [x] Testcontainers 기본 통합 테스트
- [x] GitHub Actions CI
- [ ] GitHub Milestone과 초기 Issues

## 로컬 실행

요구사항: Java 21, Docker Desktop

```shell
docker compose up -d mysql
./gradlew bootRun
```

Windows PowerShell에서는 `./gradlew.bat bootRun`을 사용합니다. 기본 DB 접속 정보는 로컬 개발 전용이며 환경 변수 `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`로 변경할 수 있습니다.

테스트는 실제 MySQL 컨테이너를 자동으로 시작합니다.

```shell
./gradlew test
```

## 로드맵

| 단계 | 핵심 결과 |
|---|---|
| Phase 1 | 계좌·매수 주문·현금 예약·HTTP 멱등성 |
| Phase 2 | 동시 주문 재현, DB 락과 Redisson 분산락 비교 |
| Phase 3 | Kafka 체결 이벤트, 멱등 Consumer, Retry·DLQ |
| Phase 4 | Transactional Outbox와 append-only 원장 |
| Phase 5 | Batch 정합성 검증과 복구 |
| Phase 6 | 관측 가능성, 부하 테스트, AWS·MSK·Terraform |
| Phase 7 | 포트폴리오 문서와 선택적 AI 운영 Assistant |

자세한 요구사항은 [docs/requirements.md](docs/requirements.md), 현재 아키텍처는 [docs/architecture/context.md](docs/architecture/context.md), 설계 결정은 [docs/adr](docs/adr)에서 확인할 수 있습니다.
