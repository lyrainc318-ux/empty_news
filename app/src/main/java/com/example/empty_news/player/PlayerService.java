package com.example.empty_news.player;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.session.MediaSession;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.support.v4.media.session.MediaSessionCompat;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media.app.NotificationCompat.MediaStyle;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import com.example.empty_news.R;

public class PlayerService extends Service implements AudioManager.OnAudioFocusChangeListener {
    // 通知相关常量
    private static final int NOTIFICATION_ID = 1001;
    private static final String CHANNEL_ID = "PlayerServiceChannel";
    private static final String ACTION_TOGGLE = "com.example.empty_news.ACTION_TOGGLE";

    // 播放器组件
    private ExoPlayer player;
    private MediaSession mediaSession;
    private Uri currentUri;

    // 音频焦点管理
    private AudioManager audioManager;
    private AudioFocusRequest audioFocusRequest;

    // 服务绑定
    private final IBinder binder = new LocalBinder();

    public class LocalBinder extends Binder {
        public PlayerService getService() {
            return PlayerService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        initializeMediaSession();
        createNotificationChannel();
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        startForeground(NOTIFICATION_ID, buildNotification("等待播放"));
    }

    // PlayerService.java 新增方法
    public Uri getCurrentUri() {
        return currentUri;
    }

    // 在PlayerService类中添加以下方法
    public void seekTo(long position) {
        if (player != null) {
            player.seekTo(position);
        }
    }

    private void initializeMediaSession() {
        mediaSession = new MediaSession(this, "PlayerService");
        mediaSession.setCallback(new MediaSession.Callback() {
            @Override
            public void onPlay() {
                if (player != null && !player.isPlaying()) {
                    player.play();
                    updateNotification("正在播放: " + getFileName(currentUri));
                }
            }

            @Override
            public void onPause() {
                if (player != null && player.isPlaying()) {
                    player.pause();
                    updateNotification("已暂停: " + getFileName(currentUri));
                }
            }

            @Override
            public void onStop() {
                stopSelf();
            }
        });
        mediaSession.setActive(true);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "音乐播放服务",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("后台音乐播放通知");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private Notification buildNotification(String text) {
        // 创建通知点击意图
        Intent appIntent = new Intent(this, mp.class);
        PendingIntent contentIntent = PendingIntent.getActivity(this, 0, appIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : 0);

        // 创建播放/暂停操作意图
        Intent toggleIntent = new Intent(this, PlayerService.class);
        toggleIntent.setAction(ACTION_TOGGLE);
        PendingIntent pendingToggle = PendingIntent.getService(this, 0, toggleIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : 0);

        // 构建通知
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("音乐播放器")
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_player)
                .setContentIntent(contentIntent)
                .addAction(new NotificationCompat.Action(
                        player != null && player.isPlaying() ? R.drawable.ic_player : R.drawable.ic_player,
                        player != null && player.isPlaying() ? "暂停" : "播放",
                        pendingToggle))
                .setStyle(new MediaStyle()
                        .setMediaSession(MediaSessionCompat.Token.fromToken(mediaSession.getSessionToken()))
                        .setShowActionsInCompactView(0))
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_TOGGLE.equals(intent.getAction())) {
            togglePlayPause();
        }
        return START_STICKY;
    }

    public void initializePlayer(Uri uri) {
        currentUri = uri;
        requestAudioFocus();

        // 初始化播放器
        if (player != null) {
            player.release();
        }

        player = new ExoPlayer.Builder(this).build();
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_ENDED) {
                    stopSelf();
                }
            }
        });

        MediaItem mediaItem = new MediaItem.Builder()
                .setUri(uri)
                .setMimeType(MimeTypes.AUDIO_MPEG)
                .build();

        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
        updateNotification("正在播放: " + getFileName(uri));
    }

    private void requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();

            audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attributes)
                    .setAcceptsDelayedFocusGain(true)
                    .setOnAudioFocusChangeListener(this)
                    .build();

            audioManager.requestAudioFocus(audioFocusRequest);
        } else {
            audioManager.requestAudioFocus(this,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN);
        }
    }

    @Override
    public void onAudioFocusChange(int focusChange) {
        if (player == null) return;

        switch (focusChange) {
            case AudioManager.AUDIOFOCUS_LOSS:
                player.pause();
                break;
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                player.pause();
                break;
            case AudioManager.AUDIOFOCUS_GAIN:
                if (!player.isPlaying()) player.play();
                break;
        }
    }

    public void togglePlayPause() {
        if (player != null) {
            if (player.isPlaying()) {
                player.pause();
                updateNotification("已暂停: " + getFileName(currentUri));
            } else {
                player.play();
                updateNotification("正在播放: " + getFileName(currentUri));
            }
            checkServiceStatus();
        }
    }

    private void checkServiceStatus() {
        if (player == null || !player.isPlaying()) {
            stopSelf();
        }
    }

    private void updateNotification(String text) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, buildNotification(text));
        }
    }

    private String getFileName(Uri uri) {
        if (uri == null) return "未知文件";
        String path = uri.getLastPathSegment();
        return path != null ? path.substring(path.lastIndexOf('/') + 1) : "未命名文件";
    }

    @Override
    public void onDestroy() {
        // 释放资源
        if (player != null) {
            player.release();
            player = null;
        }
        if (mediaSession != null) {
            mediaSession.release();
            mediaSession = null;
        }
        // 释放音频焦点
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (audioFocusRequest != null) {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
            }
        } else {
            audioManager.abandonAudioFocus(this);
        }
        // 移除通知
        stopForeground(true);
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    // 公共方法供Activity调用
    public ExoPlayer getPlayer() {
        return player;
    }

    public boolean isPlaying() {
        return player != null && player.isPlaying();
    }
}