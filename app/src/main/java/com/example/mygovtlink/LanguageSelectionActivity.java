package com.example.mygovtlink;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class LanguageSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language_selection);

        MaterialButton btnEnglish = findViewById(R.id.btnEnglish);
        MaterialButton btnHindi = findViewById(R.id.btnHindi);

        btnEnglish.setOnClickListener(v -> {
            LocaleHelper.setLocale(this, "en");
            startActivity(new Intent(LanguageSelectionActivity.this, LoginActivity.class));
            finish();
        });

        btnHindi.setOnClickListener(v -> {
            LocaleHelper.setLocale(this, "hi");
            startActivity(new Intent(LanguageSelectionActivity.this, LoginActivity.class));
            finish();
        });
    }
}
