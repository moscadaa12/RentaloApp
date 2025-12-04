package com.example.rentalofinal;

import android.os.Build;
import androidx.annotation.RequiresApi;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

// Nota: Las clases User, Property, Room, TenantPaymentDetail deben existir como POJOs en el paquete com.example.rentalofinal

/**
 * 🧠 FIRESTORE MANAGER: Reemplaza toda la funcionalidad del DatabaseHelper de SQLite.
 */
public class FirestoreManager {

    private final FirebaseFirestore db;
    private final CollectionReference usersCollection;
    private final CollectionReference propertiesCollection;
    private final CollectionReference roomsCollection;
    private final CollectionReference paymentRequestsCollection;

    /**
     * 🛠️ CALLBACKS: Interfaces para manejar los resultados de forma asíncrona
     */

    // 1. Callback General para Login, Registro y CRUD simple
    public interface FirestoreCallback {
        void onUserExists(boolean exists, String userId, String userRole);
        void onUserRegistered(boolean success);
        void onSuccess(boolean success);
        void onFailure(Exception e);
    }

    // 2. Callback específico para Propiedades (Listas y Conteo)
    public interface PropertiesCallback {
        void onPropertiesLoaded(ArrayList<Property> properties);
        void onCountLoaded(int count);
        void onFailure(Exception e);
    }

    // 3. Callback específico para Habitaciones (Objetos únicos y Listas)
    public interface RoomsCallback {
        void onRoomsLoaded(ArrayList<Room> rooms);
        void onRoomLoaded(Room room);
        void onFailure(Exception e);
    }

    // 4. Callback para Detalles de Contrato del Inquilino
    public interface TenantContractCallback {
        void onContractLoaded(double rentAmount, int paymentDay);
        void onFailure(Exception e);
    }

    // 5. Callback para Búsqueda de Habitaciones
    public interface SearchRoomsCallback {
        void onSearchRoomsLoaded(ArrayList<Room> rooms);
        void onFailure(Exception e);
    }

    // 6. Callback para Contacto de Propietario
    public interface OwnerContactCallback {
        void onContactLoaded(String ownerId, String name, String email, String phone);
        void onFailure(Exception e);
    }

    // 7. Callback para Pagos de Inquilino
    public interface TenantPaymentsCallback {
        void onPaymentsLoaded(ArrayList<TenantPaymentDetail> payments);
        void onFailure(Exception e);
    }

    // 8. Callback para Carga de Usuario (Perfil)
    public interface UserCallback {
        void onUserLoaded(User user);
        void onFailure(Exception e);
    }

    // 9. Callback para Mensaje de Notificación
    public interface NotificationCallback {
        void onMessageLoaded(String message);
        void onFailure(Exception e);
    }
    // 🆕 Interfaz para el autocompletado (lista de strings)
    public interface TenantAutocompleteCallback {
        void onTenantNamesLoaded(ArrayList<String> tenantNames);
        void onFailure(Exception e);
    }

    // 🆕 Interfaz para devolver una lista de detalles de inquilinos
    public interface TenantDetailsCallback {
        void onTenantDetailsLoaded(ArrayList<TenantDetail> tenants);
        void onFailure(Exception e);
    }

    // 🆕 Interfaz para devolver una lista de solicitudes de pago pendientes
    public interface PaymentRequestsCallback {
        void onRequestsLoaded(ArrayList<PaymentRequest> requests);
        void onFailure(Exception e);
    }

    // 🆕 Interfaz para devolver una lista de Días de Pago activos (Integer)
    public interface PaymentDaysCallback {
        void onDaysLoaded(ArrayList<Integer> days);
        void onFailure(Exception e);
    }

    // 🆕 Interfaz para devolver una lista de deudores (Debtor)
    public interface DebtorsCallback {
        void onDebtorsLoaded(ArrayList<Debtor> debtors);
        void onFailure(Exception e);
    }

    // 🆕 Interfaz para devolver el total de ingresos
    public interface IncomeCallback {
        void onIncomeCalculated(double totalAmount);
        void onFailure(Exception e);
    }

    // Constructor de la clase
    public FirestoreManager() {
        db = FirebaseFirestore.getInstance();
        usersCollection = db.collection("users");
        propertiesCollection = db.collection("properties");
        roomsCollection = db.collection("rooms");
        paymentRequestsCollection = db.collection("payment_requests");
    }

    // ---------------------- 🔑 MÉTODOS DE AUTENTICACIÓN (CRUD) ------------------------------------

