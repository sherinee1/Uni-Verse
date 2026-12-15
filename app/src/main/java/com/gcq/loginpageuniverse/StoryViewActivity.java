package com.gcq.loginpageuniverse;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class StoryViewActivity extends AppCompatActivity {

    private static final int STORY_DURATION = 5000;
    private int currentPosition = 0;
    private ArrayList<StoryModel> storyList;

    private ImageView storyImageView;
    private TextView captionTextView, timestampTextView, uploaderEmailTextView;
    private Button viewersButton;
    private ProgressBar progressBar;

    private Handler handler = new Handler();
    private Runnable storyRunnable;
    private boolean isPaused = false;
    private long remainingTime = STORY_DURATION;
    private long startTime;

    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_story_view);

        storyImageView = findViewById(R.id.storyImageView);
        captionTextView = findViewById(R.id.captionTextView);
        timestampTextView = findViewById(R.id.timestampTextView);
        uploaderEmailTextView = findViewById(R.id.uploaderEmailTextView);
        progressBar = findViewById(R.id.storyProgressBar);

        // Retrieve the story list and current position passed from the previous activity
        storyList = getIntent().getParcelableArrayListExtra("storyList");
        currentPosition = getIntent().getIntExtra("position", 0);

        gestureDetector = new GestureDetector(this, new GestureListener());

        storyImageView.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    pauseStory();
                    break;
                case MotionEvent.ACTION_UP:
                    resumeStory();
                    break;
            }
            return true;
        });

        showStory(currentPosition);
    }

    // Method to upload a new story and immediately display it
    private void uploadStory(StoryModel newStory) {
        // Upload the story to Firestore
        FirebaseFirestore.getInstance()
                .collection("stories")
                .add(newStory)
                .addOnSuccessListener(documentReference -> {
                    // Set the story ID in the newly uploaded story
                    newStory.setStoryId(documentReference.getId());

                    // Add the new story to the list
                    storyList.add(newStory);

                    // Update the current position to show the newly uploaded story
                    currentPosition = storyList.size() - 1; // Show the latest story uploaded

                    // Refresh the UI to show the new story
                    showStory(currentPosition);

                    // Show a toast message or perform other actions if needed
                    Toast.makeText(this, "Story uploaded!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e("StoryViewActivity", "Failed to upload story", e);
                    Toast.makeText(this, "Failed to upload story", Toast.LENGTH_SHORT).show();
                });
    }

    private void showStory(int position) {
        if (storyList == null || position < 0 || position >= storyList.size()) {
            Log.e("StoryView", "Invalid story position: " + position);
            return;
        }

        StoryModel story = storyList.get(position);

        Glide.with(this).load(story.getImageUrl()).into(storyImageView);
        captionTextView.setText(story.getCaption() != null ? story.getCaption() : "");

        if (story.getTimestamp() != null) {
            timestampTextView.setText(formatTimestamp(story.getTimestamp().getTime()));
        } else {
            timestampTextView.setText("Unknown time");
        }

        uploaderEmailTextView.setText(story.getUploaderEmail());

        // Removed viewer button logic

        startStoryProgress();
    }


    private void goToNextStory() {
        currentPosition++;
        if (currentPosition < storyList.size()) {
            handler.removeCallbacks(storyRunnable);
            showStory(currentPosition);
        } else {
            finish(); // End of all stories
        }
    }

    private void goToPreviousStory() {
        currentPosition--;
        if (currentPosition >= 0) {
            handler.removeCallbacks(storyRunnable);
            showStory(currentPosition);
        } else {
            finish(); // Exit if swiped before first story
        }
    }

    private void startStoryProgress() {
        progressBar.setMax(STORY_DURATION);
        progressBar.setProgress(0);
        startTime = System.currentTimeMillis();

        storyRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - startTime;
                if (!isPaused) {
                    progressBar.setProgress((int) elapsed);
                }
                if (elapsed >= STORY_DURATION) {
                    goToNextStory();
                } else {
                    handler.postDelayed(this, 50);
                }
            }
        };

        handler.post(storyRunnable);
    }

    private void pauseStory() {
        isPaused = true;
        handler.removeCallbacks(storyRunnable);
        remainingTime = STORY_DURATION - (System.currentTimeMillis() - startTime);
    }

    private void resumeStory() {
        isPaused = false;
        startTime = System.currentTimeMillis() - (STORY_DURATION - remainingTime);
        handler.post(storyRunnable);
    }



    private String formatTimestamp(long timestamp) {
        long diffMillis = System.currentTimeMillis() - timestamp;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis);
        long hours = TimeUnit.MILLISECONDS.toHours(diffMillis);
        long days = TimeUnit.MILLISECONDS.toDays(diffMillis);

        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + " minutes ago";
        if (hours < 24) return hours + " hours ago";
        if (days == 1) return "Yesterday";

        return new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
                .format(new Date(timestamp));
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            float diffX = e2.getX() - e1.getX();
            if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                if (diffX > 0) {
                    goToPreviousStory();
                } else {
                    goToNextStory();
                }
                return true;
            }
            return false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(storyRunnable);
    }
}
