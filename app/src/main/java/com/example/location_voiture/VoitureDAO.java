package com.example.location_voiture;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class VoitureDAO {
    private DBHelper dbHelper;
    public VoitureDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    public void ajouterVoiture(Voiture v) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("marque", v.getMarque());
        values.put("modele", v.getModele());
        values.put("annee", v.getAnnee());
        values.put("prix_journalier", v.getPrix());
        values.put("statut", v.isReservee() ? "réservée" : "disponible");
        values.put("nom_client", v.getNomClient());

        db.insert("voiture", null, values);
        db.close();
    }

    public void supprimerVoiture(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("voiture", "id_voiture=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void modifierVoiture(int id, Voiture v) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("marque", v.getMarque());
        values.put("modele", v.getModele());
        values.put("annee", v.getAnnee());
        values.put("prix_journalier", v.getPrix());
        values.put("statut", v.isReservee() ? "réservée" : "disponible");
        values.put("nom_client", v.getNomClient());

        db.update("voiture", values, "id_voiture=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Voiture> getAllVoitures() {
        List<Voiture> liste = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM voiture", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id_voiture"));
                String marque = cursor.getString(cursor.getColumnIndexOrThrow("marque"));
                String modele = cursor.getString(cursor.getColumnIndexOrThrow("modele"));
                int annee = cursor.getInt(cursor.getColumnIndexOrThrow("annee"));
                float prix = cursor.getFloat(cursor.getColumnIndexOrThrow("prix_journalier"));
                String statut = cursor.getString(cursor.getColumnIndexOrThrow("statut"));
                String nomClient = cursor.getString(cursor.getColumnIndexOrThrow("nom_client"));

                boolean reservee = statut.equalsIgnoreCase("réservée");
                Voiture v = new Voiture(id, marque, modele, annee, prix, reservee, nomClient);
                liste.add(v);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return liste;
    }
}
