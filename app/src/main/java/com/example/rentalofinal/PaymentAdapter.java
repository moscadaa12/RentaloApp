package com.example.rentalofinal; // 🛑 PAQUETE MIGRADO

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

// Asume que Debtor.java ya está en com.example.rentalofinal

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

    private final Context context;
    private List<Debtor> debtors;

    // --- CONSTRUCTOR MIGRADO ---
    public PaymentAdapter(Context context, List<Debtor> debtors) {
        this.context = context;
        this.debtors = debtors;
    }

    // Método para actualizar la lista de deudores (llamado desde CalendarActivity)
    public void updateDebtors(List<Debtor> newDebtors) {
        this.debtors.clear();
        this.debtors.addAll(newDebtors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Usar el contexto de la clase para inflar
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_debtor, parent, false); // Asegúrate que item_debtor exista
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Debtor debtor = debtors.get(position);

        // 🛑 USO DE GETTERS: Requerido para POJOs de Firebase y buenas prácticas

        // 1. Nombre del deudor (Ya incluye info de la habitación)
        holder.nameTextView.setText(debtor.getName());

        // 2. Monto
        String amountText = String.format(Locale.getDefault(), "Monto: S/ %.2f", debtor.getAmount());
        holder.amountTextView.setText(amountText);

        // 3. Teléfono del inquilino
        holder.phoneTextView.setText("Tel. Inquilino: " + debtor.getPhoneNumber());

        // Nota: El campo ownerName (propietario) está en el POJO Debtor, pero no se muestra aquí.
    }

    @Override
    public int getItemCount() {
        return debtors.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTextView;
        public TextView amountTextView;
        public TextView phoneTextView;

        public ViewHolder(View itemView) {
            super(itemView);
            // Asegúrate de que estos IDs existan en item_debtor.xml
            nameTextView = itemView.findViewById(R.id.text_debtor_name);
            amountTextView = itemView.findViewById(R.id.text_debt_amount);
            phoneTextView = itemView.findViewById(R.id.text_phone_number);
        }
    }
}