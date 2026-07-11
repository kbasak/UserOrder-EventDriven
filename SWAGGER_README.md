# Swagger Learning Guide for UserOrder

This guide explains Swagger/OpenAPI in a simple way and shows how it is implemented in this project.

## 1. What is Swagger?

Swagger is a toolset for documenting and testing REST APIs.

It helps you:
- describe your API endpoints
- generate interactive documentation
- test API requests directly from the browser
- share API contracts with other developers

In modern Spring Boot apps, Swagger is usually implemented with OpenAPI, and Springdoc is the most common library for it.

---

## 2. What is OpenAPI?

OpenAPI is the standard specification used to describe REST APIs.

When you add Swagger/OpenAPI support, your application can expose:
- Swagger UI for interactive documentation
- OpenAPI JSON for machine-readable API definitions
- grouped API docs for different modules or controllers

---

## 3. Swagger in this project

This project already has Swagger configured and integrated.

### Main pieces used

1. Springdoc dependency in [pom.xml](pom.xml)
2. Swagger configuration in [src/main/java/com/order/product/UserOrder/config/OpenApiConfig.java](src/main/java/com/order/product/UserOrder/config/OpenApiConfig.java)
3. Swagger settings in [src/main/resources/application.properties](src/main/resources/application.properties)
4. API documentation annotations in [src/main/java/com/order/product/UserOrder/controller/OrderController.java](src/main/java/com/order/product/UserOrder/controller/OrderController.java)
5. Request and response schema annotations in [src/main/java/com/order/product/UserOrder/dto/CreateOrderRequest.java](src/main/java/com/order/product/UserOrder/dto/CreateOrderRequest.java) and [src/main/java/com/order/product/UserOrder/dto/OrderResponse.java](src/main/java/com/order/product/UserOrder/dto/OrderResponse.java)

---

## 4. Dependency added

The project uses the Springdoc dependency in [pom.xml](pom.xml):

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.0</version>
</dependency>
```

This dependency adds Swagger UI and OpenAPI support to the Spring Boot application.

---

## 5. Swagger configuration

The Swagger/OpenAPI information is configured in [src/main/java/com/order/product/UserOrder/config/OpenApiConfig.java](src/main/java/com/order/product/UserOrder/config/OpenApiConfig.java).

### What this class does

- defines the API title: "User Order API"
- adds a description for the API
- sets version information
- adds contact details
- adds a server URL for local development
- groups the order APIs under the "orders" group

### Important part of the config

```java
@Bean
public GroupedOpenApi ordersApi() {
    return GroupedOpenApi.builder()
            .group("orders")
            .pathsToMatch("/api/orders/**", "/api/orders")
            .build();
}
```

This tells Swagger to group all order-related endpoints under one section.

---

## 6. Swagger properties

The Swagger UI path and API docs path are defined in [src/main/resources/application.properties](src/main/resources/application.properties):

```properties
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operations-sorter=method
springdoc.swagger-ui.tags-sorter=alpha
springdoc.swagger-ui.doc-expansion=none
springdoc.swagger-ui.display-request-duration=true
springdoc.swagger-ui.filter=true
springdoc.swagger-ui.try-it-out-enabled=true
```

### What these properties mean

- `springdoc.api-docs.path`: where the OpenAPI JSON is exposed
- `springdoc.swagger-ui.path`: where Swagger UI is served
- `springdoc.swagger-ui.try-it-out-enabled`: allows testing endpoints directly from the UI

---

## 7. How the controller is documented

The main API endpoints are in [src/main/java/com/order/product/UserOrder/controller/OrderController.java](src/main/java/com/order/product/UserOrder/controller/OrderController.java).

Each endpoint uses Swagger annotations such as:

- `@Tag` to group the API under a category
- `@Operation` to describe the endpoint
- `@ApiResponse` to show success and error responses
- `@Parameter` to describe request parameters
- `@Schema` to describe request/response models

### Example 1: @Tag

```java
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "APIs for order creation and order lookup")
public class OrderController {
}
```

What it does:
- groups all related endpoints under the "Orders" section in Swagger UI

### Example 2: @Operation

```java
@Operation(
    summary = "Create an order",
    description = "Creates a new order for an existing user and returns the created order details.")
