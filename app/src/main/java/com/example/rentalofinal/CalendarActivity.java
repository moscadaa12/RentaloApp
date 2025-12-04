package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.util.Log;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.PaymentDaysCallback;
import com.example.rentalofinal.FirestoreManager.DebtorsCallback;


public class CalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private FirestoreManager firestoreManager; // 🛑 REEMPLAZO
    private TextView detailHeader;
    private RecyclerView recyclerViewPayments;
    private PaymentAdapter paymentAdapter; // Asumo que ya migraste PaymentAdapter
    private final SimpleDateFormat headerDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private String currentUserId = "-1"; // 🛑 AJUSTE DE TIPO: ID del usuario logueado (String)
    private ArrayList<Integer> activePaymentDays; // Días de pago activos


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        // 1. Inicialización de Helper y Vistas
        firestoreManager = new FirestoreManager(); // Inicialización
        calendarView = findViewById(R.id.calendar_view);
        detailHeader = findViewById(R.id.text_detail_header);
        recyclerViewPayments = findViewById(R.id.recycler_view_payments);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // RECUPERAR EL ID DEL PROPIETARIO/INQUILINO
        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null) currentUserId = "-1";


        if (currentUserId.equals("-1")) {
            Toast.makeText(this, "Error: Usuario no identificado. No se pueden cargar pagos.", Toast.LENGTH_LONG).show();
        }

        // 2. Configurar RecyclerView y su Adaptador
        recyclerViewPayments.setLayoutManager(new LinearLayoutManager(this));
        paymentAdapter = new PaymentAdapter(this, new ArrayList<Debtor>());
        recyclerViewPayments.setAdapter(paymentAdapter);

        // 3. 🛑 Cargar Días de Pago Programados (Asíncrono)
        loadActivePaymentDays();

        // 4. Cargar detalles para el día de hoy al iniciar (Depende del resultado de activePaymentDays)
        loadPaymentDetails(new Date());

        // 5. Listener nativo: Cuando el usuario selecciona una fecha
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month, dayOfMonth);

                loadPaymentDetails(calendar.getTime());
            }
        });
    }

    /**
     * 🛑 NUEVO: Carga la lista de días de pago activos del dueño.
     */
    private void loadActivePaymentDays() {
        if (currentUserId.equals("-1")) return;

        firestoreManager.getActivePaymentDays(currentUserId, new PaymentDaysCallback() {
            @Override
            public void onDaysLoaded(ArrayList<Integer> days) {
                activePaymentDays = days;
                // La UI se refrescará con la llamada a loadPaymentDetails(new Date()) en onCreate.
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar días de pago activos: " + e.getMessage());
                activePaymentDays = null;
            }
        });
    }

    /**
     * 🛑 REEMPLAZO CRÍTICO: Consulta la DB para obtener los deudores para el día.
     */
    private void loadPaymentDetails(Date selectedDate) {
        if (currentUserId.equals("-1")) {
            detailHeader.setText("Error: Usuario no válido.");
            paymentAdapter.updateDebtors(new ArrayList<Debtor>());
            return;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(selectedDate);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);
        String formattedDate = headerDateFormat.format(selectedDate);


        // 1. Consulta Asíncrona para obtener los deudores
        firestoreManager.getPaymentsForDay(dayOfMonth, currentUserId, new DebtorsCallback() {
            @Override
            public void onDebtorsLoaded(ArrayList<Debtor> paymentsDue) {

                // 2. Lógica de Mensaje y Actualización de Lista
                if (!paymentsDue.isEmpty()) {

                    // Mostrar el primer elemento (para obtener el monto y nombre del dueño, aunque el ownerName ahora es N/A)
                    Debtor paymentDetails = paymentsDue.get(0);
                    String monto = String.format(Locale.getDefault(), "S/ %.2f", paymentDetails.getAmount());

                    detailHeader.setText("¡PAGOS PENDIENTES! (" + formattedDate + ")");

                    // Actualizar el adaptador con la nueva lista de deudores
                    paymentAdapter.updateDebtors(paymentsDue);

                } else {
                    // NO HAY PAGOS O NO ES DÍA DE PAGO PROGRAMADO

                    // Verificamos si el día seleccionado DEBERÍA tener pagos (si activePaymentDays se cargó)
                    if (activePaymentDays != null && activePaymentDays.contains(dayOfMonth)) {
                        detailHeader.setText("Día " + formattedDate + ": Sin registros para hoy.");
                    } else {
                        detailHeader.setText("Día " + formattedDate + ": Sin pagos programados.");
                    }

                    // Limpiar la lista mostrada
                    paymentAdapter.updateDebtors(new ArrayList<Debtor>());
                }
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar deudores: " + e.getMessage());
                detailHeader.setText("Día " + formattedDate + ": Error de conexión.");
                paymentAdapter.updateDebtors(new ArrayList<Debtor>());
                Toast.makeText(CalendarActivity.this, "Error de conexión al calendario.", Toast.LENGTH_LONG).show();
            }
        });
    }
}