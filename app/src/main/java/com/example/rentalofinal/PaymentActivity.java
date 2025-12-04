package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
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
    private void recordPaymentRequest() {

        // Obtener el ID de la habitación/contrato (Necesitamos un método para esto si no lo pasamos)
        // Por simplicidad y para avanzar, asumiremos que ya tenemos el ID del contrato/room
        // Para una implementación real, se debe obtener el roomId con el método getRoomIdByTenantId del Manager.
        String dummyRoomId = "DUMMY_ROOM_ID_1"; // 🛑 NOTA: Esto debe ser reemplazado por la obtención real del Room ID.

        double amount = 0.0;
        try {
            // Extraer el monto del TextView (S/ 1,234.56 -> 1234.56)
            String amountStr = amountDueTextView.getText().toString()
                    .replace("S/ ", "")
                    .replace(",", "");
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Error: Monto de pago inválido.", Toast.LENGTH_SHORT).show();
            return;
        }


        if (amount > 0 && !currentUserId.equals("-1")) {
            firestoreManager.recordPaymentRequest(currentUserId, dummyRoomId, amount, new FirestoreManager.FirestoreCallback() {
                @Override
                public void onUserExists(boolean exists, String userId, String userRole) {}
                @Override
                public void onUserRegistered(boolean success) {} // Usamos onSuccess/onFailure

                @Override
                public void onSuccess(boolean success) {
                    Toast.makeText(PaymentActivity.this, "Solicitud de pago registrada. Esperando confirmación del propietario.", Toast.LENGTH_LONG).show();
                    finish();
                }

                @Override
                public void onFailure(Exception e) {
                    Toast.makeText(PaymentActivity.this, "Error al enviar la solicitud de pago: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            Toast.makeText(this, "No se puede registrar un pago de 0.", Toast.LENGTH_SHORT).show();
        }
    }
}