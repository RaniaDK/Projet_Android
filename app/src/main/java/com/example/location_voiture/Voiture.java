package com.example.location_voiture;

public class Voiture {
    private int id;
    private String marque;
    private String modele;
    private int annee;
    private float prix;
    private boolean reservee;
    private String nomClient;
    public Voiture(String marque, String modele, int annee, float prix) {
        this.marque = marque;
        this.modele = modele;
        this.annee = annee;
        this.prix = prix;
        this.reservee = false;
        this.nomClient = "";
    }
    public Voiture(int id, String marque, String modele, int annee, float prix,
                   boolean reservee, String nomClient) {
        this.id = id;
        this.marque = marque;
        this.modele = modele;
        this.annee = annee;
        this.prix = prix;
        this.reservee = reservee;
        this.nomClient = nomClient;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }

    public float getPrix() { return prix; }
    public void setPrix(float prix) { this.prix = prix; }

    public boolean isReservee() { return reservee; }
    public void setReservee(boolean reservee) { this.reservee = reservee; }

    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
}
