package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import android.util.Log;
import android.widget.Toast;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.TenantPaymentsCallback;


public class TenantCalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private RecyclerView recyclerView;
    private TextView detailTitle;
    private TenantPaymentAdapter paymentAdapter;

    // 1. 🛑 REEMPLAZO: Usamos FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private String currentTenantId = "-1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tenant_calendar);

        // Inicializar FirestoreManager
        firestoreManager = new FirestoreManager();

        // 🚨 Configurar la Toolbar (se mantiene)
        Toolbar toolbar = findViewById(R.id.toolbar_calendar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // Inicializar vistas
        calendarView = findViewById(R.id.calendar_view);
        recyclerView = findViewById(R.id.recycler_view_payments);
        detailTitle = findViewById(R.id.text_detail_section_title);

        // 2. RECUPERAR EL ID DEL INQUILINO (CRÍTICO: ahora es String)
        currentTenantId = getIntent().getStringExtra("TENANT_ID");
        if (currentTenantId == null) currentTenantId = "-1";

        // Configurar RecyclerView
        paymentAdapter = new TenantPaymentAdapter(this, new ArrayList<TenantPaymentDetail>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(paymentAdapter);

        // Obtener la fecha actual y cargar los detalles para ese día
        Calendar today = Calendar.getInstance();
        int currentDayOfMonth = today.get(Calendar.DAY_OF_MONTH);
        long currentMillis = today.getTimeInMillis();
        updateDetailTitle(currentMillis);

        // 3. Cargar datos o mostrar error
        if (!currentTenantId.equals("-1")) {
            loadPaymentDetails(currentDayOfMonth, currentTenantId);
        } else {
            detailTitle.setText("Error: Inquilino no identificado. Por favor, reinicie la sesión.");
        }


        // 4. Manejador de eventos del calendario (se mantiene)
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(year, month, dayOfMonth);

                updateDetailTitle(selectedDate.getTimeInMillis());

                // 5. Usar la variable de instancia (currentTenantId) para cargar datos
                if (!currentTenantId.equals("-1")) {
                    loadPaymentDetails(dayOfMonth, currentTenantId);
                } else {
                    paymentAdapter.updatePayments(new ArrayList<TenantPaymentDetail>());
                }
            }
        });
    }

    /**
     * Actualiza el título de la sección de detalles con la fecha seleccionada.
     */
    private void updateDetailTitle(long dateInMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd 'de' MMMM yyyy", new Locale("es", "ES"));
        String formattedDate = sdf.format(dateInMillis);

        detailTitle.setText(String.format("Pagos Programados para el %s", formattedDate));
    }

    /**
     * 6. 🛑 REEMPLAZO CRÍTICO: Carga los detalles de pago para un día específico del mes desde Firestore.
     */
    private void loadPaymentDetails(int dayOfMonth, String tenantId) {

        // Llamada asíncrona al Manager
        firestoreManager.getPaymentsOwedByTenant(dayOfMonth, tenantId, new TenantPaymentsCallback() {
            @Override
            public void onPaymentsLoaded(ArrayList<TenantPaymentDetail> paymentsOwed) {

                // Si la lista está vacía, puedes mostrar un Toast o un mensaje en la UI
                if (paymentsOwed.isEmpty()) {
                    Toast.makeText(TenantCalendarActivity.this, "No hay pagos programados para el día " + dayOfMonth + ".", Toast.LENGTH_SHORT).show();
                }

                // Actualiza el adaptador de la lista
                paymentAdapter.updatePayments(paymentsOwed);
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar pagos del inquilino: " + e.getMessage());
                Toast.makeText(TenantCalendarActivity.this, "Error de conexión al calendario.", Toast.LENGTH_SHORT).show();
                paymentAdapter.updatePayments(new ArrayList<TenantPaymentDetail>());
            }
        });
    }
}