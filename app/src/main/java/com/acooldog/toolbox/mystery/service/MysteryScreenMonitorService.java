package com.acooldog.toolbox.mystery.service;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;

import androidx.core.app.NotificationCompat;

import com.acooldog.toolbox.R;
import com.acooldog.toolbox.mystery.domain.OcrTextElement;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MysteryScreenMonitorService extends Service {
    public static final String EXTRA_RESULT_CODE = "mystery.result_code";
    public static final String EXTRA_RESULT_DATA = "mystery.result_data";
    public static final String EXTRA_SESSION_ID = "mystery.session_id";
    private static final String TAG = "MysteryScreenMonitor";
    private static final String CHANNEL_ID = "mystery_screen_monitor";
    private static final int NOTE_ID = 2207;
    private static final long SAMPLE_INTERVAL_MS = 2_500L;
    private final MysteryMonitorBridge bridge = MysteryMonitorBridge.getInstance();
    private final MysteryFrameDiffFilter diffFilter = new MysteryFrameDiffFilter();
    private final AtomicBoolean ocrInFlight = new AtomicBoolean();
    private final AtomicBoolean stopping = new AtomicBoolean();
    private HandlerThread workerThread;
    private Handler worker;
    private long sessionId;
    private boolean started;
    // 以下采集资源只由 worker 线程创建和释放。
    private TextRecognizer recognizer;
    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private int captureWidth;
    private int captureHeight;
    private int densityDpi;
    private int[] latestPixels;
    private int latestWidth;
    private int latestHeight;
    private volatile int captureGeneration;
    private volatile List<OcrTextElement> cachedElements;

    private final MediaProjection.Callback projectionCallback = new MediaProjection.Callback() {
        @Override
        public void onStop() {
            requestStop(false);
        }

        @Override
        public void onCapturedContentResize(int width, int height) {
            if (stopping.get() || virtualDisplay == null || width <= 0 || height <= 0) {
                return;
            }
            try {
                resizeCapture(width, height);
            } catch (RuntimeException exception) {
                fail(exception);
            }
        }
    };

    private final Runnable sampleFrame = new Runnable() {
        @Override
        public void run() {
            if (stopping.get() || !bridge.isCurrentSession(sessionId)) {
                return;
            }
            try {
                if (!ocrInFlight.get()) {
                    captureLatestFrame();
                }
            } catch (RuntimeException exception) {
                fail(exception);
            }
            if (!stopping.get()) {
                worker.postDelayed(this, SAMPLE_INTERVAL_MS);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        workerThread = new HandlerThread("mystery-screen-monitor");
        workerThread.start();
        worker = new Handler(workerThread.getLooper());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            startMonitoringForeground();
            if (started) {
                long incomingSession = intent == null ? 0 : intent.getLongExtra(EXTRA_SESSION_ID, 0);
                if (incomingSession != sessionId) {
                    bridge.endSession(incomingSession, true);
                    requestStop(false);
                }
                return START_NOT_STICKY;
            }
            started = true;
            sessionId = intent == null ? 0 : intent.getLongExtra(EXTRA_SESSION_ID, 0);
            if (intent == null || !bridge.isCurrentSession(sessionId)) {
                requestStop(false);
                return START_NOT_STICKY;
            }
            int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED);
            Intent data = Build.VERSION.SDK_INT >= 33
                    ? intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent.class)
                    : intent.getParcelableExtra(EXTRA_RESULT_DATA);
            if (resultCode != Activity.RESULT_OK || data == null) {
                requestStop(true);
                return START_NOT_STICKY;
            }
            worker.post(() -> initializeProjection(resultCode, data));
        } catch (RuntimeException exception) {
            // startForeground 也可能因授权已撤销而失败。
            if (intent != null) {
                sessionId = intent.getLongExtra(EXTRA_SESSION_ID, 0);
            }
            fail(exception);
        }
        return START_NOT_STICKY;
    }

    private void startMonitoringForeground() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                getString(R.string.route_mystery_notification_channel), NotificationManager.IMPORTANCE_LOW));
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getString(R.string.route_mystery_notification_title))
                .setContentText(getString(R.string.route_mystery_notification_text))
                .setOngoing(true)
                .setSilent(true)
                .build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTE_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(NOTE_ID, notification);
        }
    }

    private void initializeProjection(int resultCode, Intent data) {
        if (stopping.get() || !bridge.isCurrentSession(sessionId)) {
            return;
        }
        try {
            MediaProjectionManager manager = getSystemService(MediaProjectionManager.class);
            projection = manager.getMediaProjection(resultCode, data);
            if (projection == null) {
                requestStop(true);
                return;
            }
            projection.registerCallback(projectionCallback, worker);
            recognizer = TextRecognition.getClient(new ChineseTextRecognizerOptions.Builder().build());
            WindowManager windowManager = getSystemService(WindowManager.class);
            densityDpi = getResources().getDisplayMetrics().densityDpi;
            int width;
            int height;
            if (Build.VERSION.SDK_INT >= 30) {
                Rect bounds = windowManager.getMaximumWindowMetrics().getBounds();
                width = bounds.width();
                height = bounds.height();
            } else {
                DisplayMetrics metrics = new DisplayMetrics();
                windowManager.getDefaultDisplay().getRealMetrics(metrics);
                width = metrics.widthPixels;
                height = metrics.heightPixels;
            }
            setCaptureSize(width, height);
            imageReader = ImageReader.newInstance(captureWidth, captureHeight, PixelFormat.RGBA_8888, 2);
            virtualDisplay = projection.createVirtualDisplay("mystery-checkpoint-capture",
                    captureWidth, captureHeight, densityDpi, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    imageReader.getSurface(), null, worker);
            worker.post(sampleFrame);
        } catch (RuntimeException exception) {
            fail(exception);
        }
    }

    private void setCaptureSize(int width, int height) {
        double scale = Math.min(1d, 720d / width);
        captureWidth = Math.max(1, (int) Math.round(width * scale));
        captureHeight = Math.max(1, (int) Math.round(height * scale));
    }

    private void resizeCapture(int width, int height) {
        int oldWidth = captureWidth;
        int oldHeight = captureHeight;
        setCaptureSize(width, height);
        if (oldWidth == captureWidth && oldHeight == captureHeight) {
            return;
        }
        ImageReader replacement = ImageReader.newInstance(captureWidth, captureHeight, PixelFormat.RGBA_8888, 2);
        try {
            virtualDisplay.resize(captureWidth, captureHeight, densityDpi);
            virtualDisplay.setSurface(replacement.getSurface());
        } catch (RuntimeException exception) {
            replacement.close();
            throw exception;
        }
        imageReader.close();
        imageReader = replacement;
        diffFilter.reset();
        captureGeneration++;
        latestPixels = null;
        cachedElements = null;
    }

    private void captureLatestFrame() {
        try (Image image = imageReader.acquireLatestImage()) {
            if (image != null) {
                latestWidth = image.getWidth();
                int top = (int) (image.getHeight() * 0.70f);
                latestHeight = Math.max(1, (int) (image.getHeight() * 0.93f) - top);
                Image.Plane plane = image.getPlanes()[0];
                ByteBuffer buffer = plane.getBuffer();
                int rowStride = plane.getRowStride();
                int pixelStride = plane.getPixelStride();
                latestPixels = new int[latestWidth * latestHeight];
                for (int y = 0; y < latestHeight; y++) {
                    int rowOffset = (top + y) * rowStride;
                    for (int x = 0; x < latestWidth; x++) {
                        int offset = rowOffset + x * pixelStride;
                        int red = buffer.get(offset) & 255;
                        int green = buffer.get(offset + 1) & 255;
                        int blue = buffer.get(offset + 2) & 255;
                        latestPixels[y * latestWidth + x] = 0xff000000 | (red << 16) | (green << 8) | blue;
                    }
                }
            }
        }
        if (latestPixels == null) {
            return;
        }
        // Image 已归还队列，OCR 的整个异步周期只持有裁剪后的小图。
        // 静止画面可能没有新的缓冲，保留最后一次裁剪像素以执行强制刷新。
        MysteryFrameDiffFilter.Decision decision = diffFilter.evaluate(
                latestPixels, latestWidth, latestHeight, SystemClock.elapsedRealtime());
        if (decision == MysteryFrameDiffFilter.Decision.DARK) {
            cachedElements = null;
            bridge.publishElements(sessionId, Collections.emptyList());
            return;
        }
        if (decision == MysteryFrameDiffFilter.Decision.UNCHANGED) {
            List<OcrTextElement> cached = cachedElements;
            if (cached != null) {
                // 独立采样已确认画面稳定，复用识别结果供领域状态机积累确认帧。
                bridge.publishElements(sessionId, cached);
            }
            return;
        }
        Bitmap bitmap = Bitmap.createBitmap(latestPixels, latestWidth, latestHeight, Bitmap.Config.ARGB_8888);
        if (!ocrInFlight.compareAndSet(false, true)) {
            bitmap.recycle();
            return;
        }
        int generation = captureGeneration;
        try {
            recognizer.process(InputImage.fromBitmap(bitmap, 0)).addOnCompleteListener(command -> {
                if (!worker.post(command)) {
                    // 线程退出后的完成通知仅负责释放 Bitmap。
                    command.run();
                }
            }, task -> {
                try {
                    if (stopping.get() || generation != captureGeneration || !bridge.isCurrentSession(sessionId)) {
                        return;
                    }
                    if (!task.isSuccessful()) {
                        fail(task.getException());
                        return;
                    }
                    List<OcrTextElement> elements = new ArrayList<>();
                    for (Text.TextBlock block : task.getResult().getTextBlocks()) {
                        for (Text.Line line : block.getLines()) {
                            Rect bounds = line.getBoundingBox();
                            if (bounds != null) {
                                elements.add(new OcrTextElement(line.getText(), bounds.left, bounds.top,
                                        bounds.right, bounds.bottom));
                            }
                        }
                    }
                    cachedElements = elements;
                    bridge.publishElements(sessionId, elements);
                } finally {
                    bitmap.recycle();
                    ocrInFlight.set(false);
                }
            });
        } catch (RuntimeException exception) {
            bitmap.recycle();
            ocrInFlight.set(false);
            throw exception;
        }
    }

    private void fail(Exception exception) {
        Log.w(TAG, "Screen recognition session stopped", exception);
        requestStop(true);
    }

    private void requestStop(boolean failed) {
        if (stopping.compareAndSet(false, true)) {
            bridge.endSession(sessionId, failed);
            stopSelf();
        }
    }

    @Override
    public void onDestroy() {
        stopping.set(true);
        bridge.endSession(sessionId, false);
        worker.removeCallbacks(sampleFrame);
        stopForeground(STOP_FOREGROUND_REMOVE);
        worker.post(() -> {
            try {
                releaseResources();
            } finally {
                workerThread.quitSafely();
            }
        });
        super.onDestroy();
    }

    private void releaseResources() {
        try {
            if (recognizer != null) {
                recognizer.close();
                recognizer = null;
            }
        } finally {
            try {
                if (virtualDisplay != null) {
                    virtualDisplay.release();
                    virtualDisplay = null;
                }
            } finally {
                try {
                    if (imageReader != null) {
                        imageReader.close();
                        imageReader = null;
                    }
                } finally {
                    if (projection != null) {
                        projection.unregisterCallback(projectionCallback);
                        projection.stop();
                        projection = null;
                    }
                    cachedElements = null;
                    latestPixels = null;
                }
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
