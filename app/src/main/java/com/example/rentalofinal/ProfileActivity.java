package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.UserCallback;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;


public class ProfileActivity extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private String currentUserId = "-1";

    private EditText editFullName, editPhone;
    private TextView textFullNameHeader, textEmail;
    private Button btnSave, btnChangePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Inicialización
        firestoreManager = new FirestoreManager();

        // 2. Inicializar ID y vistas
        // 🛑 AJUSTE DE TIPO: Leemos el ID como String
        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null) currentUserId = "-1";

        editFullName = findViewById(R.id.edit_full_name);
        editPhone = findViewById(R.id.edit_phone_number);
        textFullNameHeader = findViewById(R.id.text_user_full_name_header);
        textEmail = findViewById(R.id.text_user_email);
        btnSave = findViewById(R.id.btn_save_profile_changes);
        btnChangePassword = findViewById(R.id.btn_change_password);

        loadProfileData(); // Cargar los datos al inicio

        // 3. Listeners (Se mantienen)
        btnSave.setOnClickListener(v -> saveChanges());

        btnChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
            intent.putExtra("USER_ID", currentUserId); // Pasamos String ID
            startActivity(intent);
        });
    }

    /**
     * 4. 🛑 REEMPLAZO CRÍTICO: Carga los detalles del perfil desde Firestore (Asíncrono).
     */
    private void loadProfileData() {
        if (currentUserId.equals("-1")) {
            Toast.makeText(this, "Error: ID de usuario no válido.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Reemplazamos Cursor y SQLite por la llamada Asíncrona a Firestore
        firestoreManager.getUserDetailsById(currentUserId, new UserCallback() {
            @Override
            public void onUserLoaded(User user) {
                if (user != null) {
                    // Precargar los campos
                    textFullNameHeader.setText(user.getFullName() + " (" + user.getRole() + ")");
                    editFullName.setText(user.getFullName());
                    textEmail.setText(user.getEmail());
                    editPhone.setText(user.getPhone());
                } else {
                    Toast.makeText(ProfileActivity.this, "No se encontraron datos para este perfil.", Toast.LENGTH_LONG).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ProfileActivity.this, "Error al cargar el perfil: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("Firebase", "Error al cargar perfil: " + e.getMessage());
                finish();
            }
        });
    }

    /**
     * 5. 🛑 REEMPLAZO CRÍTICO: Guarda los cambios de nombre y teléfono en Firestore (Asíncrono).
     */
    private void saveChanges() {
        String newName = editFullName.getText().toString().trim();
        String newPhone = editPhone.getText().toString().trim();

        if (newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "El nombre y el teléfono son obligatorios.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reemplazamos la llamada síncrona a dbHelper.updateProfile
        firestoreManager.updateProfile(currentUserId, newName, newPhone, new FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                if (success) {
                    Toast.makeText(ProfileActivity.this, "Perfil actualizado con éxito!", Toast.LENGTH_SHORT).show();
                    loadProfileData(); // Recargar datos para actualizar el encabezado
                } else {
                    Toast.makeText(ProfileActivity.this, "Error al guardar los cambios.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ProfileActivity.this, "Error de conexión al actualizar.", Toast.LENGTH_SHORT).show();
                Log.e("Firebase", "Error al actualizar perfil: " + e.getMessage());
            }
        });
    }
}