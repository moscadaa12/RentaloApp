package com.example.rentalofinal; // <-- Usando tu paquete de destino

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
import com.example.rentalofinal.FirestoreManager.TenantDetailsCallback;
// Asumimos que TenantAdapter y TenantDetail están en com.example.rentalofinal


public class VerInquilinosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TenantAdapter adapter;
    private FirestoreManager firestoreManager;
    private TextView textNoTenants;
    private String ownerId = "-1"; // Declaración de la variable para el ID del Propietario (String)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_inquilinos);

        // 1. Inicialización de Helper y Vistas
        firestoreManager = new FirestoreManager();
        recyclerView = findViewById(R.id.recycler_view_tenants);
        textNoTenants = findViewById(R.id.text_no_tenants);

        // 2. Obtener el ID del Propietario Logueado (String)
        ownerId = getIntent().getStringExtra("USER_ID");
        if (ownerId == null) ownerId = "-1";

        // Configuración de la barra de título (Se mantiene)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Lista de Inquilinos");
        }

        // 3. Configuración inicial del RecyclerView
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            loadTenants();
        } else {
            Toast.makeText(this, "ERROR: El RecyclerView no fue encontrado.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 4. 🛑 MÉTODO MIGRADO: Consulta la base de datos de Firestore para obtener inquilinos.
     */
    private void loadTenants() {
        // Verificar si el ID del dueño es válido
        if (ownerId.equals("-1")) {
            Toast.makeText(this, "Error: Propietario no identificado (ID = -1).", Toast.LENGTH_LONG).show();
            if (textNoTenants != null) textNoTenants.setVisibility(View.VISIBLE);
            return;
        }
        Log.d("DEBUG", "Buscando inquilinos para Owner ID: " + ownerId);

        // Reemplazamos la llamada síncrona por la asíncrona a Firestore
        firestoreManager.getOccupiedTenantsByOwner(ownerId, new TenantDetailsCallback() {
            @Override
            public void onTenantDetailsLoaded(ArrayList<TenantDetail> tenantList) {
                if (tenantList.isEmpty()) {
                    Toast.makeText(VerInquilinosActivity.this, "Aún no hay inquilinos asignados a ninguna habitación.", Toast.LENGTH_LONG).show();
                    if (textNoTenants != null) textNoTenants.setVisibility(View.VISIBLE);
                    if (recyclerView != null) recyclerView.setVisibility(View.GONE);
                } else {
                    if (textNoTenants != null) textNoTenants.setVisibility(View.GONE);
                    if (recyclerView != null) recyclerView.setVisibility(View.VISIBLE);

                    // Crear el adaptador y enlazarlo
                    adapter = new TenantAdapter(VerInquilinosActivity.this, tenantList);
                    if (recyclerView != null) {
                        recyclerView.setAdapter(adapter);
                    }
                }
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar inquilinos: " + e.getMessage());
                Toast.makeText(VerInquilinosActivity.this, "Error de conexión al cargar la lista de inquilinos.", Toast.LENGTH_LONG).show();
                if (textNoTenants != null) textNoTenants.setVisibility(View.VISIBLE);
            }
        });
    }
}