package com.example.rentalofinal; // <-- Usando el paquete final que definiste

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;

// --- Importaciones de Firebase Manager y Callback ---
import com.example.rentalofinal.FirestoreManager;

// ---------------------------------------------------

// --- Importaciones para el Guardado de Credenciales (Smart Lock) ---

import com.google.android.gms.auth.api.credentials.Credential;
import com.google.android.gms.auth.api.credentials.Credentials;
import com.google.android.gms.auth.api.credentials.CredentialsClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
// ------------------------------------------------------------------

public class SignUpActivity extends AppCompatActivity {

    private static final String TAG = "SignUpActivity";

    // 1. 🛑 REEMPLAZO: Reemplazamos DatabaseHelper por FirestoreManager
    private FirestoreManager firestoreManager;

    private EditText fullname, email, password, phone;
    private Spinner roleSpinner;
    private Button createAccountButton;
    private TextView signInText;

    private CredentialsClient mCredentialsClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // 2. INICIALIZACIÓN: Inicializar FirestoreManager
        firestoreManager = new FirestoreManager();
        mCredentialsClient = Credentials.getClient(this);

        // 3. Enlazar vistas del XML (Se mantiene)
        fullname = findViewById(R.id.edit_text_full_name);
        email = findViewById(R.id.edit_text_email);
        password = findViewById(R.id.edit_text_password);
        phone = findViewById(R.id.edit_text_phone);
        roleSpinner = findViewById(R.id.spinner_role);
        createAccountButton = findViewById(R.id.button_create_account);
        signInText = findViewById(R.id.text_sign_in);

        // 4. Manejar el clic del botón de registro (Se mantiene)
        createAccountButton.setOnClickListener(v -> attemptRegistration());

        // 5. Navegación a Login (Se mantiene)
        signInText.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void attemptRegistration() {
        // ... (Declaraciones de variables y validaciones iniciales se mantienen) ...

        fullname.setError(null);
        email.setError(null);
        password.setError(null);

        String sFullname = fullname.getText().toString().trim();
        String sEmail = email.getText().toString().trim();
        String sPassword = password.getText().toString();
        String sPhone = phone.getText().toString().trim();
        String sUserRole = roleSpinner.getSelectedItem().toString();

        boolean cancel = false;
        View focusView = null;

        // 1. Validaciones (Se mantienen)
        if (sPassword.isEmpty() || sPassword.length() < 6) {
            password.setError("Contraseña requiere al menos 6 caracteres.");
            focusView = password;
            cancel = true;
        }
        if (sEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(sEmail).matches()) {
            email.setError("Correo electrónico inválido.");
            focusView = email;
            cancel = true;
        }
        if (sFullname.isEmpty()) {
            fullname.setError("Nombre requerido.");
            focusView = fullname;
            cancel = true;
        }
        if (sUserRole.equals("Selecciona tu rol")) {
            Toast.makeText(this, "Por favor, selecciona tu rol.", Toast.LENGTH_SHORT).show();
            focusView = roleSpinner;
            cancel = true;
        }

        if (cancel) {
            if (focusView != null) focusView.requestFocus();
        } else {
            // 2. 🛑 REEMPLAZO CRÍTICO: De SQLite a Firestore (Llamada Asíncrona)

            firestoreManager.insertUser(sFullname, sEmail, sPassword, sPhone, sUserRole, new FirestoreManager.FirestoreCallback() {
                @Override
                public void onUserExists(boolean exists, String userId, String userRole) {
                    // No usado para registro, pero implementado.
                }

                @Override
                public void onUserRegistered(boolean success) {
                    if (success) {
                        // Registro Exitoso en Firebase

                        // Guardar credenciales (Smart Lock)
                        saveCredentials(sEmail, sPassword);

                        Toast.makeText(SignUpActivity.this, "¡Registro Exitoso!", Toast.LENGTH_LONG).show();

                        // Redirigir a Login
                        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // Falla al insertar (pudo ser la sub-actualización del ID, o un error de red/reglas)
                        Toast.makeText(SignUpActivity.this, "Error al registrar. Intente de nuevo.", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onSuccess(boolean success) {

                }

                @Override
                public void onFailure(Exception e) {
                    // Manejo de errores (ej. El email ya está en uso, si agregamos una regla de seguridad de unicidad)

                    // Nota: Para replicar "Correo ya registrado" de SQLite, necesitaríamos una
                    // consulta previa en Firestore o una regla de seguridad más estricta.

                    if (e != null && e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                        // Este mensaje es típico de SQLite, pero usaremos un mensaje genérico para Firestore
                        Toast.makeText(SignUpActivity.this, "Error: El correo ya está registrado.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(SignUpActivity.this, "Error de Firebase: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }

    /**
     * Muestra la ventana de diálogo para guardar las credenciales en Google Smart Lock/Autofill.
     * (Se mantiene sin cambios, solo se asegura que se llama después de la confirmación de Firebase).
     */
    private void saveCredentials(String email, String password) {
        if (mCredentialsClient == null) {
            Log.e(TAG, "mCredentialsClient no inicializado. No se intentará guardar.");
            return;
        }

        Credential credential = new Credential.Builder(email)
                .setPassword(password)
                .setName(email)
                .build();

        mCredentialsClient.save(credential).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Log.d(TAG, "SUCCESS: Solicitud de guardado enviada a Google.");
                } else {
                    Log.e(TAG, "ERROR: Fallo al intentar guardar credenciales: " + task.getException());
                }
            }
        });
    }
}