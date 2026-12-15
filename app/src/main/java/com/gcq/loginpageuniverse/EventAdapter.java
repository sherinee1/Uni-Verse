package com.gcq.loginpageuniverse;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private Context context;
    private List<Event> eventList;
    private String currentUserEmail;

    public EventAdapter(Context context, List<Event> eventList, String currentUserEmail) {
        this.context = context;
        this.eventList = eventList;
        this.currentUserEmail = currentUserEmail != null ? currentUserEmail.trim().toLowerCase() : "";
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.event_item, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);

        holder.caption.setText(event.getCaption());
        holder.likesCount.setText(String.valueOf(event.getLikes()));

        // Show the email of the user who have uploaded the event
        String uploaderEmail = event.getUploaderEmail();
        if (uploaderEmail != null && !uploaderEmail.isEmpty()) {
            holder.email.setText(uploaderEmail);
        } else {
            holder.email.setText("Unknown User");
        }

        // Decode and show Base64 image
        if (event.getImageUri() != null && !event.getImageUri().isEmpty()) {
            try {
                byte[] imageBytes = Base64.decode(event.getImageUri(), Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                holder.image.setImageBitmap(bitmap);

                // click to view the image in full screen
                holder.image.setOnClickListener(v -> {
                    Intent intent = new Intent(context, FullScreenImageActivity.class);
                    intent.putExtra("imageBase64", event.getImageUri());
                    context.startActivity(intent);
                });
            } catch (Exception e) {
                e.printStackTrace();
                holder.image.setImageResource(R.drawable.ic_image); // fallback
            }
        } else {
            holder.image.setImageResource(R.drawable.ic_image);
        }

        // Set like button based on user's like status
        boolean liked = event.isLikedByUser(currentUserEmail);
        holder.likeButton.setImageResource(liked ? R.drawable.ic_faviorite_filled : R.drawable.ic_heart_outline);

        // Like button toggle logic
        holder.likeButton.setOnClickListener(v -> {
            event.toggleLike(currentUserEmail);

            // Update UI
            boolean nowLiked = event.isLikedByUser(currentUserEmail);
            holder.likeButton.setImageResource(nowLiked ? R.drawable.ic_faviorite_filled : R.drawable.ic_heart_outline);
            holder.likesCount.setText(String.valueOf(event.getLikes()));

            // Push changes to Firestore
            Map<String, Object> updates = new HashMap<>();
            updates.put("likedBy", event.getLikedBy());

            FirebaseFirestore.getInstance()
                    .collection("events")
                    .document(event.getDocumentId())
                    .update(updates);
        });

        // Options menu :  3 dots
        holder.optionsMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.optionsMenu);
            popup.inflate(R.menu.option_menu);

            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.menu_delete) {
                    String uploader = uploaderEmail != null ? uploaderEmail.trim().toLowerCase() : "";
                    Log.d("DELETE_DEBUG", "Uploader: " + uploader + " | CurrentUser: " + currentUserEmail);

                    if (currentUserEmail.equals(uploader)) {
                        FirebaseFirestore.getInstance()
                                .collection("events")
                                .document(event.getDocumentId())
                                .delete()
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(context, "Event Deleted", Toast.LENGTH_SHORT).show();
                                    int currentPosition = holder.getAdapterPosition();
                                    if (currentPosition != RecyclerView.NO_POSITION) {
                                        eventList.remove(currentPosition);
                                        notifyItemRemoved(currentPosition);
                                    }
                                });
                    } else {
                        Toast.makeText(context, "You can only delete your own Event", Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class EventViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView caption, likesCount, email;
        ImageButton likeButton, optionsMenu;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.eventImage);
            caption = itemView.findViewById(R.id.eventCaption);
            likesCount = itemView.findViewById(R.id.likeCount);
            email = itemView.findViewById(R.id.posterEmail);
            likeButton = itemView.findViewById(R.id.likeButton);
            optionsMenu = itemView.findViewById(R.id.moreOptions);
        }
    }
}




