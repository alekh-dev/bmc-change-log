# BMC Platform — Module Inventory & Trace ID Analysis

**Date:** 2026-12-08  
**Scope:** All Spring Boot backend modules in `/home/tattva/Documents/BMC/`

---

## 1. Project Module Inventory

The workspace contains **7 backend modules** (all Spring Boot / Java) plus the React frontend.

| # | Module Directory | Artifact ID | Spring Boot | Port | Context Path | Purpose |
|---|---|---|---|---|---|---|
| 1 | `aadhar-service-v1` | `aadhar-service-v1` | 3.3.7 | 8081 | `/aadhar-service-v1` | Aadhaar OTP verification via ePramaan vault (ADV Secure Vault connector) |
| 2 | `bmc-service-v1` | `bmc` | 3.3.5 | — | — | Core BMC scheme applications, MBG/ALF workflow, user management |
| 3 | `deonar-v1` | `deonar` | 3.3.7 | — | — | Deonar abattoir operations — auctions, animal assignment, vehicle, inspection, collection fee |
| 4 | `ebinder-v1` | `e-binder` | 3.3.5 | 8088 | `/ebinder-v1` | E-Binder disciplinary enquiries (PE, DE, Chargesheet, Hearings, Appeal, Review, SAP integration) |
| 5 | `emarket-v1` | `emarket` | 3.3.5 | — | — | E-Market tenancy, rent dispatch, demand, escalation, revocation, partner change |
| 6 | `employee-service` | `employee-service` | 3.3.5 | — | — | Employee master data, HRMS integration, transit-local employee management |
| 7 | `inventory` | `inventory` | 3.3.7 | — | — | Inventory items, type master, quantity management, OTP-based SMS notifications |
| — | `frontend/micro-ui/web` | `@tattvafoundation/digit-ui-*` | — | — | — | React 17 micro-frontend (DIGIT UI), includes `ebe` module for E-Binder UI |

---

## 2. Trace ID — What It Is

A **Trace ID** (also called Correlation ID in DIGIT) is a unique identifier assigned to every incoming HTTP request.  
It travels through the entire execution path: HTTP → Service → Kafka → Persister.  
Every log line emitted during that request carries the same Trace ID, so the support/dev team can search logs by it and reconstruct exactly what happened.

In the DIGIT/UPYOG ecosystem this is provided by the **`org.egov.services:tracer`** library, which:
- Registers a servlet filter that reads `correlationId` from the HTTP request header (or generates a new UUID)
- Puts it into **SLF4J MDC** (`correlationId` key) → all log statements automatically include it
- Propagates it through Kafka via `CustomKafkaTemplate` (producer side) and `HashMapDeserializer` (consumer side)

---

## 3. Trace ID Implementation — Module by Module

### Module 1 · `aadhar-service-v1`

| Check | Status |
|---|---|
| `org.egov.services:tracer` in pom.xml | ❌ **ABSENT** |
| `@Import(TracerConfiguration.class)` in Main | ❌ **ABSENT** |
| `HashMapDeserializer` in application.properties | ❌ **ABSENT** |
| `tracer.detailed.tracing.enabled` | ❌ **ABSENT** |
| Kafka `CustomKafkaTemplate` | ❌ **ABSENT** |

**Conclusion: Trace ID is NOT implemented.**  
This module is a lightweight Aadhaar vault proxy. It has no egov-tracer dependency at all. No Kafka; requests are synchronous REST calls to the ePramaan vault. If tracing is needed, the tracer dependency and `@Import(TracerConfiguration.class)` must be added.

---

### Module 2 · `bmc-service-v1`

| Check | Status | Detail |
|---|---|---|
| `org.egov.services:tracer` in pom.xml | ✅ Present | version `2.9.0-SNAPSHOT` |
| `@Import(TracerConfiguration.class)` in Main | ✅ Active | `Main.java` line 11 |
| `HashMapDeserializer` in application.properties | ✅ Present | line 33 |
| `tracer.detailed.tracing.enabled` | ✅ `true` | line 180 |
| Kafka producer | ⚠️ Plain `KafkaTemplate` | `Producer.java` — trace NOT propagated to Kafka producer |
| `CustomException` / `ErrorRes` usage | ✅ Widespread | error handling uses tracer models |

