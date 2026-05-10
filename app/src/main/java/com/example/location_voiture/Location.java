package com.example.location_voiture;

public class Location {
    private int id;
    private String client;
    private String voiture;
    private String dateDebut;
    private String dateFin;
    public Location(String client, String voiture, String dateDebut, String dateFin) {
        this.client = client;
        this.voiture = voiture;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public Location(int id, String client, String voiture, String dateDebut, String dateFin) {
        this.id = id;
        this.client = client;
        this.voiture = voiture;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    // Getters
    public int getId() { return id; }
    public String getClient() { return client; }
    public String getVoiture() { return voiture; }
    public String getDateDebut() { return dateDebut; }
    public String getDateFin() { return dateFin; }

}
