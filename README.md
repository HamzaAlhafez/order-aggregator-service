# Order Aggregator Service

Public gateway and aggregation microservice built with Spring Boot (Java 21) that exposes customer and order endpoints and communicates with `order-system-service` over HTTP using `WebClient`.

## Prerequisites

- Java 21
- Maven 3.9+
- Running instance of `order-system-service` on `http://localhost:8083`

## Configuration

Default configuration in `src/main/resources/application.yml`:

- **Server Port:** `8080`
- **Downstream Service URL:** `http://localhost:8083`

## Running the Service

```bash
mvn spring-boot:run
Running TestsBashmvn test
Public API EndpointsMethodEndpointDescriptionPOST/api/customersCreate a new customerPOST/api/ordersCreate a new order for a customerPUT/api/orders/{orderId}/statusUpdate an existing order statusGET/api/customers/{customerId}/ordersRetrieve all orders and aggregated total for a customer