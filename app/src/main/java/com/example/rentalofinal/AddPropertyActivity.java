package com.example.rentalofinal; // <-- Usando tu paquete de destino

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

// Importaciones de FirestoreManager y Callbacks
import com.example.rentalofinal.FirestoreManager;
import com.example.rentalofinal.FirestoreManager.FirestoreCallback;


public class AddPropertyActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private FusedLocationProviderClient fusedLocationClient;

    // 1. 🛑 REEMPLAZO: Usamos FirestoreManager
    private FirestoreManager firestoreManager;

    private EditText etName, etAddress, etDescription;

    private GoogleMap googleMap;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;

    // 2. 🛑 AJUSTE DE TIPO: El ID del usuario ahora es String
    private String currentUserId = "-1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_property);

        // 3. Inicialización
        firestoreManager = new FirestoreManager();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Referencias a vistas (Se mantienen)
        etName = findViewById(R.id.edit_text_property_name);
        etAddress = findViewById(R.id.edit_text_address);
        etDescription = findViewById(R.id.edit_text_description);
        Button btnUseLocation = findViewById(R.id.button_use_current_location);
        Button btnSave = findViewById(R.id.button_save_property);

        // Inicializar el mapa (Se mantiene)
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_container_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // 4. Obtener el ID del usuario logueado
        if (getIntent().hasExtra("USER_ID")) {
            // 🛑 AJUSTE DE TIPO: Leemos el ID como String
            currentUserId = getIntent().getStringExtra("USER_ID");
        }
        if (currentUserId == null) currentUserId = "-1";


        // 5. Listeners (Se mantienen)
        btnUseLocation.setOnClickListener(v -> checkLocationPermission());
        btnSave.setOnClickListener(v -> attemptSaveProperty());
    }

    // --- MANEJO DEL MAPA, UBICACIÓN Y PERMISOS (SE MANTIENEN IGUAL) ---

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        // Configuración inicial centrada en Cusco, Perú
        LatLng initialLocation = new LatLng(-13.531950, -71.967464);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialLocation, 14));
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        // Listener para que el usuario pueda seleccionar la ubicación tocando el mapa
        googleMap.setOnMapClickListener(latLng -> {
            googleMap.clear();
            googleMap.addMarker(new MarkerOptions().position(latLng).title("Ubicación de Propiedad"));
            currentLatitude = latLng.latitude;
            currentLongitude = latLng.longitude;
            Toast.makeText(this, "Ubicación seleccionada en el mapa.", Toast.LENGTH_SHORT).show();
        });
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                currentLatitude = location.getLatitude();
                currentLongitude = location.getLongitude();

                // Actualizar el mapa y la cámara a la ubicación actual
                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                googleMap.clear();
                googleMap.addMarker(new MarkerOptions().position(currentLocation).title("Mi Ubicación Actual"));
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16));

                Toast.makeText(this, "Ubicación actual obtenida.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No se pudo obtener la ubicación actual.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado. No se puede usar ubicación actual.", Toast.LENGTH_LONG).show();
            }
        }
    }

    // --- MANEJO DE GUARDADO ---

    private void attemptSaveProperty() {
        String name = etName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (name.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Por favor, completa el nombre y la dirección.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentLatitude == 0.0 && currentLongitude == 0.0) {
            Toast.makeText(this, "Por favor, selecciona o usa la ubicación en el mapa.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserId.equals("-1")) {
            Toast.makeText(this, "Error: Usuario no identificado.", Toast.LENGTH_LONG).show();
            return;
        }

        // 6. 🛑 REEMPLAZO CRÍTICO: Guardar en Firestore (Asíncrono)
        // Reemplazamos la llamada síncrona a dbHelper.insertProperty

        firestoreManager.insertProperty(
                currentUserId,
                name,
                address,
                description,
                currentLatitude,
                currentLongitude,
                new FirestoreCallback() {
                    @Override
                    public void onUserExists(boolean exists, String userId, String userRole) {}
                    @Override
                    public void onUserRegistered(boolean success) {} // No usado, pero obligatorio

                    @Override
                    public void onSuccess(boolean success) {
                        if (success) {
                            Toast.makeText(AddPropertyActivity.this, "¡Propiedad guardada con éxito!", Toast.LENGTH_LONG).show();

                            // Redirigir a la pantalla de Mis Propiedades
                            Intent intent = new Intent(AddPropertyActivity.this, MisPropiedadesActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(AddPropertyActivity.this, "Error al guardar la propiedad.", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(AddPropertyActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );
    }
}