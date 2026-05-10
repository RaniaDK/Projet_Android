package com.example.location_voiture;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "location_voiture.db";
    private static final int DATABASE_VERSION = 3;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE client (" +
                "id_client INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nom TEXT NOT NULL," +
                "prenom TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "telephone TEXT," +
                "adresse TEXT)");

        db.execSQL("CREATE TABLE voiture (" +
                "id_voiture INTEGER PRIMARY KEY AUTOINCREMENT," +
                "marque TEXT NOT NULL," +
                "modele TEXT NOT NULL," +
                "annee INTEGER NOT NULL," +
                "immatriculation TEXT UNIQUE," +
                "statut TEXT DEFAULT 'disponible'," +
                "prix_journalier REAL NOT NULL," +
                "nom_client TEXT DEFAULT ''" +
                ")");

        db.execSQL("CREATE TABLE location (" +
                "id_location INTEGER PRIMARY KEY AUTOINCREMENT," +
                "id_client INTEGER NOT NULL," +
                "id_voiture INTEGER NOT NULL," +
                "date_debut TEXT NOT NULL," +
                "date_fin TEXT NOT NULL," +
                "total REAL NOT NULL," +
                "FOREIGN KEY(id_client) REFERENCES client(id_client)," +
                "FOREIGN KEY(id_voiture) REFERENCES voiture(id_voiture))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS location");
        db.execSQL("DROP TABLE IF EXISTS voiture");
        db.execSQL("DROP TABLE IF EXISTS client");
        onCreate(db);
    }

}

