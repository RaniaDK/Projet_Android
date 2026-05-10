package com.example.location_voiture;

import android.os.Bundle;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.ArrayAdapter;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GestionVoitures extends AppCompatActivity {

    private RecyclerView recyclerView;
    private VoitureAdapter adapter;
    private List<Voiture> listVoitures;
    private VoitureDAO voitureDAO;
    private Button btnAjouter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_voitures);

        recyclerView = findViewById(R.id.recyclerVoitures);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAjouter = findViewById(R.id.ajouter_btn);

        voitureDAO = new VoitureDAO(this);

        listVoitures = new ArrayList<>();
        listVoitures.addAll(voitureDAO.getAllVoitures());

        adapter = new VoitureAdapter(listVoitures);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(new VoitureAdapter.OnItemClickListener() {
            @Override
            public void onModifierClick(int position) {
                modifierVoiture(position);
            }
            @Override
            public void onSupprimerClick(int position) {
                supprimerVoiture(position);
            }
        });

        btnAjouter.setOnClickListener(v -> afficherDialogAjout());

        ImageView retour = findViewById(R.id.retour_btn);
        retour.setOnClickListener(v -> finish());
    }

    private void afficherDialogAjout() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_ajouter_voiture, null);

        EditText inputMarque = dialogView.findViewById(R.id.inputMarque);
        EditText inputModele = dialogView.findViewById(R.id.inputModele);
        EditText inputAnnee = dialogView.findViewById(R.id.inputAnnee);
        EditText inputPrix = dialogView.findViewById(R.id.inputPrix);

        new AlertDialog.Builder(this)
                .setTitle("Ajouter Voiture")
                .setView(dialogView)
                .setPositiveButton("Ajouter", (dialog, which) -> {
                    try {
                        Voiture nouvelle = creerVoitureDepuisInputs(inputMarque, inputModele, inputAnnee, inputPrix);
                        voitureDAO.ajouterVoiture(nouvelle);

                        // Mettre à jour la liste existante
                        listVoitures.clear();
                        listVoitures.addAll(voitureDAO.getAllVoitures());
                        adapter.notifyDataSetChanged();

                        toast("Voiture ajoutée ✔");
                    } catch (VoitureException e) {
                        toast(e.getMessage());
                    }
                })
                .setNegativeButton("Annuler", (d, w) -> d.dismiss())
                .show();
    }
    private void supprimerVoiture(int position) {
        Voiture v = listVoitures.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Supprimer Voiture")
                .setMessage("Voulez-vous supprimer cette voiture ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    voitureDAO.supprimerVoiture(v.getId());
                    listVoitures.clear();
                    listVoitures.addAll(voitureDAO.getAllVoitures());
                    adapter.notifyDataSetChanged();
                    toast("Voiture supprimée ✔");
                })
                .setNegativeButton("Non", null)
                .show();
    }
    private void modifierVoiture(int position) {
        Voiture voiture = listVoitures.get(position);

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_ajouter_voiture, null);

        EditText inputMarque = dialogView.findViewById(R.id.inputMarque);
        EditText inputModele = dialogView.findViewById(R.id.inputModele);
        EditText inputAnnee = dialogView.findViewById(R.id.inputAnnee);
        EditText inputPrix = dialogView.findViewById(R.id.inputPrix);
        CheckBox checkReservee = dialogView.findViewById(R.id.checkReservee);
        Spinner spinnerClients = dialogView.findViewById(R.id.spinnerClients);

        inputMarque.setText(voiture.getMarque());
        inputModele.setText(voiture.getModele());
        inputAnnee.setText(String.valueOf(voiture.getAnnee()));
        inputPrix.setText(String.valueOf(voiture.getPrix()));

        ClientDAO clientDAO = new ClientDAO(this);
        List<String> clients = clientDAO.getAllClientNames();

        ArrayAdapter<String> adapterClients =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, clients);
        adapterClients.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClients.setAdapter(adapterClients);

        if (voiture.isReservee()) {
            checkReservee.setChecked(true);
            spinnerClients.setVisibility(View.VISIBLE);
            int index = clients.indexOf(voiture.getNomClient());
            if (index >= 0) spinnerClients.setSelection(index);
        }

        checkReservee.setOnCheckedChangeListener((b, checked) -> {
            spinnerClients.setVisibility(checked ? View.VISIBLE : View.GONE);
        });

        new AlertDialog.Builder(this)
                .setTitle("Modifier Voiture")
                .setView(dialogView)
                .setPositiveButton("Modifier", (dialog, which) -> {
                    try {
                        Voiture updated = creerVoitureDepuisInputs(
                                inputMarque, inputModele, inputAnnee, inputPrix
                        );
                        if (checkReservee.isChecked()) {
                            updated.setReservee(true);
                            updated.setNomClient(spinnerClients.getSelectedItem().toString());
                        } else {
                            updated.setReservee(false);
                            updated.setNomClient("");
                        }

                        voitureDAO.modifierVoiture(voiture.getId(), updated);

                        listVoitures.clear();
                        listVoitures.addAll(voitureDAO.getAllVoitures());
                        adapter.notifyDataSetChanged();
                        toast("Voiture mise à jour ✔");
                    } catch (VoitureException e) {
                        toast(e.getMessage());
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private Voiture creerVoitureDepuisInputs(EditText marque, EditText modele, EditText annee, EditText prix)
            throws VoitureException {
        if (marque.getText().toString().isEmpty() ||
                modele.getText().toString().isEmpty() ||
                annee.getText().toString().isEmpty() ||
                prix.getText().toString().isEmpty()) {
            throw new VoitureException("Tous les champs sont obligatoires");
        }
        try {
            return new Voiture(
                    marque.getText().toString().trim(),
                    modele.getText().toString().trim(),
                    Integer.parseInt(annee.getText().toString().trim()),
                    Float.parseFloat(prix.getText().toString().trim())
            );
        } catch (NumberFormatException e) {
            throw new VoitureException("Année et prix doivent être numériques");
        }
    }

    private void toast(String txt) {
        Toast.makeText(this, txt, Toast.LENGTH_SHORT).show();
    }
}
