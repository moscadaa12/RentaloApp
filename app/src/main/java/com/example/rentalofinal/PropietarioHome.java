package com.example.rentalofinal; // <-- Usando el paquete de destino

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale; // Necesario para el formato de moneda

import com.google.android.material.bottomnavigation.BottomNavigationView;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.PropertiesCallback;
import com.example.rentalofinal.FirestoreManager.UserCallback;
import com.example.rentalofinal.FirestoreManager.IncomeCallback; // 🛑 IMPORTACIÓN NUEVA

public class PropietarioHome extends AppCompatActivity {

    private FirestoreManager firestoreManager;
    private TextView propertyCountText;
    private TextView greetingText;
    private TextView incomeText; // 🛑 NUEVA VARIABLE para el texto de ingresos
    private String currentUserId = "-1";
    private View btnReportes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_propietario_home);

        firestoreManager = new FirestoreManager();

        // Referencias a vistas
        greetingText = findViewById(R.id.text_greeting);
        propertyCountText = findViewById(R.id.text_property_count);

        // 🛑 Enlazar el TextView de ingresos (Asegúrate de que este ID "text_monthly_income" exista en tu XML)
        incomeText = findViewById(R.id.text_monthly_income);

        View btnAddProperty = findViewById(R.id.btn_add_propiedad);
        View btnMisPropiedades = findViewById(R.id.btn_mis_propiedades);
        View btnVerInquilinos = findViewById(R.id.btn_ver_inquilinos);
        btnReportes = findViewById(R.id.btn_reportes);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Configuración de Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_propietario_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Obtener ID del usuario
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            currentUserId = extras.getString("USER_ID");
            if (currentUserId == null) currentUserId = "-1";

            // Intentamos poner el nombre temporalmente si viene en el Intent
            String userName = extras.getString("USER_NAME");
            if (userName != null && !userName.isEmpty()) {
                greetingText.setText("Hola, " + userName);
            }
        }

        // Cargas iniciales de datos
        loadUserName();         // Cargar nombre real
        updatePropertyCount();  // Cargar conteo de propiedades
        updateMonthlyIncome();  // 🛑 Cargar ingresos del mes

        // Listeners de navegación
        if (btnAddProperty != null) {
            btnAddProperty.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, AddPropertyActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            });
        }

        if (btnMisPropiedades != null) {
            btnMisPropiedades.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, MisPropiedadesActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            });
        }

        if (btnVerInquilinos != null) {
            btnVerInquilinos.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, VerInquilinosActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            });
        }

        if (btnReportes != null) {
            btnReportes.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, ReportsActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            });
        }

        // Navegación Inferior
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) return true;
            else if (itemId == R.id.nav_calendar) {
                Intent intent = new Intent(PropietarioHome.this, CalendarActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat) {
                Toast.makeText(this, "Navegando a Chat", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(PropietarioHome.this, ProfileActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos al volver a la pantalla (útil si aceptaste pagos en Reportes)
        updatePropertyCount();
        updateMonthlyIncome();
    }

    /**
     * Carga el nombre del usuario desde Firestore y actualiza el saludo.
     */
    private void loadUserName() {
        if (currentUserId.equals("-1")) return;

        firestoreManager.getUserDetailsById(currentUserId, new UserCallback() {
            @Override
            public void onUserLoaded(User user) {
                if (user != null && user.getFullName() != null) {
                    greetingText.setText("Hola, " + user.getFullName());
                }
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar nombre: " + e.getMessage());
            }
        });
    }

    private void updatePropertyCount() {
        if (firestoreManager != null && propertyCountText != null && !currentUserId.equals("-1")) {
            firestoreManager.getPropertyCount(currentUserId, new PropertiesCallback() {
                @Override
                public void onPropertiesLoaded(ArrayList<Property> properties) {}

                @Override
                public void onCountLoaded(int count) {
                    propertyCountText.setText(String.valueOf(count));
                }

                @Override
                public void onFailure(Exception e) {
                    propertyCountText.setText("?");
                }
            });
        } else if (currentUserId.equals("-1")) {
            propertyCountText.setText("0");
        }
    }

    /**
     * 🛑 NUEVO MÉTODO: Calcula y actualiza la tarjeta de Ingresos del Mes.
     */
    private void updateMonthlyIncome() {
        // Verificar si tenemos ID y si el TextView fue encontrado en el XML
        if (currentUserId.equals("-1") || incomeText == null) return;

        // Verificar versión de Android para java.time (Requerido por el Manager)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            firestoreManager.calculateMonthlyIncome(currentUserId, new IncomeCallback() {
                @Override
                public void onIncomeCalculated(double totalAmount) {
                    // Formatear a moneda (ej: S/ 500.00)
                    String formatted = String.format(Locale.getDefault(), "S/ %.2f", totalAmount);
                    incomeText.setText(formatted);
                }

                @Override
                public void onFailure(Exception e) {
                    Log.e("Firebase", "Error calculando ingresos: " + e.getMessage());
                    incomeText.setText("S/ --.--");
                }
            });
        }
    }
}