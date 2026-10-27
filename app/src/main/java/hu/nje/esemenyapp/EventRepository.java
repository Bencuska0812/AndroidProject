package hu.nje.esemenyapp;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EventRepository {

    private static final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    public interface EventsListener {
        void onEventsLoaded(List<Event> events);

        void onError(Exception error);
    }

    public interface ParticipantsCallback {
        void onParticipantsLoaded(List<String> names, Exception error);
    }

    public interface FavouriteCallback {
        void onComplete(Exception error);
    }

    public interface ParticipationCallback {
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
                        event.setParticipating(false);
                        events.add(event);
                    }

                    // Az események azonnal megjelennek, a személyes
                    // állapotok betöltése után frissülnek.
                    listener.onEventsLoaded(new ArrayList<>(events));

                    FirebaseUser user =
                            FirebaseAuth.getInstance().getCurrentUser();

                    if (user == null) {
                        listener.onError(
                                new Exception(
                                        "A kedvencek és jelentkezések "
                                                + "betöltéséhez jelentkezz be."
                                )
                        );
                        return;
                    }

                    String userId = user.getUid();

                    Task<QuerySnapshot> favouritesTask = db
                            .collection("users")
                            .document(userId)
                            .collection("favourites")
                            .get();

                    Task<QuerySnapshot> participationsTask = db
                            .collectionGroup("participants")
                            .whereEqualTo("userId", userId)
                            .get();

                    Tasks.whenAllSuccess(
                                    favouritesTask,
                                    participationsTask
                            )
                            .addOnSuccessListener(results -> {
                                QuerySnapshot favouriteDocuments =
                                        (QuerySnapshot) results.get(0);

                                QuerySnapshot participationDocuments =
                                        (QuerySnapshot) results.get(1);

                                Set<String> favouriteIds = new HashSet<>();

                                for (DocumentSnapshot document
                                        : favouriteDocuments.getDocuments()) {
                                    favouriteIds.add(document.getId());
                                }

                                Set<String> participatingEventIds =
                                        new HashSet<>();

                                for (DocumentSnapshot participant
                                        : participationDocuments
                                        .getDocuments()) {
                                    DocumentReference eventReference =
                                            participant.getReference()
                                                    .getParent()
                                                    .getParent();

                                    if (eventReference != null) {
                                        participatingEventIds.add(
                                                eventReference.getId()
                                        );
                                    }
                                }

                                for (Event event : events) {
                                    event.setFavourite(
                                            favouriteIds.contains(event.getId())
                                    );

                                    event.setParticipating(
                                            participatingEventIds.contains(
                                                    event.getId()
                                            )
                                    );
                                }

                                listener.onEventsLoaded(
                                        new ArrayList<>(events)
                                );
                            })
                            .addOnFailureListener(listener::onError);
                });
    }

    public static void loadParticipants(
            String eventId,
            ParticipantsCallback callback
    ) {
        if (eventId == null || eventId.isEmpty()) {
            callback.onParticipantsLoaded(
                    new ArrayList<>(),
                    new Exception("Az eseményazonosító hiányzik.")
            );
            return;
        }

        db.collection("events")
                .document(eventId)
                .collection("participants")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<String> names = new ArrayList<>();

                    for (DocumentSnapshot document
                            : snapshot.getDocuments()) {
                        String name = document.getString("displayName");

                        if (name == null || name.trim().isEmpty()) {
                            name = "Ismeretlen felhasználó";
                        }

                        names.add(name);
                    }

                    callback.onParticipantsLoaded(names, null);
                })
                .addOnFailureListener(error ->
                        callback.onParticipantsLoaded(
                                new ArrayList<>(),
                                error
                        )
                );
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
                    new Exception("Az eseményazonosító hiányzik.")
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

    public static void toggleParticipation(
            Event event,
            ParticipationCallback callback
    ) {
        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onComplete(
                    new Exception("Jelentkezéshez jelentkezz be.")
            );
            return;
        }

        if (event.getId() == null || event.getId().isEmpty()) {
            callback.onComplete(
                    new Exception("Az eseményazonosító hiányzik.")
            );
            return;
        }

        DocumentReference participantReference = db.collection("events")
                .document(event.getId())
                .collection("participants")
                .document(user.getUid());

        if (event.isParticipating()) {
            participantReference.delete()
                    .addOnSuccessListener(unused ->
                            callback.onComplete(null)
                    )
                    .addOnFailureListener(callback::onComplete);
        } else {
            String displayName = user.getDisplayName();

            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = user.getEmail();
            }

            if (displayName == null || displayName.trim().isEmpty()) {
                displayName = "Ismeretlen felhasználó";
            }

            Map<String, Object> participantData = new HashMap<>();
            participantData.put("userId", user.getUid());
            participantData.put("displayName", displayName);
            participantData.put("joinedAt", FieldValue.serverTimestamp());

            participantReference.set(participantData)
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
        event.setParticipating(false);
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
                    new Exception("Az eseményazonosító hiányzik.")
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
                    new Exception("Az eseményazonosító hiányzik.")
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