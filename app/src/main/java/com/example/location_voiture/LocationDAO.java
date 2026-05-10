package com.example.location_voiture;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO {
    private DBHelper dbHelper;
    public LocationDAO(Context context) {
        dbHelper = new DBHelper(context);
    }
    public long ajouterLocation(Location l) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int clientId = getClientId(l.getClient(), db);
        int voitureId = getVoitureId(l.getVoiture(), db);

        if (clientId == -1 || voitureId == -1) {
            db.close();
            return -1;
        }

        ContentValues values = new ContentValues();
        values.put("id_client", clientId);
        values.put("id_voiture", voitureId);
        values.put("date_debut", l.getDateDebut());
        values.put("date_fin", l.getDateFin());

        float prixJournalier = getPrixVoiture(l.getVoiture(), db);
        values.put("total", prixJournalier * nombreJours(l.getDateDebut(), l.getDateFin()));

        long id = db.insert("location", null, values);
        db.close();
        return id;
    }
    public int modifierLocation(int id_location, Location l) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id_client", getClientId(l.getClient(), db));
        values.put("id_voiture", getVoitureId(l.getVoiture(), db));
        values.put("date_debut", l.getDateDebut());
        values.put("date_fin", l.getDateFin());

        float prixJournalier = getPrixVoiture(l.getVoiture(), db);
        values.put("total", prixJournalier * nombreJours(l.getDateDebut(), l.getDateFin()));

        int result = db.update("location", values, "id_location=?", new String[]{String.valueOf(id_location)});
        db.close();
        return result;
    }
    public List<Location> getAllLocations() {
        List<Location> locations = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT l.id_location, c.nom || ' ' || c.prenom as client, " +
                "v.marque || ' ' || v.modele as voiture, l.date_debut, l.date_fin " +
                "FROM location l " +
                "JOIN client c ON l.id_client = c.id_client " +
                "JOIN voiture v ON l.id_voiture = v.id_voiture " +
                "ORDER BY l.date_debut";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id_location"));
                String client = cursor.getString(cursor.getColumnIndexOrThrow("client"));
                String voiture = cursor.getString(cursor.getColumnIndexOrThrow("voiture"));
                String dateDebut = cursor.getString(cursor.getColumnIndexOrThrow("date_debut"));
                String dateFin = cursor.getString(cursor.getColumnIndexOrThrow("date_fin"));

                locations.add(new Location(id, client, voiture, dateDebut, dateFin));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return locations;
    }
    private int getClientId(String nomComplet, SQLiteDatabase db) {
        Cursor c = db.rawQuery("SELECT id_client FROM client WHERE nom || ' ' || prenom = ?", new String[]{nomComplet});
        if(c.moveToFirst()) {
            int id = c.getInt(c.getColumnIndexOrThrow("id_client"));
            c.close();
            return id;
        }
        c.close();
        return -1;
    }
    private int getVoitureId(String nomVoiture, SQLiteDatabase db) {
        Cursor c = db.rawQuery("SELECT id_voiture FROM voiture WHERE marque || ' ' || modele = ?", new String[]{nomVoiture});
        if(c.moveToFirst()) {
            int id = c.getInt(c.getColumnIndexOrThrow("id_voiture"));
            c.close();
            return id;
        }
        c.close();
        return -1;
    }
    private float getPrixVoiture(String nomVoiture, SQLiteDatabase db) {
        Cursor c = db.rawQuery("SELECT prix_journalier FROM voiture WHERE marque || ' ' || modele = ?", new String[]{nomVoiture});
        if(c.moveToFirst()) {
            float prix = c.getFloat(c.getColumnIndexOrThrow("prix_journalier"));
            c.close();
            return prix;
        }
        c.close();
        return 0;
    }
    private int nombreJours(String debut, String fin) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            java.util.Date d1 = sdf.parse(debut);
            java.util.Date d2 = sdf.parse(fin);
            long diff = d2.getTime() - d1.getTime();
            return (int) (diff / (1000 * 60 * 60 * 24)) + 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }
    public List<String> getClientsNomsComplets() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT nom || ' ' || prenom AS fullName FROM client ORDER BY nom", null);
        if (c.moveToFirst()) {
            do {
                list.add(c.getString(c.getColumnIndexOrThrow("fullName")));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    public List<String> getVoituresNoms() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT marque || ' ' || modele AS fullCar FROM voiture ORDER BY marque", null);
        if (c.moveToFirst()) {
            do {
                list.add(c.getString(c.getColumnIndexOrThrow("fullCar")));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

}
