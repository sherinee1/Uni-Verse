package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FrontPage extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final int UPLOAD_EVENT_REQUEST = 101;
    private static final int UPLOAD_STORY_REQUEST = 100;
    private DrawerLayout drawerLayout;
    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;
    private FloatingActionButton fab;
    private NavigationView navigationView;
    private RecyclerView storiesRecyclerView, eventsRecyclerView;
    private List<StoryModel> storyList;
    private StoryAdapter storyAdapter;
    private List<Event> eventList;
    private EventAdapter eventAdapter;
    private ListenerRegistration eventListener;
    private String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_front_page);

        fab = findViewById(R.id.fab);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // side navigation drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_nav, R.string.close_nav);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // bottom navigation buttons
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setBackground(null);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, FrontPage.class));
            } else if (itemId == R.id.nav_onlinemap) {
                startActivity(new Intent(this, ActivityOnlineMap.class));
            } else if (itemId == R.id.nav_notices) {
                startActivity(new Intent(this, ActivityNotice.class));
            } else if (itemId == R.id.nav_offlinemap) {
                startActivity(new Intent(this, ActivityOfflineMap.class));
            } else {
                return false;
            }
            return true;
        });

        // getting the email address of the user who is posting the picture and liking the event
        currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        fab.setOnClickListener(v -> showBottomDialog());

        // for showing the stories on the front page
        storiesRecyclerView = findViewById(R.id.storiesRecyclerView);
        storiesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        storyList = new ArrayList<>();
        storyAdapter = new StoryAdapter(this, storyList);
        storiesRecyclerView.setAdapter(storyAdapter);
        loadStories();

        // for showing the events on the front page
        eventsRecyclerView = findViewById(R.id.eventsRecyclerView);
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventList = new ArrayList<>();
        eventAdapter = new EventAdapter(this, eventList, currentUserEmail);
        eventsRecyclerView.setAdapter(eventAdapter);

    }

    @Override
    protected void onStart() {
        super.onStart();
        listenToEventUpdates();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (eventListener != null) eventListener.remove();
    }

    private void listenToEventUpdates() {
        eventListener = FirebaseFirestore.getInstance().collection("events")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (querySnapshot != null) {
                        eventList.clear();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Event event = doc.toObject(Event.class);
                            if (event != null) {
                                event.setDocumentId(doc.getId());
                                eventList.add(event);
                            }
                        }
                        eventAdapter.notifyDataSetChanged();
                    }
                });
    }

    // side navigation buttons
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_timetable) {
            startActivity(new Intent(this, ActivityTimeTable.class));
        } else if (itemId == R.id.nav_classes) {
            startActivity(new Intent(this, ActivityClass.class));
        } else if (itemId == R.id.nav_about) {
            startActivity(new Intent(this, ActivityAbout.class));
        } else if (itemId == R.id.nav_feedback) {
            startActivity(new Intent(this, ActivityFeedBack.class));
        } else if (itemId == R.id.nav_faculty) {
            startActivity(new Intent(this, ActivityFaculty.class));
        } else if (itemId == R.id.nav_result) {
            startActivity(new Intent(this, ActivityResult.class));
        } else if (itemId == R.id.nav_admission) {
            startActivity(new Intent(this, ActivityAdmission.class));
        } else if (itemId == R.id.nav_logout) {
            showLogoutConfirmationDialog();
        }

        // to close and open the drawer
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout Confirmation")
                .setMessage("Do you want to logout?")
                .setPositiveButton("OK", (dialog, which) -> {
                    logoutUser(); // Direct logout
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void logoutUser() {
        FirebaseAuth auth = FirebaseAuth.getInstance();

        // Sign out
        auth.signOut();


        SharedPreferences.Editor editor = getSharedPreferences("LoginPrefs", MODE_PRIVATE).edit();
        editor.clear().apply();


        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }




    protected void showBottomDialog() {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.bottomsheetlayout);

        // to upload event
        dialog.findViewById(R.id.uploadevent).setOnClickListener(v -> {
            dialog.dismiss();
            showPasswordDialog(() -> startActivityForResult(new Intent(this, UploadEvent.class), UPLOAD_EVENT_REQUEST));
        });

        // to upload notice
        dialog.findViewById(R.id.uploadnotice).setOnClickListener(v -> {
            dialog.dismiss();
            showPasswordDialog(() -> startActivityForResult(new Intent(this, UploadNotice.class), 100));
        });

        // to upload story
        dialog.findViewById(R.id.uploadstory).setOnClickListener(v -> {
            dialog.dismiss();
            showPasswordDialog(() -> startActivityForResult(new Intent(this, StoryUploadActivity.class), 100));
        });

        //cancel button
        dialog.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.getWindow().setGravity(Gravity.BOTTOM);
    }

    // password for uploading the event , notice and story
    private void showPasswordDialog(Runnable onSuccess) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Password");
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);

        builder.setPositiveButton("Submit", (dialog1, which) -> {
            if ("uni123".equals(input.getText().toString().trim())) {
                onSuccess.run();
            } else {
                Toast.makeText(this, "Incorrect Password!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog1, which) -> dialog1.dismiss());
        builder.show();
    }

    private void loadStories() {
        FirebaseFirestore.getInstance().collection("stories")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<StoryModel> fetchedStories = new ArrayList<>();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Timestamp firestoreTimestamp = doc.getTimestamp("timestamp");
                        String caption = doc.getString("caption");
                        String imageUrl = doc.getString("imageUrl");
                        String uploaderEmail = doc.getString("email");
                        String storyId = doc.getId();

                        if (firestoreTimestamp != null && imageUrl != null && uploaderEmail != null) {
                            Date timestamp = firestoreTimestamp.toDate();
                            fetchedStories.add(new StoryModel(storyId, imageUrl, caption, uploaderEmail, timestamp));
                        } else {
                            Log.w("STORY_WARNING", "Skipped story with missing fields: " + storyId);
                        }
                    }

                    if (!fetchedStories.isEmpty()) {
                        storyList.clear();
                        storyList.addAll(fetchedStories);
                        storyAdapter.notifyDataSetChanged();
                    } else {
                        Log.i("STORY_INFO", "No stories available");
                    }
                })
                .addOnFailureListener(e -> Log.e("STORY_ERROR", "Failed to load stories", e));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == UPLOAD_EVENT_REQUEST && resultCode == RESULT_OK && data != null) {

        }

        if (requestCode == UPLOAD_STORY_REQUEST && resultCode == RESULT_OK && data != null) { // Story Upload
            String imageUri = data.getStringExtra("imageUrl");
            String caption = data.getStringExtra("caption");

            if (imageUri != null && caption != null) {
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

                if (currentUser != null) {
                    String userEmail = currentUser.getEmail();
                    String storyId = "story_" + System.currentTimeMillis();
                    Date timestamp = new Date();

                    FirebaseFirestore firestore = FirebaseFirestore.getInstance();


                    firestore.collection("stories")
                            .whereEqualTo("imageUrl", imageUri)
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                if (queryDocumentSnapshots.isEmpty()) {
                                    StoryModel story = new StoryModel(storyId, imageUri, caption, userEmail, timestamp);
                                    firestore.collection("stories").document(storyId)
                                            .set(story)
                                            .addOnSuccessListener(unused -> {
                                                Toast.makeText(this, "Story Uploaded!", Toast.LENGTH_SHORT).show();
                                                loadStories();
                                            })
                                            .addOnFailureListener(e ->
                                                    Toast.makeText(this, "Failed to upload story", Toast.LENGTH_SHORT).show()
                                            );
                                } else {
                                    Log.e("STORY_UPLOAD", "Duplicate story detected, skipping upload.");
                                }
                            })
                            .addOnFailureListener(e -> Log.e("STORY_CHECK", "Error checking for duplicates", e));
                } else {
                    Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Image URL or Caption is missing", Toast.LENGTH_SHORT).show();
            }
        }
    }
}