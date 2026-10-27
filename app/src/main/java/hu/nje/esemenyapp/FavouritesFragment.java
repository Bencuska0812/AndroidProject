package hu.nje.esemenyapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FavouritesFragment extends Fragment {

    private EventAdapter adapter;
    private ListenerRegistration eventsListener;
    private EditText searchInput;
    private final List<Event> favouriteEvents = new ArrayList<>();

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

        RecyclerView recyclerView =
                view.findViewById(R.id.recyclerEvents);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new EventAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        searchInput = view.findViewById(R.id.searchEvents);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence text,
                    int start,
                    int count,
                    int after
            ) {
                // Nincs teendő gépelés előtt.
            }

            @Override
            public void onTextChanged(
                    CharSequence text,
                    int start,
                    int before,
                    int count
            ) {
                filterFavourites(text.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Nincs teendő gépelés után.
            }
        });

        eventsListener = EventRepository.listenForEvents(
                new EventRepository.EventsListener() {
                    @Override
                    public void onEventsLoaded(List<Event> events) {
                        if (!isAdded()) {
                            return;
                        }

                        favouriteEvents.clear();

                        for (Event event : events) {
                            if (event.isFavourite()) {
                                favouriteEvents.add(event);
                            }
                        }

                        String query = searchInput == null
                                ? ""
                                : searchInput.getText().toString();

                        filterFavourites(query);
                    }

                    @Override
                    public void onError(Exception error) {
                        if (!isAdded()) {
                            return;
                        }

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

    private void filterFavourites(String query) {
        String normalizedQuery = normalizeForSearch(query);
        List<Event> filteredEvents = new ArrayList<>();

        for (Event event : favouriteEvents) {
            String searchableText =
                    safe(event.getTitle()) + " "
                            + safe(event.getDate()) + " "
                            + safe(event.getLocation());

            if (normalizeForSearch(searchableText)
                    .contains(normalizedQuery)) {
                filteredEvents.add(event);
            }
        }

        adapter.setEvents(filteredEvents);
    }

    private String normalizeForSearch(String text) {
        String normalized = Normalizer.normalize(
                text == null ? "" : text,
                Normalizer.Form.NFD
        );

        return normalized
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private String safe(String value) {
        return value == null ? "" : value;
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