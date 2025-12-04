package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.RoomsCallback;
import com.example.rentalofinal.FirestoreManager.UserCallback;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;
import com.example.rentalofinal.FirestoreManager.TenantAutocompleteCallback;

import java.util.ArrayList;

public class AsignarInquilinoActivity extends AppCompatActivity {

    // 1. 🛑 AJUSTE DE TIPO: IDs ahora son String
    private String roomId;
    private String roomName;
    private FirestoreManager firestoreManager; // 🛑 REEMPLAZO
    private Room currentRoom;

    // Vistas
    private AutoCompleteTextView autoCompleteTenantSearch;
    private TextView textInquilinoSeleccionado;
    private EditText editMontoAlquiler, editDiaPago;
    private Button btnAsignarYGuardar;
    private Button btnEliminarContrato;

    private String selectedTenantInfo = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asignar_inquilino);

        firestoreManager = new FirestoreManager(); // Inicialización

        // 2. Obtener datos de la habitación (Ahora Strings)
        Intent intent = getIntent();
        roomId = intent.getStringExtra("ROOM_ID");
        roomName = intent.getStringExtra("ROOM_NAME");
        if (roomId == null) roomId = "-1";

        // 3. 🛑 Cargar la información completa de la habitación (Asíncrono)
        loadRoomData();

        // 4. Configurar la barra de título
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Gestión de " + roomName);
        }

        // 5. Inicializar Vistas (Se mantiene)
        autoCompleteTenantSearch = findViewById(R.id.auto_complete_tenant_search);
        textInquilinoSeleccionado = findViewById(R.id.text_inquilino_seleccionado);
        editMontoAlquiler = findViewById(R.id.edit_monto_alquiler);
        editDiaPago = findViewById(R.id.edit_dia_pago);
        btnAsignarYGuardar = findViewById(R.id.btn_asignar_y_guardar);
        btnEliminarContrato = findViewById(R.id.btn_eliminar_contrato);

        // 6. Listener del Botón Guardar/Editar
        btnAsignarYGuardar.setOnClickListener(v -> saveContract());

        // 7. Lógica del Botón Eliminar/Liberar
        btnEliminarContrato.setOnClickListener(v -> confirmFreeRoom());
    }

    // ----------------------------------------------------------------------
    // 🛑 NUEVO: Carga Asíncrona de la Habitación
    // ----------------------------------------------------------------------
    private void loadRoomData() {
        firestoreManager.getRoomDetailsById(roomId, new RoomsCallback() {
            @Override
            public void onRoomsLoaded(ArrayList<Room> rooms) {} // No usado
            @Override
            public void onRoomLoaded(Room room) {
                currentRoom = room;
                // Una vez cargada la data, decidimos el modo
                if (currentRoom != null && "Ocupado".equalsIgnoreCase(currentRoom.getStatus()) && !currentRoom.getTenantId().equals("-1")) {
                    setupEditMode();
                } else {
                    setupAssignMode();
                }
            }
            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AsignarInquilinoActivity.this, "Error al cargar datos de la habitación.", Toast.LENGTH_LONG).show();
                Log.e("Firebase", "Load Room Failed: " + e.getMessage());
                finish();
            }
        });
    }

    // --- MODO: ASIGNAR (Habitación Disponible) ---
    private void setupAssignMode() {
        // 🛑 Lógica Asíncrona de Autocompletado
        setupTenantAutocomplete();

        // Resto de lógica de Listeners y TextWatchers se mantiene (se refiere a selectedTenantInfo)

        autoCompleteTenantSearch.addTextChangedListener(new TextWatcher() {
            // ... TextWatcher lógica se mantiene ...
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().equals(selectedTenantInfo)) {
                    textInquilinoSeleccionado.setText("Inquilino seleccionado: " + s.toString());
                } else {
                    textInquilinoSeleccionado.setText("Inquilino seleccionado: Ninguno");
                }
            }
        });

        autoCompleteTenantSearch.setOnItemClickListener((parent, view, position, id) -> {
            selectedTenantInfo = (String) parent.getItemAtPosition(position);
            textInquilinoSeleccionado.setText("Inquilino seleccionado: " + selectedTenantInfo);
        });

        btnAsignarYGuardar.setText("Asignar Inquilino y Guardar");

        // Precargar precio base y día de pago por defecto (5)
        editMontoAlquiler.setText(String.valueOf(currentRoom.getRentPrice()));
        editDiaPago.setText("5");

        btnEliminarContrato.setVisibility(View.GONE);
    }

    // --- MODO: EDITAR (Habitación Ocupada) ---
    private void setupEditMode() {

        // 🛑 REEMPLAZO: Cargar información del inquilino Asíncrono
        firestoreManager.getTenantInfoById(currentRoom.getTenantId(), new UserCallback() {
            @Override
            public void onUserLoaded(User user) {
                if (user != null) {
                    String tenantInfo = user.getFullName() + " (" + user.getEmail() + ")";
                    selectedTenantInfo = tenantInfo;

                    // 1. Precargar y Bloquear el campo de Inquilino
                    autoCompleteTenantSearch.setText(tenantInfo);
                    autoCompleteTenantSearch.setEnabled(false);
                    textInquilinoSeleccionado.setText("Inquilino asignado: " + tenantInfo);

                    // 2. Precargar detalles del Contrato
                    editMontoAlquiler.setText(String.valueOf(currentRoom.getRentPrice()));
                    editDiaPago.setText(String.valueOf(currentRoom.getPaymentDay()));

                    // 3. Ajuste de Vistas (Se mantiene)
                    btnAsignarYGuardar.setText("Guardar Cambios");
                    btnEliminarContrato.setVisibility(View.VISIBLE);

                    LinearLayout.LayoutParams paramsGuardar = (LinearLayout.LayoutParams) btnAsignarYGuardar.getLayoutParams();
                    paramsGuardar.weight = 1;
                    btnAsignarYGuardar.setLayoutParams(paramsGuardar);

                    LinearLayout.LayoutParams paramsEliminar = (LinearLayout.LayoutParams) btnEliminarContrato.getLayoutParams();
                    paramsEliminar.weight = 1;
                    btnEliminarContrato.setLayoutParams(paramsEliminar);

                    autoCompleteTenantSearch.setOnItemClickListener(null);
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AsignarInquilinoActivity.this, "Error al cargar datos del inquilino.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Lógica de Autocompletado (Ahora asíncrona) ---
    private void setupTenantAutocomplete() {
        firestoreManager.getTenantListForAutocomplete(new TenantAutocompleteCallback() {
            @Override
            public void onTenantNamesLoaded(ArrayList<String> tenantNames) {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(AsignarInquilinoActivity.this,
                        android.R.layout.simple_dropdown_item_1line, tenantNames);
                autoCompleteTenantSearch.setAdapter(adapter);
                autoCompleteTenantSearch.setThreshold(3);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AsignarInquilinoActivity.this, "Error al cargar lista de inquilinos.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- LÓGICA DE LIBERACIÓN DE HABITACIÓN (Ahora asíncrona) ---
    private void confirmFreeRoom() {
        new AlertDialog.Builder(this)
                .setTitle("Liberar Habitación")
                .setMessage("¿Estás seguro de que deseas liberar " + roomName + "?")
                .setPositiveButton("Liberar", (dialog, which) -> {
                    executeFreeRoom();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void executeFreeRoom() {
        // 🛑 REEMPLAZO: Llamada asíncrona a freeRoom
        firestoreManager.freeRoom(roomId, new FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                if (success) {
                    Toast.makeText(AsignarInquilinoActivity.this, roomName + " ha sido liberada y está Disponible.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(AsignarInquilinoActivity.this, "Error: No se pudo liberar la habitación.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AsignarInquilinoActivity.this, "Error de conexión al liberar.", Toast.LENGTH_LONG).show();
            }
        });
    }


    // --- Lógica de Guardar/Editar Contrato (FINAL) (Ahora asíncrona) ---
    private void saveContract() {

        String montoStr = editMontoAlquiler.getText().toString();
        String diaPagoStr = editDiaPago.getText().toString();

        // Validación inicial (Se mantiene)
        if (montoStr.isEmpty() || diaPagoStr.isEmpty()) {
            Toast.makeText(this, "Complete el monto y el día de pago.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double monto = Double.parseDouble(montoStr);
            int diaPago = Integer.parseInt(diaPagoStr);

            if ("Ocupado".equalsIgnoreCase(currentRoom.getStatus())) {
                // MODO EDICIÓN: Solo actualizar detalles de contrato
                updateContractDetails(monto, diaPago);

            } else {
                // MODO ASIGNACIÓN NUEVA: Asignar inquilino y actualizar detalles
                if (selectedTenantInfo == null || selectedTenantInfo.equals("") || textInquilinoSeleccionado.getText().toString().contains("Ninguno")) {
                    Toast.makeText(this, "Debe seleccionar un inquilino válido.", Toast.LENGTH_SHORT).show();
                    return;
                }
                assignNewTenantAndSave(monto, diaPago);
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Formato de monto o día de pago incorrecto.", Toast.LENGTH_LONG).show();
        }
    }

    private void updateContractDetails(double monto, int diaPago) {
        // 🛑 REEMPLAZO: Llamada asíncrona a updateRoomDetails (Actualiza precio y día de pago)
        firestoreManager.updateRoomDetails(roomId, monto, diaPago, new FirestoreCallback() {
            @Override
            public void onUserExists(boolean exists, String userId, String userRole) {}
            @Override
            public void onUserRegistered(boolean success) {}

            @Override
            public void onSuccess(boolean success) {
                if (success) {
                    Toast.makeText(AsignarInquilinoActivity.this, "Detalles de contrato actualizados.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(AsignarInquilinoActivity.this, "Error al guardar cambios.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AsignarInquilinoActivity.this, "Error de conexión al actualizar.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void assignNewTenantAndSave(double monto, int diaPago) {
        String selectedEmail = extractEmailFromSelection(selectedTenantInfo);

        // 1. Obtener el ID del inquilino por email (Asíncrono)
        firestoreManager.getUserIdByEmail(selectedEmail, new FirestoreCallback() {
            @Override
            public void onUserRegistered(boolean success) {}
            @Override
            public void onSuccess(boolean success) {}

            @Override
            public void onUserExists(boolean exists, String tenantId, String userRole) {
                if (exists && tenantId != null) {

                    // 2. Actualiza el precio Y el día de pago primero
                    firestoreManager.updateRoomDetails(roomId, monto, diaPago, new FirestoreCallback() {
                        @Override
                        public void onUserExists(boolean exists, String userId, String userRole) {}
                        @Override
                        public void onUserRegistered(boolean success) {}
                        @Override
                        public void onSuccess(boolean success) {
                            // 3. Asigna el inquilino
                            if (success) {
                                firestoreManager.assignTenantToRoom(roomId, tenantId, "Ocupado", new FirestoreCallback() {
                                    @Override
                                    public void onUserExists(boolean exists, String userId, String userRole) {}
                                    @Override
                                    public void onUserRegistered(boolean success) {}
                                    @Override
                                    public void onSuccess(boolean success) {
                                        if (success) {
                                            Toast.makeText(AsignarInquilinoActivity.this, "Contrato guardado y " + roomName + " Ocupado!", Toast.LENGTH_LONG).show();
                                            finish();
                                        } else {
                                            Toast.makeText(AsignarInquilinoActivity.this, "Error al asignar inquilino.", Toast.LENGTH_LONG).show();
                                        }
                                    }
                                    @Override
                                    public void onFailure(Exception e) { Toast.makeText(AsignarInquilinoActivity.this, "Error de conexión al asignar.", Toast.LENGTH_LONG).show(); }
                                });
                            }
                        }
                        @Override
                        public void onFailure(Exception e) { Toast.makeText(AsignarInquilinoActivity.this, "Error al actualizar contrato.", Toast.LENGTH_LONG).show(); }
                    });

                } else {
                    Toast.makeText(AsignarInquilinoActivity.this, "Error: ID de inquilino no encontrado.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AsignarInquilinoActivity.this, "Error de conexión al buscar inquilino.", Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- Función auxiliar (Se mantiene) ---
    private String extractEmailFromSelection(String selection) {
        if (selection == null) return "";

        int start = selection.lastIndexOf('(');
        int end = selection.lastIndexOf(')');

        if (start != -1 && end != -1 && end > start) {
            return selection.substring(start + 1, end).trim();
        }
        return "";
    }
}