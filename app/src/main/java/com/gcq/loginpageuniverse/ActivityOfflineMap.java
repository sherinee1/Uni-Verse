package com.gcq.loginpageuniverse;

import android.os.Bundle;
import android.os.Environment;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ActivityOfflineMap extends AppCompatActivity {

    private ImageView pdfImageView;
    private Button nextPageButton, prevPageButton, downloadButton;
    private PdfRenderer pdfRenderer;
    private PdfRenderer.Page currentPage;
    private ParcelFileDescriptor fileDescriptor;
    private int currentPageIndex = 0;
    private File pdfFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_map);

        pdfImageView = findViewById(R.id.pdfImageView);
        nextPageButton = findViewById(R.id.nextPageButton);
        prevPageButton = findViewById(R.id.prevPageButton);
        downloadButton = findViewById(R.id.downloadButton);

        pdfFile = new File(getFilesDir(), "Universe offline map.pdf");

        // Copy PDF from assets if not already present
        if (!pdfFile.exists()) {
            copyPdfFromAssets(pdfFile);
        }

        // Open and render the PDF
        openPdfRenderer();

        // Next and Previous page navigation
        nextPageButton.setOnClickListener(v -> showPage(currentPageIndex + 1));
        prevPageButton.setOnClickListener(v -> showPage(currentPageIndex - 1));

        // Download button - Saves to Documents folder
        downloadButton.setOnClickListener(v -> savePdfToDocumentsFolder());
    }

    private void copyPdfFromAssets(File outFile) {
        try (InputStream is = getAssets().open("Universe offline map.pdf");
             FileOutputStream fos = new FileOutputStream(outFile)) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to copy PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void openPdfRenderer() {
        try {
            fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
            pdfRenderer = new PdfRenderer(fileDescriptor);
            showPage(0);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPage(int pageIndex) {
        if (pdfRenderer == null || pageIndex < 0 || pageIndex >= pdfRenderer.getPageCount()) return;

        if (currentPage != null) {
            currentPage.close();
        }

        currentPage = pdfRenderer.openPage(pageIndex);
        Bitmap bitmap = Bitmap.createBitmap(currentPage.getWidth(), currentPage.getHeight(), Bitmap.Config.ARGB_8888);
        currentPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
        pdfImageView.setImageBitmap(bitmap);

        currentPageIndex = pageIndex;
    }

    private void savePdfToDocumentsFolder() {
        File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!documentsDir.exists()) {
            documentsDir.mkdirs();
        }

        File destination = new File(documentsDir, "Universe offline map.pdf");

        try (InputStream is = getAssets().open("Universe offline map.pdf");
             FileOutputStream fos = new FileOutputStream(destination)) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }

            Toast.makeText(this, "PDF saved in Internal Storage → Downloads", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save PDF", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (currentPage != null) currentPage.close();
            if (pdfRenderer != null) pdfRenderer.close();
            if (fileDescriptor != null) fileDescriptor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
