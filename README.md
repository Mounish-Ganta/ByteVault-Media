# ByteVault Media
## Digital Asset Rights & Marketplace Delivery Engine

**Problem Statement:** PS008  
**Enterprise:** ByteVault Media Cloud Systems  
**Architecture:** Service-Oriented Architecture (SOA) & Spring Cloud Microservices

---

## 1. Project Overview

ByteVault Media is a digital marketplace designed to sell, manage, and instantly deliver downloadable digital assets such as software, e-books, photography packs, video templates, and music packs.

The platform uses independent Spring Boot microservices to manage authentication, product catalogues, orders, and secure digital delivery.

### Key Features

- **Digital Asset Marketplace:** Browse and purchase downloadable digital products.
- **JWT Authentication:** Secure authentication using JSON Web Tokens.
- **Role-Based Access Control:** Supports CUSTOMER, CREATOR, and ADMIN roles.
- **Service Discovery:** Netflix Eureka dynamically registers and discovers services.
- **API Gateway:** Centralized routing and authentication.
- **CRUD Operations:** Create, read, update, and delete digital products.
- **Load Balancing:** Supports multiple Product Service instances.
- **Secure Digital Delivery:** Generates time-limited signed download tokens.
- **License Management:** Generates digital license codes associated with orders.
- **Inter-Service Communication:** Uses Spring Cloud OpenFeign.

---

## 2. Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Architecture | SOA, Microservices |
| API Routing | Spring Cloud Gateway |
| Service Discovery | Netflix Eureka |
| Authentication | JWT, HMAC-SHA256 |
| Inter-Service Communication | Spring Cloud OpenFeign |
| Load Balancing | Spring Cloud LoadBalancer |
| Database | PostgreSQL |
| Database Management | pgAdmin |
| Frontend | HTML, CSS, JavaScript |
| Development Tools | Spring Tool Suite (STS), VS Code |
| Version Control | Git and GitHub |

---

## 3. System Architecture

The platform consists of five core backend microservices, an API Gateway, and a Eureka Server.

```mermaid
graph TD
    Client["Client Browser"]
    Gateway["API Gateway<br/>Port 8080"]
    Eureka["Eureka Server<br/>Port 8761"]

    User["User Service<br/>Port 8083"]
    Product["Product Service<br/>Ports 8081 and 8085"]
    Order["Order Service<br/>Port 8082"]
    Delivery["Delivery Engine<br/>Port 8084"]

    Client --> Gateway
    Gateway --> User
    Gateway --> Product
    Gateway --> Order
    Gateway --> Delivery

    Order --> Product
    Order --> Delivery

    User -.-> Eureka
    Product -.-> Eureka
    Order -.-> Eureka
    Delivery -.-> Eureka
    Gateway -.-> Eureka
```

### Microservice Responsibilities

| Service | Port | Responsibility |
|---|---:|---|
| Eureka Server | 8761 | Service registration and discovery |
| API Gateway | 8080 | Request routing and JWT validation |
| User Service | 8083 | Registration, login, and authentication |
| Product Service | 8081, 8085 | Digital asset catalogue and CRUD |
| Order Service | 8082 | Order processing and purchase management |
| Delivery Engine | 8084 | Digital delivery and license generation |

---

## 4. End-to-End Workflow

1. A customer opens the ByteVault marketplace.
2. The customer registers or logs in through the User Service.
3. The User Service generates a JWT authentication token.
4. The customer sends authenticated requests through the API Gateway.
5. The Gateway validates the JWT and routes requests to the appropriate microservice.
6. The Product Service provides the available digital assets.
7. The Order Service processes the purchase request.
8. The Order Service communicates with the Product Service using OpenFeign.
9. The Delivery Engine handles digital delivery and license generation.
10. The customer receives access to the purchased digital asset.

---

## 5. Security Implementation

### JWT Authentication

- Stateless authentication using JSON Web Tokens.
- HMAC-SHA256 signature verification.
- Configurable secret keys through environment variables.
- Token expiration validation.
- Authentication enforced through the API Gateway.

### Role-Based Access Control

The application supports three roles:

| Role | Access |
|---|---|
| CUSTOMER | Browse products and access customer operations |
| CREATOR | Manage digital assets |
| ADMIN | Administrative operations |

Unauthorized requests return appropriate HTTP status codes:

- `401 Unauthorized` – Missing or invalid authentication.
- `403 Forbidden` – Authenticated user lacks the required permission.

### Secure Delivery

The Delivery Engine supports signed download tokens with configurable expiration and license generation.

---

## 6. API Endpoints

