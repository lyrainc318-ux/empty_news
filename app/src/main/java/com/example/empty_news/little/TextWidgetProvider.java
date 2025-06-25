package com.example.empty_news.little;

import static android.content.Context.MODE_PRIVATE;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import com.example.empty_news.R;

public class TextWidgetProvider extends AppWidgetProvider {

    static void updateAppWidget(Context context, AppWidgetManager appWidgetManager,
                                int appWidgetId) {

        SharedPreferences prefs = context.getSharedPreferences("widget_prefs", MODE_PRIVATE);
        String title = prefs.getString("text_title", "默认标题");
        String content = prefs.getString("text_content", "默认内容");

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_text);
        views.setTextViewText(R.id.widget_title, title);
        views.setTextViewText(R.id.widget_content, content);

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }
}