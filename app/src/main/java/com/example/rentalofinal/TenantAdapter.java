package com.example.rentalofinal; // 🛑 PAQUETE MIGRADO

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

// Asume que TenantDetail.java ya está en com.example.rentalofinal

public class TenantAdapter extends RecyclerView.Adapter<TenantAdapter.TenantViewHolder> {

    private final Context context;
    private final ArrayList<TenantDetail> tenantList;

    public TenantAdapter(Context context, ArrayList<TenantDetail> tenantList) {
        this.context = context;
        this.tenantList = tenantList;
    }

    @NonNull
    @Override
    public TenantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Asegúrate que R.layout.item_tenant exista
        View view = LayoutInflater.from(context).inflate(R.layout.item_tenant, parent, false);
        return new TenantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TenantViewHolder holder, int position) {
        TenantDetail tenant = tenantList.get(position);

        // 🛑 USO DE GETTERS para asignar datos
        holder.name.setText(tenant.getFullName());
        holder.email.setText(tenant.getEmail());
        holder.phone.setText("Teléfono: " + tenant.getPhoneNumber());
        holder.room.setText("Habitación: " + tenant.getRoomNumber());
        // El día de pago es un int, lo convertimos a String
        holder.paymentDay.setText(String.valueOf(tenant.getPaymentDay()));
    }

    @Override
    public int getItemCount() {
        return tenantList.size();
    }

    // Método de utilidad para actualizar la lista (puede ser necesario en VerInquilinosActivity)
    public void updateTenants(ArrayList<TenantDetail> newTenants) {
        this.tenantList.clear();
        this.tenantList.addAll(newTenants);
        notifyDataSetChanged();
    }

    public static class TenantViewHolder extends RecyclerView.ViewHolder {
        TextView name, email, phone, room, paymentDay;

        public TenantViewHolder(@NonNull View itemView) {
            super(itemView);
            // Enlazar los IDs del XML (Asegúrate de que estos IDs existan en item_tenant.xml)
            name = itemView.findViewById(R.id.text_tenant_name);
            email = itemView.findViewById(R.id.text_tenant_email);
            phone = itemView.findViewById(R.id.text_tenant_phone);
            room = itemView.findViewById(R.id.text_room_number);
            paymentDay = itemView.findViewById(R.id.text_payment_day);
        }
    }
}