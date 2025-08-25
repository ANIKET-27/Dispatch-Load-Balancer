# Manual Testing Guide

This document provides a step-by-step guide to manually test and verify every core feature of the Event-Driven Dispatch System. Each scenario includes the exact API requests and the "under-the-hood" commands to prove the system is working as expected.

**Prerequisites:**
* All infrastructure is running via `docker-compose up -d`.
* All five Spring Boot microservices (`eureka-server`, `api-gateway`, `order-service`, `vehicle-service`, `dispatch-service`) are running.

---

## Scenario 1: Basic Operations & Verification

**Goal:** Confirm that vehicles and orders can be added to the system via the API Gateway and that the data is correctly persisted in the primary database (PostgreSQL) and the geospatial index (Redis).

### 1.1 Add a Fleet of Vehicles

* **Action:** Send a `POST` request **to the API Gateway** to onboard three vehicles. The gateway will route this to the `vehicle-service`.
* **`curl` Command:**
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/vehicles \
    -H "Content-Type: application/json" \
    -d '{
        "vehicles": [
            { "vehicleId": "VEH-DEL-1", "capacity": 80, "currentLatitude": 28.6328, "currentLongitude": 77.2196, "currentAddress": "Connaught Place, Delhi" },
            { "vehicleId": "VEH-NOI-1", "capacity": 100, "currentLatitude": 28.5355, "currentLongitude": 77.3910, "currentAddress": "Sector 18, Noida" },
            { "vehicleId": "VEH-GUR-1", "capacity": 120, "currentLatitude": 28.4595, "currentLongitude": 77.0266, "currentAddress": "Cyber Hub, Gurgaon" }
        ]
    }'
    ```

### 1.2 Verify Vehicle Persistence

* **Action:** Look directly into the databases to confirm the vehicles were saved.
* **PostgreSQL Verification:**
    ```bash
    # Connect to the PostgreSQL container
    docker exec -it dispatch-postgres psql -U admin -d dispatch_db

    # Run the SQL query
    SELECT vehicle_id, capacity, status FROM vehicles;
    ```
    * **Expected Outcome:** You will see all three vehicles listed with a status of `AVAILABLE`.

* **Redis GEO Verification:**
    ```bash
    # Connect to the Redis CLI
    docker exec -it dispatch-redis redis-cli

    # Check the position of one of the vehicles
    GEOPOS vehicles:location VEH-DEL-1
    ```
    * **Expected Outcome:** Redis will return the longitude and latitude for `VEH-DEL-1`.

---

## Scenario 2: Priority Queuing Showcase

**Goal:** Prove that a `HIGH` priority order is processed before an earlier `LOW` priority order.

### 2.1 Submit Orders (Low then High)

* **Action:** Submit a `LOW` priority order, then immediately submit a `HIGH` priority order **through the API Gateway**.
* **`curl` Command 1 (LOW Priority):**
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/orders \
    -H "Content-Type: application/json" \
    -d '{
        "orders": [
            { "orderId": "ORD-PRIO-LOW", "latitude": 28.6328, "longitude": 77.2196, "address": "A Low Priority Order in CP", "packageWeight": 10, "priority": "LOW" }
        ]
    }'
    ```
