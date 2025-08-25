# API Documentation

This document provides a comprehensive guide for developers interacting with the REST APIs of the Event-Driven Dispatch System. All requests should be sent to the API Gateway at `http://localhost:8080`.

---

## 1. Order & Dispatch APIs

These endpoints are related to creating orders and retrieving the dispatch plan. They are routed to the **`order-service`**.

* **Base Path**: `/api/dispatch`

### 1.1 Create Delivery Orders

Accepts a list of new delivery orders for asynchronous processing.

* **Endpoint**: `POST /api/dispatch/orders`
* **Description**: Submits one or more orders to the dispatch system. The system accepts the request immediately and begins processing the orders in the background. The final assignment is handled asynchronously.
* **Request Body**:

| Field               | Type             | Description                                                   | Required |
| :------------------ | :--------------- | :------------------------------------------------------------ | :------- |
| `orders`            | Array of Objects | A list containing the order objects.                          | Yes      |
| `orders[].orderId`  | String           | A unique identifier for the order.                            | Yes      |
| `orders[].latitude` | Double           | The latitude of the delivery location.                        | Yes      |
| `orders[].longitude`| Double           | The longitude of the delivery location.                       | Yes      |
| `orders[].address`  | String           | The full delivery address.                                    | Yes      |
| `orders[].packageWeight`| Double           | The weight of the package in kilograms.                       | Yes      |
| `orders[].priority` | String           | The priority of the order. Must be one of `HIGH`, `MEDIUM`, `LOW`. | Yes      |

* **Sample Request**:
    ```bash
    curl -X POST http://localhost:8080/api/dispatch/orders \
    -H "Content-Type: application/json" \
    -d '{
        "orders": [
            {
                "orderId": "ORD101",
                "latitude": 28.6139,
                "longitude": 77.2090,
                "address": "Connaught Place, Delhi, India",
                "packageWeight": 15.5,
                "priority": "HIGH"
            }
        ]
    }'
    ```

* **Success Response**:
    * **Code**: `202 Accepted`
    * **Body**:
        ```json
        {
            "message": "Delivery orders accepted."
        }
        ```

* **Error Responses**:
    * **Code**: `400 Bad Request` (If validation fails, e.g., a required field is missing)
    * **Body**:
        ```json
        {
            "timestamp": "2025-08-25T12:00:00.123Z",
            "status": 400,
            "error": "Bad Request",
            "path": "/api/dispatch/orders"
        }
        ```

### 1.2 Retrieve Dispatch Plan

Retrieves the current state of all assigned orders and the vehicles they are assigned to.

* **Endpoint**: `GET /api/dispatch/plan`
* **Description**: Provides a snapshot of the current dispatch plan, showing which orders have been successfully assigned to which vehicles, along with the total load and travel distance for each vehicle.
* **Sample Request**:
    ```bash
    curl -X GET http://localhost:8080/api/dispatch/plan
    ```

* **Success Response**:
    * **Code**: `200 OK`
    * **Body**:
        ```json
        {
            "dispatchPlan": [
                {
                    "vehicleId": "VEH001",
                    "totalLoad": 35.5,
                    "totalDistance": "8.45 km",
                    "assignedOrders": [
                        {
                            "orderId": "ORD101",
                            "latitude": 28.6139,
                            "longitude": 77.2090,
                            "address": "Connaught Place, Delhi, India",
                            "packageWeight": 15.5,
                            "priority": "HIGH",
                            "status": "ASSIGNED",
                            "assignedVehicleId": "VEH001"
                        }
                    ]
                }
            ]
        }
        ```

---

## 2. Vehicle APIs

These endpoints are related to managing the vehicle fleet. They are routed to the **`vehicle-service`**.

* **Base Path**: `/api/vehicles`

### 2.1 Create Fleet Vehicles

Accepts a list of new vehicles to be added to the fleet.

* **Endpoint**: `POST /api/vehicles`
* **Description**: Registers one or more vehicles with the system, making them available for dispatch.
* **Request Body**:

| Field                       | Type             | Description                                        | Required |
| :-------------------------- | :--------------- | :------------------------------------------------- | :------- |
| `vehicles`                  | Array of Objects | A list containing the vehicle objects.             | Yes      |
| `vehicles[].vehicleId`      | String           | A unique identifier for the vehicle.               | Yes      |
| `vehicles[].capacity`      | Double           | The maximum weight capacity of the vehicle in kg.  | Yes      |
| `vehicles[].currentLatitude`| Double           | The vehicle's starting latitude.                   | Yes      |
| `vehicles[].currentLongitude`| Double           | The vehicle's starting longitude.                  | Yes      |
| `vehicles[].currentAddress` | String           | The vehicle's starting address.                    | Yes      |

* **Sample Request**:
    ```bash
    curl -X POST http://localhost:8080/api/vehicles \
    -H "Content-Type: application/json" \
    -d '{
        "vehicles": [
            {
                "vehicleId": "VEH001",
                "capacity": 100.0,
                "currentLatitude": 28.7041,
                "currentLongitude": 77.1025,
                "currentAddress": "Karol Bagh, Delhi, India"
            }
        ]
    }'
    ```

* **Success Response**:
    * **Code**: `202 Accepted`
    * **Body**:
        ```json
        {
            "message": "Vehicle details accepted."
        }
        ```
