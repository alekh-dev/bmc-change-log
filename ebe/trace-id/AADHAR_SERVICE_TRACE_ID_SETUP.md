# Aadhar Service — Trace ID Setup (aadhar-service-v1)

**Date:** 2026-12-09  
**Author:** alekh-dev  
**Module:** `aadhar-service-v1` · Port 8081 · Context `/aadhar-service-v1`  

---

## What is a Trace ID?

A **Trace ID** (Correlation ID) is a unique identifier assigned to every incoming HTTP request.  
It travels through the entire execution path — HTTP layer → service layer — so every log line emitted during that request carries the same ID.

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

## aadhar-service-v1 — Implementation Details

**Port:** 8081 · **Context:** `/aadhar-service-v1` · **Package:** `com.aadhar.bmc`  
**Current Status:** ✅ **Complete — all pieces in place**  
**Note:** This is a **pure REST service** (Aadhaar vault connector) — **no Kafka**. No Producer.java needed.  
Package is `com.aadhar.bmc` (not `digit`), so logback logger uses `com.aadhar` instead of `digit`.

| # | Piece | File | Role | Trace ID action |
|---|---|---|---|---|
| 1 | Dependency | [pom.xml](../BMC/aadhar-service-v1/pom.xml) | Library | Brings the tracer jar into classpath |
| 2 | Activation | [Main.java](../BMC/aadhar-service-v1/src/main/java/com/aadhar/bmc/Main.java) | **GENERATE** | `TracerFilter` reads incoming header OR generates new UUID |
| 3 | Log Output | [logback-spring.xml](../BMC/aadhar-service-v1/src/main/resources/logback-spring.xml) | **PRINT** | Prints Trace ID on every log line via `%X{correlationId}` |
| 4 | Error Response | [GlobalExceptionHandler.java](../BMC/aadhar-service-v1/src/main/java/com/aadhar/bmc/web/controllers/GlobalExceptionHandler.java) | **EXPOSE** | Puts Trace ID in every API error response body |

---

### Piece 1 · Dependency — `pom.xml`

Two dependencies added (lombok was not present before):

```xml
<dependency>
    <groupId>org.egov.services</groupId>
    <artifactId>tracer</artifactId>
    <version>2.9.0-SNAPSHOT</version>
</dependency>
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>${lombok.version}</version>
    <scope>provided</scope>
</dependency>
```

eGov SNAPSHOT repos also added:
```xml
<repository>
    <id>egov-snapshots</id>
    <url>https://nexus-repo.egovernments.org/nexus/content/repositories/snapshots/</url>
    <snapshots><enabled>true</enabled></snapshots>
</repository>
<repository>
    <id>digit-snapshots</id>
    <url>https://nexus-repo.digit.org/nexus/content/repositories/snapshots/</url>
    <snapshots><enabled>true</enabled></snapshots>
</repository>
```

---

### Piece 2 · Activation — `Main.java`

```java
package com.aadhar.bmc;

import org.egov.tracer.config.TracerConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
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

### Piece 3 · Log Output — `logback-spring.xml` (NEW — added 2026-12-09)

**File:** `src/main/resources/logback-spring.xml`

**Key difference vs other modules:** logger name is `com.aadhar` (not `digit`).

```xml
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] [TraceId: %X{correlationId:-NO_TRACE}] %-5level %logger{40} - %msg%n</pattern>
        </encoder>
    </appender>
    <root level="INFO"><appender-ref ref="CONSOLE"/></root>
    <logger name="com.aadhar" level="DEBUG" additivity="false"><appender-ref ref="CONSOLE"/></logger>
    <logger name="org.springframework" level="WARN"/>
    <logger name="org.springframework.web" level="INFO"/>
    <logger name="org.hibernate" level="WARN"/>
</configuration>
```

**Log output:**
```
2026-12-09 10:23:45.123 [http-nio-8081-exec-1] [TraceId: abc-123] INFO  com.aadhar.bmc.service.VaultService - Aadhar request processed
```

---

### Piece 4 · Trace ID in Error Responses — `GlobalExceptionHandler.java` (NEW — added 2026-12-09)

**File:** `src/main/java/com/aadhar/bmc/web/controllers/GlobalExceptionHandler.java`

This file is **newly created** — no existing handler existed. Uses plain `HashMap` (no eGov error model):

```java
package com.aadhar.bmc.web.controllers;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        Map<String, Object> error = new HashMap<>();
        error.put("message", ex.getMessage());
        error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        String traceId = MDC.get("correlationId");
        if (traceId != null) error.put("traceId", traceId);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.error("Bad request: {}", ex.getMessage());
        Map<String, Object> error = new HashMap<>();
        error.put("message", ex.getMessage());
        error.put("status", HttpStatus.BAD_REQUEST.value());
        String traceId = MDC.get("correlationId");
        if (traceId != null) error.put("traceId", traceId);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
```

---

## Files Changed in aadhar-service-v1

| File | Type | Change |
|---|---|---|
| `pom.xml` | **UPDATED** | Added `tracer:2.9.0-SNAPSHOT` + lombok + eGov SNAPSHOT repos |
| `src/main/java/com/aadhar/bmc/Main.java` | **UPDATED** | Added `@Import({ TracerConfiguration.class })` |
| `src/main/resources/logback-spring.xml` | **NEW** | Created — Trace ID visible in every log line (`com.aadhar` logger) |
| `src/main/java/com/aadhar/bmc/web/controllers/GlobalExceptionHandler.java` | **NEW** | Created — Trace ID in error responses |

---

## How to Test

```bash
cd aadhar-service-v1 && mvn spring-boot:run
```

Send a request with header `correlationId: TEST-TRACE-001` → logs show `[TraceId: TEST-TRACE-001]`.

---

*Last updated: 2026-12-09 · aadhar-service-v1 Trace ID complete*
