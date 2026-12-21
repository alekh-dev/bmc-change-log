# EBinder — Trace ID Setup (ebinder-v1)

**Date:** 2026-12-08  
**Author:** alekh-dev  
**Module:** `ebinder-v1` · Port 8088 · Context `/ebinder-v1`  
**Other modules:** ✅ All complete — see individual module docs below

---

## What is a Trace ID?

A **Trace ID** (Correlation ID) is a unique identifier assigned to every incoming HTTP request.  
It travels through the entire execution path — HTTP layer → service layer → Kafka → persister — so every log line emitted during that request carries the same ID.

**Why it matters:**
- Support team can search logs by Trace ID to find exactly what happened for one request
- Developers can pinpoint which step failed without reading all logs
- When an API returns an error, the `traceId` in the response body links directly to server logs
- Works across service boundaries (HTTP → Kafka → egov-persister)

---

## Library Used

**`org.egov.services:tracer`** — the standard DIGIT/UPYOG tracing library.

```xml
<dependency>
    <groupId>org.egov.services</groupId>
    <artifactId>tracer</artifactId>
    <version>2.9.0-SNAPSHOT</version>
</dependency>
```

| Class in jar | Purpose |
|---|---|
| `TracerConfiguration` | Spring `@Configuration` — registers `TracerFilter` automatically |
| `TracerFilter` | Servlet filter — reads/generates Trace ID on every HTTP request, puts it into MDC |
| `CustomKafkaTemplate` | Kafka producer wrapper — injects Trace ID into message headers before sending |
| `HashMapDeserializer` | Kafka consumer deserializer — reads Trace ID from headers, re-injects into MDC |
| `CustomException` | Standard eGov error model used in `GlobalExceptionHandler` |

---

## Complete Flow (ebinder-v1)

```
HTTP Request
   │  Header: correlationId: abc-123   (optional — auto-generated UUID if absent)
   ▼
┌──────────────────────────────────────────┐
│             TracerFilter                 │  ← registered by TracerConfiguration
│  reads/generates Trace ID               │
│  MDC.put("correlationId", "abc-123")    │
│  adds traceId to HTTP response header   │
└──────────────────┬───────────────────────┘
                   │
                   ▼
        Controller → Service → Repository
        (every log line prints: [TraceId: abc-123])  ← logback-spring.xml
                   │
          if ERROR ▼
        GlobalExceptionHandler
        reads MDC → puts traceId in JSON error response body
                   │
                   ▼
        CustomKafkaTemplate.send()
        injects abc-123 into Kafka message header
                   │  Kafka topic (e.g. save-pe-enquiry)
                   ▼
        egov-persister (HashMapDeserializer)
        re-injects abc-123 into MDC
        persister logs also carry same Trace ID
```

---

## ebinder-v1 — Implementation Details

**Port:** 8088 · **Context:** `/ebinder-v1` · **Spring Boot:** 3.3.5 · **Package:** `digit`  
**Current Status:** ✅ **Complete — all 6 pieces in place**

| # | Piece | File | Role | Trace ID action |
|---|---|---|---|---|
| 1 | Dependency | [pom.xml](../BMC/ebinder-v1/pom.xml) | Library | Brings the tracer jar into classpath |
| 2 | Activation | [Main.java](../BMC/ebinder-v1/src/main/java/digit/Main.java) | **GENERATE** | `TracerFilter` reads incoming header OR **generates new UUID** |
| 3 | Kafka Producer | [kafka/Producer.java](../BMC/ebinder-v1/src/main/java/digit/kafka/Producer.java) | **PROPAGATE** | Injects Trace ID into every Kafka message header |
| 4 | Kafka Consumer | [application.properties](../BMC/ebinder-v1/src/main/resources/application.properties) | **PROPAGATE** | `HashMapDeserializer` re-injects Trace ID on Kafka consumer side |
| 5 | Log Output | [logback-spring.xml](../BMC/ebinder-v1/src/main/resources/logback-spring.xml) | **PRINT** | Prints Trace ID on every log line via `%X{correlationId}` |
| 6 | Error Response | [GlobalExceptionHandler.java](../BMC/ebinder-v1/src/main/java/digit/web/controllers/GlobalExceptionHandler.java) | **EXPOSE** | Puts Trace ID in every API error response body |

