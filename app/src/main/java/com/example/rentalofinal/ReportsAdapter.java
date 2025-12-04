package com.example.rentalofinal;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.ReportViewHolder> {

    private final Context context;
    private List<PaymentRequest> requestList;
    private final OnValidationListener listener;
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("S/ #,##0.00");

    // Interfaz actualizada para manejar los clics
    public interface OnValidationListener {
        void onAcceptPayment(String requestId, String roomId, String tenantId, double amount);

        // 🛑 CORRECCIÓN AQUÍ: Ahora acepta dos Strings (requestId y tenantId)
        void onRejectPayment(String requestId, String tenantId);
    }

    public ReportsAdapter(Context context, OnValidationListener listener) {
        this.context = context;
        this.requestList = new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<PaymentRequest> newRequests) {
        this.requestList = newRequests;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_request, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        PaymentRequest request = requestList.get(position);

        // 1. Llenar la información del Inquilino y Habitación
        String info = String.format("%s (Habitación %s)", request.getTenantName(), request.getRoomNumber());
        holder.tenantInfoTextView.setText(info);

        // 2. Llenar el Monto y la Fecha
        holder.amountTextView.setText(CURRENCY_FORMAT.format(request.getAmount()));
        holder.dateRequestedTextView.setText("Fecha de solicitud: " + request.getDateRequested());

        // 3. Configurar Listeners y pasar IDs como String
        final String requestId = request.getId();
        final String roomId = request.getRoomId();
        final String tenantId = request.getTenantId();
        final double amount = request.getAmount();

        holder.acceptButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAcceptPayment(requestId, roomId, tenantId, amount);
            }
        });

        holder.rejectButton.setOnClickListener(v -> {
            if (listener != null) {
                // 🛑 Ahora esto coincide con la interfaz corregida arriba
                listener.onRejectPayment(requestId, tenantId);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    // ViewHolder interno
    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tenantInfoTextView;
        TextView amountTextView;
        TextView dateRequestedTextView;
        MaterialButton acceptButton;
        MaterialButton rejectButton;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tenantInfoTextView = itemView.findViewById(R.id.text_tenant_info);
            amountTextView = itemView.findViewById(R.id.text_amount);
            dateRequestedTextView = itemView.findViewById(R.id.text_date_requested);
            acceptButton = itemView.findViewById(R.id.btn_accept_payment);
            rejectButton = itemView.findViewById(R.id.btn_reject_payment);
        }
    }
}