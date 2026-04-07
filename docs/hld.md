# High-Level Design (HLD)

### 1. System Topology

The system uses a **Tiered Distributed Architecture** to handle high-latency external dependencies and low-latency edge requirements.

### 2. The Ingress Pipeline

1. **Edge Node (Python/OpenCV):** Executes "Green Plate" Heuristic.
2. **Message Broker/REST:** Sends identification metadata to Core.
3. **Core Engine (Java/Antigravity):**
    - Checks Local Redis Cache for VIPs.
    - Queries PostgreSQL for Policy validation (18h/24h stay).
    - Executes Slot Allocation Strategy.
4. **Hardware Interface:** Commands the gate actuator and display screen.

### 3. Scalability & Availability

- **Load Balancing:** Ready for Nginx/AWS ALB to distribute traffic across 10k concurrent users.

- **Failover:** Local SQLite cache at the gate ensures operations continue during network partitions.

### 4.Architectural Style

VoltPark follows a Modular Monolith architecture with an Asynchronous Edge Sidecar for Computer Vision. This ensures high internal performance and clear separation of concerns while allowing for independent scaling of the image processing unit

### 5. Technology Stack (Approved)

* **Backend:** Java 17/21 with Spring Boot 3.x and Antigravity logic modeling.
* **Database:** PostgreSQL (Relational persistence) and Redis (Stateless distributed caching).
* **Computer Vision:** Python 3.x with OpenCV & FastAPI (Running as a detached Edge node).
* **Security:** Spring Security + JWT (Stateless Authentication).
* **Containerization:** Docker & Docker-Compose for unified deployment.
* **Database Migration:** Liquibase or Flyway (Schema versioning).
* **Testing:** Gatling (Performance/Load) and JUnit 5 + Mockito (Unit Testing).
* **Documentation:** Swagger / OpenAPI 3.0 via `springdoc-openapi`."
