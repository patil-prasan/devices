# Devices API

REST API for managing device resources.

## Features
- Create, Read, Update (Full/Partial), and Delete devices.
- Search devices by brand or state.
- Business validations (e.g., in-use devices restrictions).
- Containerized with Docker and PostgreSQL.
- API documentation with Swagger UI.

## Technology Stack
- Java 21
- Spring Boot 4.0.5
- Spring Data JPA
- PostgreSQL
- Lombok
- SpringDoc OpenAPI (Swagger)
- Testcontainers (for integration testing)

## Prerequisites
- Docker and Docker Compose
- Maven (optional, if running locally)

## Running the Application

### Using Docker Compose (Recommended)
This will start both the application and the PostgreSQL database.

```bash
docker-compose up --build
```

The API will be available at `http://localhost:8080`.

### Local Development
1. Start a PostgreSQL instance.
2. Update `src/main/resources/application.properties` with your database credentials.
3. Run the application:
```bash
./mvnw spring-boot:run
```

## API Documentation
Once the application is running, you can access the Swagger UI at:
`http://localhost:8080/swagger-ui.html`

## API Endpoints

- `POST /api/v1/devices`: Create a new device.
- `GET /api/v1/devices`: Fetch all devices.
  - Query Params: `brand`, `state`.
- `GET /api/v1/devices/{id}`: Fetch a single device.
- `PUT /api/v1/devices/{id}`: Fully update a device.
- `PATCH /api/v1/devices/{id}`: Partially update a device.
- `DELETE /api/v1/devices/{id}`: Delete a device.

## Domain Validations
- Creation time is automatically set and cannot be updated.
- `name` and `brand` cannot be updated if the device `state` is `IN_USE`.
- `IN_USE` devices cannot be deleted.

## Testing
Run tests using Maven:
```bash
./mvnw test
```
