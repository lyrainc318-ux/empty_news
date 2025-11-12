// 文件: NotificationReceiver.java
package com.example.empty_news.profile.settime;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;

public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // 创建点击通知后跳转到主Activity的Intent
        Intent activityIntent = new Intent(context, pay.class);
        activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                pay.NOTIFICATION_ID, // 使用与通知ID相同的requestCode
                activityIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, pay.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info) // 使用系统图标
                .setContentTitle("签到提醒")
                .setContentText("记得点击蓝色圆形签到哦！")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent) // 设置点击意图
                .setAutoCancel(true); // 点击后自动取消通知

        notificationManager.notify(pay.NOTIFICATION_ID, builder.build());
    }
}