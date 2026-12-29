# Payment Validation Service

A Spring Boot microservice responsible for validating payment requests in a microservices-based payment processing system.

## Overview

The Payment Validation Service is developed using Java and Spring Boot. It provides a REST API for payment validation and supports secure request verification as part of the payment processing workflow.

The service is designed with a microservices architecture in mind and can communicate with other services in the payment ecosystem.

## Tech Stack

- **Language:** Java
- **Framework:** Spring Boot
- **Build Tool:** Maven
- **API:** REST APIs
- **Security:** HMAC-based request signature verification
- **Version Control:** Git and GitHub

## Key Features

- REST API-based payment request handling.
- Payment request validation.
- HMAC signature verification for request authenticity.
- Externalized configuration using environment variables.
- Maven-based build and dependency management.
- Support for environment-specific Spring profiles.

## Project Structure

```text
payment-validation-service/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Prerequisites

- Java Development Kit (JDK)
- Maven (optional, as the project includes Maven Wrapper)
- IDE such as IntelliJ IDEA or VS Code

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/KalpakRamidwar/payment-validation-service.git
```

### 2. Navigate to the project directory

```bash
cd payment-validation-service
```

### 3. Configure environment variables

Configure the required environment variables before starting the application.

Refer to the application configuration files to identify the required values.

**Security Note:** Never commit actual API keys, database passwords, HMAC secrets, or other sensitive credentials to GitHub.

### 4. Build and test the project

Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

macOS/Linux:

```bash
./mvnw clean test
```

### 5. Run the application

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

## Configuration

The application uses Spring Boot configuration files and environment-specific profiles.

Make sure the appropriate Spring profile and required environment variables are configured before running the service.

## Future Improvements

- Add comprehensive unit and integration tests.
- Improve API documentation.
- Add centralized logging and monitoring.
- Improve service-level error handling.


## API Endpoints

Base URL: `http://localhost:8080`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/v1/payments` | Accepts a payment request, validates the input, and delegates processing to the payment service. |
| GET | `/v1/payments/{id}` | Accepts a payment ID and returns a payment-details placeholder message. |

### 1. Create Payment

**Endpoint:** `POST /v1/payments`

**Request Header:**
```http
Content-Type: application/json
```

**Description:**

Accepts payment details in JSON format. The request is validated using Spring Boot validation before being passed to the payment service.

**Response:** Returns a `PaymentRes` object.

### 2. Get Payment

**Endpoint:** `GET /v1/payments/{id}`

**Example:**
```http
GET /v1/payments/12345
```

**Description:**

Accepts a payment ID as a path variable and returns a payment-details message.

**Example Response:**
```text
Payment details for ID: 12345
```

*Note: The GET endpoint currently returns a placeholder string. Actual payment retrieval logic is not implemented yet.*


### Payment Request JSON

**Endpoint:** `POST /v1/payments`

**Sample Request Body:**

```json
{
  "user": {
    "endUserId": "USER123",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phone": "+14155552671",
    "country": "US",
    "locale": "en-US"
  },
  "payment": {
    "totalAmount": 1000,
    "currency": "USD",
    "paymentType": "SALE",
    "paymentMethod": "APM",
    "provider": "STRIPE",
    "merchantTxnRef": "TXN123456",
    "cancelUrl": "https://example.com/payment/cancel",
    "successUrl": "https://example.com/payment/success",
    "lineItems": [
      {
        "quantity": 2,
        "currency": "USD",
        "productName": "Sample Product",
        "unitAmount": 500
      }
    ]
  }
}
```

**Request Validation:**

- `user` and `payment` are mandatory.
- `endUserId` cannot be blank.
- Email must follow a valid email format when provided.
- Phone number must use international E.164 format when provided.
- Country must contain a two-letter code when provided.
- Currency must contain three alphabetic characters.
- `paymentType` must be `SALE`.
- `paymentMethod` must be `APM`.
- `provider` must be `STRIPE`.
- Amounts and quantities must be positive, except `unitAmount`, which can be zero.
- Redirect URLs must be absolute HTTP or HTTPS URLs.
- At least one line item is required.
- Custom payment-total validation is applied through `@ValidPaymentTotal`.

### Payment Response JSON

The `PaymentRes` class contains the following fields:

| Field | Description |
|---|---|
| `id` | Payment identifier |
| `hostedPageUrl` | Hosted payment page URL |

**Illustrative Response:**

```json
{
  "id": "PAYMENT123",
  "hostedPageUrl": "https://example.com/checkout/PAYMENT123"
}
```

*Note: This is an illustrative response structure. Actual values depend on the payment service implementation.*




## Payment Processing Workflow

The Payment Validation Service follows a structured workflow to process payment requests.

1. The client sends a payment request through the REST API.
2. `PaymentController` receives the request and performs request validation.
3. `PaymentServiceImpl` retrieves the configured business validation rules from `ValidatorCache`.
4. The application dynamically retrieves and executes the corresponding business validator beans using Spring's `ApplicationContext`.
5. After successful validation, `StripeProviderHelper` prepares the HTTP request.
6. `StripeProviderClient` sends the request to the Stripe Provider microservice.
7. The Stripe response is processed by `StripeProviderHelper`.
8. The service extracts the provider reference and hosted payment page URL.
9. The `PaymentRes` object is returned to the client.

### Key Components

- **PaymentController:** Handles incoming payment API requests.
- **PaymentServiceImpl:** Coordinates payment validation and processing.
- **ValidatorCache:** Provides configured business validation rules.
- **BusinessValidator:** Defines the business validation contract.
- **StripeProviderHelper:** Prepares provider requests and processes responses.
- **StripeProviderClient:** Communicates with the Stripe Provider microservice.

### Architecture Benefits

- Separation of responsibilities between components.
- Configurable business validation rules.
- Integration with an external payment provider through a dedicated microservice.
- Reusable validation components.
- Structured payment response handling.



## Microservices Architecture

This project is part of a microservices-based payment processing system consisting of Payment Validation Service, Stripe Provider Service, and Eureka Service Registry.

### Service Communication

- Payment Validation Service registers itself with Eureka.
- Eureka maintains the service registry.
- Spring Cloud LoadBalancer resolves the `stripe-provider-service` service name.
- Payment Validation Service communicates with Stripe Provider Service using Spring RestClient.
- Resilience4j Circuit Breaker helps handle communication failures.

### Supporting Technologies

- **MySQL:** Configured for relational database connectivity.
- **Redis:** Configured for caching.
- **Spring Data JPA:** Database persistence.
- **Resilience4j:** Circuit-breaker protection.
- **Eureka:** Service registration and discovery.
- **Spring Cloud LoadBalancer:** Client-side service resolution.

### Architecture Diagram

The architecture diagram illustrates the payment request flow, service discovery, and communication between microservices.

<img width="1536" height="1024" alt="Payment Validation Service Architecture Overview" src="https://github.com/user-attachments/assets/5729816a-6893-4991-82ff-af2eb81dce99" />


## Author

**Kalpak Ramidwar**

- GitHub: [KalpakRamidwar](https://github.com/KalpakRamidwar)
