# Sprint 1: Identity & Core Data Modeling

## 🎯 What Was Required

The goal of Sprint 1 was to transition the VoltPark backend from a newly initialized scaffold into a robust, database-backed Modular Monolith foundation. Key requirements included:

1. Building an Identity module with real JWT generation and Spring Security coupling.
2. Replacing static SQL lookup tables with high-performance Java Enums (`VehicleClass`, `FuelType`, `SlotStatus`).
3. Constructing the core architectural entities for the domains: `Vehicle`, `ParkingSlot`, and `ParkingSession`.
4. Implementing global Soft Deletes (`deleted_at`) for regulatory compliance without removing physical rows.
5. Managing database state entirely through Liquibase instead of Hibernate DDL.
6. Establishing decoupled testing boundaries using `Mockito`.

## ✅ What Was Achieved

1. **Security Backing:** The `AuthServiceImpl` now generates proper HMAC-SHA256 tokens using the `jjwt` library and securely hashes user passwords using BCrypt.
2. **Schema & Liquibase Integration:** Successfully executed two major Liquibase changesets (`01-init-identity-schema` and `02-init-inventory-billing-schema`), mapping foreign keys between the `vehicles`, `users`, `parking_slots`, and `parking_sessions` layers perfectly.
3. **Data Model Architecture:** Built Java Entities implementing strictly defined enums, keeping the database footprint lightweight. Added `@SQLDelete` to automatically manage the `deleted_at` timestamp.
4. **Unit Tests:** Scaffolded `AuthServiceImplTest` proving our business logic using `Mockito` to explicitly stub Repositories, isolating the system for lighting-fast TDD validations.

## 🔍 Review Details

* **Tests:** Maven build strictly passes (`mvn clean test`). All unit boundaries succeed under mocked database load.
* **Code Quality:** Configured Security Beans specifically via `ApplicationConfig` enforcing the Dependency Inversion Principle, avoiding circular dependencies inside `SecurityConfig`.
* **API Availability:** Current endpoints exposed successfully represent the Auth flow (`/api/v1/auth/register` & `/api/v1/auth/login`). Business domains (`inventory` & `billing`) are completely grounded in the Data Tier, deliberately awaiting Sprint 2 (Business Logic) for Controller exposure.
