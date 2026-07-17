# 시스템 컨텍스트와 초기 아키텍처

## 시스템 컨텍스트

```mermaid
flowchart LR
    User["사용자"] --> API["주문 위험관리 API"]
    Operator["운영자"] --> Ops["운영·복구 기능"]
    Market["모의 체결 엔진"] --> Kafka["Apache Kafka / Amazon MSK"]
    API --> MySQL[("MySQL")]
    API --> Redis[("Redis / Redisson")]
    API --> Kafka
    Kafka --> Ledger["원장 Consumer"]
    Ledger --> MySQL
    Ops --> MySQL
    Ops --> Kafka
```

Redis는 Phase 2의 다중 인스턴스 동시성 실험부터, Kafka는 Phase 3의 체결 이벤트부터 도입한다. Phase 0과 Phase 1의 주문 트랜잭션은 MySQL만으로 정확성을 먼저 검증한다.

## 모듈러 모놀리스

```text
io.github.sammool.trading
├── account
├── order
├── risk
├── execution
├── ledger
├── settlement
├── outbox
└── common
```

각 기능 패키지는 도메인, 애플리케이션, 인프라 어댑터를 내부에 가질 수 있다. 다른 기능 패키지는 공개된 애플리케이션 경계를 통해서만 기능을 사용한다.

## 단계별 런타임

1. Phase 1: 단일 Spring Boot 프로세스와 MySQL
2. Phase 2: 다중 애플리케이션 인스턴스와 Redis/Redisson 비교 환경
3. Phase 3~5: Kafka 기반 체결·원장 처리와 독립 Consumer 프로세스
4. Phase 6: AWS 애플리케이션, RDS, ElastiCache, Amazon MSK 배포

서비스 분리는 독립 확장, 장애 격리, 배포 주기, 데이터 소유권이 실제로 달라질 때만 수행한다.

## 핵심 데이터 흐름

```text
주문 요청
→ 멱등 키 검사
→ 위험 규칙 검사
→ 현금 예약과 주문·Outbox 저장
→ Kafka 주문 승인 이벤트
→ 모의 체결
→ Kafka 체결 이벤트
→ 멱등 검사
→ append-only 원장과 조회 잔고 갱신
→ Batch 정합성 검증
```
