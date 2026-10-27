package hu.nje.esemenyapp;

import com.google.firebase.firestore.Exclude;

public class Event {
    private String id;
    private String title;
    private String date;
    private String location;
    private String description;
    private boolean isFavourite;
    private String createdByUid;
    private String createdByName;
    private transient boolean participating;

    public Event() {
        // A Firestore használja az adatok beolvasásakor.
    }

    public Event(
            String title,
            String date,
            String location,
            String description,
            boolean isFavourite
    ) {
        this.title = title;
        this.date = date;
        this.location = location;
        this.description = description;
        this.isFavourite = isFavourite;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isFavourite() {
        return isFavourite;
    }

    public void setFavourite(boolean favourite) {
        isFavourite = favourite;
    }

    public String getCreatedByUid() {
        return createdByUid;
    }

    public void setCreatedByUid(String createdByUid) {
        this.createdByUid = createdByUid;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    @Exclude
    public boolean isParticipating() {
        return participating;
    }

    @Exclude
    public void setParticipating(boolean participating) {
        this.participating = participating;
    }
}