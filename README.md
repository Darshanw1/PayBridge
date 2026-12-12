# PayBridge – Unified Payment Gateway Integration & Orchestration Platform

PayBridge is a Java Spring Boot-based payment gateway integration platform designed to simplify payment processing through a unified backend architecture.

It integrates Razorpay Test Mode and provides REST APIs for payment creation, payment status tracking, transaction history, payment verification, and webhook event processing.

## Features

- **Payment Creation:** Create payment requests through REST APIs.
- **Gateway Integration:** Integrate Razorpay using its Orders API.
- **Payment Tracking:** Retrieve payment details using merchant order ID.
- **Transaction History:** Fetch all recorded payments.
- **Payment Verification:** Verify Razorpay checkout signatures.
- **Webhook Integration:** Process payment captured and payment failed events.
- **Webhook Security:** Validate webhook signatures using HMAC-SHA256.
- **Duplicate Event Protection:** Store unique webhook event IDs to prevent repeated processing.
- **Database Persistence:** Store payment and webhook event records using MySQL.
- **Layered Architecture:** Separate controllers, services, repositories, entities, and gateway integration.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 24 | Backend development |
| Spring Boot | Application framework |
| Spring Web | REST APIs |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL | Database |
| Maven | Build management |
| Razorpay Test Mode | Payment gateway integration |
| Lombok | Boilerplate reduction |
| Postman | API testing |

## Architecture

```text
Client / Postman
       |
       v
PaymentController
       |
       v
PaymentService
       |
       +------> PaymentGateway
       |              |
       |              v
       |          Razorpay API
       |
       v
PaymentRepository
       |
       v
     MySQL

Razorpay Webhook
       |
       v
WebhookController
       |
       v
Signature Verification
       |
       v
PaymentService
       |
       +------> WebhookEventRepository
       |
       +------> PaymentRepository
```

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments` | Create payment |
| GET | `/api/payments` | Get all payments |
| GET | `/api/payments/{merchantOrderId}` | Get payment by merchant order ID |
| POST | `/api/payments/verify` | Verify payment signature |
| POST | `/api/webhooks/razorpay` | Process Razorpay webhook |

## Project Structure

```text
com.paybridge
|
+-- controller
|   +-- PaymentController
|   +-- WebhookController
|
+-- service
|   +-- PaymentService
|
+-- gateway
|   +-- PaymentGateway
|   +-- RazorpayGateway
|
+-- entity
|   +-- Payment
|   +-- WebhookEvent
|
+-- repository
|   +-- PaymentRepository
|   +-- WebhookEventRepository
|
+-- dto
|   +-- CreatePaymentRequest
|   +-- PaymentResponse
|   +-- VerifyPaymentRequest
```

## Setup Instructions

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Configure MySQL and create the database `paybridge_db`.
4. Configure the required environment variables.
5. Run the application using Maven Wrapper.

### Environment Variables

Configure these variables in your IDE run configuration:

```text
DB_PASSWORD=your_mysql_password
RAZORPAY_KEY_ID=your_razorpay_test_key_id
RAZORPAY_KEY_SECRET=your_razorpay_test_key_secret
RAZORPAY_WEBHOOK_SECRET=your_webhook_secret
```

Never commit actual credentials or secrets to GitHub.

## Running the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs on:

`http://localhost:8080`

## Testing

Use Postman to test the REST APIs.

For webhook testing, configure a Razorpay webhook endpoint and use a public HTTPS tunnel such as ngrok for local development.

## Important Security Note

This project currently uses Razorpay Test Mode.

Checkout signature verification and webhook signature verification are separate security checks. A valid checkout signature alone does not confirm that a payment has been captured. Production payment confirmation must verify the actual gateway payment status or rely on a verified capture event.

## Future Enhancements

- Multiple payment gateway integrations.
- Improved payment reconciliation.
- Retry mechanisms for failed transactions.
- Role-based authentication and authorization.
- Payment analytics dashboard.
- Automated integration testing.

## Author

**Darshan Wadhe**

Java | Spring Boot | Backend Development
