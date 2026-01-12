# README Plan for Dobee Server

## Overview
This document outlines the structure and content for the `dobee-server` README.md file.

## Proposed README Structure

### 1. **Header & Badge Section**
- Project name and description
- Build status badge (if CI/CD is set up)
- Java version badge
- Spring Boot version badge

### 2. **Project Description**
- Brief overview: "Dobee Server is the backend API for the Dobee todo application"
- Key features:
  - RESTful API for todo management
  - JWT-based authentication
  - PostgreSQL persistence with Flyway migrations
  - OpenAPI/Swagger documentation
  - Observability (Actuator, Micrometer, OpenTelemetry)
  - Caching with Caffeine
  - Internationalization support

### 3. **Technology Stack**
- **Framework**: Spring Boot 3.5.6
- **Language**: Java 21
- **Build Tool**: Maven
- **Database**: PostgreSQL (production), H2 (tests)
- **Security**: Spring Security with JWT
- **API Documentation**: SpringDoc OpenAPI
- **Database Migrations**: Flyway
- **Caching**: Caffeine
- **Observability**: 
  - Spring Boot Actuator
  - Micrometer
  - OpenTelemetry
  - Logstash JSON encoder
- **Testing**: JUnit, Spring Security Test, Testcontainers

### 4. **Prerequisites**
- Java 21 or higher
- Maven 3.6+ (or use included `mvnw`)
- PostgreSQL 16+ (or Docker Compose)
- Environment variables configured (see Configuration section)

### 5. **Quick Start**

#### Option A: Using Docker Compose (Recommended for Development)
```bash
# Start PostgreSQL
docker-compose up -d postgres

# Run the application
./mvnw spring-boot:run
```

#### Option B: Manual Setup
```bash
# Ensure PostgreSQL is running
# Configure environment variables (see Configuration section)
./mvnw spring-boot:run
```

### 6. **Configuration**

#### Required Environment Variables
- `APP_API_BASE_URL` - Base URL for the API
- `APP_SECURITY_JWT_ISSUER` - JWT issuer claim
- `APP_SECURITY_JWT_AUDIENCE` - JWT audience claim
- `APP_SECURITY_JWT_SECRET` - JWT signing secret (minimum 16 characters)
- `APP_SECURITY_ENCRYPTION_KEY_ID` - Encryption key identifier
- `APP_SECURITY_ENCRYPTION_KEY` - Base64-encoded encryption key

#### Database Configuration
- Spring Boot auto-configuration for PostgreSQL
- Default connection properties (can be overridden via `application.properties` or environment variables)
- Flyway migrations run automatically on startup

#### Example `application.properties` (Optional)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/dobee
spring.datasource.username=dobee
spring.datasource.password=dobee123
```

### 7. **Building the Project**
```bash
# Compile and package
./mvnw clean package

# Run tests
./mvnw test

# Skip tests during build
./mvnw clean package -DskipTests
```

### 8. **Running the Application**

#### Development Mode
```bash
./mvnw spring-boot:run
```

#### Production Mode
```bash
java -jar target/server-0.0.1-SNAPSHOT.jar
```

#### Default Port
- Application runs on port `8080` by default
- Health endpoint: `http://localhost:8080/actuator/health`
- API base: `http://localhost:8080/api/v1`

### 9. **API Documentation**
- OpenAPI/Swagger UI available at: `http://localhost:8080/swagger-ui.html`
- API endpoints:
  - `GET /api/v1/health` - Health check
  - `GET /api/v1/todos` - List todos (requires `X-User-Id` header)
  - `POST /api/v1/todos` - Create todo (requires `X-User-Id` header)
  - `PATCH /api/v1/todos/{id}` - Update todo (merge-patch)

#### Example Requests and Responses

- **Base URL**: `http://localhost:8080`

- **GET /api/v1/health**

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

- **GET /api/v1/todos**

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

- **POST /api/v1/todos**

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

### 10. **Architecture Overview**
- **Hexagonal Architecture** (Ports & Adapters)
  - `domain/` - Domain entities and business logic
  - `application/` - Application services and ports
  - `infrastructure/` - Infrastructure implementations (JPA, repositories)
  - `api/` - REST controllers
  - `security/` - Security configuration and filters
  - `config/` - Spring configuration classes
  - `web/` - Web-related utilities (filters, error handling)

### 11. **Database Migrations**
- Migrations located in: `src/main/resources/db/migration/`
- Flyway runs migrations automatically on startup
- Current migration: `V1__create_todos.sql`
- Migrations are versioned and ordered automatically

### 12. **Security**
- JWT-based authentication
- Spring Security configuration
- Security headers (CSP, HSTS, etc.)
- Input sanitization
- Sensitive header redaction in logs

### 13. **Testing**
```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=TodoApplicationServiceTest
```

- Unit tests for application services
- Integration tests with Testcontainers (PostgreSQL)
- Security tests for authorization

### 14. **Observability**
- **Actuator Endpoints**:
  - `/actuator/health` - Health check
  - `/actuator/info` - Application info
  - Additional endpoints configurable via properties
- **Metrics**: Micrometer integration
- **Tracing**: OpenTelemetry with OTLP exporter
- **Logging**: Structured JSON logging (Logstash encoder)

### 15. **Development Guidelines**
- Follow hexagonal architecture principles
- Use domain-driven design concepts
- Write tests for new features
- Follow Java naming conventions
- Use Spring Boot best practices

### 16. **Troubleshooting**
- Common issues and solutions
- Log location and configuration
- Database connection issues
- Environment variable validation errors

### 17. **Additional Resources**
- Link to project documentation
- Link to client README
- Link to project charter
- Spring Boot documentation
- PostgreSQL documentation

### 18. **License**
- (To be determined)

---

## Notes for Implementation
- Replace placeholder values with actual project details
- Add any CI/CD badges if applicable
- Include actual example requests/responses if helpful
- Consider adding a "Contributing" section if this is an open-source project
- Add any project-specific deployment instructions
- Include information about feature flags if they become important

