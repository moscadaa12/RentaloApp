package com.example.rentalofinal; // <-- Tu paquete

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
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
import com.example.rentalofinal.FirestoreManager.UserCallback; // 🛑 IMPORTACIÓN NUEVA

public class InquilinoHomeActivity extends AppCompatActivity {

    private String currentUserId = "-1";
    private FirestoreManager firestoreManager;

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

        // Inicialización de FirestoreManager
        firestoreManager = new FirestoreManager();

        // Inicialización de Vistas
        greetingTextView = findViewById(R.id.text_greeting_inquilino);
        bottomNavigationView = findViewById(R.id.bottom_navigation_inquilino);
        btnBuscarCuartos = findViewById(R.id.btn_buscar_cuartos);
        dueDateTextView = findViewById(R.id.text_due_date);
        cardRentalStatus = findViewById(R.id.card_rental_status);

        // Configuración de Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_inquilino_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Obtener el ID del inquilino logueado
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            currentUserId = extras.getString("USER_ID");
            if (currentUserId == null) currentUserId = "-1";

            // Asignación temporal del nombre si viene en el intent
            String userName = extras.getString("USER_NAME");
            if (userName != null && !userName.isEmpty()) {
                greetingTextView.setText("Hola, " + userName);
            } else {
                greetingTextView.setText("Hola, Inquilino");
            }
        } else {
            greetingTextView.setText("Hola, Inquilino");
            currentUserId = "-1";
        }

        // 🛑 NUEVO: Cargar el nombre real desde la base de datos
        loadUserName();

        // Cargar estado de la renta
        loadRentalStatus();

        // Listeners
        if (btnBuscarCuartos != null) {
            btnBuscarCuartos.setOnClickListener(v -> {
                Intent searchIntent = new Intent(InquilinoHomeActivity.this, SearchActivity.class);
                searchIntent.putExtra("USER_ID", currentUserId);
                startActivity(searchIntent);
            });
        }

        if (cardRentalStatus != null) {
            cardRentalStatus.setOnClickListener(v -> {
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

        // Configuración de la barra de navegación
        bottomNavigationView.setSelectedItemId(R.id.nav_home_inquilino);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home_inquilino) return true;
            else if (itemId == R.id.nav_calendar_inquilino) {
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

    /**
     * 🛑 NUEVO MÉTODO: Obtiene el nombre del usuario desde Firestore y actualiza el saludo.
     */
    private void loadUserName() {
        if (currentUserId.equals("-1")) return;

        firestoreManager.getUserDetailsById(currentUserId, new UserCallback() {
            @Override
            public void onUserLoaded(User user) {
                if (user != null && user.getFullName() != null) {
                    // Actualizamos el texto con el nombre real
                    greetingTextView.setText("Hola, " + user.getFullName());
                }
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar nombre de inquilino: " + e.getMessage());
            }
        });
    }

    private void loadRentalStatus() {
        if (currentUserId.equals("-1")) {
            dueDateTextView.setText("Usuario no identificado.");
            return;
        }

        firestoreManager.getTenantContractDetails(currentUserId, new TenantContractCallback() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onContractLoaded(double rentAmount, int paymentDay) {
                currentRentAmount = rentAmount;
                effectivePaymentDay = paymentDay;

                if (currentRentAmount > 0.0 && effectivePaymentDay != -1) {
                    updateUIWithDueDate(effectivePaymentDay);
                } else {
                    dueDateTextView.setText("No hay contrato activo.");
                }
            }

            @Override
            public void onFailure(Exception e) {
                dueDateTextView.setText("Error al cargar estado.");
                Log.e("Firebase", "Error cargando contrato: " + e.getMessage());
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void updateUIWithDueDate(int targetDay) {
        try {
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
                nextDueDate = LocalDate.of(currentYear, currentMonth, 1).plusMonths(1).withDayOfMonth(targetDay > 28 ? 1 : targetDay);
            }

            long daysRemaining = ChronoUnit.DAYS.between(today, nextDueDate);
            String dateText;
            if (daysRemaining > 1) dateText = daysRemaining + " Días (Día " + targetDay + " de cada mes)";
            else if (daysRemaining == 1) dateText = "Mañana (Día " + targetDay + " de cada mes)";
            else if (daysRemaining == 0) dateText = "¡HOY! Pagar Ahora (Día " + targetDay + " de cada mes)";
            else dateText = "VENCIDO - Contactar a Propietario";

            dueDateTextView.setText(dateText);

        } catch (Exception e) {
            dueDateTextView.setText("Error al calcular fecha.");
        }
    }
}