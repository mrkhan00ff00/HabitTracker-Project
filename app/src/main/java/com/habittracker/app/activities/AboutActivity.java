package com.habittracker.app.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.habittracker.app.R;
import com.habittracker.app.utilities.EdgeToEdgeHelper;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.headerAbout), findViewById(R.id.layoutAboutContent));
        findViewById(R.id.btnBackAbout).setOnClickListener(v -> finish());
    }
}
