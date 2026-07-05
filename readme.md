# UserOrder Application

Spring Boot application for managing users and orders. The project demonstrates basic REST APIs, JPA database access, and event-driven programming using Spring application events.

## Tech Stack

- Java 21
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- SQL Server
- Lombok
- Spring Mail
- Spring Application Events

## Main Features

- Fetch orders by date range
- Fetch paginated orders
- Fetch all orders for a specific user
- Create a new order
- Publish events when important actions happen
- Audit event activity through logs
- Send email notifications after order-related events

## Application Flow

### Create Order Flow

```text
POST /api/orders
        ↓
OrderController
        ↓
OrderService.createOrder()
        ↓
User is loaded from database
        ↓
Order is saved in database
        ↓
OrderCreatedEvent is published
        ↓
Listener runs after transaction commit
        ↓
Audit log is written
        ↓
Email notification is sent asynchronously
```

### Fetch Orders By Date Flow

```text
GET /api/orders?startDate=...&endDate=...
        ↓
OrderController
        ↓
OrderService.getOrders()
        ↓
Orders are fetched from database
        ↓
OrdersFetchedEvent is published
        ↓
Audit log is written
        ↓
Summary email can be sent
```

### Fetch Orders By User Flow

```text
GET /api/orders/user/{userId}
        ↓
OrderController
        ↓
OrderService.getOrdersByUserId()
        ↓
Orders are fetched for the user
        ↓
If orders exist, UserOrdersFetchedEvent is published
        ↓
Audit log is written
        ↓
User order summary email is sent
```

## Event-Driven Design Used

This app uses Spring in-app events.

**Main idea:**

- Service does the main business work
- Service publishes an event
- Listener reacts to that event
- Side effects happen outside the main service

**Example:**

```java
eventPublisher.publishEvent(new OrderCreatedEvent(...));
```

**Listener:**

```java
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void handleOrderCreated(OrderCreatedEvent event) {
    ...
}
```

## Why Events Are Used

Events help keep the main business service clean.

Without events, `OrderService` would directly call:

- `AuditService`
- `EmailService`
- `KafkaPublisher`
- `NotificationService`

With events, `OrderService` only publishes what happened:

- `OrderCreatedEvent`
- `OrdersFetchedEvent`
- `UserOrdersFetchedEvent`

Other components react separately.

## Events In This Application

### OrderCreatedEvent

Published after a new order is created.

Used for:
- Audit logging
- Email confirmation

### OrdersFetchedEvent

Published after orders are fetched by date range.

Used for:
- Audit logging
- Optional summary email

### UserOrdersFetchedEvent

Published after orders are fetched for a specific user.

Used for:
- Audit logging
- User order summary email

> If no orders are found, this event should not be published.

## Email Setup

Email uses Spring Mail.

**Environment variables:**

```env
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-gmail-app-password
APP_MAIL_ENABLED=true
```

> For Gmail, use an App Password, not your normal Gmail password.

**Mail config is read from environment variables:**

```properties
spring.mail.username=${MAIL_USERNAME:}
spring.mail.password=${MAIL_PASSWORD:}
app.mail.enabled=${APP_MAIL_ENABLED:false}
app.mail.from=${MAIL_USERNAME:no-reply@example.com}
```

## API Endpoints

### Create Order

`POST /api/orders`

Request body:

```json
{
  "userId": 1,
  "price": 499.99,
  "quantity": 2,
  "orderDate": "2026-07-05"
}
```

### Get Orders By Date

```
GET /api/orders?startDate=2026-01-01&endDate=2026-12-31
```

### Get Orders By User

```
GET /api/orders/user/1
```

### Get Paged Orders

```
GET /api/orders/paged?page=0&size=5&sortBy=orderDate&direction=asc
```

## Kafka Note

Kafka is installed locally, but this stage of the application uses Spring in-app events only.

**Next step:**

```text
Spring event listener
        ↓
Kafka producer
        ↓
Kafka topic
        ↓
Kafka consumer
```

This will convert the current in-app event-driven flow into a distributed event-driven flow.