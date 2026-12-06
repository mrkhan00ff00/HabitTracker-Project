package com.habittracker.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.models.CalendarDay;

import java.util.ArrayList;
import java.util.List;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {

    public interface OnDaySelectedListener {
        void onDaySelected(CalendarDay day);
    }

    private final Context context;
    private final List<CalendarDay> days = new ArrayList<>();
    private final OnDaySelectedListener listener;

    public CalendarAdapter(Context context, OnDaySelectedListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setDays(List<CalendarDay> newDays) {
        days.clear();
        days.addAll(newDays);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        return new CalendarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        CalendarDay day = days.get(position);
        if (day.getDayNumber() == 0) {
            holder.tvDayNumber.setText("");
            holder.tvDayNumber.setBackground(null);
            holder.dotCompletion.setVisibility(View.INVISIBLE);
            holder.itemView.setOnClickListener(null);
            return;
        }

        holder.tvDayNumber.setText(String.valueOf(day.getDayNumber()));
        if (day.isSelected()) {
            holder.tvDayNumber.setBackgroundResource(R.drawable.bg_calendar_selected);
            holder.tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.text_white));
        } else {
            holder.tvDayNumber.setBackground(null);
            holder.tvDayNumber.setTextColor(ContextCompat.getColor(context, R.color.text_white));
        }

        holder.dotCompletion.setVisibility(day.isHasCompletion() ? View.VISIBLE : View.INVISIBLE);
        holder.itemView.setOnClickListener(v -> {
            for (CalendarDay item : days) {
                item.setSelected(item.getFullDate() != null && item.getFullDate().equals(day.getFullDate()));
            }
            notifyDataSetChanged();
            if (listener != null) listener.onDaySelected(day);
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class CalendarViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDayNumber;
        final View dotCompletion;

        CalendarViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayNumber = itemView.findViewById(R.id.tvDayNumber);
            dotCompletion = itemView.findViewById(R.id.dotCompletion);
        }
    }
}
