package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MAActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ma);

        ImageView konkaniImage = findViewById(R.id.class_ma_konkani);

        if (konkaniImage != null) {
            konkaniImage.setTag(R.drawable.class_ma_konkani);
            konkaniImage.setOnClickListener(view -> openFullScreenImage(R.drawable.class_ma_konkani));
        } else {
            Toast.makeText(this, "Konkani class image not found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void openFullScreenImage(int imageResId) {
        if (imageResId != 0) {
            Intent intent = new Intent(MAActivity.this, ImageViewActivity.class);
            intent.putExtra("imageResId", imageResId);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Image not available!", Toast.LENGTH_SHORT).show();
        }
    }
}
