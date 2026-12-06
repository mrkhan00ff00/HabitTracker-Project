package com.habittracker.app.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.models.HabitStatItem;
import com.habittracker.app.utilities.HabitConstants;

import java.util.ArrayList;
import java.util.List;

public class HabitStatAdapter extends RecyclerView.Adapter<HabitStatAdapter.StatViewHolder> {

    public interface OnStatClickListener {
        void onStatClick(HabitStatItem item);
    }

    private final Context context;
    private final List<HabitStatItem> items = new ArrayList<>();
    private final OnStatClickListener listener;

    public HabitStatAdapter(Context context, OnStatClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<HabitStatItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_habit_stat, parent, false);
        return new StatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatViewHolder holder, int position) {
        HabitStatItem item = items.get(position);
        holder.imgIcon.setImageResource(HabitConstants.resolveIconRes(item.getIcon()));
        holder.tvName.setText(item.getHabitName());
        holder.progressBar.setProgress(item.getCompletionPercent());
        holder.progressBar.setProgressTintList(ColorStateList.valueOf(item.getBarColor()));
        holder.tvPercent.setText(item.getCompletionPercent() + "%");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onStatClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StatViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgIcon;
        final TextView tvName;
        final ProgressBar progressBar;
        final TextView tvPercent;

        StatViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgStatHabitIcon);
            tvName = itemView.findViewById(R.id.tvStatHabitName);
            progressBar = itemView.findViewById(R.id.progressStatHabit);
            tvPercent = itemView.findViewById(R.id.tvStatHabitPercent);
        }
    }
}
