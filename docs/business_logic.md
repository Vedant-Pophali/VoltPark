# VoltPark Business Logic & Rules

### Update: March 30, 2026 (Ingress & EV Routing Rules)

* **Guest Vehicle Handling:** Not all vehicles passing the CV gate are preregistered. The system's edge module (`voltpark-edge`) will encounter un-registered plates. To gracefully handle this, the `Vehicles` module must support creating ad-hoc rows with a nullable `owner_id` (or assign them to a default System Guest profile).
* **Smart EV Routing (Heuristic):** The edge model maps the detected vehicle size/type directly to the database. The system uses the `requires_charging` boolean mapping on `Fuel_Type` against the `is_ev_ready` flag on `parking_slots`. This forms the fundamental matching logic to route EVs to functional charging bays without manual intervention.
