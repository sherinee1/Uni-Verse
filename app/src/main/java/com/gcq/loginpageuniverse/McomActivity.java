package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class McomActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mcom);

        // ImageView IDs for MCom Classes (matches XML layout)
        int[] classImageIds = {
                R.id.class_mcom, R.id.class_mcom2, R.id.class_mcom3,
                R.id.class_mcom4, R.id.class_mcom5, R.id.class_mcom6, R.id.class_mcom7
        };

        // Drawable resources for MCom Classes (matches res/drawable)
        int[] classImageResources = {
                R.drawable.class_mcom, R.drawable.class_mcom2, R.drawable.class_mcom3,
                R.drawable.class_mcom4, R.drawable.class_mcom5, R.drawable.class_mcom6, R.drawable.class_mcom7
        };

        // Safety check for equal lengths
        if (classImageIds.length == classImageResources.length) {
            setClickListeners(classImageIds, classImageResources);
        } else {
            Toast.makeText(this, "Image arrays are mismatched!", Toast.LENGTH_SHORT).show();
        }
    }

    // Set click listeners on images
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

    // Open image in full screen
    private void openFullScreenImage(int imageResId) {
        if (imageResId != 0) {
            Intent intent = new Intent(McomActivity.this, ImageViewActivity.class);
            intent.putExtra("imageResId", imageResId);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Image resource not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
