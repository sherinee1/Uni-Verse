package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class ActivityFaculty extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculty);

        // Arts Section Click Listener
        LinearLayout artsSection = findViewById(R.id.artsSection);
        artsSection.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityFaculty.this, artspage.class);
            startActivity(intent);
        });

        // Science Section Click Listener
        LinearLayout scienceSection = findViewById(R.id.scienceSection);
        scienceSection.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityFaculty.this, SciencePage.class);
            startActivity(intent);
        });

        // Commerce Section Click Listener
        LinearLayout commerceSection = findViewById(R.id.commerceSection);
        commerceSection.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityFaculty.this, commercepage.class);
            startActivity(intent);
        });

        // Office Members Section Click Listener
        LinearLayout officeMemberSection = findViewById(R.id.officeMemberSection);
        officeMemberSection.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityFaculty.this, officemembers.class);
            startActivity(intent);
        });
    }
}
