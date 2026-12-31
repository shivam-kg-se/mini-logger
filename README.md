# MiniLogger

**Core Java 17 · Maven · Zero external runtime dependencies**

MiniLogger is a small Java logging library built from scratch. Its first three components decide whether a message should be logged, capture the event and format it into a single line.

```text
2026-12-31 17:57:25.986 [main] ERROR PaymentService - Payment failed
```

[Run the demo](#run-the-demo) · [Explore the code](#how-it-works) · [Four-day roadmap](#four-day-roadmap)

## Run the demo

With JDK 17 and Maven installed, run these commands from the repository root.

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

The example above comes from [LogFormatterDemo](src/test/java/com/shivam/minilogger/LogFormatterDemo.java). The timestamp changes on each run. The demo sets the minimum level to `INFO`, accepts an `ERROR` event and prints the formatted string to the console.

## How it works

| Component | Responsibility |
|---|---|
| [LogLevel](src/main/java/com/shivam/minilogger/LogLevel.java) | Compares a message's severity with the configured threshold before the demo creates an event. |
| [LogEvent](src/main/java/com/shivam/minilogger/LogEvent.java) | Captures the timestamp, level, logger name, thread name, message and optional exception in a Java record. |
| [LogFormatter](src/main/java/com/shivam/minilogger/formatter/LogFormatter.java) | Formats the timestamp to milliseconds and builds a line with a method-local `StringBuilder`. The caller chooses where to write it. |

The event can hold a `Throwable`. The current formatter renders the message only, without a stack trace.

### Severity filtering

The configured level is the minimum severity that passes the filter. For example, a service running at `WARN` can report a failed payment while skipping routine status messages.

```java
LogLevel threshold = LogLevel.WARN;

threshold.allows(LogLevel.INFO);    // false
threshold.allows(LogLevel.WARN);    // true
threshold.allows(LogLevel.ERROR);   // true
```

| Threshold | Messages accepted |
|---|---|
| `DEBUG` | DEBUG, INFO, WARN, ERROR |
| `INFO` | INFO, WARN, ERROR |
| `WARN` | WARN, ERROR |
| `ERROR` | ERROR |
| `OFF` | None |

`OFF` disables logging. Passing it as an event's message level throws `IllegalArgumentException`.

Two more runnable examples isolate the individual steps. Replace `LogFormatterDemo` in the command above with [LogLevelDemo](src/test/java/com/shivam/minilogger/LogLevelDemo.java) to see how `OFF` behaves or [LogEventDemo](src/test/java/com/shivam/minilogger/LogEventDemo.java) to inspect the captured fields.

## Four-day roadmap

The following milestones are planned. The current demos call the three core components directly.

| Day | Build | Verification |
|---|---|---|
| 1 | Add `Logger`, an `Appender` interface and a synchronous `ConsoleAppender`. | At `INFO`, verify that a debug message is skipped and an error appears once. |
| 2 | Add a `FileAppender` with UTF-8 output and resource cleanup. Support console and file output together. | Write two events, restart the demo and confirm that the next event preserves both earlier lines. |
| 3 | Add `LoggerFactory` with per-class caching, configurable thresholds, `{}` placeholders and exception formatting. | Verify logger reuse, parameter substitution and stack traces. |
| 4 | Add JUnit tests, package the library and use it in a separate Java application. | Run `mvn clean package` and log a message from the sample application using the resulting JAR. |

### Planned API

```java
Logger log = LoggerFactory.getLogger(PaymentService.class);

log.debug("Starting payment processing");
log.info("Processing order {}", orderId);
log.warn("Payment gateway is slow");
log.error("Payment failed", exception);
```

**Stretch goals** · Size-based file rotation and an optional asynchronous appender with a bounded queue, a documented queue-full policy and graceful shutdown.

## Packaging

The [Maven build](pom.xml) targets Java 17 and produces `target/minilogger-1.0.0-SNAPSHOT.jar`. JUnit Jupiter is scoped to tests. The demo classes live under `src/test/java` and stay out of the library JAR.
