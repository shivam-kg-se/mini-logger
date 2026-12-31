package com.shivam.minilogger.formatter;

import com.shivam.minilogger.LogEvent;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class LogFormatter {
 private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSS");

 public String format(LogEvent event){
  Objects.requireNonNull(event, "Log event cannot be null");
  String timeStamp =DATE_TIME_FORMATTER.format(event.timestamp());
  StringBuilder builder = new StringBuilder();
  builder.append(timeStamp)
          .append(" [")
          .append(event.threadName())
          .append("] ")
          .append(event.level())
          .append(" ")
          .append(event.loggerName())
          .append(" - ")
          .append(event.message());
  return builder.toString();
 }

}
