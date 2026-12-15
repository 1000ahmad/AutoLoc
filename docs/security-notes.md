# Security Notes

## Route rules
| Route | Access |
|---|---|
| `/api/public/**` | Public (permitAll) |
| `/api/admin/**` | ADMIN only |
| `/api/**` | USER or ADMIN |
| Any other request | Authenticated |

Spring Security evaluates rules **in order and uses the first match**. `/api/admin/**` must come before `/api/**`; otherwise an admin route would match the broader rule first and a USER could access it.

## Authentication vs authorization
- **Authentication**: verifying who you are (username and password).
- **Authorization**: deciding what you are allowed to do (roles).

## 401 vs 403
- **401 Unauthorized**: the request is not authenticated (no or invalid credentials).
- **403 Forbidden**: the user is authenticated but lacks the required role. Here, `student` calling `/api/admin/report`.

## Password encoding
Passwords are encoded with BCrypt instead of stored in plain text. BCrypt is a one-way, salted, deliberately slow hash. If the data leaks, the passwords cannot be read directly and are hard to brute-force.

## In-memory users
In-memory users are fine for a classroom exercise: no database setup is needed. They are unsuitable for production because:
- Users are hard-coded in source code and lost on restart.
- They cannot be added, changed or removed at runtime.
- Credentials in code risk being committed to Git.

## Loading users and roles from MySQL
1. Create `User` and `Role` entities (or a `role` column) with an encoded password.
2. Create a `UserRepository` with `findByUsername`.
3. Implement a custom `UserDetailsService` that loads the user from the repository and maps roles to authorities.
4. Remove the `InMemoryUserDetailsManager` bean and keep the `PasswordEncoder`.

## Test results
Tests were run with curl (`curl.exe -i`), and screenshots are in `docs/screenshots/`.

| Request | Anonymous | USER (student) | ADMIN (admin) |
|---|---|---|---|
| GET /api/public/ping | 200 | 200 | 200 |
| GET /api/hello | 401 | 200 | 200 |
| GET /api/admin/report | 401 | 403 | 200 |