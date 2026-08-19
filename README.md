# SmartSpend – Personal Finance Management Platform

SmartSpend is a personal finance management platform built with **Java and Spring Boot**. It provides REST APIs for managing financial transactions, accounts, categories, and spending limits, with secure and structured backend architecture.

The project has been extended with a **Spending Anomaly Detection** feature that analyzes a user's recent expense history and identifies unusually high transactions.

## Features

### Financial Transactions

* Register income and expense transactions
* Retrieve transactions by owner
* Filter transactions by transaction type
* Retrieve recent transactions
* Support idempotent transaction registration
* Validate financial transactions before processing

### Spending Anomaly Detection

* Analyze proposed expenses against recent spending history
* Calculate average spending
* Calculate spending standard deviation
* Calculate an anomaly threshold
* Flag unusually high transactions
* Require a minimum transaction history before performing detection
* Return an explanation and statistical information through a REST API

### Spending Limits

* Support spending limits based on financial accounts and categories
* Automatically consume applicable limits for expense transactions
* Validate transactions against configured limits

### API Documentation

* RESTful API architecture
* Swagger/OpenAPI documentation
* Documented transaction endpoints
* Request and response validation

### Security

* Authentication and authorization using Spring Security
* JWT-based security
* Protected API endpoints

## Spending Anomaly Detection

The anomaly detection module evaluates a proposed expense using the user's recent expense transactions.

The current implementation uses:

```text
Average Spending
        +
2 × Standard Deviation
        =
Anomaly Threshold
```

If:

```text
Transaction Amount > Anomaly Threshold
```

the transaction is flagged as unusual.

A minimum of **5 previous expense transactions** is required before anomaly detection is performed.

### Example

If a user's recent spending is:

```text
₹500
₹650
₹700
₹550
₹800
₹600
```

and the user attempts a transaction of:

```text
₹8,500
```

the system can identify it as an unusually high transaction and return an anomaly warning.

## API Endpoint

### Check Spending Anomaly

```http
GET /api/v1/transactions/anomaly-check
```

Parameters:

```text
ownerId
amount
```

Example:

```http
GET /api/v1/transactions/anomaly-check?ownerId=1&amount=8500
```

Example response:

```json
{
  "anomaly": true,
  "amount": 8500,
  "averageAmount": 633.33,
  "standardDeviation": 99.44,
  "threshold": 832.21,
  "transactionCount": 6,
  "message": "Unusual spending detected. This transaction is significantly higher than your recent spending pattern."
}
```

## Architecture

The project follows a layered/domain-oriented architecture:

```text
                    REST API
                       |
                       v
                Controllers
                       |
                       v
                 Application
                    Services
                       |
                       v
                  Domain Layer
                       |
                       v
                Repository Layer
                       |
                       v
                   Database
```

For anomaly detection:

```text
Transaction Request
        |
        v
TransactionsController
        |
        v
SpendingAnomalyDetectionService
        |
        v
TransactionRepository
        |
        v
Recent Expense History
        |
        v
Statistical Analysis
        |
        v
AnomalyDetectionResult
        |
        v
REST Response
```

## Technology Stack

### Backend

* Java
* Spring Boot
* Spring Data JPA
* Spring Security
* JWT
* Maven

### Database

* PostgreSQL
* JPA/Hibernate

### API

* REST
* Swagger/OpenAPI

### Testing

* JUnit
* Mockito

### Development

* Git
* GitHub

## Project Structure

```text
intiva-api-platform/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── resolum/
│   │   │           └── intiva/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

## Key Components

### TransactionsController

Handles REST endpoints related to financial transactions.

### TransactionRepository

Provides database access for transaction records and retrieval of recent expense history.

### SpendingAnomalyDetectionService

Defines the business logic for detecting unusual spending behavior.

### SpendingAnomalyDetectionServiceImpl

Implements the anomaly detection algorithm using average spending and standard deviation.

### AnomalyDetectionResult

Represents the result of an anomaly analysis, including:

* Transaction amount
* Average spending
* Standard deviation
* Threshold
* Transaction count
* Anomaly status
* Explanation message

## Running the Project

Make sure the following are installed:

* Java
* Maven
* PostgreSQL

Clone the repository:

```bash
git clone https://github.com/aasthamahajan19/intiva-api-platform.git
```

Navigate to the project:

```bash
cd intiva-api-platform
```

Build the project:

```bash
mvn clean test
```

Run the application:

```bash
mvn spring-boot:run
```

## API Testing

The APIs can be tested using:

* Swagger UI
* Postman
* cURL

The anomaly detection endpoint can be tested using:

```text
GET /api/v1/transactions/anomaly-check?ownerId=1&amount=8500
```

## Future Improvements

Planned improvements include:

* Monthly financial insights
* Transaction CSV export
* Personalized spending recommendations
* Category-wise anomaly detection
* Machine-learning-based anomaly detection
* Real-time spending notifications
* Advanced financial dashboards

## Author

**Aastha Mahajan**

Computer Engineering
Thapar Institute of Engineering and Technology

GitHub:
https://github.com/aasthamahajan19

## Project Objective

The objective of SmartSpend is to provide a secure and scalable financial management backend while demonstrating practical software engineering concepts including:

* REST API development
* Java backend development
* Database management
* Authentication and authorization
* Domain-driven architecture
* Business rule validation
* Statistical analysis
* API documentation
* Automated testing
* Version control
