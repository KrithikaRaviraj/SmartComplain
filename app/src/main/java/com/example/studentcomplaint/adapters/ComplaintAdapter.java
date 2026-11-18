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
import com.example.studentcomplaint.models.Complaint;

import java.util.List;

public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder> {

    public interface OnComplaintClickListener {
        void onComplaintClick(Complaint complaint);
    }

    private final Context context;
    private final List<Complaint> complaintList;
    private final OnComplaintClickListener listener;

    public ComplaintAdapter(Context context, List<Complaint> complaintList, OnComplaintClickListener listener) {
        this.context = context;
        this.complaintList = complaintList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_complaint, parent, false);
        return new ComplaintViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position) {
        Complaint complaint = complaintList.get(position);

        holder.tvTitle.setText(complaint.getTitle());
        holder.tvDescription.setText(complaint.getDescription());
        holder.tvCategory.setText(complaint.getCategory());
        holder.tvPriority.setText(complaint.getPriority());
        holder.tvDate.setText(complaint.getCreatedAt());
        holder.tvStatus.setText(complaint.getStatus());

        // Dynamic Priority Text Color
        int priorityColor;
        if ("High".equalsIgnoreCase(complaint.getPriority())) {
            priorityColor = ContextCompat.getColor(context, R.color.priority_high);
        } else if ("Low".equalsIgnoreCase(complaint.getPriority())) {
            priorityColor = ContextCompat.getColor(context, R.color.priority_low);
        } else {
            priorityColor = ContextCompat.getColor(context, R.color.priority_medium);
        }
        holder.tvPriority.setTextColor(priorityColor);

        // Dynamic Status Badge Color
        int statusColor;
        String status = complaint.getStatus();
        if ("Resolved".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(context, R.color.status_resolved);
        } else if ("In Progress".equalsIgnoreCase(status) || "Assigned".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(context, R.color.status_in_progress);
        } else if ("Acknowledged".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(context, R.color.status_acknowledged);
        } else if ("Rejected".equalsIgnoreCase(status)) {
            statusColor = ContextCompat.getColor(context, R.color.status_rejected);
        } else {
            statusColor = ContextCompat.getColor(context, R.color.status_reported);
        }
        holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(statusColor));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onComplaintClick(complaint);
            }
        });
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    public static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvCategory, tvPriority, tvDate, tvStatus;

        public ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
            tvCategory = itemView.findViewById(R.id.tvItemCategory);
            tvPriority = itemView.findViewById(R.id.tvItemPriority);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
        }
    }
}
