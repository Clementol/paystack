# Paystack

**A production-inspired payment platform built with Java 21 and Spring Boot.**

Paystack models the core capabilities of a modern payment provider: merchant onboarding, API-key authentication, order and payment orchestration, card tokenization, asynchronous event delivery, webhook retries, and settlement processing. It is designed as a modular monolith that demonstrates how reliability, security, and distributed-systems patterns can be applied in a real backend platform.

---

## Why This Project Stands Out

- **End-to-end payment workflows** for orders, authorization, capture, refunds, and state transitions.
- **Reliability-first event processing** using the transactional outbox pattern and Kafka.
- **Secure card data handling** with generated data encryption keys and envelope encryption.
- **Merchant isolation** through JWT and API-key authentication, Redis-backed API-key caching, and merchant-scoped operations.
- **Fault-tolerant webhook delivery** with Redis retry queues, signed payloads, exponential backoff, and a dead-letter queue.
- **Production-style concurrency** with database locking, virtual threads, Redis Lua rate limiting, and configurable payment simulators.

---

## Core Features

### Merchant Platform
- Merchant signup and login
- JWT authentication for dashboard-style operations
- API-key creation, listing, rotation, and revocation
- BCrypt-hashed API-key secrets
- Merchant-specific webhook configuration
- Redis-cached API-key lookups

### Order and Payment Lifecycle
- Create merchant-owned orders
- Initiate payments for card, USSD, and bank transfer methods
- Explicit authorization and capture operations
- Controlled state-machine transitions
- Pessimistic locking for concurrent order and payment updates
- Idempotency support for mutating API requests
- Configurable API-key rate limiting

### Payment Security and Vault
- Card tokenization endpoint
- PAN encryption with AES encryption and a per-card data encryption key
- DEK protection through an application master key
- Token-based charging with sensitive PAN bytes cleared after use
- Card brand detection and card metadata storage

### Event-Driven Operations
- Transactional outbox for database-to-Kafka consistency
- Kafka event publication with idempotent producer settings
- Manual Kafka acknowledgments
- Webhook events derived from payment and order activity
- HMAC-style payload signatures
- Redis scheduling and retry reconciliation
- Database-backed DLQ recording for consumer failures

### Settlement and Reliability
- Scheduled nightly settlement processing
- Concurrent settlement work using Java 21 virtual threads
- Merchant settlement bank details
- Settlement payment relationships and status tracking
- Simulated gateway success/failure behavior
- Configurable payment delay and success rates

---

## Architecture

```mermaid
flowchart LR
    Client[Merchant / API Client] --> Auth[JWT or API-Key Authentication]
    Auth --> API[Spring Boot REST API]

    API -->|JPA| PG[(PostgreSQL)]
    API -->|Cache / Idempotency / Rate Limiting| Redis[(Redis)]
    API -->|Outbox| Kafka[(Apache Kafka)]

    subgraph Platform[Paystack Modular Monolith]
        API
        Payment[Payment Engine]
        Vault[Card Vault]
        Webhooks[Webhook Engine]
        Settlement[Settlement Engine]
    end

    Kafka --> Webhooks
    Webhooks -->|Signed HTTP Delivery| Merchant[Merchant Webhook Endpoint]
    Settlement --> PG
```

The application is organized around domain boundaries:

```text
src/main/java/com/codingshuttle/paystack
├── common          Shared entities, exceptions, idempotency, rate limiting, security utilities
├── merchant        Signup, login, API keys, merchant context, webhook configuration
├── payment         Orders, payments, gateways, processors, state machine, outbox
├── vault           Card tokenization and encryption
└── operations      Webhooks, settlement, DLQ, and scheduled processing
```

---

## Technology Stack

| Category | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2 |
| Security | Spring Security, JWT (JJWT), BCrypt |
| Persistence | Spring Data JPA, PostgreSQL |
| Caching and Distributed State | Spring Data Redis |
| Messaging | Apache Kafka, Spring Kafka |
| Mapping | MapStruct |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Concurrency | Java virtual threads |

---

## API Overview

All API routes run from the same application, with separate authentication chains based on route.

