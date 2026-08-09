# QuizCore 🎯

### Microservices-Based Quiz Platform

QuizCore is a backend-focused quiz platform built using **Java, Spring Boot, Spring Cloud and Apache Kafka**. The project demonstrates a microservices architecture where quiz and question management are separated into independently running services.

The system uses **Netflix Eureka for service discovery**, **Spring Cloud Gateway for centralized routing**, **OpenFeign for synchronous inter-service communication**, and **Apache Kafka for asynchronous event-driven communication**.

---

## 🏗️ Architecture

```text
                              ┌──────────────────────┐
                              │        Client        │
                              │ Postman / Frontend   │
                              └──────────┬───────────┘
                                         │
                                         │ HTTP
                                         ▼
                              ┌──────────────────────┐
                              │    API Gateway       │
                              │       :9090          │
                              └──────────┬───────────┘
                                         │
                              Service-based routing
                                         │
                    ┌────────────────────┴────────────────────┐
                    │                                         │
                    ▼                                         ▼
          ┌──────────────────┐                      ┌──────────────────┐
          │   Quiz Service   │                      │ Question Service │
          │      :8081       │                      │      :8082       │
          └────────┬─────────┘                      └────────┬─────────┘
                   │                                         │
                   │ OpenFeign                               │
                   │ synchronous HTTP                        │
                   └──────────────────────┐                  │
                                          │                  │
                                          ▼                  │
                                  ┌───────────────┐           │
                                  │    Eureka     │◄──────────┘
                                  │    :8761      │
                                  └───────────────┘


                    Asynchronous Event Flow
                    =======================

          ┌──────────────────┐
          │   Quiz Service   │
          └────────┬─────────┘
                   │
                   │ Publish QuizCreatedEvent
                   ▼
          ┌──────────────────┐
          │      Kafka       │
          │  quiz-created    │
          └────────┬─────────┘
                   │
                   │ Consume event
                   ▼
          ┌──────────────────┐
          │ Question Service │
          │   Kafka Consumer │
          └──────────────────┘
```

---

# ✨ Features

* Microservices-based architecture
* Separate Quiz and Question services
* Service discovery using **Netflix Eureka**
* Centralized routing using **Spring Cloud API Gateway**
* Synchronous inter-service communication using **OpenFeign**
* Asynchronous event communication using **Apache Kafka**
* PostgreSQL persistence
* Spring Data JPA and Hibernate
* Maven-based project management
* Service registration and discovery
* Kafka producer and consumer implementation
* Kafka topic with multiple partitions
* Layered architecture using Controller → Service → Repository
* Dynamic service resolution using logical service names

---

# 🛠️ Tech Stack

| Technology           | Purpose                                      |
| -------------------- | -------------------------------------------- |
| Java                 | Programming language                         |
| Spring Boot          | Application development                      |
| Spring Cloud         | Microservices infrastructure                 |
| Spring Cloud Gateway | API Gateway and routing                      |
| Netflix Eureka       | Service discovery                            |
| OpenFeign            | Synchronous service-to-service communication |
| Apache Kafka         | Asynchronous event-driven communication      |
| PostgreSQL           | Relational database                          |
| Spring Data JPA      | Data access                                  |
| Hibernate            | ORM                                          |
| Maven                | Dependency and build management              |
| Docker Compose       | Local Kafka infrastructure                   |

---

# 📦 Microservices

The project consists of four Spring Boot applications.

## 1. Service Registry

**Port:** `8761`

Responsible for service discovery using Netflix Eureka.

Services register themselves with Eureka so that they can communicate using logical service names instead of hardcoded IP addresses and ports.

```text
http://localhost:8761
```

---

## 2. Quiz Service

**Port:** `8081`

Responsible for:

* Creating quizzes
* Retrieving quizzes
* Retrieving all quizzes
* Communicating with Question Service
* Publishing `quiz-created` Kafka events

Main technologies:

* Spring Boot
* Spring Data JPA
* PostgreSQL
* Eureka Client
* OpenFeign
* Kafka Producer
* Spring Cloud LoadBalancer

---

## 3. Question Service

**Port:** `8082`

Responsible for:

* Creating questions
* Retrieving questions
* Retrieving all questions
* Retrieving questions associated with a quiz
* Consuming `quiz-created` Kafka events

Main technologies:

* Spring Boot
* Spring Data JPA
* PostgreSQL
* Eureka Client
* Kafka Consumer

---

## 4. API Gateway

**Port:** `9090`

Acts as the single entry point for external clients.

Routes:

```text
/quiz/** → quiz-service

/ques/** → questionService
```

