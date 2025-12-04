package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View; // Importación para View

public class ContactOwnerActivity extends AppCompatActivity {

    private TextView ownerNameTextView;
    private TextView ownerEmailTextView;
    private TextView ownerPhoneTextView;
    private Button callButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_owner);

        ownerNameTextView = findViewById(R.id.text_owner_name);
        ownerEmailTextView = findViewById(R.id.text_owner_email);
        ownerPhoneTextView = findViewById(R.id.text_owner_phone);
        callButton = findViewById(R.id.btn_call_owner);

        // 1. Obtener datos del Intent (Esperamos 3 campos String)
        String ownerName = getIntent().getStringExtra("OWNER_NAME");
        String ownerEmail = getIntent().getStringExtra("OWNER_EMAIL");
        String ownerPhone = getIntent().getStringExtra("OWNER_PHONE");

        // 2. Mostrar datos
        ownerNameTextView.setText(ownerName != null && !ownerName.isEmpty() ? ownerName : "Desconocido");
        ownerEmailTextView.setText(ownerEmail != null && !ownerEmail.isEmpty() ? ownerEmail : "No registrado");
        ownerPhoneTextView.setText(ownerPhone != null && !ownerPhone.isEmpty() ? ownerPhone : "No registrado");

        // 3. Configurar botón de llamada (solo si hay número)
        if (ownerPhone != null && !ownerPhone.isEmpty()) {
            callButton.setOnClickListener(v -> {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + ownerPhone));
                startActivity(dialIntent);
            });
        } else {
            callButton.setEnabled(false);
            callButton.setText("No hay número para llamar");
        }
    }
}