| Route | Authentication | Purpose |
|---|---|---|
| `POST /v1/auth/signup` | Public | Register a merchant |
| `POST /v1/auth/login` | Public | Obtain a JWT |
| `/v1/merchants/**` | JWT | Manage API keys and webhook configuration |
| `POST /v1/orders` | API key | Create an order |
| `POST /v1/payments` | API key | Initiate a payment |
| `POST /v1/payments/{paymentId}/capture` | API key | Capture a payment |
| `POST /v1/vault/tokenize` | API key | Tokenize card details |
| `POST /webhook/success` | Public test endpoint | Receive a successful webhook example |

### Authentication

Dashboard-style routes require a bearer token:

```http
Authorization: Bearer <JWT>
```

Payment-platform routes require HTTP Basic authentication using the API key ID and secret:

```http
Authorization: Basic <base64(api-key-id:api-key-secret)>
X-Idempotency-Key: <unique-request-key>
```

Mutating requests with `X-Idempotency-Key` are cached by merchant and key. Completed responses can be replayed for 24 hours, while concurrent claims are held temporarily and rejected until the original request finishes.

---

## Reliability Patterns

- **Transactional Outbox:** payment events are created with the business transaction and published through a scheduled poller, reducing the risk of lost domain events.
- **Payment State Machine:** transitions are centralized and reject invalid lifecycle changes.
- **Pessimistic Locking:** order and payment reads for writes help protect state under concurrent requests.
- **Idempotency:** Redis-backed request claims prevent duplicate processing and replay completed responses.
- **Rate Limiting:** fixed-window or Redis Lua sliding-window implementations are supported.
- **Webhook Retry Queue:** due deliveries are scheduled in Redis and reconciled against PostgreSQL.
- **Kafka Error Isolation:** database outages preserve records for retry, while logical consumer errors are recorded for DLQ handling.
- **Virtual Threads:** scheduled settlement and webhook delivery use lightweight threads for I/O-heavy work.

---

## Configuration

The application reads configuration from environment variables with development-friendly defaults.

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/paystack-db` | PostgreSQL JDBC URL |
| `DB_USER` | none | PostgreSQL username |
| `DB_PASS` | none | PostgreSQL password |
| `JWT_SECRET_KEY` | none | JWT signing secret |
| `MASTER_KEY` | none | Vault master encryption key |
| `KAFKA_BROKERS` | `localhost:29092` | Kafka bootstrap servers |

Redis is accessed through Spring Boot's standard Redis configuration. The local application expects Redis on the framework default host unless custom Redis properties are added.

> **Security note:** use strong, environment-specific values for `JWT_SECRET_KEY` and `MASTER_KEY`. Do not commit real credentials or card data.

---

## Local Setup

### Prerequisites

- JDK 21
- Maven 3.9+ or the included Maven Wrapper
- PostgreSQL
- Redis
- Apache Kafka

### 1. Create the database

```sql
CREATE DATABASE "paystack-db";
```

### 2. Export required environment variables

```bash
export DB_URL="jdbc:postgresql://localhost:5432/paystack-db"
export DB_USER="postgres"
export DB_PASS="postgres"
export JWT_SECRET_KEY="replace-with-a-long-random-secret"
export MASTER_KEY="replace-with-a-secure-encryption-key"
export KAFKA_BROKERS="localhost:29092"
```

### 3. Start Redis and Kafka

Start your preferred local Redis and Kafka distributions, or run them through Docker. Kafka must be available on the configured broker address.

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The application starts on port `8080` by default.

### 5. Build and test

```bash
./mvnw clean test
./mvnw clean package
```

---

## Example Workflow

1. Register a merchant with `POST /v1/auth/signup`.
2. Sign in with `POST /v1/auth/login` to obtain a JWT.
3. Create an API key using `/v1/merchants/api-keys`.
4. Configure a webhook target under `/v1/merchants/webhooks`.
5. Create an order with the API key.
6. Initiate a card, USSD, or bank-transfer payment.
7. Capture an authorized payment or allow the simulated gateway callback to resolve it.
8. Consume signed payment events at the configured webhook endpoint.

---

## Project Status

This repository is a backend engineering portfolio project and integration platform. It includes substantial domain logic, infrastructure, and resiliency patterns, and is structured to be extended with richer test coverage, live payment-provider adapters, migrations, observability, and deployment tooling.
