package com.example.tawsila;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CovoiturageDriverAdapter extends RecyclerView.Adapter<CovoiturageDriverAdapter.ViewHolder> {

    private List<Covoiturage> originalCovoituragesList;
    private List<Covoiturage> filteredCovoituragesList;
    private final Context context;
    private OnItemClickListener onItemClickListener;

    private final MicroServiceApi microserviceApi;

    public interface OnItemClickListener {
        void onItemClick(Covoiturage covoiturage);
        void onAcceptRequest(Covoiturage covoiturage);
        void onDeleteCovoiturage(Covoiturage covoiturage);
    }

    public CovoiturageDriverAdapter(List<Covoiturage> originalCovoituragesList, Context context) {
        this.originalCovoituragesList = originalCovoituragesList;
        this.filteredCovoituragesList = originalCovoituragesList;
        this.context = context;

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(MicroServiceApi.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
        this.microserviceApi = retrofit.create(MicroServiceApi.class);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_covoiturage_driver_cardview, parent, false);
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

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView depart;
        TextView destination;
        TextView price;
        TextView heureDepart;
        TextView heureArrive;
        TextView timeDifference;
        TextView deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            depart = itemView.findViewById(R.id.departTextView);
            destination = itemView.findViewById(R.id.destinationTextView);
            price = itemView.findViewById(R.id.priceTextView);
            heureDepart = itemView.findViewById(R.id.heureDepart);
            heureArrive = itemView.findViewById(R.id.heureArrivee);
            timeDifference = itemView.findViewById(R.id.TimeDifference);
            deleteButton = itemView.findViewById(R.id.deleteButton);

            deleteButton.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    // handled in bind
                }
            });
        }

        public void bind(Covoiturage covoiturage) {
            depart.setText(covoiturage.getDepart() != null ? covoiturage.getDepart() : "");
            destination.setText(covoiturage.getDestination() != null ? covoiturage.getDestination() : "");
            price.setText(String.valueOf(covoiturage.getPrice()));
            heureDepart.setText(covoiturage.getHeureDepart() != null ? covoiturage.getHeureDepart() : "");
            heureArrive.setText(covoiturage.getHeureArrive() != null ? covoiturage.getHeureArrive() : "");
            timeDifference.setText(calculateTimeDifference(covoiturage));

            deleteButton.setOnClickListener(v -> {
                onDeleteCovoiturage(covoiturage);
                Log.e("handleAcceptButtonClick", "handleAcceptButtonClick oku");
            });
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

    public void onDeleteCovoiturage(Covoiturage covoiturage) {
        String baseUrl = "driver/covoiturages/" + covoiturage.getId();
        Log.d("DeleteCovoiturage", "Deleting covoiturage: " + covoiturage.getId());
        Call<ResponseBody> call = microserviceApi.deleteCovoiturage(baseUrl);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    List<Covoiturage> updated = new ArrayList<>();
                    for (Covoiturage c : originalCovoituragesList) {
                        if (c.getId() != covoiturage.getId()) updated.add(c);
                    }
                    updateOriginalData(updated);
                    Log.d("DeleteCovoiturage", "Deleted covoiturage successfully");
                } else {
                    Log.e("DeleteCovoiturage", "Failed to delete covoiturage: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Log.e("DeleteCovoiturage", "Error: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }
}
