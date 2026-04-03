# Assignment Submission - Finance Data Processing Backend

**Candidate**: Daksh Arora  
**Email**: aroratheaksh@gmail.com  
**Position**: Backend Developer Intern  
**Assignment**: Finance Data Processing and Access Control Backend

---

## Assignment Requirements Fulfillment

This document explains how each requirement from the assignment has been implemented.

### 1. User and Role Management

**Requirement**: Provide a way to manage users and their access levels within the system.

**Implementation**:
- Created `User` entity with fields: id, email, password, fullName, role, status, timestamps
- Implemented three roles: `VIEWER`, `ANALYST`, `ADMIN` (as suggested in requirements)
- User CRUD operations in `UserService` and `UserController`
- Role-based authorization using `@PreAuthorize` annotations
- User status management (ACTIVE, INACTIVE, SUSPENDED)
- Only ADMIN role can create, update, and delete users

**Files**:
- `/entity/User.java` - User entity
- `/enums/Role.java` - Role definitions
- `/enums/UserStatus.java` - Status types
- `/service/UserService.java` - Business logic
- `/controller/UserController.java` - REST endpoints

---

### 2. Financial Records Management

**Requirement**: Create backend support for financial data with CRUD operations and filtering.

**Implementation**:
- Created `FinancialRecord` entity with fields: amount, type, category, date, description, notes
- Full CRUD operations implemented
- Filtering by:
  - Transaction type (INCOME/EXPENSE)
  - Category (SALARY, RENT, GROCERIES, etc.)
  - Date range (startDate to endDate)
- Soft delete functionality to maintain data integrity
- Pagination support for large datasets
- Only ADMIN can create, update, delete records
- All roles can view records (with different access levels)

**Files**:
- `/entity/FinancialRecord.java` - Record entity
- `/enums/TransactionType.java` - INCOME/EXPENSE
- `/enums/Category.java` - Transaction categories
- `/service/FinancialRecordService.java` - Business logic
- `/controller/FinancialRecordController.java` - REST endpoints
- `/repository/FinancialRecordRepository.java` - Custom queries

---

### 3. Dashboard Summary APIs

**Requirement**: Provide APIs for summary level data including totals, trends, and analytics.

**Implementation**:
- `GET /api/dashboard/summary` endpoint
- Returns comprehensive dashboard data:
  - **Total Income**: Sum of all income transactions
  - **Total Expenses**: Sum of all expense transactions
  - **Net Balance**: Income - Expenses
  - **Category-wise Totals**: Breakdown by category
  - **Recent Activity**: Last 10 transactions
  - **Monthly Trends**: Month-wise income aggregation
  - **Total Transactions**: Count of all records

**Backend Logic**:
- Custom repository queries for aggregations
- Efficient database queries using JPA Query methods
- Service layer processes and structures the data
- All authenticated users can access dashboard

**Files**:
- `/controller/DashboardController.java` - Dashboard endpoint
- `/dto/DashboardSummaryDTO.java` - Response structure
- `/service/FinancialRecordService.java` - getDashboardSummary() method

---

### 4. Access Control Logic

**Requirement**: Implement backend level access control for different roles.

**Implementation**:

#### Role Permissions Matrix

| Action | VIEWER | ANALYST | ADMIN |
|--------|--------|---------|-------|
| View Dashboard | ✅ | ✅ | ✅ |
| View Records | ✅ | ✅ | ✅ |
| Filter Records | ✅ | ✅ | ✅ |
| Create Records | ❌ | ❌ | ✅ |
| Update Records | ❌ | ❌ | ✅ |
| Delete Records | ❌ | ❌ | ✅ |
| View Users | ❌ | ❌ | ✅ |
| Manage Users | ❌ | ❌ | ✅ |

#### Implementation Details:
1. **Spring Security Integration**: Role-based authorization
2. **@PreAuthorize Annotations**: Method-level security
3. **JWT Authentication**: Stateless token-based auth
4. **Custom Guards**: Business logic validation

**Example**:
```java
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<FinancialRecordDTO> createRecord(...)

@PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
public ResponseEntity<DashboardSummaryDTO> getDashboardSummary()
```

**Files**:
- `/config/SecurityConfig.java` - Security configuration
- `/security/JwtAuthenticationFilter.java` - JWT filter
- All controller methods have role annotations

---

### 5. Validation and Error Handling

**Requirement**: Proper handling of incorrect or incomplete input.

**Implementation**:

#### Input Validation
- Bean Validation annotations on all request DTOs:
  - `@NotNull`, `@NotBlank` for required fields
  - `@Email` for email validation
  - `@Size` for string length constraints
  - `@DecimalMin`, `@Digits` for amount validation
  - `@PastOrPresent` for date validation

#### Error Responses
- Global exception handler (`GlobalExceptionHandler`)
- Structured error responses with:
  - Timestamp
  - HTTP status code
  - Error type
  - Meaningful message
- Validation errors show field-level details

