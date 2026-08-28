# ms-payment-core

Payment orchestration microservice built with **Java 17 + Spring Boot 3 + Gradle**, organised with
**hexagonal architecture** and event-driven through **Apache Kafka**.

[![Java](https://img.shields.io/badge/Java-17-orange)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-green)]()
[![Kafka](https://img.shields.io/badge/Apache-Kafka-black)]()

---

## What it does

```
bff-payment              ms-payment-core                    downstream
    |                          |                                |
    | POST /api/v1/payments    |                                |
    |------------------------->|                                |
    |                          | 1. POST /transactions          |
    |                          |    { customerId, amount,       |
    |                          |      entity }  <- config       |
    |                          |------------------------------->| ms-transaction-core
    |                          |<-------------------------------|
    |                          |    { transactionId }           |
    |                          |                                |
    |                          | 2. publish (async, non blocking)
    |                          |- - - - - - - - - - - - - - - ->| Kafka
    |                          |    payments.transaction.created|
    |                          |                                |
    |                          | 3. POST /bank/payments         |
    |                          |------------------------------->| ms-bank-facade
    |                          |<-------------------------------|
    |<-------------------------|    201 Created                 |
    | 201 Created              |                                |
```

The service answers **201 Created only when the bank facade confirms with 201**. Any other outcome
is surfaced as `422 Unprocessable Entity`.

---

## Design decisions worth highlighting

### The `entity` field comes from configuration, not from the caller

`ms-payment-core.transaction.entity` identifies the originating platform for the transaction
service. Because it is served by Spring Cloud Config, the same artifact can be deployed for
different platforms without a rebuild, and a caller can never spoof it.

### Kafka publication is asynchronous and cannot break a payment

Publishing the transaction id is observability, not a business precondition. `TransactionEventService`
therefore:

- runs the publication on a **dedicated `ThreadPoolTaskExecutor`** through
  `CompletableFuture.runAsync(Runnable, Executor)`, so a slow broker cannot exhaust the HTTP worker
  threads that serve incoming payments;
- **swallows failures** via `exceptionally(...)`, logging them instead of propagating;
- returns the `CompletableFuture` so callers and tests can await completion when they need to.

The producer uses the transaction id as the message key, which keeps ordering per transaction, and
enables idempotence (`enable.idempotence=true`, `acks=all`).

---

## Hexagonal architecture

```
com.payments.core
|
|-- domain/                        <- pure records, no framework
|   |-- PaymentOrder
|   |-- TransactionRequest
|   |-- TransactionEvent
|   |-- BankPaymentRequest
|   `-- PaymentResult
|
|-- application/
|   |-- port/in/CreatePaymentCommand
|   |-- port/out/
|   |   |-- TransactionRepository
|   |   |-- TransactionEventPublisher
|   |   `-- BankFacadeRepository
|   |-- service/TransactionEventService     <- async publication
|   `-- usecase/CreatePaymentUseCase
|
`-- adapter/
    |-- controller/                <- HTTP in
    |-- rest/                      <- HTTP out (transaction service, bank facade)
    `-- kafka/                     <- events out
```

Boundaries are enforced by **ArchUnit** (`HexagonalArchitectureTest`): the domain may not reference
Spring or Kafka, and the application layer may not reference adapters.

---

## Running locally

```bash
export CLOUD_CONFIG_HOST=http://localhost:8888

# A local broker is enough
docker run -d --name kafka -p 9092:9092 apache/kafka:3.7.0

./gradlew bootRun
```

Swagger UI: <http://localhost:8080/ms-payment-core/swagger-ui.html>

---

## Testing

```bash
./gradlew test
./gradlew check      # + 80% line coverage gate
```

| Test | What it protects |
|---|---|
| `CreatePaymentUseCaseTest` | orchestration order, configured `entity`, event payload, facade contract, short-circuit on failure |
| `TransactionEventServiceTest` | asynchronous publication, executor usage, failures never propagate |
| `TransactionProducerAdapterTest` | topic, message key, broker failure tolerance |
| `TransactionRestAdapterTest` | outbound contract and empty / failed responses |
| `BankFacadeRestAdapterTest` | only 201 counts as accepted |
| `PaymentControllerAdapterTest` | HTTP contract, validation, 422 mapping |
| `HexagonalArchitectureTest` | the architecture itself |

---

## Kubernetes

```bash
kubectl apply -f k8s/dev   -n payments-dev
kubectl apply -f k8s/qa    -n payments-qa
kubectl apply -f k8s/prod  -n payments-prod
```

---

## API

### `POST /api/v1/payments`

```json
{
  "customerId": 4321,
  "amount": 15990.00,
  "reason": "Online payment",
  "urlResponseOk": "https://payments.example.com/checkout/success",
  "urlResponseNonOk": "https://payments.example.com/checkout/failure"
}
```

`201 Created`

```json
{
  "transactionId": "TRX-3f9a12c4",
  "status": "CREATED"
}
```

| Status | Meaning |
|---|---|
| 400 | invalid body |
| 422 | the bank did not confirm the payment |
| 502 | the transaction service or the bank facade is unavailable |

### Event published

Topic `payments.transaction.created`, key = `transactionId`:

```json
{
  "transactionId": "TRX-3f9a12c4",
  "customerId": 4321,
  "createdAt": "2026-08-12T10:15:30-04:00"
}
```

---

## Related repositories

| Repository | Role |
|---|---|
| [`payment-config-repo`](../payment-config-repo) | externalized configuration |
| [`bff-payment`](../bff-payment) | channel-facing BFF |
| [`ms-bank-facade`](../ms-bank-facade) | SOAP integration with the external bank |
| [`bff-webhook-payment`](../bff-webhook-payment) | payment status callbacks |
