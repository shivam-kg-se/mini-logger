# MiniLogger

**Java 17 · Maven · Zero external runtime dependencies**

MiniLogger is a lightweight Java logging library that filters messages by severity and formats each event into a single line with the timestamp, thread, level and logger name.

```text
2026-12-31 17:57:25.986 [main] ERROR PaymentService - Payment failed
```

[Quick start](#quick-start) · [Core API](#core-api) · [Architecture](#architecture) · [Configuration](#configuration)

## Quick start

Run the [formatter demo](src/test/java/com/shivam/minilogger/LogFormatterDemo.java) from the repository root with JDK 17 and Maven.

**Windows PowerShell**

```powershell
mvn test-compile
java -cp "target/classes;target/test-classes" com.shivam.minilogger.LogFormatterDemo
```

**Linux and macOS**

```bash
mvn test-compile
java -cp "target/classes:target/test-classes" com.shivam.minilogger.LogFormatterDemo
```

## Core API

Filter before creating an event. At the `INFO` threshold, the example below accepts `ERROR` and skips `DEBUG`.

```java
import com.shivam.minilogger.LogEvent;
import com.shivam.minilogger.LogLevel;
import com.shivam.minilogger.formatter.LogFormatter;
import java.time.LocalDateTime;

class PaymentService {
    public static void main(String[] args) {
        LogLevel threshold = LogLevel.INFO;
        LogLevel level = LogLevel.ERROR;

        if (threshold.allows(level)) {
            var event = new LogEvent(
                LocalDateTime.now(), level, PaymentService.class.getSimpleName(),
                Thread.currentThread().getName(), "Payment failed", null
            );
            System.out.println(new LogFormatter().format(event));
        }
    }
}
```

| Component | Responsibility |
|---|---|
| [LogLevel](src/main/java/com/shivam/minilogger/LogLevel.java) | Compares severity in ascending order from `DEBUG` through `INFO`, `WARN` and `ERROR`. The `OFF` threshold disables all messages. |
| [LogEvent](src/main/java/com/shivam/minilogger/LogEvent.java) | Stores the event fields and an optional exception in a Java record. Rejects `OFF` as a message level. |
| [LogFormatter](src/main/java/com/shivam/minilogger/formatter/LogFormatter.java) | Formats time to millisecond precision and builds the log line with a method-local `StringBuilder`. |

## Architecture

The three core components above work today. The higher-level API, appenders and configuration below are **in development**.

```java
Logger log = LoggerFactory.getLogger(PaymentService.class);

log.info("Processing order {}", orderId);
log.warn("Payment gateway is slow");
log.error("Payment failed", exception);
```

| Layer | Design |
|---|---|
| Logger factory | Cache loggers by class in a `ConcurrentHashMap` so repeated calls reuse the same instance. |
| Message formatting | Substitute `{}` arguments after filtering and render exception stack traces alongside the message. |
| Output | Send events to the console, a UTF-8 file or both. Use Java NIO for size-based rotation and limit the number of backups. |
| Async delivery | Share a bounded `BlockingQueue` across loggers. A single `ExecutorService` worker writes events. When the queue fills, producers wait for space. |
| Shutdown | Stop accepting events, drain the queue, flush and close appenders, then stop the worker. Support explicit shutdown and a JVM shutdown hook. |

## Configuration

Example `minilogger.properties` for the configuration layer under development. The current demos set the threshold directly in Java.

```properties
level=INFO
console.enabled=true
file.enabled=true
file.path=logs/application.log
file.maxSize=5242880
file.maxBackups=3
async.enabled=true
queue.capacity=1000
```

This example specifies a 5 MiB rotation limit, three backup files and a queue of up to 1,000 events. Setting `async.enabled=false` selects synchronous delivery on the calling thread.

## Build

```bash
mvn clean package
```

The [Maven build](pom.xml) produces `target/minilogger-1.0.0-SNAPSHOT.jar`. JUnit Jupiter is scoped to tests. Run `mvn install` to use `com.shivam:minilogger:1.0.0-SNAPSHOT` from another local Maven project.
