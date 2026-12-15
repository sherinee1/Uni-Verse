package com.gcq.loginpageuniverse;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class commercepage extends AppCompatActivity {

    private SearchView searchView;
    private List<Faculty> facultyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.commercepage);

        searchView = findViewById(R.id.searchView);

        facultyList = new ArrayList<>();

        addFaculty(R.id.facultyImage1, R.drawable.hodmaths,
                R.id.facultyDesignation1, "Dr. Parasharam A. Patil",
                R.id.facultyDescription1, "Head of Department of Commerce\nAsst. Prof. in Commerce");

        addFaculty(R.id.facultyImage2, R.drawable.vikrant,
                R.id.facultyDesignation2, "Dr. Vikrant Vijay Mudliyar",
                R.id.facultyDescription2, "Head of Department of Commerce\nAsst. Prof. of Commerce");

        addFaculty(R.id.facultyImage3, R.drawable.sohanicom,
                R.id.facultyDesignation3, "Dr. Sohani Pai Vaidya",
                R.id.facultyDescription3, "Asst. Prof. of Commerce");

        addFaculty(R.id.facultyImage4, R.drawable.antony,
                R.id.facultyDesignation4, "Dr. Anthony Sathish",
                R.id.facultyDescription4, "Asst. Prof. in Commerce");

        addFaculty(R.id.facultyImage5, R.drawable.vidya,
                R.id.facultyDesignation5, "Ms. Vidya R. Dalvi",
                R.id.facultyDescription5, "Asst. Prof. in Commerce");

        // Handle Search Input
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterFaculty(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterFaculty(newText);
                return true;
            }
        });
    }

    private void addFaculty(int imageId, int imageResId, int nameId, String name, int descId, String description) {
        ImageView image = findViewById(imageId);
        TextView nameView = findViewById(nameId);
        TextView descView = findViewById(descId);

        image.setImageResource(imageResId);
        nameView.setText(name);
        descView.setText(description);

        facultyList.add(new Faculty(image, nameView, descView, name.toLowerCase()));
    }

    private void filterFaculty(String query) {
        String lowerQuery = query.toLowerCase().trim();

        for (Faculty faculty : facultyList) {
            if (TextUtils.isEmpty(lowerQuery) || faculty.name.contains(lowerQuery)) {
                faculty.setVisible(true);
            } else {
                faculty.setVisible(false);
            }
        }
    }

    static class Faculty {
        ImageView imageView;
        TextView nameView, descView;
        String name;

        Faculty(ImageView img, TextView nameV, TextView descV, String name) {
            this.imageView = img;
            this.nameView = nameV;
            this.descView = descV;
            this.name = name;
        }

        void setVisible(boolean isVisible) {
            int visibility = isVisible ? LinearLayout.VISIBLE : LinearLayout.GONE;
            imageView.setVisibility(visibility);
            nameView.setVisibility(visibility);
            descView.setVisibility(visibility);
        }
    }
}
