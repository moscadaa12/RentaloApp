package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.PropertiesCallback;
// Importación de las interfaces y modelos que ya migramos
import com.example.rentalofinal.PropertyAdapter.OnPropertyClickListener;
import com.example.rentalofinal.Property; // POJO migrado

public class MisPropiedadesActivity extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private RecyclerView recyclerView;
    private PropertyAdapter adapter;
    private TextView textNoProperties;
    private String currentUserId = "-1"; // ID del usuario logueado (String)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_propiedades);

        // Inicialización
        firestoreManager = new FirestoreManager();
        recyclerView = findViewById(R.id.recycler_view_properties);
        textNoProperties = findViewById(R.id.text_no_properties);

        // 2. Obtener el ID del usuario (Ahora es String)
        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null) currentUserId = "-1";

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Cargamos las propiedades cuando la Activity se crea/re-anuda
        loadProperties();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar la lista si volvemos de otra actividad (ej. AddPropertyActivity)
        loadProperties();
    }

    /**
     * 3. 🛑 REEMPLAZO CRÍTICO: Consulta la base de datos de Firestore y actualiza la lista.
     */
    private void loadProperties() {
        if (currentUserId.equals("-1")) {
            textNoProperties.setText("Error: ID de usuario no válido.");
            textNoProperties.setVisibility(View.VISIBLE);
            return;
        }

        // Reemplazamos la llamada síncrona a dbHelper.getPropertiesByUser
        firestoreManager.getPropertiesByUser(currentUserId, new PropertiesCallback() {
            @Override
            public void onPropertiesLoaded(ArrayList<Property> properties) {
                if (properties.isEmpty()) {
                    textNoProperties.setText("Aún no tienes propiedades registradas.");
                    textNoProperties.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    textNoProperties.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);

                    // 4. Crear el adaptador y manejar el clic en cada propiedad
                    adapter = new PropertyAdapter(properties, new OnPropertyClickListener() {
                        @Override
                        public void onPropertyClick(Property item) { // Usamos el POJO Property
                            // LÓGICA DE NAVEGACIÓN: Abre PropertyDetailsActivity

                            Intent intent = new Intent(MisPropiedadesActivity.this, PropertyDetailsActivity.class);

                            // Pasar el ID de la propiedad seleccionada y el nombre al Intent
                            // 🛑 IMPORTANTE: item.id ahora es item.getId() y es String.
                            intent.putExtra("PROPERTY_ID", item.getId());
                            intent.putExtra("PROPERTY_NAME", item.getName());

                            startActivity(intent);

                            Toast.makeText(MisPropiedadesActivity.this, "Abriendo detalles de: " + item.getName(), Toast.LENGTH_SHORT).show();
                        }
                    });

                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onCountLoaded(int count) {
                // No se usa aquí, pero es obligatorio implementarlo
            }

            @Override
            public void onFailure(Exception e) {
                // Manejar error de conexión/Firebase
                Log.e("Firebase", "Error al cargar propiedades: " + e.getMessage());
                textNoProperties.setText("Error de conexión al cargar propiedades.");
                textNoProperties.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                Toast.makeText(MisPropiedadesActivity.this, "Error al cargar la lista.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}