The gateway uses service discovery and load-balanced service URIs.

Example:

```text
lb://quiz-service
lb://questionService
```

---

# 🔍 Why Microservices?

A monolithic implementation could also solve the quiz problem, but separating Quiz and Question functionality provides independent service boundaries.

For example:

```text
Monolith

┌────────────────────────────┐
│ Quiz + Questions + DB      │
│ Everything in one process  │
└────────────────────────────┘
```

QuizCore instead separates responsibilities:

```text
┌───────────────┐       ┌─────────────────┐
│ Quiz Service  │       │ Question Service│
└───────────────┘       └─────────────────┘
```

This allows services to be:

* Developed independently
* Deployed independently
* Scaled independently
* Changed without tightly coupling their internal implementations

The trade-off is additional distributed-system complexity such as network failures, service discovery, observability and inter-service communication.

---

# 🔎 Service Discovery with Eureka

Without service discovery, a service might directly depend on:

```text
http://localhost:8082
```

This becomes problematic when service instances change or multiple instances are deployed.

QuizCore uses Eureka:

```text
Quiz Service
     │
     │ "questionService"
     ▼
  Eureka
     │
     ▼
Question Service Instance
```

The services register themselves with Eureka.

Example:

```text
Eureka
│
├── quiz-service
│      └── localhost:8081
│
└── questionService
       └── localhost:8082
```

This removes the need for hardcoded service locations.

---

# 🚪 API Gateway

The API Gateway provides a single entry point to the backend.

Instead of exposing:

```text
localhost:8081
localhost:8082
```

to clients, clients communicate with:

```text
localhost:9090
```

Routing:

```text
/quiz/** → quiz-service

/ques/** → questionService
```

Example:

```http
GET http://localhost:9090/quiz/get/1
```

The gateway resolves:

```text
lb://quiz-service
```

and forwards the request to an available Quiz Service instance.

---

# 🔗 OpenFeign Communication

QuizCore uses Spring Cloud OpenFeign for synchronous communication between services.

The Quiz Service contains a Feign client conceptually like:

```java
@FeignClient(name = "questionService")
public interface QuestionClient {

    @GetMapping("/ques/get/{quiz_id}")
    List<QuestionEntity> findByQuizId(
        @PathVariable Long quiz_id
    );
}
```

Instead of manually constructing HTTP requests, the service can simply call:

```java
questionClient.findByQuizId(quizId);
```

Feign handles the HTTP request creation.

---

# 🔄 Synchronous Request Flow

Consider:

```http
GET /quiz/get/1
```

The complete flow is:

```text
Client
   │
   ▼
API Gateway :9090
   │
   │ /quiz/**
   ▼
Quiz Service :8081
   │
   │ Query Quiz
   ▼
PostgreSQL
   │
   ▼
Quiz Service
   │
   │ OpenFeign
   ▼
Eureka
   │
   │ Locate questionService
   ▼
Question Service :8082
   │
   │ Query questions
   ▼
PostgreSQL
   │
   ▼
Question Service
   │
   ▼
Quiz Service
   │
   ▼
API Gateway
   │
   ▼
Client
```

The Quiz Service combines the quiz information with the questions returned by the Question Service.

---

# 📨 Apache Kafka

Kafka is used for **asynchronous event-driven communication**.

The current Kafka flow is:

```text
Quiz Service
     │
     │ QuizCreatedEvent
     ▼
Kafka
     │
     │ quiz-created topic
     ▼
Question Service
     │
     ▼
Quiz Catalog
```

---

## Kafka Topic

Topic:

```text
quiz-created
```

The topic is configured with:

```text
3 partitions
```

---

# 📤 Kafka Producer

When a quiz is created, Quiz Service publishes an event.

Conceptually:

```text
POST /quiz/addQuiz
        │
        ▼
Quiz Service
        │
        ├── Save quiz
        │
        └── Publish QuizCreatedEvent
                    │
                    ▼
              Kafka topic
              quiz-created
```

The event contains information such as:

```json
{
  "quizId": 1,
  "name": "Java Basics"
}
```

The Quiz Service uses:

```text
KafkaTemplate<String, String>
```

to publish the event.

---

# 📥 Kafka Consumer

Question Service listens to:

```text
quiz-created
```

using:

```text
@KafkaListener
```

When an event is received:

```text
Kafka
   │
   ▼
QuizEventConsumer
   │
   ▼
Deserialize event
   │
   ▼
Save quiz metadata
```

The Question Service maintains a local quiz catalog based on these events.