#### HTTP Status Codes
- `200 OK` - Successful GET/PATCH
- `201 Created` - Successful POST
- `204 No Content` - Successful DELETE
- `400 Bad Request` - Validation errors
- `401 Unauthorized` - Authentication failure
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Unexpected errors

**Example Error Response**:
```json
{
  "timestamp": "2024-01-20T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "amount": "Amount must be greater than 0",
    "type": "Type is required"
  }
}
```

**Files**:
- `/exception/GlobalExceptionHandler.java` - Error handling
- `/exception/ErrorResponse.java` - Error DTO
- All DTO files with validation annotations

---

### 6. Data Persistence

**Requirement**: Use a persistence approach suitable for the project.

**Implementation**:
- **Database**: H2 in-memory database
- **ORM**: Spring Data JPA / Hibernate
- **Why H2?**
  - Easy setup (no external database required)
  - Perfect for development and testing
  - Can easily switch to PostgreSQL/MySQL for production

#### Database Schema

**users table**:
- Primary key: id (auto-increment)
- Unique constraint: email
- Audit fields: created_at, updated_at
- Encrypted password storage

**financial_records table**:
- Primary key: id (auto-increment)
- Foreign key: created_by_user_id → users(id)
- Soft delete: deleted flag
- Audit fields: created_at, updated_at

#### Production-Ready Features:
- Automatic timestamp management (@PrePersist, @PreUpdate)
- Lazy loading for relationships
- Proper indexing on frequently queried fields
- Soft delete to prevent data loss

**Migration to Production DB**:
Simply change `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/financedb
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

**Files**:
- `/entity/User.java` - User entity
- `/entity/FinancialRecord.java` - Record entity
- `/repository/UserRepository.java` - User data access
- `/repository/FinancialRecordRepository.java` - Record data access

---

## Optional Enhancements Implemented

### Authentication (JWT)
- Stateless token-based authentication
- Secure token generation with HS256
- 24-hour token expiration
- BCrypt password hashing

### Pagination
- All list endpoints support pagination
- Default page size: 10
- Configurable via query parameters
- Improves performance for large datasets

### Search/Filter Support
- Filter by transaction type
- Filter by category
- Filter by date range
- Multiple filters can be combined

### Soft Delete
- Records marked as deleted, not removed
- Maintains data integrity
- Prevents accidental data loss
- Can be permanently deleted if needed

### API Documentation
- OpenAPI 3.0 (Swagger) integration
- Interactive API testing UI
- Comprehensive endpoint descriptions
- Request/response examples

---

## Architecture & Design Decisions

### 1. Layered Architecture

```
Controller Layer (REST API)
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Data Access)
    ↓
