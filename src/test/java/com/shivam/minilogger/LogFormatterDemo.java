package com.shivam.minilogger;

import com.shivam.minilogger.formatter.LogFormatter;

import java.time.LocalDateTime;

public class LogFormatterDemo {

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

            LogFormatter formatter = new LogFormatter();

            String formattedLog = formatter.format(event);

            System.out.println(formattedLog);

        } else {

            System.out.println("Log message ignored");
        }
    }
}