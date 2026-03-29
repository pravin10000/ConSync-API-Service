package com.graspear.conSync.utils;

/** Thrown when a requested resource cannot be found in the data store. */
public class ResourceNotFoundException extends RuntimeException {

  /** Builds a descriptive not-found message for the given resource and lookup field. */
  public ResourceNotFoundException(String resource, String field, Object value) {
    super(String.format("%s not found with %s : '%s'", resource, field, value));
  }
}
