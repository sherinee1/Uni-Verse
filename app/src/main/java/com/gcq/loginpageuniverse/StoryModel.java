package com.gcq.loginpageuniverse;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class StoryModel implements Parcelable {
    private String storyId;
    private String imageUrl;
    private String caption;
    private String email;

    @ServerTimestamp
    private Date timestamp;

    // Empty constructor
    public StoryModel() {}

    public StoryModel(String storyId, String imageUrl, String caption, String email, Date timestamp) {
        this.storyId = storyId;
        this.imageUrl = imageUrl;
        this.caption = caption;
        this.email = email;
        this.timestamp = timestamp;
    }

    protected StoryModel(Parcel in) {
        storyId = in.readString();
        imageUrl = in.readString();
        caption = in.readString();
        email = in.readString();
        long tmpTime = in.readLong();
        timestamp = tmpTime == -1 ? null : new Date(tmpTime);
    }

    public static final Creator<StoryModel> CREATOR = new Creator<StoryModel>() {
        @Override
        public StoryModel createFromParcel(Parcel in) {
            return new StoryModel(in);
        }

        @Override
        public StoryModel[] newArray(int size) {
            return new StoryModel[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(storyId);
        dest.writeString(imageUrl);
        dest.writeString(caption);
        dest.writeString(email);
        dest.writeLong(timestamp != null ? timestamp.getTime() : -1);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Getters and Setters
    public String getStoryId() { return storyId; }
    public void setStoryId(String storyId) { this.storyId = storyId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    public String getUploaderEmail() { return email; }
    public void setUploaderEmail(String email) { this.email = email; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
