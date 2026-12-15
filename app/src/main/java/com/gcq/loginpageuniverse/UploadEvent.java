package com.gcq.loginpageuniverse;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class UploadEvent extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView eventImageView;
    private EditText captionEditText;
    private ProgressBar progressBar;
    private Uri selectedImageUri;
    private Spinner departmentSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_event);

        eventImageView = findViewById(R.id.eventimg);
        captionEditText = findViewById(R.id.eventcaption);
        progressBar = findViewById(R.id.progressbarevent);
        departmentSpinner = findViewById(R.id.department_spinner);
        FloatingActionButton uploadButton = findViewById(R.id.uploadeventbutton);


        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.department_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentSpinner.setAdapter(adapter);

        eventImageView.setOnClickListener(v -> openGallery());
        uploadButton.setOnClickListener(v -> uploadEvent());
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            eventImageView.setImageURI(selectedImageUri);
        }
    }

    private void uploadEvent() {
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String caption = captionEditText.getText().toString().trim();
        if (caption.isEmpty()) {
            Toast.makeText(this, "Please enter a caption", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedStream = departmentSpinner.getSelectedItem().toString();
        progressBar.setVisibility(View.VISIBLE);

        try {

            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos);
            byte[] imageBytes = baos.toByteArray();
            String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);


            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser == null || currentUser.getEmail() == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.INVISIBLE);
                return;
            }

            String userEmail = currentUser.getEmail().trim().toLowerCase();


            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            CollectionReference eventsRef = firestore.collection("events");


            eventsRef.get().addOnSuccessListener(querySnapshot -> {
                int count = querySnapshot.size();
                String eventId = "event " + (count + 1);


                Map<String, Object> event = new LinkedHashMap<>();
                event.put("caption", caption);
                event.put("uploaderEmail", userEmail);
                event.put("likes", 0);
                event.put("timestamp", FieldValue.serverTimestamp());
                event.put("stream", selectedStream);
                event.put("imageUri", base64Image);


                eventsRef.document(eventId)
                        .set(event)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Event uploaded", Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.INVISIBLE);
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.INVISIBLE);
                        });

            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Error getting event count: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.INVISIBLE);
            });

        } catch (IOException e) {
            e.printStackTrace();
            progressBar.setVisibility(View.INVISIBLE);
            Toast.makeText(this, "Image conversion failed", Toast.LENGTH_SHORT).show();
        }
    }

}