# User API — Spring Boot REST API

A simple RESTful API built with **Spring Boot** that manages users stored **in memory** (no database required).

---

## Project Structure

```
userapi/
├── controllers/
│   ├── HealthController.java       # GET /health endpoint
│   ├── UserController.java         # CRUD endpoints for users
│   └── Status.java                 # Simple status response wrapper
├── model/
│   └── User.java                   # User entity (id, name, email)
├── repository/
│   ├── UserRepository.java         # Repository interface
│   └── InMemoryUserRepository.java # In-memory list-based implementation
├── service/
│   ├── UserService.java            # Service interface
│   └── UserServiceImpl.java        # Business logic implementation
├── exceptions/
│   ├── UserNotFoundException.java  # Thrown when user ID doesn't exist (404)
│   └── EmailAlreadyExists.java     # Thrown on duplicate email (409)
└── UserapiApplication.java         # Main entry point
```

---

## How It Works

- Users are stored in a **plain Java `ArrayList`** — data is lost when the server restarts.
- Each user gets a **random UUID** assigned automatically on creation.
- The service layer validates that **emails are unique** before saving.
- Exceptions map automatically to HTTP status codes via `@ResponseStatus`.

---

## How to Run

### Prerequisites

- Java 21+
- Maven

### Steps

```bash
# Clone or open the project, then run:
./mvnw spring-boot:run
```

The server starts on **port 9000** (configured in `application.properties`).

```
http://localhost:9000
```

---

## API Endpoints

| Method   | Endpoint        | Description                          | Status |
|----------|-----------------|--------------------------------------|--------|
| `GET`    | `/health`       | Check if the API is running          | 200    |
| `GET`    | `/users`        | Get all users                        | 200    |
| `GET`    | `/users?name=x` | Search users by name (partial match) | 200    |
| `GET`    | `/users/{id}`   | Get a single user by UUID            | 200    |
| `POST`   | `/users`        | Create a new user                    | 201    |
| `DELETE` | `/users/{id}`   | Delete a user by UUID                | 204    |

---

## Postman Examples

### 1. Health Check

**GET** `http://localhost:9000/health`

**Response:**
```json
{
  "status": "OK"
}
```

---

### 2. Create a User

**POST** `http://localhost:9000/users`

**Headers:**
```
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "name": "Ada Lovelace",
  "email": "ada@example.com"
}
```

**Response (201 Created):**
```json
{
  "id": "a3f1c2d4-...",
  "name": "Ada Lovelace",
  "email": "ada@example.com"
}
```

---

### 3. Get All Users

**GET** `http://localhost:9000/users`

**Response (200 OK):**
```json
[
  {
    "id": "a3f1c2d4-...",
    "name": "Ada Lovelace",
    "email": "ada@example.com"
  }
]
```

---

### 4. Search Users by Name

**GET** `http://localhost:9000/users?name=ada`

**Response (200 OK):**
```json
[
  {
    "id": "a3f1c2d4-...",
    "name": "Ada Lovelace",
    "email": "ada@example.com"
  }
]
```

> The search is **case-insensitive** and matches partial names (e.g. `?name=ada` matches `Ada Lovelace`).

---

### 5. Get User by ID

**GET** `http://localhost:9000/users/a3f1c2d4-...`

**Response (200 OK):**
```json
{
  "id": "a3f1c2d4-...",
  "name": "Ada Lovelace",
  "email": "ada@example.com"
}
```

**If not found (404 Not Found):**
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: a3f1c2d4-..."
}
```

---

### 6. Delete a User

**DELETE** `http://localhost:9000/users/a3f1c2d4-...`

**Response:** `204 No Content` (empty body)

---

### 7. Duplicate Email Error

Try creating the same user twice:

**POST** `http://localhost:9000/users` (second time with the same email)

**Response (409 Conflict):**
```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Email already exists: ada@example.com"
}
```

---

## Running the Tests

```bash
./mvnw test
```

The project includes three test classes:

| Test Class              | What it tests                                      |
|-------------------------|----------------------------------------------------|
| `HealthControllerTest`  | `/health` returns `{"status": "OK"}`               |
| `UserControllerTest`    | Full HTTP integration tests for all user endpoints |
| `UserServiceImplTest`   | Unit tests for business logic (duplicate email, save) |