**Conclusion: HTTP Trace ID is fully active. Kafka producer does not propagate the trace ID** (uses plain `KafkaTemplate` instead of `CustomKafkaTemplate`). Kafka consumer side is covered by `HashMapDeserializer`.

---

### Module 3 · `deonar-v1`

| Check | Status | Detail |
|---|---|---|
| `org.egov.services:tracer` in pom.xml | ✅ Present | version `2.9.0-SNAPSHOT` |
| `@Import(TracerConfiguration.class)` in Main | ✅ Active | `Main.java` line 11 |
| **Local `TracerConfiguration` override** | ⚠️ **Custom copy** | `src/main/java/org/egov/tracer/config/TracerConfiguration.java` — a local in-source replacement for the jar's config |
| Local `TracerFilter` | ✅ Custom | `org/egov/tracer/http/filters/TracerFilter.java` — overrides jar filter |
| `HashMapDeserializer` in application.properties | ✅ Present | line 26 |
| `tracer.filter.enabled=true` | ✅ | line 137 (custom property read by local `TracerProperties`) |
| `tracer.filterSkipPattern` | ✅ Configured | skips `/health`, `/metrics`, swagger, static assets |
| `tracer.detailed.tracing.enabled` | ❌ Not set | uses `tracer.filter.enabled` instead |
| Kafka producer | ⚠️ Plain `KafkaTemplate` | `Producer.java` — trace NOT propagated to Kafka producer |
| MDC direct usage | ✅ | `KpiQueryExecutor.java` — manually saves/restores MDC context map across async threads |

