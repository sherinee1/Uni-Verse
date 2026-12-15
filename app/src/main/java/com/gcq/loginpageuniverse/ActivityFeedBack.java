package com.gcq.loginpageuniverse;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.Date;

public class ActivityFeedBack extends AppCompatActivity {

    private RatingBar ratingBar;
    private EditText editTextFeedback;
    private Button btnSubmit;
    private TextView wordCountText, emojiDisplay;
    private static final int WORD_LIMIT = 300;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String userId, userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feed_back);

        // Initialize Views
        ratingBar = findViewById(R.id.ratingBar);
        editTextFeedback = findViewById(R.id.editTextFeedback);
        btnSubmit = findViewById(R.id.btnSubmit);
        wordCountText = findViewById(R.id.wordCountText);
        emojiDisplay = findViewById(R.id.emojiDisplay); // New TextView for Emoji Display

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Get Current User
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            userEmail = user.getEmail();
            userId = generateCustomUserId(userEmail); // Generate custom User ID
        } else {
            Toast.makeText(this, "You need to be logged in to submit feedback.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Set RatingBar star color to Yellow
        ratingBar.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.yellow))); // Set Yellow color from colors.xml

        // Word Count Functionality
        editTextFeedback.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString().trim();
                int words = text.isEmpty() ? 0 : text.split("\\s+").length;
                int remaining = WORD_LIMIT - words;

                if (remaining < 0) {
                    wordCountText.setText("0 words remaining");
                    btnSubmit.setEnabled(false);
                } else {
                    wordCountText.setText(remaining + " words remaining");
                    btnSubmit.setEnabled(true);
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Handle Submit Button Click
        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String feedbackText = editTextFeedback.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(this, "Please provide a rating.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (feedbackText.isEmpty()) {
                Toast.makeText(this, "Please provide your feedback.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save Feedback to Firebase Firestore
            saveFeedbackToFirebase(rating, feedbackText);
        });

        // Handle RatingBar Change
        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            updateEmojiDisplay(rating);
        });
    }

    private void saveFeedbackToFirebase(float rating, String feedbackText) {
        // Get formatted timestamp in Indian time format
        String formattedTime = getFormattedTimestamp();

        // First, get the current count of feedbacks
        db.collection("feedbacks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int feedbackNumber = queryDocumentSnapshots.size() + 1;
                    String feedbackId = "feedback" + feedbackNumber;

                    // Create a Map to store feedback (Maintains order)
                    Map<String, Object> feedback = new LinkedHashMap<>();
                    feedback.put("userId", userId); // Store custom user ID
                    feedback.put("email", userEmail);
                    feedback.put("rating", rating);
                    feedback.put("feedbackText", feedbackText);
                    feedback.put("timestamp", formattedTime);

                    // Save the feedback with custom document ID
                    db.collection("feedbacks")
                            .document(feedbackId)
                            .set(feedback)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Feedback Submitted Successfully!", Toast.LENGTH_SHORT).show();
                                editTextFeedback.setText("");
                                ratingBar.setRating(0);
                                wordCountText.setText(WORD_LIMIT + " words remaining");
                                emojiDisplay.setText(""); // Clear Emoji after submit
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to submit feedback!", Toast.LENGTH_SHORT).show();
                            });

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error while submitting feedback.", Toast.LENGTH_SHORT).show();
                });
    }


    private void updateEmojiDisplay(float rating) {
        String emoji;
        if (rating == 1) {
            emoji = "😞"; // Sad Face
        } else if (rating == 2) {
            emoji = "😟"; // Slightly Sad Face
        } else if (rating == 3) {
            emoji = "😐"; // Neutral Face
        } else if (rating == 4) {
            emoji = "🙂"; // Slightly Happy
        } else {
            emoji = "😃"; // Very Happy
        }
        emojiDisplay.setText(emoji); // Display emoji below the stars
    }

    // Helper method to get formatted timestamp in IST
    private String getFormattedTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a, dd-MM-yyyy", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        return sdf.format(new Date());
    }

    // Helper method to generate custom User ID from email
    private String generateCustomUserId(String email) {
        if (email == null || email.isEmpty()) return "UnknownUser";

        // Remove domain part and replace special characters
        String username = email.split("@")[0]; // Get part before '@'
        username = username.replaceAll("[^a-zA-Z0-9]", "_"); // Replace special chars with '_'

        return username + "_001"; // Append a fixed identifier (or a counter if needed)
    }
}
