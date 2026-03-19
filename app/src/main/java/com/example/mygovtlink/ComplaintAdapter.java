package com.example.mygovtlink;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ViewHolder> {
    private List<Complaint> complaintList;
    private DatabaseHelper dbHelper;

    public ComplaintAdapter(List<Complaint> complaintList) {
        this.complaintList = complaintList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        dbHelper = new DatabaseHelper(parent.getContext());
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complaint, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Complaint complaint = complaintList.get(position);
        
        holder.tvDept.setText(complaint.getDepartment());
        holder.tvId.setText("Complaint ID: #" + complaint.getId());
        holder.tvDesc.setText(complaint.getDescription());
        holder.tvStatus.setText(complaint.getStatus());
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        holder.tvTimestamp.setText("Submitted on: " + sdf.format(new Date(complaint.getTimestamp())));

        // Escalation UI
        if (complaint.getEscalationLevel() > 0) {
            holder.tvEscalationMsg.setVisibility(View.VISIBLE);
            holder.tvEscalationMsg.setText(EscalationManager.getEscalationMessage(complaint.getEscalationLevel()));
        } else {
            holder.tvEscalationMsg.setVisibility(View.GONE);
        }

        // Status Styling
        if ("Resolved".equalsIgnoreCase(complaint.getStatus())) {
            holder.tvStatus.setBackgroundResource(R.drawable.status_solved_bg); 
            holder.tvStatus.setTextColor(0xFF1B5E20); 
            holder.btnResolve.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
            holder.tvStatus.setTextColor(0xFFE65100);
            holder.btnResolve.setVisibility(View.VISIBLE);
        }

        holder.btnResolve.setOnClickListener(v -> {
            dbHelper.markResolved(Integer.parseInt(complaint.getId()));
            complaint.setStatus("Resolved");
            notifyItemChanged(position);
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), StatusTrackingActivity.class);
            intent.putExtra("complaint_id", complaint.getId());
            intent.putExtra("department", complaint.getDepartment());
            intent.putExtra("status", complaint.getStatus());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDept, tvId, tvDesc, tvStatus, tvTimestamp, tvEscalationMsg;
        MaterialButton btnResolve;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDept = itemView.findViewById(R.id.tvDept);
            tvId = itemView.findViewById(R.id.tvId);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvEscalationMsg = itemView.findViewById(R.id.tvEscalationMsg);
            btnResolve = itemView.findViewById(R.id.btnResolve);
        }
    }
}
