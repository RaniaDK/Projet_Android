package com.example.location_voiture;

import android.os.Bundle;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GestionClients extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ClientAdapter adapter;
    private List<Client> listeClients;
    private Button btnAjouter;

    private ClientDAO clientDAO; // DAO SQLite

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_clients);

        recyclerView = findViewById(R.id.recyclerClients);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAjouter = findViewById(R.id.ajouter_client_btn);

        clientDAO = new ClientDAO(this);

        listeClients = clientDAO.getAllClients();

        adapter = new ClientAdapter(listeClients);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(new ClientAdapter.OnItemClickListener() {
            @Override
            public void onModifierClick(int position) {
                modifierClient(position);
            }
            @Override
            public void onSupprimerClick(int position) {
                supprimerClient(position);
            }
        });
        btnAjouter.setOnClickListener(v -> ajouterClient());

        ImageView retour = findViewById(R.id.retour_btn);
        retour.setOnClickListener(v -> finish());
    }
    private void ajouterClient() {
        showClientDialog("Ajouter un client", null, client -> {

            if (client.getNom().isEmpty() || client.getPrenom().isEmpty() ||
                    client.getEmail().isEmpty() || client.getTelephone().isEmpty()) {
                Toast.makeText(this, "Tous les champs sont obligatoires !", Toast.LENGTH_SHORT).show();
                return;
            }
            long id = clientDAO.ajouterClient(client);
            if (id != -1) {
                client.setId((int) id);
                listeClients = clientDAO.getAllClients();
                adapter.updateList(listeClients);
                Toast.makeText(this, "Client ajouté", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void modifierClient(int position) {
        Client old = listeClients.get(position);

        showClientDialog("Modifier le client", old, clientModif -> {

            if (clientModif.getNom().isEmpty() || clientModif.getPrenom().isEmpty() ||
                    clientModif.getEmail().isEmpty() || clientModif.getTelephone().isEmpty()) {
                Toast.makeText(this, "Tous les champs sont obligatoires !", Toast.LENGTH_SHORT).show();
                return;
            }

            clientModif.setId(old.getId());
            clientDAO.modifierClient(clientModif);
            listeClients = clientDAO.getAllClients();
            adapter.updateList(listeClients);

            Toast.makeText(this, "Client modifié", Toast.LENGTH_SHORT).show();
        });
    }

    private void supprimerClient(int position) {
        Client c = listeClients.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Supprimer")
                .setMessage("Voulez-vous vraiment supprimer ce client ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    clientDAO.supprimerClient(c.getId());
                    listeClients = clientDAO.getAllClients();
                    adapter.updateList(listeClients);
                    Toast.makeText(this, "Client supprimé", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Non", null)
                .show();
    }
    private void showClientDialog(String title, Client clientExistant, OnClientSavedListener listener) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);

        LayoutInflater inflater = getLayoutInflater();
        final android.view.View dialogView = inflater.inflate(R.layout.dialog_ajouter_client, null);
        builder.setView(dialogView);

        final EditText inputNom = dialogView.findViewById(R.id.inputNom);
        final EditText inputPrenom = dialogView.findViewById(R.id.inputPrenom);
        final EditText inputEmail = dialogView.findViewById(R.id.inputEmail);
        final EditText inputTel = dialogView.findViewById(R.id.inputTel);

        if (clientExistant != null) {
            inputNom.setText(clientExistant.getNom());
            inputPrenom.setText(clientExistant.getPrenom());
            inputEmail.setText(clientExistant.getEmail());
            inputTel.setText(clientExistant.getTelephone());
        }

        builder.setPositiveButton(clientExistant == null ? "Ajouter" : "Modifier", null);
        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

            Client c = new Client();
            c.setNom(inputNom.getText().toString().trim());
            c.setPrenom(inputPrenom.getText().toString().trim());
            c.setEmail(inputEmail.getText().toString().trim());
            c.setTelephone(inputTel.getText().toString().trim());

            listener.onSaved(c);
            dialog.dismiss();
        });
    }
    interface OnClientSavedListener {
        void onSaved(Client client);
    }
}
