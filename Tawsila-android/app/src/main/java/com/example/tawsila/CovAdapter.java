package com.example.tawsila;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CovAdapter extends RecyclerView.Adapter<CovAdapter.ViewHolder> {

    private final List<Covoiturage> covoiturageList;

    public CovAdapter(List<Covoiturage> covoiturageList) {
        this.covoiturageList = covoiturageList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_covoiturage_cardview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Covoiturage covoiturage = covoiturageList.get(position);
        holder.depart.setText(covoiturage.getDepart());
        holder.destination.setText(covoiturage.getDestination());
        holder.price.setText(String.valueOf(covoiturage.getPrice()));
        holder.heureDepart.setText(covoiturage.getHeureDepart());
        holder.heureArrive.setText(covoiturage.getHeureArrive());
        holder.timeDifference.setText(calculateTimeDifference(covoiturage));

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), ParticiDetailsadmin.class);
            intent.putExtra("COVOITURAGE_ID", covoiturage.getId());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return covoiturageList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView heureDepart;
        TextView heureArrive;
        TextView depart;
        TextView price;
        TextView destination;
        TextView timeDifference;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            heureDepart = itemView.findViewById(R.id.heureDepart);
            heureArrive = itemView.findViewById(R.id.heureArrivee);
            depart = itemView.findViewById(R.id.departTextView);
            price = itemView.findViewById(R.id.priceTextView);
            destination = itemView.findViewById(R.id.destinationTextView);
            timeDifference = itemView.findViewById(R.id.TimeDifference);
        }
    }

    private String calculateTimeDifference(Covoiturage covoiturage) {
        if (covoiturage.getHeureDepart() == null || covoiturage.getHeureArrive() == null) return "";
        SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        try {
            Date departTime = dateFormat.parse(covoiturage.getHeureDepart());
            Date arriveTime = dateFormat.parse(covoiturage.getHeureArrive());
            if (departTime == null || arriveTime == null) return "";
            long diff = Math.abs(arriveTime.getTime() - departTime.getTime());
            long hours = diff / (60 * 60 * 1000);
            long minutes = (diff % (60 * 60 * 1000)) / (60 * 1000);
            return String.format(Locale.getDefault(), "%02d:%02d", hours, minutes);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return "";
    }
}
