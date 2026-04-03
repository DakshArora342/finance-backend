# Finance Data Processing API

This is a Spring Boot REST API built for the Zorvyn FinTech Backend Developer Intern assignment. It provides core ledger functionality, role-based access control (RBAC), and aggregated dashboard metrics.

## Design Philosophy
My primary focus for this assignment was **data integrity** and **defensive programming** rather than just building a basic CRUD wrapper. For example:
* Pagination is strictly capped at the service layer to prevent OOM (Out of Memory) attacks.
* Double-negative transaction bugs (e.g., an "Expense" of -500 artificially inflating the balance) are caught and rejected at the service boundary.
* Complex filtering relies on Spring Data JPA Specifications (Criteria API) rather than brittle `if/else` native query chains.

## Tech Stack
* **Java 17** & **Spring Boot 3.2**
* **Spring Security** (Stateless JWT Authentication)
* **H2 Database** (In-memory, chosen specifically for frictionless reviewer evaluation)
* **Lombok** & **SpringDoc OpenAPI** (Swagger)

## Key Features

### Core Functionality
- **User Management**: Create, update, and manage users with role-based permissions
- **Financial Records**: Complete CRUD operations for transactions (income/expense)
- **Dashboard Analytics**: Comprehensive summary with totals, trends, and insights
- **Access Control**: Role-based authorization with Spring Security
- **JWT Authentication**: Secure token-based authentication
- **Soft Delete**: Financial records support soft deletion for data integrity
- **Filtering & Pagination**: Advanced querying capabilities
- **Validation**: Comprehensive input validation and error handling

### Technical Features
- RESTful API design
- OpenAPI/Swagger documentation
- H2 in-memory database (easily switchable to PostgreSQL/MySQL)
- Exception handling with meaningful error responses
- DTO pattern for data transfer
- Repository pattern for data access
- Service layer for business logic
- Lombok for reducing boilerplate
- BCrypt password encryption

## Architecture & Design

### Project Structure
```
finance-backend/
├── src/main/java/com/zorvyn/finance/
│   ├── config/              # Configuration classes
│   │   ├── DataInitializer.java
│   │   ├── OpenApiConfig.java
│   │   └── SecurityConfig.java
│   ├── controller/          # REST API controllers
│   │   ├── AuthenticationController.java
│   │   ├── DashboardController.java
│   │   ├── FinancialRecordController.java
│   │   └── UserController.java
│   ├── dto/                 # Data Transfer Objects
│   │   ├── AuthenticationRequest.java
│   │   ├── AuthenticationResponse.java
│   │   ├── DashboardSummaryDTO.java
│   │   ├── FinancialRecordCreateRequest.java
│   │   ├── FinancialRecordDTO.java
│   │   ├── FinancialRecordUpdateRequest.java
│   │   ├── PagedResponse.java
│   │   ├── UserCreateRequest.java
│   │   ├── UserDTO.java
│   │   └── UserUpdateRequest.java
│   ├── entity/              # JPA entities
│   │   ├── FinancialRecord.java
│   │   └── User.java
│   ├── enums/               # Enumeration types
│   │   ├── Category.java
│   │   ├── Role.java
│   │   ├── TransactionType.java
│   │   └── UserStatus.java
│   ├── exception/           # Exception handling
│   │   ├── BadRequestException.java
│   │   ├── ErrorResponse.java
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   └── UnauthorizedException.java
│   ├── repository/          # Data access layer
│   │   ├── FinancialRecordRepository.java
│   │   └── UserRepository.java
│   ├── security/            # Security components
│   │   └── JwtAuthenticationFilter.java
│   ├── service/             # Business logic layer
│   │   ├── AuthenticationService.java
│   │   ├── FinancialRecordService.java
│   │   └── UserService.java
│   ├── util/                # Utility classes
│   │   └── JwtUtil.java
│   └── FinanceBackendApplication.java
└── src/main/resources/
    └── application.properties
```

### Design Patterns Used
- **Repository Pattern**: Abstraction of data access
- **Service Layer Pattern**: Business logic separation
- **DTO Pattern**: Data encapsulation and validation
- **Factory Pattern**: Entity to DTO conversions
- **Filter Pattern**: JWT authentication filter
- **Builder Pattern**: Clean object construction with Lombok

## Role-Based Access Control

### User Roles

| Role | Permissions |
|------|------------|
| **VIEWER** | View dashboard data, view financial records |
| **ANALYST** | All VIEWER permissions + access detailed insights |
| **ADMIN** | All ANALYST permissions + create/update/delete records and users |

