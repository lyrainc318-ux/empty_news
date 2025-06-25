package com.example.empty_news.webkit;

public class AudioFile {
    private String title;
    private String artist;
    private String path;
    private long duration;

    // 构造方法、getter和setter
    public AudioFile(String title, String artist, String path, long duration) {
        this.title = title;
        this.artist = artist;
        this.path = path;
        this.duration = duration;
    }

    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getPath() { return path; }
    public long getDuration() { return duration; }
}