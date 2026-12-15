package com.gcq.loginpageuniverse;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;

public class ActivityResult extends AppCompatActivity {

    private Spinner spinnerClass, spinnerYear;
    private Button btnViewPDF;
    private final HashMap<String, String> pdfLinks = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);


        spinnerClass = findViewById(R.id.spinnerClass);
        spinnerYear = findViewById(R.id.spinnerYear);
        btnViewPDF = findViewById(R.id.btnViewPDF);


        btnViewPDF.setBackgroundColor(Color.parseColor("#192441"));
        btnViewPDF.setTextColor(Color.WHITE);


        setupSpinners();
        loadPDFLinks();

        btnViewPDF.setOnClickListener(v -> openPDF());
    }

    private void setupSpinners() {
        String[] classes = {"BSc", "BA", "BCom", "MCom"};
        ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, classes);
        spinnerClass.setAdapter(classAdapter);

        String[] years = {"FY", "SY", "TY"};
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, years);
        spinnerYear.setAdapter(yearAdapter);
    }

    private void loadPDFLinks() {
        pdfLinks.clear();


        String goaUniversityResultsURL = "https://www.unigoa.ac.in/results/index.php";

        pdfLinks.put("BSc-FY", goaUniversityResultsURL);
        pdfLinks.put("BSc-SY", goaUniversityResultsURL);
        pdfLinks.put("BSc-TY", goaUniversityResultsURL);

        pdfLinks.put("BA-FY", goaUniversityResultsURL);
        pdfLinks.put("BA-SY", goaUniversityResultsURL);
        pdfLinks.put("BA-TY", goaUniversityResultsURL);

        pdfLinks.put("BCom-FY", goaUniversityResultsURL);
        pdfLinks.put("BCom-SY", goaUniversityResultsURL);
        pdfLinks.put("BCom-TY", goaUniversityResultsURL);

        pdfLinks.put("MCom-FY", goaUniversityResultsURL);
        pdfLinks.put("MCom-SY", goaUniversityResultsURL);
    }

    private void openPDF() {
        String selectedClass = (String) spinnerClass.getSelectedItem();
        String selectedYear = (String) spinnerYear.getSelectedItem();

        if (selectedClass == null || selectedYear == null) {
            Toast.makeText(this, "Please select a class and year", Toast.LENGTH_SHORT).show();
            return;
        }

        String key = selectedClass + "-" + selectedYear;

        if (pdfLinks.containsKey(key)) {
            String pdfUrl = pdfLinks.get(key);
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(pdfUrl));
            startActivity(intent);

            Toast.makeText(this, "Opening the official Goa University Results Portal. Please find your result manually.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "No results available for " + key, Toast.LENGTH_SHORT).show();
        }
    }
}
