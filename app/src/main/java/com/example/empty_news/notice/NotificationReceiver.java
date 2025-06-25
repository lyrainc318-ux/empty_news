// NotificationReceiver.java
package com.example.empty_news.notice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class NotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // 发送每日通知
        NotificationUtils.sendDailyNotification(context);

        // 重新设置下一次提醒
        DailyNotificationScheduler.scheduleDailyNotification(context);
    }
}