package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class ActivityAdmission extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admission);

        Button btnVisitWebsite = findViewById(R.id.btnVisitWebsite);
        Button btnWatchVideo = findViewById(R.id.btnWatchVideo);
        TextView flyerText = findViewById(R.id.flyerText);

        // 🔹 Make marquee text scroll
        flyerText.setSelected(true);

        // 🔹 Flyer click action
        flyerText.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityAdmission.this, FlyerActivity.class);
            startActivity(intent);
        });

        // 🔹 Open website
        btnVisitWebsite.setOnClickListener(v -> {
            String url = "https://www.gcq.ac.in/contact-for-admission-related-queries/";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });

        // 🔹 Open internal video player
        btnWatchVideo.setOnClickListener(v -> {
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            startActivity(intent);
        });
    }
}
