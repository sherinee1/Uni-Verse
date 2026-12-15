package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ActivityBsc extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bsc);

        // ImageView IDs for BSc Classes (Matches XML layout)
        int[] classImageIds = {
                R.id.class_botany, R.id.class_cs, R.id.class_physics,
                R.id.class_physics2, R.id.class_physics3, R.id.class_zoo, R.id.class_chem
        };

        // Drawable resource names for BSc Classes (Matches res/drawable)
        int[] classImageResources = {
                R.drawable.class_botany, R.drawable.class_cs, R.drawable.class_physics,
                R.drawable.class_physics2, R.drawable.class_physics3, R.drawable.class_zoo, R.drawable.class_chem
        };

        // ImageView IDs for BSc Labs (Matches XML layout)
        int[] labImageIds = {
                R.id.lab_cs, R.id.lab_cs2, R.id.lab_cs3, R.id.lab_physics,
                R.id.lab_physics2, R.id.lab_botany, R.id.lab_botany2, R.id.lab_botany3
        };

        // Drawable resource names for BSc Labs (Matches res/drawable)
        int[] labImageResources = {
                R.drawable.lab_cs, R.drawable.lab_cs2, R.drawable.lab_cs3, R.drawable.lab_physics,
                R.drawable.lab_physics2, R.drawable.lab_botany, R.drawable.lab_botany2, R.drawable.lab_botany3
        };

        // Check array sizes to prevent mismatches
        if (classImageIds.length == classImageResources.length) {
            setClickListeners(classImageIds, classImageResources);
        } else {
            Toast.makeText(this, "Class image arrays are mismatched!", Toast.LENGTH_SHORT).show();
        }

        if (labImageIds.length == labImageResources.length) {
            setClickListeners(labImageIds, labImageResources);
        } else {
            Toast.makeText(this, "Lab image arrays are mismatched!", Toast.LENGTH_SHORT).show();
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
            Intent intent = new Intent(ActivityBsc.this, ImageViewActivity.class);
            intent.putExtra("imageResId", imageResId);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Image resource not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
