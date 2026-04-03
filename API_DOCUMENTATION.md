# API Documentation

Complete API reference for the Finance Data Processing Backend.

**Base URL**: `http://localhost:8080`

---

## Authentication

All endpoints except `/api/auth/login` require JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

### POST /api/auth/login

Authenticate user and receive JWT token.

**Request Body:**
```json
{
  "email": "admin@finance.com",
  "password": "admin123"
}
```

**Response: 200 OK**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "user": {
    "id": 1,
    "email": "admin@finance.com",
    "fullName": "Admin User",
    "role": "ADMIN",
    "status": "ACTIVE",
    "createdAt": "2024-01-20T10:00:00",
    "updatedAt": "2024-01-20T10:00:00"
  }
}
```

**Error Responses:**
- `401 Unauthorized` - Invalid credentials
- `400 Bad Request` - Validation errors

---

## Dashboard

### GET /api/dashboard/summary

Get comprehensive dashboard analytics.

**Access**: All authenticated users

**Response: 200 OK**
```json
{
  "totalIncome": 7000.00,
  "totalExpenses": 2600.00,
  "netBalance": 4400.00,
  "categoryWiseTotals": {
    "SALARY": 5000.00,
    "FREELANCE": 1500.00,
    "INVESTMENT": 500.00,
    "RENT": 1200.00,
    "GROCERIES": 300.00,
    "UTILITIES": 150.00
  },
  "recentActivity": [
    {
      "id": 1,
      "amount": 5000.00,
      "type": "INCOME",
      "category": "SALARY",
      "date": "2024-01-15",
      "description": "Monthly salary",
      "notes": "January salary payment",
      "createdByUserId": 1,
      "createdByUserName": "Admin User",
      "createdAt": "2024-01-20T10:00:00",
      "updatedAt": "2024-01-20T10:00:00"
    }
  ],
  "monthlyTrends": {
    "2024-01": 7000.00,
    "2023-12": 6500.00
  },
  "totalTransactions": 10
}
```

---

## Financial Records

### POST /api/records

Create a new financial record.

**Access**: ADMIN only

**Request Body:**
```json
{
  "amount": 2500.00,
  "type": "INCOME",
  "category": "FREELANCE",
  "date": "2024-01-22",
  "description": "New project payment",
  "notes": "Client XYZ payment"
}
```

**Validation Rules:**
- `amount`: Required, must be > 0, max 13 digits + 2 decimals
- `type`: Required, must be INCOME or EXPENSE
- `category`: Required, must be valid Category enum
- `date`: Required, cannot be in future
- `description`: Optional, max 500 characters
- `notes`: Optional, max 1000 characters

**Response: 201 Created**
```json
{
  "id": 11,
  "amount": 2500.00,
  "type": "INCOME",
  "category": "FREELANCE",
  "date": "2024-01-22",
  "description": "New project payment",
  "notes": "Client XYZ payment",
  "createdByUserId": 1,
  "createdByUserName": "Admin User",
  "createdAt": "2024-01-22T14:30:00",
  "updatedAt": "2024-01-22T14:30:00"
}
```

### GET /api/records

Get all financial records with pagination.

**Access**: All authenticated users

**Query Parameters:**
- `page` (optional, default: 0) - Page number (0-indexed)
- `size` (optional, default: 10) - Page size

**Example:** `/api/records?page=0&size=5`

**Response: 200 OK**
```json
{
  "content": [
    {
      "id": 1,
      "amount": 5000.00,
      "type": "INCOME",
      "category": "SALARY",
      "date": "2024-01-15",
      "description": "Monthly salary",
      "notes": "January salary payment",
      "createdByUserId": 1,
      "createdByUserName": "Admin User",
      "createdAt": "2024-01-20T10:00:00",
      "updatedAt": "2024-01-20T10:00:00"
    }
  ],
  "pageNumber": 0,
  "pageSize": 5,
  "totalElements": 10,
  "totalPages": 2,
  "last": false
}
```

### GET /api/records/{id}

Get a specific financial record by ID.

**Access**: All authenticated users

**Example:** `/api/records/1`

**Response: 200 OK**
```json
{
  "id": 1,
  "amount": 5000.00,
  "type": "INCOME",
  "category": "SALARY",
  "date": "2024-01-15",
  "description": "Monthly salary",
  "notes": "January salary payment",
  "createdByUserId": 1,
  "createdByUserName": "Admin User",
  "createdAt": "2024-01-20T10:00:00",
  "updatedAt": "2024-01-20T10:00:00"
}
```

**Error Responses:**
- `404 Not Found` - Record doesn't exist or is deleted

### GET /api/records/filter

Filter records by criteria.

**Access**: All authenticated users

**Query Parameters:**
- `type` (optional) - INCOME or EXPENSE
- `category` (optional) - Any valid category
- `startDate` (optional) - Start date (YYYY-MM-DD)
- `endDate` (optional) - End date (YYYY-MM-DD)
- `page` (optional, default: 0)
- `size` (optional, default: 10)

**Examples:**
```
/api/records/filter?type=INCOME&page=0&size=10
/api/records/filter?category=SALARY
/api/records/filter?startDate=2024-01-01&endDate=2024-01-31
```

**Response:** Same as GET /api/records

### PATCH /api/records/{id}

Update a financial record.

**Access**: ADMIN only

**Request Body:**
```json
{
  "amount": 2800.00,
  "type": "INCOME",
  "category": "FREELANCE",
  "date": "2024-01-22",
  "description": "Updated description",
  "notes": "Updated notes"
}
```

**Note:** All fields are optional, only provided fields will be updated.

**Response: 200 OK**
```json
{
  "id": 1,
  "amount": 2800.00,
  "type": "INCOME",
  "category": "FREELANCE",
  "date": "2024-01-22",
  "description": "Updated description",
  "notes": "Updated notes",
  "createdByUserId": 1,
  "createdByUserName": "Admin User",
  "createdAt": "2024-01-20T10:00:00",
  "updatedAt": "2024-01-22T15:00:00"
}
```

### DELETE /api/records/{id}

Soft delete a financial record.

**Access**: ADMIN only

**Response: 204 No Content**

**Note:** This is a soft delete - the record is marked as deleted but not removed from database.

---

## Users

### POST /api/users

Create a new user.

**Access**: ADMIN only

**Request Body:**
```json
{
  "email": "newuser@finance.com",
  "password": "password123",
  "fullName": "New User",
  "role": "ANALYST"
}
```

**Validation Rules:**
- `email`: Required, must be valid email, must be unique
- `password`: Required, minimum 6 characters
- `fullName`: Required, 2-100 characters
- `role`: Required, must be VIEWER, ANALYST, or ADMIN

**Response: 201 Created**
```json
{
  "id": 4,
  "email": "newuser@finance.com",
  "fullName": "New User",
  "role": "ANALYST",
  "status": "ACTIVE",
  "createdAt": "2024-01-22T15:00:00",
  "updatedAt": "2024-01-22T15:00:00"
}
```

### GET /api/users

Get all users.

**Access**: ADMIN only

**Response: 200 OK**
```json
[
  {
    "id": 1,
    "email": "admin@finance.com",
    "fullName": "Admin User",
    "role": "ADMIN",
    "status": "ACTIVE",
    "createdAt": "2024-01-20T10:00:00",
    "updatedAt": "2024-01-20T10:00:00"
  },
  {
    "id": 2,
    "email": "analyst@finance.com",
    "fullName": "Analyst User",
    "role": "ANALYST",
    "status": "ACTIVE",
    "createdAt": "2024-01-20T10:00:00",
    "updatedAt": "2024-01-20T10:00:00"
  }
]
```

### GET /api/users/{id}

Get a specific user by ID.

**Access**: All authenticated users

**Example:** `/api/users/1`

**Response: 200 OK**
```json
{
  "id": 1,
  "email": "admin@finance.com",
  "fullName": "Admin User",
  "role": "ADMIN",
  "status": "ACTIVE",
  "createdAt": "2024-01-20T10:00:00",
  "updatedAt": "2024-01-20T10:00:00"
}
```

### PATCH /api/users/{id}

Update user information.

**Access**: ADMIN only

**Request Body:**
```json
{
  "fullName": "Updated Name",
  "role": "ADMIN",
  "status": "ACTIVE"
}
```

**Note:** All fields are optional, only provided fields will be updated.

**Response: 200 OK**
```json
{
  "id": 1,
  "email": "admin@finance.com",
  "fullName": "Updated Name",
  "role": "ADMIN",
  "status": "ACTIVE",
  "createdAt": "2024-01-20T10:00:00",
  "updatedAt": "2024-01-22T16:00:00"
}
```

### DELETE /api/users/{id}

Delete a user (permanent).

**Access**: ADMIN only

**Response: 204 No Content**

---

## Enums Reference

### Role
- `VIEWER` - Can only view dashboard data
- `ANALYST` - Can view records and access insights
- `ADMIN` - Full management access

### UserStatus
- `ACTIVE` - User can login and use system
- `INACTIVE` - User account disabled
- `SUSPENDED` - User account temporarily suspended

### TransactionType
- `INCOME` - Money coming in
- `EXPENSE` - Money going out

### Category

**Income Categories:**
- `SALARY`
- `INVESTMENT`
- `BUSINESS`
- `FREELANCE`
- `OTHER_INCOME`

**Expense Categories:**
- `RENT`
- `UTILITIES`
- `GROCERIES`
- `TRANSPORTATION`
- `HEALTHCARE`
- `ENTERTAINMENT`
- `EDUCATION`
- `SHOPPING`
- `INSURANCE`
- `TAXES`
- `OTHER_EXPENSE`

---

## Error Responses

All errors follow this structure:

```json
{
  "timestamp": "2024-01-22T16:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Detailed error message"
}
```

### Validation Errors

```json
{
  "timestamp": "2024-01-22T16:30:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "amount": "Amount must be greater than 0",
    "type": "Type is required",
    "email": "Email must be valid"
  }
}
```

### HTTP Status Codes

- `200 OK` - Request succeeded
- `201 Created` - Resource created
- `204 No Content` - Success with no response body
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Authentication failed
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Testing Examples

### Complete Flow Example

```bash
# 1. Login as admin
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@finance.com","password":"admin123"}'

