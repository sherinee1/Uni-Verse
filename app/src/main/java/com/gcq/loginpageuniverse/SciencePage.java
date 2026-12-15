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

public class SciencePage extends AppCompatActivity {

    private SearchView searchView;
    private List<FacultyMember> facultyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sciencepage); // XML layout must include a SearchView with id searchView

        searchView = findViewById(R.id.searchView);
        facultyList = new ArrayList<>();

        addFaculty(R.id.facultyImage1, R.drawable.filipe,
                R.id.facultyDesignation1, "Mr. Filipe A. Rodrigues",
                R.id.facultyDescription1, "Head of Department of C.S\nAsst. Prof. in C.S");

        addFaculty(R.id.facultyImage2, R.drawable.annie,
                R.id.facultyDesignation2, "Dr. Annie F. D’Souza e Gomes",
                R.id.facultyDescription2, "Student Welfare Committee\nAsst. Prof. in Botany");

        addFaculty(R.id.facultyImage3, R.drawable.hodchemistry,
                R.id.facultyDesignation3, "Dr. Shridhar M. Gurav",
                R.id.facultyDescription3, "Head of Department of Chemistry");

        addFaculty(R.id.facultyImage4, R.drawable.olivia,
                R.id.facultyDesignation4, "Mrs. Olivia Soares",
                R.id.facultyDescription4, "Asst. Prof. in C.S");

        addFaculty(R.id.facultyImage5, R.drawable.pujshre,
                R.id.facultyDesignation5, "Mrs. Pujashri Harshad Degvekar",
                R.id.facultyDescription5, "Asst. Prof. in Physics");

        // Handle search filtering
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
        ImageView imageView = findViewById(imageId);
        TextView nameView = findViewById(nameId);
        TextView descView = findViewById(descId);

        imageView.setImageResource(imageResId);
        nameView.setText(name);
        descView.setText(description);

        facultyList.add(new FacultyMember(imageView, nameView, descView, name.toLowerCase()));
    }

    private void filterFaculty(String query) {
        String lowerQuery = query.toLowerCase().trim();

        for (FacultyMember faculty : facultyList) {
            if (TextUtils.isEmpty(lowerQuery) || faculty.name.contains(lowerQuery)) {
                faculty.setVisible(true);
            } else {
                faculty.setVisible(false);
            }
        }
    }

    static class FacultyMember {
        ImageView imageView;
        TextView nameView, descView;
        String name;

        FacultyMember(ImageView img, TextView nameV, TextView descV, String name) {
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



