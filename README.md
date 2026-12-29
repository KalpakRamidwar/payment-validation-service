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


## Author

**Kalpak Ramidwar**

- GitHub: [KalpakRamidwar](https://github.com/KalpakRamidwar)
