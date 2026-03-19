package com.example.mygovtlink;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import java.util.List;

public class EscalationWorker extends Worker {
    private static final String TAG = "EscalationWorker";
    private static final long ESCALATION_THRESHOLD = 24 * 60 * 60 * 1000; // 24 hours

    public EscalationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "Escalation check started...");
        DatabaseHelper dbHelper = new DatabaseHelper(getApplicationContext());
        List<Complaint> pendingComplaints = dbHelper.getAllPendingComplaints();
        long currentTime = System.currentTimeMillis();

        for (Complaint complaint : pendingComplaints) {
            long timeDiff = currentTime - complaint.getTimestamp();
            if (timeDiff > ESCALATION_THRESHOLD && complaint.getEscalationLevel() < 3) {
                int newLevel = complaint.getEscalationLevel() + 1;
                dbHelper.updateEscalation(
                        Integer.parseInt(complaint.getId()),
                        newLevel,
                        "Escalated",
                        currentTime
                );
                Log.d(TAG, "Complaint ID " + complaint.getId() + " escalated to level " + newLevel);
            }
        }

        Log.d(TAG, "Escalation check completed.");
        return Result.success();
    }
}