This demonstrates asynchronous communication without requiring the Question Service to be synchronously called whenever quiz metadata is propagated.

---

# ⚡ OpenFeign vs Kafka

QuizCore intentionally demonstrates both communication styles.

## OpenFeign

Used when the Quiz Service needs an immediate response from Question Service.

```text
Quiz Service
     │
     │ HTTP request
     ▼
Question Service
     │
     │ HTTP response
     ▼
Quiz Service
```

This is synchronous.

---

## Kafka

Used for event-driven propagation.

```text
Quiz Service
     │
     │ Event
     ▼
Kafka
     │
     ▼
Question Service
```

The producer does not need to directly call the consumer.

This is asynchronous.

---

# 🗃️ Database

The services use PostgreSQL with Spring Data JPA and Hibernate.

Current development configuration:

```text
Database: microservice
Username: postgres
Port: 5432
```

The application currently uses:

```text
jdbc:postgresql://localhost:5432/microservice
```

JPA is configured with:

```text
hibernate.ddl-auto=update
```

for development convenience.

---

# 🧱 Layered Architecture

The services follow a layered structure:

```text
Controller
    │
    ▼
Service
    │
    ▼
Repository
    │
    ▼
PostgreSQL
```

### Controller

Responsible for HTTP request handling.

### Service

Contains business logic.

### Repository

Handles database interaction through Spring Data JPA.

---

# 📡 REST API

## Quiz Service

Base URL:

```text
http://localhost:8081/quiz
```

### Create Quiz

```http
POST /quiz/addQuiz
```

Example:

```json
{
  "name": "Java Basics"
}
```

---

### Get Quiz

```http
GET /quiz/get/{id}
```

Example:

```http
GET /quiz/get/1
```

This retrieves the quiz and obtains its associated questions through OpenFeign.

---

### Get All Quizzes

```http
GET /quiz/getAllQuiz
```

---

# Question Service

Base URL:

```text
http://localhost:8082/ques
```

### Create Question

```http
POST /ques/addQues
```

---

### Get Question

```http
GET /ques/get/{id}
```

---

### Get All Questions

```http
GET /ques/getQues
```

---

### Get Questions By Quiz

```http
GET /ques/get/{quiz_id}
```

> **Implementation note:** the current controller contains two `/get/{...}` mappings with different return types. This endpoint design should be refactored before treating the API as production-ready, for example by using distinct paths such as `/ques/{id}` and `/ques/quiz/{quizId}`.

---

# 🌐 Gateway API

The preferred client entry point is:

```text
http://localhost:9090
```

Examples:

```http
GET http://localhost:9090/quiz/getAllQuiz
```

```http
GET http://localhost:9090/quiz/get/1
```

```http
GET http://localhost:9090/ques/getQues
```

The Gateway routes these requests to the appropriate service using service discovery.

---

# 🐳 Running Kafka Locally

Kafka is provided through Docker Compose.

Start Kafka:

```bash
docker compose up -d
```

Check containers:

```bash
docker ps
```

Stop Kafka:

```bash
docker compose down
```

Kafka is exposed on:

```text
localhost:9092
```

---

# 🚀 Running the Project

## Prerequisites

Install:

* Java 17+
* Maven or use the provided Maven Wrapper
* PostgreSQL
* Docker Desktop
* Git

---

## 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd microservies-master
```

---

## 2. Start PostgreSQL

Create the database:

```sql
CREATE DATABASE microservice;
```

Update the credentials in:

```text
quizService/src/main/resources/application.yml

questionService/src/main/resources/application.yml
```

Example:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/microservice
    username: postgres
    password: 1234
```

For a real deployment, credentials should be supplied through environment variables or a secrets manager rather than committed to source control.

---

## 3. Start Kafka

From the project root:

```bash
docker compose up -d
```

Verify:

```bash
docker ps
```

---

## 4. Start Eureka Server

```bash
cd ServiceRegistry
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Open:

```text
http://localhost:8761
```

---

## 5. Start Question Service

Open another terminal:

```bash
cd questionService
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Runs on:

```text
8082
```

---

## 6. Start Quiz Service

Open another terminal:

```bash
cd quizService
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Runs on:

```text
8081
```

---

## 7. Start API Gateway

Open another terminal:

```bash
cd apiGateway
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Runs on:

```text
9090
```

---

# 🔬 Testing the Complete System

The recommended testing sequence is:

```text
Kafka
  ↓
Eureka
  ↓
Question Service
  ↓
Quiz Service
  ↓
OpenFeign
  ↓
API Gateway
  ↓
End-to-end request
```

---

## Step 1 — Verify Eureka

Open:

