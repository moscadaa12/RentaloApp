package com.example.rentalofinal;

public class TenantDetail {
    private String fullName;
    private String email;
    private String phoneNumber;
    private String roomNumber;
    private int paymentDay;

    public TenantDetail(String fullName, String email, String phoneNumber, String roomNumber, int paymentDay) {
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.roomNumber = roomNumber;
        this.paymentDay = paymentDay;
    }

    // Constructor vacío (Recomendado)
    public TenantDetail() {}

    // Getters
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getRoomNumber() { return roomNumber; }
    public int getPaymentDay() { return paymentDay; }
}