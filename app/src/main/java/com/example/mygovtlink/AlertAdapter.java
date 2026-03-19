package com.example.mygovtlink;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class AlertAdapter extends RecyclerView.Adapter<AlertAdapter.ViewHolder> {
    private List<Alert> alertList;

    public AlertAdapter(List<Alert> alertList) {
        this.alertList = alertList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alert, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Alert alert = alertList.get(position);
        holder.tvTitle.setText(alert.getTitle());
        holder.tvMessage.setText(alert.getMessage());
        holder.tvTime.setText(alert.getTime());

        // Conditional styling for Public Problems
        if ("Public".equalsIgnoreCase(alert.getType())) {
            holder.cardView.setStrokeColor(Color.parseColor("#D32F2F")); // Red border
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE")); // Light red background
            holder.tvTitle.setTextColor(Color.parseColor("#B71C1C"));
            holder.tvIcon.setText("🚨");
        } else {
            holder.cardView.setStrokeColor(Color.parseColor("#FFE082")); // Amber border
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFFDE7")); // Yellow background
            holder.tvTitle.setTextColor(Color.BLACK);
            holder.tvIcon.setText("⚠");
        }
    }

    @Override
    public int getItemCount() {
        return alertList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvTime, tvIcon;
        MaterialCardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAlertTitle);
            tvMessage = itemView.findViewById(R.id.tvAlertMessage);
            tvTime = itemView.findViewById(R.id.tvAlertTime);
            tvIcon = itemView.findViewById(R.id.tvAlertIcon); // Need to add this ID to XML
            cardView = (MaterialCardView) itemView;
        }
    }
}
