package com.voltpark.identity.factory;

import org.springframework.stereotype.Component;

/**
 * SRP Principle: The Factory isolates the complex creation of entities, 
 * like differentiating a pre-registered User Vehicle vs an anonymous Guest Edge Vehicle.
 */
@Component
public class VehicleFactory {
    
    // TODO: Implement vehicle creation logic once the `Vehicles` module is active.
    
    public void createGuestVehicle() {
        throw new UnsupportedOperationException("Guest vehicle creation not yet implemented");
    }
}
