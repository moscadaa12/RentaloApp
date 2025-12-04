package com.example.rentalofinal; // 🛑 PAQUETE MIGRADO

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.text.NumberFormat;
import java.util.List; // Usamos List para la flexibilidad del constructor
import java.util.Locale;

// Asume que Room.java ya está en com.example.rentalofinal

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    // Cambiamos a List para la flexibilidad
    private final List<Room> roomList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Room item);
    }

    // Usamos List en el constructor
    public RoomAdapter(List<Room> roomList, OnItemClickListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Asegúrate que R.layout.item_room exista en tu proyecto
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);
        holder.bind(room, listener);
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    // Método de utilidad para actualizar la lista (puede ser necesario en PropertyDetailsActivity)
    public void updateRooms(ArrayList<Room> newRooms) {
        this.roomList.clear();
        this.roomList.addAll(newRooms);
        notifyDataSetChanged();
    }


    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        public ImageView iconRoom;
        public TextView nameNumber, rentPrice, roomStatus;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asegúrate que los IDs de las vistas sean correctos
            iconRoom = itemView.findViewById(R.id.icon_room);
            nameNumber = itemView.findViewById(R.id.text_room_name);
            rentPrice = itemView.findViewById(R.id.text_rent_price);
            roomStatus = itemView.findViewById(R.id.text_room_status);
        }

        public void bind(final Room item, final OnItemClickListener listener) {

            // 🛑 Uso de GETTERS para asegurar el acceso a los campos del POJO de Firebase
            nameNumber.setText(item.getNameNumber());

            // Formatear el precio a moneda local (S/)
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));
            // 🛑 Uso de GETTER
            rentPrice.setText(formatter.format(item.getRentPrice()));

            // Icono estático de la habitación (Se mantiene)
            iconRoom.setImageResource(R.drawable.ic_room_24);

            // --- LÓGICA DE ESTADO DINÁMICO ---
            // 🛑 Uso de GETTER
            if ("Ocupado".equalsIgnoreCase(item.getStatus())) {
                roomStatus.setText("Ocupado");
                // Asegúrate que R.drawable.bg_status_occupied exista
                roomStatus.setBackgroundResource(R.drawable.bg_status_occupied);
            } else {
                roomStatus.setText("Disponible");
                // Asegúrate que R.drawable.bg_status_available exista
                roomStatus.setBackgroundResource(R.drawable.bg_status_available);
            }
            // ----------------------------------------------------

            // Lógica para manejar clics en cada ítem de la lista
            itemView.setOnClickListener(v -> listener.onItemClick(item));
        }
    }

}