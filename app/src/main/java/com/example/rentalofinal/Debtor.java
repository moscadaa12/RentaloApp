package com.example.rentalofinal;

public class Debtor {
    private String name;
    private double amount;
    private String phoneNumber;
    private String ownerName;

    // Constructor
    public Debtor(String name, double amount, String phoneNumber, String ownerName) {
        this.name = name;
        this.amount = amount;
        this.phoneNumber = phoneNumber;
        this.ownerName = ownerName;
    }

    // Constructor vacío (Recomendado)
    public Debtor() {}

    // Getters
    public String getName() { return name; }
    public double getAmount() { return amount; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getOwnerName() { return ownerName; }
}