package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;


public class ChangePasswordActivity extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private String currentUserId = "-1";

    private EditText editCurrentPassword, editNewPassword;
    private Button btnConfirmChange;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        // Inicialización
        firestoreManager = new FirestoreManager();

        // 2. Recuperar el ID del usuario (Ahora es String)
        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null || currentUserId.equals("-1")) {
            Toast.makeText(this, "Error: No se pudo cargar el ID de usuario.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 3. Inicializar vistas (Se mantiene)
        editCurrentPassword = findViewById(R.id.edit_current_password);
        editNewPassword = findViewById(R.id.edit_new_password);
        btnConfirmChange = findViewById(R.id.btn_confirm_change);

        // 4. Listener del botón (Se mantiene)
        btnConfirmChange.setOnClickListener(v -> attemptChangePassword());
    }

    /**
     * 5. 🛑 REEMPLAZO CRÍTICO: Intenta cambiar la contraseña usando Firestore (Asíncrono).
     */
    private void attemptChangePassword() {
        String currentPassword = editCurrentPassword.getText().toString();
        String newPassword = editNewPassword.getText().toString();

        // Limpiar errores (Se mantiene)
        editCurrentPassword.setError(null);
        editNewPassword.setError(null);

        boolean cancel = false;

        // Validación de campos (Se mantiene)
        if (currentPassword.isEmpty()) {
            editCurrentPassword.setError("Requerido.");
            cancel = true;
        }

        if (newPassword.isEmpty() || newPassword.length() < 6) {
            editNewPassword.setError("La nueva contraseña debe tener al menos 6 caracteres.");
            cancel = true;
        }

        if (newPassword.equals(currentPassword)) {
            editNewPassword.setError("La nueva contraseña no puede ser igual a la actual.");
            cancel = true;
        }

        if (cancel) {
            return;
        }

        // 6. Llamada a Firestore para actualizar la contraseña (Asíncrono)
        firestoreManager.updatePassword(currentUserId, currentPassword, newPassword, new FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                if (success) {
                    Toast.makeText(ChangePasswordActivity.this, "Contraseña actualizada con éxito.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    // Fallo: La contraseña actual fue incorrecta (devuelto por el Manager)
                    Toast.makeText(ChangePasswordActivity.this, "Error: Contraseña actual incorrecta.", Toast.LENGTH_LONG).show();
                    editCurrentPassword.requestFocus();
                }
            }

            @Override
            public void onFailure(Exception e) {
                // Error de conexión o de la base de datos
                Toast.makeText(ChangePasswordActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("Firebase", "Error al actualizar contraseña: " + e.getMessage());
            }
        });
    }
}