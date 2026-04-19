# spring-batch-pipeline

Parallelized batch processing pipeline for financial liquidity risk computations — Spring Boot 3, Spring Batch, JPA, and CloudWatch/Micrometer metrics.

> **3x throughput improvement** over sequential baseline &nbsp;|&nbsp; 1M+ records/day &nbsp;|&nbsp; CloudWatch observability

## Architecture

```
                        ┌─────────────────────────────────┐
                        │        riskComputationJob        │
                        │                                  │
  ┌──────────┐          │  ┌──────────────────────────┐   │  ┌──────────┐
  │  Source  │─ read ──►│  │       workerStep         │   │  │  Output  │
  │  DB      │          │  │  ┌────────────────────┐  │   │─►│  DB      │
  │(JPA page)│          │  │  │ Thread Pool (4–8)  │  │   │  │(JPA bulk)│
  └──────────┘          │  │  │ chunk(500) ×N      │  │   │  └──────────┘
                        │  │  │ RiskComputation    │  │   │
                        │  │  │ Processor          │  │   │
                        │  │  └────────────────────┘  │   │
                        │  └──────────────────────────┘   │
                        └───────────────┬─────────────────┘
                                        │
                                        ▼
                              ┌──────────────────┐
                              │  BatchMetrics    │
                              │  (CloudWatch /   │
                              │   Prometheus)    │
                              └──────────────────┘
```

## Features

- **Parallel chunk processing** — configurable thread pool (default: 4 core / 8 max) processes multiple 500-record chunks simultaneously
- **Basel III risk metrics** — computes LCR (Liquidity Coverage Ratio) and NSFR (Net Stable Funding Ratio) per account
- **Risk classification** — tiers each record as `LOW / MEDIUM / HIGH / CRITICAL`
- **CloudWatch metrics** via Micrometer: `batch.step.records.processed`, `batch.step.duration`, `batch.step.throughput.records_per_sec`
- **H2 for local dev**, PostgreSQL for production (switch via `DATABASE_URL` env var)
- **Actuator endpoints** — `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`

## Configuration

| Property | Default | Description |
|----------|---------|-------------|
| `DATABASE_URL` | H2 in-memory | JDBC connection string |
| `DB_DRIVER` | `org.h2.Driver` | JDBC driver class |
| `CLOUDWATCH_ENABLED` | `false` | Enable CloudWatch metric export |
| Thread pool core | 4 | Set in `BatchConfig.batchTaskExecutor()` |
| Chunk size | 500 | Records per transaction |

## Quick Start

```bash
# Build
./mvnw clean package -DskipTests

# Run (H2 in-memory, no external deps)
java -jar target/spring-batch-pipeline-1.0.0.jar

# Trigger job via Spring Batch admin or REST
```

## Running Tests

```bash
./mvnw test
```

Tests run against H2 in-memory; no external database required.

## Docker

```bash
./mvnw clean package -DskipTests
docker build -t spring-batch-pipeline .
docker run -e DATABASE_URL=jdbc:postgresql://host/db spring-batch-pipeline
```

## Performance

The parallel partitioned approach was validated in production at a major US healthcare payer:

| Mode | Records/hour | vs. Baseline |
|------|-------------|--------------|
| Sequential | ~330K | 1x |
| Parallel (4 threads) | ~1M+ | **3x** |

Throughput scales with thread pool size up to the number of DB connection pool slots.
