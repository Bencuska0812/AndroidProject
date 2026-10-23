package hu.nje.esemenyapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {
    private List<Event> events;

    public EventAdapter(List<Event> events) {
        this.events = events;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.title.setText(event.getTitle());
        holder.dateLocation.setText(event.getDate() + " - " + event.getLocation());

        // az ikon az aktuális állapot szerint
        holder.favourite.setImageResource(event.isFavourite() ? R.drawable.ic_favourite_filled : R.drawable.ic_favourite_blank);

        // kattintás: állapot váltás + újrarajzolás
        holder.favourite.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            Event e = events.get(pos);
            e.setFavourite(!e.isFavourite());
            notifyItemChanged(pos);
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView dateLocation;
        ImageView favourite;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            dateLocation = itemView.findViewById(R.id.dateLocation);
            favourite = itemView.findViewById(R.id.favourite);
        }
    }
}
