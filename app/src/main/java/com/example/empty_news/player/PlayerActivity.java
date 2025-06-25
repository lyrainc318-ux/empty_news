package com.example.empty_news.player;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.exoplayer.ExoPlayer;

import com.example.empty_news.R;

public class PlayerActivity extends AppCompatActivity {
    private ExoPlayer player;
    private SeekBar sbProgress;
    private final Handler progressHandler = new Handler();
    private boolean shouldResumePlayback = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        // 初始化视图
        ImageView ivCover = findViewById(R.id.ivCover);
        sbProgress = findViewById(R.id.sbProgress);

        // 设置双击手势监听
        GestureDetector gestureDetector = new GestureDetector(this, new GestureListener());
        ivCover.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return true; // 消耗触摸事件
        });

        // 初始化播放器
        initializePlayer();
        setupProgressUpdater();
        setupSeekBar();
    }

    private void initializePlayer() {
        try {
            Uri uri = getIntent().getData();
            if (uri == null) {
                showErrorAndClose("未提供音频文件");
                return;
            }

            player = new ExoPlayer.Builder(this).build();
            DataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this);
            MediaItem mediaItem = MediaItem.fromUri(uri);
            player.setMediaItem(mediaItem);

            player.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int state) {
                    runOnUiThread(() -> {
                        switch (state) {
                            case Player.STATE_ENDED:
                                resetPlayback();
                                break;
                            case Player.STATE_READY:
                                sbProgress.setMax((int) player.getDuration());
                                break;
                        }
                    });
                }
            });

            player.prepare();
            player.play();

        } catch (Exception e) {
            showErrorAndClose("播放器初始化失败: " + e.getMessage());
        }
    }

    private void setupProgressUpdater() {
        final Runnable updater = new Runnable() {
            @Override
            public void run() {
                if (player != null && !isFinishing()) {
                    sbProgress.setProgress((int) player.getCurrentPosition());
                    progressHandler.postDelayed(this, 1000);
                }
            }
        };
        progressHandler.post(updater);
    }

    private void setupSeekBar() {
        sbProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    player.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                progressHandler.removeCallbacksAndMessages(null);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                setupProgressUpdater();
            }
        });
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onDoubleTap(MotionEvent e) {
            togglePlayPause();
            animateCover();
            return true;
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2,
                                float distanceX, float distanceY) {
            if (player != null) {
                float deltaX = e2.getX() - e1.getX();
                long newPosition = player.getCurrentPosition() + (long) (deltaX * 1000);
                newPosition = Math.max(0, Math.min(newPosition, player.getDuration()));
                player.seekTo(newPosition);
            }
            return true;
        }
    }

    private void togglePlayPause() {
        if (player != null) {
            if (player.isPlaying()) {
                player.pause();
            } else {
                player.play();
            }
        }
    }

    private void animateCover() {
        ImageView iv = findViewById(R.id.ivCover);
        iv.animate()
                .scaleX(0.9f).scaleY(0.9f)
                .setDuration(100)
                .withEndAction(() ->
                        iv.animate().scaleX(1f).scaleY(1f).setDuration(100)
                );
    }

    private void resetPlayback() {
        if (player != null) {
            player.seekTo(0);
            player.pause();
        }
        sbProgress.setProgress(0);
    }

    private void showErrorAndClose(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        shouldResumePlayback = (player != null && player.isPlaying());
        if (player != null) player.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shouldResumePlayback && player != null) {
            player.play();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        progressHandler.removeCallbacksAndMessages(null);
        if (player != null) {
            player.release();
            player = null;
        }
    }
}