package com.gcq.loginpageuniverse;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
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
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class UploadNotice extends AppCompatActivity {

    private static final int PICK_IMAGES_REQUEST = 1;
    private Uri imageUri;

    private ImageView noticeImg;
    private ProgressBar progressBar;
    private EditText noticeCaption;
    private FloatingActionButton uploadButton;
    private Spinner departmentSpinner;

    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_notice);

        noticeImg = findViewById(R.id.noticeimg);
        progressBar = findViewById(R.id.progressbarnotice);
        noticeCaption = findViewById(R.id.noticecaption);
        uploadButton = findViewById(R.id.uploadnoticebutton);
        departmentSpinner = findViewById(R.id.notice_department_spinner);


        firestore = FirebaseFirestore.getInstance();


        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.department_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentSpinner.setAdapter(adapter);


        noticeImg.setOnClickListener(v -> selectImage());
        uploadButton.setOnClickListener(v -> uploadImage());
    }

    private void selectImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Image"), PICK_IMAGES_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && requestCode == PICK_IMAGES_REQUEST && data != null) {
            imageUri = data.getData();
            noticeImg.setImageURI(imageUri);
        }
    }


    private String convertImageToBase64(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream); // Compress image
            byte[] imageBytes = outputStream.toByteArray();
            return Base64.encodeToString(imageBytes, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void uploadImage() {
        String captionText = noticeCaption.getText().toString().trim();
        String selectedStream = departmentSpinner.getSelectedItem().toString();

        if (imageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (captionText.isEmpty()) {
            Toast.makeText(this, "Please enter a caption", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedStream.equals("Select Stream")) {
            Toast.makeText(this, "Please select a valid stream", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        uploadButton.setEnabled(false);

        String base64Image = convertImageToBase64(imageUri);
        if (base64Image == null) {
            Toast.makeText(this, "Image conversion failed", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.INVISIBLE);
            uploadButton.setEnabled(true);
            return;
        }


        firestore.collection("notices")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int noticeNumber = queryDocumentSnapshots.size() + 1;
                    String noticeId = "notice " + noticeNumber;

                    Map<String, Object> noticeData = new HashMap<>();
                    noticeData.put("imageBase64", base64Image);
                    noticeData.put("caption", captionText);
                    noticeData.put("timestamp", System.currentTimeMillis());
                    noticeData.put("stream", selectedStream);

                    firestore.collection("notices").document(noticeId)
                            .set(noticeData)
                            .addOnCompleteListener(task -> {
                                progressBar.setVisibility(View.INVISIBLE);
                                uploadButton.setEnabled(true);
                                if (task.isSuccessful()) {
                                    Toast.makeText(UploadNotice.this, "Upload Successful!", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(UploadNotice.this, ActivityNotice.class));
                                    finish();
                                } else {
                                    Toast.makeText(UploadNotice.this, "Failed to save notice to Firestore", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(View.INVISIBLE);
                                uploadButton.setEnabled(true);
                                Toast.makeText(UploadNotice.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });

                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.INVISIBLE);
                    uploadButton.setEnabled(true);
                    Toast.makeText(this, "Failed to get notice count: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}