---

### Piece 1 · Dependency — `pom.xml` (line 129–131)

```xml
<dependency>
    <groupId>org.egov.services</groupId>
    <artifactId>tracer</artifactId>
    <version>2.9.0-SNAPSHOT</version>
</dependency>
```

Resolved from eGov Nexus (already configured in `pom.xml` repositories):
- `https://nexus-repo.egovernments.org/nexus/content/repositories/snapshots/`
- `https://nexus-repo.digit.org/nexus/content/repositories/snapshots/`

---

### Piece 2 · Activation — `Main.java` (line 12)

```java
import org.egov.tracer.config.TracerConfiguration;
import org.springframework.context.annotation.Import;

@Import({ TracerConfiguration.class })   // ← loads TracerFilter into Spring context
@SpringBootApplication
public class Main {
    public static void main(String[] args) throws Exception {
        SpringApplication.run(Main.class, args);
    }
}
```

`TracerConfiguration` auto-registers `TracerFilter` as a servlet filter. No other bean or config needed.

---

### Piece 3 · Kafka Trace Propagation — `kafka/Producer.java`

```java
import org.egov.tracer.kafka.CustomKafkaTemplate;

@Service
@Slf4j
public class Producer {

    @Autowired
    private CustomKafkaTemplate<String, Object> kafkaTemplate;  // NOT plain KafkaTemplate

    public void push(String topic, Object value) {
        kafkaTemplate.send(topic, value);
    }
}
```

`CustomKafkaTemplate` reads `MDC.get("correlationId")` before every `send()` and injects it as a Kafka message header. The egov-persister consumer picks it up via `HashMapDeserializer`.

---

### Piece 4 · Properties — `application.properties`

```properties
# line 26 — Kafka consumer re-injects Trace ID from message header into MDC
spring.kafka.consumer.value-deserializer=org.egov.tracer.kafka.deserializer.HashMapDeserializer

# line 127 — enables verbose per-step trace logging
tracer.detailed.tracing.enabled=true
```

---

### Piece 5 · Log Output — `logback-spring.xml` (NEW — added 2026-12-08)

**File:** `src/main/resources/logback-spring.xml`

```xml
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>
                %d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [TraceId: %X{correlationId:-NO_TRACE}] %-5level %logger{40} - %msg%n
            </pattern>
        </encoder>
    </appender>
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
    </root>
    <logger name="digit" level="DEBUG" additivity="false">
        <appender-ref ref="CONSOLE"/>
    </logger>
</configuration>
```

**Why this is required:**  
`TracerFilter` puts the Trace ID into MDC (in-memory map). Without `logback-spring.xml`, MDC is never read and the Trace ID never appears in any log line. The pattern `%X{correlationId}` is the bridge between MDC and the actual log output.

**Log output with this file:**
```
2026-12-08 10:23:45.123 [http-nio-8088-exec-1] [TraceId: abc-123] INFO  digit.service.PeEnquiryService - PE created
2026-12-08 10:23:45.130 [http-nio-8088-exec-1] [TraceId: abc-123] INFO  digit.kafka.Producer - Message sent to topic: save-pe-enquiry
```

---

### Piece 6 · Trace ID in Error Responses — `GlobalExceptionHandler.java` (UPDATED — 2026-12-08)

**File:** `src/main/java/digit/web/controllers/GlobalExceptionHandler.java`

Added `import org.slf4j.MDC` and updated the `error()` method:

```java
private ResponseEntity<Map<String, Object>> error(String code, String message, HttpStatus status) {
    String traceId = MDC.get("correlationId");   // ← reads from MDC

    Map<String, Object> error = new HashMap<>();
    error.put("code", code);
    error.put("message", message);
    if (traceId != null) error.put("traceId", traceId);       // ← NEW

    Map<String, Object> responseInfo = new HashMap<>();
    responseInfo.put("status", "FAILED");
    if (traceId != null) responseInfo.put("correlationId", traceId);  // ← NEW

    ...
}
```

