package com.exp.companyservice;

import jakarta.persistence.*;

@Entity
@Table(name = "participations")
public class Participation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long clientID;
    private Long carpoolingID;
    private int etat; // 1=pending, 2=accepted, 0=rejected

    public Participation() {}

    public Participation(Long clientID, Long carpoolingID, int etat) {
        this.clientID = clientID;
        this.carpoolingID = carpoolingID;
        this.etat = etat;
    }

    public Long getId() { return id; }
    public Long getClientID() { return clientID; }
    public Long getCarpoolingID() { return carpoolingID; }
    public int getEtat() { return etat; }

    public void setId(Long id) { this.id = id; }
    public void setClientID(Long clientID) { this.clientID = clientID; }
    public void setCarpoolingID(Long carpoolingID) { this.carpoolingID = carpoolingID; }
    public void setEtat(int etat) { this.etat = etat; }
}