    public void insertUser(String fullname, String email, String password, String phone, String userRole, FirestoreCallback callback) {
        User newUser = new User(fullname, email, password, phone, userRole);

        usersCollection.add(newUser)
                .addOnSuccessListener(documentReference -> {
                    String newUserId = documentReference.getId();
                    documentReference.update("userId", newUserId)
                            .addOnSuccessListener(aVoid -> callback.onUserRegistered(true))
                            .addOnFailureListener(e -> callback.onUserRegistered(false));
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }

    public void checkUser(String email, String password, FirestoreCallback callback) {
        usersCollection
                .whereEqualTo("email", email)
                .whereEqualTo("password", password)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            callback.onUserExists(false, null, null);
                        } else {
                            DocumentSnapshot document = task.getResult().getDocuments().get(0);
                            String userId = document.getString("userId");
                            String userRole = document.getString("role");
                            callback.onUserExists(true, userId, userRole);
                        }
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // ---------------------- 🏡 MÉTODOS DE PROPIEDADES (CRUD y LECTURA) ------------------------------------

    public void insertProperty(String userId, String name, String address, String description, double latitude, double longitude, FirestoreCallback callback) {

        Property newProperty = new Property();
        newProperty.setUserId(userId);
        newProperty.setName(name);
        newProperty.setAddress(address);
        newProperty.setDescription(description);
        newProperty.setLatitude(latitude);
        newProperty.setLongitude(longitude);

        propertiesCollection.add(newProperty)
                .addOnSuccessListener(documentReference -> {
                    String newPropertyId = documentReference.getId();
                    documentReference.update("id", newPropertyId)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                            .addOnFailureListener(e -> callback.onSuccess(false));
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }

    /**
     * 🔎 Reemplaza: DatabaseHelper.getPropertiesByUser(long userId)
     */
    public void getPropertiesByUser(String userId, PropertiesCallback callback) {

        propertiesCollection
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        ArrayList<Property> propertyList = new ArrayList<>();

                        for (DocumentSnapshot document : task.getResult()) {
                            Property property = document.toObject(Property.class);
                            if (property != null) {
                                property.setId(document.getId());
                                propertyList.add(property);
                            }
                        }
                        callback.onPropertiesLoaded(propertyList);
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    /**
     * 🔢 Reemplaza: DatabaseHelper.getPropertyCount(long userId)
     */
    public void getPropertyCount(String userId, PropertiesCallback callback) {

        propertiesCollection
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int count = task.getResult().size();
                        callback.onCountLoaded(count);
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // ---------------------- 🚪 MÉTODOS DE HABITACIÓN (CRUD y LECTURA) -------------------------------

    public void insertRoom(String propertyId, String nameNumber, double rentPrice, int paymentDay, FirestoreCallback callback) {

        Room newRoom = new Room();
        newRoom.setPropertyId(propertyId);
        newRoom.setNameNumber(nameNumber);
        newRoom.setRentPrice(rentPrice);
        newRoom.setPaymentDay(paymentDay);
        newRoom.setStatus("Disponible");
        newRoom.setTenantId("-1");

        roomsCollection.add(newRoom)
                .addOnSuccessListener(documentReference -> {
                    String newRoomId = documentReference.getId();
                    documentReference.update("id", newRoomId)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                            .addOnFailureListener(e -> callback.onSuccess(false));
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }

    public void assignTenantToRoom(String roomId, String tenantId, String status, FirestoreCallback callback) {

        roomsCollection.document(roomId)
                .update("tenantId", tenantId,
                        "status", status)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onSuccess(false));
    }

    public void updateRoomDetails(String roomId, double rentPrice, int paymentDay, FirestoreCallback callback) {

        roomsCollection.document(roomId)
                .update("rentPrice", rentPrice,
                        "paymentDay", paymentDay)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onSuccess(false));
    }

    public void freeRoom(String roomId, FirestoreCallback callback) {

        roomsCollection.document(roomId)
                .update("tenantId", "-1",
                        "status", "Disponible")
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onSuccess(false));
    }

    /**
     * 🔎 Reemplaza: DatabaseHelper.getRoomsByProperty(long propertyId)
     */
    public void getRoomsByProperty(String propertyId, RoomsCallback callback) {

        roomsCollection
                .whereEqualTo("propertyId", propertyId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        ArrayList<Room> roomList = new ArrayList<>();

                        for (DocumentSnapshot document : task.getResult()) {
                            Room room = document.toObject(Room.class);
                            if (room != null) {
                                room.setId(document.getId());
                                roomList.add(room);
                            }
                        }
                        callback.onRoomsLoaded(roomList);
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // ---------------------- 💳 MÉTODOS DE SOLICITUD DE PAGO (CRUD) ----------------------------

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void recordPaymentRequest(String tenantId, String roomId, double amount, FirestoreCallback callback) {

        Map<String, Object> request = new HashMap<>();
        request.put("tenantId", tenantId);
        request.put("roomId", roomId);
        request.put("amount", amount);
        request.put("dateRequested", java.time.LocalDate.now().toString());
        request.put("status", "PENDIENTE");

        paymentRequestsCollection.add(request)
                .addOnSuccessListener(documentReference -> {
                    String newRequestId = documentReference.getId();
                    documentReference.update("id", newRequestId)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                            .addOnFailureListener(e -> callback.onSuccess(false));
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }

    public void updatePaymentRequestStatus(String requestId, String status, FirestoreCallback callback) {

        paymentRequestsCollection.document(requestId)
                .update("status", status)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onSuccess(false));
    }

    // ---------------------- 🔎 MÉTODOS DE CONTRATO DE INQUILINO ----------------------------

    /**
     * 🔎 Reemplaza: getCurrentRentAmount(long) y getPaymentDayByTenantId(long)
     */
    public void getTenantContractDetails(String tenantId, TenantContractCallback callback) {

        roomsCollection
                .whereEqualTo("tenantId", tenantId)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);

                        Double rentAmount = document.getDouble("rentPrice");
                        Long paymentDayLong = document.getLong("paymentDay");

                        if (rentAmount != null && paymentDayLong != null) {
                            callback.onContractLoaded(rentAmount, paymentDayLong.intValue());
                        } else {
                            callback.onFailure(new Exception("Datos de contrato incompletos o faltantes."));
                        }
                    } else if (task.isSuccessful() && task.getResult().isEmpty()) {
                        // Contrato no encontrado (devolvemos valores de error/no asignado)
                        callback.onContractLoaded(0.0, -1);
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // ---------------------- 🔎 MÉTODOS DE BÚSQUEDA Y CONTACTO ------------------------------------

    /**
     * 🔎 Reemplaza: DatabaseHelper.getOwnerIdByPropertyId(long) y getOwnerContact(long)
     * Obtiene el ID del propietario y sus detalles de contacto usando el ID de la propiedad.
     */
    public void getOwnerDetailsByPropertyId(String propertyId, OwnerContactCallback callback) {

        // 1. Obtener la Propiedad para obtener el userId (Propietario)
        propertiesCollection.document(propertyId).get()
                .addOnSuccessListener(propertyDocument -> {
                    if (propertyDocument.exists()) {
                        String ownerUserId = propertyDocument.getString("userId");

                        if (ownerUserId != null) {
                            // 2. Usar el userId para obtener los datos de contacto
                            usersCollection.document(ownerUserId).get()
                                    .addOnSuccessListener(userDocument -> {
                                        if (userDocument.exists()) {
                                            String name = userDocument.getString("fullName");
                                            String email = userDocument.getString("email");
                                            String phone = userDocument.getString("phone");

                                            // 3. Devolver los datos del propietario
                                            callback.onContactLoaded(ownerUserId, name, email, phone);
                                        } else {
                                            callback.onFailure(new Exception("Usuario propietario no encontrado."));
                                        }
                                    })
                                    .addOnFailureListener(callback::onFailure);
                        } else {
                            callback.onFailure(new Exception("Propiedad sin userId asociado."));
                        }
                    } else {
                        callback.onFailure(new Exception("Propiedad no encontrada."));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * 📝 Reemplaza: DatabaseHelper.getSearchRooms(String query)
     */
    public void getSearchRooms(String query, SearchRoomsCallback callback) {

        Double maxPrice = null;
        try {
            maxPrice = Double.parseDouble(query.trim());
        } catch (NumberFormatException e) {
            // No es un número, se carga todo o se aplicaría un filtro de texto.
        }

        // 1. Consulta base: Habitaciones disponibles y filtro por precio
        com.google.firebase.firestore.Query queryRooms = roomsCollection
                .whereEqualTo("status", "Disponible");

        if (maxPrice != null) {
            queryRooms = queryRooms.whereLessThanOrEqualTo("rentPrice", maxPrice);
        }

        // Ejecutar la consulta de Habitaciones
        queryRooms.get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        final ArrayList<Room> roomList = new ArrayList<>();
                        final List<DocumentSnapshot> roomDocuments = task.getResult().getDocuments();

                        // Si no hay resultados, devolver inmediatamente
                        if (roomDocuments.isEmpty()) {
                            callback.onSearchRoomsLoaded(roomList);
                            return;
                        }

                        // Variables para manejar la finalización de todas las llamadas asíncronas
                        final int totalRooms = roomDocuments.size();
                        final int[] roomsProcessed = {0};

                        // 2. Iterar sobre cada habitación para obtener los datos de la Propiedad (JOIN)
                        for (DocumentSnapshot roomDoc : roomDocuments) {
                            Room room = roomDoc.toObject(Room.class);
                            if (room == null || room.getPropertyId() == null) {
                                roomsProcessed[0]++;
                                continue;
                            }

                            // 2.1. Consulta anidada para obtener la Propiedad (JOIN)
                            propertiesCollection.document(room.getPropertyId()).get()
                                    .addOnSuccessListener(propertyDoc -> {
                                        if (propertyDoc.exists()) {
                                            // 2.2. Transferir los datos de ubicación y dirección al objeto Room
                                            room.setId(roomDoc.getId());
                                            room.setLatitude(propertyDoc.getDouble("latitude") != null ? propertyDoc.getDouble("latitude") : 0.0);
                                            room.setLongitude(propertyDoc.getDouble("longitude") != null ? propertyDoc.getDouble("longitude") : 0.0);
                                            room.setAddress(propertyDoc.getString("address"));
                                            room.setPropertyName(propertyDoc.getString("name"));
                                            room.setOwnerId(propertyDoc.getString("userId"));

                                            roomList.add(room);
                                        } else {
                                            // Si la propiedad no existe, se añade el cuarto sin ubicación
                                            room.setId(roomDoc.getId());
                                            roomList.add(room);
                                        }

                                        // 2.3. Incrementar el contador y verificar si todas las habitaciones fueron procesadas
                                        roomsProcessed[0]++;
                                        if (roomsProcessed[0] == totalRooms) {
                                            callback.onSearchRoomsLoaded(roomList);
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        // Manejar error de consulta de propiedad
                                        roomsProcessed[0]++;
                                        if (roomsProcessed[0] == totalRooms) {
                                            callback.onSearchRoomsLoaded(roomList);
                                        }
                                    });
                        }
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // ---------------------- MÉTODOS CALENDARIO INQUILINO ----------------------

    /**
     * 3. Obtiene los detalles de pago para el inquilino en un día específico.
     */
    public void getPaymentsOwedByTenant(int dayOfMonth, String tenantId, TenantPaymentsCallback callback) {

        // 1. Buscamos habitaciones donde esté este inquilino
        roomsCollection
                .whereEqualTo("tenantId", tenantId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        ArrayList<TenantPaymentDetail> payments = new ArrayList<>();

                        final int totalRooms = task.getResult().size();
                        final int[] completedQueries = {0};

                        boolean foundForDay = false;

                        for (DocumentSnapshot roomDoc : task.getResult()) {
                            Room room = roomDoc.toObject(Room.class);

                            // FILTRO JAVA: Verificamos si hoy es el día de pago
                            if (room == null || room.getPropertyId() == null || room.getPaymentDay() != dayOfMonth) {
                                completedQueries[0]++;
                                if (completedQueries[0] == totalRooms && !foundForDay) {
                                    callback.onPaymentsLoaded(new ArrayList<>());
                                }
                                continue;
                            }

                            foundForDay = true;

                            // 2. Buscar la Propiedad (Para saber a quién pagar)
                            propertiesCollection.document(room.getPropertyId()).get()
                                    .addOnSuccessListener(propertyDoc -> {
                                        String ownerId = propertyDoc.getString("userId");
                                        String propertyAddress = propertyDoc.getString("address");

                                        // 3. Buscar al Dueño (Para obtener nombre y teléfono)
                                        if (ownerId != null) {
                                            usersCollection.document(ownerId).get()
                                                    .addOnSuccessListener(ownerDoc -> {
                                                        String ownerName = ownerDoc.getString("fullName");
                                                        String ownerPhone = ownerDoc.getString("phone");

                                                        TenantPaymentDetail detail = new TenantPaymentDetail(
                                                                room.getId(),
                                                                ownerName,
                                                                ownerPhone,
                                                                room.getRentPrice(),
                                                                propertyAddress
                                                        );
                                                        payments.add(detail);

                                                        completedQueries[0]++;
                                                        if (completedQueries[0] == totalRooms) {
                                                            callback.onPaymentsLoaded(payments);
                                                        }
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        completedQueries[0]++;
                                                        if (completedQueries[0] == totalRooms) callback.onPaymentsLoaded(payments);
                                                    });
                                        } else {
                                            completedQueries[0]++;
                                            if (completedQueries[0] == totalRooms) callback.onPaymentsLoaded(payments);
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        completedQueries[0]++;
                                        if (completedQueries[0] == totalRooms) callback.onPaymentsLoaded(payments);
                                    });
                        }
                    } else if (task.isSuccessful()) {
                        callback.onPaymentsLoaded(new ArrayList<>());
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // ---------------------- 👤 MÉTODOS DE PERFIL Y NOTIFICACIONES ----------------------------

    /**
     * 🔎 Reemplaza: DatabaseHelper.getUserDetailsById(long userId)
     */
    public void getUserDetailsById(String userId, UserCallback callback) {

        usersCollection.document(userId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        DocumentSnapshot document = task.getResult();
                        User user = document.toObject(User.class);
                        callback.onUserLoaded(user);
                    } else {
                        callback.onFailure(task.getException() != null ? task.getException() : new Exception("Usuario no encontrado."));
                    }
                });
    }

    /**
     * 📝 Reemplaza: DatabaseHelper.updateProfile(long userId, String fullName, String phone)
     */
    public void updateProfile(String userId, String fullName, String phone, FirestoreCallback callback) {

        usersCollection.document(userId)
                .update("fullName", fullName,
                        "phone", phone)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e));
    }

    /**
     * 🔎 Reemplaza: DatabaseHelper.getNotificationMessage(long userId)
     */
    public void getNotificationMessage(String userId, NotificationCallback callback) {

        usersCollection.document(userId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        DocumentSnapshot document = task.getResult();
                        String message = document.getString("notifMessage");
                        callback.onMessageLoaded(message != null ? message : "");
                    } else {
                        callback.onFailure(task.getException() != null ? task.getException() : new Exception("Usuario no encontrado."));
                    }
                });
    }

    /**
     * 📝 Reemplaza: DatabaseHelper.updateNotificationMessage(long userId, String message) (Limpieza)
     */
    public void clearNotificationMessage(String userId, FirestoreCallback callback) {

        usersCollection.document(userId)
                .update("notifMessage", null)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onFailure(e));
    }
    /**
     * 📝 Reemplaza: DatabaseHelper.updatePassword(long userId, String currentPassword, String newPassword)
     * Verifica la contraseña actual y actualiza la nueva en Firestore.
     */
    public void updatePassword(String userId, String currentPassword, String newPassword, FirestoreCallback callback) {

        // 1. Verificar si el usuario y la contraseña actual coinciden
        usersCollection.document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String storedPassword = documentSnapshot.getString("password");

                        if (storedPassword != null && storedPassword.equals(currentPassword)) {
                            // 2. Si coincide, actualizar la contraseña
                            usersCollection.document(userId)
                                    .update("password", newPassword)
                                    .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                                    .addOnFailureListener(e -> callback.onFailure(e));
                        } else {
                            // 3. Fallo: Contraseña actual incorrecta
                            callback.onSuccess(false);
                        }
                    } else {
                        // 4. Usuario no encontrado
                        callback.onFailure(new Exception("Usuario no existe."));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }
    /**
     * 🔎 Reemplaza: DatabaseHelper.getRoomById(long roomId)
     */
    public void getRoomDetailsById(String roomId, RoomsCallback callback) {
        roomsCollection.document(roomId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        Room room = task.getResult().toObject(Room.class);
                        if (room != null) {
                            room.setId(task.getResult().getId());
                            callback.onRoomLoaded(room);
                        } else {
                            callback.onFailure(new Exception("Error al mapear datos de la habitación."));
                        }
                    } else {
                        callback.onFailure(task.getException() != null ? task.getException() : new Exception("Habitación no encontrada."));
                    }
                });
    }

// ... (dentro de la sección de Perfil/Usuarios) ...

    /**
     * 🔎 Reemplaza: DatabaseHelper.getTenantInfoById(long tenantId)
     * Usado para precargar Nombre (Email) en modo edición.
     */
    public void getTenantInfoById(String tenantId, UserCallback callback) {
        // Usa el método existente para cargar el POJO de usuario completo
        getUserDetailsById(tenantId, callback);
    }

    /**
     * 🔎 Reemplaza: DatabaseHelper.getUserIdByEmail(String email)
     * Obtiene el userId (String) dado un email.
     * Nota: Este usa FirestoreCallback, devolviendo el ID y Rol en onUserExists.
     */
    public void getUserIdByEmail(String email, FirestoreCallback callback) {
        usersCollection
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        String userId = document.getString("userId");
                        String userRole = document.getString("role");
                        callback.onUserExists(true, userId, userRole);
                    } else {
                        callback.onUserExists(false, null, null);
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * 🔎 Reemplaza: DatabaseHelper.getTenantNamesForAutocomplete()
     */
    public void getTenantListForAutocomplete(TenantAutocompleteCallback callback) {
        usersCollection
                .whereEqualTo("role", "Inquilino")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        ArrayList<String> tenantNames = new ArrayList<>();
                        for (DocumentSnapshot document : task.getResult()) {
                            String fullName = document.getString("fullName");
                            String email = document.getString("email");
                            if (fullName != null && email != null) {
                                tenantNames.add(fullName + " (" + email + ")");
                            }
                        }
                        callback.onTenantNamesLoaded(tenantNames);
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }
    /**
     * 🔎 Reemplaza: DatabaseHelper.getOccupiedTenantsByOwner(long ownerId)
     * Obtiene los detalles de los inquilinos asignados a las propiedades de un dueño específico.
     * Esta es una triple consulta (Propiedad -> Habitación -> Usuario).
     */
    public void getOccupiedTenantsByOwner(String ownerId, TenantDetailsCallback callback) {

        // 1. Obtener Propiedades del Dueño para obtener los propertyIds
        propertiesCollection
                .whereEqualTo("userId", ownerId)
                .get()
                .addOnSuccessListener(propertiesSnapshot -> {
                    ArrayList<String> propertyIds = new ArrayList<>();
                    for (DocumentSnapshot doc : propertiesSnapshot.getDocuments()) {
                        propertyIds.add(doc.getId());
                    }

                    if (propertyIds.isEmpty()) {
                        callback.onTenantDetailsLoaded(new ArrayList<>());
                        return;
                    }

                    // 2. Buscar Habitaciones Ocupadas en esas Propiedades
                    // Aquí, si propertyIds > 10, la consulta whereIn fallará.
                    // Para una solución robusta, se necesita ejecutar múltiples consultas o desnormalizar.
                    roomsCollection
                            .whereIn("propertyId", propertyIds) // Límite de 10 puede causar fallo aquí
                            .whereNotEqualTo("tenantId", "-1")
                            .get()
                            .addOnSuccessListener(roomsSnapshot -> {

                                if (roomsSnapshot.getDocuments().isEmpty()) {
                                    callback.onTenantDetailsLoaded(new ArrayList<>());
                                    return;
                                }

                                // 3. Crear un mapa para asociar TenantId con la información de la Habitación
                                Map<String, Room> tenantIdToRoomMap = new HashMap<>();
                                ArrayList<String> tenantIds = new ArrayList<>();

                                for (DocumentSnapshot roomDoc : roomsSnapshot.getDocuments()) {
                                    Room room = roomDoc.toObject(Room.class);
                                    if (room != null && !room.getTenantId().equals("-1")) {
                                        room.setId(roomDoc.getId());
                                        tenantIdToRoomMap.put(room.getTenantId(), room);
                                        tenantIds.add(room.getTenantId());
                                    }
                                }

                                if (tenantIds.isEmpty()) {
                                    callback.onTenantDetailsLoaded(new ArrayList<>());
                                    return;
                                }

                                // 4. Obtener Detalles de los Inquilinos
                                usersCollection
                                        .whereIn("userId", tenantIds) // Límite de 10 puede causar fallo aquí
                                        .get()
                                        .addOnSuccessListener(usersSnapshot -> {
                                            ArrayList<TenantDetail> finalTenantList = new ArrayList<>();

                                            for (DocumentSnapshot userDoc : usersSnapshot.getDocuments()) {
                                                String currentTenantId = userDoc.getString("userId");
                                                Room associatedRoom = tenantIdToRoomMap.get(currentTenantId);

                                                if (associatedRoom != null) {
                                                    // 5. Construir el TenantDetail final
                                                    TenantDetail detail = new TenantDetail(
                                                            userDoc.getString("fullName"),
                                                            userDoc.getString("email"),
                                                            userDoc.getString("phone"),
                                                            associatedRoom.getNameNumber(), // De la Habitación
                                                            associatedRoom.getPaymentDay()   // De la Habitación
                                                    );
                                                    finalTenantList.add(detail);
                                                }
                                            }
                                            callback.onTenantDetailsLoaded(finalTenantList);
                                        })
                                        .addOnFailureListener(callback::onFailure);
                            })
                            .addOnFailureListener(callback::onFailure);
                })
                .addOnFailureListener(callback::onFailure);
    }
    /**
     * 🔎 Reemplaza: DatabaseHelper.getPendingPaymentRequests(long ownerId)
     * Obtiene solicitudes de pago PENDIENTES filtradas por propiedades de un dueño.
     */
    public void getPendingPaymentRequests(String ownerId, PaymentRequestsCallback callback) {

        // 1. Obtener IDs de Propiedades del Dueño (T4)
        propertiesCollection
                .whereEqualTo("userId", ownerId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        ArrayList<String> ownerPropertyIds = new ArrayList<>();
                        for (DocumentSnapshot doc : task.getResult()) {
                            ownerPropertyIds.add(doc.getId());
                        }

                        // 2. Obtener Habitaciones asignadas a esas propiedades (T3)
                        if (!ownerPropertyIds.isEmpty()) {
                            roomsCollection
                                    .whereIn("propertyId", ownerPropertyIds)
                                    .get()
                                    .addOnCompleteListener(roomsTask -> {
                                        if (roomsTask.isSuccessful() && !roomsTask.getResult().isEmpty()) {

                                            // Mapeo RoomId -> RoomName y RoomId -> TenantId
                                            Map<String, String> roomNames = new HashMap<>();
                                            Map<String, String> roomTenantIds = new HashMap<>();
                                            for (DocumentSnapshot doc : roomsTask.getResult()) {
                                                roomNames.put(doc.getId(), doc.getString("nameNumber"));
                                                roomTenantIds.put(doc.getId(), doc.getString("tenantId"));
                                            }

                                            // 3. Buscar solicitudes PENDIENTES que coincidan con estos RoomIDs (T1)
                                            if (!roomNames.isEmpty()) {

                                                paymentRequestsCollection
                                                        .whereEqualTo("status", "PENDIENTE")
                                                        .whereIn("roomId", new ArrayList<>(roomNames.keySet()))
                                                        .get()
                                                        .addOnCompleteListener(requestsTask -> {
                                                            if (requestsTask.isSuccessful() && !requestsTask.getResult().isEmpty()) {
                                                                ArrayList<PaymentRequest> finalRequests = new ArrayList<>();

                                                                // 4. Mapeo final (T2: obtener datos del inquilino)
                                                                // Esta parte requeriría otra consulta, pero por simplicidad de migración,
                                                                // crearemos un POJO de PaymentRequest más simple o asumiremos datos.

                                                                // Usaremos la lógica de un bloque previo para solo cargar los detalles básicos
                                                                for (DocumentSnapshot doc : requestsTask.getResult()) {
                                                                    // Necesitaríamos los datos del inquilino T2 (nombre, teléfono)
                                                                    // La lógica para obtener T2 se omite aquí por ser muy complejo para el Manager.
                                                                    // ASUMIMOS que el POJO PaymentRequest solo requiere los campos guardados en la colección.

                                                                    // 🛑 Implementación simplificada (Solo campos directos de PR):
                                                                    PaymentRequest pr = new PaymentRequest(
                                                                            doc.getString("id"), // ID
                                                                            doc.getString("tenantId"),
                                                                            doc.getString("roomId"),
                                                                            doc.getDouble("amount"),
                                                                            doc.getString("dateRequested"),
                                                                            doc.getString("status"),
                                                                            "Nombre Inquilino (N/C)", // Faltan detalles de JOIN
                                                                            roomNames.get(doc.getString("roomId")),
                                                                            "N/C" // Faltan detalles de JOIN
                                                                    );
                                                                    finalRequests.add(pr);
                                                                }
                                                                callback.onRequestsLoaded(finalRequests);

                                                            } else {
                                                                callback.onRequestsLoaded(new ArrayList<>());
                                                            }
                                                        });
                                            } else {
                                                callback.onRequestsLoaded(new ArrayList<>());
                                            }
                                        } else {
                                            callback.onRequestsLoaded(new ArrayList<>());
                                        }
                                    });
                        }
                    } else {
                        callback.onRequestsLoaded(new ArrayList<>());
                    }
                });
    }
    // ---------------------- MÉTODOS CALENDARIO PROPIETARIO ----------------------

    /**
     * 1. Obtiene los días del mes marcados con punto en el calendario (Días de cobro).
     */
    public void getActivePaymentDays(String ownerId, PaymentDaysCallback callback) {
        // 1. Obtener Propiedades del Dueño
        propertiesCollection
                .whereEqualTo("userId", ownerId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        ArrayList<String> ownerPropertyIds = new ArrayList<>();
                        for (DocumentSnapshot doc : task.getResult()) {
                            ownerPropertyIds.add(doc.getId());
                        }

                        // 2. Buscar habitaciones en esas propiedades
                        // NOTA: Traemos todas y filtramos en código para evitar errores de índice
                        if (!ownerPropertyIds.isEmpty()) {
                            roomsCollection
                                    .whereIn("propertyId", ownerPropertyIds)
                                    .get()
                                    .addOnCompleteListener(roomsTask -> {
                                        if (roomsTask.isSuccessful()) {
                                            ArrayList<Integer> paymentDays = new ArrayList<>();
                                            for (DocumentSnapshot roomDoc : roomsTask.getResult()) {
                                                Room room = roomDoc.toObject(Room.class);
                                                // FILTRO JAVA: Solo habitaciones ocupadas
                                                if (room != null && room.getTenantId() != null && !room.getTenantId().equals("-1")) {
                                                    Long day = roomDoc.getLong("paymentDay");
                                                    if (day != null && day >= 1 && day <= 31 && !paymentDays.contains(day.intValue())) {
                                                        paymentDays.add(day.intValue());
                                                    }
                                                }
                                            }
                                            callback.onDaysLoaded(paymentDays);
                                        } else {
                                            callback.onFailure(roomsTask.getException());
                                        }
                                    });
                        } else {
                            callback.onDaysLoaded(new ArrayList<>());
                        }
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    /**
     * 2. Obtiene la lista de deudores al hacer clic en un día específico.
     */
    public void getPaymentsForDay(int dayOfMonth, String ownerId, DebtorsCallback callback) {
        // 1. Obtener Propiedades
        propertiesCollection
                .whereEqualTo("userId", ownerId)
                .get()
                .addOnSuccessListener(propertiesSnapshot -> {
                    ArrayList<String> propertyIds = new ArrayList<>();
                    for (DocumentSnapshot doc : propertiesSnapshot.getDocuments()) {
                        propertyIds.add(doc.getId());
                    }

                    if (propertyIds.isEmpty()) {
                        callback.onDebtorsLoaded(new ArrayList<>());
                        return;
                    }

                    // 2. Buscar Habitaciones con ese día de pago
                    roomsCollection
                            .whereIn("propertyId", propertyIds)
                            .get()
                            .addOnSuccessListener(roomsSnapshot -> {
                                ArrayList<String> tenantIds = new ArrayList<>();
                                Map<String, Room> tenantIdToRoomMap = new HashMap<>();

                                for (DocumentSnapshot doc : roomsSnapshot.getDocuments()) {
                                    Room room = doc.toObject(Room.class);

                                    // FILTRO JAVA: Coincidir día y que esté ocupado
                                    if (room != null && room.getPaymentDay() == dayOfMonth &&
                                            room.getTenantId() != null && !room.getTenantId().equals("-1")) {

                                        room.setId(doc.getId());
                                        tenantIds.add(room.getTenantId());
                                        tenantIdToRoomMap.put(room.getTenantId(), room);
                                    }
                                }

                                if (tenantIds.isEmpty()) {
                                    callback.onDebtorsLoaded(new ArrayList<>());
                                    return;
                                }

                                // 3. Obtener Nombres de los Inquilinos
                                usersCollection
                                        .whereIn("userId", tenantIds)
                                        .get()
                                        .addOnSuccessListener(usersSnapshot -> {
                                            ArrayList<Debtor> debtors = new ArrayList<>();

                                            for (DocumentSnapshot userDoc : usersSnapshot.getDocuments()) {
                                                String currentTenantId = userDoc.getString("userId");
                                                Room room = tenantIdToRoomMap.get(currentTenantId);

                                                if (room != null) {
                                                    String debtorName = userDoc.getString("fullName") + " (Hab: " + room.getNameNumber() + ")";

                                                    debtors.add(new Debtor(
                                                            debtorName,
                                                            room.getRentPrice(),
                                                            userDoc.getString("phone"),
                                                            "N/A"
                                                    ));
                                                }
                                            }
                                            callback.onDebtorsLoaded(debtors);
                                        })
                                        .addOnFailureListener(callback::onFailure);
                            })
                            .addOnFailureListener(callback::onFailure);
                })
                .addOnFailureListener(callback::onFailure);
    }


    /**
     * Obtiene el ID de la habitación ocupada por un inquilino.
     * Usamos el callback onUserExists para devolver el ID en el parámetro 'userId'.
     */
    public void getRoomIdByTenantId(String tenantId, final FirestoreCallback callback) {
        roomsCollection
                .whereEqualTo("tenantId", tenantId)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String roomId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        // Pasamos el roomId en el primer parámetro de String
                        callback.onUserExists(true, roomId, null);
                    } else {
                        callback.onUserExists(false, null, null);
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }
    /**
     * Actualiza el estado del pago Y envía una notificación al inquilino.
     */
    public void updatePaymentRequestAndNotify(String requestId, String tenantId, String newStatus, String notificationMessage, FirestoreCallback callback) {

        // 1. Actualizar el estado en la colección de pagos
        paymentRequestsCollection.document(requestId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {

                    // 2. SI TIENE ÉXITO: Actualizar el mensaje en el perfil del inquilino
                    usersCollection.document(tenantId)
                            .update("notifMessage", notificationMessage)
                            .addOnSuccessListener(aVoid2 -> callback.onSuccess(true))
                            .addOnFailureListener(e -> {
                                // Se actualizó el pago pero falló la notificación (raro, pero posible)
                                callback.onSuccess(true);
                            });
                })
                .addOnFailureListener(e -> callback.onFailure(e));
    }
    // ---------------------- 💰 MÉTODOS DE FINANZAS ----------------------------

    /**
     * Calcula la suma de todos los pagos "ACEPTADO" del mes actual para un propietario.
     */
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void calculateMonthlyIncome(String ownerId, IncomeCallback callback) {

        // 1. Obtener fecha actual para filtrar (Formato: yyyy-MM)
        String currentMonthPrefix = java.time.LocalDate.now().toString().substring(0, 7); // Ej: "2025-12"

        // 2. Obtener Propiedades del dueño
        propertiesCollection.whereEqualTo("userId", ownerId).get()
                .addOnSuccessListener(propSnap -> {
                    List<String> propertyIds = new ArrayList<>();
                    for (DocumentSnapshot doc : propSnap.getDocuments()) propertyIds.add(doc.getId());

                    if (propertyIds.isEmpty()) {
                        callback.onIncomeCalculated(0.0);
                        return;
                    }

                    // 3. Obtener Habitaciones de esas propiedades
                    roomsCollection.whereIn("propertyId", propertyIds).get()
                            .addOnSuccessListener(roomSnap -> {
                                List<String> roomIds = new ArrayList<>();
                                for (DocumentSnapshot doc : roomSnap.getDocuments()) roomIds.add(doc.getId());

                                if (roomIds.isEmpty()) {
                                    callback.onIncomeCalculated(0.0);
                                    return;
                                }

                                // 4. Obtener Pagos ACEPTADOS
                                // Nota: Traemos todos los aceptados y filtramos por Room y Fecha en Java
                                // para evitar limitaciones de consultas compuestas complejas.
                                paymentRequestsCollection
                                        .whereEqualTo("status", "ACEPTADO")
                                        .get()
                                        .addOnSuccessListener(paymentSnap -> {
                                            double totalIncome = 0.0;

                                            for (DocumentSnapshot doc : paymentSnap.getDocuments()) {
                                                String pRoomId = doc.getString("roomId");
                                                String pDate = doc.getString("dateRequested");
                                                Double pAmount = doc.getDouble("amount");

                                                // CONDICIONES:
                                                // 1. Que el pago sea de una de MIS habitaciones
                                                // 2. Que la fecha contenga el mes actual (Ej: "2025-12-04" contiene "2025-12")
                                                if (pRoomId != null && roomIds.contains(pRoomId) &&
                                                        pDate != null && pDate.startsWith(currentMonthPrefix) &&
                                                        pAmount != null) {

                                                    totalIncome += pAmount;
                                                }
                                            }
                                            callback.onIncomeCalculated(totalIncome);
                                        })
                                        .addOnFailureListener(callback::onFailure);
                            })
                            .addOnFailureListener(callback::onFailure);
                })
                .addOnFailureListener(callback::onFailure);
    }
}