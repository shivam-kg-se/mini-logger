package com.shivam.minilogger;

public class LogLevelDemo {

    public static void main(String[] args) {

        LogLevel configuredLevel = LogLevel.OFF;

        System.out.println(
                "Configured Level: " + configuredLevel
        );

        System.out.println("--------------------");

        for (LogLevel messageLevel : LogLevel.values()) {

            boolean allowed =
                    configuredLevel.allows(messageLevel);

            System.out.println(
                    messageLevel + " -> " + allowed
            );
        }
    }
}