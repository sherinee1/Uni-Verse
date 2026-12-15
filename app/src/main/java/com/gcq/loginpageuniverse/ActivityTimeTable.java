package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class ActivityTimeTable extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_time_table);

        // Initialize card views
        CardView cardBsc = findViewById(R.id.card_bsc);
        CardView cardBcom = findViewById(R.id.card_bcom);
        CardView cardBa = findViewById(R.id.card_ba);
        CardView cardMcom = findViewById(R.id.card_mcom);
        CardView cardMa = findViewById(R.id.card_ma); // Added MA course card

        // Set click listeners to navigate to different activities
        cardBsc.setOnClickListener(v -> openActivity(BScCourseActivity.class));
        cardBcom.setOnClickListener(v -> openActivity(BComCourseActivity.class));
        cardBa.setOnClickListener(v -> openActivity(BACourseActivity.class));
        cardMcom.setOnClickListener(v -> openActivity(MComCourseActivity.class));
        cardMa.setOnClickListener(v -> openActivity(MACourseActivity.class)); // Added click listener for MA
    }

    private void openActivity(Class<?> activityClass) {
        Intent intent = new Intent(ActivityTimeTable.this, activityClass);
        startActivity(intent);
    }
}
