# transaction-categorisation-engine

A production-quality Spring Boot 3.x microservice built to ingest financial transactions in bulk, classify them by merchant name using an ordered Strategy design pattern (rule-based matching first, LLM-based fallback second), and provide rich spend analytics.

---

## 1. System Architecture

Below is a high-level representation of how transactions flow through the ingestion, categorization, and query systems:

```
                  ┌──────────────────────────────┐
                  │        REST API Client       │
                  └──────┬────────────────┬──────┘
                         │ (Ingest/Query) │ (Rules CRUD)
                         ▼                ▼
             ┌──────────────────────┐  ┌──────────────────────┐
             │ TransactionService   │  │     RuleService      │
             └──────────┬───────────┘  └──────────┬───────────┘
                        │                         │
                        ▼                         ▼
             ┌──────────────────────┐  ┌──────────────────────┐
             │      Database        ├─►│    RuleBasedStrategy │(Order 1)
             │      (MySQL)         │  └──────────────────────┘
             └──────────────────────┘             ▲
                        ▲                         │ (fallback)
                        │                         ▼
             ┌──────────┴───────────┐  ┌──────────────────────┐
             │ Categorisation       ├─►│  FallbackLlmStrategy │(Order 2)
             │ Orchestrator (Async) │  └──────────┬───────────┘
             └──────────────────────┘             │
                                                  ▼
                                       ┌──────────────────────┐
                                       │     Gemini API       │
                                       │     (LlmClient)      │
                                       └──────────────────────┘
```

---

## 2. Technical Stack & Key Decisions

- **Java 17 & Spring Boot 3.3.1**
- **Spring Data JPA & MySQL**
- **Liquibase Database Migrations**
- **Lombok & Jackson**
- **JUnit 5, Mockito, Testcontainers, and Awaitility**

### Why Liquibase Was Chosen
Liquibase was chosen over Flyway and schema.sql for several production-grade reasons:
1. **XML/YAML Schema Portability**: Liquibase abstract changesets allow running database-agnostic schema changes, which makes it easy to switch the backend DB.
2. **Pre-conditions & Rollback Support**: Liquibase has native XML-based rollback scripts and validation checks (`<preConditions>`) that execute before applying changes.
3. **Seed Data Management**: Easily maps structured reference rules data and controls conditional data execution per active Spring profile.

### Strategy Design Pattern & Extensibility
The categorization engine uses a **Strategy design pattern** to resolve merchant categories:
1. **Rule-Based Matching (`RuleBasedStrategy`)**: Scans keyword substring matches in active database rules, sorted by highest priority.
2. **LLM Fallback (`FallbackLlmStrategy`)**: Sends the merchant name to Google Gemini API to categorise with a confidence score.

#### How to Add a Third Strategy in the Future
To add a new strategy (e.g. an EXACT matching rule strategy or an ML model strategy):
1. Create a new class implementing the `CategorizationStrategy` interface.
2. Annotate it with `@Component` and set `@Order(n)` (where `n` represents the execution order).
3. Implement `categorize(merchantName)` and `getStrategyName()`.
Spring will automatically auto-discover the bean and inject it into the `CategorizationService`'s execution list without needing to edit any existing classes.

---

## 3. Configuration & Running Locally

### Required Environment Variables
Create a `.env` file in the root directory (matching the shape of [.env.example](file:///.env.example)):
```env
GEMINI_API_KEY=your_google_gemini_api_key_here
```

### Running with Docker Compose (Recommended)
This starts both the MySQL database and the microservice inside a shared Docker network.
```bash
docker-compose up -d --build
```
The application will be accessible at `http://localhost:8080`.

### Running Locally without Docker Containerization
Ensure you have a local MySQL server running and create the `transaction_engine` database:
```sql
CREATE DATABASE transaction_engine;
```
Configure your credentials and run via Maven:
```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/transaction_engine?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD=yourpassword
export GEMINI_API_KEY=your_gemini_key

mvn spring-boot:run
```

---

## 4. API Reference & Curl Examples

Swagger UI is available at `http://localhost:8080/swagger-ui.html` when running.

### 4.1 Bulk Ingest Transactions
`POST /api/v1/transactions/bulk`

Ingests financial transactions. Duplicate records are detected and rejected gracefully, permitting partial acceptance.

```bash
curl -X POST http://localhost:8080/api/v1/transactions/bulk \
-H "Content-Type: application/json" \
-d '[
  {
    "merchantName": "UBER *TRIP HELP.UBER.COM",
    "amount": 24.50,
    "currency": "USD",
    "transactionDate": "2026-06-15",
    "source": "BANK_FEED"
  },
  {
    "merchantName": "STARBUCKS CAFE",
    "amount": 5.80,
    "currency": "USD",
    "transactionDate": "2026-06-16",
    "source": "MANUAL"
  }
]'
```

### 4.2 Trigger Asynchronous Categorisation
`POST /api/v1/categorise/trigger`

Fires background classification of all currently uncategorised merchants. Returns immediately.

```bash
curl -X POST http://localhost:8080/api/v1/categorise/trigger
```

### 4.3 Query Transactions
`GET /api/v1/transactions`

Query transactions with pagination, sorting, and optional filtering parameters (`category`, `source`, `fromDate`, `toDate`).

```bash
curl "http://localhost:8080/api/v1/transactions?category=Transport&page=0&size=20&sortBy=transactionDate&sortDir=desc"
```

### 4.4 Manage Rules (Upsert)
`POST /api/v1/rules`

Creates a keyword matching rule or updates it if the keyword exists (case-insensitive).

```bash
curl -X POST http://localhost:8080/api/v1/rules \
-H "Content-Type: application/json" \
-d '{
  "keyword": "UBER",
  "category": "Transport",
  "subCategory": "Rideshare",
  "priority": 1,
  "isActive": true
}'
```

### 4.5 List Rules
`GET /api/v1/rules`

```bash
curl "http://localhost:8080/api/v1/rules?page=0&size=10"
```

### 4.6 Soft Delete Rule
`DELETE /api/v1/rules/{id}`

Deactivates a classification rule (`is_active = false`).

```bash
curl -X DELETE http://localhost:8080/api/v1/rules/1
```

### 4.7 View Spending Analytics
`GET /api/v1/analytics/summary`

```bash
curl "http://localhost:8080/api/v1/analytics/summary?fromDate=2026-06-01&toDate=2026-06-30"
```

---

## 5. Running Tests

### Unit Tests
Pure mock tests validating strategies execution flow, validation rules, and deduplication logic.
```bash
mvn test
```

### Integration Tests
Uses Testcontainers to spin up a transient MySQL container and verify the full API flow. **Note: requires a running Docker environment.**
```bash
mvn verify
```

---

## 6. Known Limitations & Future Work

1. **Transaction Currency Rates**: Analytics totals are aggregated by adding transaction amounts directly. In production, we would convert all non-base currencies using a currency exchange service.
2. **LLM Query Optimization**: Classification is processed per merchant. For a high volume of new merchants, we would execute batch LLM queries to reduce request latency and network load.
3. **Manual Override Tracking**: If a user updates a rule or merchant classification manually, we should implement audit trail logging to track changes over time.
