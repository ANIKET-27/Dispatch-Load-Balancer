# Project Documentation: Event-Driven Dispatch System 

## Table of Contents
1.  [Introduction](#1-introduction)
2.  [Architectural Overview](#2-architectural-overview)
3.  [Key Design Decisions](#3-key-design-decisions)
4.  [How to Run the Project](#4-how-to-run-the-project)
5.  [Testing Strategy](#5-testing-strategy)

---

## 1. Introduction

This document provides a comprehensive architectural overview and explains the key design decisions behind the Event-Driven Dispatch System. The primary goal of this project is to create a highly scalable, resilient, and efficient backend system that optimizes the allocation of delivery orders to a fleet of vehicles in real-time.

The system is designed to handle complex business logic, including order prioritization, vehicle capacity constraints, and distance minimization, while ensuring high availability and low latency.

---

## 2. Architectural Overview

The system is built on a decoupled, **event-driven microservices architecture**. This pattern was chosen to ensure scalability, fault tolerance, and maintainability. Instead of a single monolithic application, the logic is broken down into small, independent services, each with a single, well-defined responsibility. These services communicate asynchronously through a central message broker.



### Core Components:

-   **Order Service:** The single source of truth for all order-related data. It handles the creation, validation, and storage of orders.
-   **Vehicle Service:** The single source of truth for all vehicle-related data and real-time state (e.g., location, availability, current orders).
-   **Dispatch Service:** A stateless orchestrator that contains the core decision-making logic for assignments. It consumes order events and finds the optimal vehicle for dispatch.
-   **RabbitMQ:** The message broker that facilitates all asynchronous communication between services. It provides queuing, routing, and message durability.
-   **PostgreSQL:** The primary relational database for storing transactional business data for the Order and Vehicle services.
-   **Redis:** An in-memory data store used by the Vehicle service for high-speed geospatial queries (finding nearby vehicles).
-   **Eureka Server:** A service registry that allows services to find and communicate with each other dynamically in the distributed environment.

---

## 3. Key Design Decisions

Several key architectural and design decisions were made to meet the project's requirements for scalability, efficiency, and resilience.

### A. Microservices over Monolith

A microservices architecture was chosen to break down the complex problem into smaller, manageable parts.

-   **Scalability:** Each service can be scaled independently. For instance, if order ingestion becomes a bottleneck, we can scale up only the `order-service` without affecting the others.
-   **Maintainability:** Smaller codebases are easier to understand, develop, and test. Different teams can work on different services concurrently.
-   **Technology Flexibility:** Each service uses the database best suited for its task (PostgreSQL for transactional integrity, Redis for speed), a flexibility not easily achieved in a monolith.

### B. Event-Driven Communication (RabbitMQ)

Instead of direct, synchronous API calls between services, we use an event-driven model.

-   **Decoupling:** Services are not directly aware of each other. The `order-service` simply publishes an `OrderCreatedEvent`; it doesn't know or care that the `dispatch-service` will consume it.
-   **Resilience:** If the `dispatch-service` is temporarily down, messages will queue up in RabbitMQ and be processed once the service comes back online, preventing data loss.
-   **API Responsiveness:** The public-facing `POST /api/dispatch/orders` endpoint can immediately return a `202 Accepted` response after publishing an event, without waiting for the complex dispatch logic to complete.

### C. Optimistic Locking for Race Conditions

In a distributed system, it's possible for two dispatch processes to select the same available vehicle simultaneously. We use **Optimistic Locking** with a `@Version` column on the Vehicle entity. An assignment command is only successful if the version matches. This is a highly performant, non-blocking strategy that is ideal for high-throughput systems.

### D. Progressive Radius Search

To find the nearest vehicle efficiently, the search starts in a very small geographic area (e.g., 2km radius). If no suitable vehicle is found, the search radius is automatically doubled and the query is retried. This ensures we always find the closest possible vehicle first while minimizing the scope of the initial queries.

### E. Priority Queues

To ensure high-priority orders are processed first, the RabbitMQ queue that the `dispatch-service` listens to is configured as a **priority queue**. This guarantees that messages are consumed based on the business value they represent, not just their arrival time.

---
### Run the Application:

#### 1: Docker Compose For Setting up Infa.

1.  Navigate to the root directory of the project (where `docker-compose.yml` is located).
2.  Run the following command:
    ```bash
    docker compose up --build
    ```
    This command will build a Docker image and start a Redis container.

---

#### 2: Run Manually the SpringBoot Application in the same order.

1.  Make sure Redis is already installed and running locally (e.g., by starting `redis-server`).
2.  Start the microservices one by one in the following order, as services depend on the discovery service being available first. Run each command in a separate terminal.

    ```bash
    # Discovery Service (port 8761)
    cd service-discovery
    mvn spring-boot:run
    ```

    ```bash
    # Dispatch Service (port 8081)
    cd dispatch-service
    mvn spring-boot:run
    ```

    ```bash
    # Order Service (port 8082)
    cd order-service
    mvn spring-boot:run
    ```

    ```bash
    # Vehicle Service (port 8083)
    cd vehicle-service
    mvn spring-boot:run
    ```

    ```bash
    # API Gateway (port 8080, entry point for clients)
    cd api-gateway
    mvn spring-boot:run
    ```

### Accessing Services:

-   **Eureka Dashboard:** `http://localhost:8761`
-   **RabbitMQ Management UI:** `http://localhost:15672` (user: guest, pass: guest)
-   **All the Services are accessed through API Gateway:** `http://localhost:8080`

---
