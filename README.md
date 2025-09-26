# GlobalPay - Scalable Payment Platform

A robust, scalable solution for an international payment platform built with Spring Boot microservices architecture. GlobalPay handles payment acquisitions and disbursements with an event-driven system ensuring reliable transaction processing.

## 🏗️ Architecture

GlobalPay is built using a microservices architecture with the following components:

- **Payment Acquisition Service**: Handles incoming payment requests and processes them through third-party payment vendors
- **Payment Disbursement Service**: Manages outgoing payments and fund transfers
- **Accounting Service**: Maintains financial records and transaction logs
- **Reconciliation Service**: Provides real-time reconciliation and reporting capabilities

## 🚀 Technology Stack

- **Java 17+**: Core programming language
- **Spring Boot 3.x**: Microservices framework
- **Apache Kafka**: Event-driven messaging and real-time data streaming
- **PostgreSQL**: Primary database for transactional data
- **Docker**: Containerization for deployment
- **AWS**: Cloud infrastructure and services
- **JWT**: Authentication and authorization
- **Stripe API**: Third-party payment processing (mock integration)

## 📋 Features

- ✅ Secure payment method management with PCI-DSS considerations
- ✅ Event-driven architecture for reliable transaction processing
- ✅ Real-time data feed for accounting and reconciliation
- ✅ JWT-based authentication and authorization
- ✅ Microservices architecture for scalability
- ✅ Docker containerization for easy deployment
- ✅ Integration with third-party payment vendors

## 🏃 Getting Started

### Prerequisites

- Java 17 or higher
- Docker and Docker Compose
- Maven 3.8+
- PostgreSQL 14+
- Apache Kafka (or use Docker Compose)

### Running with Docker Compose

1. Clone the repository:
```bash
git clone <repository-url>
cd GlobalPay
```

2. Start all services:
```bash
docker-compose up -d
```

This will start:
- PostgreSQL database
- Apache Kafka and Zookeeper
- All microservices

### Running Locally

1. Start PostgreSQL and Kafka:
```bash
docker-compose up -d postgres kafka zookeeper
```

2. Build the project:
```bash
mvn clean install
```

3. Run each microservice:
```bash
# Payment Acquisition Service
cd payment-acquisition-service
mvn spring-boot:run

# Payment Disbursement Service
cd payment-disbursement-service
mvn spring-boot:run

# Accounting Service
cd accounting-service
mvn spring-boot:run

# Reconciliation Service
cd reconciliation-service
mvn spring-boot:run
```

## 📁 Project Structure

```
GlobalPay/
├── payment-acquisition-service/    # Handles payment acquisitions
├── payment-disbursement-service/   # Handles payment disbursements
├── accounting-service/              # Accounting and transaction logging
├── reconciliation-service/          # Reconciliation and reporting
├── common/                          # Shared libraries and utilities
├── docker-compose.yml              # Docker Compose configuration
└── README.md                       # This file
```

## 🔐 Security

- JWT-based authentication for all API endpoints
- PCI-DSS compliant payment method storage
- Encrypted sensitive data
- Role-based access control (RBAC)

## 📊 API Documentation

API documentation is available via Swagger UI when services are running:
- Payment Acquisition: http://localhost:8081/swagger-ui.html
- Payment Disbursement: http://localhost:8082/swagger-ui.html
- Accounting: http://localhost:8083/swagger-ui.html
- Reconciliation: http://localhost:8084/swagger-ui.html

## 🧪 Testing

Run tests for all services:
```bash
mvn test
```

## 📝 License

This project is for demonstration purposes.

## 👤 Author

Vineet

