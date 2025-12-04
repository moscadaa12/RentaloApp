package com.example.rentalofinal; // 🛑 PAQUETE MIGRADO

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Asume que TenantPaymentDetail es ahora de com.example.rentalofinal

public class TenantPaymentAdapter extends RecyclerView.Adapter<TenantPaymentAdapter.PaymentViewHolder> {

    private final Context context;
    // 🛑 IMPORTANTE: Asegúrate que esta lista contenga el modelo TenantPaymentDetail del paquete final.
    private List<TenantPaymentDetail> payments;

    public TenantPaymentAdapter(Context context, ArrayList<TenantPaymentDetail> payments) {
        this.context = context;
        this.payments = payments;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Asegúrate que R.layout.item_tenant_payment_detail exista
        View view = LayoutInflater.from(context).inflate(R.layout.item_tenant_payment_detail, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        TenantPaymentDetail detail = payments.get(position);

        // 1. Propietario (Usando Getters del POJO)
        holder.ownerName.setText(String.format("Pagar a: %s", detail.getOwnerName()));

        // 2. Dirección de la Propiedad
        holder.propertyAddress.setText(String.format("Propiedad: %s", detail.getPropertyAddress()));

        // 3. Monto (Formato de moneda)
        holder.amount.setText(String.format(Locale.getDefault(), "S/ %.2f", detail.getAmount()));

        // 4. Número de celular
        holder.ownerPhone.setText(String.format("Celular: %s", detail.getOwnerPhone()));
    }

    @Override
    public int getItemCount() {
        return payments.size();
    }

    public void updatePayments(List<TenantPaymentDetail> newPayments) {
        this.payments = newPayments;
        notifyDataSetChanged();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView ownerName, propertyAddress, amount, ownerPhone;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asegúrate que los IDs de las vistas sean correctos
            ownerName = itemView.findViewById(R.id.text_owner_name);
            propertyAddress = itemView.findViewById(R.id.text_property_address);
            amount = itemView.findViewById(R.id.text_payment_amount);
            ownerPhone = itemView.findViewById(R.id.text_owner_phone);
        }
    }
}