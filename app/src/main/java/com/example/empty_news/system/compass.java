package com.example.empty_news.system;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;

public class compass extends Activity {

    private SensorManager sensorManager;
    private Sensor magneticSensor;
    private float currentAzimuth = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        setContentView(new CompassView(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(sensorEventListener, magneticSensor, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(sensorEventListener);
    }

    private SensorEventListener sensorEventListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
                float azimuth = event.values[0];
                currentAzimuth = azimuth;
                ((CompassView) getWindow().getDecorView().findViewById(android.R.id.content).getRootView()).invalidate();
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    };

    private class CompassView extends View {
        private Paint paint;
        private Path needlePath;

        public CompassView(Context context) {
            super(context);
            init();
        }

        private void init() {
            paint = new Paint();
            paint.setAntiAlias(true);
            needlePath = new Path();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;
            int radius = Math.min(width, height) / 3;

            canvas.drawColor(Color.WHITE);

            paint.setColor(Color.BLACK);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5f);
            canvas.drawCircle(centerX, centerY, radius, paint);

            paint.setTextSize(40f);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setStyle(Paint.Style.FILL);

            for (int i = 0; i < 360; i += 15) {
                float angle = (float) Math.toRadians(i);
                float startX = (float) (centerX + (radius - 20) * Math.sin(angle));
                float startY = (float) (centerY - (radius - 20) * Math.cos(angle));
                float endX = (float) (centerX + radius * Math.sin(angle));
                float endY = (float) (centerY - radius * Math.cos(angle));

                canvas.drawLine(startX, startY, endX, endY, paint);

                if (i % 90 == 0) {
                    String direction = "";
                    switch (i) {
                        case 0: direction = "N"; break;
                        case 90: direction = "E"; break;
                        case 180: direction = "S"; break;
                        case 270: direction = "W"; break;
                    }
                    float textX = (float) (centerX + (radius - 50) * Math.sin(angle));
                    float textY = (float) (centerY - (radius - 50) * Math.cos(angle));
                    canvas.drawText(direction, textX, textY, paint);
                } else if (i % 45 == 0) {
                    String direction = "";
                    switch (i) {
                        case 45: direction = "NE"; break;
                        case 135: direction = "SE"; break;
                        case 225: direction = "SW"; break;
                        case 315: direction = "NW"; break;
                    }
                    float textX = (float) (centerX + (radius - 50) * Math.sin(angle));
                    float textY = (float) (centerY - (radius - 50) * Math.cos(angle));
                    canvas.drawText(direction, textX, textY, paint);
                }
            }

            paint.setColor(Color.RED);
            needlePath.reset();
            float needleAngle = (float) Math.toRadians(currentAzimuth);
            float needleEndX = (float) (centerX + (radius - 30) * Math.sin(needleAngle));
            float needleEndY = (float) (centerY - (radius - 30) * Math.cos(needleAngle));
            float needleBaseX = (float) (centerX + 30 * Math.sin(needleAngle + Math.PI));
            float needleBaseY = (float) (centerY - 30 * Math.cos(needleAngle + Math.PI));

            needlePath.moveTo(needleBaseX, needleBaseY);
            needlePath.lineTo(needleEndX, needleEndY);
            needlePath.lineTo(needleBaseX - 10 * (float)Math.cos(needleAngle), needleBaseY - 10 * (float)Math.sin(needleAngle));
            needlePath.close();
            canvas.drawPath(needlePath, paint);

            paint.setColor(Color.GRAY);
            canvas.drawCircle(centerX, centerY, 15, paint);
        }
    }
}