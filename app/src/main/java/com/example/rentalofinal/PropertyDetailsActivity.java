package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import android.content.Intent;
import android.util.Log;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.RoomsCallback;
// Importaciones de Adaptador y Modelos (Asumimos que RoomAdapter tiene la interfaz OnRoomClickListener)
import com.example.rentalofinal.RoomAdapter.OnItemClickListener;
import com.example.rentalofinal.Room;

import com.example.rentalofinal.AddRoomDialogFragment;

public class PropertyDetailsActivity extends AppCompatActivity {

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private String propertyId = "-1";

    private RecyclerView recyclerViewRooms;
    private TextView textNoRooms;
    private RoomAdapter roomAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_details);

        // Inicialización
        firestoreManager = new FirestoreManager();

        TextView headerTitle = findViewById(R.id.text_header_title);
        recyclerViewRooms = findViewById(R.id.recycler_view_rooms);
        textNoRooms = findViewById(R.id.text_no_rooms);
        FloatingActionButton fabAddRoom = findViewById(R.id.fab_add_room);

        // 2. Obtener ID y Nombre de la Propiedad
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            // 🛑 AJUSTE DE TIPO: Leemos el ID como String
            propertyId = extras.getString("PROPERTY_ID", "-1");
            String propertyName = extras.getString("PROPERTY_NAME", "Propiedad Desconocida");
            headerTitle.setText("Habitaciones de: " + propertyName);
        }

        if (propertyId.equals("-1")) {
            Toast.makeText(this, "Error: No se encontró ID de propiedad.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Configuración inicial del RecyclerView
        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));

        // 3. Listener para el FAB (Abre el diálogo modal)
        fabAddRoom.setOnClickListener(v -> {
            showAddRoomDialog();
        });

        loadRooms(); // Cargar habitaciones al iniciar
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRooms();
    }

    /**
     * 4. 🛑 REEMPLAZO CRÍTICO: Carga las habitaciones desde Firestore (Asíncrono).
     */
    public void loadRooms() {
        if (propertyId.equals("-1")) {
            return;
        }

        // 🛑 AJUSTE CRÍTICO: Usar FirestoreManager.RoomsCallback
        firestoreManager.getRoomsByProperty(propertyId, new FirestoreManager.RoomsCallback() {
            @Override
            public void onRoomsLoaded(ArrayList<Room> rooms) {
                if (rooms.isEmpty()) {
                    textNoRooms.setVisibility(View.VISIBLE);
                    recyclerViewRooms.setVisibility(View.GONE);
                } else {
                    textNoRooms.setVisibility(View.GONE);
                    recyclerViewRooms.setVisibility(View.VISIBLE);

                    // Inicializa y establece el RoomAdapter
                    // 🛑 AJUSTE CRÍTICO: Usar RoomAdapter.OnItemClickListener
                    roomAdapter = new RoomAdapter(rooms, new RoomAdapter.OnItemClickListener() {

                        @Override
                        public void onItemClick(Room item) { // Método migrado y correcto
                            // ----------------------------------------------------
                            // LÓGICA DE NAVEGACIÓN A ASIGNAR INQUILINO
                            // ----------------------------------------------------

                            // 1. Crear Intent
                            Intent intent = new Intent(PropertyDetailsActivity.this, AsignarInquilinoActivity.class);

                            // 2. Pasar datos esenciales (ID y Nombre de la habitación)
                            intent.putExtra("ROOM_ID", item.getId());
                            intent.putExtra("ROOM_NAME", item.getNameNumber());

                            // Pasar el ID de la propiedad (String)
                            intent.putExtra("PROPERTY_ID", propertyId);

                            // 3. Iniciar la actividad
                            startActivity(intent);

                            Toast.makeText(PropertyDetailsActivity.this,
                                    "Asignando inquilino a: " + item.getNameNumber(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                    recyclerViewRooms.setAdapter(roomAdapter);
                }
            }

            @Override
            public void onRoomLoaded(Room room) {
                // No se usa aquí, pero es obligatorio implementarlo
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar habitaciones: " + e.getMessage());
                textNoRooms.setText("Error al cargar las habitaciones.");
                textNoRooms.setVisibility(View.VISIBLE);
                recyclerViewRooms.setVisibility(View.GONE);
            }
        });
    }

    // 5. 🛑 AJUSTE DE TIPO: showAddRoomDialog ahora usa String
    private void showAddRoomDialog() {
        if (!propertyId.equals("-1")) {
            // Nota: Debes verificar que AddRoomDialogFragment.newInstance soporte String ID
            // AddRoomDialogFragment dialog = AddRoomDialogFragment.newInstance(propertyId);

            // Asumiendo que has actualizado AddRoomDialogFragment para recibir un String
            AddRoomDialogFragment dialog = AddRoomDialogFragment.newInstance(propertyId);
            dialog.show(getSupportFragmentManager(), "AddRoomDialog");
        } else {
            Toast.makeText(this, "Error: Propiedad no seleccionada.", Toast.LENGTH_SHORT).show();
        }
    }

    // El método launchContactOwner ya no debería estar en esta Activity si no se usa.
    // Si se usa, deberías implementarlo con firestoreManager.getOwnerDetailsByPropertyId(String propertyId, ...)
    // Pero por simplicidad, lo eliminamos ya que no está siendo llamado dentro de onCreate/loadRooms.
}