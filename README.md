# Insurance Microservices Project

A Spring Boot-based microservices application for managing insurance customers, authentication, and insurance policies. The project follows a microservices architecture with service discovery, API Gateway routing, JWT-based authentication, inter-service communication, and resilience mechanisms.

## Architecture

The application consists of five microservices:

| Service | Responsibility | Port |
|---|---|---|
| API Gateway | Central entry point and routing to backend services | 8079 |
| Auth Service | Authentication and JWT token generation/validation | 8083 |
| Customer Service | Customer management operations | 8081 |
| Policy Service | Insurance policy management and premium-related operations | 8082 |
| Eureka Server | Service discovery and registration | 8761 |

### Architecture Overview

```text
                    Client / Postman
                          |
                          v
                   API Gateway :8079
                          |
              +-----------+-----------+
              |           |           |
              v           v           v
        Auth Service  Customer     Policy
          :8083       Service      Service
                      :8081        :8082
              \           |          /
               \          |         /
                +---------+---------+
                          |
                    Eureka Server
                       :8761
```

## Tech Stack

### Backend
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- Spring Security
- JWT Authentication
- Spring Cloud
- Spring Cloud Gateway
- Netflix Eureka
- OpenFeign

### Database
- PostgreSQL

### Resilience
- Resilience4j Circuit Breaker
- Retry
- Rate Limiter
- Bulkhead

### Tools
- Maven
- IntelliJ IDEA
- Postman
- Docker
- Git
- GitHub

## Microservices

### 1. API Gateway

- Acts as the entry point for client requests.
- Routes requests to backend microservices.
- Uses service discovery through Eureka.
- Supports load-balanced routing using service names.

Configured routes:

| Route | Destination |
|---|---|
| `/api/auth/**` | Auth Service |
| `/api/customers/**` | Customer Service |
| `/api/policies/**` | Policy Service |

### 2. Auth Service

Responsible for authentication-related functionality.

Features include:
- User authentication
- JWT token generation
- JWT-based authentication
- Password security using Spring Security
- Internal API key configuration for service communication

### 3. Customer Service

Responsible for customer management.

Features include:
- Customer creation and management
- Customer data retrieval
- REST API endpoints
- Integration with other microservices
- JWT-based security
- Resilience mechanisms for communication with Policy Service

### 4. Policy Service

Responsible for insurance policy management.

Features include:
- Insurance policy creation and retrieval
- Policy-related business logic
- Premium calculation
- Customer Service integration
- REST APIs
- JWT-based security

### 5. Eureka Server

Responsible for service discovery.

Features include:
- Service registration
- Service discovery
- Dynamic service lookup
- Integration with API Gateway and backend services

## Security

The application uses Spring Security and JWT-based authentication.

- Authentication handled by Auth Service
- JWT tokens used to authenticate subsequent requests
- Backend services validate JWT authentication
- Passwords are securely handled
- Internal API key configuration is used for protected internal communication

## Resilience and Fault Tolerance

Customer Service uses Resilience4j mechanisms for communication with Policy Service.

### Circuit Breaker
Helps prevent repeated calls to a failing downstream service.

### Retry
Retries failed operations based on configured retry policies.

### Rate Limiter
Limits the number of permitted calls within a configured time period.

### Bulkhead
Limits concurrent calls to protect the application from resource exhaustion.

## Database

The project uses PostgreSQL.

Separate databases are configured for the services:

- `auth_db`
- `customer_db`
- `policy_db`

Each service manages its own persistence layer using Spring Data JPA and Hibernate.

## Docker

Docker images have been created for the microservices:

- `api-gateway`
- `auth-service`
- `customer-service`
- `eureka-server`
- `policy-service`

The project is currently being prepared for a unified Docker Compose deployment with PostgreSQL and all microservices running on a shared Docker network.

## Project Structure

```text
Microservices-Insurance-Project/
│
├── api-gateway/
├── auth-service/
├── customer-service/
├── eureka-server/
├── policy-service/
│
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

- Java 17
- Maven
- PostgreSQL
- Docker
- IntelliJ IDEA (recommended)

### Configuration

Configure the required environment variables before running the services:

```text
DB_USERNAME
DB_PASSWORD
JWT_SECRET
INTERNAL_API_KEY
```

Do not commit credentials or secret values to GitHub.

### Running the Services

The services can be run individually during development.

Recommended startup order:

1. PostgreSQL
2. Eureka Server
3. Auth Service
4. Customer Service
5. Policy Service
6. API Gateway

Once the services are running, the Eureka dashboard can be accessed at:

```text
http://localhost:8761
```

The API Gateway is available at:

```text
http://localhost:8079
```

## Future Enhancements

- Unified Docker Compose deployment
- Kafka-based asynchronous communication
- Notification Service
- CI/CD pipeline
- Additional monitoring and observability

## Author

**Shailesh Shettar**

Java Backend Developer | Spring Boot | Microservices | Java | Spring Security | Docker
