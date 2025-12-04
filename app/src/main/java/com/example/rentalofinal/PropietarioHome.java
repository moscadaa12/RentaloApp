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

// Importación necesaria para la barra de navegación inferior
import com.google.android.material.bottomnavigation.BottomNavigationView;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.PropertiesCallback;

public class PropietarioHome extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: Usamos FirestoreManager y ya NO necesitamos DatabaseHelper
    private FirestoreManager firestoreManager;

    private TextView propertyCountText;

    // 2. 🛑 AJUSTE DE TIPO: El ID del usuario ahora es String
    private String currentUserId = "-1";

    private View btnReportes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_propietario_home);

        // 3. INICIALIZACIÓN: Inicializar FirestoreManager
        firestoreManager = new FirestoreManager();

        // Referencias a vistas (se mantienen)
        TextView greetingText = findViewById(R.id.text_greeting);
        propertyCountText = findViewById(R.id.text_property_count);
        View btnAddProperty = findViewById(R.id.btn_add_propiedad);
        View btnMisPropiedades = findViewById(R.id.btn_mis_propiedades);
        View btnVerInquilinos = findViewById(R.id.btn_ver_inquilinos);
        btnReportes = findViewById(R.id.btn_reportes);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Configuración de Insets (se mantiene)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_propietario_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 4. Obtener el ID y Nombre del usuario (CRUCIAL)
        Bundle extras = getIntent().getExtras();

        if (extras != null) {
            // 🛑 AJUSTE DE TIPO: Leemos el ID como String
            String userIdString = extras.getString("USER_ID", "-1");
            currentUserId = userIdString; // Asignar el String ID

            String userName = extras.getString("USER_NAME");

            if (userName != null && !userName.isEmpty()) {
                greetingText.setText("Hola, " + userName);
            } else {
                greetingText.setText("Hola, Propietario");
            }
        } else {
            // Si no hay extras, forzamos un ID no válido.
            greetingText.setText("Hola, Propietario");
            currentUserId = "-1";
        }

        // 🚨 LLAMADA DE PRUEBA: COMENTAR O ELIMINAR insertTestRecords()
        // Ya no es necesario con Firestore si insertaste un usuario real.
        // insertTestRecords();

        // 5. Cargar el conteo de propiedades al iniciar
        updatePropertyCount();

        // 6. Listeners de navegación de la cuadrícula
        // Asegúrate de pasar el ID como STRING a las Activities

        // Botón: Añadir Propiedad
        if (btnAddProperty != null) {
            btnAddProperty.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, AddPropertyActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Pasa String ID
                startActivity(intent);
            });
        }

        // Botón: Mis Propiedades
        if (btnMisPropiedades != null) {
            btnMisPropiedades.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, MisPropiedadesActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Pasar String ID
                startActivity(intent);
            });
        }

        // Botón: Ver Inquilinos
        if (btnVerInquilinos != null) {
            btnVerInquilinos.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, VerInquilinosActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Pasar String ID
                startActivity(intent);
                Toast.makeText(this, "Abriendo lista de inquilinos.", Toast.LENGTH_SHORT).show();
            });
        }

        // Botón: Reportes
        if (btnReportes != null) {
            btnReportes.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, ReportsActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Pasar String ID
                startActivity(intent);
            });
        }

        // 7. Lógica de la Barra de Navegación Inferior (se mantiene)
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_calendar) {
                Intent intent = new Intent(PropietarioHome.this, CalendarActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Pasar String ID
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat) {
                Toast.makeText(this, "Navegando a Chat", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(PropietarioHome.this, ProfileActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Pasar String ID
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargamos el conteo al volver a la Activity
        updatePropertyCount();
    }

    // ----------------------------------------------------------------------------------
    // MÉTODO TEMPORAL DE PRUEBA: DEBE SER ELIMINADO
    // ----------------------------------------------------------------------------------
    private void insertTestRecords() {
        // Log.d("TEST", "Método insertTestRecords ELIMINADO en la migración a Firebase.");
        // ELIMINAR ESTE MÉTODO COMPLETAMENTE una vez que uses la función de registro real.
    }

    /**
     * 8. 🛑 REEMPLAZO CRÍTICO: Consulta la base de datos de Firestore y actualiza el TextView del contador.
     */
    private void updatePropertyCount() {

        // 🚨 IMPORTANTE: Verificar que el ID no sea el valor de placeholder
        if (firestoreManager != null && propertyCountText != null && !currentUserId.equals("-1")) {

            // Reemplazamos: int count = dbHelper.getPropertyCount(currentUserId);
            firestoreManager.getPropertyCount(currentUserId, new PropertiesCallback() {
                @Override
                public void onPropertiesLoaded(ArrayList<Property> properties) {
                    // No se usa en el conteo simple, pero debe ser implementado
                }

                @Override
                public void onCountLoaded(int count) {
                    // 9. Actualizar el TextView en el hilo principal
                    propertyCountText.setText(String.valueOf(count));
                }

                @Override
                public void onFailure(Exception e) {
                    // Manejo de error
                    propertyCountText.setText("?");
                    Log.e("Firebase", "Error al cargar conteo de propiedades: " + e.getMessage());
                    Toast.makeText(PropietarioHome.this, "Error de conexión.", Toast.LENGTH_SHORT).show();
                }
            });

        } else if (currentUserId.equals("-1")) {
            // Caso de error: el ID no se pasó correctamente
            propertyCountText.setText("0");
            Toast.makeText(this, "Error: Usuario no identificado.", Toast.LENGTH_LONG).show();
        }
    }
}