* **`curl` Command 2 (HIGH Priority):**
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/orders \
    -H "Content-Type: application/json" \
    -d '{
        "orders": [
            { "orderId": "ORD-PRIO-HIGH", "latitude": 28.6328, "longitude": 77.2196, "address": "A High Priority Order in CP", "packageWeight": 15, "priority": "HIGH" }
        ]
    }'
    ```

### 2.2 Verify Processing Order

* **Action:** Check the `dispatch-service` logs.
* **Expected Outcome:** The logs will clearly show that `ORD-PRIO-HIGH` was received and processed by the orchestrator *before* `ORD-PRIO-LOW`.

### 2.3 Verify Final Plan

* **Action:** Retrieve the dispatch plan **via the API Gateway**.
* **`curl` Command:**
    ```bash
    curl http://localhost:8080/api/dispatch/plan
    ```
* **Expected Outcome:** The plan will show both orders assigned to `VEH-DEL-1`.

---

## Scenario 3: Progressive Radius Search Showcase

**Goal:** Prove the system expands its search area when no vehicles are found nearby.

### 3.1 Submit a Distant Order

* **Action:** Submit an order in Faridabad, where no vehicles are nearby.
* **`curl` Command:**
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/orders \
    -H "Content-Type: application/json" \
    -d '{
        "orders": [
            { "orderId": "ORD-FARIDABAD", "latitude": 28.4089, "longitude": 77.3178, "address": "An Order in Faridabad", "packageWeight": 25, "priority": "MEDIUM" }
        ]
    }'
    ```

### 3.2 Verify Search Expansion

* **Action:** Check the `dispatch-service` logs.
* **Expected Outcome:** The logs will show attempts with increasing radii (2km, 4km, 8km) until a candidate is found.

---

## Scenario 4: Capacity Constraint Showcase

**Goal:** Prove the system rejects a closer vehicle if it lacks capacity.

### 4.1 Submit a Heavy Order

* **Action:** Submit an order of 90kg. The closest vehicle (`VEH-DEL-1`) has a capacity of only 80kg.
* **`curl` Command:**
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/orders \
    -H "Content-Type: application/json" \
    -d '{
        "orders": [
            { "orderId": "ORD-HEAVY", "latitude": 28.6328, "longitude": 77.2196, "address": "A Heavy Order in CP", "packageWeight": 90, "priority": "HIGH" }
        ]
    }'
    ```

### 4.2 Verify Intelligent Assignment

* **Action:** Check the dispatch plan.
* **`curl` Command:**
    ```bash
    curl -X GET http://localhost:8080/api/dispatch/plan
    ```
* **Expected Outcome:** The plan will show `ORD-HEAVY` assigned to `VEH-NOI-1` (capacity 100kg), *not* the closer `VEH-DEL-1`.

---

## Scenario 5: Race Condition Resilience Showcase

**Goal:** Prove the system handles two simultaneous requests for the same vehicle, successfully assigning one and correctly retrying the other.

### 5.1 Submit Competing Orders

* **Action:** Open two terminals. Run the first command, then immediately run the second. Both will compete for the only available vehicle, `VEH-GUR-1`.
* **`curl` Command (Terminal A):**
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/orders \
    -H "Content-Type: application/json" \
    -d '{"orders": [{"orderId": "ORD-RACE-A", "latitude": 28.4595, "longitude": 77.0266, "address": "First Race Order", "packageWeight": 30, "priority": "HIGH"}]}'
    ```
* **`curl` Command (Terminal B):**
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/orders \
    -H "Content-Type: application/json" \
    -d '{"orders": [{"orderId": "ORD-RACE-B", "latitude": 28.4595, "longitude": 77.0266, "address": "Second Race Order", "packageWeight": 40, "priority": "HIGH"}]}'
    ```

### 5.2 Verify Resilient Handling

* **Action:** Check the logs and the database.
* **`vehicle-service` Logs:** You will see a `WARN` message for one of the orders, stating "Race condition detected".
* **`dispatch-service` Logs:** You will see a log indicating it received the assignment failure event and is triggering a retry for the failed order, excluding `VEH-GUR-1`.
* **PostgreSQL Verification:**
    ```bash
    docker exec -it dispatch-postgres psql -U admin -d dispatch_db
    SELECT vehicle_id, version, status, current_load FROM vehicles WHERE vehicle_id = 'VEH-GUR-1';
    ```
* **Expected Outcome:** The database will show `version: 1` and `status: ON_TRIP`, with a `current_load` corresponding to the first successful order. The second order will likely remain unassigned as there are no other vehicles.

