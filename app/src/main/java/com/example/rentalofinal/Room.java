package com.example.rentalofinal;

public class Room {
    private String id;           // ID del documento (STRING)
    private String propertyId;   // FK a Property (STRING)
    private String nameNumber;
    private double rentPrice;
    private String status;
    private String tenantId;     // FK a User/Tenant (STRING)
    private int paymentDay;

    // Campos extra para la vista/mapa
    private String address;
    private double latitude;
    private double longitude;
    private String propertyName;
    private String ownerId;     // FK a User/Owner (STRING)

    // 🔑 Constructor vacío OBLIGATORIO
    public Room() {}

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPropertyId() { return propertyId; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }
    public String getNameNumber() { return nameNumber; }
    public void setNameNumber(String nameNumber) { this.nameNumber = nameNumber; }
    public double getRentPrice() { return rentPrice; }
    public void setRentPrice(double rentPrice) { this.rentPrice = rentPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public int getPaymentDay() { return paymentDay; }
    public void setPaymentDay(int paymentDay) { this.paymentDay = paymentDay; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getPropertyName() { return propertyName; }
    public void setPropertyName(String propertyName) { this.propertyName = propertyName; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
}