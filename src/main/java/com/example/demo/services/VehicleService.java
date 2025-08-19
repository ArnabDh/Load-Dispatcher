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
        vehicleRepo.saveAll(vehicles);
    }
}
