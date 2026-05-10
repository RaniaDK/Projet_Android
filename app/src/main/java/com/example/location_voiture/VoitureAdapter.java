package com.example.location_voiture;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

/*import androidx.annotation.NonNull;*/
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VoitureAdapter extends RecyclerView.Adapter<VoitureAdapter.VoitureViewHolder> {

    private final List<Voiture> listeVoitures;
    private OnItemClickListener listener;

    public VoitureAdapter(List<Voiture> listeVoitures) {
        this.listeVoitures = listeVoitures;
    }

    public interface OnItemClickListener {
        void onModifierClick(int position);
        void onSupprimerClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
    public static class VoitureViewHolder extends RecyclerView.ViewHolder {
        TextView txtMarqueModele, txtAnnee, txtPrix, txtStatut;
        Button btnModifier, btnSupprimer;

        public VoitureViewHolder(View itemView, OnItemClickListener listener) {
            super(itemView);
            txtMarqueModele = itemView.findViewById(R.id.txtMarqueModele);
            txtAnnee = itemView.findViewById(R.id.txtAnnee);
            txtPrix = itemView.findViewById(R.id.txtPrix);
            txtStatut = itemView.findViewById(R.id.txtStatut);
            btnModifier = itemView.findViewById(R.id.modifier_btn);
            btnSupprimer = itemView.findViewById(R.id.supprimer_btn);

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
    public VoitureViewHolder onCreateViewHolder( ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.voiture_item, parent, false);
        return new VoitureViewHolder(itemView, listener);
    }
    @Override
    public void onBindViewHolder( VoitureViewHolder holder, int position) {
        Voiture v = listeVoitures.get(position);

        holder.txtMarqueModele.setText(v.getMarque() + " - " + v.getModele());
        holder.txtAnnee.setText("Année : " + v.getAnnee());
        holder.txtPrix.setText("Prix : " + v.getPrix() + " DT");

        if(v.isReservee()) {
            holder.txtStatut.setText("Réservée par : " + v.getNomClient());
            holder.txtStatut.setBackgroundColor(Color.parseColor("#FFCDD2")); // rouge clair
            holder.txtStatut.setTextColor(Color.parseColor("#B71C1C"));       // rouge foncé
        } else {
            holder.txtStatut.setText("Disponible");
            holder.txtStatut.setBackgroundColor(Color.parseColor("#C8E6C9")); // vert clair
            holder.txtStatut.setTextColor(Color.parseColor("#1B5E20"));       // vert foncé
        }
    }

    @Override
    public int getItemCount() {
        return listeVoitures.size();
    }

    public void updateList(List<Voiture> nouvelleListe) {
        listeVoitures.clear();
        listeVoitures.addAll(nouvelleListe);
        notifyDataSetChanged();
    }
}
