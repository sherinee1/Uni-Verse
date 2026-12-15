package com.gcq.loginpageuniverse;

import java.util.ArrayList;
import java.util.List;

public class Event {
    private String caption;
    private String imageUri;
    private int likes;
    private String uploaderEmail;
    private String documentId;
    private List<String> likedBy = new ArrayList<>();

    // empty constructor required for firestore
    public Event() {

    }

    // constructor
    public Event(String caption, String imageUri, int likes, String uploaderEmail) {
        this.caption = caption;
        this.imageUri = imageUri;
        this.likes = likes;
        this.uploaderEmail = uploaderEmail;
        this.likedBy = new ArrayList<>();
    }

    // Getters and Setters
    public String getCaption() {
        return caption;
    }

    public String getImageUri() {
        return imageUri;
    }

    public int getLikes() {
        return likedBy.size(); // dynamically based on list size
    }

    public String getUploaderEmail() {
        return uploaderEmail;
    }

    public void setUploaderEmail(String uploaderEmail) {
        this.uploaderEmail = uploaderEmail;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public List<String> getLikedBy() {
        return likedBy;
    }

    public void setLikedBy(List<String> likedBy) {
        this.likedBy = likedBy;
    }

    // Check if a specific user has liked the post
    public boolean isLikedByUser(String email) {
        return likedBy != null && likedBy.contains(email);
    }

    // Toggle like status for a specific user
    public void toggleLike(String email) {
        if (likedBy == null) {
            likedBy = new ArrayList<>();
        }
        if (likedBy.contains(email)) {
            likedBy.remove(email);
        } else {
            likedBy.add(email);
        }
    }
}

