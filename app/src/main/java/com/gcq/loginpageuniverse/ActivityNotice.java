package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ActivityNotice extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoticeAdapter noticeAdapter;
    private List<NoticeModel> noticeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notice);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.NoticerecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize list and adapter
        noticeList = new ArrayList<>();
        noticeAdapter = new NoticeAdapter(this, noticeList);
        recyclerView.setAdapter(noticeAdapter);

        // Bookmark icon click handler
        ImageView bookmarkIcon = findViewById(R.id.bookmarkIcon);
        bookmarkIcon.setOnClickListener(v -> {
            List<NoticeModel> onlyBookmarked = new ArrayList<>();
            for (NoticeModel model : noticeList) {
                if (noticeAdapter.isBookmarked(model.getDocumentId())) {
                    onlyBookmarked.add(model);
                }
            }

            // Pass to singleton holder
            NoticeDataHolder.getInstance().setBookmarkedList(onlyBookmarked);

            // Open bookmarked activity
            Intent intent = new Intent(ActivityNotice.this, BookmarkedNoticesActivity.class);
            startActivity(intent);
        });

        // Fetch notices from Firestore
        fetchNotices();
    }

    private void fetchNotices() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("notices")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    noticeList.clear();
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        String caption = document.getString("caption");
                        String imageBase64 = document.getString("imageBase64");
                        Long timestamp = document.getLong("timestamp");

                        if (caption != null && imageBase64 != null && timestamp != null) {
                            NoticeModel notice = new NoticeModel(caption, imageBase64, timestamp);
                            notice.setDocumentId(document.getId()); // for delete/bookmark
                            noticeList.add(notice);
                        }
                    }
                    noticeAdapter.notifyDataSetChanged();
                    recyclerView.scrollToPosition(0);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ActivityNotice.this, "Failed to load notices.", Toast.LENGTH_SHORT).show();
                    Log.e("FirestoreError", "Error: " + e.getMessage());
                });
    }
}
