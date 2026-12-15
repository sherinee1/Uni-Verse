package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ImageViewActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_view);

        ImageView fullScreenImage = findViewById(R.id.full_screen_image);
        ImageView closeButton = findViewById(R.id.close_button);


        int imageResId = getIntent().getIntExtra("imageResId", 0);

        if (imageResId != 0) {
            fullScreenImage.setImageResource(imageResId);
        } else {
            Toast.makeText(this, "Image not found!", Toast.LENGTH_SHORT).show();
            finish();
        }


        closeButton.setOnClickListener(v -> finish());
    }
}
