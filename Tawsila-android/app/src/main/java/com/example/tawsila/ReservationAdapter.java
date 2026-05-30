package com.example.tawsila;

import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {

    private List<Reservation> originalReservationsList;
    private List<Reservation> filteredReservationsList;
    private final Context context;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(Reservation reservation);
    }

    public ReservationAdapter(List<Reservation> originalReservationsList, Context context) {
        this.originalReservationsList = originalReservationsList;
        this.filteredReservationsList = originalReservationsList;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservation_cardview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = filteredReservationsList.get(position);
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) onItemClickListener.onItemClick(reservation);
        });
        holder.bind(reservation);
    }

    @Override
    public int getItemCount() {
        return filteredReservationsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView participationID;
        TextView etat;
        TextView departureTextView;
        TextView destinationTextView;
        TextView dateTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            participationID = itemView.findViewById(R.id.participationIDTextView);
            etat = itemView.findViewById(R.id.etatTextView);
            departureTextView = itemView.findViewById(R.id.departTextView);
            destinationTextView = itemView.findViewById(R.id.destinationTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
        }

        public void bind(Reservation reservation) {
            participationID.setText(reservation.getParticipationID());
            int etatValue = reservation.getEtat();
            etat.setText(etatValue == 1 ? "En attente" : "Accepted");

            if (etatValue == 1) {
                etat.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.colorGreen));
                etat.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            } else {
                etat.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.colorBlue));
                etat.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            }

            fetchCovoiturageDetails(reservation.getCarpoolingID());
        }

        private void fetchCovoiturageDetails(int carpoolingID) {
            String baseUrl = MicroServiceApi.BASE_URL + "/driver/covoiturages/" + carpoolingID;
            Log.e("URL", "{" + baseUrl + "}");

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(MicroServiceApi.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);
            Call<Covoiturage> call = microserviceApi.getCovoiturageDetails(baseUrl);
            call.enqueue(new Callback<Covoiturage>() {
                @Override
                public void onResponse(@NonNull Call<Covoiturage> call, @NonNull Response<Covoiturage> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Covoiturage covoiturage = response.body();
                        departureTextView.setText("Depart: " + covoiturage.getDepart());
                        destinationTextView.setText("Destination: " + covoiturage.getDestination());
                        dateTextView.setText(" " + covoiturage.getDate());
                    } else {
                        Log.e("ViewHolder", "Failed to fetch covoiturage details: " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Covoiturage> call, @NonNull Throwable t) {
                    Log.e("ViewHolder", "Error: " + t.getMessage());
                    t.printStackTrace();
                }
            });
        }
    }

    public void setFilteredData(List<Reservation> newData) {
        filteredReservationsList = newData;
        notifyDataSetChanged();
    }

    public void updateOriginalData(List<Reservation> newData) {
        originalReservationsList = newData;
        setFilteredData(newData);
    }
}
