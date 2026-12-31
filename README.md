# MiniLogger

**Core Java 17 · Maven · Zero external runtime dependencies**

MiniLogger is a Java logging library built from scratch. The goal is to keep the same logging calls whether an application writes to the console, rotates log files or sends events to a background worker.

**Available today** · Severity filtering, timestamped event records and single-line formatting. The following line comes from the runnable formatter demo.

```text
2026-12-31 17:57:25.986 [main] ERROR PaymentService - Payment failed
```

[Run the demo](#run-the-demo) · [Explore the code](#how-it-works) · [Roadmap](#five-day-roadmap) · [Architecture](#target-architecture) · [Configuration](#planned-configuration) · [Testing](#testing-and-performance)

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

## Five-day roadmap

Checked items are present in this repository. Open items describe the planned implementation.

### Day 1 · Synchronous logging core

- [x] Define `DEBUG`, `INFO`, `WARN`, `ERROR` and `OFF` with numeric severity levels.
- [x] Capture the timestamp, level, logger name, calling thread, message and optional exception in a Java record.
- [x] Format events with `DateTimeFormatter` and a per-call `StringBuilder`.
- [ ] Connect these components through `Logger.debug()`, `info()`, `warn()` and `error()`. Check the threshold before building an event.

### Day 2 · Appenders and file rotation

- [ ] Define an `Appender` interface so output destinations can change independently of the logger.
- [ ] Send formatted lines to `ConsoleAppender`, `FileAppender` or both.
- [ ] Use Java NIO to create missing directories, append UTF-8 text, flush buffered data and close file resources.
- [ ] Rotate files by size and enforce a configurable backup limit.

With three backups, rotation removes the oldest backup, shifts the remaining files up one position and renames `application.log` to `application-1.log`. The next line goes into a fresh `application.log`. The directory holds one active file and at most three backups.

### Day 3 · Logger factory, configuration and messages

- [ ] Use `LoggerFactory.getLogger(Class<?>)` to obtain a named logger. Cache instances in a `ConcurrentHashMap` so repeat lookups reuse the same logger.
- [ ] Load the minimum level, output destinations, rotation limits and async settings through `LoggerConfig` and Java properties.
- [ ] Use `MessageFormatter` to replace `{}` placeholders in argument order. Skip substitution for filtered messages.
- [ ] Support `error(message, throwable)` and include the exception type, message and stack trace in the output.

### Day 4 · Asynchronous logging and shutdown

- [ ] Add an optional `AsyncAppender` shared by all loggers. Use one bounded `BlockingQueue<LogEvent>` and one consumer managed by an `ExecutorService`.
- [ ] Capture the original timestamp and thread name on the producer thread. Keep writes and file rotation thread-safe in both modes.
- [ ] Apply backpressure with `queue.put(event)`. When the queue fills, the caller waits for space. A slow destination can therefore slow the application even in async mode.
- [ ] Provide explicit shutdown and a JVM shutdown hook. Stop accepting new events, drain accepted events, flush and close appenders, then terminate the executor.

### Day 5 · Tests, benchmarks and distribution

- [ ] Write JUnit 5 tests for core behavior, concurrent logging, a full queue, rotation and shutdown.
- [ ] Compare synchronous and asynchronous logging with the same workload and output settings.
- [ ] Package the JAR, install it locally and verify it from a separate Java application.
- [ ] Document measured results, usage examples and design trade-offs for an interview walkthrough.

## Target architecture

The diagram shows the planned end-to-end flow. The current demos exercise the filter, event and formatter directly.

```mermaid
flowchart TD
    A[LoggerFactory] --> B[Logger]
    C[LoggerConfig] --> B
    B --> D{Level allowed?}
    D -->|No| E[Skip message]
    D -->|Yes| F[MessageFormatter]
    F --> G[LogEvent]
    G -->|Synchronous| H[LogFormatter]
    G -->|Asynchronous| I[AsyncAppender]
    I --> J[Shared bounded queue]
    J --> K[Single worker]
    K --> H
    H --> L[ConsoleAppender]
    H --> M[FileAppender]
```

`MessageFormatter` builds the message body, such as `Processing order 42`. `LogFormatter` adds the timestamp, thread, severity and logger name. Keeping these steps separate lets the same event go to multiple destinations.

### Planned API

This example shows the intended API once the logger and factory are in place. To run the current version, use the [formatter demo](#run-the-demo).

```java
Logger log = LoggerFactory.getLogger(PaymentService.class);

log.debug("Starting payment processing");
log.info("Processing order {}", 42);
log.warn("Payment gateway is slow");
log.error("Payment failed", new IllegalStateException("Gateway unavailable"));
```

## Planned configuration

Example `minilogger.properties` for the configuration loader planned on Day 3.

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

With these settings, the debug message above is skipped. Both destinations receive the other three events. The file rotates at 5 MiB and the queue holds up to 1,000 events. Set `async.enabled=false` to write on the calling thread.

## Testing and performance

The three current demos are executable examples. The automated suite will check the following behavior.

| Test | Expected result |
|---|---|
| Filtering and validation | Every level pair matches the severity table. Invalid events fail before output. |
| Message and exception formatting | Arguments appear in order and the exception stack trace follows the message. |
| Factory and concurrency | Concurrent requests for the same class reuse one logger. Each accepted test ID appears once per destination. |
| Queue saturation | Pause the consumer and fill a small queue. The next producer waits until a slot opens. |
| Rotation | A small size limit triggers rollover and the backup count stays within the configured limit. |
| Shutdown | Queued records reach the output before resources close and the worker exits. |

For the benchmark, hold the message count, producer count, destination and hardware constant. Record caller latency, total time including queue drain, and lines written per second. Check the output count before comparing modes.

## Packaging

The [Maven build](pom.xml) targets Java 17. JUnit Jupiter is scoped to tests. Demo classes under `src/test/java` stay out of the library JAR.

```bash
mvn clean package
mvn install
```

The first command builds `target/minilogger-1.0.0-SNAPSHOT.jar`. The second installs the artifact in the local Maven repository. A separate project on the same machine can then reference it with these coordinates.

```xml
<dependency>
    <groupId>com.shivam</groupId>
    <artifactId>minilogger</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```
