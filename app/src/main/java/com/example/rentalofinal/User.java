package com.example.rentalofinal;

public class User {
    private String userId; // ID del documento
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String role;
    private String notifMessage; // Campo adicional de SQLite (si aplica)

    // 🔑 Constructor vacío OBLIGATORIO para Firebase
    public User() {}

    // Constructor de uso
    public User(String fullName, String email, String password, String phone, String role) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }

    // Getters y Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getNotifMessage() { return notifMessage; }
    public void setNotifMessage(String notifMessage) { this.notifMessage = notifMessage; }
}