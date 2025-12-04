package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import android.util.Log;

import com.example.rentalofinal.PropertyDetailsActivity;

// ************************************************
// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;
// ************************************************

public class AddRoomDialogFragment extends DialogFragment {

    private static final String ARG_PROPERTY_ID = "property_id";

    // 1. 🛑 REEMPLAZO: IDs ahora son String
    private String propertyId;
    private FirestoreManager firestoreManager; // 🛑 REEMPLAZO

    // 2. 🛑 AJUSTE DE TIPO: newInstance recibe String
    public static AddRoomDialogFragment newInstance(String propertyId) {
        AddRoomDialogFragment fragment = new AddRoomDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PROPERTY_ID, propertyId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inicializar el FirestoreManager
        firestoreManager = new FirestoreManager();

        if (getArguments() != null) {
            // 🛑 AJUSTE DE TIPO: Leemos el ID como String
            propertyId = getArguments().getString(ARG_PROPERTY_ID);
        }
        if (propertyId == null) propertyId = "-1";
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_add_room_dialog_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EditText etName = view.findViewById(R.id.edit_text_room_name);
        EditText etPrice = view.findViewById(R.id.edit_text_rent_price);
        Button btnCancel = view.findViewById(R.id.button_cancel);
        Button btnSave = view.findViewById(R.id.button_save_room);

        btnCancel.setOnClickListener(v -> dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();

            if (propertyId.equals("-1")) {
                Toast.makeText(requireContext(), "Error: ID de propiedad no válido.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(requireContext(), "Completa el nombre y el precio.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                saveRoomToDb(name, price);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Precio no válido.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 3. 🛑 REEMPLAZO CRÍTICO: Guarda la habitación en Firestore (Asíncrono).
     */
    private void saveRoomToDb(String name, double price) {
        // Definimos el día de pago a insertar. Usamos 5 como valor predeterminado.
        int paymentDay = 5;

        // Reemplazamos la llamada síncrona a dbHelper.insertRoom
        firestoreManager.insertRoom(propertyId, name, price, paymentDay, new FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                if (success) {
                    Toast.makeText(requireContext(), "Habitación guardada.", Toast.LENGTH_SHORT).show();

                    // Notificar a la actividad padre que la lista debe recargarse
                    if (getActivity() instanceof PropertyDetailsActivity) {
                        ((PropertyDetailsActivity) getActivity()).loadRooms();
                    }
                    dismiss(); // Cerrar el diálogo
                } else {
                    Toast.makeText(requireContext(), "Error al guardar habitación.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(requireContext(), "Error de conexión al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("Firebase", "Insert Room Failed: " + e.getMessage());
            }
        });
    }
}