package com.habittracker.app.adapters;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.models.Habit;
import com.habittracker.app.utilities.HabitConstants;

import java.util.ArrayList;
import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    public interface OnHabitInteractionListener {
        void onHabitClick(Habit habit);
        void onToggleComplete(Habit habit);
        void onEditHabit(Habit habit);
        void onDeleteHabit(Habit habit);
    }

    private final Context context;
    private final List<Habit> habits = new ArrayList<>();
    private final OnHabitInteractionListener listener;
    private final boolean useGreenCheck;
    private final boolean showMoreButton;
    private Habit contextSelectedHabit;

    public HabitAdapter(Context context, OnHabitInteractionListener listener, boolean useGreenCheck, boolean showMoreButton) {
        this.context = context;
        this.listener = listener;
        this.useGreenCheck = useGreenCheck;
        this.showMoreButton = showMoreButton;
    }

    public void setHabits(List<Habit> newHabits) {
        habits.clear();
        if (newHabits != null) {
            habits.addAll(newHabits);
        }
        notifyDataSetChanged();
    }

    public Habit getContextSelectedHabit() {
        return contextSelectedHabit;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habits.get(position);
        holder.tvTitle.setText(habit.getHabitName());

        String subtitle = habit.getDescription() != null && !habit.getDescription().isEmpty()
                ? habit.getDescription()
                : (habit.isCompletedToday() ? "Done" : "Not Done");
        holder.tvSubtitle.setText(subtitle);
        holder.imgIcon.setImageResource(HabitConstants.resolveIconRes(habit.getIcon()));

        if (habit.isCompletedToday()) {
            holder.btnToggleComplete.setBackgroundResource(
                    useGreenCheck ? R.drawable.bg_circle_done_green : R.drawable.bg_circle_done
            );
            holder.imgCompleteCheck.setVisibility(View.VISIBLE);
        } else {
            holder.btnToggleComplete.setBackgroundResource(R.drawable.bg_circle_pending);
            holder.imgCompleteCheck.setVisibility(View.GONE);
        }

        holder.btnMore.setVisibility(showMoreButton ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onHabitClick(habit);
        });

        holder.btnToggleComplete.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(context, R.anim.check_bounce);
            holder.btnToggleComplete.startAnimation(bounce);
            if (listener != null) listener.onToggleComplete(habit);
        });

        // Popup Menu on 3-dot button (Assignment 3 requirement)
        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(context, v);
            popupMenu.getMenuInflater().inflate(R.menu.popup_menu_habit, popupMenu.getMenu());
            popupMenu.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popup_mark_completed) {
                    if (listener != null) listener.onToggleComplete(habit);
                    return true;
                } else if (id == R.id.popup_edit) {
                    if (listener != null) listener.onEditHabit(habit);
                    return true;
                } else if (id == R.id.popup_delete) {
                    if (listener != null) listener.onDeleteHabit(habit);
                    return true;
                }
                return false;
            });
            popupMenu.show();
        });

        // Long-press sets selected habit for Context Menu (Assignment 3 requirement)
        holder.itemView.setOnLongClickListener(v -> {
            contextSelectedHabit = habit;
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return habits.size();
    }

    public static class HabitViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        final ImageView imgIcon;
        final TextView tvTitle;
        final TextView tvSubtitle;
        final ImageButton btnMore;
        final FrameLayout btnToggleComplete;
        final ImageView imgCompleteCheck;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgHabitIcon);
            tvTitle = itemView.findViewById(R.id.tvHabitTitle);
            tvSubtitle = itemView.findViewById(R.id.tvHabitSubtitle);
            btnMore = itemView.findViewById(R.id.btnHabitMore);
            btnToggleComplete = itemView.findViewById(R.id.btnToggleComplete);
            imgCompleteCheck = itemView.findViewById(R.id.imgCompleteCheck);
            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            MenuInflater inflater = new MenuInflater(v.getContext());
            inflater.inflate(R.menu.context_menu_habit, menu);
        }
    }
}