```text
http://localhost:8761
```

Verify that the services are registered.

Expected services include:

```text
QUIZ-SERVICE
QUESTIONSERVICE
```

---

## Step 2 — Verify Question Service

```http
GET http://localhost:8082/ques/getQues
```

---

## Step 3 — Verify Quiz Service

```http
GET http://localhost:8081/quiz/getAllQuiz
```

---

## Step 4 — Verify Gateway

```http
GET http://localhost:9090/quiz/getAllQuiz
```

If this works, the flow is:

```text
Client
 ↓
Gateway
 ↓
Eureka
 ↓
Quiz Service
```

---

## Step 5 — Verify OpenFeign

Create a quiz and questions belonging to that quiz.

Then request:

```http
GET http://localhost:9090/quiz/get/1
```

The Quiz Service should:

1. Retrieve the quiz.
2. Call Question Service using OpenFeign.
3. Retrieve associated questions.
4. Attach them to the response.
5. Return the combined result.

---

## Step 6 — Verify Kafka

Create a quiz:

```http
POST http://localhost:8081/quiz/addQuiz
```

Quiz Service publishes:

```text
quiz-created
```

Kafka event.

Question Service consumes the event using:

```text
@KafkaListener
```

This demonstrates asynchronous event propagation.

---

# 📊 Communication Patterns

| Communication              | Technology     | Usage                          |
| -------------------------- | -------------- | ------------------------------ |
| Client → Gateway           | HTTP/REST      | External API access            |
| Gateway → Quiz Service     | HTTP           | Routing                        |
| Gateway → Question Service | HTTP           | Routing                        |
| Quiz → Question            | OpenFeign      | Synchronous request/response   |
| Quiz → Kafka               | Kafka Producer | Asynchronous event publishing  |
| Kafka → Question           | Kafka Consumer | Asynchronous event consumption |
| Service → Database         | JPA/Hibernate  | Persistence                    |

---

# 🔐 Configuration

Important configuration files:

```text
ServiceRegistry/
└── src/main/resources/application.properties

apiGateway/
└── src/main/resources/application.yml

quizService/
└── src/main/resources/application.yml

questionService/
└── src/main/resources/application.yml
```

---

# 📁 Project Structure

```text
microservies-master/
│
├── ServiceRegistry/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
├── apiGateway/
│   ├── src/
│   ├── pom.xml
│   └── mvnw
│
├── quizService/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/quiz/quizService/
│   │       │       ├── Controller/
│   │       │       ├── Entity/
│   │       │       ├── Repository/
│   │       │       ├── Service/
│   │       │       └── Kafka/
│   │       └── resources/
│   ├── pom.xml
│   └── mvnw
│
├── questionService/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/question/questionService/
│   │       │       ├── controller/
│   │       │       ├── entities/
│   │       │       ├── repository/
│   │       │       ├── service/
│   │       │       └── kafka/
│   │       └── resources/
│   ├── pom.xml
│   └── mvnw
│
├── docker-compose.yml
└── README.md
```

---

# 🧠 Key Microservices Concepts Demonstrated

## Service Discovery

Services locate one another through Eureka rather than hardcoded IP addresses.

```text
Service
   ↓
Eureka
   ↓
Service instance
```

---

## API Gateway

Centralized entry point for external clients.

```text
Client
  ↓
Gateway
  ↓
Microservice
```

---

## Client-Side Load Balancing

The Gateway/Feign ecosystem can resolve logical service names and select available service instances.

```text
quiz-service
   ├── Instance 1
   ├── Instance 2
   └── Instance 3
```

---

## Synchronous Communication

OpenFeign:

```text
Quiz Service
     ↓
Question Service
     ↓
Response
```

---

## Asynchronous Communication

Kafka:

```text
Quiz Service
     ↓
Kafka
     ↓
Question Service
```

---

# ⚠️ Current Limitations

QuizCore is primarily a learning/project implementation of microservices patterns and is not yet a production-grade distributed system.

Current limitations include:

### 1. Shared Database

Both services currently use the same PostgreSQL database:

```text
Quiz Service ───────┐
                    ├── PostgreSQL
Question Service ───┘
```

A stronger microservices architecture would give each service ownership of its own database:

```text
Quiz Service ──→ Quiz DB

Question Service ──→ Question DB
```

---

### 2. Direct Entity Exposure

The current APIs return JPA entities directly.

A production implementation should introduce DTOs:

```text
Entity
  ↓
Service
  ↓
DTO
  ↓
Controller
```

This keeps API contracts independent from persistence models.

---

### 3. Basic Exception Handling

