package com.example.mygovtlink;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;

public class StatusTrackingActivity extends AppCompatActivity {

    private TextView tvComplaintId, tvDepartment;
    private ImageView imgStep1, imgStep2, imgStep3, imgStep4;
    private View line1, line2, line3;
    private TextView tvStep1Title, tvStep2Title, tvStep3Title, tvStep4Title;
    private MaterialButton btnRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status_tracking);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvComplaintId = findViewById(R.id.tvComplaintId);
        tvDepartment = findViewById(R.id.tvDepartment);
        imgStep1 = findViewById(R.id.imgStep1);
        imgStep2 = findViewById(R.id.imgStep2);
        imgStep3 = findViewById(R.id.imgStep3);
        imgStep4 = findViewById(R.id.imgStep4);
        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        line3 = findViewById(R.id.line3);
        tvStep1Title = findViewById(R.id.tvStep1Title);
        tvStep2Title = findViewById(R.id.tvStep2Title);
        tvStep3Title = findViewById(R.id.tvStep3Title);
        tvStep4Title = findViewById(R.id.tvStep4Title);
        btnRefresh = findViewById(R.id.btnRefresh);

        String id = getIntent().getStringExtra("complaint_id");
        String dept = getIntent().getStringExtra("department");
        String status = getIntent().getStringExtra("status");

        tvComplaintId.setText("Complaint ID: #" + id);
        tvDepartment.setText(dept + " Department");

        updateStatusUI(status);

        btnRefresh.setOnClickListener(v -> {
            // Simulated refresh
            updateStatusUI(status);
        });
    }

    private void updateStatusUI(String status) {
        // Reset all to grey/inactive first
        resetSteps();

        // Step 1: Submitted is always done if we have an ID
        setStepCompleted(imgStep1, line1, tvStep1Title);

        if ("Sent".equalsIgnoreCase(status) || "In Progress".equalsIgnoreCase(status) || "Solved".equalsIgnoreCase(status) || "Resolved".equalsIgnoreCase(status)) {
            setStepCompleted(imgStep2, line2, tvStep2Title);
        }

        if ("In Progress".equalsIgnoreCase(status) || "Solved".equalsIgnoreCase(status) || "Resolved".equalsIgnoreCase(status)) {
            setStepInProgress(imgStep3, line3, tvStep3Title);
        }

        if ("Solved".equalsIgnoreCase(status) || "Resolved".equalsIgnoreCase(status)) {
            setStepCompleted(imgStep3, line3, tvStep3Title);
            setStepCompleted(imgStep4, null, tvStep4Title);
        }
    }

    private void resetSteps() {
        int grey = getResources().getColor(R.color.grey_light);
        imgStep2.setImageResource(android.R.drawable.checkbox_off_background);
        imgStep2.setColorFilter(grey);
        line2.setBackgroundColor(0xFFE0E0E0);
        tvStep2Title.setTextColor(grey);

        imgStep3.setImageResource(android.R.drawable.ic_menu_recent_history);
        imgStep3.setColorFilter(grey);
        line3.setBackgroundColor(0xFFE0E0E0);
        tvStep3Title.setTextColor(grey);

        imgStep4.setImageResource(android.R.drawable.checkbox_off_background);
        imgStep4.setColorFilter(grey);
        tvStep4Title.setTextColor(grey);
    }

    private void setStepCompleted(ImageView img, View line, TextView title) {
        int green = 0xFF4CAF50;
        img.setImageResource(android.R.drawable.checkbox_on_background);
        img.setColorFilter(green);
        if (line != null) line.setBackgroundColor(green);
        title.setTextColor(0xFF000000);
    }

    private void setStepInProgress(ImageView img, View line, TextView title) {
        int orange = 0xFFFF9800;
        img.setImageResource(android.R.drawable.ic_menu_recent_history);
        img.setColorFilter(orange);
        if (line != null) line.setBackgroundColor(0xFFE0E0E0);
        title.setTextColor(0xFF000000);
    }
}
