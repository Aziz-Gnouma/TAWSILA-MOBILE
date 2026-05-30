package com.example.tawsila;

import android.content.Context;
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

public class CovoiturageAdapter extends RecyclerView.Adapter<CovoiturageAdapter.ViewHolder> {

    private List<Covoiturage> originalCovoituragesList;
    private List<Covoiturage> filteredCovoituragesList;
    private final Context context;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(Covoiturage covoiturage);
    }

    public CovoiturageAdapter(List<Covoiturage> originalCovoituragesList, Context context) {
        this.originalCovoituragesList = originalCovoituragesList;
        this.filteredCovoituragesList = originalCovoituragesList;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_covoiturage_cardview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Covoiturage covoiturage = filteredCovoituragesList.get(position);
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) onItemClickListener.onItemClick(covoiturage);
        });
        holder.bind(covoiturage);
    }

    @Override
    public int getItemCount() {
        return filteredCovoituragesList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView depart;
        TextView destination;
        TextView price;
        TextView heureDepart;
        TextView heureArrive;
        TextView timeDifference;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            depart = itemView.findViewById(R.id.departTextView);
            destination = itemView.findViewById(R.id.destinationTextView);
            price = itemView.findViewById(R.id.priceTextView);
            heureDepart = itemView.findViewById(R.id.heureDepart);
            heureArrive = itemView.findViewById(R.id.heureArrivee);
            timeDifference = itemView.findViewById(R.id.TimeDifference);
        }

        public void bind(Covoiturage covoiturage) {
            depart.setText(covoiturage.getDepart() != null ? covoiturage.getDepart() : "");
            destination.setText(covoiturage.getDestination() != null ? covoiturage.getDestination() : "");
            price.setText(String.valueOf(covoiturage.getPrice()));
            heureDepart.setText(covoiturage.getHeureDepart() != null ? covoiturage.getHeureDepart() : "");
            heureArrive.setText(covoiturage.getHeureArrive() != null ? covoiturage.getHeureArrive() : "");
            timeDifference.setText(calculateTimeDifference(covoiturage));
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

    public void setFilteredData(List<Covoiturage> newData) {
        filteredCovoituragesList = newData;
        notifyDataSetChanged();
    }

    public void updateOriginalData(List<Covoiturage> newData) {
        originalCovoituragesList = newData;
        setFilteredData(newData);
    }
}
