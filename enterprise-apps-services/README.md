# Login & Register System — Spring Boot Backend

REST API backend untuk autentikasi (register & login) dibangun dengan **Java 17** dan **Spring Boot 3.4**.

## Tech Stack

| Komponen | Teknologi |
|---|---|
| Bahasa | Java 17 |
| Framework | Spring Boot 3.4 (Web, Data JPA, Security, Validation) |
| Password hashing | BCrypt (Spring Security Crypto) |
| Token | JWT (jjwt 0.12) |
| Database | H2 in-memory (mudah diganti ke MySQL/PostgreSQL) |
| Build tool | Gradle |

## Struktur Project

```
src/main/java/com/enterprise/auth/
├── AuthApplication.java          # Entry point
├── config/
│   └── SecurityConfig.java       # Security filter chain, BCrypt bean
├── controller/
│   └── AuthController.java       # REST endpoints (layer HTTP)
├── service/
│   └── AuthService.java          # Business logic (register/login)
├── repository/
│   └── UserRepository.java       # Akses data (Spring Data JPA)
├── entity/
│   ├── User.java                 # Entity JPA + UserDetails
│   └── Role.java
├── dto/
│   ├── request/                  # RegisterRequest, LoginRequest (+ validasi)
│   └── response/                 # AuthResponse, UserResponse, ErrorResponse
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── DuplicateEmailException.java
│   └── InvalidCredentialsException.java
└── security/
    ├── JwtService.java           # Generate & validasi JWT
    └── JwtAuthenticationFilter.java
```

## Cara Menjalankan

```bash
# Jalankan aplikasi (port 8080)
./gradlew bootRun

# Jalankan test
./gradlew test
```

## API Endpoints

### 1. Register — `POST /api/auth/register`

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName": "Daniel Sinaga", "email": "daniel@example.com", "password": "secret123"}'
```

Response `201 Created`:
```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
  "tokenType": "Bearer",
  "expiresInMs": 3600000,
  "user": {
    "id": 1,
    "fullName": "Daniel Sinaga",
    "email": "daniel@example.com",
    "role": "USER",
    "createdAt": "2026-06-12T15:00:00"
  }
}
```

### 2. Login — `POST /api/auth/login`

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "daniel@example.com", "password": "secret123"}'
```

Response `200 OK` — format sama dengan register.

### 3. Current User (protected) — `GET /api/auth/me`

```bash
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <accessToken>"
```

## Penanganan Edge Case

| Kasus | HTTP Status | Response |
|---|---|---|
| Email sudah terdaftar | `409 Conflict` | `{"message": "Email '...' is already registered"}` |
| Email/password salah saat login | `401 Unauthorized` | `{"message": "Invalid email or password"}` (pesan generik, tidak membocorkan email mana yang terdaftar) |
| Input tidak valid (email salah format, password < 8 karakter, dll.) | `400 Bad Request` | `{"fieldErrors": {"email": "...", "password": "..."}}` |
| Body request kosong/rusak | `400 Bad Request` | `{"message": "Malformed or missing request body"}` |
| Akses endpoint protected tanpa token / token invalid | `401 Unauthorized` | — |

## Catatan Keamanan

- Password di-hash dengan **BCrypt** (salt otomatis per-user), tidak pernah disimpan atau dikembalikan dalam bentuk plain text.
- Email dinormalisasi (trim + lowercase) agar `User@Mail.com` dan `user@mail.com` dianggap sama.
- Session **stateless** — autentikasi sepenuhnya via JWT.
- Pesan error login dibuat generik untuk mencegah user enumeration.
- JWT secret dibaca dari environment variable `JWT_SECRET` di production.
