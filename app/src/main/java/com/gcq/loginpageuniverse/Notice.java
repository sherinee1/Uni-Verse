package com.gcq.loginpageuniverse;

import android.os.Parcel;
import android.os.Parcelable;

public class Notice implements Parcelable {
    private String imageUri;
    private String caption;


    public Notice() {}

    public Notice(String imageUri, String caption) {
        this.imageUri = imageUri;
        this.caption = caption;
    }

    public String getImageUri() {
        return imageUri;
    }

    public String getCaption() {
        return caption;
    }

    // Parcelable implementation
    protected Notice(Parcel in) {
        imageUri = in.readString();
        caption = in.readString();
    }

    public static final Creator<Notice> CREATOR = new Creator<Notice>() {
        @Override
        public Notice createFromParcel(Parcel in) {
            return new Notice(in);
        }

        @Override
        public Notice[] newArray(int size) {
            return new Notice[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(imageUri);
        parcel.writeString(caption);
    }
}
