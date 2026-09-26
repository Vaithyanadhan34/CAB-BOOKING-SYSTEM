# Migration Notes

This document describes the mapping and fixes applied during the conversion from Python/Flask to Java/Spring Boot.

## Table to Entity Mapping

| MySQL Table | Spring Entity | Description |
| :--- | :--- | :--- |
| `users` | `User` | Added `wallet` column and mapped `password` to VARCHAR(255) to accommodate BCrypt hashes. |
| `drivers` | `Driver` | Added `earnings` column. |
| `rides` | `Ride` | Uses an Enum (`RideStatus`) for the `status` column instead of plain text, defaulting to `PENDING`. |

## Route to Controller Mapping

| Flask Route | Spring Controller Method | Notes |
| :--- | :--- | :--- |
| `/`, `/help` | `HomeController.home()`, `.help()` | Basic unauthenticated pages. |
| `/register` (GET/POST) | `UserController.registerForm()`, `.registerSubmit()` | Validation added. BCrypt hashing applied. |
| `/user_login` (GET/POST) | `UserController.loginForm()`, `.loginSubmit()` | Checks BCrypt hashes. |
| `/user_logout` | `UserController.userLogout()` | Invalidates `HttpSession`. |
| `/user_dashboard` (GET/POST) | `UserController.userDashboard()`, `.userDashboardPost()` | Protected by `SessionInterceptor`. |
| `/user_history` | `UserController.userHistory()` | Protected. Displays rides mapped via Spring Data JPA. |
| `/user_complete/<id>` | `UserController.userComplete()` | Changed to POST. Completes ride only if ASSIGNED. |
| `/user_cancel/<id>` | `UserController.userCancel()` | Changed to POST. Refunds logic fixed. |
| `/driver_login` (GET/POST) | `DriverController.loginForm()`, `.loginSubmit()` | Sets driver session. |
| `/driver_logout` | `DriverController.logout()` | Invalidates `HttpSession`. |
| `/driver_dashboard` (GET/POST) | `DriverController.dashboard()`, `.dashboardPost()` | Protected. Has toggle, assign, and complete actions. |
| `/driver_history` | `DriverController.history()` | Protected. Calculates earned totals per ride. |
| `/admin_login` (GET/POST) | `AdminController.loginForm()`, `.loginSubmit()` | Checks credentials from `application.properties`. |
| `/admin_dashboard` (GET/POST)| `AdminController.dashboard()`, `.dashboardPost()` | Protected by interceptor (checks "admin" boolean). |

## Fixes Implemented (From Original Code)

1. **Schema Correction:** Replaced trailing ALTERS with a robust `CREATE TABLE IF NOT EXISTS` containing `wallet` and `earnings` integer defaults. Added foreign key relationships.
2. **Password Security:** Users' passwords are now securely hashed using BCrypt.
3. **Database Pooling:** HikariCP is now utilized natively via Spring Boot instead of maintaining a single global database connection.
4. **User Complete Bug:** The `/user_complete` logic now actively verifies that the ride status is `ASSIGNED` and belongs to the requesting user before crediting the driver's earnings.
5. **Driver Complete Bug:** The driver's complete action also validates that the ride is indeed `ASSIGNED` to that specific driver.
6. **Concurrent Ride Assignment:** Added a strict state transition from `PENDING` to `ASSIGNED` using Spring Data JPA `@Modifying` and explicit `status = 'PENDING'` assertions, resolving the race condition where multiple drivers could accept the same ride.
7. **State Mutations via GET:** Modified `/user_cancel/{id}` and `/user_complete/{id}` (and the driver equivalent forms in templates) to use explicit POST forms rather than HTTP GET.
8. **Hardcoded Configuration:** Admin credentials and configuration items (e.g., secrets, DB creds) have been cleanly decoupled to `application.properties`.
9. **UI Consistency:** The Thymeleaf layout heavily mimics the original Jinja2 templates (including flash messages with standard Bootstrap contexts like `success` and `danger`) to retain exact UI behavior.
