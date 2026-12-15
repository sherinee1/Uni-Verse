package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class BScCourseActivity extends AppCompatActivity {

    private ImageView imgFyTimetable, imgSyTimetable, imgTyTimetable;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bsc_course);

        imgFyTimetable = findViewById(R.id.img_fy_timetable);
        imgSyTimetable = findViewById(R.id.img_sy_timetable);
        imgTyTimetable = findViewById(R.id.img_ty_timetable);

        firestore = FirebaseFirestore.getInstance(); // Initialize Firestore

        loadTimetableImages();

        // Make images clickable for full-screen view
        imgFyTimetable.setOnClickListener(view -> openFullScreen("fy_timetable.jpg"));
        imgSyTimetable.setOnClickListener(view -> openFullScreen("sy_timetable.jpg"));
        imgTyTimetable.setOnClickListener(view -> openFullScreen("ty_timetable.jpg"));
    }

    private void loadTimetableImages() {
        firestore.collection("timetables").document("bsc")
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String fyUrl = document.getString("fy_timetable");
                        String syUrl = document.getString("sy_timetable");
                        String tyUrl = document.getString("ty_timetable");

                        if (fyUrl != null) loadImage(fyUrl, imgFyTimetable, "fy_timetable.jpg");
                        if (syUrl != null) loadImage(syUrl, imgSyTimetable, "sy_timetable.jpg");
                        if (tyUrl != null) loadImage(tyUrl, imgTyTimetable, "ty_timetable.jpg");
                    } else {
                        Toast.makeText(BScCourseActivity.this, "No timetables found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(BScCourseActivity.this, "Failed to load data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadImage(String imageUrl, ImageView imageView, String filename) {
        File file = new File(getFilesDir(), filename);

        if (file.exists()) {
            Glide.with(this).load(file).into(imageView);
        } else {
            Glide.with(this)
                    .asBitmap()
                    .load(imageUrl)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                            imageView.setImageBitmap(resource);
                            saveImageToInternalStorage(resource, filename);
                        }

                        @Override
                        public void onLoadCleared(Drawable placeholder) {
                        }
                    });
        }
    }

    private void saveImageToInternalStorage(Bitmap bitmap, String filename) {
        File file = new File(getFilesDir(), filename);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Open full-screen activity with image
    private void openFullScreen(String filename) {
        Log.d("BScCourseActivity", "Opening full screen for: " + filename); // Log the filename
        if (filename != null) {
            Intent intent = new Intent(BScCourseActivity.this, fullScreen.class);
            intent.putExtra("image_filename", filename);
            startActivity(intent);
        } else {
            Toast.makeText(BScCourseActivity.this, "No filename to pass!", Toast.LENGTH_SHORT).show();
        }
    }
}
