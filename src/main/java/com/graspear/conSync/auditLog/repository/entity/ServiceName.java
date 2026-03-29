package com.graspear.conSync.auditLog.repository.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Originating microservice name. Named ServiceName to avoid clash with Spring's @Service. */
public enum ServiceName {
  AUTH("auth"),

  USER("user"),

  TENANT("tenant"),

  PROJECT("project"),

  INVENTORY("inventory"),

  PAYMENT("payment"),

  PROGRESS("progress"),

  MEDIA("media"),

  CHAT("chat"),

  NOTIFICATION("notification"),

  DOCUMENT("document"),

  BIMEX("bimex"),

  SCHEDULING("scheduling");

  private final String value;

  ServiceName(String value) {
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
  public static ServiceName fromValue(String value) {
    for (ServiceName s : ServiceName.values()) {
      if (s.value.equals(value)) {
        return s;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}
