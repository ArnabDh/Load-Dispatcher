package com.example.demo.services;

import com.example.demo.entities.OrderEntity;
import com.example.demo.entities.VehicleEntity;
import com.example.demo.repositories.OrderRepo;
import com.example.demo.repositories.VehicleRepo;
import com.example.demo.utils.HaversineDistance;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DispatchPlanService {

    private final OrderRepo orderRepo;
    private final VehicleRepo vehicleRepo;

    public DispatchPlanService(OrderRepo orderRepo, VehicleRepo vehicleRepo) {
        this.orderRepo = orderRepo;
        this.vehicleRepo = vehicleRepo;
    }
    public Map<String, Object> getDispatchPlan() {
        List<OrderEntity> orders = orderRepo.findAll();
        List<VehicleEntity> vehicles = vehicleRepo.findAll();

        // Sort orders by priority (HIGH first, then MEDIUM, then LOW)
        orders.sort(Comparator.comparingInt(o -> o.getPriority().getValue()));

        // Map: vehicleId -> assigned orders
        Map<String, List<OrderEntity>> assignments = new HashMap<>();
        Map<String, Integer> vehicleLoad = new HashMap<>();
        Map<String, Double> vehicleDistance = new HashMap<>();

        for (VehicleEntity vehicle : vehicles) {
            assignments.put(vehicle.getVehicleId(), new ArrayList<>());
            vehicleLoad.put(vehicle.getVehicleId(), 0);
            vehicleDistance.put(vehicle.getVehicleId(), 0.0);
        }

        // Assign orders
        for (OrderEntity order : orders) {
            VehicleEntity bestVehicle = null;
            double bestDistance = Double.MAX_VALUE;

            for (VehicleEntity vehicle : vehicles) {
                double currentLoad = vehicleLoad.get(vehicle.getVehicleId());
                if (currentLoad + order.getPackageWeight() <= vehicle.getCapacity()) {
                    // calculate distance
                    double distance = HaversineDistance.calculateDistance(vehicle.getCurrentLatitude(), vehicle.getCurrentLongitude(),
                            order.getLatitude(), order.getLongitude());
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        bestVehicle = vehicle;
                    }
                }
            }

            if (bestVehicle != null) {
                assignments.get(bestVehicle.getVehicleId()).add(order);
                vehicleLoad.put(bestVehicle.getVehicleId(),
                        vehicleLoad.get(bestVehicle.getVehicleId()) + order.getPackageWeight());

                vehicleDistance.put(bestVehicle.getVehicleId(),
                        vehicleDistance.get(bestVehicle.getVehicleId()) + bestDistance);
            }
        }

        // Build response
        List<Map<String, Object>> planList = new ArrayList<>();

        for (VehicleEntity vehicle : vehicles) {
            Map<String, Object> vehiclePlan = new HashMap<>();
            vehiclePlan.put("vehicleId", vehicle.getVehicleId());
            vehiclePlan.put("totalLoad", vehicleLoad.get(vehicle.getVehicleId()));
            vehiclePlan.put("totalDistance", String.format("%.2f km", vehicleDistance.get(vehicle.getVehicleId())));

            List<Map<String, Object>> assignedOrders = assignments.get(vehicle.getVehicleId())
                    .stream()
                    .map(order -> {
                        Map<String, Object> orderMap = new HashMap<>();
                        orderMap.put("orderId", order.getOrderId());
                        orderMap.put("latitude", order.getLatitude());
                        orderMap.put("longitude", order.getLongitude());
                        orderMap.put("address", order.getAddress());
                        orderMap.put("packageWeight", order.getPackageWeight());
                        orderMap.put("priority", order.getPriority());
                        return orderMap;
                    })
                    .collect(Collectors.toList());

            vehiclePlan.put("assignedOrders", assignedOrders);

            planList.add(vehiclePlan);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("dispatchPlan", planList);

        return response;




    }




}
