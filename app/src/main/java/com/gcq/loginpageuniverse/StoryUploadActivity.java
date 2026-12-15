package com.gcq.loginpageuniverse;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class StoryUploadActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView storyImageView;
    private EditText captionEditText;
    private Spinner departmentSpinner;
    private Uri selectedImageUri;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story_upload);

        // Initialize Cloudinary
        CloudinaryHelper.initCloudinary(this);

        // Initialize Views
        storyImageView = findViewById(R.id.storyImageView);
        captionEditText = findViewById(R.id.captionEditText);
        departmentSpinner = findViewById(R.id.departmentSpinner); // 👈 New Spinner

        Button uploadButton = findViewById(R.id.uploadStoryButton);
        Button selectImageButton = findViewById(R.id.selectImageButton);

        // Set Spinner Adapter
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.department_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentSpinner.setAdapter(adapter);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        selectImageButton.setOnClickListener(v -> openGallery());
        uploadButton.setOnClickListener(v -> uploadStory());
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
            storyImageView.setImageURI(selectedImageUri);
        }
    }

    private void uploadStory() {
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        String caption = captionEditText.getText().toString().trim();
        if (caption.isEmpty()) {
            Toast.makeText(this, "Please enter a caption", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        Button uploadButton = findViewById(R.id.uploadStoryButton);
        uploadButton.setEnabled(false);

        String userEmail = currentUser.getEmail();
        String selectedDepartment = departmentSpinner.getSelectedItem().toString(); // 👈 Get selected department
        String uploadId = "story_" + System.currentTimeMillis();

        MediaManager.get().upload(selectedImageUri)
                .option("public_id", uploadId)
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        Log.d("Cloudinary", "Upload started...");
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {
                        Log.d("Cloudinary", "Uploading... " + (bytes * 100 / totalBytes) + "%");
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String imageUrl = resultData.get("secure_url").toString();
                        Log.d("Cloudinary", "Upload successful: " + imageUrl);
                        saveStoryToFirestore(userEmail, caption, imageUrl, selectedDepartment); // 👈 Pass department
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Toast.makeText(StoryUploadActivity.this, "Upload failed: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                        Log.e("CloudinaryError", error.getDescription());
                        uploadButton.setEnabled(true);
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {
                        Log.w("Cloudinary", "Upload rescheduled: " + error.getDescription());
                        uploadButton.setEnabled(true);
                    }
                }).dispatch();
    }

    private void saveStoryToFirestore(String userEmail, String caption, String imageUrl, String department) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference storiesRef = db.collection("stories");

        // Step 1: Count existing stories to create custom ID
        storiesRef.get().addOnSuccessListener(querySnapshot -> {
            int count = querySnapshot.size();
            String storyId = "story " + (count + 1); // e.g., story 1, story 2...

            // Step 2: Use LinkedHashMap to preserve order (image last)
            Map<String, Object> storyData = new LinkedHashMap<>();
            storyData.put("email", userEmail);
            storyData.put("caption", caption);
            storyData.put("department", department); // ✅ Save department
            storyData.put("timestamp", FieldValue.serverTimestamp());
            storyData.put("imageUrl", imageUrl); // ✅ Put image last

            // Step 3: Upload using custom ID
            storiesRef.document(storyId)
                    .set(storyData)
                    .addOnSuccessListener(unused -> {
                        Log.d("Firestore", "Story uploaded with ID: " + storyId);
                        Toast.makeText(StoryUploadActivity.this, "Story uploaded successfully!", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent("com.gcq.loginpageuniverse.NEW_STORY_UPLOADED");
                        sendBroadcast(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e("FirestoreError", "Failed to upload story", e);
                        Toast.makeText(StoryUploadActivity.this, "Failed to upload story", Toast.LENGTH_SHORT).show();
                    });

        }).addOnFailureListener(e -> {
            Log.e("FirestoreError", "Failed to count stories", e);
            Toast.makeText(StoryUploadActivity.this, "Failed to upload story", Toast.LENGTH_SHORT).show();
        });
    }
}