# Low-Level Design (LLD)

### 1. Core Design Patterns

* **Strategy Pattern:** Decouples the `SlotMatchingService`.
  * `EVMatchingStrategy`: Prioritizes `is_ev_ready` slots.
  * `StandardMatchingStrategy`: Nearest-available logic for ICE vehicles.
* **Decorator Pattern:** Used in `PricingEngine`.
  * `BaseRate` -> `MembershipDiscountDecorator` -> `OverstayPenaltyDecorator`.

### 2. Database Schema (Normalized)

* **RBAC:** `users` ↔ `user_roles` ↔ `roles`.
* **Asset Tracking:** `vehicles` references `fuel_types` and `vehicle_classes`.
* **Transactions:** `parking_sessions` stores entry/exit and total fare.

### 3. Concurrency Control

* **Optimistic Locking:** Using `@Version` in Spring Data JPA to prevent two gates from assigning the same slot ID simultaneously.

### 4. Decomposition Strategy

The system is designed for Future Extraction. Communication between the Identity, Inventory, and Billing modules is strictly interface-driven. Cross-domain data retrieval is handled via Service-Layer aggregation rather than Database-level joins to facilitate a zero-refactor transition to Microservices.

### Update: March 30, 2026 (Data Model Refinements)

* **IDOR Prevention:** Use UUIDs instead of auto-incrementing integers for transactional tables (`Vehicles`, `parking_sessions`) to prevent attackers from mapping operational volumes or guessing session IDs.
* **Query Optimization:** Implemented an explicit enum `status` field (e.g., `ACTIVE`, `COMPLETED`) in `parking_sessions` rather than checking `exit_timestamp IS NULL`. This heavily optimizes indexed reads globally for tracking active cars.

### 5. SOLID Principles & Applied Design Patterns

* **Single Responsibility (SRP) via Factory Pattern:** The creation of complex entities (like separating registered instances from anonymous guests) is abstracted to a `VehicleFactory`. Controllers only handle HTTP; Services handle orchestration; Factories construct domain objects.
* **Open/Closed (OCP) via Strategy Pattern:** Already utilized in the `SlotMatchingService` (e.g., `EVMatchingStrategy` vs `StandardMatchingStrategy`) and `PricingEngine` (`BaseRate`, `PeakHourRate`). We can inject new billing rules without modifying existing classes.
* **Interface Segregation (ISP) for Modulith Strictness:** Communication between our bounded contexts (`identity`, `inventory`, `billing`) exclusively utilizes strict Java Interfaces. One module never injects the `Repository` of another module directly—it calls a thin, purpose-built Service interface.
* **Dependency Inversion (DIP) via Observer Pattern:** When the `voltpark-edge` camera detects a plate, it triggers an `IngressEvent`. Instead of the `IngressService` directly calling `InventoryService.decrementSlot()` and `BillingService.startSession()`, it publishes a Spring `@ApplicationEvent`. The other domains act as event listeners, preventing bidirectional coupling.
* **Adapter Pattern for Edge API:** Core Java logic remains decoupled from FastAPI WebClient specifics via an `EdgeVisionAdapter` which handles the external translation details under a generic `ComputerVisionPort` interface.

### Update: March 30, 2026 (Infrastructure & Testing)

* **Local Development Resilience:** Mapped the Dockerized PostgreSQL instance to host port `5433` to prevent port contention with native locally installed database engines (e.g., Postgres 17).
* **Database State Control:** Hardcoded Hibernate `ddl-auto` to `validate` exclusively. The codebase prohibits ORM-driven schema evolution; **Liquibase** operates as the singular source of truth for all environment databases.
* **Integration Testing Philosophy:** Adopted **Testcontainers** for JUnit 5 testing over simple `@MockBean` reliance. This ensures tests boot their own ephemeral Postgres/Redis nodes, mirroring production data states perfectly according to modern industry standards.

### Update: March 30, 2026 (API-First Strategy & Cross-Cutting Architecture)

* **Global Error Handling:** Implemented a unified `@ControllerAdvice` (`GlobalExceptionHandler`) to intercept all application exceptions (e.g., `ResourceNotFoundException`) and serialize them into a strict, unified `ApiResponse<T>` JSON schema to prevent leaking Java stack traces to clients.
* **Audit Tracing:** Extracted `createdAt` and `updatedAt` field management into an abstract `@MappedSuperclass` (`BaseEntity`) utilizing JPA lifecycle hooks (`@PrePersist`, `@PreUpdate`), enforcing DRY principles across all database tables without manual boilerplate.
* **Boundary Validation Shielding:** Enforced `jakarta.validation` parameters (`@NotBlank`, `@Email`) exclusively at the Controller DTO layer (`UserRegistrationRequest`), preventing invalid payload data from ever reaching the Domain/Service execution pipelines.
* **Stateless Security Posture:** Established the base `SecurityFilterChain` tuned for `SessionCreationPolicy.STATELESS` (JWT-oriented design), explicitly permitting open resolution to Swagger UI documentation routes and authentication entrypoints.

### Update: 04/07/2026 (Security Configuration Expansion)
* **Decoupling Security Beans:** Defined an `ApplicationConfig` class strictly for hosting security-related `@Bean` definitions (`UserDetailsService`, `AuthenticationProvider`, `AuthenticationManager`, `PasswordEncoder`). This explicitly separates dependency wiring from `SecurityConfig` (which strictly handles the HTTP filter chain), adhering to the Open/Closed Principle and preventing circular dependencies.
* **Real JWT Generation & Filtration:** A stateless `JwtService` handles payload encryption and extraction using HMAC-SHA256, while `JwtAuthenticationFilter` intercepts requests to build Spring Security authentication tokens on the fly.

### Update: 04/07/2026 (Testing Isolations & API Boundaries)
* **JUnit 5 & Mockito Boundary Isolation:** Service-layer business logic (e.g., `AuthServiceImpl`) is rigorously tested using Mockito `@Mock` injections (for `Repositories`, `JwtService`, etc.) to intercept downstream dependencies. This ensures Unit Tests instantly execute without launching the weighty Spring Application Context or hitting the actual Database layer.
* **Strict API Abstraction Layer:** The Entity mapping (Phase 1 Data Models) is intentionally completely detached from the Client exposure mapping. The application expressly prohibits auto-generating Endpoints from entities. All exposure is meticulously managed via explicit `@RestController` and DTO mapping layers (Phase 2) to prevent accidental data leaks or IDOR bypassing.
