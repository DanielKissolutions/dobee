# Dobee Server

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)](https://spring.io/projects/spring-boot)

Dobee Server is the backend API for the Dobee todo application, providing a robust RESTful API for managing todos with enterprise-grade features.

## Features

- **RESTful API** for todo management
- **JWT-based authentication** with Spring Security
- **PostgreSQL persistence** with Flyway migrations
- **OpenAPI/Swagger documentation** for interactive API exploration
- **Observability** with Actuator, Micrometer, and OpenTelemetry
- **Caching** with Caffeine for improved performance
- **Internationalization** support for multi-language error messages
- **Structured logging** with JSON output (Logstash encoder)

## Technology Stack

- **Framework**: Spring Boot 3.5.6
- **Language**: Java 21
- **Build Tool**: Maven
- **Database**: PostgreSQL 16+ (production), H2 (tests)
- **Security**: Spring Security with JWT (Nimbus JOSE + JWT)
- **API Documentation**: SpringDoc OpenAPI 2.6.0
- **Database Migrations**: Flyway
- **Caching**: Caffeine 3.1.8
- **Observability**:
  - Spring Boot Actuator
  - Micrometer
  - OpenTelemetry with OTLP exporter
  - Logstash JSON encoder
- **Testing**: JUnit, Spring Security Test, Testcontainers

## Prerequisites

- **Java 21** or higher
- **Maven 3.6+** (or use included `mvnw` wrapper)
- **PostgreSQL 16+** (or Docker Compose)
- **Environment variables** configured (see Configuration section)

## Quick Start

### Option A: Using Docker Compose (Recommended for Development)

```bash
# Start PostgreSQL
docker-compose up -d postgres

# Run the application
./mvnw spring-boot:run
```

### Option B: Manual Setup

```bash
# Ensure PostgreSQL is running
# Configure environment variables (see Configuration section)
./mvnw spring-boot:run
```

## Configuration

### Required Environment Variables

The following environment variables must be set before starting the application:

- `APP_API_BASE_URL` - Base URL for the API (e.g., `http://localhost:8080/api/v1`)
- `APP_SECURITY_JWT_ISSUER` - JWT issuer claim
- `APP_SECURITY_JWT_AUDIENCE` - JWT audience claim
- `APP_SECURITY_JWT_SECRET` - JWT signing secret (minimum 16 characters)
- `APP_SECURITY_ENCRYPTION_KEY_ID` - Encryption key identifier
- `APP_SECURITY_ENCRYPTION_KEY` - Base64-encoded encryption key

### Database Configuration

Spring Boot auto-configures PostgreSQL connections. Default connection properties can be overridden via `application.properties` or environment variables:

- `spring.datasource.url` - Database URL
- `spring.datasource.username` - Database username
- `spring.datasource.password` - Database password

Flyway migrations run automatically on startup.

### Example `application.properties` (Optional)

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/dobee
spring.datasource.username=dobee
spring.datasource.password=dobee123
```

## Building the Project

```bash
# Compile and package
./mvnw clean package

# Run tests
./mvnw test

# Skip tests during build
./mvnw clean package -DskipTests
```

## Running the Application

### Development Mode

```bash
./mvnw spring-boot:run
```

### Production Mode

```bash
java -jar target/server-0.0.1-SNAPSHOT.jar
```

### Default Port

- Application runs on port **8080** by default
- Health endpoint: `http://localhost:8080/actuator/health`
- API base: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## API Documentation

OpenAPI/Swagger UI is available at: `http://localhost:8080/swagger-ui.html`

### API Endpoints

- `GET /api/v1/health` - Health check
- `GET /api/v1/todos` - List todos (requires `X-User-Id` header)
- `POST /api/v1/todos` - Create todo (requires `X-User-Id` header)
- `PATCH /api/v1/todos/{id}` - Update todo (merge-patch, requires `X-User-Id` header)

### Example Requests and Responses

#### Base URL
`http://localhost:8080`

#### GET /api/v1/health

Request:
```bash
curl -X GET http://localhost:8080/api/v1/health
```

Response:
```http
HTTP/1.1 200 OK
Content-Type: text/plain

ok
```

#### GET /api/v1/todos

Request:
```bash
curl -X GET "http://localhost:8080/api/v1/todos?page=0&size=20" \
  -H "X-User-Id: user-123"
```

Successful response:
```http
HTTP/1.1 200 OK
Content-Type: application/json

[
  {
    "id": "todo-1",
    "ownerId": "user-123",
    "title": "Buy groceries",
    "completed": false,
    "version": 0
  },
  {
    "id": "todo-2",
    "ownerId": "user-123",
    "title": "Write blog post",
    "completed": true,
    "version": 3
  }
]
```

#### POST /api/v1/todos

Request:
```bash
curl -X POST http://localhost:8080/api/v1/todos \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user-123" \
  -d '{
    "title": "Finish Dobee README"
  }'
```

Successful response:
```http
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": "todo-3",
  "ownerId": "user-123",
  "title": "Finish Dobee README",
  "completed": false,
  "version": 0
}
```

## Architecture Overview

The project follows **Hexagonal Architecture** (Ports & Adapters) principles:

- **`domain/`** - Domain entities and business logic
- **`application/`** - Application services and ports (interfaces)
- **`infrastructure/`** - Infrastructure implementations (JPA repositories, entities)
- **`api/`** - REST controllers (HTTP adapters)
- **`security/`** - Security configuration, filters, and JWT handling
- **`config/`** - Spring configuration classes
- **`web/`** - Web-related utilities (filters, error handling, problem details)

This architecture ensures separation of concerns, testability, and maintainability by isolating business logic from infrastructure details.

## Database Migrations

- Migrations located in: `src/main/resources/db/migration/`
- Flyway runs migrations automatically on startup
- Current migration: `V1__create_todos.sql`
- Migrations are versioned and ordered automatically by Flyway

To add a new migration:
1. Create a new file following the naming pattern: `V{version}__{description}.sql`
2. Place it in `src/main/resources/db/migration/`
3. Flyway will execute it on the next application startup

## Security

- **JWT-based authentication** - Tokens are validated using Nimbus JOSE + JWT
- **Spring Security configuration** - Custom security filters and authentication
- **Security headers** - CSP, HSTS, and other security headers configured
- **Input sanitization** - Protection against injection attacks
- **Sensitive header redaction** - Security headers are redacted in logs
- **Authorization** - Role-based access control for API endpoints

## Testing

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=TodoApplicationServiceTest
```

### Test Types

- **Unit tests** - Application services and domain logic
- **Integration tests** - Testcontainers with PostgreSQL for database operations
- **Security tests** - Authorization and authentication scenarios

Tests use:
- JUnit 5 for test framework
- Spring Boot Test for integration testing
- Testcontainers for PostgreSQL integration tests
- Spring Security Test for security testing

## Observability

### Actuator Endpoints

- `/actuator/health` - Health check (publicly accessible)
- `/actuator/info` - Application info (publicly accessible)
- Additional endpoints configurable via `management.endpoints.web.exposure.include`

### Metrics

- **Micrometer integration** - Metrics collection and export
- Custom metrics can be added using Micrometer's `MeterRegistry`

### Tracing

- **OpenTelemetry** with OTLP exporter
- Distributed tracing support for request tracking
- Configure OTLP endpoint via environment variables

### Logging

- **Structured JSON logging** using Logstash encoder
- Logs are formatted as JSON for easy parsing by log aggregation tools
- Configuration in `src/main/resources/logback-spring.xml`

## Development Guidelines

- Follow **hexagonal architecture** principles
- Use **domain-driven design** concepts
- Write **tests** for new features
- Follow **Java naming conventions**
- Use **Spring Boot best practices**
- Keep domain logic independent of infrastructure
- Use dependency injection for testability

## Troubleshooting

### Common Issues

#### Database Connection Issues
- Ensure PostgreSQL is running: `docker-compose ps`
- Verify connection properties in environment variables or `application.properties`
- Check database credentials match your PostgreSQL setup

#### Environment Variable Validation Errors
- All required environment variables must be set (see Configuration section)
- JWT secret must be at least 16 characters
- Encryption key must be valid Base64-encoded string

#### Port Already in Use
- Change the port by setting `server.port` property or `SERVER_PORT` environment variable
- Check if another process is using port 8080: `lsof -i :8080`

#### Migration Failures
- Check Flyway migration logs in application startup
- Ensure database schema is in expected state
- Review migration files for syntax errors

### Log Location

Logs are output to the console in JSON format. For file-based logging, configure `logback-spring.xml` with file appenders.

## Additional Resources

- [Project Documentation](../documentation/)
- [Client README](../dobee-client/README.md)
- [Project Charter](../documentation/project-charter.md)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Flyway Documentation](https://flywaydb.org/documentation/)

## License

(To be determined)

