package com.graspear.conSync.auditLog.repository.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Result of the audited action. */
public enum Outcome {
  SUCCESS("SUCCESS"),

  FAILURE("FAILURE");

  private final String value;

  Outcome(String value) {
    this.value = value;
  }

  @JsonValue
  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }

  @JsonCreator
  public static Outcome fromValue(String value) {
    for (Outcome o : Outcome.values()) {
      if (o.value.equals(value)) {
        return o;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}
