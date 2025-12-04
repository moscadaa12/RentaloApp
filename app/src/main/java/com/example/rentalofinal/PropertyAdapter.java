package com.example.rentalofinal; // 🛑 PAQUETE MIGRADO

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List; // Usamos List para mayor flexibilidad
import java.util.ArrayList;

// Asume que Property.java ya está en com.example.rentalofinal

public class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.PropertyViewHolder> {

    // Lista de propiedades: Usamos List para la inyección de la lista
    private final List<Property> propertyList;
    private final OnPropertyClickListener listener;

    // Interfaz para manejar el evento de clic en la actividad principal
    public interface OnPropertyClickListener {
        // 🛑 El POJO Property debe ser de este paquete (com.example.rentalofinal)
        void onPropertyClick(Property item);
    }

    // Constructor: Recibe List<Property>
    public PropertyAdapter(List<Property> propertyList, OnPropertyClickListener listener) {
        this.propertyList = propertyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PropertyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_property, parent, false);
        return new PropertyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PropertyViewHolder holder, int position) {
        Property property = propertyList.get(position);
        holder.bind(property, listener);
    }

    @Override
    public int getItemCount() {
        return propertyList.size();
    }

    // Método para actualizar la lista (opcional, pero útil)
    public void updateList(ArrayList<Property> newList) {
        this.propertyList.clear();
        this.propertyList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class PropertyViewHolder extends RecyclerView.ViewHolder {
        public TextView name, address, description;

        public PropertyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.text_property_name);
            address = itemView.findViewById(R.id.text_property_address);
            description = itemView.findViewById(R.id.text_property_description);
        }

        // El método bind es quien asigna los valores a los TextViews
        public void bind(final Property item, final OnPropertyClickListener listener) {
            // 🛑 Uso de GETTERS para asegurar el acceso a los campos del POJO de Firebase
            name.setText(item.getName());
            address.setText(item.getAddress());
            description.setText(item.getDescription());

            // Lógica para manejar clics
            itemView.setOnClickListener(v -> listener.onPropertyClick(item));
        }
    }
}