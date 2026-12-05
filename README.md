# Insurance Policy Management System – Microservices

A backend REST API application built using **Java 17, Spring Boot, and Spring Cloud**, following a microservices architecture. The application manages customer information, authentication, and insurance policies, with service discovery, centralized API routing, secure inter-service communication, resilience mechanisms, and Docker Compose deployment.

## Table of Contents

1. [Project Overview](#project-overview)
2. [System Architecture](#system-architecture)
3. [Technology Stack](#technology-stack)
4. [Microservices Overview](#microservices-overview)
5. [Key Features](#key-features)
6. [Security](#security)
7. [Inter-Service Communication](#inter-service-communication)
8. [Resilience and Fault Tolerance](#resilience-and-fault-tolerance)
9. [Database Design](#database-design)
10. [API Endpoints](#api-endpoints)
11. [Docker Setup and Execution](#docker-setup-and-execution)
12. [Project Structure](#project-structure)
13. [Sample API Requests and Responses](#sample-api-requests-and-responses)

---

## Project Overview

The Insurance Policy Management System is a backend application developed using Spring Boot microservices.

The application was initially developed as a monolithic application and subsequently separated into three independent business services:

- **Auth Service:** Handles user authentication and JWT token generation.
- **Customer Service:** Manages customer information and customer-related operations.
- **Policy Service:** Handles insurance policy creation, retrieval, and premium calculation.

The system also includes an API Gateway for centralized request routing and a Eureka Server for service registration and discovery.

Each business service maintains its own PostgreSQL database, providing independent data management.

The project is containerized using Docker and Docker Compose, allowing all services and the database to run within a shared Docker network.

**Note:** This is a backend-only project. APIs are tested using Postman; no frontend application is included.

## System Architecture

The application follows a microservices architecture consisting of three business services, an API Gateway, and a Eureka Service Registry.

![Insurance Microservices Architecture](docs/architecture.png)

### Service Ports

| Service | Responsibility | Port |
|---|---|---:|
| API Gateway | Central entry point and request routing | 8079 |
| Auth Service | Authentication and JWT token generation | 8083 |
| Customer Service | Customer management | 8081 |
| Policy Service | Insurance policy management | 8082 |
| Eureka Server | Service registration and discovery | 8761 |
| PostgreSQL | Database server | 5434 (host) / 5432 (container) |

The three business services use separate logical PostgreSQL databases hosted within a single PostgreSQL container.

## Technology Stack

### Backend Development

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- Spring Security
- JWT Authentication
- Spring Cloud

### Microservices

- Spring Cloud Gateway
- Netflix Eureka
- OpenFeign
- RestClient

### Resilience and Fault Tolerance

- Resilience4j Circuit Breaker
- Retry
- Rate Limiter
- Bulkhead

### Database

- PostgreSQL 17

### Testing and API Tools

- JUnit 5
- Mockito
- Postman
- Swagger / OpenAPI

### Containerization and Development Tools

- Docker
- Docker Compose
- Maven
- Git
- GitHub
- IntelliJ IDEA

## Microservices Overview

### 1. API Gateway

**Technology:** Spring Cloud Gateway

The API Gateway acts as the single entry point for incoming client requests.

Responsibilities:

- Routes incoming requests to the appropriate backend microservice.
- Uses Eureka for service discovery.
- Supports load-balanced routing using service names.
- Provides centralized gateway configuration.
- Handles cross-cutting concerns such as CORS and rate limiting.

Configured route prefixes:

| Route Prefix | Destination |
|---|---|
| `/api/auth/**` | Auth Service |
| `/api/customers/**` | Customer Service |
| `/api/policies/**` | Policy Service |

### 2. Auth Service

**Technology:** Spring Boot, Spring Security, JWT

Responsible for authentication and user-related security operations.

Features:

- User registration and login.
- JWT token generation.
- Password encryption using BCrypt.
- Authentication using JWT.
- Role-based authorization using USER and ADMIN roles.
- Internal API-key-based authentication for protected service communication.

### 3. Customer Service

**Technology:** Spring Boot, Spring Data JPA, Hibernate

Responsible for customer management operations.

Features:

- Customer registration and creation.
- Customer information retrieval.
- Customer data validation.
- REST API endpoints.
- JWT-based endpoint security.
- Communication with other microservices.

### 4. Policy Service

**Technology:** Spring Boot, Spring Data JPA, Hibernate

Responsible for insurance policy management and related business operations.

Features:

- Insurance policy creation.
- Policy retrieval.
- Premium calculation.
- Policy search, filtering, and pagination.
- Customer Service integration.
- JWT-based endpoint security.

### 5. Eureka Server

**Technology:** Spring Cloud Netflix Eureka

Responsible for service registration and discovery.

Features:

- Service registration.
- Service discovery.
- Dynamic service lookup.
- Integration with the API Gateway and backend services.

## Key Features

- Microservices-based architecture.
- Separation of business responsibilities into independent services.
- Independent PostgreSQL databases for business services.
- Centralized API routing using Spring Cloud Gateway.
- Service registration and discovery using Eureka.
- JWT-based authentication and authorization.
- Role-based access control using USER and ADMIN roles.
- Internal API-key-based service authentication.
- Inter-service communication using OpenFeign and RestClient.
- Fault-tolerance mechanisms using Resilience4j.
- Pagination, sorting, and filtering for policy retrieval.
- Containerized deployment using Docker Compose.
- Health checks and persistent database storage.

## Security

The application uses Spring Security and JWT-based authentication.

Security implementation includes:

- User authentication handled by Auth Service.
- JWT token generation after successful authentication.
- JWT-based authentication for subsequent secured requests.
- Role-based authorization for USER and ADMIN roles.
- Password hashing using BCryptPasswordEncoder.
- Internal API-key-based authentication for protected service-to-service communication.

Sensitive configuration values such as database credentials, JWT secrets, and internal API keys are supplied through environment variables rather than being committed to source control.

## Inter-Service Communication

The application uses synchronous REST-based communication between microservices.

**Communication mechanisms:**

- **OpenFeign:** Declarative REST client for communication between Policy Service and Customer Service.
- **RestClient:** HTTP client for making REST calls between services.
- **Eureka:** Service discovery for locating registered microservices.

This approach allows services to communicate without depending on hardcoded container IP addresses.

## Resilience and Fault Tolerance

Resilience4j is used to implement fault-tolerance mechanisms for service communication and request handling.

### Circuit Breaker

Prevents repeated calls to a downstream service when it becomes unavailable or starts failing.

### Retry

Retries failed operations based on configured retry policies.

### Rate Limiter

Controls the number of permitted requests within a configured time period.

### Bulkhead

Limits concurrent operations to isolate failures and protect available resources.

## Database Design

The application uses **PostgreSQL 17** for persistent data storage.

Each business service maintains its own logical database.

| Database | Service |
|---|---|
| `auth_db` | Auth Service |
| `customer_db` | Customer Service |
| `policy_db` | Policy Service |

Each service manages its own persistence layer using Spring Data JPA and Hibernate.

The three databases run inside a single PostgreSQL container in the Docker Compose environment.

A named Docker volume, `postgres-data`, is used to persist PostgreSQL data across container restarts and recreation.

## API Endpoints

All external API requests are routed through the API Gateway.

**Base URL:**

```text
http://localhost:8079
```

### API Route Groups

| Service | Gateway Route Prefix | Purpose |
|---|---|---|
| Auth Service | `/api/auth/**` | Registration and authentication |
| Customer Service | `/api/customers/**` | Customer management |
| Policy Service | `/api/policies/**` | Insurance policy management |

### Supported Operations

**Auth Service**
- User registration
- User login
- JWT token generation

**Customer Service**
- Customer creation
- Customer details retrieval

**Policy Service**
- Policy creation
- Policy retrieval
- Policy search and filtering
- Paginated policy retrieval
- Premium calculation

The exact HTTP methods, endpoint paths, request payloads, and response structures are defined in the respective service controllers.

## Docker Setup and Execution

The entire application is containerized using Docker and managed through a single root-level `docker-compose.yml` file.

### Dockerized Components

The Docker Compose environment contains six containers:

| Container | Component |
|---|---|
| PostgreSQL | PostgreSQL 17 |
| Eureka Server | Service discovery |
| API Gateway | Centralized routing |
| Auth Service | Authentication |
| Customer Service | Customer management |
| Policy Service | Policy management |

### Docker Implementation

- Multi-stage Dockerfiles for Spring Boot services.
- Docker Compose for managing the complete application.
- Shared Docker network for inter-container communication.
- Environment-based configuration.
- PostgreSQL persistent named volume.
- Container health checks.
- Service startup dependencies using health conditions.
- Separate Docker configuration files for container-specific settings.

### Prerequisites

Install the following:

- Docker Desktop
- Git

Java and Maven are required if you also want to build and run individual services outside Docker.

### 1. Clone the Repository

```bash
git clone https://github.com/shailesh1718/insurance-microservices-project.git
```

Navigate to the project directory:

```bash
cd insurance-microservices-project
```

### 2. Configure Environment Variables

Create a root-level `.env` file in the project directory.

Add the following variables:

```properties
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
INTERNAL_API_KEY=your_internal_api_key
```

Replace the placeholder values with your own configuration.

Do not commit `.env` or actual secret values to GitHub.

The individual service `.env.docker` files contain non-secret Docker runtime configuration, such as container service names and internal URLs.

### 3. Create Docker Network

The application uses an external Docker network named `insurance-network`.

Create it using:

```bash
docker network create insurance-network
```

### 4. Create Persistent Docker Volume

The PostgreSQL database uses an external named volume called `postgres-data`.

Create it using:

```bash
docker volume create postgres-data
```

### 5. Start All Services

Build the Docker images and start the complete application:

```bash
docker compose up -d --build
```

Docker Compose will build and start the five Spring Boot services and PostgreSQL container.

### 6. Verify Container Status

Check the status of all containers:

```bash
docker compose ps
```

All six containers should reach a healthy state.

### 7. View Application Logs

View logs for all services:

```bash
docker compose logs -f
```

View logs for an individual service:

```bash
docker compose logs -f api-gateway
```

Replace `api-gateway` with the relevant Compose service name to inspect another service.

### 8. Access the Application

| Component | URL |
|---|---|
| API Gateway | http://localhost:8079 |
| Eureka Dashboard | http://localhost:8761 |
| PostgreSQL | localhost:5434 |

Use Postman to test the REST APIs through the API Gateway.

### 9. Stop the Application

Stop all containers:

```bash
docker compose down
```

This stops and removes the Compose containers and network resources managed by Compose, while retaining the external PostgreSQL volume and external network.

**Important:** Do not use `docker compose down -v` if you want to preserve your database volume.

### PostgreSQL Initialization

The SQL initialization scripts under `postgres/init` create the required databases when PostgreSQL initializes an empty data directory.

These initialization scripts execute only when the PostgreSQL data directory is initialized for the first time. Existing database volumes are not automatically reinitialized.

## Project Structure

```text
insurance-microservices-project/
│
├── api-gateway/
│   ├── src/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── .env.docker
│
├── auth-service/
│   ├── src/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── .env.docker
│
├── customer-service/
│   ├── src/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── .env.docker
│
├── eureka-server/
│   ├── src/
│   ├── Dockerfile
│   └── .dockerignore
│
├── policy-service/
│   ├── src/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── .env.docker
│
├── postgres/
│   └── init/
│       └── 01-create-databases.sql
│
├── docs/
│   └── architecture.png
│
├── .env
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Sample API Requests and Responses

The examples below use the API Gateway at `http://localhost:8079`.

### 1. Auth Service — Register User

**Endpoint details**

- Service: Auth Service
- HTTP method: `POST`
- Controller path: `/api/auth/register`
- API Gateway URL: `http://localhost:8079/api/auth/register`
- Authentication: Not required
- Required header: `Content-Type: application/json`
- Response status: `201 Created`

**Request**

```json
{
  "username": "shailesh1718",
  "email": "shailesh1718@example.com",
  "password": "StrongPass123"
}
```

**Response**

```json
{
  "message": "User registered successfully",
  "username": "shailesh1718",
  "email": "shailesh1718@example.com"
}
```

**Dependencies and notes**

- `username` must contain 3–30 characters.
- `password` must contain at least 8 characters.
- `email` must be valid and unique.
- The username and email must not already exist.

After registration, obtain the JWT:

```http
POST http://localhost:8079/api/auth/login
Content-Type: application/json
```

```json
{
  "username": "shailesh1718",
  "password": "StrongPass123"
}
```

The login endpoint returns `200 OK` with this response structure:

```json
{
  "accessToken": "<JWT>",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

### 2. Customer Service — Create Customer

**Endpoint details**

- Service: Customer Service
- HTTP method: `POST`
- Controller path: `/api/customers`
- API Gateway URL: `http://localhost:8079/api/customers`
- Authentication: Required
- Required role: `USER`
- Required headers:
  - `Authorization: Bearer <JWT>`
  - `Content-Type: application/json`
- Response status: `201 Created`

**Request**

```json
{
  "firstName": "Shailesh",
  "lastName": "Shettar",
  "dateOfBirth": "1992-06-15",
  "gender": "Male",
  "mobile": "9876543210"
}
```

`lastName` is optional; the remaining fields shown are required.

**Response**

For a fresh database:

```json
{
  "id": 1,
  "firstName": "Shailesh",
  "lastName": "Shettar",
  "email": "shailesh1718@example.com",
  "dateOfBirth": "1992-06-15",
  "gender": "Male",
  "mobile": "9876543210"
}
```

**Dependencies and notes**

- Register `shailesh1718` first, then call `/api/auth/login`.
- The JWT subject becomes the username and the `email` claim becomes the customer email.
- The mobile number must contain exactly 10 digits.
- The date of birth must use ISO format `YYYY-MM-DD` and must be in the past.
- The customer ID is database-generated.
- The service automatically associates the created customer with `shailesh1718` using its configured internal API key.

### 3. Policy Service — Create Policy

**Endpoint details**

- Service: Policy Service
- HTTP method: `POST`
- Controller path: `/api/policies`
- API Gateway URL: `http://localhost:8079/api/policies`
- Authentication: Required
- Required role: `USER`
- Required headers:
  - `Authorization: Bearer <JWT>`
  - `Content-Type: application/json`
- Response status: `201 Created`

**Request**

```json
{
  "customerId": 1,
  "planName": "TERM_LIFE",
  "sumAssured": 1000000,
  "policyTerm": 20,
  "premiumPayingTerm": 10,
  "premiumPaymentFrequency": "ANNUAL"
}
```

**Response**

```json
{
  "id": 1,
  "policyNumber": "POL-A1B2C3D4",
  "customerId": 1,
  "planName": "TERM_LIFE",
  "sumAssured": 1000000,
  "policyTerm": 20,
  "premiumPayingTerm": 10,
  "premiumPaymentFrequency": "ANNUAL",
  "premium": 24150.00
}
```

**Dependencies and notes**

- Create the customer for `shailesh1718` first and use the returned `id` as `customerId`.
- Log in again if the previous JWT is missing or expired.
- `customerId` must be positive.
- `sumAssured` must be at least `500000`.
- `policyTerm` and `premiumPayingTerm` must both be at least 5.
- Valid `planName` values are `TERM_LIFE`, `ENDOWMENT`, `CHILD_PLAN`, and `RETIREMENT`.
- Valid `premiumPaymentFrequency` values are `ANNUAL`, `HALF_YEARLY`, `QUARTERLY`, and `MONTHLY`.
- The customer ID must belong to `shailesh1718`; otherwise the policy service rejects the request.
- The actual `id` and `policyNumber` are database/generated values. `policyNumber` follows the `POL-` plus eight-character UUID prefix format.
- The internal API key used for Auth and Customer Service communication is service-to-service configuration and is not supplied directly by the caller.

---

## Author

**Shailesh Shettar**

Java Backend Developer | Java | Spring Boot | Microservices | Spring Security | Docker

GitHub: [github.com/shailesh1718](https://github.com/shailesh1718)

Project Repository: [insurance-microservices-project](https://github.com/shailesh1718/insurance-microservices-project)