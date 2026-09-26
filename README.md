# KRCT Cab Booking System (Spring Boot Version)

A full-stack Cab Booking application migrated to Java and Spring Boot. It provides a simple and effective platform for users to book rides, drivers to manage and complete ride requests, and an admin dashboard to view the overall system state.

## Tech Stack
* **Backend:** Spring Boot 3.5.0, Java 21, Spring Web (MVC), Spring Data JPA
* **Database:** MySQL 8+
* **Frontend:** Thymeleaf, HTML5, CSS3 (Vanilla), JavaScript

## Prerequisites
* **JDK 21 or newer** installed and configured in your `JAVA_HOME`.
* **MySQL 8** server running locally (or remotely) on port 3306.

## Setup & Running on Windows

1. **Start your MySQL server** and ensure a database named `cab_system` is available. (The application connects to `jdbc:mysql://localhost:3306/cab_system` with username `root` and password `root` by default).

2. **Run the Application:**
   Open Windows PowerShell in the project root folder and execute:
   ```powershell
   .\mvnw.cmd clean spring-boot:run
   ```

3. **Access the Application:**
   Once the Spring Boot logo finishes loading and indicates the application has started, open your browser and navigate to:
   http://localhost:8080

## Default Logins
* **Admin:** Uses credentials specified in `src/main/resources/application.properties` (e.g., `admin@test.com`).
* **Drivers:** The database seeds 4 drivers automatically. You can log in using their phone numbers. For example, use **7777000001** (Arun) to log in as a driver.

## Troubleshooting

* **Internal Server Error on Startup:** If you encounter template compilation issues or 500 errors on the homepage, ensure that you have run `.\mvnw.cmd clean` to completely wipe out any cached Thymeleaf templates in the `target/` directory.
* **MySQL Schema Validation Errors:** If you see `SchemaManagementException`, it is often due to MySQL's legacy schema definitions conflicting with Spring Data JPA validation. For example, `status` in `rides` might be configured as a `VARCHAR` rather than an `ENUM` type in older DB dumps, which the new JPA `@JdbcTypeCode(Types.VARCHAR)` annotation accounts for. Ensure your local DB has the proper table definitions or let Spring Boot's `schema.sql` handle the bootstrapping.
* **JDK Compatibility:** If the tests or build fail because you are using JDK 26 instead of 21, the `pom.xml` provides experimental bytebuddy flags for `maven-surefire-plugin`. If you still encounter unresolvable ASM bytecode errors on JDK 26, please install Eclipse Temurin JDK 21 and update your `JAVA_HOME` environment variable to point to the JDK 21 installation path.
