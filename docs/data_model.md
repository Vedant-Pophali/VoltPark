# VoltPark Data Model & ER Diagram Architecture

This document outlines the core entities and relationships derived from the system's ER structure, establishing the data foundation for the Modulith.

## Core Entities

### 1. Identity & Access Module
- **Users**: Represents registered individuals interacting with the system.
  - Fields: `UUID` (Primary Key), `Name`, `Email`, `Password Hash`, `Status`
- **Roles**: System roles for RBAC.
  - Fields: `id`, `role_name` (`employee`, `guest`, `admin`)
- **Join Table**: Links `Users` and `Roles` in a Many-to-Many configuration.

### 2. Vehicle Categorization & Ingress
- **Vehicles**: Ties incoming cars back to their owner.
  - Fields: `id` (UUID), `license_plate`, `owner_id` (Nullable for Guest users), `class_id`, `fuel_type_id`
- **Vehicle_Classes**: Categorizes the vehicle size for slot routing.
  - Fields: `id`, `class_name` (`2 wheeler`, `4 wheeler`)
- **Fuel_Type**: Stores engine types with specific routing capabilities.
  - Fields: `id`, `type` (`EV`, `Petrol`, `Diesel`, `Hybrid`), `requires_charging` (Boolean)

### 3. Inventory Management
- **parking_slots**: Tracks the physical bays inside the lot.
  - Fields: `id` (UUID), `slot_label`, `class_id` (enforces correct vehicle size), `is_ev_ready` (Boolean), `status_id`
- **Slot_Status**: Represents the lifecycle states of a slot.
  - Fields: `id`, `status_name` (`Available`, `Occupied`, `Under Maintenance`, `Reserved`)

### 4. Billing & Operations
- **parking_sessions**: Acts as the operational transaction ledger.
  - Fields: `id` (UUID), `vehicle_id`, `slot_id`, `entry_timestamp`, `exit_timestamp`, `total_fare`, `status` (`ACTIVE`, `COMPLETED`, `OVERSTAY_ALERT` - Explicit tracking field)

## Architectural Design Decisions (ADRs)

Based on senior engineering design, the data model incorporates the following best practices:

1. **UUIDs for Transactional Primary Keys**: Using UUIDs instead of auto-incrementing integers for `parking_sessions` and `Vehicles` prevents attackers from guessing operational volume patterns via IDOR vulnerabilities.
2. **Nullable `owner_id` for Unregistered Vehicles (Guests)**: The camera systems (`voltpark-edge`) will encounter random un-registered cars. This design accommodates guest workflows by creating ad-hoc `Vehicles` records.
3. **Explicit Session State Tracking**: The `parking_sessions` table uses an enum `status` (like `ACTIVE`) rather than only relying on a null `exit_timestamp`. This optimizes indexed queries for finding active sessions.
4. **Smart Feature Linking**: The `requires_charging` boolean on `Fuel_Type` maps explicitly to `is_ev_ready` on `parking_slots`, serving as the foundational heuristic for intelligent parking reassignment operations.

### Update: 04/07/2026 (Audit Columns & Seeding)
1. **MappedSuperclass Rigidness**: Entities extending `BaseEntity` strictly enforce the physical presence of `created_at` and `updated_at` columns generated via Liquibase init scripts. Omission will trigger a silent Hibernate `SchemaManagementException` upon startup.
2. **Deterministic Role State**: Default identity roles (`USER`, `ADMIN`) are inserted directly into `roles` during Liquibase initialization. This guarantees a deterministic state isolated from application logic, making mock integration tests predictable without having DB initialization side-effects.

### Update: 04/07/2026 (Phase 1 Data Model & Constraints)
3. **Hardware Enums vs Lookup Tables**: Decided to use `@Enumerated(EnumType.STRING)` for `VehicleClass`, `FuelType`, and `SlotStatus` instead of dedicated heavy lookup SQL tables. This drastically reduces `JOIN` penalties. Furthermore, the `requires_charging` heuristic is baked natively into the `FuelType` JVM Enum constructor directly (`EV(true)`, `PETROL(false)`), allowing instant memory lookup for routing logic without an explicit sub-query.
4. **Global Soft Deletes**: Integrated native Hibernate `@SQLDelete` and `@SQLRestriction("deleted_at IS NULL")` onto `Vehicle`, `ParkingSlot`, and `ParkingSession`. Added the column to `BaseEntity`. This enables regulatory compliant lifecycle tracking without deleting the actual physical row or adding boolean flags.
5. **Entity Modulith placement**: `Vehicle` entity physically mapped inside `identity` module because the car inherits the `owner_id` (a `User`), bridging the external asset with our core auth boundary gracefully.
