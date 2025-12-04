package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.ReportsAdapter;
import com.example.rentalofinal.ReportsAdapter.OnValidationListener;
import com.example.rentalofinal.FirestoreManager.PaymentRequestsCallback;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;


public class ReportsActivity extends AppCompatActivity implements OnValidationListener {

    private RecyclerView recyclerView;
    private TextView pendingCountTextView;
    private TextView noReportsTextView;

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private ReportsAdapter adapter;
    private String currentOwnerId = "-1"; // ID del propietario (String)

    // 🚨 CONSTANTES DE PRUEBA: Usamos IDs String
    private static final String TEST_OWNER_ID = "1";
    // ... (otras IDs de prueba, si es necesario) ...


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_reports);

        firestoreManager = new FirestoreManager(); // Inicialización

        // Obtenemos el ID del propietario (currentOwnerId)
        currentOwnerId = getIntent().getStringExtra("USER_ID");
        if (currentOwnerId == null) currentOwnerId = "-1";

        // 🚨 BLOQUE DE PRUEBA TEMPORAL: ELIMINAR CUANDO SE USE DATA REAL
        if (currentOwnerId.equals(TEST_OWNER_ID)) {
            // insertTestDataForDebugging(); // Se elimina la llamada a SQLite
        }
        // ----------------------------------------------------------------------------------

        // 2. Inicialización de Vistas (Se mantiene)
        recyclerView = findViewById(R.id.recycler_view_reports);
        pendingCountTextView = findViewById(R.id.text_pending_count);
        noReportsTextView = findViewById(R.id.text_no_reports);

        Toolbar toolbar = findViewById(R.id.toolbar_reports);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reportes de Pagos Pendientes");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // 3. Configurar RecyclerView
        adapter = new ReportsAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // 4. Cargar datos
        loadPendingRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (firestoreManager != null) {
            loadPendingRequests();
        }
    }

    // ----------------------------------------------------------------------------------
    // LÓGICA DE CARGA DE REPORTES (Asíncrona)
    // ----------------------------------------------------------------------------------

    private void loadPendingRequests() {
        if (currentOwnerId.equals("-1")) {
            Toast.makeText(this, "Error: Propietario no identificado. No se pueden cargar reportes.", Toast.LENGTH_LONG).show();
            pendingCountTextView.setText("Error al cargar.");
            return;
        }

        // 🛑 REEMPLAZO CRÍTICO: Llamada asíncrona a Firestore
        firestoreManager.getPendingPaymentRequests(currentOwnerId, new PaymentRequestsCallback() {
            @Override
            public void onRequestsLoaded(ArrayList<PaymentRequest> requests) {
                adapter.updateData(requests);

                int count = requests.size();
                pendingCountTextView.setText(String.format("Tienes %d solicitudes de pago pendientes.", count));

                if (count == 0) {
                    recyclerView.setVisibility(View.GONE);
                    noReportsTextView.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    noReportsTextView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error cargando reportes: " + e.getMessage());
                Toast.makeText(ReportsActivity.this, "Error al cargar reportes.", Toast.LENGTH_LONG).show();
                pendingCountTextView.setText("Error al cargar.");
            }
        });
    }

    // ----------------------------------------------------------------------------------
    // IMPLEMENTACIÓN DE LA INTERFAZ REPORTSADAPTER.OnValidationListener (Transacciones)
    // ----------------------------------------------------------------------------------

    // ----------------------------------------------------------------------------------
    // IMPLEMENTACIÓN DE LA INTERFAZ REPORTSADAPTER.OnValidationListener
    // ----------------------------------------------------------------------------------

    @Override
    public void onAcceptPayment(String requestId, String roomId, String tenantId, double amount) {

        // 1. Mensaje personalizado para el inquilino
        String message = "Tu pago de S/ " + amount + " ha sido ACEPTADO y confirmado.";

        // 2. Llamada al método combinado (Actualizar + Notificar)
        firestoreManager.updatePaymentRequestAndNotify(requestId, tenantId, "ACEPTADO", message, new FirestoreManager.FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                Toast.makeText(ReportsActivity.this, "Pago aceptado y notificación enviada.", Toast.LENGTH_SHORT).show();
                loadPendingRequests(); // Recargar la lista para quitar el ítem
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al procesar aceptación: " + e.getMessage());
                Toast.makeText(ReportsActivity.this, "Error al procesar la solicitud.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRejectPayment(String requestId, String tenantId) { // 🛑 Ahora recibe tenantId gracias al cambio en el Adapter

        // 1. Mensaje personalizado para el inquilino
        String message = "Tu solicitud de pago fue RECHAZADA. Por favor contacta al propietario.";

        // 2. Llamada al método combinado
        firestoreManager.updatePaymentRequestAndNotify(requestId, tenantId, "RECHAZADO", message, new FirestoreManager.FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                Toast.makeText(ReportsActivity.this, "Pago rechazado y notificación enviada.", Toast.LENGTH_SHORT).show();
                loadPendingRequests(); // Recargar la lista
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al procesar rechazo: " + e.getMessage());
                Toast.makeText(ReportsActivity.this, "Error al procesar la solicitud.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}