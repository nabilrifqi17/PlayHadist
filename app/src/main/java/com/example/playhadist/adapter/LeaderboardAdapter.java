package com.example.playhadist.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.playhadist.databinding.ItemLeaderboardBinding;
import com.example.playhadist.model.UserProgress;
import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    private List<UserProgress> userList;

    public LeaderboardAdapter(List<UserProgress> userList) {
        this.userList = userList;
    }

    public void updateList(List<UserProgress> newList) {
        this.userList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLeaderboardBinding binding = ItemLeaderboardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserProgress user = userList.get(position);
        int rank = position + 4; // Start from 4 because Top 3 are in the podium

        holder.binding.tvRankNumber.setText(String.valueOf(rank));
        
        String name = user.getDisplayName();
        if (name == null || name.isEmpty()) {
            name = user.getUserId();
        }
        holder.binding.tvLeaderboardName.setText(name);
        
        holder.binding.tvLeaderboardTitle.setText(user.getCurrentRank() + " • Lvl " + user.getLevel());
        holder.binding.tvLeaderboardPoints.setText(String.format("%,d", user.getPoints()));

        holder.binding.tvRankNumber.setTextColor(Color.BLACK);
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ItemLeaderboardBinding binding;
        public ViewHolder(ItemLeaderboardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
