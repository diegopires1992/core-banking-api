# Core Banking API

A production-grade **Core Banking API** built with Java 17 and Spring Boot, implementing real-world financial patterns used by modern digital banks.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           Core Banking API                                │
│                                                                           │
│  ┌──────────┐  ┌──────────────┐  ┌───────────┐  ┌──────────────────┐  │
│  │ Account  │  │ PIX Transfer │  │  Ledger   │  │   Audit & Events │  │
│  │ Service  │  │   Service    │  │  Service  │  │                  │  │
│  │          │  │              │  │           │  │  Audit Logs      │  │
│  │ PF / PJ  │  │ Keys (max 5)│  │ Double    │  │  Outbox Pattern  │  │
│  │ Accounts │  │ Transfer    │  │ Entry     │  │  Kafka Producer  │  │
│  └──────────┘  └──────────────┘  └───────────┘  └──────────────────┘  │
│                                                                           │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │                    Cross-cutting Concerns                          │   │
│  │  Idempotency-Key │ Anti-Duplicate Detection │ Transaction Status  │   │
│  └──────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
         │                              │
         ▼                              ▼
┌─────────────────┐           ┌─────────────────┐
│   PostgreSQL    │           │   Apache Kafka   │
│   (persistence) │           │   (event bus)    │
└─────────────────┘           └─────────────────┘
```

## Tech Stack

| Technology | Purpose |
|-----------|---------|
| Java 17 | Language |
| Spring Boot 4 | Framework |
| Spring Data JPA | ORM / Data access |
| Spring Kafka | Event streaming |
| PostgreSQL 17 | Relational database |
| Apache Kafka | Message broker |
| Docker Compose | Infrastructure |
| SpringDoc OpenAPI | API documentation (Swagger) |
| Gradle | Build tool |

## Design Patterns & Principles

| Pattern | Description |
|---------|-------------|
| **Double-Entry Ledger** | Every financial operation creates balanced DEBIT/CREDIT entries. Balance is computed from ledger, not stored directly. |
| **Outbox Pattern** | Events are saved in the same SQL transaction as business data, then published to Kafka by a background scheduler. Guarantees at-least-once delivery. |
| **Idempotency-Key** | Prevents duplicate processing on network retries. Client sends a unique key per operation; server returns cached response for repeated keys. |
| **Anti-Duplicate Detection** | Business-level protection: blocks same amount + destination transfers within 1 hour (user can force override). |
| **Transaction Status Lifecycle** | Transfers go through PENDING → PROCESSING → COMPLETED/FAILED states for full traceability. |
| **Audit Logging** | Immutable event log recording every system operation for compliance and fraud investigation. |

## Project Structure

```
src/main/java/com/diegopires/core_banking_api/
├── account/          # Account management (PF/PJ)
│   ├── Account.java
│   ├── AccountController.java
│   ├── AccountService.java
│   └── AccountRepository.java
├── transaction/      # Transaction history and status tracking
│   ├── Transaction.java
│   ├── TransactionController.java
│   └── TransactionService.java
├── pix/              # PIX keys and transfers
│   ├── PixKey.java
│   ├── PixController.java
│   ├── PixTransferService.java
│   └── DuplicateTransferDetector.java
├── ledger/           # Double-entry bookkeeping
│   ├── LedgerEntry.java
│   ├── LedgerController.java
│   └── LedgerService.java
├── outbox/           # Outbox Pattern for Kafka reliability
│   ├── OutboxEvent.java
│   ├── OutboxPublisher.java
│   └── OutboxService.java
├── audit/            # Audit trail for all operations
│   ├── AuditLog.java
│   ├── AuditController.java
│   └── AuditService.java
├── consumer/         # Kafka consumers
│   ├── AuditConsumer.java
│   └── NotificationConsumer.java
└── config/           # Infrastructure configuration
    ├── KafkaConfig.java
    ├── JacksonConfig.java
    ├── IdempotencyService.java
    └── IdempotencyRecord.java
```

## API Endpoints

### Accounts
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/accounts` | Create account (PF or PJ) |
| GET | `/api/accounts` | List all accounts |
| GET | `/api/accounts/{accountNumber}` | Get account by number |
| POST | `/api/accounts/{accountNumber}/deposit` | Deposit funds |

### PIX
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/pix/keys/{accountId}` | Register PIX key (max 5 per account) |
| GET | `/api/pix/keys/{accountId}` | List PIX keys for account |
| POST | `/api/pix/transfer` | Execute PIX transfer |

### Transactions
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/transactions` | List all transactions |
| GET | `/api/transactions/{id}` | Get transaction details |
| GET | `/api/transactions/{id}/status` | Get transaction status |
| GET | `/api/transactions/account/{accountNumber}` | Transaction history |

### Ledger
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/ledger/{accountNumber}` | Account statement (all entries) |
| GET | `/api/ledger/{accountNumber}/balance` | Calculated balance |

### Audit
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/audit` | All audit logs |
| GET | `/api/audit/{entity}/{entityId}` | Logs for specific entity |
| GET | `/api/audit/action/{action}` | Logs by action type |

## Getting Started

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Gradle

### Run Infrastructure
```bash
docker compose up -d
```

This starts:
- **PostgreSQL** on port `5432`
- **Apache Kafka** on port `9092`
- **Zookeeper** on port `2181`
- **Kafka UI** on port `8090` → http://localhost:8090

### Run Application
```bash
./gradlew bootRun
```

### Access
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Kafka UI**: http://localhost:8090

## Event Flow (Outbox Pattern)

```
1. Client calls POST /api/pix/transfer
2. Within @Transactional:
   ├── Save Transaction (status: COMPLETED)
   ├── Save LedgerEntry (DEBIT + CREDIT)
   ├── Save AuditLog
   └── Save OutboxEvent (status: PENDING)
3. OutboxPublisher (every 5s):
   ├── SELECT * FROM outbox_events WHERE status = 'PENDING'
   ├── Publish to Kafka topic
   └── UPDATE status = 'SENT'
4. Kafka consumers process independently:
   ├── AuditConsumer → additional audit trail
   └── NotificationConsumer → push notifications (future)
```

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| Ledger as source of truth | Balance in Account is `@Transient`, calculated from SUM(CREDIT) - SUM(DEBIT). Prevents data inconsistency. |
| Outbox over direct Kafka publish | If Kafka is down, events are not lost. They stay in the outbox table until successfully published. |
| Idempotency at controller level | Header-based, so it works regardless of business logic changes. |
| PIX key resolves destination | Transfer uses PIX key (not account number) to find recipient — mirrors real-world behavior. |
| Status lifecycle on transactions | Enables async processing and provides visibility into transfer progress. |

## Database Schema

```sql
-- Core tables
accounts          -- Customer accounts (PF/PJ)
pix_keys          -- PIX keys linked to accounts (max 5)
transactions      -- Transfer records with status lifecycle
ledger_entries    -- Double-entry financial records (immutable)

-- Infrastructure tables
outbox_events     -- Pending events for Kafka (Outbox Pattern)
idempotency_keys  -- Processed request cache (Idempotency)
audit_logs        -- Immutable operation history (Compliance)
```

## License

This project is for educational and portfolio purposes.
