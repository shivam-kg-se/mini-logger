package com.shivam.minilogger;

import java.time.LocalDateTime;
import java.util.Objects;

public record LogEvent(
        LocalDateTime timestamp,
        LogLevel level,
        String loggerName,
        String threadName,
        String message,
        Throwable throwable
) {
    public LogEvent {

        Objects.requireNonNull(
                timestamp, "Timestamp cannot be null"
        );

        Objects.requireNonNull(
                level, "Log level cannot be null"
        );

        Objects.requireNonNull(
                loggerName, "Logger name cannot be null"
        );

        Objects.requireNonNull(
                threadName, "Thread name cannot be null"
        );

        Objects.requireNonNull(
                message, "Message cannot be null"
        );

        if (level == LogLevel.OFF) {
            throw new IllegalArgumentException(
                    "OFF cannot be used as a message level"
            );
        }
    }
}
