package hu.nje.esemenyapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FeedFragment extends Fragment {

    private EventAdapter adapter;
    private ListenerRegistration eventsListener;
    private EditText searchInput;
    private final List<Event> allEvents = new ArrayList<>();

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(
                R.layout.fragment_feed,
                container,
                false
        );

        RecyclerView recyclerView = view.findViewById(R.id.recyclerEvents);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new EventAdapter(new ArrayList<>());
        adapter.setParticipationMode(true);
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
                filterEvents(text.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Nincs teendő gépelés után.
            }
        });

        view.findViewById(R.id.addEventButton)
                .setOnClickListener(v -> showCreateEventDialog());

        eventsListener = EventRepository.listenForEvents(
                new EventRepository.EventsListener() {
                    @Override
                    public void onEventsLoaded(List<Event> events) {
                        if (!isAdded()) {
                            return;
                        }

                        allEvents.clear();
                        allEvents.addAll(events);

                        String query = searchInput == null
                                ? ""
                                : searchInput.getText().toString();

                        filterEvents(query);
                    }

                    @Override
                    public void onError(Exception error) {
                        if (!isAdded()) {
                            return;
                        }

                        Toast.makeText(
                                requireContext(),
                                "Nem sikerült betölteni az eseményeket: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        return view;
    }

    private void filterEvents(String query) {
        String normalizedQuery = normalizeForSearch(query);
        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.ROOT
        ).format(new Date());

        List<Event> filteredEvents = new ArrayList<>();

        for (Event event : allEvents) {
            String eventDate = safe(event.getDate());

            // A dátum nélküli és a múltbeli eseményeket kihagyjuk.
            if (eventDate.isEmpty() || eventDate.compareTo(today) < 0) {
                continue;
            }

            // Keresés a név, dátum és helyszín alapján.
            String searchableText =
                    safe(event.getTitle()) + " "
                            + eventDate + " "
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

    private void showCreateEventDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_create_event, null);

        EditText titleInput =
                dialogView.findViewById(R.id.inputEventTitle);
        EditText dateInput =
                dialogView.findViewById(R.id.inputEventDate);
        EditText locationInput =
                dialogView.findViewById(R.id.inputEventLocation);
        EditText descriptionInput =
                dialogView.findViewById(R.id.inputEventDescription);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setNegativeButton("Mégse", null)
                .setPositiveButton("Létrehozás", null)
                .create();

        dialog.show();

        dialogView.findViewById(R.id.createDialogBackButton)
                .setOnClickListener(v -> dialog.dismiss());

        dateInput.setOnClickListener(v -> showDatePicker(dateInput));

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String title = titleInput.getText().toString().trim();
                    String date = dateInput.getText().toString().trim();
                    String location =
                            locationInput.getText().toString().trim();
                    String description =
                            descriptionInput.getText().toString().trim();

                    if (title.isEmpty()) {
                        titleInput.setError("Add meg az esemény nevét.");
                        return;
                    }

                    if (date.isEmpty()) {
                        dateInput.setError("Válassz dátumot.");
                        return;
                    }

                    if (location.isEmpty()) {
                        locationInput.setError("Add meg a helyszínt.");
                        return;
                    }

                    EventRepository.createEvent(
                            title,
                            date,
                            location,
                            description,
                            error -> {
                                if (!isAdded()) {
                                    return;
                                }

                                if (error != null) {
                                    Toast.makeText(
                                            requireContext(),
                                            "Nem sikerült létrehozni: "
                                                    + error.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                    return;
                                }

                                Toast.makeText(
                                        requireContext(),
                                        "Az esemény létrejött.",
                                        Toast.LENGTH_SHORT
                                ).show();

                                dialog.dismiss();
                            }
                    );
                });
    }

    private void showDatePicker(EditText dateInput) {
        Calendar today = Calendar.getInstance();

        int year = today.get(Calendar.YEAR);
        int month = today.get(Calendar.MONTH);
        int day = today.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(
                requireContext(),
                (picker, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = String.format(
                            Locale.ROOT,
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    dateInput.setText(selectedDate);
                    dateInput.setError(null);
                },
                year,
                month,
                day
        );

        Calendar minimumDate = Calendar.getInstance();
        minimumDate.set(Calendar.HOUR_OF_DAY, 0);
        minimumDate.set(Calendar.MINUTE, 0);
        minimumDate.set(Calendar.SECOND, 0);
        minimumDate.set(Calendar.MILLISECOND, 0);

        datePicker.getDatePicker()
                .setMinDate(minimumDate.getTimeInMillis());

        datePicker.show();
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