### Access Control Implementation

The application enforces role-based access at multiple levels:

1. **Method Security**: Using `@PreAuthorize` annotations
2. **JWT Authentication**: Token-based stateless authentication
3. **Spring Security**: Framework-level security configuration
4. **Custom Guards**: Business logic validation in services

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Installation & Running

1. **Clone the repository**
```bash
git clone <repository-url>
cd finance-backend
```

2. **Build the project**
```bash
mvn clean install
```

3. **Run the application**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Test Credentials

The application comes with pre-seeded test users:

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@finance.com | admin123 |
| Analyst | analyst@finance.com | analyst123 |
| Viewer | viewer@finance.com | viewer123 |

## API Documentation

### Interactive Documentation
Access Swagger UI at: `http://localhost:8080/swagger-ui.html`

### Authentication

#### POST /api/auth/login
Authenticate and receive JWT token

**Request:**
```json
{
  "email": "admin@finance.com",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "user": {
    "id": 1,
    "email": "admin@finance.com",
    "fullName": "Admin User",
    "role": "ADMIN",
    "status": "ACTIVE"
  }
}
```

### User Management

#### POST /api/users (Admin only)
Create a new user

**Request:**
```json
{
  "email": "newuser@finance.com",
  "password": "password123",
  "fullName": "New User",
  "role": "ANALYST"
}
```

#### GET /api/users (Admin only)
Get all users

#### GET /api/users/{id}
Get user by ID

#### PATCH /api/users/{id} (Admin only)
Update user information

**Request:**
```json
{
  "fullName": "Updated Name",
  "role": "ADMIN",
  "status": "ACTIVE"
}
```

#### DELETE /api/users/{id} (Admin only)
Delete user

### Financial Records

#### POST /api/records (Admin only)
Create a financial record

**Request:**
```json
{
  "amount": 1500.00,
  "type": "INCOME",
  "category": "SALARY",
  "date": "2024-01-15",
  "description": "Monthly salary",
  "notes": "January payment"
}
```

#### GET /api/records
Get all records with pagination

**Parameters:**
- `page` (default: 0)
- `size` (default: 10)

#### GET /api/records/{id}
Get record by ID

#### GET /api/records/filter
Filter records with parameters

**Parameters:**
- `type`: INCOME or EXPENSE
- `category`: Category enum value
- `startDate`: Start date (YYYY-MM-DD)
- `endDate`: End date (YYYY-MM-DD)
- `page`: Page number
- `size`: Page size

#### PATCH /api/records/{id} (Admin only)
Update financial record

#### DELETE /api/records/{id} (Admin only)
Soft delete financial record

### Dashboard

#### GET /api/dashboard/summary
Get comprehensive dashboard summary

**Response:**
```json
{
  "totalIncome": 7000.00,
  "totalExpenses": 2600.00,
  "netBalance": 4400.00,
  "categoryWiseTotals": {
    "SALARY": 5000.00,
    "FREELANCE": 1500.00,
    "RENT": 1200.00
  },
  "recentActivity": [...],
  "monthlyTrends": {...},
  "totalTransactions": 10
}
```

## Security Features

### JWT Authentication
- Token-based stateless authentication
- 24-hour token expiration (configurable)
- Secure token generation with HS256 algorithm
- BCrypt password hashing

### Input Validation
- Bean Validation annotations (@NotNull, @Email, @Size, etc.)
- Custom validation logic in services
- Comprehensive error messages

### Error Handling
- Global exception handler
- Meaningful HTTP status codes
- Structured error responses
- Validation error details

## Database Schema

### Users Table
- id (Primary Key)
- email (Unique)
- password (Encrypted)
- full_name
- role (VIEWER/ANALYST/ADMIN)
- status (ACTIVE/INACTIVE/SUSPENDED)
- created_at
- updated_at

### Financial Records Table
- id (Primary Key)
- amount
- type (INCOME/EXPENSE)
- category
- date
- description
- notes
- created_by_user_id (Foreign Key)
- created_at
- updated_at
- deleted (Soft delete flag)

## Design Decisions & Assumptions

### 1. Database Choice
- **H2 In-Memory Database** for simplicity and ease of testing
- Can be easily switched to PostgreSQL/MySQL by changing application.properties
- Schema auto-created on startup (ddl-auto=create-drop)

