package com.example.tawsila;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class ReservationDriverAdapter extends RecyclerView.Adapter<ReservationDriverAdapter.ViewHolder> {

    private List<Reservation> originalReservationsList;
    private List<Reservation> filteredReservationsList;
    private final Context context;
    private final long userId;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(Reservation reservation);
    }

    public ReservationDriverAdapter(List<Reservation> originalReservationsList, Context context, long userId) {
        this.originalReservationsList = originalReservationsList;
        this.filteredReservationsList = originalReservationsList;
        this.context = context;
        this.userId = userId;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservationdriver_cardview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = filteredReservationsList.get(position);
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) onItemClickListener.onItemClick(reservation);
            Intent intent = new Intent(holder.itemView.getContext(), ListeReservationActivity.class);
            holder.itemView.getContext().startActivity(intent);
        });
        holder.bind(reservation);
    }

    @Override
    public int getItemCount() {
        return filteredReservationsList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView _id;
        private final TextView etat;
        private final TextView departureTextView;
        private final TextView destinationTextView;
        private final Button acceptButton;
        private final Button deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            _id = itemView.findViewById(R.id.participationIDTextView);
            etat = itemView.findViewById(R.id.etatTextView);
            departureTextView = itemView.findViewById(R.id.departTextView);
            destinationTextView = itemView.findViewById(R.id.destinationTextView);
            acceptButton = itemView.findViewById(R.id.acceptButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        public void bind(Reservation reservation) {
            _id.setText(reservation.getParticipationID() != null ? reservation.getParticipationID() : "N/A");
            int etatValue = reservation.getEtat();
            etat.setText(etatValue == 1 ? "En attente" : "Accepted");

            acceptButton.setVisibility(etatValue == 1 ? View.VISIBLE : View.GONE);
            deleteButton.setVisibility(etatValue == 1 ? View.VISIBLE : View.GONE);

            if (etatValue == 1) {
                etat.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.colorGreen));
                etat.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            } else {
                etat.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.colorBlue));
                etat.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            }
            Log.d("reservation", "Fetching res details : " + reservation);

            if (reservation.getParticipationID() != null) {
                Log.d("ViewHolder", "Fetching user details for reservation ID: " + reservation.getParticipationID());
                fetchUserDetails(reservation.getClientID());
            } else {
                Log.e("ViewHolder", "Invalid reservation with null participationID");
            }

            acceptButton.setOnClickListener(v -> {
                handleAcceptButtonClick(reservation, destinationTextView, departureTextView);
                sendEmail(reservation.getCarpoolingID(), departureTextView, destinationTextView);
                Log.e("handleAcceptButtonClick", "handleAcceptButtonClick oku");
            });

            deleteButton.setOnClickListener(v -> {
                handleDeletedButtonClick(reservation);
                Log.e("handleAcceptButtonClick", "handleAcceptButtonClick oku");
            });
        }

        private void handleAcceptButtonClick(Reservation reservation, TextView destinationTextView, TextView departureTextView) {
            String baseUrl = MicroServiceApi.BASE_URLF + "/participationDriver/" + reservation.getParticipationID();
            String url = baseUrl + "?etat=2";
            Log.e("URL", "{" + url + "}");

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(MicroServiceApi.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            MicroServiceApi microserviceApi = retrofit.create(MicroServiceApi.class);
            Call<Reservation> call = microserviceApi.UpdateReservations(url);
            call.enqueue(new Callback<Reservation>() {
                @Override
                public void onResponse(@NonNull Call<Reservation> call, @NonNull Response<Reservation> response) {
                    if (response.isSuccessful()) {
                        notifyActivityDataChanged();
                        Reservation updatedReservation = response.body();
                        if (updatedReservation != null) {
                            Log.d("ReservationDriverAdapter", "Reservation updated successfully");
                        } else {
                            Log.e("ReservationDriverAdapter", "Response body is null");
                        }
                    } else {
                        Log.e("ReservationDriverAdapter", "Failed to update reservation: " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Reservation> call, @NonNull Throwable t) {
                    Log.e("ReservationDriverAdapter", "Error updating reservation: " + t.getMessage());
                }
            });
        }

        private void handleDeletedButtonClick(Reservation reservation) {
            String baseUrl = MicroServiceApi.BASE_URLF + "/participation/" + reservation.getParticipationID();
            String url = baseUrl + "?etat=2";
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
            Call<Reservation> call = microserviceApi.DeleteReservations(url);
            call.enqueue(new Callback<Reservation>() {
                @Override
                public void onResponse(@NonNull Call<Reservation> call, @NonNull Response<Reservation> response) {
                    if (response.isSuccessful()) {
                        notifyActivityDataChanged();
                        Reservation updatedReservation = response.body();
                        if (updatedReservation != null) {
                            Log.d("ReservationDriverAdapter", "Reservation updated successfully");
                        } else {
                            Log.e("ReservationDriverAdapter", "Response body is null");
                        }
                    } else {
                        Log.e("ReservationDriverAdapter", "Failed to update reservation: " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Reservation> call, @NonNull Throwable t) {
                    Log.e("ReservationDriverAdapter", "Error updating reservation: " + t.getMessage());
                }
            });
        }

        private void fetchUserDetails(int userID) {
            String baseUrl = MicroServiceApi.BASE_URL + "/auth/" + userID;
            Log.e("URL", "{" + baseUrl + "}");

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(MicroServiceApi.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            MicroServiceApi userServiceApi = retrofit.create(MicroServiceApi.class);
            Call<UserDTO> call = userServiceApi.getParticipantInfo(baseUrl);
            call.enqueue(new Callback<UserDTO>() {
                @Override
                public void onResponse(@NonNull Call<UserDTO> call, @NonNull Response<UserDTO> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        UserDTO user = response.body();
                        departureTextView.setText(user.getName());
                        destinationTextView.setText(user.getEmail());
                        Log.d("ViewHolder", "Latitude: " + user.getName() + ", Longitude: " + user.getEmail());
                    } else {
                        Log.e("ViewHolder", "Failed to fetch user details: " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<UserDTO> call, @NonNull Throwable t) {
                    Log.e("ViewHolder", "Error: " + t.getMessage());
                    t.printStackTrace();
                }
            });
        }
    }

    private void sendEmail(int carpoolingId, TextView clientEmail, TextView clientname) {
        String extractedEmail = clientEmail.getText().toString();
        String extractedName = clientname.getText().toString();
        Log.d("SendEmail", "Extracted Email: " + extractedEmail + ", Extracted Name: " + extractedName);
        Log.e("carpoolingId", "{" + carpoolingId + "}");

        String baseUrl = "http://192.168.56.1:8083/driver/SendEmail?email=" + extractedName
                + "&nameClient=" + extractedEmail + "&idCovoiturage=" + carpoolingId;
        Log.e("URL", "{" + baseUrl + "}");

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(MicroServiceApi.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();

        MicroServiceApi userServiceApi = retrofit.create(MicroServiceApi.class);
        Call<Reservation> call = userServiceApi.sendEmail(baseUrl);
        call.enqueue(new Callback<Reservation>() {
            @Override
            public void onResponse(@NonNull Call<Reservation> call, @NonNull Response<Reservation> response) {
                if (response.isSuccessful()) {
                    Reservation sendingEmail = response.body();
                    if (sendingEmail != null) {
                        Log.d("Email ", "SendingEmail successfully");
                    } else {
                        Log.e("SendingEmail", "Response body is null");
                    }
                } else {
                    Log.e("SendingEmail", "Failed to SendingEmail: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Reservation> call, @NonNull Throwable t) {
                Log.e("ReservationDriverAdapter", "Error updating reservation: " + t.getMessage());
            }
        });
    }

    public void setFilteredData(List<Reservation> newData) {
        filteredReservationsList = newData;
        notifyDataSetChanged();
    }

    public void updateOriginalData(List<Reservation> newData) {
        originalReservationsList = newData;
        setFilteredData(newData);
    }

    private void notifyActivityDataChanged() {
        Intent intent = new Intent(context, Interface_driver.class);
        intent.putExtra("USER_ID", userId);
        context.startActivity(intent);
    }
}