| Service | HTTP Method | Endpoint | Purpose |
|---|---|---|---|
| User | POST | `/api/v1/auth/login` | User login |
| User | GET | `/api/v1/auth/me` | Current user details |
| Product | GET | `/api/v1/products` | Retrieve all products |
| Product | GET | `/api/v1/products/{id}` | Retrieve a product |
| Product | POST | `/api/v1/products` | Create a product |
| Product | PUT | `/api/v1/products/{id}` | Update a product |
| Product | DELETE | `/api/v1/products/{id}` | Delete a product |
| Order | POST | `/api/v1/orders/checkout` | Process checkout |
| Order | GET | `/api/v1/orders/my-orders` | Retrieve customer orders |
| Delivery | GET | `/api/v1/delivery/signed-url` | Generate signed download URL |
| Delivery | POST | `/api/v1/delivery/verify` | Verify delivery token |

*Note: Endpoint availability depends on the implemented controllers and service configuration.*

---

## 7. Project Directory Structure

```text
bytevault-marketplace/
│
├── index.html
├── README.md
├── linkedin_article.md
├── start-all.bat
├── start-all.sh
│
├── css/
│   └── styles.css
│
├── js/
│   └── app.js
│
└── backend/
    ├── eureka-server/
    ├── api-gateway/
    ├── user-service/
    ├── product-service/
    ├── order-service/
    └── delivery-service/
```

---

## 8. Installation and Execution

### Prerequisites

- Java JDK
- Maven
- Spring Tool Suite (STS) or another Java IDE
- PostgreSQL and pgAdmin, if using the configured database
- Git

### Execution Order

Start the services in the following order:

**1. Eureka Server**
```bash
cd backend/eureka-server
mvn spring-boot:run
```

Dashboard: http://localhost:8761

**2. API Gateway**
```bash
cd backend/api-gateway
mvn spring-boot:run
```

**3. User Service**
```bash
cd backend/user-service
mvn spring-boot:run
```

**4. Product Service**

First instance:
```bash
cd backend/product-service
mvn spring-boot:run
```

Second instance: run the same service with the configured second-instance profile on port 8085.

**5. Order Service**
```bash
cd backend/order-service
mvn spring-boot:run
```

**6. Delivery Service**
```bash
cd backend/delivery-service
mvn spring-boot:run
```

Ensure the required environment variables, database configuration, and application properties are set before starting the services.

### Frontend

Open `index.html` in a web browser to launch the marketplace interface.

---

## 9. Testing and Validation

The following areas can be tested during project demonstration:

1. User registration and login.
2. JWT token generation and validation.
3. Product listing and product details.
4. Product CRUD operations.
5. Role-based access restrictions.
6. Eureka service registration.
7. API Gateway routing.
8. Multiple Product Service instances.
9. Order creation and order retrieval.
10. Digital delivery and license generation.

---

## 10. SOA and Microservices Viva Questions

**Q1. Why is an API Gateway used?**

An API Gateway provides a single entry point for client requests. It handles routing, authentication, and other common operations.

**Q2. What is Netflix Eureka?**

Netflix Eureka is a service discovery tool that allows microservices to register themselves and discover other services dynamically.

**Q3. What is JWT?**

JSON Web Token is a compact token used to securely transfer authentication information between parties.

**Q4. What is OpenFeign?**

OpenFeign is a declarative REST client used for communication between microservices.

**Q5. What is load balancing?**

Load balancing distributes incoming requests across multiple service instances to improve availability and performance.

**Q6. What are CRUD operations?**

CRUD stands for Create, Read, Update, and Delete. These are the four basic operations used to manage application data.

**Q7. What is the difference between 401 and 403?**

- 401 means the user is not properly authenticated.
- 403 means the user is authenticated but does not have permission.

---

## 11. Review 2 Technical Rubrics

| S.No. | Rubric | Implementation Evidence |
|---|---|---|
| 1 | Microservice Implementation | Independent Spring Boot services with Eureka discovery |
| 2 | JWT Authentication | JWT-based authentication and Gateway validation |
| 3 | CRUD with Load Balancing | Product CRUD operations and multiple Product Service instances |

---

## 12. Future Enhancements

- Payment gateway integration.
- Cloud-based digital asset storage.
- Advanced download analytics.
- Email notifications for purchases.
- Improved license management.
- Automated microservice testing.
- CI/CD pipeline integration.

---

## 13. Contributors

**Project:** ByteVault Media – Digital Asset Rights & Marketplace Delivery Engine

**Problem Statement Code:** PS008

---

## License

This project was developed for academic purposes as part of the SOA and Microservices project work.