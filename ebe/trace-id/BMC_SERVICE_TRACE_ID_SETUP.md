# BMC Service — Trace ID Setup (bmc-service-v1)

**Date:** 2026-12-09  
**Author:** alekh-dev  
**Module:** `bmc-service-v1` · Port 8085 · Context `/bmc-service-v1`  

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

## bmc-service-v1 — Implementation Details

**Port:** 8085 · **Context:** `/bmc-service-v1` · **Package:** `digit`  
**Current Status:** ✅ **Complete — all pieces in place**  
**Note:** `GlobalExceptionHandler` uses eGov `ErrorRes`/`Error` model; traceId is set via `error.setParams(List.of("traceId=" + traceId))`.

| # | Piece | File | Role | Trace ID action |
|---|---|---|---|---|
| 1 | Dependency | [pom.xml](../BMC/bmc-service-v1/pom.xml) | Library | Brings the tracer jar into classpath |
| 2 | Activation | [Main.java](../BMC/bmc-service-v1/src/main/java/digit/Main.java) | **GENERATE** | `TracerFilter` reads incoming header OR generates new UUID |
| 3 | Kafka Producer | [kafka/Producer.java](../BMC/bmc-service-v1/src/main/java/digit/kafka/Producer.java) | **PROPAGATE** | Injects Trace ID into every Kafka message header |
| 4 | Log Output | [logback-spring.xml](../BMC/bmc-service-v1/src/main/resources/logback-spring.xml) | **PRINT** | Prints Trace ID on every log line via `%X{correlationId}` |
| 5 | Error Response | [GlobalExceptionHandler.java](../BMC/bmc-service-v1/src/main/java/digit/util/GlobalExceptionHandler.java) | **EXPOSE** | Puts Trace ID in every API error response body |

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

### Piece 2 · Activation — `Main.java`

```java
import org.egov.tracer.config.TracerConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({ TracerConfiguration.class })
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
```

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
        try {
            kafkaTemplate.send(topic, value);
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

**File:** `src/main/java/digit/util/GlobalExceptionHandler.java`

This module uses the eGov `ErrorRes`/`Error` model. `Error.setParams()` takes `List<String>`, so traceId is encoded as a param string:

```java
import org.slf4j.MDC;
import java.util.List;

String traceId = MDC.get("correlationId");
if (traceId != null) error.setParams(List.of("traceId=" + traceId));
```

**Error response includes:**
```json
{
  "Errors": [{
    "code": "...",
    "message": "...",
    "params": ["traceId=abc-123-xyz"]
  }]
}
```

---

## Files Changed in bmc-service-v1

| File | Type | Change |
|---|---|---|
| `pom.xml` | **UPDATED** | Added `tracer:2.9.0-SNAPSHOT` + eGov SNAPSHOT repos |
| `src/main/java/digit/Main.java` | **UPDATED** | Added `@Import({ TracerConfiguration.class })` |
| `src/main/java/digit/kafka/Producer.java` | **UPDATED** | `KafkaTemplate` → `CustomKafkaTemplate`; fixed log syntax |
| `src/main/resources/logback-spring.xml` | **NEW** | Created — Trace ID visible in every log line |
| `src/main/java/digit/util/GlobalExceptionHandler.java` | **UPDATED** | Added `traceId` via `error.setParams(List.of(...))` |

---

## How to Test

```bash
cd bmc-service-v1 && mvn spring-boot:run
```

Send a request with header `correlationId: TEST-TRACE-001` → logs show `[TraceId: TEST-TRACE-001]`.

---

*Last updated: 2026-12-09 · bmc-service-v1 Trace ID complete*
