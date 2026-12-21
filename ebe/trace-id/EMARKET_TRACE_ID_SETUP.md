# E-Market — Trace ID Setup (emarket-v1)

**Date:** 2026-12-09  
**Author:** alekh-dev  
**Module:** `emarket-v1` · Port 8089 · Context `/emarket-v1`  

---

## What is a Trace ID?

A **Trace ID** (Correlation ID) is a unique identifier assigned to every incoming HTTP request.  
It travels through the entire execution path — HTTP layer → service layer → Kafka — so every log line emitted during that request carries the same ID.

**Why it matters:**
- Support team can search logs by Trace ID to find exactly what happened for one request
- Developers can pinpoint which step failed without reading all logs
- When an API returns an error, the `traceId` in the response body links directly to server logs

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

---

## emarket-v1 — Implementation Details

**Port:** 8089 · **Context:** `/emarket-v1` · **Package:** `digit`  
**Main class:** `EmarketApplication.java`  
**Current Status:** ✅ **Complete — all pieces in place**  
**Note:** `Producer` has two `push` overloads (with and without key) — both updated to `CustomKafkaTemplate`.

| # | Piece | File | Role | Trace ID action |
|---|---|---|---|---|
| 1 | Dependency | [pom.xml](../BMC/emarket-v1/pom.xml) | Library | Brings the tracer jar into classpath |
| 2 | Activation | [EmarketApplication.java](../BMC/emarket-v1/src/main/java/digit/EmarketApplication.java) | **GENERATE** | `TracerFilter` reads incoming header OR generates new UUID |
| 3 | Kafka Producer | [kafka/Producer.java](../BMC/emarket-v1/src/main/java/digit/kafka/Producer.java) | **PROPAGATE** | Injects Trace ID into every Kafka message header |
| 4 | Log Output | [logback-spring.xml](../BMC/emarket-v1/src/main/resources/logback-spring.xml) | **PRINT** | Prints Trace ID on every log line via `%X{correlationId}` |
| 5 | Error Response | [GlobalExceptionHandler.java](../BMC/emarket-v1/src/main/java/digit/web/controllers/GlobalExceptionHandler.java) | **EXPOSE** | Puts Trace ID in every API error response body |

---

### Piece 1 · Dependency — `pom.xml`

```xml
<dependency>
    <groupId>org.egov.services</groupId>
    <artifactId>tracer</artifactId>
    <version>2.9.0-SNAPSHOT</version>
</dependency>
```

Resolved from eGov Nexus repos added to `pom.xml`:
- `https://nexus-repo.egovernments.org/nexus/content/repositories/snapshots/`
- `https://nexus-repo.digit.org/nexus/content/repositories/snapshots/`

---

### Piece 2 · Activation — `EmarketApplication.java`

```java
import org.egov.tracer.config.TracerConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({ TracerConfiguration.class })
public class EmarketApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmarketApplication.class, args);
    }
}
```

---

### Piece 3 · Kafka Trace Propagation — `kafka/Producer.java`

**Note:** This module has two `push` overloads — both updated.

```java
import org.egov.tracer.kafka.CustomKafkaTemplate;

@Service
@Slf4j
public class Producer {

    @Autowired
    private CustomKafkaTemplate<String, Object> kafkaTemplate;

    public void push(String topic, Object value) {
        try {
            kafkaTemplate.send(topic, value);
            log.info("Message sent to topic: {}", topic);
        } catch (Exception e) {
            log.error("Error sending message to topic {}: {}", topic, e.getMessage());
        }
    }

    public void push(String topic, String key, Object value) {
        try {
            kafkaTemplate.send(topic, key, value);
            log.info("Message sent to topic: {}", topic);
        } catch (Exception e) {
            log.error("Error sending message to topic {}: {}", topic, e.getMessage());
        }
    }
}
```

---

### Piece 4 · Log Output — `logback-spring.xml` (NEW — added 2026-12-09)

**File:** `src/main/resources/logback-spring.xml`

```xml
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [TraceId: %X{correlationId:-NO_TRACE}] %-5level %logger{40} - %msg%n</pattern>
        </encoder>
    </appender>
    <root level="INFO"><appender-ref ref="CONSOLE"/></root>
    <logger name="digit" level="DEBUG" additivity="false"><appender-ref ref="CONSOLE"/></logger>
    <logger name="org.springframework" level="WARN"/>
    <logger name="org.springframework.web" level="INFO"/>
    <logger name="org.hibernate" level="WARN"/>
    <logger name="org.apache.kafka" level="WARN"/>
    <logger name="org.springframework.kafka" level="INFO"/>
</configuration>
```

---

### Piece 5 · Trace ID in Error Responses — `GlobalExceptionHandler.java` (UPDATED — 2026-12-09)

**File:** `src/main/java/digit/web/controllers/GlobalExceptionHandler.java`

Uses a shared private `error()` method. Trace ID added there:

```java
import org.slf4j.MDC;

private ResponseEntity<Map<String, Object>> error(String code, String message, HttpStatus status) {
    String traceId = MDC.get("correlationId");

    Map<String, Object> error = new HashMap<>();
    error.put("code", code);
    error.put("message", message);
    if (traceId != null) error.put("traceId", traceId);

    Map<String, Object> responseInfo = new HashMap<>();
    responseInfo.put("status", "FAILED");
    if (traceId != null) responseInfo.put("correlationId", traceId);
    ...
}
```

---

## Files Changed in emarket-v1

| File | Type | Change |
|---|---|---|
| `pom.xml` | **UPDATED** | Added `tracer:2.9.0-SNAPSHOT` + eGov SNAPSHOT repos |
| `src/main/java/digit/EmarketApplication.java` | **UPDATED** | Added `@Import({ TracerConfiguration.class })` |
| `src/main/java/digit/kafka/Producer.java` | **UPDATED** | `KafkaTemplate` → `CustomKafkaTemplate`; fixed log syntax on both overloads |
| `src/main/resources/logback-spring.xml` | **NEW** | Created — Trace ID visible in every log line |
| `src/main/java/digit/web/controllers/GlobalExceptionHandler.java` | **UPDATED** | Added `traceId` to private `error()` method |

---

## How to Test

```bash
cd emarket-v1 && mvn spring-boot:run
```

Send a request with header `correlationId: TEST-TRACE-001` → logs show `[TraceId: TEST-TRACE-001]`.

---

*Last updated: 2026-12-09 · emarket-v1 Trace ID complete*
