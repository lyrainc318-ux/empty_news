package com.example.empty_news.player;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import com.example.empty_news.R;
import com.example.empty_news.boot.boot;

public class mp extends AppCompatActivity {
    // UI组件
    private SeekBar sbProgress;
    private ImageView ivCover;

    // 播放控制
    private Handler progressHandler = new Handler();
    private boolean shouldUpdateProgress = true;

    // 服务绑定
    private PlayerService playerService;
    private boolean isBound;
    private Uri currentUri;

    // 手势检测
    private GestureDetector gestureDetector;
    private boolean isSeeking = false;

    // 服务连接回调
    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            PlayerService.LocalBinder binder = (PlayerService.LocalBinder) service;
            playerService = binder.getService();
            isBound = true;
            initializePlayer();
            setupPlaybackStateListener();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            playerService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        if (checkInvalidLaunch()) {
            finish();
            return;
        }

        initializeComponents();
        bindPlayerService();
        setupGestureControl();
    }

    private boolean checkInvalidLaunch() {
        currentUri = getIntent().getData();

        // 无效启动条件检查
        if (currentUri == null && !getIntent().getBooleanExtra("INTERNAL_LAUNCH", false)) {
            Toast.makeText(this, "请从应用内选择音频文件", Toast.LENGTH_SHORT).show();
            redirectToMain();
            return true;
        }
        return false;
    }

    private void redirectToMain() {
        Intent mainIntent = new Intent(this, boot.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(mainIntent);
    }

    private void initializeComponents() {
        sbProgress = findViewById(R.id.sbProgress);
        ivCover = findViewById(R.id.ivCover);

        if (currentUri == null) {
            currentUri = getIntent().getData();
        }
    }

    private void bindPlayerService() {
        Intent serviceIntent = new Intent(this, PlayerService.class);
        startService(serviceIntent); // 确保服务启动
        bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE);
    }

    private void setupGestureControl() {
        gestureDetector = new GestureDetector(this, new GestureListener());
        ivCover.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return true;
        });
    }

    private void initializePlayer() {
        if (isBound && playerService != null && currentUri != null) {
            // 确保使用最新的URI初始化
            if (!currentUri.equals(playerService.getCurrentUri())) {
                playerService.initializePlayer(currentUri);
            }
            setupProgressUpdater();
            setupSeekBar();
            updatePlayPauseState();
        }
    }

    private void setupProgressUpdater() {
        progressHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isBound && playerService != null && shouldUpdateProgress) {
                    ExoPlayer player = playerService.getPlayer();
                    if (player != null && player.isPlaying()) {
                        sbProgress.setMax((int) player.getDuration());
                        sbProgress.setProgress((int) player.getCurrentPosition());
                    }
                    progressHandler.postDelayed(this, 1000);
                }
            }
        }, 500);
    }

    private void setupSeekBar() {
        sbProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && isBound) {
                    isSeeking = true;
                    playerService.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                shouldUpdateProgress = false;
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                shouldUpdateProgress = true;
                isSeeking = false;
                setupProgressUpdater();
            }
        });
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onDoubleTap(MotionEvent e) {
            if (isBound) {
                playerService.togglePlayPause();
                animateCover();
                updatePlayPauseState();
            }
            return true;
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2,
                                float distanceX, float distanceY) {
            if (isBound && playerService != null) {
                ExoPlayer player = playerService.getPlayer();
                if (player != null) {
                    float deltaX = e2.getX() - e1.getX();
                    long newPos = player.getCurrentPosition() + (long) (deltaX * 1000);
                    player.seekTo(Math.max(0, Math.min(newPos, player.getDuration())));
                }
            }
            return true;
        }
    }

    private void updatePlayPauseState() {
        if (playerService != null && playerService.isPlaying()) {
            ivCover.setImageResource(R.drawable.ic_player);
        } else {
            ivCover.setImageResource(R.drawable.ic_player);
        }
    }

    private void animateCover() {
        ivCover.animate()
                .scaleX(0.9f).scaleY(0.9f)
                .setDuration(100)
                .withEndAction(() ->
                        ivCover.animate().scaleX(1f).scaleY(1f).setDuration(100));
    }

    private void setupPlaybackStateListener() {
        if (isBound && playerService != null) {
            ExoPlayer player = playerService.getPlayer();
            if (player != null) {
                player.addListener(new Player.Listener() {
                    @Override
                    public void onPlaybackStateChanged(int state) {
                        runOnUiThread(() -> {
                            switch (state) {
                                case Player.STATE_ENDED:
                                    handlePlaybackEnd();
                                    break;
                                case Player.STATE_READY:
                                    sbProgress.setMax((int) player.getDuration());
                                    break;
                            }
                            updatePlayPauseState();
                        });
                    }
                });
            }
        }
    }

    private void handlePlaybackEnd() {
        if (isBound) {
            playerService.seekTo(0);
            sbProgress.setProgress(0);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        currentUri = intent.getData();
        if (isBound) {
            initializePlayer();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        shouldUpdateProgress = false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!shouldUpdateProgress) {
            shouldUpdateProgress = true;
            setupProgressUpdater();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 仅解绑服务，保持服务在后台运行
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
        progressHandler.removeCallbacksAndMessages(null);
    }

    public static void launchWithUri(Context context, Uri uri) {
        Intent intent = new Intent(context, mp.class)
                .setData(uri)
                .putExtra("INTERNAL_LAUNCH", true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}