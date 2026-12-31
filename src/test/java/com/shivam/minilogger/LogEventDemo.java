package com.shivam.minilogger;

import java.time.LocalDateTime;

public class LogEventDemo {

    public static void main(String[] args) {

        LogLevel configuredLevel = LogLevel.INFO;

        LogLevel messageLevel = LogLevel.ERROR;

        if (configuredLevel.allows(messageLevel)) {

            LogEvent event = new LogEvent(

                    LocalDateTime.now(),

                    messageLevel,

                    "PaymentService",

                    Thread.currentThread().getName(),

                    "Payment failed",

                    null
            );

            System.out.println("Timestamp: " + event.timestamp());

            System.out.println("Level: " + event.level());

            System.out.println("Logger: " + event.loggerName());

            System.out.println("Thread: " + event.threadName());

            System.out.println("Message: " + event.message());

            System.out.println("Exception: " + event.throwable());

        } else {

            System.out.println("Log message ignored");
        }
    }
}