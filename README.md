# ⚡ VoltPark: Smart EV Parking Infrastructure

> **An enterprise-grade Modular Monolith (Modulith) built in Spring Boot 3 handling intelligent vehicle routing, cryptographic identity management, and automated lot inventory.**

![Java Version](https://img.shields.io/badge/Java-17-blue.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.0-brightgreen.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue)
![Liquibase](https://img.shields.io/badge/Liquibase-DB_State-orange)
![Docker](https://img.shields.io/badge/Docker-Containers-blue)

## 📌 The Mission
VoltPark is designed to bridge cutting-edge Edge Vision technology with sophisticated backend inventory tracking. By automatically matching EVs to charging-capable parking slots and preventing routing bottlenecks, VoltPark enables a completely seamless and autonomous lot experience.

The backend infrastructure heavily respects **SOLID Principles**, **Test-Driven boundaries**, and **Domain-Driven Design (DDD)** concepts mapping strictly against an independent PostgreSQL edge cluster.

---

## 🏛️ Architecture Highlights

### The Modular Monolith (Modulith) Approach
Instead of deploying a highly fragmented, operationally expensive Microservices cluster entirely on day 1, VoltPark follows the **Modular Monolith** paradigm:
* **`identity`**: Manages User entities, stateless HMAC-SHA256 JWT tokens, and Spring Security decoupled via `ApplicationConfig`.
* **`inventory`**: Governs spatial slot states (`SlotStatus`) and matches incoming generic arrays (`Vehicles`) via hardware heuristics (`isEvReady`).
* **`billing`**: Houses the transactional lifecycle bridging the other two domains (`ParkingSessions`).

### State & Integrity
* **No `is_deleted` Booleans**: Powered natively by Hibernate 6's `@SQLDelete` and `@SQLRestriction`, ensuring true **Global Soft Deletes**. 
* **State Lookups via Java Enums**: Removed sluggish `JOIN` lookup tables by backing physical database values via typed `String` Enums (e.g., `VehicleClass`, `FuelType(requires_charging=true)`), avoiding unnecessary Subquery penalties.
* **Database Agnosticism**: Hibernate DDL generation is strictly prohibited (`validate` only). **Liquibase** completely governs the migration structure, assuring deterministic behavior between local dev and CI/CD pipelines.

---

## 🚀 How to Run Locally

If you'd like to spin up the local development instance, you must orchestrate the surrounding database infrastructure natively via Docker.

### 1. Boot The Substrate
Ensure you have Docker and Docker Compose installed. We map PostgreSQL directly to `5433` on the host to avoid colliding with default `5432` daemons. 
```bash
docker-compose up -d
```
*(Wait 10 seconds for initial container initialization. Liquibase will instantly validate upon Spring Boot startup).*

### 2. Ignite The Monolith
Compile the system statically and kick off the embedded Tomcat web server.
```bash
# Windows
.\mvnw.cmd spring-boot:run

# Mac/Linux
./mvnw spring-boot:run
```

### 3. Verification
Navigate to Swagger UI to view the live OpenAPI 3.0 specification mapping the currently exposed controllers!
**http://localhost:8080/swagger-ui.html**

---

## 🧪 Testing Strategies
All business logic is subjected to strict **JUnit 5 / Mockito** boundaries simulating downstream dependencies (like the database Layer or Token Generator) natively from `src/test/java`. We explicitly simulate these decoupled boundaries without bootstrapping the weighty Spring Context. Run:

```bash
.\mvnw.cmd clean test
```

## 📜 Documentation & Sprints
All low-level algorithms, ER Diagrams, and sprint post-mortems can be found under the structured `/docs` directory inside the repository tree. Please refer to `/docs/sprints` to track active milestone deliverables.
