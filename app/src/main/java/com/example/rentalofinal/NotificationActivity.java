package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import android.view.View;
import android.util.Log;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.NotificationCallback;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;


public class NotificationActivity extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private String currentUserId = "-1";

    private TextView titleTextView, messageTextView;
    private ImageView statusIcon;
    private MaterialButton closeButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        // Inicialización
        firestoreManager = new FirestoreManager();

        // 🛑 AJUSTE DE TIPO: Leemos el ID como String
        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null) currentUserId = "-1";

        Toolbar toolbar = findViewById(R.id.toolbar_notification);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Notificación");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Inicializar vistas
        titleTextView = findViewById(R.id.text_status_title);
        messageTextView = findViewById(R.id.text_notification_message);
        statusIcon = findViewById(R.id.icon_status);
        closeButton = findViewById(R.id.btn_close_notification);

        // 1. Cargar y Mostrar el Mensaje (Ahora asíncrono)
        loadNotificationStatus();

        // 2. Listener para cerrar
        closeButton.setOnClickListener(v -> {
            finish();
        });
    }

    /**
     * 4. 🛑 REEMPLAZO CRÍTICO: Carga y Muestra el estado desde Firestore.
     */
    private void loadNotificationStatus() {
        if (currentUserId.equals("-1")) {
            titleTextView.setText("Error de Usuario");
            messageTextView.setText("ID de usuario no válido.");
            statusIcon.setVisibility(View.GONE);
            return;
        }

        // Reemplazamos la llamada síncrona por la asíncrona a Firestore
        firestoreManager.getNotificationMessage(currentUserId, new NotificationCallback() {
            @Override
            public void onMessageLoaded(String notificationMessage) {
                // Mensaje cargado, ahora actualizamos la UI y limpiamos el mensaje en la DB.
                updateUI(notificationMessage);

                // 5. LIMPIAR LA NOTIFICACIÓN después de mostrarla
                if (notificationMessage != null && !notificationMessage.isEmpty()) {
                    clearNotificationAfterDisplay();
                }
            }

            @Override
            public void onFailure(Exception e) {
                // Manejar error de lectura
                titleTextView.setText("Error de Conexión");
                messageTextView.setText("No se pudieron cargar las notificaciones.");
                statusIcon.setVisibility(View.GONE);
                Log.e("Firebase", "Error al cargar notif: " + e.getMessage());
            }
        });
    }

    /**
     * Lógica para actualizar las vistas con el mensaje.
     */
    private void updateUI(String notificationMessage) {
        String statusText;
        int color;

        if (notificationMessage == null || notificationMessage.isEmpty()) {
            titleTextView.setText("Sin Mensajes Pendientes");
            messageTextView.setText("No hay actualizaciones sobre tus solicitudes de pago.");
            color = ContextCompat.getColor(this, R.color.gray_neutral);
            statusIcon.setVisibility(View.GONE);
            titleTextView.setTextColor(color);
            return;
        }

        statusIcon.setVisibility(View.VISIBLE);

        if (notificationMessage.contains("ACEPTADA") || notificationMessage.contains("confirmada")) {
            statusText = "¡Solicitud Aceptada! 🎉";
            color = ContextCompat.getColor(this, R.color.green_success);

        } else if (notificationMessage.contains("RECHAZADA")) {
            statusText = "Solicitud Rechazada ❌";
            color = ContextCompat.getColor(this, R.color.red_error);

        } else {
            statusText = "Mensaje Nuevo";
            color = ContextCompat.getColor(this, R.color.blue_info);
        }

        // Aplicar a la interfaz
        titleTextView.setText(statusText);
        messageTextView.setText(notificationMessage);
        titleTextView.setTextColor(color);
        statusIcon.setColorFilter(color);
    }

    /**
     * Limpia el campo 'notifMessage' en Firestore.
     */
    private void clearNotificationAfterDisplay() {
        firestoreManager.clearNotificationMessage(currentUserId, new FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                if (!success) {
                    // Si falla la limpieza, mostramos un log (no un Toast al usuario)
                    Log.w("Firebase", "Fallo al limpiar la notificación en Firestore.");
                }
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al intentar limpiar la notificación: " + e.getMessage());
            }
        });
    }
}