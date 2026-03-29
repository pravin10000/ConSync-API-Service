package com.graspear.conSync.utils.mapper;

import static java.time.ZoneOffset.UTC;

import java.time.*;
import java.util.Date;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
public class DateMapper {

  private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

  // Instant ↔ OffsetDateTime
  public OffsetDateTime instantToOffsetDateTime(Instant instant) {
    return instant != null ? OffsetDateTime.ofInstant(instant, INDIA_ZONE) : null;
  }

  // OffsetDateTime ↔ Instant
  public Instant offsetDateTimeToInstant(OffsetDateTime offsetDateTime) {
    return offsetDateTime != null ? offsetDateTime.toInstant() : null;
  }

  // LocalDate ↔ LocalDateTime
  public LocalDateTime localDateToLocalDateTime(LocalDate localDate) {
    return localDate != null ? localDate.atStartOfDay(INDIA_ZONE).toLocalDateTime() : null;
  }

  // LocalDateTime ↔ LocalDate
  public LocalDate localDateTimeToLocalDate(LocalDateTime localDateTime) {
    return localDateTime != null ? localDateTime.toLocalDate() : null;
  }

  @Named("toUtcLocalDate")
  public LocalDate toUtcLocalDate(LocalDate localDate) {
    return localDate != null
        ? localDate.atStartOfDay(INDIA_ZONE).toInstant().atZone(ZoneOffset.UTC).toLocalDate()
        : null;
  }

  @Named("fromUtcLocalDate")
  public LocalDate fromUtcLocalDate(LocalDate utcDate) {
    return utcDate != null
        ? utcDate.atStartOfDay(ZoneOffset.UTC).toInstant().atZone(INDIA_ZONE).toLocalDate()
        : null;
  }

  // Convert LocalDate to Instant at UTC midnight
  public Instant localDateToInstant(LocalDate localDate) {
    return localDate != null ? localDate.atStartOfDay(ZoneOffset.UTC).toInstant() : null;
  }

  // Convert Instant (UTC midnight) to LocalDate (India time)
  public LocalDate instantToLocalDate(Instant instant) {
    return instant != null ? instant.atZone(ZoneOffset.UTC).toLocalDate() : null;
  }

  // OffsetDateTime ↔ LocalDate
  public LocalDate offsetDateTimeToLocalDate(OffsetDateTime offsetDateTime) {
    return offsetDateTime != null ? offsetDateTime.toLocalDate() : null;
  }

  public OffsetDateTime localDateToOffsetDateTime(LocalDate localDate) {
    return localDate != null ? localDate.atStartOfDay(INDIA_ZONE).toOffsetDateTime() : null;
  }

  // LocalDate → Date (for MongoDB storage)
  public Date localDateToDate(LocalDate localDate) {
    return localDate != null ? Date.from(localDate.atStartOfDay(UTC).toInstant()) : null;
  }

  // Date → LocalDate (for reading from MongoDB)
  public LocalDate dateToLocalDate(Date date) {
    return date != null ? date.toInstant().atZone(UTC).toLocalDate() : null;
  }
}
