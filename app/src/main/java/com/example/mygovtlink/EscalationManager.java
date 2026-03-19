package com.example.mygovtlink;

import android.content.Context;
import java.util.List;

public class EscalationManager {

    private static final long ESCALATION_THRESHOLD = 24 * 60 * 60 * 1000; // 24 hours in milliseconds
    private DatabaseHelper dbHelper;

    public EscalationManager(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public void checkAndEscalateComplaints() {
        List<Complaint> complaints = dbHelper.getAllComplaints();
        long currentTime = System.currentTimeMillis();

        for (Complaint complaint : complaints) {
            if (!"Resolved".equalsIgnoreCase(complaint.getStatus())) {
                long timeElapsed = currentTime - complaint.getTimestamp();

                if (timeElapsed > ESCALATION_THRESHOLD && complaint.getEscalationLevel() < 2) {
                    escalateComplaint(complaint);
                }
            }
        }
    }

    private void escalateComplaint(Complaint complaint) {
        int newLevel = complaint.getEscalationLevel() + 1;
        String newStatus = "Escalated";
        long lastUpdated = System.currentTimeMillis();

        dbHelper.updateComplaintEscalation(
                Integer.parseInt(complaint.getId()),
                newStatus,
                newLevel,
                lastUpdated
        );
    }

    public static String getEscalationMessage(int level) {
        switch (level) {
            case 1:
                return "Escalated to District Authority due to delay";
            case 2:
                return "Escalated to State Authority due to critical delay";
            default:
                return "Under Local Authority supervision";
        }
    }
}
