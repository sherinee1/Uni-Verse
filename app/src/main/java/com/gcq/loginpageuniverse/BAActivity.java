package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BAActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ba); // make sure this XML matches your layout file

        // ImageView IDs for BA Classes (Matches IDs in activity_ba.xml)
        int[] classImageIds = {
                R.id.class_literature, R.id.class_history, R.id.class_psychology,
                R.id.class_marathi, R.id.class_sociology
        };

        // Drawable resource names for BA Classes (Matches your res/drawable folder)
        int[] classImageResources = {
                R.drawable.class_literature, R.drawable.class_history, R.drawable.class_psychology,
                R.drawable.class_marathi, R.drawable.class_sociology
        };

        // Check array sizes to prevent mismatches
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
            Intent intent = new Intent(BAActivity.this, ImageViewActivity.class);
            intent.putExtra("imageResId", imageResId);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Image resource not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
