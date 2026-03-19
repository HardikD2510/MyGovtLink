package com.example.mygovtlink;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvAlerts;
    private TextView tvAlertsHeader;
    private EscalationManager escalationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);
        escalationManager = new EscalationManager(this);
        
        // Auto check escalation every time app opens
        escalationManager.checkAndEscalateComplaints();

        rvAlerts = findViewById(R.id.rvAlerts);
        tvAlertsHeader = findViewById(R.id.tvAlertsHeader);

        TextView tvAadharDisplay = findViewById(R.id.tvAadharDisplay);
        
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String phone = prefs.getString("phone", "9876543210");
        tvAadharDisplay.setText("+91 " + phone);

        // Emergency Quick Buttons
        setupEmergencyButtons();

        // This is a MaterialCardView in the layout, we treat it as a View for the click listener
        View btnMyComplaints = findViewById(R.id.btnMyComplaints);
        btnMyComplaints.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, MyComplaintsActivity.class)));

        // Troubleshoot Button
        View btnTroubleshoot = findViewById(R.id.btnTroubleshoot);
        btnTroubleshoot.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, TroubleshootActivity.class)));

        // Initialize Department Cards
        setupCard(R.id.cardElectricity, "Electricity", android.R.drawable.ic_menu_compass, R.color.card_electricity, R.color.icon_electricity);
        setupCard(R.id.cardRoadways, "Roadways", android.R.drawable.ic_menu_directions, R.color.card_roadways, R.color.icon_roadways);
        setupCard(R.id.cardWater, "Water Pipeline", android.R.drawable.ic_menu_info_details, R.color.card_water, R.color.icon_water);
        setupCard(R.id.cardWaste, "Waste Mgmt", android.R.drawable.ic_menu_delete, R.color.card_waste, R.color.icon_waste);
        setupCard(R.id.cardHealth, "Public Health", android.R.drawable.ic_menu_myplaces, R.color.card_health, R.color.icon_health);
        setupCard(R.id.cardSafety, "Public Safety", android.R.drawable.ic_lock_idle_lock, R.color.card_safety, R.color.icon_safety);

        setupAlerts();
    }

    private void setupEmergencyButtons() {
        MaterialButton btnGas = findViewById(R.id.btnEmergGas);
        MaterialButton btnElec = findViewById(R.id.btnEmergElec);
        MaterialButton btnWater = findViewById(R.id.btnEmergWater);
        MaterialButton btnRoad = findViewById(R.id.btnEmergRoad);

        btnGas.setOnClickListener(v -> handleEmergency("Gas Leak", "Public Safety"));
        btnElec.setOnClickListener(v -> handleEmergency("Electricity Emergency", "Electricity"));
        btnWater.setOnClickListener(v -> handleEmergency("Water Leakage", "Water Pipeline"));
        btnRoad.setOnClickListener(v -> handleEmergency("Road Accident", "Public Safety"));
    }

    private void handleEmergency(String type, String dept) {
        // Open Complaint Activity with pre-filled data
        Intent intent = new Intent(this, ComplaintActivity.class);
        intent.putExtra("selected_dept", dept);
        intent.putExtra("emergency_type", type);
        startActivity(intent);

        Toast.makeText(this, "Emergency reported: " + type + ". Please provide details.", Toast.LENGTH_SHORT).show();
    }

    private void setupAlerts() {
        List<Alert> alerts = dbHelper.getAllAlerts();
        if (alerts != null && !alerts.isEmpty()) {
            tvAlertsHeader.setVisibility(View.VISIBLE);
            rvAlerts.setVisibility(View.VISIBLE);
            
            AlertAdapter adapter = new AlertAdapter(alerts);
            rvAlerts.setLayoutManager(new LinearLayoutManager(this));
            rvAlerts.setAdapter(adapter);
        } else {
            tvAlertsHeader.setVisibility(View.GONE);
            rvAlerts.setVisibility(View.GONE);
        }
    }

    private void setupCard(int cardId, String name, int iconRes, int bgColorRes, int iconColorRes) {
        View card = findViewById(cardId);
        LinearLayout layout = card.findViewById(R.id.llCardBg);
        TextView tvName = card.findViewById(R.id.tvDeptName);
        ImageView ivIcon = card.findViewById(R.id.ivDeptIcon);
        
        layout.setBackgroundColor(ContextCompat.getColor(this, bgColorRes));
        tvName.setText(name);
        ivIcon.setImageResource(iconRes);
        ivIcon.setColorFilter(ContextCompat.getColor(this, iconColorRes));
        
        card.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ComplaintActivity.class);
            intent.putExtra("selected_dept", name);
            startActivity(intent);
        });
    }
}
