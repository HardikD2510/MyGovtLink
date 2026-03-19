package com.example.mygovtlink;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MyComplaintsActivity extends AppCompatActivity {
    private RecyclerView rvComplaints;
    private ComplaintAdapter adapter;
    private List<Complaint> complaintList;
    private ProgressBar progressBar;
    private TextView tvNoComplaints;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_complaints);

        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Complaints");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvComplaints = findViewById(R.id.rvComplaints);
        progressBar = findViewById(R.id.progressBar);
        tvNoComplaints = findViewById(R.id.tvNoComplaints);

        rvComplaints.setLayoutManager(new LinearLayoutManager(this));
        complaintList = new ArrayList<>();
        adapter = new ComplaintAdapter(complaintList);
        rvComplaints.setAdapter(adapter);

        fetchComplaints();
    }

    private void fetchComplaints() {
        progressBar.setVisibility(View.VISIBLE);
        
        // Fetching from SQLite
        List<Complaint> fetchedComplaints = dbHelper.getAllComplaints();
        
        progressBar.setVisibility(View.GONE);
        
        if (fetchedComplaints.isEmpty()) {
            tvNoComplaints.setVisibility(View.VISIBLE);
            rvComplaints.setVisibility(View.GONE);
        } else {
            tvNoComplaints.setVisibility(View.GONE);
            rvComplaints.setVisibility(View.VISIBLE);
            complaintList.clear();
            complaintList.addAll(fetchedComplaints);
            adapter.notifyDataSetChanged();
        }
    }
}
