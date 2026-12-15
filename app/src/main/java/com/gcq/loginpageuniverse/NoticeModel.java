package com.gcq.loginpageuniverse;

public class NoticeModel {
    private String caption;
    private String imageBase64;
    private long timestamp;
    private String documentId; // Needed for deletion

    public NoticeModel() {}

    public NoticeModel(String caption, String imageBase64, long timestamp) {
        this.caption = caption;
        this.imageBase64 = imageBase64;
        this.timestamp = timestamp;
    }

    public String getCaption() {
        return caption;
    }

    public String getImageBase64() {
        return imageBase64;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}