### 2. Authentication Strategy
- JWT tokens for stateless authentication
- Tokens expire after 24 hours (configurable)
- No refresh token implementation (can be added)

### 3. Soft Delete
- Financial records use soft delete to maintain data integrity
- Deleted records excluded from all queries
- Can be permanently deleted by admin if needed

### 4. Role-Based Access
- Three-tier role system (Viewer → Analyst → Admin)
- Admin has full privileges
- Analyst can view and analyze
- Viewer has read-only access to dashboard

### 5. Pagination
- Default page size: 10 records
- Configurable via query parameters
- Improves performance for large datasets

### 6. Validation Strategy
- Request DTOs have validation annotations
- Service layer performs business logic validation
- Global exception handler provides consistent error responses

### 7. Date Handling
- LocalDate for transaction dates
- LocalDateTime for audit timestamps
- ISO format for API responses

## Testing the Application

### Using Swagger UI
1. Open `http://localhost:8080/swagger-ui.html`
2. Click "Authorize" button
3. Login with test credentials to get JWT token
4. Enter token in format: `Bearer <your-token>`
5. Try different endpoints based on role

### Using cURL

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@finance.com","password":"admin123"}'
```

**Get Dashboard Summary:**
```bash
curl -X GET http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Bearer <your-token>"
```

**Create Financial Record:**
```bash
curl -X POST http://localhost:8080/api/records \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 2000.00,
    "type": "INCOME",
    "category": "SALARY",
    "date": "2024-01-20",
    "description": "Bonus payment"
  }'
```

## Sample Data

The application initializes with:
- 3 users (Admin, Analyst, Viewer)
- 10 financial records (mix of income and expenses)
- Categories: Salary, Rent, Groceries, Entertainment, etc.

This allows immediate testing without manual data entry.

## Configuration

Key configurations in `application.properties`:

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:h2:mem:financedb

# JWT
jwt.secret=<your-secret-key>
jwt.expiration=86400000  # 24 hours

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

## Deployment Considerations

For production deployment:

1. **Switch to PostgreSQL/MySQL**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/financedb
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

2. **Environment Variables**
```properties
jwt.secret=${JWT_SECRET}
spring.datasource.password=${DB_PASSWORD}
```

3. **HTTPS/SSL** for secure communication

4. **Rate Limiting** for API protection

5. **Logging & Monitoring** with ELK stack or similar

## API Response Codes

| Code | Description |
|------|------------|
| 200 | Success |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request (validation errors) |
| 401 | Unauthorized (invalid credentials) |
| 403 | Forbidden (insufficient permissions) |
| 404 | Not Found |
| 500 | Internal Server Error |

## Evaluation Points Addressed

### 1. Backend Design
- Clean layered architecture (Controller → Service → Repository)
- Clear separation of concerns
- Proper package organization

### 2. Logical Thinking 
- Role-based access control implementation
- Soft delete for data integrity
- Comprehensive dashboard analytics

### 3. Functionality 
- All required features implemented
- Additional features (pagination, filtering, soft delete)
- Complete CRUD operations

### 4. Code Quality 
- Readable and maintainable code
- Consistent naming conventions
- Proper use of design patterns
- Lombok for clean code

### 5. Database & Data Modeling 
- Proper entity relationships
- Audit timestamps
- Appropriate data types
- JPA best practices

### 6. Validation & Reliability 
- Comprehensive input validation
- Global exception handling
- Meaningful error responses
- Security best practices

### 7. Documentation 
- Comprehensive README
- OpenAPI/Swagger documentation
- Clear API examples
- Setup instructions

### 8. Additional Thoughtfulness 
- JWT authentication
- Pagination support
- Soft delete functionality
- API documentation
- Sample data initialization
- Role-based authorization

## Technology Stack

- **Framework**: Spring Boot 3.2.4
- **Language**: Java 17
- **Security**: Spring Security + JWT
- **Database**: H2 (in-memory)
- **ORM**: Spring Data JPA / Hibernate
- **Validation**: Jakarta Validation
- **Documentation**: SpringDoc OpenAPI 3
- **Build Tool**: Maven
- **Password Encryption**: BCrypt
- **Utilities**: Lombok

## Author

**Daksh Arora**
- Email: aroratheaksh@gmail.com
- Assignment: Backend Developer Intern - Zorvyn

## License

This project is created for internship assignment evaluation purposes.

---

**Note**: This is a demonstration project built for assessment. For production use, additional features like refresh tokens, rate limiting, comprehensive testing, and external database configuration would be recommended.
