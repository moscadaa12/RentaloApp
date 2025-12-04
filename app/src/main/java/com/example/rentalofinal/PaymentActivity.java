package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import android.view.View;

import com.google.android.material.button.MaterialButton;

import java.text.DecimalFormat;
import java.util.Locale;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.TenantContractCallback;

public class PaymentActivity extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private String currentUserId = "-1";
    private FirestoreManager firestoreManager;

    private TextView amountDueTextView;
    private TextView dueDateSummaryTextView;
    private MaterialButton btnConfirmPayment;

    // Formato para mostrar la moneda
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("S/ #,##0.00");

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment);

        // 2. Inicialización
        firestoreManager = new FirestoreManager();

        // 3. Inicialización de Vistas (Se mantiene)
        amountDueTextView = findViewById(R.id.text_amount_due);
        dueDateSummaryTextView = findViewById(R.id.text_due_date_summary);
        btnConfirmPayment = findViewById(R.id.btn_confirm_payment);

        Toolbar toolbar = findViewById(R.id.toolbar_payment);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish()); // Volver atrás

        // 4. Obtener datos del Intent (ID del inquilino)
        // 🛑 AJUSTE DE TIPO: Leemos el ID como String
        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null) currentUserId = "-1";

        // 5. Cargar información (Ahora es asíncrona)
        loadPaymentDetails();

        // 6. Listener del Botón de Confirmar Pago (Se mantiene la lógica de Toast)
        btnConfirmPayment.setOnClickListener(v -> {
            // Lógica para registrar la Solicitud de Pago en Firebase
            recordPaymentRequest();
        });

        // Configuración de Insets (se mantiene)
        ViewCompat.setOnApplyWindowInsetsListener((View) findViewById(R.id.toolbar_payment).getParent(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * 7. 🛑 REEMPLAZO CRÍTICO: Carga el monto y la fecha de vencimiento desde Firestore.
     */
    private void loadPaymentDetails() {
        if (currentUserId.equals("-1")) {
            amountDueTextView.setText("S/ 0.00");
            dueDateSummaryTextView.setText("Usuario no válido.");
            return;
        }

        // Reemplazamos las llamadas síncronas por la llamada asíncrona al Manager
        firestoreManager.getTenantContractDetails(currentUserId, new TenantContractCallback() {
            @Override
            public void onContractLoaded(double rentAmount, int paymentDay) {
                // Éxito: Los datos han llegado
                if (rentAmount > 0) {
                    amountDueTextView.setText(CURRENCY_FORMAT.format(rentAmount));

                    // Asumimos que getNextDueDateString se reescribe o se usa la lógica de InquilinoHomeActivity
                    // Aquí usamos el valor directo del día de pago:
                    String dueDate = String.format(Locale.getDefault(), "Día %02d de cada mes", paymentDay);

                    dueDateSummaryTextView.setText("Vence el " + dueDate);
                    btnConfirmPayment.setEnabled(true);
                } else {
                    amountDueTextView.setText("S/ 0.00");
                    dueDateSummaryTextView.setText("No hay renta pendiente.");
                    btnConfirmPayment.setEnabled(false);
                }
            }

            @Override
            public void onFailure(Exception e) {
                // Error de conexión o de Firebase
                amountDueTextView.setText("S/ Error");
                dueDateSummaryTextView.setText("Error al cargar datos.");
                btnConfirmPayment.setEnabled(false);
                Toast.makeText(PaymentActivity.this, "Error de conexión al cargar el pago.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 8. Lógica para registrar la solicitud de pago (usando el método ya migrado: recordPaymentRequest).
     */
    // 1. Método principal: Busca la habitación y luego inicia el registro
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void recordPaymentRequest() {
        if (currentUserId.equals("-1")) {
            Toast.makeText(this, "Error: Usuario no identificado.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Primero obtenemos el monto para validarlo antes de llamar a la base de datos
        double amount = 0.0;
        try {
            String amountStr = amountDueTextView.getText().toString()
                    .replace("S/ ", "")
                    .replace(",", "")
                    .trim();
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Error: Monto de pago inválido.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0) {
            Toast.makeText(this, "No se puede registrar un pago de 0.", Toast.LENGTH_SHORT).show();
            return;
        }

        final double finalAmount = amount;

        // AHORA: Buscamos el ID real de la habitación en Firestore
        // (Asegúrate de haber agregado getRoomIdByTenantId en tu FirestoreManager como te mostré antes)
        firestoreManager.getRoomIdByTenantId(currentUserId, new FirestoreManager.FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String roomId, String userRole) {
                if (exists && roomId != null) {
                    // ¡Éxito! Tenemos el ID real (roomId), procedemos a registrar
                    performPaymentRecording(roomId, finalAmount);
                } else {
                    Toast.makeText(PaymentActivity.this, "Error: No se encontró un contrato de habitación activo.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onUserRegistered(boolean success) {}
            @Override
            public void onSuccess(boolean success) {}

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(PaymentActivity.this, "Error de red al buscar habitación: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 2. Método auxiliar: Registra el pago usando el ID de habitación real
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void performPaymentRecording(String realRoomId, double amount) {
        // Llamada final para guardar el pago en la colección payment_requests
        firestoreManager.recordPaymentRequest(currentUserId, realRoomId, amount, new FirestoreManager.FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                Toast.makeText(PaymentActivity.this, "Solicitud de pago registrada. Esperando confirmación.", Toast.LENGTH_LONG).show();
                finish(); // Cierra la pantalla y vuelve al Home
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(PaymentActivity.this, "Error al enviar solicitud: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

}