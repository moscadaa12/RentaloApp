package com.example.rentalofinal;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.PropertiesCallback;
import com.example.rentalofinal.PropertyAdapter.OnPropertyClickListener;

public class MisPropiedadesActivity extends AppCompatActivity {

    private FirestoreManager firestoreManager;
    private RecyclerView recyclerView;
    private PropertyAdapter adapter;

    // 🛑 CAMBIO: Usamos View para controlar todo el layout de estado vacío (Icono + Texto)
    private View emptyStateLayout;

    private String currentUserId = "-1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_propiedades);

        // Inicialización
        firestoreManager = new FirestoreManager();

        // 1. Enlazar Vistas con los NUEVOS IDs del XML
        recyclerView = findViewById(R.id.recycler_view_mis_propiedades);
        emptyStateLayout = findViewById(R.id.layout_empty_state);
        FloatingActionButton fabAddProperty = findViewById(R.id.fab_add_property);

        // Configurar Insets para pantalla completa
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 2. Obtener el ID del usuario
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            currentUserId = extras.getString("USER_ID");
        }
        if (currentUserId == null) currentUserId = "-1";

        // 3. Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 4. Listener del Botón Flotante (FAB)
        fabAddProperty.setOnClickListener(v -> {
            Intent intent = new Intent(MisPropiedadesActivity.this, AddPropertyActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });

        // Cargar datos
        loadProperties();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProperties();
    }

    private void loadProperties() {
        if (currentUserId.equals("-1")) {
            Toast.makeText(this, "Error: Usuario no identificado.", Toast.LENGTH_SHORT).show();
            return;
        }

        firestoreManager.getPropertiesByUser(currentUserId, new PropertiesCallback() {
            @Override
            public void onPropertiesLoaded(ArrayList<Property> properties) {
                if (properties.isEmpty()) {
                    // 🛑 MOSTRAR ESTADO VACÍO (Layout completo)
                    emptyStateLayout.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    // 🛑 MOSTRAR LISTA
                    emptyStateLayout.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);

                    adapter = new PropertyAdapter(properties, new OnPropertyClickListener() {
                        @Override
                        public void onPropertyClick(Property item) {
                            // Navegar a detalles
                            Intent intent = new Intent(MisPropiedadesActivity.this, PropertyDetailsActivity.class);
                            intent.putExtra("PROPERTY_ID", item.getId());
                            intent.putExtra("PROPERTY_NAME", item.getName());
                            startActivity(intent);
                        }
                    });
                    recyclerView.setAdapter(adapter);
                }
            }

            @Override
            public void onCountLoaded(int count) {} // No usado aquí

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar propiedades: " + e.getMessage());
                // En caso de error, mostramos el estado vacío por defecto
                emptyStateLayout.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                Toast.makeText(MisPropiedadesActivity.this, "Error de conexión.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}