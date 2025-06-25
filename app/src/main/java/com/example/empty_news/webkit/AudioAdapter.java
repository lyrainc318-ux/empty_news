package com.example.empty_news.webkit;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.empty_news.R;
import com.example.empty_news.webkit.AudioFile;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class AudioAdapter extends BaseAdapter {
    private final List<AudioFile> audioFiles;
    private final LayoutInflater inflater;

    public AudioAdapter(Context context, List<AudioFile> audioFiles) {
        this.audioFiles = audioFiles;
        this.inflater = LayoutInflater.from(context);
    }

    public void updateData(List<AudioFile> newData) {
        audioFiles.clear();
        audioFiles.addAll(newData);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return audioFiles.size(); }

    @Override
    public AudioFile getItem(int position) { return audioFiles.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_audio, parent, false);
            holder = new ViewHolder();
            holder.title = convertView.findViewById(R.id.title);
            holder.details = convertView.findViewById(R.id.details);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        AudioFile audio = getItem(position);
        holder.title.setText(audio.getTitle());
        holder.details.setText(formatDetails(audio));

        return convertView;
    }

    private String formatDetails(AudioFile audio) {
        return String.format("%s · %s",
                audio.getArtist(),
                formatDuration(audio.getDuration()));
    }

    private String formatDuration(long duration) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(duration);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(duration) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    static class ViewHolder {
        TextView title;
        TextView details;
    }
}