package com.example.empty_news.main;

import com.example.empty_news.newmess.Notification;
// 在 NotificationsAdapter.java 顶部添加
import com.example.empty_news.newmess.Notification;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.empty_news.R;

import java.util.List;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.ViewHolder> {

    // 改为使用 Notification 对象列表
    private List<Notification> notifications;

    public NotificationsAdapter(List<Notification> notifications) {
        this.notifications = notifications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.notification_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notification notification = notifications.get(position);
        // 绑定三个 TextView
        holder.textTitle.setText(notification.getTitle());
        holder.textContent.setText(notification.getContent());
        holder.textTimestamp.setText(notification.getTimestamp());
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textContent, textTimestamp;

        public ViewHolder(View itemView) {
            super(itemView);
            // 绑定正确的 ID
            textTitle = itemView.findViewById(R.id.text_title);
            textContent = itemView.findViewById(R.id.text_content);
            textTimestamp = itemView.findViewById(R.id.text_timestamp);
        }
    }
}