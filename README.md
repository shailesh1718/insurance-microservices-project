# Insurance Microservices Project

A Spring Boot-based microservices application for managing insurance customers, authentication, and insurance policies. The project follows a microservices architecture with service discovery, API Gateway routing, JWT-based authentication, inter-service communication, and resilience mechanisms.

## Architecture

The application consists of five Spring Boot services:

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

### Tools and Infrastructure
- Maven
- IntelliJ IDEA
- Postman
- Docker
- Docker Compose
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

The project uses PostgreSQL 17.

Separate databases are configured for the services:

- `auth_db`
- `customer_db`
- `policy_db`

Each service manages its own persistence layer using Spring Data JPA and Hibernate.

## Docker and Containerization

The application is containerized using Docker and orchestrated through a single root-level `docker-compose.yml` file.

The deployment includes six containers:

- PostgreSQL
- Eureka Server
- Auth Service
- Customer Service
- Policy Service
- API Gateway

### Docker Implementation

- Multi-stage Dockerfiles for Spring Boot services
- Centralized orchestration using Docker Compose
- Shared Docker network for inter-service communication
- Persistent PostgreSQL storage using a named Docker volume
- Environment-based configuration for application settings and secrets
- Container health checks using Spring Boot Actuator
- Dependency management using Docker Compose health conditions
- Automatic container restart policies

### Docker Deployment

#### Prerequisites

- Docker Desktop
- Docker Compose
- Git

#### 1. Clone the repository

```bash
git clone https://github.com/shailesh1718/insurance-microservices-project.git
cd insurance-microservices-project
```

#### 2. Configure environment variables

Create a root-level `.env` file containing:

```properties
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
INTERNAL_API_KEY=your_internal_api_key
```

Replace the placeholder values with your own credentials and secrets.

The repository also contains service-specific `.env.docker` files that provide Docker networking and service configuration.

Do not commit `.env` or any files containing actual credentials or secrets.

#### 3. Create the external Docker network and volume

The Compose configuration uses an externally managed network and PostgreSQL volume.

Create them before starting the application:

```bash
docker network create insurance-network
docker volume create postgres-data
```

#### 4. Build and start all services

```bash
docker compose up -d --build
```

This builds the service images and starts PostgreSQL and all five Spring Boot services.

#### 5. Verify container status

```bash
docker compose ps
```

Wait until all six containers report a healthy status.

#### 6. Access the application

| Component | URL |
|---|---|
| API Gateway | http://localhost:8079 |
| Eureka Dashboard | http://localhost:8761 |
| PostgreSQL | localhost:5434 |

Client requests should be routed through the API Gateway.

#### Useful Docker Commands

View logs:

```bash
docker compose logs -f
```

View logs for a specific service:

```bash
docker compose logs -f customer-service
```

Stop the application:

```bash
docker compose down
```

Restart services:

```bash
docker compose up -d
```

Note: `docker compose down` does not remove the external PostgreSQL volume. PostgreSQL data is persisted separately.

### Running Services Individually

The services can also be run individually during development.

Recommended startup order:

1. PostgreSQL
2. Eureka Server
3. Auth Service
4. Customer Service
5. Policy Service
6. API Gateway

Configure the required environment variables and database connections before starting the services.

## Project Structure

```text
Microservices-Insurance-Project/
│
├── api-gateway/
│   ├── Dockerfile
│   └── .env.docker
│
├── auth-service/
│   ├── Dockerfile
│   └── .env.docker
│
├── customer-service/
│   ├── Dockerfile
│   └── .env.docker
│
├── eureka-server/
│   └── Dockerfile
│
├── policy-service/
│   ├── Dockerfile
│   └── .env.docker
│
├── postgres/
│   └── init/
│       └── 01-create-databases.sql
│
├── .env                 # Local secrets; not committed
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Future Enhancements

- Kafka-based asynchronous communication
- Notification Service
- CI/CD pipeline
- Additional monitoring and observability

## Author

**Shailesh Shettar**

Java Backend Developer | Spring Boot | Microservices | Java | Spring Security | Docker