# Vehicle Rental System - Spring Boot Backend

[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://www.oracle.com/java/technologies/javase-jdk21-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-4.0.0-orange.svg)](https://maven.apache.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A robust and scalable backend for a vehicle rental platform, built with Spring Boot and following modern, production-ready design principles. This project provides a complete RESTful API for managing vehicles, customers, and bookings, with a strong focus on code quality, security, performance, and testability.

## Features

-   **Layered Architecture:** A clear separation of concerns between the Controller, Service, and Repository layers.
-   **RESTful APIs:** Secure and validated endpoints for Vehicle, Customer, and Booking management.
-   **DTO Pattern:** Consistent use of Data Transfer Objects (DTOs) to decouple the API contract from the database schema.
-   **Profile-Based Configuration:** Separate, optimized configurations for `dev` (H2) and `prod` (PostgreSQL) environments.
-   **Centralized Exception Handling:** A global exception handler provides consistent, structured error responses for all scenarios.
-   **Input Validation:** Robust validation of incoming API requests using `jakarta.validation`.
-   **Production-Ready Logging:** Structured, request-traced logging with SLF4J and Logback for clear audit trails and easy debugging.
-   **Performance Caching:** In-memory caching with Spring Cache to reduce database load and improve response times.
-   **Comprehensive Unit Testing:** High test coverage of the service layer using JUnit 5 and Mockito.
-   **Interactive API Documentation:** Integrated with Springdoc OpenAPI for a live, testable Swagger UI.

## System Architecture

The application follows a classic layered architecture, ensuring a clean separation of concerns and promoting high maintainability.

```
   Client (Browser / Mobile App)
              │
              ▼
      REST API Controller
(Handles HTTP requests, validation, and routing)
              │
              ▼
         Service Layer
(Contains core business logic and orchestrates operations)
              │
              ▼
       Repository Layer
(Abstracts data access using Spring Data JPA)
              │
              ▼
      Database (PostgreSQL / H2)
```

## Project Structure

The project is organized into modules by feature and layer, promoting a clean and scalable structure.

```
src
└── main
    ├── java
    │   └── com/scaler/vehiclerental
    │       ├── controller  (API Endpoints)
    │       ├── service     (Business Logic)
    │       ├── repository  (Data Access Interfaces)
    │       ├── entity      (JPA Data Models)
    │       ├── dto         (Data Transfer Objects)
    │       ├── mapper      (Object Mapping Interfaces)
    │       ├── config      (Application Configuration)
    │       ├── exception   (Custom Exceptions & Global Handler)
    │       └── VehiclerentalApplication.java
    └── resources
        ├── db/migration    (Database Migration Scripts - for Flyway)
        ├── application.properties
        ├── application-dev.properties
        ├── application-prod.properties
        └── logback-spring.xml
src
└── test
    └── java
        └── com/scaler/vehiclerental
            └── service     (Unit Tests)
```

## Technology Stack

| Category                | Technology                                                                                             |
| ----------------------- | ------------------------------------------------------------------------------------------------------ |
| **Backend Framework**   | Spring Boot 3.3.0                                                                                      |
| **Language**            | Java 21                                                                                                |
| **Build Tool**          | Apache Maven                                                                                           |
| **Databases**           | PostgreSQL (Production), H2 In-Memory (Development)                                                    |
| **Data Access**         | Spring Data JPA, Hibernate                                                                             |
| **API & Documentation** | Spring Web (REST), Springdoc OpenAPI (Swagger)                                                         |
| **Code Utilities**      | Lombok, MapStruct                                                                                      |
| **Validation**          | Spring Validation (`jakarta.validation`)                                                               |
| **Caching**             | Spring Cache Abstraction                                                                               |
| **Logging**             | SLF4J, Logback                                                                                         |
| **Testing**             | JUnit 5, Mockito                                                                                       |

## API Endpoints

The following tables detail the RESTful API endpoints implemented in the system.

#### Vehicle API

| Method | Endpoint           | Description                               |
| :----- | :----------------- | :---------------------------------------- |
| `POST` | `/vehicles`        | Adds a new vehicle to the fleet.          |
| `GET`  | `/vehicles`        | Retrieves a list of all vehicles.         |
| `GET`  | `/vehicles/{id}`   | Retrieves a specific vehicle by its ID.   |
| `GET`  | `/vehicles/available` | Retrieves a list of available vehicles. |
| `PUT`  | `/vehicles/{id}`   | Updates the details of an existing vehicle. |
| `DELETE` | `/vehicles/{id}` | Deletes a vehicle from the fleet.         |

#### Customer API

| Method | Endpoint      | Description                          |
| :----- | :------------ | :----------------------------------- |
| `POST` | `/customers`  | Registers a new customer.            |
| `GET`  | `/customers`  | Retrieves a list of all customers.   |
| `GET`  | `/customers/{id}` | Retrieves a specific customer by ID. |

#### Booking API

| Method | Endpoint                  | Description                               |
| :----- | :------------------------ | :---------------------------------------- |
| `POST` | `/bookings`               | Creates a new booking to rent a vehicle.  |
| `PUT`  | `/bookings/{bookingId}/return` | Marks an existing booking as returned. |
| `GET`  | `/bookings`               | Retrieves a list of all bookings.         |
| `GET`  | `/bookings/{id}`          | Retrieves a specific booking by its ID.   |

## Core Concepts Implemented

#### Design Patterns

-   **Layered Architecture:** Enforces separation of concerns for high maintainability.
-   **Repository Pattern:** Abstracts data access logic, making the application independent of the database implementation.
-   **Data Transfer Object (DTO) Pattern:** Decouples the API contract from the internal data model for security and flexibility.
-   **Dependency Injection:** Used throughout the application via constructor injection to promote loose coupling and high testability.

#### Production-Ready Logging

-   **Request Tracing:** A `RequestLoggingFilter` assigns a unique `RequestId` to every API call, which is included in all log lines via SLF4J's Mapped Diagnostic Context (MDC). This allows for easy tracing of a request's entire lifecycle.
-   **Execution Time Logging:** The filter also automatically logs the total execution time for every request.
-   **Structured Log Format:** A `logback-spring.xml` configuration ensures logs are clean, structured, and contain the `RequestId`.

#### Performance Caching

-   **Spring Cache Abstraction:** Caching is enabled via `@EnableCaching` and uses the default `ConcurrentMapCacheManager` for efficient in-memory caching.
-   **Read-Through Caching:** Read-heavy methods like `getVehicleById()` use `@Cacheable` to serve data from the cache, avoiding unnecessary database queries.
-   **Automatic Cache Invalidation:** Write operations (`add`, `update`, `delete`) use `@CacheEvict` to automatically clear the cache, ensuring data consistency.

#### Comprehensive Unit Testing

-   **High Coverage:** The service layer is extensively tested using JUnit 5 and Mockito.
-   **Isolation:** All external dependencies are mocked, ensuring tests are true unit tests that run quickly and reliably.
-   **AAA Pattern:** All tests follow the Arrange-Act-Assert pattern for clarity.
-   **Edge Case Testing:** The test suite covers success scenarios, `ResourceNotFound` exceptions, validation failures, and null input handling.

## How to Run

### Prerequisites

-   Java 21
-   Apache Maven
-   A running PostgreSQL server (for production profile)

### 1. Running in Development Mode

By default, the application runs in `dev` mode, using a fast, in-memory H2 database.

1.  Navigate to the project's root directory.
2.  Run the application using the Maven wrapper:
    ```sh
    ./mvnw spring-boot:run
    ```
3.  The server will start on `http://localhost:8080`.
4.  The **H2 Console** will be available at `http://localhost:8080/h2-console` for database inspection.

### 2. Running in Production Mode

1.  In your PostgreSQL server, create a database named `vehiclerental_db`.
2.  Set the database password as an environment variable. This keeps the secret out of the codebase.
    ```sh
    export DB_PASSWORD="Rahul@123"
    ```
3.  Run the application with the `prod` profile active:
    ```sh
    ./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
    ```

### 3. Running Tests

Navigate to the project's root directory and run the following Maven command to execute all unit tests:
```sh
./mvnw test
```

### 4. Accessing the API

Once the server is running, the interactive **Swagger UI** is available at:
**`http://localhost:8080/swagger-ui.html`**
