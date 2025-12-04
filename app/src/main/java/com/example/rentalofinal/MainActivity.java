package com.example.rentalofinal; // <-- Usando el paquete final que definiste

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// IMPORTACIONES NECESARIAS
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback; // ✅ ESTA LÍNEA ES CORRECTA
// Nota: Si tus actividades Home están en otro paquete, ajústalas aquí.

public class MainActivity extends AppCompatActivity {

    // Declaración de variables para las vistas
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView recoverPasswordText;
    private TextView registerText;
    private Button googleButton;
    private Button facebookButton;

    // 1. 🛑 REEMPLAZO: Reemplazamos DatabaseHelper por FirestoreManager
    private FirestoreManager firestoreManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // 2. INICIALIZACIÓN: Inicializar FirestoreManager
        // Ya no necesitamos inicializar DatabaseHelper
        firestoreManager = new FirestoreManager();

        // Configuración de Insets para EdgeToEdge (Se mantiene)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 3. Inicializar las vistas con sus IDs (Se mantiene)
        emailEditText = findViewById(R.id.edit_text_email);
        passwordEditText = findViewById(R.id.edit_text_password);
        loginButton = findViewById(R.id.button_login);
        recoverPasswordText = findViewById(R.id.text_recover_password);
        registerText = findViewById(R.id.text_register);
        googleButton = findViewById(R.id.button_google);
        facebookButton = findViewById(R.id.button_facebook);

        // 4. Lógica para el botón de Login (autenticación contra Firestore)
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        // 5. Navegación a la pantalla de Registro (Se mantiene, asumiendo que SignUpActivity ya fue migrada)
        registerText.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        // 6. Lógica básica para otros botones (Se mantiene)
        recoverPasswordText.setOnClickListener(v -> Toast.makeText(MainActivity.this, "Abriendo recuperación de contraseña", Toast.LENGTH_SHORT).show());
        googleButton.setOnClickListener(v -> Toast.makeText(MainActivity.this, "Iniciar con Google", Toast.LENGTH_SHORT).show());
        facebookButton.setOnClickListener(v -> Toast.makeText(MainActivity.this, "Iniciar con Facebook", Toast.LENGTH_SHORT).show());
    }

    /**
     * Intenta el proceso de inicio de sesión validando los campos y autenticando contra Firestore.
     */
    private void attemptLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();

        // ... (Validación de campos requeridos y formato de email se mantiene) ...

        boolean cancel = false;
        View focusView = null;

        if (password.isEmpty()) {
            passwordEditText.setError("Contraseña requerida.");
            focusView = passwordEditText;
            cancel = true;
        }
        if (email.isEmpty()) {
            emailEditText.setError("Correo electrónico requerido.");
            focusView = emailEditText;
            cancel = true;
        } else if (!isEmailValid(email)) {
            emailEditText.setError("Correo electrónico inválido.");
            focusView = emailEditText;
            cancel = true;
        }

        if (cancel) {
            focusView.requestFocus();
        } else {
            // 7. 🛑 REEMPLAZO CRÍTICO DE LÓGICA DE LOGIN A FIRESTORE ASÍNCRONA

            // Reemplazamos dbHelper.checkUser(email, password)
            firestoreManager.checkUser(email, password, new FirestoreManager.FirestoreCallback() {
                @Override
                public void onSuccess(boolean success) {

                }

                @Override
                public void onUserExists(boolean exists, String userId, String userRole) {
                    if (exists) {
                        // ÉXITO DE AUTENTICACIÓN

                        // Nota: Ya NO necesitamos getFullName(), pues el POJO del usuario
                        // puede obtener el nombre al cargarlo, o en el login lo pasamos como extra.

                        Toast.makeText(MainActivity.this, "¡Bienvenido! Sesión iniciada.", Toast.LENGTH_LONG).show();

                        // 1. OBTENER DATOS CRUCIALES (Ya los tenemos del callback)
                        // long userId -> String userId (Cuidado con el tipo)
                        // String userRole (Ya lo tenemos)

                        // 2. Determinar la Activity de destino
                        Class<?> destinationActivity;
                        if ("Propietario".equals(userRole)) {
                            destinationActivity = PropietarioHome.class;
                        } else if ("Inquilino".equals(userRole)) {
                            destinationActivity = InquilinoHomeActivity.class;
                        } else {
                            // En caso de error o rol desconocido, volvemos al login
                            destinationActivity = MainActivity.class;
                        }

                        // 3. Redirigir y pasar el ID
                        Intent intent = new Intent(MainActivity.this, destinationActivity);

                        // PASAR EL ID DEL USUARIO LOGUEADO (Ahora es STRING)
                        intent.putExtra("USER_ID", userId);
                        // Opcional: Si necesitas el nombre inmediatamente, puedes recuperarlo usando getFullName,
                        // pero es mejor recuperarlo directamente de Firestore si se necesita.

                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();

                    } else {
                        // FALLO DE AUTENTICACIÓN
                        Toast.makeText(MainActivity.this, "Credenciales incorrectas. Verifique correo y contraseña.", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onUserRegistered(boolean success) {
                    // No usado en login
                }

                @Override
                public void onFailure(Exception e) {
                    // ERROR DE RED O CONEXIÓN CON FIRESTORE
                    Toast.makeText(MainActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private boolean isEmailValid(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // Nota: isPasswordValid no se usa en el código original, pero es una buena práctica.
    /*
    private boolean isPasswordValid(String password) {
        return password.length() >= 6;
    }
    */
}