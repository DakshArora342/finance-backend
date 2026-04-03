# 🚀 Quick Start Guide

Get the Finance Backend running in under 5 minutes!

## Prerequisites
- Java 17+ installed
- Maven 3.6+ installed

## Step 1: Download & Build

```bash
# Navigate to project directory
cd finance-backend

# Build the project
mvn clean package
```

## Step 2: Run the Application

```bash
mvn spring-boot:run
```

You should see:
```
✓ Database initialized with sample data
========================================
Test User Credentials:
---------------------
Admin:   admin@finance.com / admin123
Analyst: analyst@finance.com / analyst123
Viewer:  viewer@finance.com / viewer123

Access Swagger UI: http://localhost:8080/swagger-ui.html
========================================
```

## Step 3: Test with Swagger UI

1. Open browser: `http://localhost:8080/swagger-ui.html`
2. Find "Authentication" section
3. Click on `POST /api/auth/login`
4. Click "Try it out"
5. Use these credentials:
```json
{
  "email": "admin@finance.com",
  "password": "admin123"
}
```
6. Click "Execute"
7. Copy the `token` value from response
8. Click "Authorize" button at top of page
9. Enter: `Bearer <paste-your-token-here>`
10. Click "Authorize"

## Step 4: Try the APIs

Now you can test any endpoint! Try these:

### Get Dashboard Summary
- Navigate to "Dashboard" section
- Click `GET /api/dashboard/summary`
- Click "Try it out" → "Execute"
- See comprehensive analytics!

### View Financial Records
- Navigate to "Financial Records" section
- Click `GET /api/records`
- Try it out with pagination: page=0, size=5

### Create a New Record (Admin only)
- Click `POST /api/records`
- Try it out with:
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

## Quick API Test with cURL

```bash
# 1. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@finance.com","password":"admin123"}'

# 2. Get Dashboard (replace TOKEN)
curl -X GET http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Bearer TOKEN"

# 3. Get Records
curl -X GET "http://localhost:8080/api/records?page=0&size=5" \
  -H "Authorization: Bearer TOKEN"
```

## Test Different Roles

Try logging in with different users to see access control:

**Viewer** (viewer@finance.com / viewer123):
- ✅ Can view dashboard
- ✅ Can view records
- ❌ Cannot create/update/delete records
- ❌ Cannot manage users

**Analyst** (analyst@finance.com / analyst123):
- ✅ Can view dashboard
- ✅ Can view records
- ❌ Cannot create/update/delete records
- ❌ Cannot manage users

**Admin** (admin@finance.com / admin123):
- ✅ Full access to everything

## H2 Database Console

Access the H2 database console:
1. Go to: `http://localhost:8080/h2-console`
2. JDBC URL: `jdbc:h2:mem:financedb`
3. Username: `sa`
4. Password: (leave empty)
5. Click "Connect"

You can run SQL queries directly!

## Common Issues

**Port 8080 already in use?**
```bash
# Kill the process using port 8080
# On Mac/Linux:
lsof -ti:8080 | xargs kill

# Or change port in application.properties:
server.port=8081
```

**Java version issue?**
```bash
# Check Java version
java -version

# Should show Java 17 or higher
```

## Next Steps

- Read the full [README.md](README.md) for detailed documentation
- Check [SUBMISSION.md](SUBMISSION.md) for implementation details
- Explore all endpoints in Swagger UI
- Try creating your own financial records

## Need Help?

Check:
1. Application logs in the console
2. H2 console for database state
3. Swagger UI for API documentation
4. README.md for comprehensive guide

Happy Testing! 🎉
