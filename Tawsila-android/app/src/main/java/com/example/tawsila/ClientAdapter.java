package com.example.tawsila;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.GsonBuilder;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.ViewHolder> {

    private final List<ClientDTO> clientList;

    private final MicroServiceApi api = new Retrofit.Builder()
            .baseUrl(MicroServiceApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create()))
            .build()
            .create(MicroServiceApi.class);

    public ClientAdapter(List<ClientDTO> clientList) {
        this.clientList = clientList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_client_cardview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClientDTO client = clientList.get(position);
        holder.nameTextView.setText(client.getName());
        holder.emailTextView.setText(client.getEmail());
        applyStatus(holder, client.isActive());

        holder.toggleButton.setOnClickListener(v -> {
            holder.toggleButton.setEnabled(false);
            Call<Map<String, Object>> call = api.toggleUserActive(client.getId());
            call.enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    holder.toggleButton.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        Object activeVal = response.body().get("active");
                        boolean newActive = activeVal instanceof Boolean && (Boolean) activeVal;
                        client.setActive(newActive);
                        applyStatus(holder, newActive);
                    } else {
                        Toast.makeText(holder.itemView.getContext(), "Erreur: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    holder.toggleButton.setEnabled(true);
                    Toast.makeText(holder.itemView.getContext(), "Erreur réseau", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void applyStatus(ViewHolder holder, boolean active) {
        if (active) {
            holder.tvStatus.setText("Actif");
            holder.tvStatus.setBackgroundColor(Color.parseColor("#4CAF50"));
            holder.toggleButton.setText("Désactiver");
            holder.toggleButton.setBackgroundColor(Color.parseColor("#F44336"));
        } else {
            holder.tvStatus.setText("Inactif");
            holder.tvStatus.setBackgroundColor(Color.parseColor("#F44336"));
            holder.toggleButton.setText("Activer");
            holder.toggleButton.setBackgroundColor(Color.parseColor("#4CAF50"));
        }
    }

    @Override
    public int getItemCount() {
        return clientList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView emailTextView;
        TextView tvStatus;
        Button toggleButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.clientName);
            emailTextView = itemView.findViewById(R.id.clientDetails);
            tvStatus = itemView.findViewById(R.id.tvStatusClient);
            toggleButton = itemView.findViewById(R.id.deleteButton);
        }
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(long userId);
    }
}
