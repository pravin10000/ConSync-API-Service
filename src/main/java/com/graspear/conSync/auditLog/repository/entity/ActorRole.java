package com.graspear.conSync.auditLog.repository.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Role held by the actor at the time of the action. */
public enum ActorRole {
  SUPER_ADMIN("super_admin"),

  ADMIN("admin"),

  CLIENT("client"),

  SITE_ENGINEER("site_engineer"),

  BIMEX("bimex");

  private final String value;

  ActorRole(String value) {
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
  public static ActorRole fromValue(String value) {
    for (ActorRole b : ActorRole.values()) {
      if (b.value.equals(value)) {
        return b;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}
