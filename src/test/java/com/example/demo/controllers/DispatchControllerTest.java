package com.example.demo.controllers;

import com.example.demo.entities.OrderEntity;
import com.example.demo.entities.VehicleEntity;
import com.example.demo.enums.Priority;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DispatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // runs before each test
    }

    @AfterEach
    void tearDown() {
        // runs after each test
    }

    // ---------- addOrders Tests ----------

    @Test
    void addOrders_Success() throws Exception {
        OrderEntity order = new OrderEntity();
        order.setOrderId("O1");
        order.setLatitude(12.9716);
        order.setLongitude(77.5946);
        order.setAddress("MG Road, Bangalore");
        order.setPackageWeight(10);
        order.setPriority(Priority.HIGH);

        mockMvc.perform(post("/api/dispatch/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isOk())
                .andExpect(content().string("Order saved successfully"));
    }

    @Test
    void addOrders_EmptyOrderId_ShouldFail() throws Exception {
        OrderEntity order = new OrderEntity();
        order.setOrderId(""); // edge case: empty
        order.setLatitude(12.9);
        order.setLongitude(77.5);
        order.setAddress("Test address");
        order.setPackageWeight(5);
        order.setPriority(Priority.LOW);

        mockMvc.perform(post("/api/dispatch/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addOrders_NegativeWeight_ShouldFail() throws Exception {
        OrderEntity order = new OrderEntity();
        order.setOrderId("O2");
        order.setLatitude(12.9);
        order.setLongitude(77.5);
        order.setAddress("Test address");
        order.setPackageWeight(-1); // invalid
        order.setPriority(Priority.MEDIUM);

        mockMvc.perform(post("/api/dispatch/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addOrders_MissingPriority_ShouldFail() throws Exception {
        OrderEntity order = new OrderEntity();
        order.setOrderId("O3");
        order.setLatitude(12.9);
        order.setLongitude(77.5);
        order.setAddress("Somewhere");
        order.setPackageWeight(20);
        order.setPriority(null); // edge case

        mockMvc.perform(post("/api/dispatch/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addOrders_InvalidLatitudeLongitude_ShouldFail() throws Exception {
        OrderEntity order = new OrderEntity();
        order.setOrderId("O4");
        order.setLatitude(9999); // invalid
        order.setLongitude(-9999); // invalid
        order.setAddress("Bad coords");
        order.setPackageWeight(10);
        order.setPriority(Priority.LOW);

        mockMvc.perform(post("/api/dispatch/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isBadRequest());
    }

    // ---------- addVehicles Tests ----------

    @Test
    void addVehicles_Success() throws Exception {
        VehicleEntity vehicle = new VehicleEntity();
        vehicle.setVehicleId("V1");
        vehicle.setCapacity(50);
        vehicle.setCurrentLatitude(12.96);
        vehicle.setCurrentLongitude(77.59);
        vehicle.setCurrentAddress("Indiranagar");

        mockMvc.perform(post("/api/dispatch/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isOk())
                .andExpect(content().string("Vehicle saved successfully"));
    }

    @Test
    void addVehicles_EmptyVehicleId_ShouldFail() throws Exception {
        VehicleEntity vehicle = new VehicleEntity();
        vehicle.setVehicleId(""); // invalid
        vehicle.setCapacity(50);
        vehicle.setCurrentLatitude(12.9);
        vehicle.setCurrentLongitude(77.5);
        vehicle.setCurrentAddress("Test address");

        mockMvc.perform(post("/api/dispatch/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addVehicles_NegativeCapacity_ShouldFail() throws Exception {
        VehicleEntity vehicle = new VehicleEntity();
        vehicle.setVehicleId("V2");
        vehicle.setCapacity(-100); // invalid
        vehicle.setCurrentLatitude(12.9);
        vehicle.setCurrentLongitude(77.5);
        vehicle.setCurrentAddress("Test");

        mockMvc.perform(post("/api/dispatch/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addVehicles_MissingAddress_ShouldFail() throws Exception {
        VehicleEntity vehicle = new VehicleEntity();
        vehicle.setVehicleId("V3");
        vehicle.setCapacity(40);
        vehicle.setCurrentLatitude(12.9);
        vehicle.setCurrentLongitude(77.5);
        vehicle.setCurrentAddress(""); // missing

        mockMvc.perform(post("/api/dispatch/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isBadRequest());
    }

    // ---------- getDispatchPlan Tests ----------

    @Test
    void getDispatchPlan_Success() throws Exception {
        mockMvc.perform(get("/api/dispatch/plan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dispatch Plan")));
    }

    @Test
    void getDispatchPlan_WhenNoOrdersOrVehicles_ShouldReturnEmptyPlan() throws Exception {
        mockMvc.perform(get("/api/dispatch/plan"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No orders or vehicles available")));
    }
}
