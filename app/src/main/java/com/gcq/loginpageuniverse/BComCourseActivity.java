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

public class BComCourseActivity extends AppCompatActivity {

    private ImageView imgFyTimetable, imgSyTimetable, imgTyTimetable;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bcom_course);

        imgFyTimetable = findViewById(R.id.img_fy_timetable);
        imgSyTimetable = findViewById(R.id.img_sy_timetable);
        imgTyTimetable = findViewById(R.id.img_ty_timetable);

        firestore = FirebaseFirestore.getInstance();

        loadTimetableImages();

        imgFyTimetable.setOnClickListener(view -> openFullScreen("bcom_fy.jpg"));
        imgSyTimetable.setOnClickListener(view -> openFullScreen("bcom_sy.jpg"));
        imgTyTimetable.setOnClickListener(view -> openFullScreen("bcom_ty.jpg"));
    }

    private void loadTimetableImages() {
        firestore.collection("timetables").document("bcom")
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String fyUrl = document.getString("bcom_fy");
                        String syUrl = document.getString("bcom_sy");
                        String tyUrl = document.getString("bcom_ty");

                        if (fyUrl != null) loadImage(fyUrl, imgFyTimetable, "bcom_fy.jpg");
                        if (syUrl != null) loadImage(syUrl, imgSyTimetable, "bcom_sy.jpg");
                        if (tyUrl != null) loadImage(tyUrl, imgTyTimetable, "bcom_ty.jpg");
                    } else {
                        Toast.makeText(BComCourseActivity.this, "No timetables found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(BComCourseActivity.this, "Failed to load data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
        Log.d("BComCourseActivity", "Opening full screen for: " + filename);
        if (filename != null) {
            Intent intent = new Intent(BComCourseActivity.this, fullScreen.class);
            intent.putExtra("image_filename", filename);
            startActivity(intent);
        } else {
            Toast.makeText(BComCourseActivity.this, "No filename to pass!", Toast.LENGTH_SHORT).show();
        }
    }
}
