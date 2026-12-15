package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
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

public class MACourseActivity extends AppCompatActivity {

    private ImageView imgFyTimetable, imgSyTimetable;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ma_course);

        imgFyTimetable = findViewById(R.id.img_fy_timetable);
        imgSyTimetable = findViewById(R.id.img_sy_timetable);

        firestore = FirebaseFirestore.getInstance();

        loadTimetableImages();

        imgFyTimetable.setOnClickListener(view -> openFullScreen("ma_fy.jpg"));
        imgSyTimetable.setOnClickListener(view -> openFullScreen("ma_sy.jpg"));
    }

    private void loadTimetableImages() {
        firestore.collection("timetables").document("ma")
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String fyUrl = document.getString("ma_fy");
                        String syUrl = document.getString("ma_sy");

                        if (fyUrl != null) loadImage(fyUrl, imgFyTimetable, "ma_fy.jpg");
                        if (syUrl != null) loadImage(syUrl, imgSyTimetable, "ma_sy.jpg");
                    } else {
                        Toast.makeText(MACourseActivity.this, "No timetables found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MACourseActivity.this, "Failed to load data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
                        public void onLoadCleared(Drawable placeholder) {}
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

    private void openFullScreen(String filename) {
        Log.d("MACourseActivity", "Opening full screen for: " + filename);
        if (filename != null) {
            Intent intent = new Intent(MACourseActivity.this, fullScreen.class);
            intent.putExtra("image_filename", filename);
            startActivity(intent);
        } else {
            Toast.makeText(MACourseActivity.this, "No filename to pass!", Toast.LENGTH_SHORT).show();
        }
    }
}
