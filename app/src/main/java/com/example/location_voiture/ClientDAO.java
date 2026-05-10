package com.example.location_voiture;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    private DBHelper dbHelper;

    public ClientDAO(Context context) {
        dbHelper = new DBHelper(context);
    }
    public long ajouterClient(Client c) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("nom", c.getNom());
        values.put("prenom", c.getPrenom());
        values.put("email", c.getEmail());
        values.put("telephone", c.getTelephone());

        long id = db.insert("client", null, values);
        db.close();
        return id;
    }
    public void modifierClient(Client c) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("nom", c.getNom());
        values.put("prenom", c.getPrenom());
        values.put("email", c.getEmail());
        values.put("telephone", c.getTelephone());

        int result = db.update("client", values, "id_client=?", new String[]{String.valueOf(c.getId())});
        db.close();
    }
    public void supprimerClient(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete("client", "id_client=?", new String[]{String.valueOf(id)});
        db.close();
    }
    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM client ORDER BY nom", null);

        if (cursor.moveToFirst()) {
            do {
                Client c = new Client();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id_client")));
                c.setNom(cursor.getString(cursor.getColumnIndexOrThrow("nom")));
                c.setPrenom(cursor.getString(cursor.getColumnIndexOrThrow("prenom")));
                c.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                c.setTelephone(cursor.getString(cursor.getColumnIndexOrThrow("telephone")));

                clients.add(c);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return clients;
    }
    public List<String> getAllClientNames() {
        List<String> noms = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT nom, prenom FROM client ORDER BY nom", null);

        if (cursor.moveToFirst()) {
            do {
                String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
                String prenom = cursor.getString(cursor.getColumnIndexOrThrow("prenom"));
                noms.add(nom + " " + prenom);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return noms;
    }
}