package com.example.smartbillestimator_nureen_cdcs251;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView tvGithubLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About Application");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvGithubLink = findViewById(R.id.tvGithubLink);
        // Add underline so user knows it is a clickable hyperlink
        tvGithubLink.setPaintFlags(tvGithubLink.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvGithubLink.setOnClickListener(v -> {
            String url = tvGithubLink.getText().toString().trim();
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}