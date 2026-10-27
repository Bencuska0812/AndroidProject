package hu.nje.esemenyapp;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class EventAdapter
        extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private List<Event> events;
    private boolean editMode = false;
    private boolean participationMode = false;

    public EventAdapter(List<Event> events) {
        this.events = new ArrayList<>(events);
    }

    public void setEvents(List<Event> events) {
        this.events = new ArrayList<>(events);
        notifyDataSetChanged();
    }

    public void setEditMode(boolean editMode) {
        this.editMode = editMode;
        notifyDataSetChanged();
    }

    public void setParticipationMode(boolean participationMode) {
        this.participationMode = participationMode;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);

        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull EventViewHolder holder,
            int position
    ) {
        Event event = events.get(position);

        holder.title.setText(
                valueOrFallback(event.getTitle(), "Névtelen esemény")
        );

        String date = valueOrFallback(
                event.getDate(),
                "Dátum nincs megadva"
        );

        String location = valueOrFallback(
                event.getLocation(),
                "Helyszín nincs megadva"
        );

        holder.dateLocation.setText(date + " - " + location);

        String creator = valueOrFallback(
                event.getCreatedByName(),
                "ismeretlen"
        );

        holder.creatorName.setText("Létrehozta: " + creator);

        if (editMode) {
            holder.favourite.setVisibility(View.GONE);
            holder.participation.setVisibility(View.GONE);
            holder.editEvent.setVisibility(View.VISIBLE);
            holder.deleteEvent.setVisibility(View.VISIBLE);

            holder.editEvent.setOnClickListener(view ->
                    showEditEventDialog(view, event)
            );

            holder.deleteEvent.setOnClickListener(view ->
                    confirmDeleteEvent(view, event)
            );
        } else {
            holder.favourite.setVisibility(View.VISIBLE);
            holder.participation.setVisibility(
                    participationMode ? View.VISIBLE : View.GONE
            );
            holder.editEvent.setVisibility(View.GONE);
            holder.deleteEvent.setVisibility(View.GONE);

            updateFavouriteIcon(holder.favourite, event.isFavourite());

            holder.favourite.setOnClickListener(view -> {
                holder.favourite.setEnabled(false);

                EventRepository.toggleFavourite(event, error -> {
                    holder.favourite.setEnabled(true);

                    if (error != null) {
                        Toast.makeText(
                                view.getContext(),
                                "Nem sikerült menteni a kedvelést: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    event.setFavourite(!event.isFavourite());
                    updateFavouriteIcon(
                            holder.favourite,
                            event.isFavourite()
                    );
                });
            });

            updateParticipationButton(holder.participation, event);

            holder.participation.setOnClickListener(view -> {
                holder.participation.setEnabled(false);
                boolean wasParticipating = event.isParticipating();

                EventRepository.toggleParticipation(event, error -> {
                    holder.participation.setEnabled(true);

                    if (error != null) {
                        Toast.makeText(
                                view.getContext(),
                                "Nem sikerült menteni a jelentkezést: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    event.setParticipating(!wasParticipating);
                    updateParticipationButton(
                            holder.participation,
                            event
                    );

                    String message = event.isParticipating()
                            ? "Jelentkeztél az eseményre."
                            : "Visszavontad a jelentkezésed.";

                    Toast.makeText(
                            view.getContext(),
                            message,
                            Toast.LENGTH_SHORT
                    ).show();
                });
            });
        }

        holder.itemView.setOnClickListener(view ->
                showEventDetails(view, event)
        );
    }

    private void updateParticipationButton(
            TextView button,
            Event event
    ) {
        if (event.isParticipating()) {
            button.setText("×");
            button.setTextColor(Color.parseColor("#B3261E"));
            button.setContentDescription("Jelentkezés visszavonása");
        } else {
            button.setText("+");
            button.setTextColor(Color.parseColor("#0D7775"));
            button.setContentDescription("Jelentkezés az eseményre");
        }
    }

    private void confirmDeleteEvent(View anchor, Event event) {
        new AlertDialog.Builder(anchor.getContext())
                .setTitle("Esemény törlése")
                .setMessage(
                        "Biztosan törlöd ezt az eseményt?\n\n"
                                + valueOrFallback(
                                event.getTitle(),
                                "Névtelen esemény"
                        )
                )
                .setNegativeButton("Mégse", null)
                .setPositiveButton("Törlés", (dialog, which) ->
                        EventRepository.deleteEvent(event, error -> {
                            if (error != null) {
                                Toast.makeText(
                                        anchor.getContext(),
                                        "Nem sikerült törölni: "
                                                + error.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                                return;
                            }

                            Toast.makeText(
                                    anchor.getContext(),
                                    "Az esemény törölve.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        })
                )
                .show();
    }

    private void showEditEventDialog(View anchor, Event event) {
        View dialogView = LayoutInflater.from(anchor.getContext())
                .inflate(R.layout.dialog_create_event, null);

        TextView dialogTitle =
                dialogView.findViewById(R.id.createDialogTitle);
        EditText titleInput =
                dialogView.findViewById(R.id.inputEventTitle);
        EditText dateInput =
                dialogView.findViewById(R.id.inputEventDate);
        EditText locationInput =
                dialogView.findViewById(R.id.inputEventLocation);
        EditText descriptionInput =
                dialogView.findViewById(R.id.inputEventDescription);

        dialogTitle.setText("Esemény szerkesztése");
        titleInput.setText(event.getTitle());
        dateInput.setText(event.getDate());
        locationInput.setText(event.getLocation());
        descriptionInput.setText(event.getDescription());

        AlertDialog dialog = new AlertDialog.Builder(anchor.getContext())
                .setView(dialogView)
                .setNegativeButton("Mégse", null)
                .setPositiveButton("Mentés", null)
                .create();

        dialog.show();

        dialogView.findViewById(R.id.createDialogBackButton)
                .setOnClickListener(view -> dialog.dismiss());

        dateInput.setOnClickListener(view ->
                showDatePicker(dateInput)
        );

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String newTitle =
                            titleInput.getText().toString().trim();
                    String newDate =
                            dateInput.getText().toString().trim();
                    String newLocation =
                            locationInput.getText().toString().trim();
                    String newDescription =
                            descriptionInput.getText().toString().trim();

                    if (newTitle.isEmpty()) {
                        titleInput.setError("Add meg az esemény nevét.");
                        return;
                    }

                    if (newDate.isEmpty()) {
                        dateInput.setError("Válassz dátumot.");
                        return;
                    }

                    if (newLocation.isEmpty()) {
                        locationInput.setError("Add meg a helyszínt.");
                        return;
                    }

                    String oldTitle = event.getTitle();
                    String oldDate = event.getDate();
                    String oldLocation = event.getLocation();
                    String oldDescription = event.getDescription();

                    event.setTitle(newTitle);
                    event.setDate(newDate);
                    event.setLocation(newLocation);
                    event.setDescription(newDescription);

                    EventRepository.updateEvent(event, error -> {
                        if (error != null) {
                            event.setTitle(oldTitle);
                            event.setDate(oldDate);
                            event.setLocation(oldLocation);
                            event.setDescription(oldDescription);

                            Toast.makeText(
                                    anchor.getContext(),
                                    "Nem sikerült menteni: "
                                            + error.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        Toast.makeText(
                                anchor.getContext(),
                                "A módosítások elmentve.",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();
                    });
                });
    }

    private void showDatePicker(EditText dateInput) {
        Calendar selectedDate = Calendar.getInstance();
        String[] dateParts =
                dateInput.getText().toString().trim().split("-");

        if (dateParts.length == 3) {
            try {
                int year = Integer.parseInt(dateParts[0]);
                int month = Integer.parseInt(dateParts[1]) - 1;
                int day = Integer.parseInt(dateParts[2]);
                selectedDate.set(year, month, day);
            } catch (NumberFormatException ignored) {
                // Hibás dátum esetén a mai dátummal indul a naptár.
            }
        }

        DatePickerDialog datePicker = new DatePickerDialog(
                dateInput.getContext(),
                (picker, year, month, day) -> {
                    String date = String.format(
                            Locale.ROOT,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                    );

                    dateInput.setText(date);
                    dateInput.setError(null);
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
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

    private void showEventDetails(View anchor, Event event) {
        View dialogView = LayoutInflater.from(anchor.getContext())
                .inflate(R.layout.dialog_event_details, null);

        TextView title = dialogView.findViewById(R.id.detailTitle);
        TextView date = dialogView.findViewById(R.id.detailDate);
        TextView location = dialogView.findViewById(R.id.detailLocation);
        TextView description =
                dialogView.findViewById(R.id.detailDescription);
        TextView creator = dialogView.findViewById(R.id.detailCreator);
        MaterialButton participantsToggle =
                dialogView.findViewById(R.id.participantsToggle);
        LinearLayout participantsContainer =
                dialogView.findViewById(R.id.participantsContainer);
        TextView participantsList =
                dialogView.findViewById(R.id.participantsList);

        title.setText(
                valueOrFallback(event.getTitle(), "Névtelen esemény")
        );
        date.setText(
                valueOrFallback(event.getDate(), "Nincs megadva")
        );
        location.setText(
                valueOrFallback(event.getLocation(), "Nincs megadva")
        );
        description.setText(
                valueOrFallback(
                        event.getDescription(),
                        "Nincs leírás megadva."
                )
        );
        creator.setText(
                valueOrFallback(event.getCreatedByName(), "Ismeretlen")
        );

        AlertDialog dialog = new AlertDialog.Builder(anchor.getContext())
                .setView(dialogView)
                .setPositiveButton("Bezárás", null)
                .create();

        final boolean[] participantsLoaded = {false};

        participantsToggle.setOnClickListener(view -> {
            if (participantsContainer.getVisibility() == View.VISIBLE) {
                participantsContainer.setVisibility(View.GONE);
                participantsToggle.setText(
                        "Résztvevők megjelenítése"
                );
                return;
            }

            participantsContainer.setVisibility(View.VISIBLE);
            participantsToggle.setText(
                    "Résztvevők elrejtése"
            );

            if (participantsLoaded[0]) {
                return;
            }

            participantsList.setText("Betöltés...");

            EventRepository.loadParticipants(
                    event.getId(),
                    (names, error) -> {
                        if (!dialog.isShowing()) {
                            return;
                        }

                        if (error != null) {
                            participantsList.setText(
                                    "Nem sikerült betölteni a résztvevőket."
                            );
                            Toast.makeText(
                                    anchor.getContext(),
                                    error.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        participantsLoaded[0] = true;

                        if (names.isEmpty()) {
                            participantsList.setText(
                                    "Még senki nem jelentkezett."
                            );
                            participantsToggle.setText(
                                    "Résztvevők elrejtése (0)"
                            );
                            return;
                        }

                        StringBuilder namesText = new StringBuilder();

                        for (int i = 0; i < names.size(); i++) {
                            if (i > 0) {
                                namesText.append("\n");
                            }

                            namesText.append("• ")
                                    .append(names.get(i));
                        }

                        participantsList.setText(namesText.toString());
                        participantsToggle.setText(
                                "Résztvevők elrejtése ("
                                        + names.size()
                                        + ")"
                        );
                    }
            );
        });

        dialog.show();
    }

    private String valueOrFallback(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }

        return value;
    }

    private void updateFavouriteIcon(
            ImageView imageView,
            boolean isFavourite
    ) {
        imageView.setImageResource(
                isFavourite
                        ? R.drawable.ic_favourite_filled
                        : R.drawable.ic_favourite_blank
        );
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView dateLocation;
        TextView creatorName;
        ImageView favourite;
        TextView participation;
        ImageView editEvent;
        ImageView deleteEvent;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.title);
            dateLocation = itemView.findViewById(R.id.dateLocation);
            creatorName = itemView.findViewById(R.id.creatorName);
            favourite = itemView.findViewById(R.id.favourite);
            participation = itemView.findViewById(R.id.participation);
            editEvent = itemView.findViewById(R.id.editEvent);
            deleteEvent = itemView.findViewById(R.id.deleteEvent);
        }
    }
}