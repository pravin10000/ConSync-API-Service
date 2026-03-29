package com.graspear.conSync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/** Entry point for the ConSync Spring Boot application. */
@SpringBootApplication
@EnableMongoAuditing
@EnableAsync
public class ConSyncApplication {

  public static void main(String[] args) {
    SpringApplication.run(ConSyncApplication.class, args);
  }
}
