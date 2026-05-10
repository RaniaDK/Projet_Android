package com.example.location_voiture;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.ClientViewHolder> {

    private final List<Client> listeClients;
    private OnItemClickListener listener;

    public ClientAdapter(List<Client> listeClients) {
        this.listeClients = listeClients;
    }

    /** ------------------- METTRE À JOUR LA LISTE ------------------- */
    public void updateList(List<Client> nouvelleListe) {
        listeClients.clear();
        listeClients.addAll(nouvelleListe);
        notifyDataSetChanged();
    }

    /** ------------------- INTERFACE POUR LES CLICS ------------------- */
    public interface OnItemClickListener {
        void onModifierClick(int position);
        void onSupprimerClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public static class ClientViewHolder extends RecyclerView.ViewHolder {
        TextView txtNomPrenom, txtEmail, txtTelephone;
        Button btnModifier, btnSupprimer;

        public ClientViewHolder(View itemView, OnItemClickListener listener) {
            super(itemView);
            txtNomPrenom = itemView.findViewById(R.id.txtNomPrenom);
            txtEmail = itemView.findViewById(R.id.txtEmail);
            txtTelephone = itemView.findViewById(R.id.txtTelephone);
            btnModifier = itemView.findViewById(R.id.btnModifierClient);
            btnSupprimer = itemView.findViewById(R.id.btnSupprimerClient);

            btnModifier.setOnClickListener(v -> {
                if(listener != null && getBindingAdapterPosition() != RecyclerView.NO_POSITION)
                    listener.onModifierClick(getBindingAdapterPosition());
            });

            btnSupprimer.setOnClickListener(v -> {
                if(listener != null && getBindingAdapterPosition() != RecyclerView.NO_POSITION)
                    listener.onSupprimerClick(getBindingAdapterPosition());
            });
        }
    }

    @Override
    public ClientViewHolder onCreateViewHolder( ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.client_item, parent, false);
        return new ClientViewHolder(itemView, listener);
    }

    @Override
    public void onBindViewHolder( ClientViewHolder holder, int position) {
        Client c = listeClients.get(position);
        holder.txtNomPrenom.setText(c.getNom() + " " + c.getPrenom());
        holder.txtEmail.setText(c.getEmail());
        holder.txtTelephone.setText(c.getTelephone());
    }

    @Override
    public int getItemCount() {
        return listeClients.size();
    }


}
