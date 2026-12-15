package com.gcq.loginpageuniverse;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.chrisbanes.photoview.PhotoView;

import java.io.File;

public class fullScreen extends AppCompatActivity {

    private PhotoView fullScreenImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen);

        fullScreenImage = findViewById(R.id.full_screen_image);

        String filename = getIntent().getStringExtra("image_filename");
        Log.d("fullScreenActivity", "Received filename: " + filename); // Log the filename

        if (filename != null) {
            File file = new File(getFilesDir(), filename);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                fullScreenImage.setImageBitmap(bitmap);
            } else {
                Toast.makeText(this, "Image not found!", Toast.LENGTH_SHORT).show();
                Log.d("fullScreenActivity", "Image file does not exist: " + file.getAbsolutePath()); // Log if file is missing
            }
        } else {
            Toast.makeText(this, "No image data received!", Toast.LENGTH_SHORT).show();
            Log.d("fullScreenActivity", "No filename received!"); // Log if no filename is passed
        }
    }
}
