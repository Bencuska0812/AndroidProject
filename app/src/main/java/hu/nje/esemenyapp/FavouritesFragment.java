package hu.nje.esemenyapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class FavouritesFragment extends Fragment {

    private EventAdapter adapter;
    private ListenerRegistration eventsListener;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(
                R.layout.fragment_favourites,
                container,
                false
        );

        RecyclerView recyclerView = view.findViewById(R.id.recyclerEvents);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new EventAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        eventsListener = EventRepository.listenForEvents(
                new EventRepository.EventsListener() {
                    @Override
                    public void onEventsLoaded(List<Event> events) {
                        if (!isAdded()) return;

                        List<Event> favourites = new ArrayList<>();

                        for (Event event : events) {
                            if (event.isFavourite()) {
                                favourites.add(event);
                            }
                        }

                        adapter.setEvents(favourites);
                    }

                    @Override
                    public void onError(Exception error) {
                        if (!isAdded()) return;

                        Toast.makeText(
                                requireContext(),
                                "Nem sikerült betölteni a kedvenceket: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        return view;
    }

    @Override
    public void onStop() {
        super.onStop();

        if (eventsListener != null) {
            eventsListener.remove();
            eventsListener = null;
        }
    }
}