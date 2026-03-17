# Mini Marketplace

A full-stack e-commerce web application demonstrating professional software engineering practices with Spring Boot, implementing role-based access control, RESTful APIs, comprehensive testing, and production-ready deployment.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Docker](https://img.shields.io/badge/Docker-Ready-blue)
![Tests](https://img.shields.io/badge/Tests-32%20Unit%20%2B%203%20Integration-success)

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Database Schema](#database-schema)
- [API Endpoints](#api-endpoints)
- [Role-Based Access Control](#role-based-access-control)
- [Design Patterns](#design-patterns)
- [Setup Instructions](#setup-instructions)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [CI/CD Pipeline](#cicd-pipeline)
- [Deployment](#deployment)
- [Sample Accounts](#sample-accounts)

---

## 🎯 Project Overview

**Mini Marketplace** is a comprehensive e-commerce platform built with Spring Boot that demonstrates enterprise-level software development practices. The application features a clean layered architecture, role-based security, comprehensive testing strategy, Docker containerization, and automated CI/CD deployment.

### Key Objectives Met

✅ **Authentication & Authorization** - BCrypt password encryption with 3 roles (ADMIN, SELLER, BUYER)  
✅ **RESTful API Design** - Proper HTTP methods, status codes, and global exception handling  
✅ **Database Design** - PostgreSQL with 6 entities and proper relationships  
✅ **Comprehensive Testing** - 32 unit tests + 3 integration tests  
✅ **Dockerization** - Multi-stage Dockerfile and docker-compose configuration  
✅ **CI/CD Pipeline** - GitHub Actions workflow with automated testing and deployment  
✅ **Production Deployment** - Render-ready configuration

---

## ✨ Features

### Public Features
- 🏠 Home page with product showcase
- 🔍 Product catalog with search functionality
- 📖 Product detail pages
- 🔐 User registration and login

### Buyer Features
- 🛒 Browse and search products
- 📦 Place orders with multiple items
- 📋 View order history
- ❌ Cancel pending orders
- 👤 Profile management

### Seller Features
- ➕ Create and manage products
- 📝 Update product details and stock
- 🗑️ Delete own products
- 📊 View orders containing their products
- 🔄 Track product sales

### Admin Features
- 👥 Manage users (enable/disable accounts)
- 🔑 Change user roles
- 📦 View all orders
- 🛍️ Moderate products
- 📈 Dashboard with system overview

---

## 🛠️ Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.2.3** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database access layer
- **Hibernate** - ORM implementation
- **PostgreSQL** - Relational database
- **Lombok** - Boilerplate code reduction

### Frontend
- **Thymeleaf** - Server-side template engine
- **Bootstrap 5** - UI framework
- **HTML5/CSS3** - Markup and styling

### Testing
- **JUnit 5** - Unit testing framework
- **Mockito** - Mocking framework
- **MockMvc** - Integration testing
- **AssertJ** - Fluent assertions
- **H2 Database** - In-memory database for tests

### DevOps
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **GitHub Actions** - CI/CD pipeline
- **Render** - Cloud platform deployment
- **Maven** - Build and dependency management

---

## 🏗️ Architecture

### Layered Architecture

```
┌─────────────────────────────────────┐
│     Presentation Layer              │
│  (Controllers - REST + Web)         │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│     Service Layer                   │
│  (Business Logic + DTOs)            │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│     Data Access Layer               │
│  (Repositories + Entities)          │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│     Database Layer                  │
│  (PostgreSQL)                       │
└─────────────────────────────────────┘
```

### Package Structure

```
com.minimarketplace
├── config/                  # Configuration classes
│   ├── SecurityConfig      # Spring Security setup
│   └── DataSeeder          # Initial data loader
├── controller/
│   ├── api/                # REST API controllers
│   │   ├── AuthController
│   │   ├── ProductController
│   │   ├── OrderController
│   │   └── AdminController
│   └── web/                # Thymeleaf web controllers
│       ├── HomeController
│       └── AuthWebController
├── dto/
│   ├── request/            # Request DTOs with validation
│   └── response/           # Response DTOs
├── entity/                 # JPA entities
│   ├── User
│   ├── Role
│   ├── Product
│   ├── Category
│   ├── CustomerOrder
│   └── OrderItem
├── enums/                  # Enumerations
│   ├── RoleName
│   └── OrderStatus
├── exception/              # Custom exceptions + global handler
│   ├── ResourceNotFoundException
│   ├── DuplicateResourceException
│   ├── UnauthorizedOperationException
│   └── GlobalExceptionHandler
├── mapper/                 # Entity-DTO mappers
│   ├── UserMapper
│   ├── ProductMapper
│   ├── OrderMapper
│   └── MapperFactory       # Factory pattern
├── repository/             # Spring Data JPA repositories
├── security/               # Security components
│   ├── CustomUserDetails
│   └── CustomUserDetailsService
├── service/                # Service interfaces
│   └── impl/               # Service implementations
└── strategy/               # Strategy pattern for order status
    ├── OrderStatusStrategy
    ├── PendingOrderStrategy
    ├── ConfirmedOrderStrategy
    └── CancelledOrderStrategy
```

---

## 📊 Database Schema

### ER Diagram

```mermaid
erDiagram
    User ||--o{ Product : "sells"
    User ||--o{ CustomerOrder : "places"
    User }o--o{ Role : "has"
    Product }o--|| Category : "belongs to"
    Product ||--o{ OrderItem : "included in"
    CustomerOrder ||--|{ OrderItem : "contains"

    User {
        bigint id PK
        varchar fullName
        varchar email UK
        varchar password
        boolean enabled
        timestamp createdAt
        timestamp updatedAt
    }

    Role {
        bigint id PK
        varchar name UK
    }

    Product {
        bigint id PK
        varchar name
        text description
        decimal price
        int stockQuantity
        boolean active
        bigint seller_id FK
        bigint category_id FK
        timestamp createdAt
        timestamp updatedAt
    }

    Category {
        bigint id PK
        varchar name UK
        text description
    }

    CustomerOrder {
        bigint id PK
        bigint buyer_id FK
        timestamp orderDate
        varchar status
        decimal totalAmount
    }

    OrderItem {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        int quantity
        decimal unitPrice
        decimal subtotal
    }
```

### Relationships

- **User ↔ Role**: Many-to-Many (user_roles join table)
- **User → Product**: One-to-Many (seller owns products)
- **User → CustomerOrder**: One-to-Many (buyer places orders)
- **Product → Category**: Many-to-One
- **CustomerOrder → OrderItem**: One-to-Many
- **Product → OrderItem**: One-to-Many

---

## 🔌 API Endpoints

### Authentication Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/auth/register` | Register new user | Public |
| POST | `/api/v1/auth/login` | Authenticate user | Public |
| POST | `/api/v1/auth/logout` | Logout user | Authenticated |

### Product Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/v1/products` | Get all active products | Public |
| GET | `/api/v1/products/{id}` | Get product by ID | Public |
| GET | `/api/v1/products?search={keyword}` | Search products | Public |
| GET | `/api/v1/products/seller/{sellerId}` | Get seller's products | Public |
| POST | `/api/v1/products` | Create new product | SELLER |
| PUT | `/api/v1/products/{id}` | Update product | SELLER (own) |
| DELETE | `/api/v1/products/{id}` | Delete product | SELLER (own) |

### Order Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/v1/orders` | Place order | BUYER |
| GET | `/api/v1/orders` | Get user's orders | BUYER/SELLER |
| GET | `/api/v1/orders/{id}` | Get order by ID | BUYER (own) / SELLER (if product included) |
| POST | `/api/v1/orders/{id}/cancel` | Cancel order | BUYER (own) |
| PATCH | `/api/v1/orders/{id}/status` | Update order status | ADMIN |

### Admin Endpoints

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/v1/admin/users` | Get all users | ADMIN |
| PATCH | `/api/v1/admin/users/{id}/status` | Enable/disable user | ADMIN |
| PATCH | `/api/v1/admin/users/{id}/roles` | Update user role | ADMIN |
| DELETE | `/api/v1/admin/users/{id}` | Delete user | ADMIN |
| GET | `/api/v1/admin/products` | Get all products | ADMIN |
| DELETE | `/api/v1/admin/products/{id}` | Deactivate product | ADMIN |
| GET | `/api/v1/admin/orders` | Get all orders | ADMIN |

### HTTP Status Codes

- **200 OK** - Successful GET/PUT/PATCH
- **201 Created** - Successful POST creation
- **204 No Content** - Successful DELETE
- **400 Bad Request** - Validation errors
- **401 Unauthorized** - Authentication required
- **403 Forbidden** - Insufficient permissions
- **404 Not Found** - Resource not found
- **409 Conflict** - Duplicate resource
- **500 Internal Server Error** - Unexpected error

---

## 🔐 Role-Based Access Control

### Permission Matrix

| Feature | ADMIN | SELLER | BUYER | Public |
|---------|-------|--------|-------|--------|
| **Products** |
| View products | ✅ | ✅ | ✅ | ✅ |
| Create products | ❌ | ✅ | ❌ | ❌ |
| Update own products | ❌ | ✅ | ❌ | ❌ |
| Delete own products | ❌ | ✅ | ❌ | ❌ |
| Deactivate any product | ✅ | ❌ | ❌ | ❌ |
| **Orders** |
| Place orders | ❌ | ❌ | ✅ | ❌ |
| View own orders | ❌ | ❌ | ✅ | ❌ |
| View orders with own products | ❌ | ✅ | ❌ | ❌ |
| Cancel own orders | ❌ | ❌ | ✅ | ❌ |
| View all orders | ✅ | ❌ | ❌ | ❌ |
| Update order status | ✅ | ❌ | ❌ | ❌ |
| **Users** |
| Register | ❌ | ❌ | ❌ | ✅ |
| View all users | ✅ | ❌ | ❌ | ❌ |
| Enable/disable users | ✅ | ❌ | ❌ | ❌ |
| Change user roles | ✅ | ❌ | ❌ | ❌ |
| Delete users | ✅ | ❌ | ❌ | ❌ |

---

## 🎨 Design Patterns Implemented

### 1. **Repository Pattern**
- Spring Data JPA repositories abstract database operations
- Provides clean separation between data access and business logic

### 2. **DTO Pattern**
- Request/Response DTOs separate API contracts from domain models
- Prevents exposing internal entity structure

### 3. **Factory Pattern**
- `MapperFactory` provides centralized access to mapper instances
- Simplifies mapper dependency management

### 4. **Strategy Pattern**
- `OrderStatusStrategy` implementations for different order states
- Enables flexible order status transition logic

### 5. **Facade Pattern**
- Service layer acts as a facade to complex subsystem operations
- Simplifies controller interactions

### 6. **Builder Pattern**
- Lombok's `@Builder` for complex object construction
- Used in DTOs and entities for readability

### 7. **Singleton Pattern**
- Spring-managed beans are singletons by default
- All services, repositories, and controllers

---

## 🚀 Setup Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker & Docker Compose (optional but recommended)
- PostgreSQL 16 (if not using Docker)
- Git
- IntelliJ IDEA (recommended) or any Java IDE

### Clone Repository

```bash
git clone https://github.com/yourusername/mini-marketplace.git
cd mini-marketplace
```

### Configuration

1. **Copy environment file:**
   ```bash
   cp .env.example .env
   ```

2. **Update `.env` with your configuration:**
   ```properties
   DB_HOST=localhost
   DB_PORT=5432
   DB_NAME=minimarketplace
   DB_USERNAME=postgres
   DB_PASSWORD=your_password
   PORT=8080
   ```

---

## 🏃 Running the Application

### Option 1: Using Docker (Recommended)

```bash
# Build and start all services
docker compose up -d --build

# Confirm services are healthy
docker compose ps

# Open in browser manually
http://localhost:8080
```

### Option 2: Using Maven

```bash
# Install PostgreSQL and create database
createdb minimarketplace

# Run application
mvn spring-boot:run

# Or build JAR and run
mvn clean package -DskipTests
java -jar target/mini-marketplace-1.0.0.jar
```

### Option 3: Using IntelliJ IDEA

1. Import project as Maven project
2. Configure PostgreSQL database
3. Run `MiniMarketplaceApplication.java`

---

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

### Run Unit Tests Only

```bash
mvn test -Dtest="*Test"
```

### Run Integration Tests Only

```bash
mvn test -Dtest="*IntegrationTest"
```

### Test Coverage

- **32 Unit Tests** covering service layer business logic
  - ProductServiceTest: 11 tests
  - OrderServiceTest: 7 tests
  - UserServiceTest: 9 tests
  - AdminServiceTest: 5 tests

- **3 Integration Tests** covering controller layer
  - AuthControllerIntegrationTest: 3 tests
  - ProductControllerIntegrationTest: 3 tests
  - OrderControllerIntegrationTest: 2 tests

### Generate Test Report

```bash
mvn surefire-report:report
# Report available at target/site/surefire-report.html
```

---

## 🔄 CI/CD Pipeline

### GitHub Actions Workflow

The project includes a comprehensive CI/CD pipeline (`.github/workflows/ci-cd.yml`):

#### **Build & Test Job**
- Checkout code
- Set up JDK 17
- Cache Maven dependencies
- Build with Maven
- Run unit tests
- Run integration tests
- Generate test reports
- Upload test results

#### **Docker Build Job**
- Build Docker image
- Test Docker image
- Push to registry (optional)

#### **Deploy Job**
- Auto-deploy to Render from main branch

### Branch Strategy

```
main           ← Production branch (protected)
  ↑
develop        ← Integration branch
  ↑
feature/*      ← Feature branches
bugfix/*       ← Bug fix branches
```

### Branch Protection Rules

- No direct push to `main`
- Pull Request required with at least 1 approval
- All status checks must pass
- Up-to-date with base branch

---

## 🌐 Deployment

### Render Deployment

1. **Create Render Account**: Sign up at [render.com](https://render.com)

2. **Create PostgreSQL Database**:
   - New → PostgreSQL
   - Note database credentials

3. **Create Web Service**:
   - New → Web Service
   - Connect GitHub repository
   - Configure settings:
     ```
     Name: mini-marketplace
     Branch: main
     Build Command: mvn clean install -DskipTests
     Start Command: java -jar target/mini-marketplace-1.0.0.jar
     ```

4. **Set Environment Variables**:
   ```
   DB_HOST=<render-postgres-hostname>
   DB_PORT=5432
   DB_NAME=<database-name>
   DB_USERNAME=<database-username>
   DB_PASSWORD=<database-password>
   PORT=8080
   ```

5. **Enable Auto-Deploy**: Enable automatic deployment from `main` branch

### Health Check Endpoint

```
GET /actuator/health
```

---

## 👤 Sample Accounts

The application seeds the following accounts on first startup:

### Admin Account
- **Email**: `admin@minimarketplace.com`
- **Password**: `admin123`
- **Role**: ADMIN

### Seller Account
- **Email**: `seller@minimarketplace.com`
- **Password**: `seller123`
- **Role**: SELLER

### Buyer Account
- **Email**: `buyer@minimarketplace.com`
- **Password**: `buyer123`
- **Role**: BUYER

---

## 📸 Screenshots

*Add screenshots of your application here*

- [ ] Home page
- [ ] Product listing
- [ ] Product details
- [ ] Login page
- [ ] Registration page
- [ ] Buyer dashboard
- [ ] Seller dashboard
- [ ] Admin dashboard
- [ ] Order history
- [ ] Product management

---

## 🎯 Demo Checklist

- [ ] User registration (BUYER and SELLER)
- [ ] User login with role-based redirect
- [ ] Browse products as guest
- [ ] Search products
- [ ] View product details
- [ ] Place order as BUYER
- [ ] View order history as BUYER
- [ ] Cancel order as BUYER
- [ ] Create product as SELLER
- [ ] Update product as SELLER
- [ ] Delete product as SELLER
- [ ] View orders containing seller's products
- [ ] Admin view all users
- [ ] Admin disable/enable user
- [ ] Admin change user role
- [ ] Admin view all orders
- [ ] Admin deactivate product

---

## 📚 Additional Documentation

### API Documentation
- Postman collection available in `/docs/postman`
- Swagger UI (optional): `http://localhost:8080/swagger-ui.html`

### Database Migrations
- Hibernate auto-generates schema from entities
- Initial data seeded via `DataSeeder`

### Logging
- Application logs available in console
- Log level configurable in `application.yml`

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👨‍💻 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- Email: your.email@example.com

---

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- Thymeleaf team for template engine
- PostgreSQL community
- Bootstrap team for UI components

---

## 📞 Support

For issues and questions:
- Open an issue on GitHub
- Email: your.email@example.com

---

**Built with ❤️ using Spring Boot**
