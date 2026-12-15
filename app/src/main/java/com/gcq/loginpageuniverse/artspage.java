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

public class artspage extends AppCompatActivity {

    private SearchView searchView;
    private List<Faculty> facultyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.artspage);

        searchView = findViewById(R.id.searchView);

        // Store all faculty views in a list
        facultyList = new ArrayList<>();

        addFaculty(R.id.facultyImage1, R.drawable.brenda,
                R.id.facultyDesignation1, "Ms. Brenda Continho",
                R.id.facultyDescription1, "Asst. Prof. of English");

        addFaculty(R.id.facultyImage2, R.drawable.brijpalarts,
                R.id.facultyDesignation2, "Dr. Brijpal Singh Gahlot",
                R.id.facultyDescription2, "Asst. Prof. in Hindi");

        addFaculty(R.id.facultyImage3, R.drawable.deepaarts,
                R.id.facultyDesignation3, "Dr. Deepa Prajith",
                R.id.facultyDescription3, "Asst. Prof. in English");

        addFaculty(R.id.facultyImage4, R.drawable.rakhiarts,
                R.id.facultyDesignation4, "Dr. Rakhi V. Amonkar",
                R.id.facultyDescription4, "Asst. Prof. in Konkani");

        addFaculty(R.id.facultyImage5, R.drawable.diaarts,
                R.id.facultyDesignation5, "Dr. Remy Dias",
                R.id.facultyDescription5, "Asst. Prof. in History");

        // SearchView Listener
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

    // Helper class to hold each faculty's views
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
