package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ApiPostAdapter extends RecyclerView.Adapter<ApiPostAdapter.ViewHolder> {

    private List<ApiPost> posts;

    public ApiPostAdapter(List<ApiPost> posts) {
        this.posts = posts;
    }

    public void updatePosts(List<ApiPost> newPosts) {
        this.posts = newPosts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_api_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ApiPost post = posts.get(position);
        holder.titleText.setText("#" + post.getId() + " " + post.getTitle());
        holder.bodyText.setText(post.getBody());
    }

    @Override
    public int getItemCount() {
        return posts != null ? posts.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, bodyText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.apiPostTitle);
            bodyText = itemView.findViewById(R.id.apiPostBody);
        }
    }
}
