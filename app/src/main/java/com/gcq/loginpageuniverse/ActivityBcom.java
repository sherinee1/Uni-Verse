package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ActivityBcom extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bcom);

        // ImageView IDs for BCom Classes (match with XML)
        int[] classImageIds = {
                R.id.class_accounting, R.id.class_businesslaw, R.id.class_economics,
                R.id.class_banking, R.id.class_taxation
        };

        // Drawable resources for full-screen view
        int[] classImageResources = {
                R.drawable.class_accounting, R.drawable.class_businesslaw, R.drawable.class_economics,
                R.drawable.class_banking, R.drawable.class_taxation
        };

        // Safety check
        if (classImageIds.length == classImageResources.length) {
            setClickListeners(classImageIds, classImageResources);
        } else {
            Toast.makeText(this, "Class image arrays are mismatched!", Toast.LENGTH_SHORT).show();
        }
    }

    private void setClickListeners(int[] imageIds, int[] imageResources) {
        for (int i = 0; i < imageIds.length; i++) {
            ImageView imageView = findViewById(imageIds[i]);
            if (imageView != null) {
                int resourceId = imageResources[i];
                imageView.setTag(resourceId);
                imageView.setOnClickListener(view -> openFullScreenImage(resourceId));
            }
        }
    }

    // Opens full-screen image activity
    private void openFullScreenImage(int imageResId) {
        if (imageResId != 0) {
            Intent intent = new Intent(ActivityBcom.this, ImageViewActivity.class);
            intent.putExtra("imageResId", imageResId);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Image resource not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