# Response: {"token":"JWT_TOKEN","type":"Bearer","user":{...}}
# Copy the token value

# 2. Get dashboard summary
curl -X GET http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Bearer JWT_TOKEN"

# 3. Create a financial record
curl -X POST http://localhost:8080/api/records \
  -H "Authorization: Bearer JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 2500.00,
    "type": "INCOME",
    "category": "FREELANCE",
    "date": "2024-01-22",
    "description": "New project"
  }'

# 4. Filter income records
curl -X GET "http://localhost:8080/api/records/filter?type=INCOME&page=0&size=10" \
  -H "Authorization: Bearer JWT_TOKEN"

# 5. Create a new user
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newuser@finance.com",
    "password": "password123",
    "fullName": "New User",
    "role": "ANALYST"
  }'
```

---

## Rate Limiting

Currently no rate limiting is implemented. For production, consider adding:
- Per-user rate limits
- IP-based rate limits
- Endpoint-specific limits

---

## Pagination

All paginated endpoints use:
- `page`: 0-indexed page number (default: 0)
- `size`: Number of items per page (default: 10)

Response includes:
- `content`: Array of items
- `pageNumber`: Current page
- `pageSize`: Items per page
- `totalElements`: Total items
- `totalPages`: Total pages
- `last`: Is this the last page

---

For interactive testing, use:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Postman**: Import `postman_collection.json`
