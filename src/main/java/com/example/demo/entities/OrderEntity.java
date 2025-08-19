package com.example.demo.entities;

import com.example.demo.enums.Priority;
import jakarta.persistence.*;

@Entity
@Table(name = "Orders")
public class OrderEntity {
    @Id
    private String orderId;
    @Column(nullable = false)
    private double latitude;
    @Column(nullable = false)
    private double longitude;
    @Column(nullable = false)
    private String address;
    @Column(nullable = false)
    private int packageWeight;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Priority priority;

    // ---------- Getters & Setters ----------
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getPackageWeight() { return packageWeight; }
    public void setPackageWeight(int packageWeight) { this.packageWeight = packageWeight; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

}
