package com.graspear.conSync.utils;

/** General-purpose application exception for unrecoverable business-logic errors. */
public class ConSyncException extends RuntimeException {

  /** Creates an exception with the given message. */
  public ConSyncException(String message) {
    super(message);
  }

  /** Creates an exception with the given message and root cause. */
  public ConSyncException(String message, Throwable cause) {
    super(message, cause);
  }
}
