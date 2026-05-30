package com.example.tawsila;

import com.google.gson.annotations.SerializedName;

public class ParticipationRequest {
    @SerializedName("participationID")
    private String participationID;
    @SerializedName("clientID")
    private long clientID;
    @SerializedName("carpoolingID")
    private long carpoolingID;
    @SerializedName("etat")
    private int etat;

    public ParticipationRequest() {}

    public ParticipationRequest(String participationID, long clientID, long carpoolingID, int etat) {
        this.participationID = participationID;
        this.clientID = clientID;
        this.carpoolingID = carpoolingID;
        this.etat = etat;
    }

    public String getParticipationID() { return participationID; }
    public long getClientID() { return clientID; }
    public long getCarpoolingID() { return carpoolingID; }
    public int getEtat() { return etat; }

    public void setParticipationID(String participationID) { this.participationID = participationID; }
    public void setClientID(long clientID) { this.clientID = clientID; }
    public void setCarpoolingID(long carpoolingID) { this.carpoolingID = carpoolingID; }
    public void setEtat(int etat) { this.etat = etat; }
}
