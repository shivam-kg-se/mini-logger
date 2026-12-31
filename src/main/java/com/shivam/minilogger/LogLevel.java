package com.shivam.minilogger;

import java.util.Objects;

    public enum LogLevel {

        DEBUG(10),
        INFO(20),
        WARN(30),
        ERROR(40),
        OFF(50);

        private final int severity;

        private LogLevel(int severity) {
            this.severity = severity;
        }

        public int getSeverity() {
            return severity;
        }

        public boolean allows(LogLevel messageLevel) {

            Objects.requireNonNull(
                    messageLevel,
                    "Message level cannot be null"
            );

            return this != OFF
                    && messageLevel != OFF
                    && messageLevel.severity >= this.severity;
        }
    }
