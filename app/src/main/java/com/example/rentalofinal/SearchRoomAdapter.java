package com.example.rentalofinal; // 🛑 PAQUETE MIGRADO

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import androidx.annotation.NonNull;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

// Las clases Room y RoomViewHolder se asumen ahora en este paquete: com.example.rentalofinal

public class SearchRoomAdapter extends RecyclerView.Adapter<SearchRoomAdapter.RoomViewHolder> {

    private final Context context;
    private List<Room> rooms;
    private final OnRoomClickListener listener;

    // Interfaz actualizada para manejar ambos clics
    public interface OnRoomClickListener {
        void onRoomClick(Room room);              // Para el mapa (clic en la tarjeta completa)
        void onContactClick(String ownerId);      // 🛑 TIPO MIGRADO: ownerId ahora es String
    }

    public SearchRoomAdapter(Context context, List<Room> rooms, OnRoomClickListener listener) {
        this.context = context;
        this.rooms = rooms;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room_card, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);

        // 1. Asignación de Datos (Usamos Getters, buena práctica)
        holder.propertyName.setText(room.getPropertyName());
        holder.roomName.setText(room.getNameNumber());
        holder.roomPrice.setText(String.format(Locale.getDefault(), "S/ %.2f", room.getRentPrice()));

        // 2. Ubicación Detallada
        String locationText = extractLocationFromAddress(room.getAddress());
        holder.roomLocation.setText(locationText);

        // 3. Lógica de clic en la Tarjeta (Lanza el mapa)
        holder.itemView.setOnClickListener(v -> listener.onRoomClick(room));

        // 4. LÓGICA DEL BOTÓN DE CONTACTO
        // 🛑 TIPO MIGRADO: ownerId es String
        final String ownerId = room.getOwnerId();

        holder.contactOwnerButton.setOnClickListener(v -> {
            // Asume que el ID de un propietario válido es un String que NO es "-1"
            if (ownerId != null && !ownerId.equals("-1")) {
                // Delega la acción de contacto a la Activity, pasando el String ID
                listener.onContactClick(ownerId);
            } else {
                Context itemViewContext = holder.itemView.getContext();
                Toast.makeText(itemViewContext, "Propietario no asignado o ID inválido.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Intenta extraer el Distrito y la Ciudad de la dirección completa (separada por comas).
     */
    private String extractLocationFromAddress(String address) {
        if (address == null || address.isEmpty()) return "Ubicación desconocida";

        String[] parts = address.split(",");
        if (parts.length >= 2) {
            String part1 = parts[parts.length - 2].trim();
            String part2 = parts[parts.length - 1].trim();
            return part1 + ", " + part2;
        } else {
            return parts[0].trim();
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    public void updateRooms(List<Room> newRooms) {
        this.rooms = newRooms;
        notifyDataSetChanged();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {

        TextView propertyName, roomLocation;
        TextView roomName, roomPrice, roomAddress;
        Button contactOwnerButton;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);

            roomName = itemView.findViewById(R.id.text_room_name);
            roomPrice = itemView.findViewById(R.id.text_room_price);
            roomAddress = itemView.findViewById(R.id.text_room_address);

            propertyName = itemView.findViewById(R.id.text_property_name);
            roomLocation = itemView.findViewById(R.id.text_room_location);
            contactOwnerButton = itemView.findViewById(R.id.btn_contact_room_owner);
        }
    }
}