Database Layer (H2)
```

**Benefits**:
- Clear separation of concerns
- Easy to test each layer independently
- Maintainable and scalable
- Follows SOLID principles

### 2. DTO Pattern

Separate DTOs for:
- Requests (validation)
- Responses (data hiding)
- Different operations (create vs update)

**Benefits**:
- Encapsulation of business logic
- Security (no password in responses)
- Flexible validation rules
- API versioning support

### 3. Security Strategy

- JWT for stateless authentication
- Role-based authorization
- Password encryption with BCrypt
- CORS configuration ready

### 4. Exception Handling

- Global exception handler
- Custom exceptions for different scenarios
- Consistent error response format
- Proper HTTP status codes

### 5. Data Initialization

- Automatic sample data loading
- Test users for each role
- Sample financial records
- Ready for immediate testing

---

## Technology Choices

| Technology | Reason |
|-----------|--------|
| **Spring Boot 3.2.4** | Latest stable version, production-ready framework |
| **Java 17** | LTS version, modern features |
| **Spring Security** | Industry standard for authentication/authorization |
| **JWT** | Stateless, scalable authentication |
| **H2 Database** | Zero configuration, easy testing |
| **Spring Data JPA** | Reduces boilerplate, powerful queries |
| **Lombok** | Clean code, reduces boilerplate |
| **SpringDoc OpenAPI** | Modern API documentation |
| **BCrypt** | Secure password hashing |
| **Maven** | Dependency management, build tool |

---

## Testing Instructions

### Quick Start Testing

1. **Start the application**:
```bash
mvn spring-boot:run
```

2. **Open Swagger UI**:
```
http://localhost:8080/swagger-ui.html
```

3. **Login as Admin**:
```
Email: admin@finance.com
Password: admin123
```

4. **Test Workflow**:
   - Login → Get JWT token
   - Click "Authorize" in Swagger
   - Enter: `Bearer <your-token>`
   - Try different endpoints
   - Test with different roles

### Test Scenarios

#### Scenario 1: Admin Flow
1. Login as admin
2. Create a new financial record
3. View dashboard summary
4. Create a new user
5. Update a record
6. Delete a record

#### Scenario 2: Analyst Flow
1. Login as analyst
2. View dashboard (✓ Should work)
3. View all records (✓ Should work)
4. Try to create record (✗ Should fail - 403 Forbidden)

#### Scenario 3: Viewer Flow
1. Login as viewer
2. View dashboard (✓ Should work)
3. Try to update user (✗ Should fail - 403 Forbidden)

---

## Design Principles Applied

1. **SOLID Principles**
   - Single Responsibility: Each class has one purpose
   - Open/Closed: Extensible without modification
   - Liskov Substitution: Proper inheritance
   - Interface Segregation: Focused interfaces
   - Dependency Inversion: Depend on abstractions

2. **DRY (Don't Repeat Yourself)**
   - Reusable DTOs
   - Common exception handling
   - Shared utility methods

3. **KISS (Keep It Simple)**
   - Clear naming conventions
   - Straightforward logic
   - Minimal complexity

4. **Clean Code**
   - Meaningful names
   - Small methods
   - Comprehensive comments
   - Consistent formatting

---

## Engineering Trade-offs & Assumptions

When designing this system within the assignment timeframe, I made the following technical decisions:

1. **Storage Choice (H2 vs Postgres):** I opted for an H2 in-memory database. While PostgreSQL is standard for financial ledgers due to strict ACID compliance, H2 ensures that whoever evaluates this assignment can run `mvn spring-boot:run` without needing to spin up a Docker container or configure local database credentials. The standard Spring Data JPA implementation means swapping to Postgres later only requires changing the driver and dialect in `application.properties`.
2. **Soft Deletes vs. Hard Deletes:** Financial records should historically never be hard-deleted for audit purposes. I implemented a `deleted` boolean flag. All read queries check `deleted = false`.
3. **Pagination Security:** I assumed the API might be hit by aggressive or buggy frontend clients. Therefore, the `size` parameter in pagination requests is hard-capped at 100 via `Math.min(size, 100)` at the service layer to prevent memory exhaustion attacks.
4. **Amount Validation:** UI validations can be bypassed. I strictly enforce that all monetary amounts must be `> 0` at the service layer, relying entirely on the `TransactionType` enum (INCOME/EXPENSE) to dictate flow. This prevents double-negative mathematical errors in the dashboard aggregations.
5. **No Refresh Tokens:** To keep the authentication scope focused on the prompt's core requirements, I implemented short-lived (24hr) JWT access tokens without a refresh token rotation flow. 
6. **Primary Keys (Long vs UUID):** I utilized auto-incrementing `Long` IDs for simplicity, performance, and ease of debugging during the assessment. In a true production environment—especially a financial system or distributed microservice architecture—I would migrate to `UUID`s (specifically UUIDv7 for time-sequential indexing) to prevent ID enumeration attacks, hide business metrics, and ensure global uniqueness.

## Production Readiness (What I'd do next)
If preparing this for a true production environment, my immediate next steps would be:
* **Handling Currency Precision:** Currently using `BigDecimal`, but in a real system I would store amounts as integers (cents/paise) to completely avoid floating-point rounding errors during aggregation.
* **Rate Limiting:** Implementing a bucket4j or Redis-based rate limiter on the `/api/auth/login` endpoint to prevent brute-force attacks.
* **Database Migrations:** Integrating Flyway or Liquibase to version-control the database schema rather than relying on Hibernate's `ddl-auto`.

---

## API Endpoints Summary

### Authentication
- `POST /api/auth/login` - Login and get JWT

### Users (Admin only)
- `POST /api/users` - Create user
- `GET /api/users` - List all users
- `GET /api/users/{id}` - Get user
- `PATCH /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Financial Records
- `POST /api/records` - Create record (Admin)
- `GET /api/records` - List records with pagination (All)
- `GET /api/records/{id}` - Get record (All)
- `GET /api/records/filter` - Filter records (All)
- `PATCH /api/records/{id}` - Update record (Admin)
- `DELETE /api/records/{id}` - Delete record (Admin)

### Dashboard
- `GET /api/dashboard/summary` - Get summary (All)

---

##  What Makes This Implementation Stand Out

1. **Production-Ready Code**: Not just a prototype
2. **Comprehensive Documentation**: README + Swagger + This document
3. **Security First**: Proper authentication and authorization
4. **Clean Architecture**: Maintainable and scalable
5. **Best Practices**: Following Spring Boot conventions
6. **Sample Data**: Ready to test immediately
7. **Error Handling**: Meaningful error messages
8. **Validation**: Comprehensive input validation
9. **Flexible**: Easy to extend and modify
10. **Well-Structured**: Clear package organization

---

## Conclusion

This implementation demonstrates:
- Strong understanding of backend architecture
- Proficiency in Spring Boot ecosystem
- Security best practices
- Clean code principles
- API design expertise
- Database modeling skills
- Documentation abilities

The application is fully functional, well-documented, and ready for evaluation. All core requirements have been met, and several optional enhancements have been implemented to showcase additional capabilities.

Thank you for the opportunity to work on this assignment!

---

**Daksh Arora**  
Backend Developer Intern Candidate  
aroratheaksh@gmail.com
