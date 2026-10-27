package hu.nje.esemenyapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private EventAdapter adapter;
    private ListenerRegistration eventsListener;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(
                R.layout.fragment_profile,
                container,
                false
        );

        TextView usernameView = view.findViewById(R.id.profileUsername);
        TextView createdAtView = view.findViewById(R.id.profileCreatedAt);
        TextView eventCountView = view.findViewById(R.id.profileEventCount);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerMyEvents);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new EventAdapter(new ArrayList<>());
        adapter.setEditMode(true);
        recyclerView.setAdapter(adapter);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            usernameView.setText("Nincs bejelentkezett felhasználó");
            createdAtView.setText("Nem érhető el");
            eventCountView.setText("0 db");
            return view;
        }

        String username = user.getDisplayName();

        if (username == null || username.trim().isEmpty()) {
            username = user.getEmail();
        }

        if (username == null || username.trim().isEmpty()) {
            username = "Ismeretlen felhasználó";
        }

        usernameView.setText(username);

        if (user.getMetadata() != null) {
            long creationTimestamp =
                    user.getMetadata().getCreationTimestamp();

            String creationDate = new SimpleDateFormat(
                    "yyyy. MMMM d.",
                    Locale.forLanguageTag("hu-HU")
            ).format(new Date(creationTimestamp));

            createdAtView.setText(creationDate);
        } else {
            createdAtView.setText("Nem érhető el");
        }

        eventCountView.setText("Betöltés...");

        String currentUserId = user.getUid();

        eventsListener = EventRepository.listenForEvents(
                new EventRepository.EventsListener() {
                    @Override
                    public void onEventsLoaded(List<Event> events) {
                        if (!isAdded()) {
                            return;
                        }

                        String today = new SimpleDateFormat(
                                "yyyy-MM-dd",
                                Locale.ROOT
                        ).format(new Date());

                        List<Event> myActiveEvents = new ArrayList<>();

                        for (Event event : events) {
                            String eventDate = event.getDate();

                            boolean belongsToCurrentUser =
                                    currentUserId.equals(
                                            event.getCreatedByUid()
                                    );

                            boolean isTodayOrFuture =
                                    eventDate != null
                                            && !eventDate.trim().isEmpty()
                                            && eventDate.compareTo(today) >= 0;

                            if (belongsToCurrentUser && isTodayOrFuture) {
                                myActiveEvents.add(event);
                            }
                        }

                        adapter.setEvents(myActiveEvents);
                        eventCountView.setText(
                                myActiveEvents.size() + " db"
                        );
                    }

                    @Override
                    public void onError(Exception error) {
                        if (!isAdded()) {
                            return;
                        }

                        eventCountView.setText("Nem sikerült betölteni");

                        Toast.makeText(
                                requireContext(),
                                "Nem sikerült betölteni a saját eseményeket: "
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