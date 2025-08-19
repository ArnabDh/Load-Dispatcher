package com.example.demo.controllers;

import com.example.demo.entities.OrderEntity;
import com.example.demo.entities.VehicleEntity;
import com.example.demo.services.DispatchPlanService;
import com.example.demo.services.OrderService;
import com.example.demo.services.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    private final OrderService orderService;
    private final VehicleService vehicleService;
    private  final DispatchPlanService dispatchPlanService;

    @Autowired
    public DispatchController(OrderService orderService, VehicleService vehicleService, DispatchPlanService dispatchPlanService) {
        this.orderService = orderService;
        this.vehicleService = vehicleService;
        this.dispatchPlanService = dispatchPlanService;
    }

    @PostMapping("/orders")
    public ResponseEntity<Map<String, String>> addOrders(@RequestBody Map<String, List<OrderEntity>> request) {
        List<OrderEntity> orders = request.get("orders");
        orderService.saveOrders(orders);

        return ResponseEntity.ok(Map.of(
                "message", "Delivery orders accepted.",
                "status", "success"
        ));
    }

    @PostMapping("/vehicles")
    public ResponseEntity<Map<String, String>> addVehicles(@RequestBody Map<String, List<VehicleEntity>> request) {
        List<VehicleEntity> vehicles = request.get("vehicles");
        vehicleService.saveVehicles(vehicles);

        return ResponseEntity.ok(Map.of(
                "message", "Vehicle Details accepted.",
                "status", "success"
        ));
    }

    @GetMapping("/plan")
    public ResponseEntity<?> getDispatchPlan() {
        return ResponseEntity.ok(dispatchPlanService.getDispatchPlan());
    }

}
