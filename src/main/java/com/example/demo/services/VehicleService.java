package com.example.demo.services;

import com.example.demo.entities.VehicleEntity;
import com.example.demo.repositories.VehicleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepo vehicleRepo;

    @Autowired
    public VehicleService(VehicleRepo vehicleRepo) {
        this.vehicleRepo = vehicleRepo;
    }

    public void saveVehicles(List<VehicleEntity> vehicles){
        for (VehicleEntity vehicle : vehicles) {
            validateOrder(vehicle);
        }
        vehicleRepo.saveAll(vehicles);
    }

    private void validateOrder(VehicleEntity vehicle) {
        // Vehicle ID check
        if (vehicle.getVehicleId() == null || vehicle.getVehicleId().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID cannot be null or empty");
        }

        // Latitude validation (-90 to 90)
        if (vehicle.getCurrentLatitude() < -90 || vehicle.getCurrentLatitude() > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }

        // Longitude validation (-180 to 180)
        if (vehicle.getCurrentLongitude() < -180 || vehicle.getCurrentLongitude() > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }

        // Address validation
        if (vehicle.getCurrentAddress() == null || vehicle.getCurrentAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be null or empty");
        }

        // Package weight validation
        if (vehicle.getCapacity() <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }


    }
}