**Conclusion: HTTP Trace ID is fully active via a custom local TracerConfiguration (not the jar's default). The local copy also adds `filterSkipPattern` support. Kafka producer does not propagate the trace ID. MDC is carefully managed in async KPI query threads.**

---

### Module 4 · `ebinder-v1`

| Check | Status | Detail |
|---|---|---|
| `org.egov.services:tracer` in pom.xml | ✅ Present | version `2.9.0-SNAPSHOT` |
| `@Import(TracerConfiguration.class)` in Main | ✅ Active | `Main.java` line 12 |
| `HashMapDeserializer` in application.properties | ✅ Present | line 26 |
| `tracer.detailed.tracing.enabled` | ✅ `true` | line 127 |
| Kafka producer | ✅ **`CustomKafkaTemplate`** | `Producer.java` — trace IS propagated through Kafka |
| `CustomException` usage | ✅ Widespread | all services, validators, controllers |

**Conclusion: Trace ID is fully implemented end-to-end — HTTP and Kafka both carry the trace ID. This is the most complete tracer setup among all modules.**

---

### Module 5 · `emarket-v1`

| Check | Status | Detail |
|---|---|---|
| `org.egov.services:tracer` in pom.xml | ✅ Present | version `2.9.0-SNAPSHOT` |
| `@Import(TracerConfiguration.class)` in Main (`EmarketApplication.java`) | ✅ Active | `EmarketApplication.java` line 11 |
| `HashMapDeserializer` in application.properties | ✅ Present | line 27 |
| `tracer.detailed.tracing.enabled` | ✅ `true` | line 389 |
| Kafka producer | ⚠️ Plain `KafkaTemplate` | `Producer.java` — trace NOT propagated to Kafka producer |
| `ServiceCallException` handling | ✅ | `RentDispatchService.java` uses tracer's `ServiceCallException` to extract upstream error body |

**Conclusion: HTTP Trace ID is fully active. Kafka producer does not propagate the trace ID.**

---

### Module 6 · `employee-service`

| Check | Status | Detail |
|---|---|---|
| `org.egov.services:tracer` in pom.xml | ✅ Present | version `2.9.0-SNAPSHOT` |
| `@Import(TracerConfiguration.class)` in Main | ✅ Active | `Main.java` line 11 |
| `HashMapDeserializer` in application.properties | ✅ Present | line 25 |
| `tracer.detailed.tracing.enabled` | ✅ `true` | line 87 |
| Kafka producer | ✅ **`CustomKafkaTemplate`** | `Producer.java` — trace IS propagated through Kafka |
| `CustomException` usage | ✅ | `EmployeeService.java` |

**Conclusion: Trace ID is fully implemented end-to-end — HTTP and Kafka both carry the trace ID.**

---

### Module 7 · `inventory`

| Check | Status | Detail |
|---|---|---|
| `org.egov.services:tracer` in pom.xml | ✅ Present | version `2.9.0-SNAPSHOT` |
| `@Import(TracerConfiguration.class)` in Main | ✅ Active | `Main.java` line 13 (`@Import(TracerConfiguration.class)`) |
| Old commented line | ⚠️ Dead code | `Main.java` line 11 has `//@Import({ TracerConfiguration.class })` — cleanup needed |
| **Duplicate `@Import` in `OtpConfiguration`** | ⚠️ Redundant | `OtpConfiguration.java` also has `@Import({TracerConfiguration.class})` — harmless but redundant |
| `HashMapDeserializer` in application.properties | ✅ Present | line 28 |
| `tracer.detailed.tracing.enabled` | ✅ `true` | line 147 |
| Kafka producer (`Producer.java`) | ⚠️ Plain `KafkaTemplate` | main producer does NOT propagate trace |
| Kafka OTP SMS (`InventoryOtpSMSRepository`) | ✅ `CustomKafkaTemplate` | SMS notifications carry trace ID |
| `CustomException` usage | ✅ Widespread | services and tests |

**Conclusion: HTTP Trace ID is fully active. Main Kafka producer does not propagate trace ID; only the OTP SMS producer does. Minor code-cleanliness issues: one commented-out `@Import` and a redundant `@Import` in OtpConfiguration.**

---

## 4. Summary Table

| Module | Tracer Dep | HTTP Trace | Kafka Consumer | Kafka Producer (trace) | `detailed.tracing` | Status |
|---|:---:|:---:|:---:|:---:|:---:|---|
| `aadhar-service-v1` | ❌ | ❌ | ❌ | ❌ | ❌ | **Not implemented** |
| `bmc-service-v1` | ✅ | ✅ | ✅ | ⚠️ Plain KT | ✅ | Partial — no Kafka producer trace |
| `deonar-v1` | ✅ | ✅ (custom) | ✅ | ⚠️ Plain KT | ✅ (via filter.enabled) | Partial — custom filter, no Kafka producer trace |
| `ebinder-v1` | ✅ | ✅ | ✅ | ✅ CustomKT | ✅ | **Full end-to-end** |
| `emarket-v1` | ✅ | ✅ | ✅ | ⚠️ Plain KT | ✅ | Partial — no Kafka producer trace |
| `employee-service` | ✅ | ✅ | ✅ | ✅ CustomKT | ✅ | **Full end-to-end** |
| `inventory` | ✅ | ✅ | ✅ | ⚠️ Partial (only SMS) | ✅ | Partial — main Kafka producer lacks trace |

**KT = KafkaTemplate, CustomKT = CustomKafkaTemplate**

---

## 5. Gaps & Recommendations

### Gap 1 — `aadhar-service-v1`: No Trace ID at all
Add to `pom.xml`:
```xml
<dependency>
  <groupId>org.egov.services</groupId>
  <artifactId>tracer</artifactId>
  <version>2.9.0-SNAPSHOT</version>
</dependency>
```
Add to `Main.java`:
```java
@Import({ TracerConfiguration.class })
```
Add to `application.properties`:
```properties
tracer.detailed.tracing.enabled=true
```

### Gap 2 — `bmc-service-v1`, `emarket-v1`, `inventory` (main Producer): Kafka producer trace not propagated
In each `Producer.java`, change:
```java
// Before
private KafkaTemplate<String, Object> kafkaTemplate;
// After
private CustomKafkaTemplate<String, Object> kafkaTemplate;
```
Import: `org.egov.tracer.kafka.CustomKafkaTemplate`

### Gap 3 — `inventory/Main.java`: Dead commented line
Remove the commented-out `//@Import({ TracerConfiguration.class })` on line 11 and the redundant `@Import` in `OtpConfiguration.java`.

### Gap 4 — `deonar-v1`: Local TracerConfiguration copy may drift from upstream
The local copy in `org/egov/tracer/config/` was written to fix a Spring Boot 3 compatibility issue with the upstream jar. If the jar is updated, the local copy must be kept in sync. Consider tracking this explicitly.

---

*Generated by Claude Code on 2026-12-08*