@PostMapping
public OrderResponse createOrder(@RequestBody CreateOrderRequest request) {
    return orderService.createOrder(request);
}
```

What it does:
- gives a summary and description for the endpoint
- shows up in Swagger UI as the operation description

### Example 3: @ApiResponse

```java
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Order created successfully"),
    @ApiResponse(responseCode = "400", description = "Invalid order request")
})
```

What it does:
- documents possible HTTP responses
- helps users understand both success and error cases

### Example 4: @Parameter

```java
@GetMapping
public List<OrderResponse> getOrders(
        @Parameter(description = "Start date in yyyy-MM-dd format", example = "2026-07-01")
        @RequestParam LocalDate startDate,

        @Parameter(description = "End date in yyyy-MM-dd format", example = "2026-07-10")
        @RequestParam LocalDate endDate) {
    return orderService.getOrders(startDate, endDate);
}
```

What it does:
- describes query parameters clearly
- shows example values in Swagger UI

### Example 5: @Schema

```java
@Schema(description = "Request body for creating an order")
public record CreateOrderRequest(
        @Schema(description = "User ID that owns the order", example = "1")
        Long userId,

        @Schema(description = "Single item price", example = "499.99")
        BigDecimal price,

        @Schema(description = "Order quantity", example = "2")
        Integer quantity,

        @Schema(description = "Order date in yyyy-MM-dd format", example = "2026-07-10")
        LocalDate orderDate
) {
}
```

What it does:
- describes the structure of the request body
- shows field-level descriptions and examples

### Example 6: @RequestBody with Swagger content

```java
@PostMapping
public OrderResponse createOrder(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Order details to create",
                required = true,
                content = @Content(
                        schema = @Schema(implementation = CreateOrderRequest.class),
                        examples = @ExampleObject(
                                name = "Create order",
                                value = """
                                        {
                                          \"userId\": 1,
                                          \"price\": 499.99,
                                          \"quantity\": 2,
                                          \"orderDate\": \"2026-07-10\"
                                        }
                                        """)))
        @RequestBody CreateOrderRequest request) {
    return orderService.createOrder(request);
}
```

What it does:
- adds a rich request body example in Swagger UI
- makes it easy for developers to understand the payload shape

### Example 7: Combining multiple annotations

```java
@Operation(
    summary = "Get orders between two dates",
    description = "Returns all orders whose order date falls between the supplied start and end dates.")
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "Orders fetched successfully"),
    @ApiResponse(responseCode = "400", description = "Invalid date range")
})
@GetMapping
public List<OrderResponse> getOrders(
        @Parameter(description = "Start date in yyyy-MM-dd format", example = "2026-07-01")
        @RequestParam LocalDate startDate,
        @Parameter(description = "End date in yyyy-MM-dd format", example = "2026-07-10")
        @RequestParam LocalDate endDate) {
    return orderService.getOrders(startDate, endDate);
}
```

This is the same pattern used in this project for the order endpoints.

---

## 8. How request and response models are documented

The DTO classes use `@Schema` to describe the structure of the payload.

### Request model

See [src/main/java/com/order/product/UserOrder/dto/CreateOrderRequest.java](src/main/java/com/order/product/UserOrder/dto/CreateOrderRequest.java):

```java
@Schema(description = "Request body for creating an order")
public record CreateOrderRequest(
        @Schema(description = "User ID that owns the order", example = "1")
        Long userId,
        ...
) {
}
```

### Response model

See [src/main/java/com/order/product/UserOrder/dto/OrderResponse.java](src/main/java/com/order/product/UserOrder/dto/OrderResponse.java):

This makes fields like `username`, `email`, `orderId`, `price`, and `orderDate` visible in the API docs.

---

## 9. Endpoints documented in this project

The Swagger UI documents these endpoints:

- `POST /api/orders`
- `GET /api/orders`
- `GET /api/orders/paged`
- `GET /api/orders/user/{userId}`

Each endpoint shows:
- summary and description
- request parameters
- request body examples
- response examples
- error responses

---

## 10. How to access Swagger in this project

Run the application:

```bash
./mvnw.cmd spring-boot:run
```

Then open:

- Swagger UI: http://localhost:8200/swagger-ui.html
- OpenAPI JSON: http://localhost:8200/v3/api-docs
- Grouped docs: http://localhost:8200/v3/api-docs/orders

---

## 11. What you will see in Swagger UI

When you open Swagger UI, you will see:
- the API title and description
- the order endpoints grouped under the "Orders" tag
- request examples
- response examples
- the ability to click "Try it out" and test the endpoints

---

## 12. Why Swagger is useful

Swagger helps developers:
- understand the API quickly
- avoid guessing request/response formats
- test endpoints without using Postman first
- keep documentation in sync with the code

In this project, Swagger makes the order APIs easier to explore and test.

---

## 13. Simple learning summary

If you want to remember the main idea, think of it like this:

- your controller defines the API endpoints
- Swagger annotations describe those endpoints
- Springdoc reads those annotations
- Swagger UI displays them as interactive documentation

---

## 14. Key files to study

- [pom.xml](pom.xml)
- [src/main/resources/application.properties](src/main/resources/application.properties)
- [src/main/java/com/order/product/UserOrder/config/OpenApiConfig.java](src/main/java/com/order/product/UserOrder/config/OpenApiConfig.java)
- [src/main/java/com/order/product/UserOrder/controller/OrderController.java](src/main/java/com/order/product/UserOrder/controller/OrderController.java)
- [src/main/java/com/order/product/UserOrder/dto/CreateOrderRequest.java](src/main/java/com/order/product/UserOrder/dto/CreateOrderRequest.java)
- [src/main/java/com/order/product/UserOrder/dto/OrderResponse.java](src/main/java/com/order/product/UserOrder/dto/OrderResponse.java)

