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
        Log.d("DEBUG_INQUILINOS", "1. Iniciando búsqueda para OwnerID: " + ownerId);

        if (ownerId.equals("-1")) return;

        firestoreManager.getOccupiedTenantsByOwner(ownerId, new FirestoreManager.TenantDetailsCallback() {
            @Override
            public void onTenantDetailsLoaded(ArrayList<TenantDetail> tenantList) {
                // Log para confirmar que llegaron datos
                Log.d("DEBUG_INQUILINOS", "2. Resultados encontrados: " + tenantList.size());

                if (!tenantList.isEmpty()) {
                    // CASO 1: ¡SÍ HAY INQUILINOS!

                    // 1. Ocultar el mensaje de "No hay inquilinos"
                    textNoTenants.setVisibility(View.GONE);

                    // 2. Mostrar la lista
                    recyclerView.setVisibility(View.VISIBLE);

                    // 3. Configurar el adaptador con los datos que llegaron
                    adapter = new TenantAdapter(VerInquilinosActivity.this, tenantList);
                    recyclerView.setAdapter(adapter);

                } else {
                    // CASO 2: LA LISTA ESTÁ VACÍA

                    // 1. Mostrar mensaje de "No hay inquilinos"
                    textNoTenants.setVisibility(View.VISIBLE);

                    // 2. Ocultar la lista
                    recyclerView.setVisibility(View.GONE);

                    Toast.makeText(VerInquilinosActivity.this, "Aún no hay inquilinos asignados.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("DEBUG_INQUILINOS", "FALLO CRÍTICO: " + e.getMessage());
            }
        });
    }
}