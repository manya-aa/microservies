# QuizCore – Microservices Quiz Platform

QuizCore is a Spring Boot/Spring Cloud microservices project with service discovery, centralized routing, synchronous service-to-service communication, and Kafka-based event communication.

## Services

- **Service Registry** – Eureka Server on `8761`
- **API Gateway** – centralized routing on `9090`
- **Quiz Service** – quiz APIs on `8081`
- **Question Service** – question APIs on `8082`
- **Kafka** – event broker on `9092`

## Communication

- API Gateway → services through Spring Cloud Gateway + Eureka + load balancing
- Quiz Service → Question Service through OpenFeign for synchronous question retrieval
- Quiz Service → Kafka using a `quiz-created` event when a quiz is created
- Question Service consumes `quiz-created` events and maintains a local quiz catalog

## Run locally

1. Start Kafka:

```bash
docker compose up -d
```

2. Start PostgreSQL and create the `microservice` database.

3. Start the services in this order:

```text
ServiceRegistry → questionService → quizService → apiGateway
```

4. Add a quiz through the Quiz Service/API Gateway. A `quiz-created` event is published to Kafka and consumed by Question Service.

## Example

```http
POST http://localhost:9090/quiz/addQuiz
Content-Type: application/json

{
  "name": "Java Basics"
}
```

Then retrieve it through:

```http
GET http://localhost:9090/quiz/get/1
```

The Quiz Service uses OpenFeign to retrieve questions from the Question Service and composes the response.