**Error response now looks like:**
```json
{
  "error": {
    "code": "INVALID_REQUEST",
    "message": "...",
    "traceId": "abc-123-xyz"
  },
  "ResponseInfo": {
    "correlationId": "abc-123-xyz",
    "status": "FAILED"
  }
}
```

Support team copies `traceId` from the error response → searches server logs → sees the full execution trace.

---

## Files Changed in ebinder-v1

| File | Type | Change |
|---|---|---|
| `pom.xml` | Pre-existing | `tracer:2.9.0-SNAPSHOT` already present |
| `src/main/java/digit/Main.java` | Pre-existing | `@Import({ TracerConfiguration.class })` already present |
| `src/main/java/digit/kafka/Producer.java` | Pre-existing | `CustomKafkaTemplate` already in use |
| `src/main/resources/application.properties` | Pre-existing | `HashMapDeserializer` + `tracer.detailed.tracing.enabled=true` already set |
| `src/main/resources/logback-spring.xml` | **NEW** | Created — makes Trace ID visible in every log line |
| `src/main/java/digit/web/controllers/GlobalExceptionHandler.java` | **UPDATED** | Added `traceId` and `correlationId` to all error responses |

---

## How to Test in Postman

**Step 1** — Start the service:
```bash
cd ebinder-v1 && mvn spring-boot:run
```
Wait for: `Started Main in X.XXX seconds`

**Step 2** — Add custom Trace ID in request header:
```
Key:    correlationId
Value:  TEST-TRACE-001
```

**Step 3** — Call any API, e.g.:
```
POST http://localhost:8088/ebinder-v1/pe/_search
```

**Step 4** — Check results:

| Where | What you see |
|---|---|
| Response Headers | `correlationId: TEST-TRACE-001` |
| Server logs | `[TraceId: TEST-TRACE-001]` on every line |
| Error response body | `"traceId": "TEST-TRACE-001"` |

If no `correlationId` header is sent → filter auto-generates a UUID → visible in response headers.

---

## Current Status — All Modules

| Module | Trace ID Status | Doc |
|---|---|---|
| `ebinder-v1` | ✅ **Complete** (all 6 pieces) | [EBE_TRACE_ID_SETUP.md](EBE_TRACE_ID_SETUP.md) ← this file |
| `inventory` | ✅ **Complete** | [INVENTORY_TRACE_ID_SETUP.md](INVENTORY_TRACE_ID_SETUP.md) |
| `employee-service` | ✅ **Complete** | [EMPLOYEE_SERVICE_TRACE_ID_SETUP.md](EMPLOYEE_SERVICE_TRACE_ID_SETUP.md) |
| `bmc-service-v1` | ✅ **Complete** | [BMC_SERVICE_TRACE_ID_SETUP.md](BMC_SERVICE_TRACE_ID_SETUP.md) |
| `deonar-v1` | ✅ **Complete** | [DEONAR_TRACE_ID_SETUP.md](DEONAR_TRACE_ID_SETUP.md) |
| `emarket-v1` | ✅ **Complete** | [EMARKET_TRACE_ID_SETUP.md](EMARKET_TRACE_ID_SETUP.md) |
| `aadhar-service-v1` | ✅ **Complete** (no Kafka) | [AADHAR_SERVICE_TRACE_ID_SETUP.md](AADHAR_SERVICE_TRACE_ID_SETUP.md) |

---

## Checklist for Future Modules (Phase 2)

When extending Trace ID to other modules, follow this checklist using `ebinder-v1` as the reference:

- [ ] **`pom.xml`** — add `tracer:2.9.0-SNAPSHOT` dependency + eGov SNAPSHOT repos
- [ ] **`Main.java`** — add `@Import({ TracerConfiguration.class })`
- [ ] **`application.properties`** — add `HashMapDeserializer` (if Kafka consumer) + `tracer.detailed.tracing.enabled=true`
- [ ] **`kafka/Producer.java`** — change `KafkaTemplate` → `CustomKafkaTemplate` (if Kafka producer)
- [ ] **`logback-spring.xml`** — create with `%X{correlationId}` in pattern
- [ ] **`GlobalExceptionHandler.java`** — add `MDC.get("correlationId")` to error responses

---

*Last updated: 2026-12-09 · All 7 modules complete*
