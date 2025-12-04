package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.TenantContractCallback;


public class InquilinoHomeActivity extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: Cambiamos long a String y DatabaseHelper a FirestoreManager
    private String currentUserId = "-1";
    private FirestoreManager firestoreManager;

    // ... (otras vistas y variables se mantienen) ...
    private TextView greetingTextView;
    private Button btnBuscarCuartos;
    private TextView dueDateTextView;
    private BottomNavigationView bottomNavigationView;
    private CardView cardRentalStatus;

    // Variables para almacenar datos del contrato
    private int effectivePaymentDay = -1;
    private double currentRentAmount = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inquilino_home);

        // 2. Inicialización de FirestoreManager
        firestoreManager = new FirestoreManager();

        // 3. Inicialización de Vistas (Se mantiene)
        greetingTextView = findViewById(R.id.text_greeting_inquilino);
        bottomNavigationView = findViewById(R.id.bottom_navigation_inquilino);
        btnBuscarCuartos = findViewById(R.id.btn_buscar_cuartos);
        dueDateTextView = findViewById(R.id.text_due_date);
        cardRentalStatus = findViewById(R.id.card_rental_status);

        // Configuración de Insets (Se mantiene)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_inquilino_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 4. Obtener el ID del inquilino logueado
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            // 🛑 AJUSTE DE TIPO: Leemos el ID como String
            currentUserId = extras.getString("USER_ID", "-1");

            String userName = extras.getString("USER_NAME"); // Asumiendo que aún se pasa el nombre

            if (userName != null && !userName.isEmpty()) {
                greetingTextView.setText("Hola, " + userName);
            } else {
                greetingTextView.setText("Hola, Inquilino");
            }
        } else {
            greetingTextView.setText("Hola, Inquilino");
            currentUserId = "-1";
        }

        // 5. Cargar y guardar el estado de la renta (Ahora Asíncrono)
        loadRentalStatus();

        // 6. Listeners (Se mantienen, solo asegúrate de que el Intent use el ID String)

        if (btnBuscarCuartos != null) {
            btnBuscarCuartos.setOnClickListener(v -> {
                Intent searchIntent = new Intent(InquilinoHomeActivity.this, SearchActivity.class);
                searchIntent.putExtra("USER_ID", currentUserId); // Pasar String ID
                startActivity(searchIntent);
            });
        }

        if (cardRentalStatus != null) {
            cardRentalStatus.setOnClickListener(v -> {
                // Solo navegamos si tenemos un monto y un día de pago válidos
                if (currentRentAmount > 0.0 && effectivePaymentDay != -1) {
                    Intent paymentIntent = new Intent(InquilinoHomeActivity.this, PaymentActivity.class);
                    paymentIntent.putExtra("USER_ID", currentUserId);
                    paymentIntent.putExtra("RENT_AMOUNT", currentRentAmount);
                    paymentIntent.putExtra("PAYMENT_DAY", effectivePaymentDay);
                    startActivity(paymentIntent);
                } else {
                    Toast.makeText(this, "No tienes un contrato de renta activo.", Toast.LENGTH_LONG).show();
                }
            });
        }

        // 7. Configuración de la barra de navegación inferior (Se mantiene)
        bottomNavigationView.setSelectedItemId(R.id.nav_home_inquilino);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home_inquilino) {
                return true;
            } else if (itemId == R.id.nav_calendar_inquilino) {
                Intent intent = new Intent(InquilinoHomeActivity.this, TenantCalendarActivity.class);
                intent.putExtra("TENANT_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_profile_inquilino) {
                Intent intent = new Intent(InquilinoHomeActivity.this, ProfileActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat_inquilino) {
                Intent notificationIntent = new Intent(InquilinoHomeActivity.this, NotificationActivity.class);
                notificationIntent.putExtra("USER_ID", currentUserId);
                startActivity(notificationIntent);
                return true;
            }
            return false;
        });
    }

    // ---------------------------------------------------------------------
    // 8. 🛑 REEMPLAZO CRÍTICO: loadRentalStatus ahora es asíncrono
    // ---------------------------------------------------------------------

    private void loadRentalStatus() {
        if (currentUserId.equals("-1")) {
            dueDateTextView.setText("Usuario no identificado.");
            return;
        }

        // 9. Llamada Asíncrona a Firebase
        firestoreManager.getTenantContractDetails(currentUserId, new TenantContractCallback() {
            @Override
            public void onContractLoaded(double rentAmount, int paymentDay) {
                // Éxito: Los datos han llegado
                currentRentAmount = rentAmount;
                effectivePaymentDay = paymentDay;

                if (currentRentAmount > 0.0 && effectivePaymentDay != -1) {
                    // 10. Actualizar la interfaz de usuario con la lógica de fecha
                    updateUIWithDueDate(effectivePaymentDay);
                } else {
                    // Contrato no encontrado o renta 0.0 (equivalente a ROOM_COL_6 = -1 en SQLite)
                    dueDateTextView.setText("No hay contrato activo.");
                    Toast.makeText(InquilinoHomeActivity.this, "Actualmente no tienes una habitación asignada.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                // Error de conexión o de Firebase
                dueDateTextView.setText("Error al cargar estado de renta.");
                Log.e("Firebase", "Error cargando contrato: " + e.getMessage());
                Toast.makeText(InquilinoHomeActivity.this, "Error de conexión.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Lógica de cálculo de fecha (extraída del método original para ser llamada en el callback)
     */
    private void updateUIWithDueDate(int targetDay) {

        try {
            // Guardamos el día de pago efectivo en la variable de clase
            effectivePaymentDay = (targetDay < 1 || targetDay > 31) ? 5 : targetDay;

            LocalDate today = LocalDate.now();
            LocalDate nextDueDate;

            int currentDay = today.getDayOfMonth();
            int currentMonth = today.getMonthValue();
            int currentYear = today.getYear();

            try {
                if (currentDay <= targetDay) {
                    nextDueDate = LocalDate.of(currentYear, currentMonth, targetDay);
                } else {
                    nextDueDate = LocalDate.of(currentYear, currentMonth, targetDay).plusMonths(1);
                }
            } catch (java.time.DateTimeException e) {
                // Manejar meses con menos días (ej. febrero 30)
                nextDueDate = LocalDate.of(currentYear, currentMonth, 1).plusMonths(1).withDayOfMonth(targetDay > 28 ? 1 : targetDay);
            }

            long daysRemaining = ChronoUnit.DAYS.between(today, nextDueDate);

            String dateText;
            if (daysRemaining > 1) {
                dateText = daysRemaining + " Días (Día " + targetDay + " de cada mes)";
            } else if (daysRemaining == 1) {
                dateText = "Mañana (Día " + targetDay + " de cada mes)";
            } else if (daysRemaining == 0) {
                dateText = "¡HOY! Pagar Ahora (Día " + targetDay + " de cada mes)";
            } else {
                dateText = "VENCIDO - Contactar a Propietario";
            }

            dueDateTextView.setText(dateText);

        } catch (Exception e) {
            dueDateTextView.setText("Error al cargar estado de renta.");
            Log.e("DUEDATE", "Error en cálculo de fecha: " + e.getMessage());
        }
    }
}