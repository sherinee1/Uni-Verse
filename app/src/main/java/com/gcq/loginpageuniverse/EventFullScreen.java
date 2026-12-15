package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class EventFullScreen extends AppCompatActivity {

    private ImageView fullScreenImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_full_screen);

        fullScreenImageView = findViewById(R.id.fullScreenImageView);

        // Get the image URI from Intent
        Intent intent = getIntent();
        String imageUri = intent.getStringExtra("imageUri");

        if (imageUri != null) {
            // Load the image using Glide
            Glide.with(this)
                    .load(imageUri)
                    .into(fullScreenImageView);
        }
    }
}
