# Production-Quality Spring Boot Payment Gateway Backend

A scalable, secure, and robust Payment Gateway RESTful backend application built with **Spring Boot 3**, **Java 17**, **Spring Security**, **Spring Data JPA**, **JWT Authentication**, and **MySQL**. It features API Key management, idempotent payment processing, transaction tracking, refunds, webhook logs, and audit trails following a strict layered architecture (`Controller → Service → Repository → Entity → DTO`).

---

## Table of Contents
- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Folder Structure](#folder-structure)
- [Database Schema](#database-schema)
- [Authentication & Authorization Flow](#authentication--authorization-flow)
  - [JWT Flow (Merchant Operations)](#jwt-flow-merchant-operations)
  - [API Key Flow (Payment Operations)](#api-key-flow-payment-operations)
- [Payment & Idempotency Flow](#payment--idempotency-flow)
- [OpenAPI Swagger Documentation](#openapi-swagger-documentation)
- [Complete API Reference](#complete-api-reference)
- [Setup & Run Instructions](#setup--run-instructions)
- [Postman Testing & Collection Guide](#postman-testing--collection-guide)
- [Future Enhancements](#future-enhancements)

---

## Project Overview

The Payment Gateway Backend platform allows merchants to register, generate secure API keys (Live/Test), process payments with strict idempotency control, execute full and partial refunds, record payment transactions, log webhooks, and maintain detailed audit trails.

### Key Capabilities
- **Merchant Management**: Merchant onboarding, profile management, status validation (Active/Inactive), soft deletion.
- **Dual Authentication**: JWT bearer token security for merchant dashboard actions and secret API key (`X-API-KEY`) validation for payment processing.
- **Idempotency Protection**: Ensures payment requests sent with the same `Idempotency-Key` return the existing payment resource safely without duplicate charges or database records.
- **Transaction & Refund Management**: Complete lifecycle tracking for gateway transactions and refund operations.
- **Webhooks & Auditing**: Detailed event logging for merchant actions and payment operations.

---

## Architecture

The project strictly follows the **Layered Architecture Pattern**:

```
                              ┌───────────────────────────────────┐
                              │           Client / Postman        │
                              └─────────────────┬─────────────────┘
                                                │ (HTTP / JSON)
                                                ▼
                              ┌───────────────────────────────────┐
                              │         Security Filter           │
                              │   (JwtFilter / ApiKey Validation) │
                              └─────────────────┬─────────────────┘
                                                │
                                                ▼
                              ┌───────────────────────────────────┐
                              │          Controller Layer         │
                              │    (REST Endpoints & Validation)  │
                              └─────────────────┬─────────────────┘
                                                │ (DTOs)
                                                ▼
                              ┌───────────────────────────────────┐
                              │           Service Layer           │
                              │     (Business Logic & Rules)      │
                              └─────────────────┬─────────────────┘
                                                │ (Entities)
                                                ▼
                              ┌───────────────────────────────────┐
                              │         Repository Layer          │
                              │         (Spring Data JPA)         │
                              └─────────────────┬─────────────────┘
                                                │ (SQL Queries)
                                                ▼
                              ┌───────────────────────────────────┐
                              │          MySQL Database           │
                              └───────────────────────────────────┘
```

---

## Tech Stack

- **Java Version**: Java 17
- **Framework**: Spring Boot 3.5.6
- **Security**: Spring Security, JJWT (`0.11.5`), BCrypt Password Encoding
- **Data Access**: Spring Data JPA, Hibernate ORM
- **Database**: MySQL 8.x (H2 supported for testing)
- **API Documentation**: Springdoc OpenAPI 3 (`2.8.5`) / Swagger UI
- **Boilerplate Reduction**: Lombok
- **Build Tool**: Maven

---

## Folder Structure

```
com.Payment_Gateway
├── config
│   └── OpenApiConfig.java
├── controller
│   ├── ApiKeyController.java
│   ├── AuditLogController.java
│   ├── AuthenticationController.java
│   ├── MerchantController.java
│   ├── PaymentController.java
│   ├── PaymentTransactionController.java
│   ├── RefundController.java
│   └── WebhookController.java
├── dto
│   ├── apikey
│   ├── auth
│   ├── merchant
│   ├── payment
│   ├── PaymentTransaction
│   ├── refund
│   └── webhook
├── entity
│   ├── enums
│   ├── ApiKey.java
│   ├── AuditLog.java
│   ├── Merchant.java
│   ├── Payment.java
│   ├── PaymentTransaction.java
│   ├── Refund.java
│   └── Webhook.java
├── exception
│   ├── ErrorResponse.java
│   ├── GlobalExceptionHandler.java
│   └── [Custom Exceptions...]
├── repository
│   ├── ApiKeyRepository.java
│   ├── AuditLogRepository.java
│   ├── MerchantRepository.java
│   ├── PaymentRepository.java
│   ├── PaymentTransactionRepository.java
│   ├── RefundRepository.java
│   └── WebhookRepository.java
├── security
│   ├── JwtFilter.java
│   ├── JwtService.java
│   ├── MerchantDetails.java
│   ├── MerchantDetailsService.java
│   ├── PasswordConfig.java
│   ├── RestAccessDeniedHandler.java
│   ├── RestAuthenticationEntryPoint.java
│   └── SecurityConfig.java
├── service
│   ├── impl
│   │   ├── ApiKeyServiceImpl.java
│   │   ├── AuditLogServiceImpl.java
│   │   ├── AuthenticationServiceImpl.java
│   │   ├── MerchantServiceImpl.java
│   │   ├── PaymentServiceImpl.java
│   │   ├── PaymentTransactionServiceImpl.java
│   │   ├── RefundServiceImpl.java
│   │   └── WebhookServiceImpl.java
│   └── [Service Interfaces...]
└── util
    └── BCryptGenerator.java
```

---

## Database Schema

```
 ┌──────────────────────┐         ┌──────────────────────┐
 │      merchants       │ 1     * │       apikeys        │
 ├──────────────────────┼─────────┼──────────────────────┤
 │ id (PK)              │         │ id (PK)              │
 │ email (UNIQUE)       │         │ merchant_id (FK)     │
 │ business_name        │         │ key_prefix           │
 │ password             │         │ secret_key (UNIQUE)  │
 │ status (ENUM)        │         │ status (ENUM)        │
 └──────────┬───────────┘         └──────────────────────┘
            │ 1
            │
            │ *
 ┌──────────▼───────────┐         ┌──────────────────────┐
 │       payments       │ 1     * │ payment_transactions │
 ├──────────────────────┼─────────┼──────────────────────┤
 │ id (PK)              │         │ id (PK)              │
 │ merchant_id (FK)     │         │ payment_id (FK)      │
 │ payment_reference(UQ)│         │ transaction_ref(UQ)  │
 │ idempotency_key(UQ)  │         │ amount               │
 │ order_id             │         │ status (ENUM)        │
 │ amount               │         └──────────────────────┘
 │ currency             │
 │ status (ENUM)        │         ┌──────────────────────┐
 └──────────┬───────────┘ 1     * │       refunds        │
            ├─────────────────────┼──────────────────────┤
            │                     │ id (PK)              │
            │                     │ payment_id (FK)      │
            │                     │ refund_reference(UQ) │
            │                     │ amount               │
            │                     │ status (ENUM)        │
            │                     └──────────────────────┘
            │
            │ 1                   ┌──────────────────────┐
            ├────────────────────►│       webhooks       │
            │                   * └──────────────────────┘
            │
            │ 1                   ┌──────────────────────┐
            └────────────────────►│      audit_logs      │
                                * └──────────────────────┘
```

---

## Authentication & Authorization Flow

### JWT Flow (Merchant Operations)
1. **Registration**: Merchant registers via `POST /api/merchants`. Password is encrypted using BCrypt.
2. **Login**: Merchant logs in via `POST /api/auth/login` with email and password.
3. **Token Issuance**: `AuthenticationService` generates a signed JWT token via `JwtService`.
4. **Bearer Auth**: Client includes `Authorization: Bearer <token>` header for protected endpoints (`/api/apikeys/**`, `/api/merchants/**`).

### API Key Flow (Payment Operations)
1. **Key Generation**: Merchant generates live or test API keys via `POST /api/apikeys/merchant/{merchantId}`.
2. **Secret Header**: Client passes `X-API-KEY: sk_live_...` in payment creation requests.
3. **Key Validation**: `PaymentServiceImpl` validates that the API key exists, has status `ACTIVE`, and belongs to an `ACTIVE` merchant.

---

## Payment & Idempotency Flow

```
                     POST /api/payments
     Headers: X-API-KEY, Idempotency-Key: <unique-uuid>
                           │
                           ▼
                  Validate Secret Key
                           │
                           ▼
             Check Idempotency-Key Exists?
                       ╱       ╲
                     YES        NO
                     ╱            ╲
                    ▼              ▼
           Return Existing     Validate Amount & Currency
           Payment Response        Generate pay_ref & order_id
                                   Save New Payment to DB
                                   Return Payment Response
```

1. Client sends `POST /api/payments` with `X-API-KEY` and `Idempotency-Key` headers.
2. `PaymentServiceImpl` queries `paymentRepository.findByIdempotencyKey(idempotencyKey)`.
3. If existing payment is found, the system immediately returns the saved `PaymentResponse` (Idempotent response).
4. If key is new:
   - Validates merchant and API key status.
   - Validates amount (`amount > 0`) and currency (`INR`, `USD`, `EUR`).
   - Generates unique `paymentReference` (`pay_...`) and `orderId` (`ord_...`).
   - Saves payment record containing `idempotencyKey`.

---

## OpenAPI Swagger Documentation

Interactive OpenAPI 3 documentation is available at:
* **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
* **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

Swagger allows testing with both **Bearer JWT Token** (`bearerAuth`) and **API Key Headers** (`X-API-KEY`, `Idempotency-Key`).

---

## Complete API Reference

### 1. Authentication
* `POST /api/auth/login`: Merchant login & JWT token generation.

### 2. Merchant Module
* `POST /api/merchants`: Register a new merchant.
* `GET /api/merchants/{id}`: Get merchant details by ID.
* `GET /api/merchants/email/{email}`: Get merchant by email.
* `GET /api/merchants`: Get all merchants.
* `GET /api/merchants/status/active`: Get active merchants.
* `PUT /api/merchants/{id}`: Update merchant details.
* `PUT /api/merchants/{id}/activate`: Activate merchant.
* `PUT /api/merchants/{id}/deactivate`: Deactivate merchant.
* `DELETE /api/merchants/{id}`: Soft delete merchant.

### 3. API Key Module
* `POST /api/apikeys/merchant/{merchantId}`: Generate API Key (`TEST`/`LIVE`).
* `GET /api/apikeys/{id}`: Get API Key by ID.
* `GET /api/apikeys/merchant/{merchantId}`: List merchant's API keys.
* `PUT /api/apikeys/{id}/rotate`: Rotate API Key.
* `PUT /api/apikeys/{id}/activate`: Activate API key.
* `PUT /api/apikeys/{id}/revoke`: Revoke API key.
* `GET /api/apikeys/validate?secretKey=...`: Validate secret key.

### 4. Payment Module
* `POST /api/payments`: Create payment (`X-API-KEY`, `Idempotency-Key` headers required).
* `GET /api/payments/id/{id}`: Get payment by database ID.
* `GET /api/payments/reference/{paymentReference}`: Get payment by reference (`pay_...`).
* `GET /api/payments/order/{orderId}`: Get payment by order ID (`ord_...`).
* `GET /api/payments`: Get all payments.
* `GET /api/payments/merchant/{merchantId}`: Get merchant payments.
* `PUT /api/payments/reference/{paymentReference}/status?status=...`: Update payment status.
* `PUT /api/payments/reference/{paymentReference}/cancel`: Cancel payment.

### 5. Payment Transaction Module
* `POST /api/transactions`: Create transaction.
* `GET /api/transactions/{id}`: Get transaction by ID.
* `GET /api/transactions/reference/{transactionReference}`: Get by transaction reference.
* `GET /api/transactions/payment/{paymentId}`: List transactions for payment.
* `PUT /api/transactions/reference/{transactionReference}/status`: Update transaction status.

### 6. Refund Module
* `POST /api/refunds`: Create refund.
* `GET /api/refunds/{id}`: Get refund by ID.
* `GET /api/refunds/reference/{refundReference}`: Get refund by reference.
* `GET /api/refunds/payment/{paymentId}`: Get refunds for payment.
* `PUT /api/refunds/reference/{refundReference}/status`: Update refund status.

### 7. Webhook & Audit Log Modules
* `POST /api/webhooks`: Create webhook entry.
* `GET /api/webhooks/merchant/{merchantId}`: Get webhooks by merchant.
* `POST /api/auditlogs/merchant/{merchantId}/payment/{paymentId}`: Create audit log.
* `GET /api/auditlogs/merchant/{merchantId}`: Get audit logs by merchant.

---

## Setup & Run Instructions

### Prerequisites
- JDK 17 or higher
- Maven 3.8+ (or use included `mvnw`)
- MySQL Server 8.0+

### Database Configuration
1. Create MySQL Database:
```sql
CREATE DATABASE Payment_Gateway;
```
2. Configure credentials in `src/main/resources/application.properties` (or set environment variables):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/Payment_Gateway
spring.datasource.username=root
spring.datasource.password=YourPassword
```

### Build & Run
1. **Compile the project**:
```bash
./mvnw clean compile
```
2. **Run tests**:
```bash
./mvnw test
```
3. **Run the application**:
```bash
./mvnw spring-boot:run
```

---

## Postman Testing & Collection Guide

Follow this sequence to test end-to-end flows in Postman:

1. **Register Merchant**:
   - `POST http://localhost:8080/api/merchants`
   - Body: `{"businessName":"Acme Store","email":"acme@example.com","password":"Password123","phone":"1234567890"}`
2. **Login Merchant**:
   - `POST http://localhost:8080/api/auth/login`
   - Body: `{"email":"acme@example.com","password":"Password123"}`
   - *Copy JWT token from response*.
3. **Generate API Key**:
   - `POST http://localhost:8080/api/apikeys/merchant/1`
   - Header: `Authorization: Bearer <jwt_token>`
   - Body: `{"keyType":"LIVE"}`
   - *Copy secretKey from response*.
4. **Create Payment**:
   - `POST http://localhost:8080/api/payments`
   - Headers: 
     - `X-API-KEY: <secret_key>`
     - `Idempotency-Key: idemp-uuid-1001`
   - Body: `{"amount":500.00,"currency":"INR","customerName":"John Doe","customerEmail":"john@example.com","customerPhone":"9876543210","description":"Test Payment"}`
5. **Test Idempotency**:
   - Send exact same `POST /api/payments` request with same `Idempotency-Key: idemp-uuid-1001`.
   - Verify that the identical payment response is returned without creating a new record.

---

## Future Enhancements

- **Message Queues**: Integrate Apache Kafka / RabbitMQ for asynchronous webhook delivery and audit logging.
- **Caching**: Redis caching for API Key validation and merchant status lookup.
- **Gateway Integration**: Integrate live payment processors (Stripe, Razorpay, PayPal).
- **Containerization**: Docker and Docker Compose files for easy environment orchestration.
