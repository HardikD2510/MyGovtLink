package com.example.mygovtlink;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private BarChart barChart;
    private PieChart pieChart;
    private TextView tvTotal, tvResolved;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);
        tvTotal = findViewById(R.id.tvTotalComplaints);
        tvResolved = findViewById(R.id.tvResolvedComplaints);

        loadAnalyticsData();
    }

    private void loadAnalyticsData() {
        List<Complaint> allComplaints = dbHelper.getAllComplaints();
        int total = allComplaints.size();
        int resolved = 0;

        Map<String, Integer> deptCounts = new HashMap<>();
        String[] depts = {"Electricity", "Roadways", "Water Pipeline", "Waste Mgmt", "Public Health", "Public Safety"};
        for (String d : depts) deptCounts.put(d, 0);

        for (Complaint c : allComplaints) {
            if ("Solved".equalsIgnoreCase(c.getStatus())) {
                resolved++;
            }
            String dept = c.getDepartment();
            if (deptCounts.containsKey(dept)) {
                deptCounts.put(dept, deptCounts.get(dept) + 1);
            }
        }

        tvTotal.setText(String.valueOf(total));
        tvResolved.setText(String.valueOf(resolved));

        setupBarChart(deptCounts);
        setupPieChart(total, resolved);
    }

    private void setupBarChart(Map<String, Integer> deptCounts) {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;

        for (Map.Entry<String, Integer> entry : deptCounts.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Complaints by Department");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setLabelRotationAngle(-45);

        barChart.getDescription().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }

    private void setupPieChart(int total, int resolved) {
        List<PieEntry> entries = new ArrayList<>();
        int pending = total - resolved;

        if (total > 0) {
            entries.add(new PieEntry(resolved, "Resolved"));
            entries.add(new PieEntry(pending, "Pending"));
        } else {
            entries.add(new PieEntry(1, "No Data"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Resolution Status");
        dataSet.setColors(new int[]{Color.GREEN, Color.RED});
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(14f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Status");
        pieChart.animateXY(1000, 1000);
        pieChart.invalidate();
    }
}
