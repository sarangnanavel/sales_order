package com.cov.orderbooking.Utils;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.cov.orderbooking.Activity.screen.FindActivity;
import com.cov.orderbooking.Activity.screen.MainActivity;
import com.cov.orderbooking.R;

import java.io.File;
import java.io.IOException;

public class PdfViewer extends AppCompatActivity {
    private ImageView imageView,_shareImage;
    private PdfRenderer pdfRenderer;
    private PdfRenderer.Page currentPage;
    private ParcelFileDescriptor parcelFileDescriptor;
    Context context;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pdfviewactivity);
        imageView = findViewById(R.id.image);
        _shareImage = findViewById(R.id.share);
        context = this;

        Intent _int = getIntent();
        File _imageView = (File) _int.getSerializableExtra("pdfFile");
        _shareImage.setOnClickListener(v -> {
            Uri _uri = FileProvider.getUriForFile(this, getApplication().getPackageName() + ".provider", _imageView);
            Intent _intent = new Intent(Intent.ACTION_SEND);
            _intent.setType("application/pdf");
            _intent.putExtra(Intent.EXTRA_STREAM, _uri);
            _intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(_intent, "Share PDF"));
        });
        // Get the PDF file path
        File pdfFile = new File(getExternalFilesDir("Documents"), "salesOrder.pdf");


        if (pdfFile.exists()) {
            try {
                openPdf(pdfFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void openPdf(File file) throws IOException {
        parcelFileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
        pdfRenderer = new PdfRenderer(parcelFileDescriptor);

        // Open first page (read-only)
        currentPage = pdfRenderer.openPage(0);
        Bitmap bitmap = Bitmap.createBitmap(currentPage.getWidth(), currentPage.getHeight(), Bitmap.Config.ARGB_8888);
        currentPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

        imageView.setImageBitmap(bitmap);
        currentPage.close();
        pdfRenderer.close();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (currentPage != null) currentPage.close();
            if (pdfRenderer != null) pdfRenderer.close();
            if (parcelFileDescriptor != null) parcelFileDescriptor.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        /*Intent _i = new Intent(PdfViewer.this, FindActivity.class);
        startActivity(_i);*/
        super.onBackPressed();
    }
}
