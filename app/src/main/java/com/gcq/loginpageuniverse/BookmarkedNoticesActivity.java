package com.gcq.loginpageuniverse;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookmarkedNoticesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoticeAdapter adapter;
    private List<NoticeModel> allNotices = new ArrayList<>();
    private Set<String> bookmarkedIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmarked_notices);

        recyclerView = findViewById(R.id.bookmarkedRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load bookmarked IDs from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("NoticePrefs", Context.MODE_PRIVATE);
        bookmarkedIds = prefs.getStringSet("Bookmarks", new HashSet<>());

        // Initialize empty adapter
        adapter = new NoticeAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        fetchAndFilterBookmarkedNotices();
    }

    private void fetchAndFilterBookmarkedNotices() {
        FirebaseFirestore.getInstance().collection("notices")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<NoticeModel> filtered = new ArrayList<>();
                    for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                        String id = document.getId();
                        if (bookmarkedIds.contains(id)) {
                            String caption = document.getString("caption");
                            String imageBase64 = document.getString("imageBase64");
                            Long timestamp = document.getLong("timestamp");

                            if (caption != null && imageBase64 != null && timestamp != null) {
                                NoticeModel notice = new NoticeModel(caption, imageBase64, timestamp);
                                notice.setDocumentId(id);
                                filtered.add(notice);
                            }
                        }
                    }
                    adapter = new NoticeAdapter(this, filtered);
                    recyclerView.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load bookmarked notices.", Toast.LENGTH_SHORT).show();
                    Log.e("BookmarkError", e.getMessage());
                });
    }
}


