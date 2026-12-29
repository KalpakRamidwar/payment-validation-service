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

## Author

**Kalpak Ramidwar**

- GitHub: [KalpakRamidwar](https://github.com/KalpakRamidwar)
