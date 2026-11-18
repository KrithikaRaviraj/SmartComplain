package com.example.studentcomplaint.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentcomplaint.R;
import com.example.studentcomplaint.models.StatusHistory;

import java.util.List;

public class StatusHistoryAdapter extends RecyclerView.Adapter<StatusHistoryAdapter.StatusViewHolder> {

    private final Context context;
    private final List<StatusHistory> historyList;

    public StatusHistoryAdapter(Context context, List<StatusHistory> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public StatusViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_status_history, parent, false);
        return new StatusViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatusViewHolder holder, int position) {
        StatusHistory item = historyList.get(position);

        holder.tvStatus.setText(item.getStatus());
        holder.tvRemarks.setText(item.getRemarks() != null && !item.getRemarks().isEmpty() ? item.getRemarks() : "No additional remarks.");
        holder.tvDate.setText(item.getUpdatedAt());

        // Color coding for timeline dot
        int dotColor;
        String status = item.getStatus();
        if ("Resolved".equalsIgnoreCase(status)) {
            dotColor = ContextCompat.getColor(context, R.color.status_resolved);
        } else if ("In Progress".equalsIgnoreCase(status) || "Assigned".equalsIgnoreCase(status)) {
            dotColor = ContextCompat.getColor(context, R.color.status_in_progress);
        } else if ("Acknowledged".equalsIgnoreCase(status)) {
            dotColor = ContextCompat.getColor(context, R.color.status_acknowledged);
        } else if ("Rejected".equalsIgnoreCase(status)) {
            dotColor = ContextCompat.getColor(context, R.color.status_rejected);
        } else {
            dotColor = ContextCompat.getColor(context, R.color.status_reported);
        }
        holder.dotView.setBackgroundTintList(ColorStateList.valueOf(dotColor));

        // Hide vertical line for the last item in the timeline
        if (position == historyList.size() - 1) {
            holder.lineView.setVisibility(View.INVISIBLE);
        } else {
            holder.lineView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class StatusViewHolder extends RecyclerView.ViewHolder {
        View dotView, lineView;
        TextView tvStatus, tvRemarks, tvDate;

        public StatusViewHolder(@NonNull View itemView) {
            super(itemView);
            dotView = itemView.findViewById(R.id.viewTimelineDot);
            lineView = itemView.findViewById(R.id.viewTimelineLine);
            tvStatus = itemView.findViewById(R.id.tvTimelineStatus);
            tvRemarks = itemView.findViewById(R.id.tvTimelineRemarks);
            tvDate = itemView.findViewById(R.id.tvTimelineDate);
        }
    }
}
