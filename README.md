# Microservices E-Commerce Platform

A microservices-based order management system demonstrating service-to-service communication, security, resilience, and observability patterns in a distributed architecture.

## Overview

The system handles the full lifecycle of placing an order: a customer browses products, places an order, the system verifies stock availability with the inventory service, confirms the order, and sends an email notification. All external traffic is routed through a single API gateway, secured with Keycloak, with inter-service calls protected by circuit breakers and the full request/response cycle observable through metrics, logs, and traces.

## Architecture

```
                            +-------------------+
                            |   Angular Client   |
                            +---------+----------+
                                      |
                                      v
                        +-------------------------+
                        |      API Gateway        |
                        |  (Spring Cloud Gateway)  |
                        |   Secured with Keycloak  |
                        +-------------------------+
                                      |
        +---------------+---------------+------------------+
        |               |               |                  |
        v               v               v                  v
+---------------+ +---------------+ +---------------+ +------------------+
| Product Service| | Order Service | |Inventory Service| |Notification Service|
|    (MongoDB)   | |    (MySQL)    | |     (MySQL)    | |    (Mail Sender)   |
+---------------+ +-------+-------+ +---------------+ +---------+----------+
                          |                   ^                  ^
                          |    OpenFeign      |                  |
                          +-------------------+                  |
                          |                                      |
                          |              Kafka                   |
                          +--------------------------------------+
```

## Request Flow

1. The client authenticates and sends requests through the API gateway, which validates the JWT issued by Keycloak before routing traffic to the appropriate service.
2. A customer places an order through the order service.
3. The order service calls the inventory service synchronously via OpenFeign to verify stock availability, protected by a Resilience4j circuit breaker to handle downstream failures gracefully.
4. If stock is available, the order is confirmed and an `OrderCreated` event is published to a Kafka topic.
5. The notification service consumes the event asynchronously and sends an order confirmation email.

## Services

**API Gateway**
Built with Spring Cloud Gateway. Acts as the single entry point for all client traffic, handles routing to downstream services, and enforces authentication via Keycloak (OAuth2/JWT).

**Product Service**
Manages the product catalog. Uses MongoDB as its data store.

**Order Service**
Handles order creation and orchestrates the order flow. Uses MySQL. Communicates synchronously with the inventory service via OpenFeign and asynchronously with the notification service via Kafka.

**Inventory Service**
Tracks and validates stock levels. Uses MySQL. Exposes endpoints consumed by the order service through OpenFeign.

**Notification Service**
Consumes order events from Kafka and sends order confirmation emails.

**Frontend**
A small Angular client for interacting with the system.

## Security

Keycloak acts as the OAuth2/OIDC authorization server. The API gateway validates incoming JWTs as a resource server before any request reaches a downstream service, centralizing authentication at the edge of the system.

## Resilience

Resilience4j is used for circuit breaking on the synchronous call path between the order service and the inventory service, preventing cascading failures if the inventory service becomes slow or unavailable. This includes a sliding window configuration, time limiter, and retry policy with defined fallback behavior.

## Observability

The system is instrumented with the Grafana stack:

- **Prometheus** collects application and JVM metrics exposed via Spring Boot Actuator (request rates, latencies, error rates, Kafka producer/consumer metrics).
- **Loki** aggregates logs from all services, shipped via Promtail, and makes them searchable through Grafana.
- **Tempo** collects distributed traces via OpenTelemetry, allowing a single request to be followed across service boundaries, including the Kafka hop between the order service and the notification service.
- **Grafana** serves as the unified visualization layer for all three, with dashboards built on top of the collected metrics, logs, and traces.

## Tech Stack

- **Backend**: Java, Spring Boot, Spring Cloud Gateway, Spring Security, Spring Data JPA, Spring Data MongoDB, Spring Kafka
- **Frontend**: Angular
- **Databases**: MySQL, MongoDB
- **Messaging**: Apache Kafka
- **Inter-service communication**: OpenFeign
- **Security**: Keycloak (OAuth2/JWT)
- **Resilience**: Resilience4j
- **Observability**: Prometheus, Loki, Tempo, Grafana
- **Containerization**: Docker, Docker Compose

## Running Locally

Infrastructure (Kafka, Keycloak, databases, and the observability stack) is defined in Docker Compose. Each service can be run independently once its required infrastructure is up.

```
docker-compose up -d
```

Start each service from its own module, then access the system through the API gateway.
