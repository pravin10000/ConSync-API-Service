# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build
./mvnw clean install

# Run application
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=ConSyncApplicationTests

# Run a single test method
./mvnw test -Dtest=ConSyncApplicationTests#contextLoads
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## Stack

- **Spring Boot 4.0.4** — Java 17, Maven 3.9
- **MongoDB** — primary data store (`spring-boot-starter-data-mongodb`)
- **Lombok** — boilerplate reduction via annotation processing
- **Spring Validation** — bean validation (`spring-boot-starter-validation`)

## Architecture

This is an early-stage Spring Boot REST API. The base package is `com.graspear.conSync`. The application entry point is `ConSyncApplication.java`.

Expected structure as the project grows:
- Controllers → `com.graspear.conSync.controller`
- Services → `com.graspear.conSync.service`
- Repositories → `com.graspear.conSync.repository` (Spring Data MongoDB)
- Models/Documents → `com.graspear.conSync.model`

Configuration lives in `src/main/resources/application.yaml`. MongoDB connection properties should be added there.