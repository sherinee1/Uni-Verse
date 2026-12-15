package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class ActivityClass extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_class);

        // Finding CardViews
        CardView cardBsc = findViewById(R.id.card_bsc);
        CardView cardBa = findViewById(R.id.card_ba);
        CardView cardBcom = findViewById(R.id.card_bcom);
        CardView cardMcom = findViewById(R.id.card_mcom);
        CardView cardMa = findViewById(R.id.card_ma);

        // Set click listeners
        cardBsc.setOnClickListener(this);
        cardBa.setOnClickListener(this);
        cardBcom.setOnClickListener(this);
        cardMcom.setOnClickListener(this);
        cardMa.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        Class<?> activityClass = null;
        String className = "";

        int id = v.getId();
        if (id == R.id.card_bsc) {
            activityClass = ActivityBsc.class;
            className = "BSc Course";
        } else if (id == R.id.card_ba) {
            activityClass = BAActivity.class;
            className = "BA Course";
        } else if (id == R.id.card_bcom) {
            activityClass = ActivityBcom.class; // ✅ Fixed
            className = "BCom Course";
        } else if (id == R.id.card_mcom) {
            activityClass = McomActivity.class;
            className = "MCom Course";
        } else if (id == R.id.card_ma) {
            activityClass = MAActivity.class;
            className = "MA Course";
        }


        if (activityClass != null) {
            Log.d("ActivityClass", className + " Clicked! Opening " + className + "...");
            Toast.makeText(this, className + " Selected", Toast.LENGTH_SHORT).show();
            openActivity(activityClass);
        }
    }

    private void openActivity(Class<?> activityClass) {
        Intent intent = new Intent(ActivityClass.this, activityClass);
        startActivity(intent);
    }
}
