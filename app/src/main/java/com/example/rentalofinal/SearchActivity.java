package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.widget.Button;
import android.view.View;
import android.util.Log;

import java.util.ArrayList;
import java.util.Locale;

// Importar interfaces y manager
import com.example.rentalofinal.SearchRoomAdapter.OnRoomClickListener;
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.OwnerContactCallback;
import com.example.rentalofinal.FirestoreManager.SearchRoomsCallback;

public class SearchActivity extends AppCompatActivity {

    private EditText searchInput;
    private RecyclerView searchResultsRecyclerView;
    private Button searchButton;
    private TextView noResultsTextView;
    private Button contactOwnerSearchScreenButton;

    // 1. 🛑 REEMPLAZO: FirestoreManager y ID String
    private FirestoreManager firestoreManager;
    private SearchRoomAdapter adapter;
    private String currentUserId;

    // Variables para almacenar la información del propietario de la PRIMERA propiedad encontrada
    private String firstPropertyOwnerId = "-1";
    private String firstPropertyOwnerName = null;
    private String firstPropertyOwnerEmail = null;
    private String firstPropertyOwnerPhone = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);

        // 2. Inicialización
        firestoreManager = new FirestoreManager();
        // 🛑 AJUSTE DE TIPO: Leemos el ID como String
        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null) currentUserId = "-1";

        searchInput = findViewById(R.id.edit_text_search_input);
        searchResultsRecyclerView = findViewById(R.id.recycler_view_search_results);
        searchButton = findViewById(R.id.btn_search_submit);
        noResultsTextView = findViewById(R.id.text_no_results);
        contactOwnerSearchScreenButton = findViewById(R.id.btn_contact_owner_search_screen);

        Toolbar toolbar = findViewById(R.id.toolbar_search);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // 3. Configurar RecyclerView y Adaptador
        // 🛑 AJUSTE: El onContactClick debe usar el ID String y el FirestoreManager
        adapter = new SearchRoomAdapter(this, new ArrayList<Room>(), new OnRoomClickListener() {
            @Override
            public void onRoomClick(Room room) {
                // Lógica para el clic en la TARJETA COMPLETA (Mapa)
                viewPropertyLocation(room.getLatitude(), room.getLongitude(), room.getAddress());
            }

            @Override
            public void onContactClick(String ownerId) { // 🛑 ID ahora es String
                // Lógica para el clic en el BOTÓN DE CONTACTO de la tarjeta
                // 🛑 Usamos el método asíncrono getOwnerDetailsByPropertyId

                // NOTA: Para obtener el ownerId solo con el roomId, necesitaríamos el método
                // getOwnerIdByRoomId() en el Manager. Aquí usamos el ownerId que debe ser
                // seteado en el POJO Room al hacer la búsqueda (getSearchRooms).

                // ASUMIMOS que ownerId ya fue cargado por getSearchRooms:
                if (ownerId != null && !ownerId.equals("-1")) {
                    fetchAndLaunchContactOwner(ownerId);
                } else {
                    Toast.makeText(SearchActivity.this, "Datos de contacto no encontrados.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        searchResultsRecyclerView.setAdapter(adapter);

        // 4. Lógica de búsqueda (Enter y Botón) (Se mantiene)
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performSearch(searchInput.getText().toString());
                return true;
            }
            return false;
        });

        searchButton.setOnClickListener(v -> {
            performSearch(searchInput.getText().toString());
        });

        // 5. Listener para el botón "Contactar Propietario" (General de la pantalla)
        contactOwnerSearchScreenButton.setOnClickListener(v -> {
            if (!firstPropertyOwnerId.equals("-1")) {
                // Llama al método de contacto con los datos pre-cargados
                launchContactOwner(firstPropertyOwnerName, firstPropertyOwnerEmail, firstPropertyOwnerPhone);
            } else {
                Toast.makeText(this, "Información de propietario no disponible.", Toast.LENGTH_SHORT).show();
            }
        });


        // 6. Cargar todos los cuartos disponibles al iniciar la actividad
        loadInitialRooms();
    }

    // ----------------------------------------------------------------------------------
    // MÉTODOS DE LA ACTIVIDAD
    // ----------------------------------------------------------------------------------


    private void loadInitialRooms() {
        performSearch("");
    }

    /**
     * Realiza la búsqueda en la base de datos de Firestore y actualiza el RecyclerView.
     */
    private void performSearch(String query) {
        if (firestoreManager == null) return;

        // Limpiar información previa del propietario antes de la nueva búsqueda
        firstPropertyOwnerId = "-1";
        contactOwnerSearchScreenButton.setVisibility(View.GONE);

        // 🛑 REEMPLAZO CRÍTICO: Llamada asíncrona a getSearchRooms
        firestoreManager.getSearchRooms(query, new SearchRoomsCallback() {
            @Override
            public void onSearchRoomsLoaded(ArrayList<Room> searchResults) {
                if (searchResults.isEmpty()) {
                    noResultsTextView.setVisibility(View.VISIBLE);
                    searchResultsRecyclerView.setVisibility(View.GONE);
                    contactOwnerSearchScreenButton.setVisibility(View.GONE);

                    if (!query.isEmpty()) {
                        Toast.makeText(SearchActivity.this, "No se encontraron cuartos disponibles para esa búsqueda.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    noResultsTextView.setVisibility(View.GONE);
                    searchResultsRecyclerView.setVisibility(View.VISIBLE);

                    // ------------------------------------------------------------------------
                    // LÓGICA DE CONTACTO DEL ENCABEZADO: Obtener el propietario de la PRIMERA propiedad
                    // ------------------------------------------------------------------------
                    Room firstRoom = searchResults.get(0);

                    // 🛑 Usamos el ownerId que debe venir cargado en el POJO Room de la consulta
                    // Nota: Si el getSearchRooms del manager no logra cargar el ownerId,
                    // esta lógica deberá ser reestructurada para usar getOwnerDetailsByPropertyId

                    if (firstRoom.getOwnerId() != null && !firstRoom.getOwnerId().equals("-1")) {
                        fetchOwnerDetailsForHeader(firstRoom.getOwnerId());
                    } else {
                        // Si no hay ownerId, ocultamos el botón
                        contactOwnerSearchScreenButton.setVisibility(View.GONE);
                    }
                }
                adapter.updateRooms(searchResults);
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error en búsqueda de cuartos: " + e.getMessage());
                Toast.makeText(SearchActivity.this, "Error al buscar propiedades.", Toast.LENGTH_SHORT).show();
                noResultsTextView.setText("Error al cargar la búsqueda.");
                noResultsTextView.setVisibility(View.VISIBLE);
                searchResultsRecyclerView.setVisibility(View.GONE);
            }
        });
    }

    /**
     * Obtiene los detalles del propietario usando el ID (asíncrono).
     */
    private void fetchOwnerDetailsForHeader(String ownerId) {

        // Asumimos que el POJO Room tiene cargado el ID del propietario (ownerId)
        firestoreManager.getOwnerDetailsByPropertyId(ownerId, new OwnerContactCallback() {
            @Override
            public void onContactLoaded(String loadedOwnerId, String name, String email, String phone) {
                // Almacenar datos en variables de instancia
                firstPropertyOwnerId = loadedOwnerId;
                firstPropertyOwnerName = name;
                firstPropertyOwnerEmail = email;
                firstPropertyOwnerPhone = phone;

                // 3. ¡Hacer visible el botón del encabezado!
                contactOwnerSearchScreenButton.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(Exception e) {
                Log.e("Firebase", "Error al cargar contacto del propietario: " + e.getMessage());
                contactOwnerSearchScreenButton.setVisibility(View.GONE);
            }
        });
    }

    /**
     * Obtiene los detalles del propietario y lanza la actividad de contacto (usado para botón de tarjeta).
     */
    private void fetchAndLaunchContactOwner(String ownerId) {
        firestoreManager.getOwnerDetailsByPropertyId(ownerId, new OwnerContactCallback() {
            @Override
            public void onContactLoaded(String loadedOwnerId, String name, String email, String phone) {
                launchContactOwner(name, email, phone);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(SearchActivity.this, "No se pudo cargar la información de contacto.", Toast.LENGTH_SHORT).show();
            }
        });
    }


    /**
     * Lanza Google Maps con la ubicación de la propiedad. (Se mantiene)
     */
    private void viewPropertyLocation(double latitude, double longitude, String address) {
        if (latitude == 0.0 && longitude == 0.0) {
            Toast.makeText(this, "Ubicación no disponible para esta propiedad.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uri = String.format(Locale.getDefault(), "geo:%f,%f?z=16&q=%s", latitude, longitude, Uri.encode(address));

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://maps.google.com/maps?q=" + latitude + "," + longitude));
            startActivity(webIntent);
        }
    }

    /**
     * Lanza ContactOwnerActivity con los datos del propietario. (Se mantiene)
     */
    private void launchContactOwner(String name, String email, String phone) {
        Intent intent = new Intent(SearchActivity.this, ContactOwnerActivity.class);
        intent.putExtra("OWNER_NAME", name);
        intent.putExtra("OWNER_EMAIL", email);
        intent.putExtra("OWNER_PHONE", phone);
        startActivity(intent);
    }
}