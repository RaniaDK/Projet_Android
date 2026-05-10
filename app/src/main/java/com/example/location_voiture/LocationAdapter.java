package com.example.location_voiture;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.LocationViewHolder> {

    private List<Location> locations;

    public LocationAdapter(List<Location> locations) {
        this.locations = new ArrayList<>(locations);
    }

    public void updateList(List<Location> newLocations) {
        this.locations = new ArrayList<>(newLocations);
        notifyDataSetChanged();
    }

    public static class LocationViewHolder extends RecyclerView.ViewHolder {
        TextView txtClientVoiture, txtDates;

        public LocationViewHolder(View itemView) {
            super(itemView);
            txtClientVoiture = itemView.findViewById(R.id.txtClientVoiture);
            txtDates = itemView.findViewById(R.id.txtDates);
        }
    }

    @Override
    public LocationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.location_item, parent, false);
        return new LocationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder( LocationViewHolder holder, int position) {
        Location loc = locations.get(position);
        holder.txtClientVoiture.setText(loc.getClient() + " - " + loc.getVoiture());
        holder.txtDates.setText("Du " + loc.getDateDebut() + " au " + loc.getDateFin());
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }
}
