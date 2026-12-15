package com.gcq.loginpageuniverse;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class officemembers extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.officemembers);

        // Initialize ImageViews
        ImageView facultyImage1 = findViewById(R.id.facultyImage1);
        ImageView facultyImage2 = findViewById(R.id.facultyImage2);
        ImageView facultyImage3 = findViewById(R.id.facultyImage3);
        ImageView facultyImage4 = findViewById(R.id.facultyImage4);
        ImageView facultyImage5 = findViewById(R.id.facultyImage5);

        // Initialize TextViews
        TextView facultyDesignation1 = findViewById(R.id.facultyDesignation1);
        TextView facultyDescription1 = findViewById(R.id.facultyDescription1);

        TextView facultyDesignation2 = findViewById(R.id.facultyDesignation2);
        TextView facultyDescription2 = findViewById(R.id.facultyDescription2);

        TextView facultyDesignation3 = findViewById(R.id.facultyDesignation3);
        TextView facultyDescription3 = findViewById(R.id.facultyDescription3);

        TextView facultyDesignation4 = findViewById(R.id.facultyDesignation4);
        TextView facultyDescription4 = findViewById(R.id.facultyDescription4);

        TextView facultyDesignation5 = findViewById(R.id.facultyDesignation5);
        TextView facultyDescription5 = findViewById(R.id.facultyDescription5);

        // You can set dynamic values here if needed
        // Example: facultyDesignation1.setText("Updated Designation");
    }
}

