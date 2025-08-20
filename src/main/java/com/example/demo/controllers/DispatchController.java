package com.example.demo.controllers;

import com.example.demo.entities.OrderEntity;
import com.example.demo.entities.VehicleEntity;
import com.example.demo.services.DispatchPlanService;
import com.example.demo.services.OrderService;
import com.example.demo.services.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
        try {
            if (request == null || !request.containsKey("orders")) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Invalid request: 'orders' field is missing.",
                        "status", "error"
                ));
            }
            List<OrderEntity> orders = request.get("orders");

            if (orders == null || orders.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Order list cannot be empty.",
                        "status", "error"
                ));
            }
            orderService.saveOrders(orders);

            return ResponseEntity.ok(Map.of(
                    "message", "Delivery orders accepted.",
                    "status", "success"
            ));
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "message", "Failed to save orders: " + e.getMessage(),
                    "status", "error"
            ));
        }
    }

    @PostMapping("/vehicles")
    public ResponseEntity<Map<String, String>> addVehicles(@RequestBody Map<String, List<VehicleEntity>> request) {
        try {
            if (request == null || !request.containsKey("vehicles")) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Invalid request: 'vehicles' field is missing.",
                        "status", "error"
                ));
            }


            List<VehicleEntity> vehicles = request.get("vehicles");
            if (vehicles == null || vehicles.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Order list cannot be empty.",
                        "status", "error"
                ));
            }

            vehicleService.saveVehicles(vehicles);

            return ResponseEntity.ok(Map.of(
                    "message", "Vehicle Details accepted.",
                    "status", "success"
            ));
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "message", "Failed to save vehicles: " + e.getMessage(),
                    "status", "error"
            ));
        }
    }

    @GetMapping("/plan")
    public ResponseEntity<?> getDispatchPlan() {
        try {
            var plan = dispatchPlanService.getDispatchPlan();

            if (plan == null || plan.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Map.of(
                        "message", "No dispatch plan available. Please add orders and vehicles first.",
                        "status", "info"
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "dispatchPlan", plan,
                    "status", "success"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "message", "Failed to generate dispatch plan: " + e.getMessage(),
                    "status", "error"
            ));
        }
    }

}
