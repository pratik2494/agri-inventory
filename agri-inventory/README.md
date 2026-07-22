# Agri Inventory Management System (AIMS)

Day 1 backend foundation — Spring Boot 3.5.3, Java 21, PostgreSQL, Flyway, JWT auth, Product CRUD, Swagger.

## Prerequisites

- Java 21 (JDK)
- Maven (or use the IDE's built-in Maven)
- PostgreSQL running locally, or a connection string to one

## 1. Create the database

```sql
CREATE DATABASE agri_inventory;
```

## 2. Configure credentials

Edit `src/main/resources/application.yml` and set your real Postgres username/password:

```yaml
spring:
  datasource:
    username: postgres
    password: your_password
```

Also replace `app.jwt.secret` with your own random secret before doing anything beyond local dev:

```bash
openssl rand -base64 32
```

## 3. Run it

**From the command line:**
```bash
mvn spring-boot:run
```

**From Eclipse:**
- Import as an existing Maven project (`File > Import > Maven > Existing Maven Projects`)
- Right-click `AgriInventoryApplication.java` → `Run As > Java Application`

The app starts on **port 8080**. On first boot, Flyway will run `V1__init_schema.sql` and `V2__seed_data.sql`, creating the schema and seeding 6 default products plus a default admin account.

## 4. Try it out

Swagger UI: http://localhost:8080/swagger-ui.html

**Default admin login** (seeded by V2 migration):
- username: `admin`
- password: `admin123`

⚠️ Change or remove this seed account before any real deployment.

**Login:**
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

This returns a JWT. Use it as `Authorization: Bearer <token>` for every other endpoint.

**Product endpoints** (all require the bearer token except none — products require auth):
- `GET /products` — list all
- `GET /products?activeOnly=true` — list active only
- `GET /products/{id}`
- `POST /products` — `{"name": "Banana", "category": "Fruit"}`
- `PUT /products/{id}`
- `DELETE /products/{id}` — soft delete (marks inactive)

## What's implemented today

- ✅ Spring Boot 3.5.3 project, feature-based package structure
- ✅ PostgreSQL + Flyway (versioned schema + seed data)
- ✅ JWT authentication (`/auth/login`) backed by an `admin` table with BCrypt-hashed passwords
- ✅ Global exception handling (`@RestControllerAdvice`) with a consistent `ApiResponse<T>` envelope
- ✅ Product CRUD (create/read/update/soft-delete) with validation and duplicate-name checks
- ✅ Swagger/OpenAPI UI wired with a bearer-token auth scheme
- ✅ Entities for `AppUser` (WhatsApp farmers) and `Inventory`, ready for tomorrow's Inventory module

## Next up (Day 2, per the plan)

- Inventory CRUD (service/controller) on top of the existing entity
- User CRUD for `app_user`
- React admin dashboard: login, sidebar, inventory table, product page, wired to these APIs
