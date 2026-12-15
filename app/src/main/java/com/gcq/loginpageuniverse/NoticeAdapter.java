package com.gcq.loginpageuniverse;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.format.DateFormat;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {

    private List<NoticeModel> noticeList;
    private List<String> bookmarkedNoticeIds;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "NoticePrefs";
    private static final String BOOKMARK_KEY = "Bookmarks";

    public NoticeAdapter(Context context, List<NoticeModel> noticeList) {
        this.noticeList = noticeList;
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.bookmarkedNoticeIds = new ArrayList<>(sharedPreferences.getStringSet(BOOKMARK_KEY, new HashSet<>()));
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        NoticeModel notice = noticeList.get(position);
        holder.caption.setText(notice.getCaption());

        String time = DateFormat.format("dd MMM yyyy hh:mm a", new Date(notice.getTimestamp())).toString();
        holder.noticeTime.setText(time);

        if (notice.getImageBase64() != null && !notice.getImageBase64().isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(notice.getImageBase64(), Base64.DEFAULT);
                Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                holder.image.setImageBitmap(decodedBitmap);

                holder.image.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), FullScreenImageActivity.class);
                    intent.putExtra("imageBase64", notice.getImageBase64());
                    v.getContext().startActivity(intent);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        String noticeId = notice.getDocumentId();
        if (bookmarkedNoticeIds.contains(noticeId)) {
            holder.bookmarkBtn.setImageResource(R.drawable.ic_bookmark_filled);
        } else {
            holder.bookmarkBtn.setImageResource(R.drawable.ic_bookmark_border);
        }

        holder.bookmarkBtn.setOnClickListener(v -> {
            if (bookmarkedNoticeIds.contains(noticeId)) {
                bookmarkedNoticeIds.remove(noticeId);
                holder.bookmarkBtn.setImageResource(R.drawable.ic_bookmark_border);
                Toast.makeText(v.getContext(), "Bookmark removed", Toast.LENGTH_SHORT).show();
            } else {
                bookmarkedNoticeIds.add(noticeId);
                holder.bookmarkBtn.setImageResource(R.drawable.ic_bookmark_filled);
                Toast.makeText(v.getContext(), "Bookmarked", Toast.LENGTH_SHORT).show();
            }

            saveBookmarks();
        });

        holder.deleteNotice.setOnClickListener(v -> {
            Context context = v.getContext();
            new AlertDialog.Builder(context)
                    .setTitle("Delete Notice")
                    .setMessage("Are you sure you want to delete this notice?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        FirebaseFirestore.getInstance()
                                .collection("notices")
                                .document(notice.getDocumentId())
                                .delete()
                                .addOnSuccessListener(aVoid -> {
                                    noticeList.remove(position);
                                    notifyItemRemoved(position);
                                    notifyItemRangeChanged(position, noticeList.size());
                                    Toast.makeText(context, "Notice deleted", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return noticeList.size();
    }

    private void saveBookmarks() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Set<String> bookmarkSet = new HashSet<>(bookmarkedNoticeIds);
        editor.putStringSet(BOOKMARK_KEY, bookmarkSet);
        editor.apply();
    }

    public void showOnlyBookmarked() {
        List<NoticeModel> filtered = new ArrayList<>();
        for (NoticeModel model : noticeList) {
            if (bookmarkedNoticeIds.contains(model.getDocumentId())) {
                filtered.add(model);
            }
        }
        noticeList = filtered;
        notifyDataSetChanged();
    }


    public boolean isBookmarked(String documentId) {
        return bookmarkedNoticeIds.contains(documentId);
    }

    public static class NoticeViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView caption, noticeTime;
        ImageButton deleteNotice, bookmarkBtn;

        public NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.noticeimg);
            caption = itemView.findViewById(R.id.noticecaption);
            noticeTime = itemView.findViewById(R.id.noticeTime);
            deleteNotice = itemView.findViewById(R.id.deleteNotice);
            bookmarkBtn = itemView.findViewById(R.id.bookmarkBtn);
        }
    }
}

