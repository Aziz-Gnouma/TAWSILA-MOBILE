package com.example.tawsila;

public class Reservation {
    private String participationID;
    private int clientID;
    private int carpoolingID;
    private int etat;

    public Reservation() {}

    public Reservation(String participationID, int clientID, int carpoolingID, int etat) {
        this.participationID = participationID;
        this.clientID = clientID;
        this.carpoolingID = carpoolingID;
        this.etat = etat;
    }

    public String getParticipationID() { return participationID; }
    public int getClientID() { return clientID; }
    public int getCarpoolingID() { return carpoolingID; }
    public int getEtat() { return etat; }

    public void setParticipationID(String participationID) { this.participationID = participationID; }
    public void setClientID(int clientID) { this.clientID = clientID; }
    public void setCarpoolingID(int carpoolingID) { this.carpoolingID = carpoolingID; }
    public void setEtat(int etat) { this.etat = etat; }
}
