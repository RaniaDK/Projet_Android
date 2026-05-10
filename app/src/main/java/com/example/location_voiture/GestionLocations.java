package com.example.location_voiture;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GestionLocations extends AppCompatActivity {

    private Button btnAjouter;
    private RecyclerView recyclerView;
    private LocationAdapter adapter;
    private LocationDAO locationDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_locations);

        btnAjouter = findViewById(R.id.ajouter_btn);
        recyclerView = findViewById(R.id.recyclerLocations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        locationDAO = new LocationDAO(this);

        adapter = new LocationAdapter(locationDAO.getAllLocations());
        recyclerView.setAdapter(adapter);

        btnAjouter.setOnClickListener(v -> showLocationDialog(null));

        ImageView retour = findViewById(R.id.retour_btn);
        retour.setOnClickListener(v -> finish());
    }

    private void refresh() {
        adapter.updateList(locationDAO.getAllLocations());
    }

    private void showLocationDialog(Location locationExistant) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(locationExistant == null ? "Ajouter Location" : "Modifier Location");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_ajouter_location, null);
        builder.setView(dialogView);

        Spinner spinnerClient = dialogView.findViewById(R.id.spinnerClient);
        Spinner spinnerVoiture = dialogView.findViewById(R.id.spinnerVoiture);
        EditText inputDebut = dialogView.findViewById(R.id.inputDateDebut);
        EditText inputFin = dialogView.findViewById(R.id.inputDateFin);

        // Charger listes depuis DB
        List<String> clients = locationDAO.getClientsNomsComplets();
        List<String> voitures = locationDAO.getVoituresNoms();

        if (clients.isEmpty() || voitures.isEmpty()) {
            Toast.makeText(this, "Ajoute d'abord au moins 1 client et 1 voiture !", Toast.LENGTH_LONG).show();
            return;
        }

        ArrayAdapter<String> clientAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, clients);
        spinnerClient.setAdapter(clientAdapter);

        ArrayAdapter<String> voitureAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, voitures);
        spinnerVoiture.setAdapter(voitureAdapter);

        // Pré-remplissage si modification
        if (locationExistant != null) {
            inputDebut.setText(locationExistant.getDateDebut());
            inputFin.setText(locationExistant.getDateFin());

            int posClient = clients.indexOf(locationExistant.getClient());
            if (posClient >= 0) spinnerClient.setSelection(posClient);

            int posVoiture = voitures.indexOf(locationExistant.getVoiture());
            if (posVoiture >= 0) spinnerVoiture.setSelection(posVoiture);
        }

        builder.setPositiveButton(locationExistant == null ? "Ajouter" : "Modifier", null);
        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

            String client = (String) spinnerClient.getSelectedItem();
            String voiture = (String) spinnerVoiture.getSelectedItem();
            String dateDebut = inputDebut.getText().toString().trim();
            String dateFin = inputFin.getText().toString().trim();

            if (dateDebut.isEmpty() || dateFin.isEmpty()) {
                Toast.makeText(this, "Les dates sont obligatoires !", Toast.LENGTH_SHORT).show();
                return;
            }

            if (locationExistant == null) {
                // AJOUT
                long newId = locationDAO.ajouterLocation(new Location(client, voiture, dateDebut, dateFin));
                if (newId == -1) {
                    Toast.makeText(this, "Erreur ajout (vérifie la base) !", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(this, "Location ajoutée ✔", Toast.LENGTH_SHORT).show();
            } else {
                // MODIFICATION (il faut que Location ait getId() + constructeur avec id)
                Location updated = new Location(locationExistant.getId(), client, voiture, dateDebut, dateFin);
                int res = locationDAO.modifierLocation(locationExistant.getId(), updated);
                if (res == 0) {
                    Toast.makeText(this, "Modification échouée !", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(this, "Location modifiée ✔", Toast.LENGTH_SHORT).show();
            }

            refresh();
            dialog.dismiss();
        });
    }
}
