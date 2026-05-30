package com.example.tawsila;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.ViewHolder> {

    private final List<UserDTO> participantsList;

    public ParticipantAdapter(List<UserDTO> participantsList) {
        this.participantsList = participantsList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_participant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserDTO participant = participantsList.get(position);
        holder.participantName.setText(participant.getName());
        holder.participantEmail.setText(participant.getEmail());
    }

    @Override
    public int getItemCount() {
        return participantsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView participantName;
        TextView participantEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            participantName = itemView.findViewById(R.id.participantNameTextView);
            participantEmail = itemView.findViewById(R.id.participantEmailTextView);
        }
    }
}
