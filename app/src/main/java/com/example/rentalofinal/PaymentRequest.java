package com.example.rentalofinal; // 🛑 PAQUETE MIGRADO

public class PaymentRequest {

    // Campos del Documento de Firebase (Ahora String para IDs)
    private String id;               // PR_COL_1 (STRING del documento)
    private String tenantId;         // PR_COL_2 (FK a User, STRING)
    private String roomId;           // PR_COL_3 (FK a Room, STRING)
    private double amount;           // PR_COL_4
    private String dateRequested;    // PR_COL_5
    private String status;           // PR_COL_6

    // Campos de la consulta JOIN (No se guardan en el documento, se llenan en la app)
    private String tenantName;
    private String roomNumber;
    private String tenantPhone;

    // 🔑 Constructor vacío OBLIGATORIO para Firebase (Deserialización)
    public PaymentRequest() {}

    // Constructor completo (usado en ReportsActivity para construir el objeto final de la vista)
    public PaymentRequest(String id, String tenantId, String roomId, double amount,
                          String dateRequested, String status, String tenantName,
                          String roomNumber, String tenantPhone) {
        this.id = id;
        this.tenantId = tenantId;
        this.roomId = roomId;
        this.amount = amount;
        this.dateRequested = dateRequested;
        this.status = status;
        this.tenantName = tenantName;
        this.roomNumber = roomNumber;
        this.tenantPhone = tenantPhone;
    }

    // ---------------------- Getters y Setters (Necesarios para Firebase) ----------------------

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getDateRequested() { return dateRequested; }
    public void setDateRequested(String dateRequested) { this.dateRequested = dateRequested; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Getters y Setters para campos JOIN
    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getTenantPhone() { return tenantPhone; }
    public void setTenantPhone(String tenantPhone) { this.tenantPhone = tenantPhone; }
}