The current implementation uses basic runtime exceptions.

A production implementation should introduce:

```java
@RestControllerAdvice
```

with structured error responses and appropriate HTTP status codes.

---

### 4. Limited Validation

Request validation should be strengthened using Bean Validation:

```java
@NotBlank
@NotNull
@Size
```

and:

```java
@Valid
```

---

### 5. Resilience

The current implementation does not provide a complete resilience strategy around service-to-service calls.

Production improvements would include:

* Timeouts
* Controlled retries
* Exponential backoff
* Circuit breakers
* Fallback strategies
* Bulkheads

---

### 6. Security

Authentication and authorization are not currently implemented.

A production version could use:

```text
Spring Security
+
JWT / OAuth2
```

with authentication at the Gateway and/or service level.

---

### 7. Observability

Production deployment should include:

* Spring Boot Actuator
* Metrics
* Centralized logging
* Distributed tracing
* Prometheus
* Grafana
* OpenTelemetry

---

### 8. Database Migrations

`hibernate.ddl-auto=update` is convenient during development but should generally be replaced with controlled database migrations such as:

```text
Flyway
or
Liquibase
```

for production.

---

# 🔮 Future Improvements

Potential future enhancements:

* JWT authentication
* Role-based authorization
* DTO-based API contracts
* Global exception handling
* Validation
* Separate databases per service
* Resilience4j circuit breakers
* Retry and timeout policies
* Redis caching
* Rate limiting
* Distributed tracing
* Prometheus + Grafana monitoring
* Dockerize all services
* CI/CD with GitHub Actions
* Kubernetes deployment
* Kafka dead-letter topics
* Kafka retry topics
* Idempotent event processing
* API documentation with Swagger/OpenAPI

---

# 🎯 Why Kafka and OpenFeign Both Exist

These technologies solve different problems.

### OpenFeign

Used when an immediate response is required.

Example:

```text
GET Quiz
   ↓
Need questions immediately
   ↓
OpenFeign
   ↓
Question Service
   ↓
Questions
```

### Kafka

Used when information can be propagated asynchronously.

Example:

```text
Quiz Created
     ↓
Kafka Event
     ↓
Question Service
     ↓
Update local quiz catalog
```

Using Kafka for the synchronous quiz-question retrieval itself would add unnecessary complexity because the Quiz Service needs the questions immediately to construct the API response.

---

# 💡 Interview Explanation

If asked:

> **"Explain QuizCore in 60 seconds."**

A concise explanation is:

> QuizCore is a microservices-based quiz platform built with Java, Spring Boot and Spring Cloud. I separated quiz and question management into independent services. Eureka handles service discovery, while Spring Cloud Gateway provides a single entry point and routes requests to the appropriate service. For synchronous service-to-service communication, the Quiz Service uses OpenFeign to retrieve questions from the Question Service. I also integrated Apache Kafka for asynchronous event-driven communication: when a quiz is created, the Quiz Service publishes a `quiz-created` event and the Question Service consumes it to maintain local quiz metadata. PostgreSQL with Spring Data JPA handles persistence. The architecture demonstrates service discovery, centralized routing, synchronous HTTP communication and asynchronous event-driven communication.

---

# 📌 Key Interview Talking Points

Be prepared to explain:

1. Why microservices?
2. Why not a monolith?
3. How Eureka works
4. Eureka Server vs Eureka Client
5. Why service discovery is needed
6. What `lb://quiz-service` means
7. How API Gateway routes requests
8. Gateway vs Eureka
9. How OpenFeign works
10. Feign vs RestTemplate/WebClient
11. Synchronous vs asynchronous communication
12. Why Kafka is used
13. Producer vs consumer
14. Kafka topic and partitions
15. Consumer groups
16. What happens when a service goes down
17. Circuit breakers and retries
18. Horizontal scaling
19. Database-per-service architecture
20. How the project could be made production-ready

---

# 🏁 Project Summary

QuizCore demonstrates a practical microservices architecture using:

```text
Java
  +
Spring Boot
  +
Spring Cloud
  +
Eureka
  +
API Gateway
  +
OpenFeign
  +
Kafka
  +
PostgreSQL
  +
JPA/Hibernate
```

The core architecture combines **synchronous request-response communication through OpenFeign** with **asynchronous event-driven communication through Kafka**, while Eureka and the API Gateway provide the infrastructure required for service discovery and centralized routing.

---

## Author

**Manya Chauhan**

Backend-focused developer working with:

```text
Java
Spring Boot
Spring Cloud
Microservices
Kafka
PostgreSQL
Docker
AWS
```
