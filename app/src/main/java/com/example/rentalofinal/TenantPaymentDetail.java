package com.example.rentalofinal;

public class TenantPaymentDetail {

    private String contractId;     // ID de la Habitación/Contrato (STRING)
    private String ownerName;
    private String ownerPhone;
    private double amount;
    private String propertyAddress;

    public TenantPaymentDetail(String contractId, String ownerName, String ownerPhone, double amount, String propertyAddress) {
        this.contractId = contractId;
        this.ownerName = ownerName;
        this.ownerPhone = ownerPhone;
        this.amount = amount;
        this.propertyAddress = propertyAddress;
    }

    // Constructor vacío (Recomendado)
    public TenantPaymentDetail() {}

    // Getters
    public String getContractId() { return contractId; }
    public String getOwnerName() { return ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public double getAmount() { return amount; }
    public String getPropertyAddress() { return propertyAddress; }
}