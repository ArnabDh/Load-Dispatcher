package com.example.demo.controllers;

import com.example.demo.entities.OrderEntity;
import com.example.demo.entities.VehicleEntity;
import com.example.demo.services.DispatchPlanService;
import com.example.demo.services.OrderService;
import com.example.demo.services.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DispatchControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private VehicleService vehicleService;

    @Mock
    private DispatchPlanService dispatchPlanService;

    @InjectMocks
    private DispatchController dispatchController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- addOrders Tests ----------
    @Test
    void addOrders_success() {
        OrderEntity order = new OrderEntity();
        List<OrderEntity> orders = List.of(order);
        Map<String, List<OrderEntity>> request = Map.of("orders", orders);

        ResponseEntity<Map<String, String>> response = dispatchController.addOrders(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("success", response.getBody().get("status"));
        verify(orderService, times(1)).saveOrders(orders);
    }

    @Test
    void addOrders_missingOrdersKey() {
        ResponseEntity<Map<String, String>> response = dispatchController.addOrders(Map.of());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", response.getBody().get("status"));
        assertTrue(response.getBody().get("message").contains("orders"));
        verifyNoInteractions(orderService);
    }

    @Test
    void addOrders_emptyOrdersList() {
        ResponseEntity<Map<String, String>> response = dispatchController.addOrders(Map.of("orders", List.of()));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", response.getBody().get("status"));
        assertTrue(response.getBody().get("message").contains("empty"));
        verifyNoInteractions(orderService);
    }

    @Test
    void addOrders_serviceThrowsException() {
        List<OrderEntity> orders = List.of(new OrderEntity());
        doThrow(new RuntimeException("DB failure")).when(orderService).saveOrders(orders);

        ResponseEntity<Map<String, String>> response = dispatchController.addOrders(Map.of("orders", orders));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("error", response.getBody().get("status"));
        assertTrue(response.getBody().get("message").contains("DB failure"));
    }

    // ---------- addVehicles Tests ----------
    @Test
    void addVehicles_success() {
        VehicleEntity vehicle = new VehicleEntity();
        List<VehicleEntity> vehicles = List.of(vehicle);
        Map<String, List<VehicleEntity>> request = Map.of("vehicles", vehicles);

        ResponseEntity<Map<String, String>> response = dispatchController.addVehicles(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("success", response.getBody().get("status"));
        verify(vehicleService, times(1)).saveVehicles(vehicles);
    }

    @Test
    void addVehicles_missingKey() {
        ResponseEntity<Map<String, String>> response = dispatchController.addVehicles(Map.of());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", response.getBody().get("status"));
        assertTrue(response.getBody().get("message").contains("vehicles"));
        verifyNoInteractions(vehicleService);
    }

    @Test
    void addVehicles_emptyList() {
        ResponseEntity<Map<String, String>> response = dispatchController.addVehicles(Map.of("vehicles", List.of()));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", response.getBody().get("status"));
        verifyNoInteractions(vehicleService);
    }

    @Test
    void addVehicles_serviceThrowsException() {
        List<VehicleEntity> vehicles = List.of(new VehicleEntity());
        doThrow(new RuntimeException("DB error")).when(vehicleService).saveVehicles(vehicles);

        ResponseEntity<Map<String, String>> response = dispatchController.addVehicles(Map.of("vehicles", vehicles));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("error", response.getBody().get("status"));
        assertTrue(response.getBody().get("message").contains("DB error"));
    }

    // ---------- getDispatchPlan Tests ----------
    @Test
    void getDispatchPlan_success() {
        Map<String, Object> mockPlan = Map.of("vehicle1", List.of("order1", "order2"));
        when(dispatchPlanService.getDispatchPlan()).thenReturn(mockPlan);

        ResponseEntity<?> response = dispatchController.getDispatchPlan();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("success", body.get("status"));
        assertTrue(((Map<?, ?>) body).containsKey("dispatchPlan"));
    }

    @Test
    void getDispatchPlan_noContent() {
        when(dispatchPlanService.getDispatchPlan()).thenReturn(Collections.emptyMap());

        ResponseEntity<?> response = dispatchController.getDispatchPlan();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("info", body.get("status"));
        assertTrue(((String) body.get("message")).contains("No dispatch plan"));
    }

    @Test
    void getDispatchPlan_serviceThrowsException() {
        when(dispatchPlanService.getDispatchPlan()).thenThrow(new RuntimeException("Service error"));

        ResponseEntity<?> response = dispatchController.getDispatchPlan();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("error", body.get("status"));
        assertTrue(((String) body.get("message")).contains("Service error"));
    }
}
