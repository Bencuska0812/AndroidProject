package hu.nje.esemenyapp;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EventRepository {

    private static final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    public interface EventsListener {
        void onEventsLoaded(List<Event> events);

        void onError(Exception error);
    }

    public interface FavouriteCallback {
        void onComplete(Exception error);
    }

    public interface SaveEventCallback {
        void onComplete(Exception error);
    }

    public static ListenerRegistration listenForEvents(
            EventsListener listener
    ) {
        return db.collection("events")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        listener.onError(error);
                        return;
                    }

                    if (snapshots == null) {
                        listener.onEventsLoaded(new ArrayList<>());
                        return;
                    }

                    List<Event> events = new ArrayList<>();

                    for (QueryDocumentSnapshot document : snapshots) {
                        Event event = document.toObject(Event.class);
                        event.setId(document.getId());
                        event.setFavourite(false);
                        events.add(event);
                    }

                    // Az események először rögtön megjelennek.
                    listener.onEventsLoaded(new ArrayList<>(events));

                    FirebaseUser user =
                            FirebaseAuth.getInstance().getCurrentUser();

                    if (user == null) {
                        listener.onError(
                                new Exception(
                                        "A kedvencek betöltéséhez jelentkezz be."
                                )
                        );
                        return;
                    }

                    // A kedvenceket felhasználónként külön tároljuk.
                    db.collection("users")
                            .document(user.getUid())
                            .collection("favourites")
                            .get()
                            .addOnSuccessListener(favouriteDocuments -> {
                                Set<String> favouriteIds = new HashSet<>();

                                for (DocumentSnapshot favouriteDocument
                                        : favouriteDocuments.getDocuments()) {
                                    favouriteIds.add(
                                            favouriteDocument.getId()
                                    );
                                }

                                for (Event event : events) {
                                    event.setFavourite(
                                            favouriteIds.contains(event.getId())
                                    );
                                }

                                listener.onEventsLoaded(
                                        new ArrayList<>(events)
                                );
                            })
                            .addOnFailureListener(listener::onError);
                });
    }

    public static void toggleFavourite(
            Event event,
            FavouriteCallback callback
    ) {
        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onComplete(
                    new Exception("A kedveléshez jelentkezz be.")
            );
            return;
        }

        if (event.getId() == null || event.getId().isEmpty()) {
            callback.onComplete(
                    new Exception(
                            "Az esemény Firestore-azonosítója hiányzik."
                    )
            );
            return;
        }

        DocumentReference favouriteReference = db.collection("users")
                .document(user.getUid())
                .collection("favourites")
                .document(event.getId());

        if (event.isFavourite()) {
            favouriteReference.delete()
                    .addOnSuccessListener(unused ->
                            callback.onComplete(null)
                    )
                    .addOnFailureListener(callback::onComplete);
        } else {
            favouriteReference.set(event)
                    .addOnSuccessListener(unused ->
                            callback.onComplete(null)
                    )
                    .addOnFailureListener(callback::onComplete);
        }
    }

    public static void createEvent(
            String title,
            String date,
            String location,
            String description,
            SaveEventCallback callback
    ) {
        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onComplete(
                    new Exception("Esemény létrehozásához jelentkezz be.")
            );
            return;
        }

        String creatorName = user.getDisplayName();

        if (creatorName == null || creatorName.trim().isEmpty()) {
            creatorName = user.getEmail();
        }

        Event event = new Event();
        event.setTitle(title);
        event.setDate(date);
        event.setLocation(location);
        event.setDescription(description);
        event.setFavourite(false);
        event.setCreatedByUid(user.getUid());
        event.setCreatedByName(creatorName);

        db.collection("events")
                .add(event)
                .addOnSuccessListener(documentReference ->
                        callback.onComplete(null)
                )
                .addOnFailureListener(callback::onComplete);
    }

    public static void updateEvent(
            Event event,
            SaveEventCallback callback
    ) {
        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onComplete(
                    new Exception("Szerkesztéshez jelentkezz be.")
            );
            return;
        }

        if (event.getId() == null || event.getId().isEmpty()) {
            callback.onComplete(
                    new Exception("Az esemény azonosítója hiányzik.")
            );
            return;
        }

        if (!user.getUid().equals(event.getCreatedByUid())) {
            callback.onComplete(
                    new Exception("Csak a saját eseményedet módosíthatod.")
            );
            return;
        }

        db.collection("events")
                .document(event.getId())
                .update(
                        "title", event.getTitle(),
                        "date", event.getDate(),
                        "location", event.getLocation(),
                        "description", event.getDescription()
                )
                .addOnSuccessListener(unused ->
                        callback.onComplete(null)
                )
                .addOnFailureListener(callback::onComplete);
    }

    public static void deleteEvent(
            Event event,
            SaveEventCallback callback
    ) {
        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onComplete(
                    new Exception("Törléshez jelentkezz be.")
            );
            return;
        }

        if (event.getId() == null || event.getId().isEmpty()) {
            callback.onComplete(
                    new Exception("Az esemény azonosítója hiányzik.")
            );
            return;
        }

        if (!user.getUid().equals(event.getCreatedByUid())) {
            callback.onComplete(
                    new Exception("Csak a saját eseményedet törölheted.")
            );
            return;
        }

        db.collection("events")
                .document(event.getId())
                .delete()
                .addOnSuccessListener(unused ->
                        callback.onComplete(null)
                )
                .addOnFailureListener(callback::onComplete);
    }
}