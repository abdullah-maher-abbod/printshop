# Print Shop Manager

A web app for a custom print shop to track customers, products and production orders. Built with Spring Boot to practise a complete Java web stack.

## Features
- Customer, product and order management with form validation
- Login with ADMIN and STAFF roles (Spring Security, BCrypt-hashed passwords)
- Dashboard with order counts by status and the value of open orders in CAD and USD, using a live exchange rate fetched with RestClient
- JSON API: /api/orders, /api/orders/{id}, /api/dashboard
- Order search with a free keyword mode by default
- (Future Enhancement)an optional AI mode (ai.enabled=true plus an API key) for plain-English questions, for example "approved orders for Marie due before Friday"

## Tech stack
Java 17, Spring Boot, Spring MVC, Thymeleaf, Bootstrap, jQuery, Spring Data JPA / Hibernate, SQL Server, Spring Security, JUnit 5, MockMvc

## Screenshots
![Dashboard](docs/screenshots/dashboard.png)
![Orders](docs/screenshots/orders.png)
![AI search](docs/screenshots/search.png)

## Run it locally
1. Install JDK 17 and SQL Server Express (enable TCP/IP on port 1433 and Mixed Mode authentication).
2. Run docs/database.sql in SSMS to create the database and login.
3. Set the environment variables DB_PASSWORD and, optionally, ANTHROPIC_API_KEY (needed only for the AI search).
4. Run .\mvnw spring-boot:run and open http://localhost:8080
5. Sign in with the demo users admin / Admin2026x or staff / Staff2026x.

## Design notes
- Entities are never returned from the API; DTO records are, which avoids lazy-loading problems.
- The AI never writes queries. It returns a small JSON filter that is parsed into a typed record and applied in plain Java.
- The exchange rate is cached for one hour and the app keeps working when the service is unreachable.

## What I would add next
Flyway database migrations, Testcontainers for integration tests, pagination, and a Docker setup.
