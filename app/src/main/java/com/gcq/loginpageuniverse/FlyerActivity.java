package com.gcq.loginpageuniverse;


import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class FlyerActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flyer);

        ImageView flyerImage = findViewById(R.id.flyerImageView);
        flyerImage.setImageResource(R.drawable.gcq_flyer); // make sure gcq_flyer is in res/drawable
    }
}
