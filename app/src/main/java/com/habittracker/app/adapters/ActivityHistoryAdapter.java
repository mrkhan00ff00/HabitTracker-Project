package com.habittracker.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.models.HabitHistoryItem;

import java.util.ArrayList;
import java.util.List;

public class ActivityHistoryAdapter extends RecyclerView.Adapter<ActivityHistoryAdapter.HistoryViewHolder> {

    private final Context context;
    private final List<HabitHistoryItem> items = new ArrayList<>();

    public ActivityHistoryAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<HabitHistoryItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_activity_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HabitHistoryItem item = items.get(position);
        holder.tvDate.setText(item.getDate());
        if (item.isCompleted()) {
            holder.badge.setBackgroundResource(R.drawable.bg_circle_done_green);
            holder.icon.setImageResource(R.drawable.ic_check_white);
            holder.tvLabel.setText("Completed");
            holder.tvLabel.setTextColor(ContextCompat.getColor(context, R.color.green_completed));
        } else {
            holder.badge.setBackgroundResource(R.drawable.bg_circle_missed_red);
            holder.icon.setImageResource(R.drawable.ic_close_white);
            holder.tvLabel.setText("Missed");
            holder.tvLabel.setTextColor(ContextCompat.getColor(context, R.color.red_missed));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout badge;
        final ImageView icon;
        final TextView tvDate;
        final TextView tvLabel;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            badge = itemView.findViewById(R.id.badgeHistoryStatus);
            icon = itemView.findViewById(R.id.iconHistoryStatus);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvLabel = itemView.findViewById(R.id.tvHistoryLabel);
        }
    }
}
