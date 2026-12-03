package com.diablombot;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class CaptureService extends Service {
    private static final String CHANNEL = "diablo_macro_capture";
    private int captureDensityDpi;
    private int captureHeight;
    private int captureWidth;
    private VirtualDisplay display;
    private DisplayManager.DisplayListener displayListener;
    private DisplayManager displayManager;
    private Handler handler;
    private Bitmap mineTemplate;
    private Bitmap navigateTemplate;
    private SharedPreferences prefs;
    private MediaProjection projection;
    private ImageReader reader;
    private Bitmap targetTemplate;
    private HandlerThread thread;
    private long lastScan = 0;
    private long lastReturnScan = 0;
    private long lastMiningImageScanAt = 0;
    private String targetTemplateUri = "";
    private String navigateTemplateUri = "";
    private String mineTemplateUri = "";
    private final Map<String, Bitmap> miningTemplates = new HashMap();
    private float lastNavigateFactor = -1.0f;
    private long lastNavigateGlobalSearchAt = 0;
    private int monsterPositiveScans = 0;
    private int monsterNegativeScans = 0;

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.prefs = getSharedPreferences("macro", 0);
        createChannel();
        startForeground(5142, notification());
        this.thread = new HandlerThread("macro-screen-reader");
        this.thread.start();
        this.handler = new Handler(this.thread.getLooper());
        this.displayManager = (DisplayManager) getSystemService("display");
        this.displayListener = new DisplayManager.DisplayListener() { // from class: com.diablombot.CaptureService.1
            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayAdded(int i) {
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayChanged(int i) {
                if (i == 0) {
                    CaptureService.this.resizeCaptureDisplay();
                }
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayRemoved(int i) {
            }
        };
        this.displayManager.registerDisplayListener(this.displayListener, this.handler);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent == null) {
            return 2;
        }
        try {
            this.projection = ((MediaProjectionManager) getSystemService("media_projection")).getMediaProjection(intent.getIntExtra("result", 0), (Intent) intent.getParcelableExtra("data"));
            if (this.projection == null) {
                stopSelf();
                return 2;
            }
            DisplayMetrics displayMetricsRealDisplayMetrics = realDisplayMetrics();
            int i3 = displayMetricsRealDisplayMetrics.widthPixels;
            int i4 = displayMetricsRealDisplayMetrics.heightPixels;
            this.captureWidth = i3;
            this.captureHeight = i4;
            this.captureDensityDpi = displayMetricsRealDisplayMetrics.densityDpi;
            this.reader = ImageReader.newInstance(i3, i4, 1, 3);
            this.reader.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() { // from class: com.diablombot.CaptureService$$ExternalSyntheticLambda1
                @Override // android.media.ImageReader.OnImageAvailableListener
                public final void onImageAvailable(ImageReader imageReader) throws Throwable {
                    this.f$0.m0lambda$onStartCommand$0$comdiablombotCaptureService(imageReader);
                }
            }, this.handler);
            this.display = this.projection.createVirtualDisplay("DiabloMBotCapture", i3, i4, this.captureDensityDpi, 16, this.reader.getSurface(), null, this.handler);
            this.projection.registerCallback(new MediaProjection.Callback() { // from class: com.diablombot.CaptureService.2
                @Override // android.media.projection.MediaProjection.Callback
                public void onStop() {
                    CaptureService.this.stopSelf();
                }
            }, this.handler);
            return 2;
        } catch (Exception e) {
            stopSelf();
            return 2;
        }
    }

    private DisplayMetrics realDisplayMetrics() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) getSystemService("window")).getDefaultDisplay().getRealMetrics(displayMetrics);
        return displayMetrics;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resizeCaptureDisplay() {
        if (this.display == null || this.reader == null) {
            return;
        }
        DisplayMetrics displayMetricsRealDisplayMetrics = realDisplayMetrics();
        int i = displayMetricsRealDisplayMetrics.widthPixels;
        int i2 = displayMetricsRealDisplayMetrics.heightPixels;
        int i3 = displayMetricsRealDisplayMetrics.densityDpi;
        if (this.captureWidth == i && this.captureHeight == i2 && this.captureDensityDpi == i3) {
            return;
        }
        ImageReader imageReader = this.reader;
        ImageReader imageReaderNewInstance = ImageReader.newInstance(i, i2, 1, 3);
        imageReaderNewInstance.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() { // from class: com.diablombot.CaptureService$$ExternalSyntheticLambda0
            @Override // android.media.ImageReader.OnImageAvailableListener
            public final void onImageAvailable(ImageReader imageReader2) throws Throwable {
                this.f$0.m1lambda$resizeCaptureDisplay$1$comdiablombotCaptureService(imageReader2);
            }
        }, this.handler);
        try {
            this.display.resize(i, i2, i3);
            this.display.setSurface(imageReaderNewInstance.getSurface());
            this.reader = imageReaderNewInstance;
            this.captureWidth = i;
            this.captureHeight = i2;
            this.captureDensityDpi = i3;
            imageReader.setOnImageAvailableListener(null, null);
            imageReader.close();
            this.lastScan = 0L;
            this.lastReturnScan = 0L;
        } catch (Exception e) {
            imageReaderNewInstance.close();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:267:0x0689  */
    /* JADX WARN: Removed duplicated region for block: B:305:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r15v1 */
    /* JADX WARN: Type inference failed for: r15v2, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r15v22 */
    /* JADX WARN: Type inference failed for: r1v18, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r1v20, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r1v34, types: [android.content.SharedPreferences$Editor] */
    /* JADX WARN: Type inference failed for: r22v0 */
    /* JADX WARN: Type inference failed for: r22v1 */
    /* JADX WARN: Type inference failed for: r22v3 */
    /* JADX WARN: Type inference failed for: r23v0 */
    /* JADX WARN: Type inference failed for: r23v1 */
    /* JADX WARN: Type inference failed for: r23v3 */
    /* JADX WARN: Type inference failed for: r54v0, types: [com.diablombot.CaptureService] */
    /* JADX WARN: Type inference failed for: r5v21 */
    /* JADX WARN: Type inference failed for: r5v22 */
    /* JADX WARN: Type inference failed for: r5v47 */
    /* JADX INFO: renamed from: scan, reason: merged with bridge method [inline-methods] and merged with bridge method [inline-methods] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void m1lambda$resizeCaptureDisplay$1$comdiablombotCaptureService(ImageReader imageReader) throws Throwable {
        Image imageAcquireLatestImage;
        Throwable th;
        int i;
        int i2;
        String str;
        ?? r15;
        int i3;
        int i4;
        long j;
        float f;
        float fPct;
        int i5;
        boolean z;
        int i6;
        int i7;
        int i8;
        String str2 = "playerAt";
        Image image = null;
        try {
            imageAcquireLatestImage = imageReader.acquireLatestImage();
        } catch (Exception e) {
        } catch (Throwable th2) {
            th = th2;
            imageAcquireLatestImage = null;
        }
        if (imageAcquireLatestImage == null) {
            if (imageAcquireLatestImage != null) {
                imageAcquireLatestImage.close();
                return;
            }
            return;
        }
        try {
            try {
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (jCurrentTimeMillis - this.lastScan < 100) {
                    if (imageAcquireLatestImage != null) {
                        imageAcquireLatestImage.close();
                        return;
                    }
                    return;
                }
                this.lastScan = jCurrentTimeMillis;
                if (!this.prefs.getBoolean("running", false)) {
                    try {
                        if (!this.prefs.getBoolean("mapTracking", false)) {
                            stopSelf();
                            if (imageAcquireLatestImage != null) {
                                imageAcquireLatestImage.close();
                                return;
                            }
                            return;
                        }
                    } catch (Throwable th3) {
                        th = th3;
                    }
                }
                Image.Plane plane = imageAcquireLatestImage.getPlanes()[0];
                ByteBuffer buffer = plane.getBuffer();
                int rowStride = plane.getRowStride();
                int pixelStride = plane.getPixelStride();
                int width = imageAcquireLatestImage.getWidth();
                int height = imageAcquireLatestImage.getHeight();
                if (jCurrentTimeMillis - this.lastReturnScan >= 100) {
                    this.lastReturnScan = jCurrentTimeMillis;
                    i = height;
                    i2 = width;
                    str = "running";
                    r15 = 0;
                    scanReturnReference(buffer, rowStride, pixelStride, width, height, jCurrentTimeMillis);
                } else {
                    i = height;
                    i2 = width;
                    str = "running";
                    r15 = 0;
                }
                ?? r22 = (!this.prefs.getBoolean("sampleHealth", r15) || jCurrentTimeMillis < this.prefs.getLong("sampleHealthAt", 0L)) ? r15 : 1;
                ?? r23 = (!this.prefs.getBoolean("sampleMarker", r15) || jCurrentTimeMillis < this.prefs.getLong("sampleMarkerAt", 0L)) ? r15 : 1;
                if (r22 == 0 && r23 == 0) {
                    i4 = i;
                    j = jCurrentTimeMillis;
                    i3 = i2;
                } else {
                    String str3 = r22 != 0 ? "health" : "marker";
                    String str4 = str3 + "x";
                    if (r22 != 0) {
                    }
                    int i9 = i2;
                    int i10 = i;
                    i3 = i9;
                    i4 = i10;
                    j = jCurrentTimeMillis;
                    int[] iArr = read(buffer, rowStride, pixelStride, i3, i4, (int) ((pct(str4, 50.0f) * i9) / 100.0f), (int) ((pct(str3 + "y", r22 != 0 ? 8.0f : 50.0f) * i10) / 100.0f));
                    if (iArr != null) {
                        ?? PutString = this.prefs.edit().putString((r22 != 0 ? "health" : "marker") + "R", String.valueOf(iArr[r15])).putString((r22 != 0 ? "health" : "marker") + "G", String.valueOf(iArr[1])).putString((r22 != 0 ? "health" : "marker") + "B", String.valueOf(iArr[2]));
                        if (r22 != 0) {
                            PutString.putBoolean("sampleHealth", r15).putBoolean("healthColorSampled", true);
                        }
                        if (r23 != 0) {
                            PutString.putBoolean("sampleMarker", r15).putBoolean("markerSampled", true);
                        }
                        PutString.apply();
                    }
                }
                int i11 = i3;
                float f2 = i11;
                float fMiniPct = (miniPct("miniX", 76.0f) * f2) / 100.0f;
                int i12 = i4;
                float f3 = i12;
                float fMiniPct2 = (miniPct("miniY", 0.0f) * f3) / 100.0f;
                float fMiniPct3 = (miniPct("miniW", 15.3f) * f2) / 100.0f;
                float fMiniPct4 = (miniPct("miniH", 21.0f) * f3) / 100.0f;
                int iPct = (int) pct("markerR", 40.0f);
                int iPct2 = (int) pct("markerG", 210.0f);
                int iPct3 = (int) pct("markerB", 255.0f);
                int iPct4 = (int) pct("markerTol", 55.0f);
                int iClamp = clamp((int) fMiniPct, r15, i11 - 1);
                int iClamp2 = clamp((int) fMiniPct2, r15, i12 - 1);
                int iClamp3 = clamp((int) (fMiniPct + fMiniPct3), 1, i11);
                int iClamp4 = clamp((int) (fMiniPct2 + fMiniPct4), 1, i12);
                long j2 = this.prefs.getLong("playerAt", 0L);
                ?? r5 = (j2 <= 0 || j - j2 >= 5000) ? r15 : 1;
                String str5 = "playerX";
                if (r5 != 0) {
                    fPct = iClamp + (this.prefs.getFloat("playerX", 0.5f) * (iClamp3 - iClamp));
                    f = 50.0f;
                } else {
                    f = 50.0f;
                    fPct = (pct("markerx", 50.0f) * f2) / 100.0f;
                }
                String str6 = "playerY";
                float f4 = r5 != 0 ? iClamp2 + (this.prefs.getFloat("playerY", 0.5f) * (iClamp4 - iClamp2)) : (pct("markery", f) * f3) / 100.0f;
                int i13 = iClamp3 - 1;
                float fMax = Math.max(iClamp, Math.min(i13, fPct));
                int i14 = iClamp4 - 1;
                float fMax2 = Math.max(iClamp2, Math.min(i14, f4));
                double d = Double.MAX_VALUE;
                int i15 = -1;
                int i16 = -1;
                int i17 = iClamp2;
                while (i17 < iClamp4) {
                    int i18 = i15;
                    int i19 = i16;
                    double d2 = d;
                    int i20 = iClamp;
                    while (i20 < iClamp3) {
                        int i21 = iClamp3;
                        int i22 = i17;
                        int i23 = iClamp4;
                        int i24 = i20;
                        String str7 = str2;
                        int i25 = i14;
                        int i26 = iClamp2;
                        int i27 = i13;
                        int i28 = iClamp;
                        int i29 = iPct2;
                        int i30 = i11;
                        String str8 = str6;
                        long j3 = j;
                        String str9 = str5;
                        try {
                            if (matches(buffer, rowStride, pixelStride, i11, i12, i24, i22, iPct, i29, iPct3, iPct4)) {
                                i8 = i24;
                                double d3 = i8 - fMax;
                                i7 = i22;
                                double d4 = i7 - fMax2;
                                double d5 = (d3 * d3) + (d4 * d4);
                                if (d5 < d2) {
                                    d2 = d5;
                                    i19 = i7;
                                    i18 = i8;
                                }
                            } else {
                                i7 = i22;
                                i8 = i24;
                            }
                            i20 = i8 + 1;
                            i17 = i7;
                            iClamp2 = i26;
                            i14 = i25;
                            iClamp = i28;
                            i13 = i27;
                            iPct2 = i29;
                            iClamp3 = i21;
                            iClamp4 = i23;
                            str2 = str7;
                            i11 = i30;
                            j = j3;
                            str6 = str8;
                            str5 = str9;
                        } catch (Exception e2) {
                            image = imageAcquireLatestImage;
                            if (image == null) {
                            }
                        } catch (Throwable th4) {
                            th = th4;
                        }
                    }
                    i17++;
                    iClamp2 = iClamp2;
                    i13 = i13;
                    d = d2;
                    i15 = i18;
                    i16 = i19;
                    str2 = str2;
                    j = j;
                }
                int i31 = iClamp3;
                int i32 = iClamp4;
                int i33 = iClamp2;
                int i34 = iPct2;
                int i35 = i11;
                String str10 = str6;
                String str11 = str5;
                String str12 = str2;
                int i36 = i13;
                long j4 = j;
                int i37 = i14;
                int i38 = iClamp;
                if (i15 >= 0) {
                    int iMax = Math.max(i33, i16 - 8);
                    long j5 = 0;
                    long j6 = 0;
                    long j7 = 0;
                    while (iMax <= Math.min(i37, i16 + 8)) {
                        long j8 = j5;
                        long j9 = j6;
                        int iMax2 = Math.max(i38, i15 - 8);
                        long j10 = j7;
                        while (true) {
                            i6 = i36;
                            if (iMax2 <= Math.min(i6, i15 + 8)) {
                                int i39 = i33;
                                int i40 = iMax2;
                                int i41 = i37;
                                int i42 = iMax;
                                if (matches(buffer, rowStride, pixelStride, i35, i12, iMax2, iMax, iPct, i34, iPct3, iPct4)) {
                                    j8 += (long) i40;
                                    j9 += (long) i42;
                                    j10++;
                                }
                                iMax2 = i40 + 1;
                                iMax = i42;
                                i33 = i39;
                                i37 = i41;
                                i36 = i6;
                            }
                        }
                        iMax++;
                        j5 = j8;
                        i37 = i37;
                        j6 = j9;
                        j7 = j10;
                        i36 = i6;
                    }
                    i5 = i33;
                    if (j7 > 0) {
                        i15 = (int) (j5 / j7);
                        i16 = (int) (j6 / j7);
                    }
                } else {
                    i5 = i33;
                }
                int i43 = i5;
                try {
                    try {
                        SharedPreferences.Editor editorEdit = this.prefs.edit();
                        if (i15 < 0 || fMiniPct3 <= 0.0f || fMiniPct4 <= 0.0f) {
                            editorEdit.putBoolean("playerValid", j2 > 0 && j4 - j2 < 1800);
                        } else {
                            float f5 = (i15 - i38) / (i31 - i38);
                            float f6 = (i16 - i43) / (i32 - i43);
                            editorEdit.putBoolean("playerValid", true).putFloat(str11, f5).putFloat(str10, f6).putLong(str12, j4);
                            if (!this.prefs.getBoolean("macroOriginReady", false)) {
                                editorEdit.putFloat("macroOriginX", f5).putFloat("macroOriginY", f6).putBoolean("macroOriginReady", true);
                            }
                            String str13 = str;
                            if (!this.prefs.getBoolean(str13, false) || this.prefs.getBoolean("randomMode", false)) {
                                j4 = j4;
                            } else {
                                String str14 = String.format(Locale.US, "%.4f,%.4f", Float.valueOf(f5), Float.valueOf(f6));
                                String string = this.prefs.getString("waypointTrail", "");
                                String[] strArrSplit = string.isEmpty() ? new String[0] : string.split(";");
                                boolean z2 = strArrSplit.length == 0;
                                if (z2) {
                                    j4 = j4;
                                } else {
                                    String[] strArrSplit2 = strArrSplit[strArrSplit.length - 1].split(",");
                                    try {
                                        j4 = j4;
                                        try {
                                            z2 = Math.hypot((double) (f5 - Float.parseFloat(strArrSplit2[0])), (double) (f6 - Float.parseFloat(strArrSplit2[1]))) >= 0.0035d;
                                        } catch (Exception e3) {
                                            z2 = true;
                                        }
                                    } catch (Exception e4) {
                                        j4 = j4;
                                    }
                                }
                                if (z2) {
                                    StringBuilder sb = new StringBuilder();
                                    for (int iMax3 = Math.max(0, strArrSplit.length - 1998); iMax3 < strArrSplit.length; iMax3++) {
                                        if (sb.length() > 0) {
                                            sb.append(';');
                                        }
                                        sb.append(strArrSplit[iMax3]);
                                    }
                                    if (sb.length() > 0) {
                                        sb.append(';');
                                    }
                                    sb.append(str14);
                                    editorEdit.putString("waypointTrail", sb.toString());
                                }
                            }
                            if (this.prefs.getBoolean(str13, false) && this.prefs.getBoolean("randomMode", false)) {
                                String str15 = String.format(Locale.US, "%.4f,%.4f", Float.valueOf(f5), Float.valueOf(f6));
                                String string2 = this.prefs.getString("randomTrail", "");
                                String[] strArrSplit3 = string2.isEmpty() ? new String[0] : string2.split(";");
                                boolean z3 = strArrSplit3.length == 0;
                                if (!z3) {
                                    String[] strArrSplit4 = strArrSplit3[strArrSplit3.length - 1].split(",");
                                    try {
                                        z3 = Math.hypot((double) (f5 - Float.parseFloat(strArrSplit4[0])), (double) (f6 - Float.parseFloat(strArrSplit4[1]))) >= 0.0035d;
                                    } catch (Exception e5) {
                                        z3 = true;
                                    }
                                }
                                if (z3) {
                                    StringBuilder sb2 = new StringBuilder();
                                    for (int iMax4 = Math.max(0, strArrSplit3.length - 1998); iMax4 < strArrSplit3.length; iMax4++) {
                                        if (sb2.length() > 0) {
                                            sb2.append(';');
                                        }
                                        sb2.append(strArrSplit3[iMax4]);
                                    }
                                    if (sb2.length() > 0) {
                                        sb2.append(';');
                                    }
                                    sb2.append(str15);
                                    editorEdit.putString("randomTrail", sb2.toString());
                                }
                            }
                        }
                        if (detectMonsterHealthBar(buffer, rowStride, pixelStride, i35, i12)) {
                            this.monsterPositiveScans = Math.min(4, this.monsterPositiveScans + 1);
                            this.monsterNegativeScans = 0;
                            z = true;
                        } else {
                            this.monsterPositiveScans = 0;
                            z = true;
                            this.monsterNegativeScans = Math.min(8, this.monsterNegativeScans + 1);
                        }
                        if (this.monsterPositiveScans < 2 && (!this.prefs.getBoolean("monster", false) || this.monsterNegativeScans >= 4)) {
                            z = false;
                        }
                        long j11 = j4;
                        editorEdit.putBoolean("monster", z).putLong("captureScanAt", j11);
                        if (z) {
                            editorEdit.putLong("monsterAt", j11);
                        }
                        editorEdit.apply();
                        if (imageAcquireLatestImage != null) {
                            imageAcquireLatestImage.close();
                            return;
                        }
                        return;
                    } catch (Exception e6) {
                        image = imageAcquireLatestImage;
                        if (image == null) {
                            image.close();
                            return;
                        }
                        return;
                    }
                } catch (Throwable th5) {
                    th = th5;
                }
            } catch (Throwable th6) {
                th = th6;
            }
        } catch (Exception e7) {
        }
        th = th;
        if (imageAcquireLatestImage == null) {
            throw th;
        }
        imageAcquireLatestImage.close();
        throw th;
    }

    private void scanReturnReference(ByteBuffer byteBuffer, int i, int i2, int i3, int i4, long j) {
        CaptureService captureService;
        long j2;
        SharedPreferences.Editor editor;
        int iMax = Math.max(1, i3 / 2);
        int iMax2 = Math.max(1, i4 / 2);
        int[] iArr = new int[iMax * iMax2];
        for (int i5 = 0; i5 < iMax2; i5++) {
            for (int i6 = 0; i6 < iMax; i6++) {
                int i7 = 0;
                int i8 = 0;
                int i9 = 0;
                int i10 = 0;
                int i11 = 0;
                while (true) {
                    if (i7 >= 2) {
                        break;
                    }
                    int i12 = 0;
                    for (int i13 = 2; i12 < i13; i13 = 2) {
                        int i14 = (((i5 * 2) + i7) * i) + (((i6 * 2) + i12) * i2);
                        int i15 = i14 + 2;
                        if (i15 < byteBuffer.limit()) {
                            i9 += byteBuffer.get(i14) & 255;
                            i10 += byteBuffer.get(i14 + 1) & 255;
                            i11 += byteBuffer.get(i15) & 255;
                            i8++;
                        }
                        i12++;
                    }
                    i7++;
                }
                if (i8 > 0) {
                    iArr[(i5 * iMax) + i6] = ((i9 / i8) << 16) | ((i10 / i8) << 8) | (i11 / i8);
                }
            }
        }
        float fMiniPct = miniPct("miniX", 76.0f);
        float fMiniPct2 = miniPct("miniY", 0.0f);
        float fMiniPct3 = miniPct("miniW", 15.3f);
        float fMiniPct4 = miniPct("miniH", 21.0f);
        float f = iMax;
        int iClamp = clamp(Math.round((fMiniPct * f) / 100.0f), 0, iMax - 1);
        float f2 = iMax2;
        int iClamp2 = clamp(Math.round((fMiniPct2 * f2) / 100.0f), 0, iMax2 - 1);
        int iClamp3 = clamp(Math.round(((fMiniPct + fMiniPct3) * f) / 100.0f), iClamp + 1, iMax);
        int iClamp4 = clamp(Math.round(((fMiniPct2 + fMiniPct4) * f2) / 100.0f), iClamp2 + 1, iMax2);
        SharedPreferences.Editor editorPutLong = this.prefs.edit().putLong("returnReferenceScanAt", j);
        matchMinimapReference("target", "returnTargetUri", "asset://target.jpg", iArr, iMax, iMax2, iClamp, iClamp2, iClamp3, iClamp4, i3, i4, 2, j, editorPutLong);
        matchMinimapReference("navigate", "returnNavigateUri", "asset://navigate.jpg", iArr, iMax, iMax2, iClamp, iClamp2, iClamp3, iClamp4, i3, i4, 2, j, editorPutLong);
        if (this.prefs.getBoolean("autoMining", false)) {
            matchMinimapReference("mine", "minesUri", "asset://mines.jpg", iArr, iMax, iMax2, iClamp, iClamp2, iClamp3, iClamp4, i3, i4, 2, j, editorPutLong, false);
            captureService = this;
            j2 = j;
            if (j2 - captureService.lastMiningImageScanAt < 350) {
                editor = editorPutLong;
            } else {
                captureService.lastMiningImageScanAt = j2;
                matchScreenAsset("gem", "gems.jpg", "gemArea", iArr, iMax, iMax2, i3, i4, j, editorPutLong);
                matchScreenAsset("pickaxe", "pickaxe.jpg", "buttonArea", iArr, iMax, iMax2, i3, i4, j, editorPutLong);
                matchScreenAsset("hand", "hand.jpg", "buttonArea", iArr, iMax, iMax2, i3, i4, j, editorPutLong);
                editor = editorPutLong;
            }
        } else {
            captureService = this;
            j2 = j;
            editor = editorPutLong;
            editor.putBoolean("gemFound", false).putBoolean("pickaxeFound", false).putBoolean("handFound", false).putBoolean("mineFound", false);
        }
        editor.apply();
        captureService.ensureNavigateMapAnchor(j2);
    }

    private void matchScreenAsset(String str, String str2, String str3, int[] iArr, int i, int i2, int i3, int i4, long j, SharedPreferences.Editor editor) {
        SharedPreferences.Editor editor2;
        String str4;
        float fMiniPct;
        float fMiniPct2;
        float fMiniPct3;
        float fMiniPct4;
        float f;
        int iClamp;
        float f2;
        int i5;
        int i6;
        int i7;
        int i8;
        String str5;
        boolean z;
        int i9;
        Bitmap bitmap;
        int i10;
        int i11;
        int i12;
        float[] fArr;
        boolean z2;
        int i13;
        int i14 = i;
        String str6 = "Found";
        try {
            fMiniPct = miniPct(str3 + "X", str.equals("gem") ? 26.6f : 65.5f);
            fMiniPct2 = miniPct(str3 + "Y", str.equals("gem") ? 8.5f : 26.6f);
            fMiniPct3 = miniPct(str3 + "W", str.equals("gem") ? 49.0f : 16.7f);
            fMiniPct4 = miniPct(str3 + "H", str.equals("gem") ? 58.5f : 30.0f);
            f = i14;
            iClamp = clamp(Math.round((fMiniPct * f) / 100.0f), 0, i14 - 1);
            f2 = i2;
        } catch (Exception e) {
            editor2 = editor;
        }
        try {
            int iClamp2 = clamp(Math.round((fMiniPct2 * f2) / 100.0f), 0, i2 - 1);
            int iClamp3 = clamp(Math.round(((fMiniPct + fMiniPct3) * f) / 100.0f), iClamp + 1, i14);
            int iClamp4 = clamp(Math.round(((fMiniPct2 + fMiniPct4) * f2) / 100.0f), iClamp2 + 1, i2);
            Bitmap bitmapCreateScaledBitmap = this.miningTemplates.get(str2);
            boolean z3 = true;
            if (bitmapCreateScaledBitmap == null) {
                InputStream inputStreamOpen = getAssets().open(str2);
                try {
                    Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen);
                    if (bitmapDecodeStream == null) {
                        return;
                    }
                    float fMin = Math.min(1.0f, 100.0f / Math.max(bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight()));
                    bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmapDecodeStream, Math.max(1, (int) (bitmapDecodeStream.getWidth() * fMin)), Math.max(1, (int) (bitmapDecodeStream.getHeight() * fMin)), true);
                    this.miningTemplates.put(str2, bitmapCreateScaledBitmap);
                } finally {
                    inputStreamOpen.close();
                }
            }
            float[] fArr2 = {0.3f, 0.4f, 0.52f, 0.66f, 0.82f, 1.0f};
            i5 = -1;
            double d = 1.0E9d;
            double d2 = 1.0E9d;
            int[] iArr2 = null;
            i6 = 0;
            i7 = 0;
            i8 = -1;
            int i15 = 0;
            for (int i16 = 6; i15 < i16; i16 = 6) {
                try {
                    float f3 = fArr2[i15];
                    int iMax = Math.max(5, Math.round(bitmapCreateScaledBitmap.getWidth() * f3));
                    int iMax2 = Math.max(5, Math.round(bitmapCreateScaledBitmap.getHeight() * f3));
                    try {
                        if (iMax > iClamp3 - iClamp) {
                            i9 = iClamp4;
                            bitmap = bitmapCreateScaledBitmap;
                            i10 = iClamp3;
                            i11 = iClamp;
                            i12 = iClamp2;
                        } else if (iMax2 > iClamp4 - iClamp2) {
                            i9 = iClamp4;
                            bitmap = bitmapCreateScaledBitmap;
                            i10 = iClamp3;
                            i11 = iClamp;
                            i12 = iClamp2;
                            str5 = str6;
                            fArr = fArr2;
                            z2 = true;
                            i15++;
                            i14 = i;
                            bitmapCreateScaledBitmap = bitmap;
                            z3 = z2;
                            iClamp = i11;
                            iClamp2 = i12;
                            iClamp4 = i9;
                            iClamp3 = i10;
                            fArr2 = fArr;
                            str6 = str5;
                        } else {
                            i11 = iClamp;
                            Bitmap bitmapCreateScaledBitmap2 = Bitmap.createScaledBitmap(bitmapCreateScaledBitmap, iMax, iMax2, true);
                            int[] iArr3 = new int[iMax * iMax2];
                            bitmapCreateScaledBitmap2.getPixels(iArr3, 0, iMax, 0, 0, iMax, iMax2);
                            if (bitmapCreateScaledBitmap2 != bitmapCreateScaledBitmap) {
                                bitmapCreateScaledBitmap2.recycle();
                            }
                            bitmap = bitmapCreateScaledBitmap;
                            int iMax3 = Math.max(1, Math.max(iMax, iMax2) / 8);
                            int i17 = iClamp2;
                            while (true) {
                                i12 = iClamp2;
                                if (i17 > iClamp4 - iMax2) {
                                    break;
                                }
                                int i18 = i11;
                                while (true) {
                                    i13 = iClamp4;
                                    if (i18 <= iClamp3 - iMax) {
                                        int i19 = iClamp3;
                                        float[] fArr3 = fArr2;
                                        int i20 = 0;
                                        int i21 = 0;
                                        int i22 = 0;
                                        while (i20 < iMax2) {
                                            int i23 = i22;
                                            int iAbs = i21;
                                            int i24 = 0;
                                            while (i24 < iMax) {
                                                int i25 = iArr[((i17 + i20) * i14) + i18 + i24];
                                                int i26 = i6;
                                                int i27 = iArr3[(i20 * iMax) + i24];
                                                int[] iArr4 = iArr3;
                                                int i28 = i7;
                                                String str7 = str6;
                                                iAbs += Math.abs(((i25 >> 16) & 255) - ((i27 >> 16) & 255)) + Math.abs(((i25 >> 8) & 255) - ((i27 >> 8) & 255)) + Math.abs((i25 & 255) - (i27 & 255));
                                                i23 += 3;
                                                i24 += iMax3;
                                                i14 = i;
                                                iArr3 = iArr4;
                                                i6 = i26;
                                                i7 = i28;
                                                str6 = str7;
                                            }
                                            i20 += iMax3;
                                            i14 = i;
                                            i21 = iAbs;
                                            i22 = i23;
                                        }
                                        String str8 = str6;
                                        int[] iArr5 = iArr3;
                                        int i29 = i6;
                                        int i30 = i7;
                                        double dMax = ((double) i21) / ((double) Math.max(1, i22));
                                        if (dMax < d) {
                                            i6 = iMax;
                                            i7 = iMax2;
                                            i5 = i17;
                                            i8 = i18;
                                            d2 = d;
                                            iArr2 = iArr5;
                                            d = dMax;
                                        } else {
                                            if (Math.hypot(i18 - i8, i17 - i5) > Math.max(iMax, iMax2) && dMax < d2) {
                                                d2 = dMax;
                                            }
                                            i6 = i29;
                                            i7 = i30;
                                        }
                                        i18 += 6;
                                        i14 = i;
                                        iClamp4 = i13;
                                        iClamp3 = i19;
                                        fArr2 = fArr3;
                                        iArr3 = iArr5;
                                        str6 = str8;
                                    }
                                }
                                i17 += 6;
                                i14 = i;
                                iClamp2 = i12;
                                iClamp4 = i13;
                                iClamp3 = iClamp3;
                            }
                            i9 = iClamp4;
                            i10 = iClamp3;
                        }
                        i15++;
                        i14 = i;
                        bitmapCreateScaledBitmap = bitmap;
                        z3 = z2;
                        iClamp = i11;
                        iClamp2 = i12;
                        iClamp4 = i9;
                        iClamp3 = i10;
                        fArr2 = fArr;
                        str6 = str5;
                    } catch (Exception e2) {
                        editor2 = editor;
                        str4 = str5;
                        editor2.putBoolean(str + str4, false);
                    }
                    str5 = str6;
                    fArr = fArr2;
                    z2 = true;
                } catch (Exception e3) {
                    str5 = str6;
                    editor2 = editor;
                    str4 = str5;
                    editor2.putBoolean(str + str4, false);
                }
            }
            str5 = str6;
            z = z3;
            if (iArr2 == null || d >= 38.0d || d2 - d <= 1.0d) {
                z = false;
            }
            str4 = str5;
            try {
                editor2 = editor;
            } catch (Exception e4) {
                editor2 = editor;
            }
        } catch (Exception e5) {
            editor2 = editor;
            str4 = "Found";
            editor2.putBoolean(str + str4, false);
        }
        try {
            editor2.putBoolean(str + str4, z).putLong(str + "At", j);
            if (z) {
                editor2.putFloat(str + "X", (((i8 + (i6 * 0.5f)) * 2.0f) * 100.0f) / i3).putFloat(str + "Y", (((i5 + (i7 * 0.5f)) * 2.0f) * 100.0f) / i4);
            }
        } catch (Exception e6) {
            editor2.putBoolean(str + str4, false);
        }
    }

    private void ensureNavigateMapAnchor(long j) {
        if (!this.prefs.getBoolean("mapTracking", false) || !this.prefs.getBoolean("returnNavigateFound", false) || j - this.prefs.getLong("returnNavigateAt", 0L) >= 1800) {
            return;
        }
        String string = this.prefs.getString("macroMap", "Sw-Moonlit");
        float fMiniPct = miniPct("miniX", 76.0f) / 100.0f;
        float fMiniPct2 = miniPct("miniY", 0.0f) / 100.0f;
        float fMax = Math.max(0.001f, miniPct("miniW", 15.3f) / 100.0f);
        float fMax2 = Math.max(0.001f, miniPct("miniH", 21.0f) / 100.0f);
        String str = "_" + string;
        boolean z = this.prefs.contains(new StringBuilder().append("macroPlayer").append("BoxW").append(str).toString()) && Math.abs(this.prefs.getFloat(new StringBuilder().append("macroPlayer").append("BoxX").append(str).toString(), -1.0f) - fMiniPct) < 5.0E-4f && Math.abs(this.prefs.getFloat(new StringBuilder().append("macroPlayer").append("BoxY").append(str).toString(), -1.0f) - fMiniPct2) < 5.0E-4f && Math.abs(this.prefs.getFloat(new StringBuilder().append("macroPlayer").append("BoxW").append(str).toString(), -1.0f) - fMax) < 5.0E-4f && Math.abs(this.prefs.getFloat(new StringBuilder().append("macroPlayer").append("BoxH").append(str).toString(), -1.0f) - fMax2) < 5.0E-4f;
        if (this.prefs.getBoolean("macroPlayerNavValid" + str, false) && z) {
            return;
        }
        SharedPreferences.Editor editorPutBoolean = this.prefs.edit().putFloat("macroPlayerNavX" + str, Math.max(0.0f, Math.min(1.0f, ((this.prefs.getFloat("returnNavigateX", 50.0f) / 100.0f) - fMiniPct) / fMax))).putFloat("macroPlayerNavY" + str, Math.max(0.0f, Math.min(1.0f, ((this.prefs.getFloat("returnNavigateY", 50.0f) / 100.0f) - fMiniPct2) / fMax2))).putFloat("macroPlayerBoxX" + str, fMiniPct).putFloat("macroPlayerBoxY" + str, fMiniPct2).putFloat("macroPlayerBoxW" + str, fMax).putFloat("macroPlayerBoxH" + str, fMax2).putBoolean("macroPlayerNavValid" + str, true);
        if (!this.prefs.getBoolean("macroPlayerCalibrated" + str, false)) {
            editorPutBoolean.putFloat("macroPlayerMapX" + str, 0.5f).putFloat("macroPlayerMapY" + str, 0.5f).putBoolean("macroPlayerCalibrated" + str, true);
        }
        editorPutBoolean.apply();
    }

    private void matchMinimapReference(String str, String str2, String str3, int[] iArr, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, long j, SharedPreferences.Editor editor) {
        matchMinimapReference(str, str2, str3, iArr, i, i2, i3, i4, i5, i6, i7, i8, i9, j, editor, true);
    }

    private void matchMinimapReference(String str, String str2, String str3, int[] iArr, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, long j, SharedPreferences.Editor editor, boolean z) {
        String str4;
        String str5;
        String str6;
        Object obj;
        int iMax;
        int iMin;
        int iMin2;
        int iMax2;
        Bitmap bitmapLoadTemplate;
        int i10;
        int i11;
        boolean z2;
        int i12;
        int i13;
        int i14;
        String str7;
        int i15;
        Bitmap bitmap;
        int i16;
        int i17;
        int i18;
        String string = this.prefs.getString(str2, str3);
        if (str.equals("target")) {
            str4 = "returnTarget";
        } else {
            str4 = "mine";
            if (!str.equals("mine")) {
                str4 = "returnNavigate";
            }
        }
        long j2 = this.prefs.getLong(str4 + "At", 0L);
        String str8 = "Found";
        boolean z3 = this.prefs.getBoolean(new StringBuilder().append(str4).append("Found").toString(), false) && j - j2 < 1800;
        boolean z4 = z && str.equals("navigate") && z3 && j - j2 < 900 && j - this.lastNavigateGlobalSearchAt < 650;
        if (str.equals("navigate") && !z4) {
            this.lastNavigateGlobalSearchAt = j;
        }
        if (z4) {
            str6 = "X";
            float f = i9;
            float f2 = ((this.prefs.getFloat(str4 + "X", 50.0f) * i7) / 100.0f) / f;
            obj = "navigate";
            str5 = "Y";
            float f3 = ((this.prefs.getFloat(str4 + "Y", 50.0f) * i8) / 100.0f) / f;
            int iMax3 = Math.max(12, Math.round((i5 - i3) * 0.18f));
            int iMax4 = Math.max(12, Math.round((i6 - i4) * 0.18f));
            iMax = Math.max(i3, Math.round(f2) - iMax3);
            iMin = Math.min(i5, Math.round(f2) + iMax3);
            iMax2 = Math.max(i4, Math.round(f3) - iMax4);
            iMin2 = Math.min(i6, Math.round(f3) + iMax4);
        } else {
            str5 = "Y";
            str6 = "X";
            obj = "navigate";
            iMax = i3;
            iMin = i5;
            iMin2 = i6;
            iMax2 = i4;
        }
        if (!z3) {
            editor.putBoolean(str4 + "Found", false);
        }
        if (string.isEmpty() || (bitmapLoadTemplate = loadTemplate(str, string)) == null) {
            return;
        }
        float[] fArr = (!z4 || this.lastNavigateFactor <= 0.0f) ? new float[]{0.05f, 0.065f, 0.08f, 0.1f, 0.13f, 0.17f, 0.22f, 0.28f, 0.36f, 0.46f} : new float[]{Math.max(0.04f, this.lastNavigateFactor * 0.9f), this.lastNavigateFactor, Math.min(0.7f, this.lastNavigateFactor * 1.1f)};
        int i19 = z4 ? 1 : 4;
        int length = fArr.length;
        double d = 1.0E9d;
        int i20 = -1;
        double d2 = 1.0E9d;
        int[] iArr2 = null;
        int i21 = 0;
        int i22 = 0;
        int i23 = 0;
        int i24 = -1;
        while (i21 < length) {
            float f4 = fArr[i21];
            float[] fArr2 = fArr;
            int i25 = length;
            int iMax5 = Math.max(3, Math.round(bitmapLoadTemplate.getWidth() * f4));
            int iRound = Math.round(bitmapLoadTemplate.getHeight() * f4);
            String str9 = str8;
            int iMax6 = Math.max(3, iRound);
            if (iMax5 > iMin - iMax) {
                i14 = iMin2;
                str7 = str4;
                i15 = iMin;
                bitmap = bitmapLoadTemplate;
                i16 = iMax;
            } else if (iMax6 > iMin2 - iMax2) {
                i14 = iMin2;
                str7 = str4;
                i15 = iMin;
                bitmap = bitmapLoadTemplate;
                i16 = iMax;
            } else {
                str7 = str4;
                Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmapLoadTemplate, iMax5, iMax6, true);
                int[] iArr3 = new int[iMax5 * iMax6];
                bitmapCreateScaledBitmap.getPixels(iArr3, 0, iMax5, 0, 0, iMax5, iMax6);
                if (bitmapCreateScaledBitmap != bitmapLoadTemplate) {
                    bitmapCreateScaledBitmap.recycle();
                }
                bitmap = bitmapLoadTemplate;
                int iMax7 = Math.max(1, (Math.max(iMax5, iMax6) + 15) / 16);
                int i26 = iMax2;
                while (true) {
                    i17 = i22;
                    if (i26 > iMin2 - iMax6) {
                        break;
                    }
                    int i27 = iMax;
                    while (true) {
                        i18 = i23;
                        if (i27 <= iMin - iMax5) {
                            int iAbs = 0;
                            int i28 = 0;
                            int i29 = 0;
                            while (i29 < iMax6) {
                                int i30 = iMax6;
                                int i31 = 0;
                                while (i31 < iMax5) {
                                    int i32 = iMin;
                                    int i33 = iArr[((i26 + i29) * i) + i27 + i31];
                                    int i34 = iMax5;
                                    int i35 = iArr3[(i29 * iMax5) + i31];
                                    iAbs += Math.abs(((i33 >> 16) & 255) - ((i35 >> 16) & 255)) + Math.abs(((i33 >> 8) & 255) - ((i35 >> 8) & 255)) + Math.abs((i33 & 255) - (i35 & 255));
                                    i28 += 3;
                                    i31 += iMax7;
                                    iArr3 = iArr3;
                                    iMin = i32;
                                    iMax5 = i34;
                                    iMax = iMax;
                                    iMin2 = iMin2;
                                }
                                i29 += iMax7;
                                iMax6 = i30;
                            }
                            int[] iArr4 = iArr3;
                            int i36 = iMin2;
                            int i37 = iMin;
                            int i38 = iMax5;
                            int i39 = iMax6;
                            int i40 = iMax;
                            double dMax = ((double) iAbs) / ((double) Math.max(1, i28));
                            if (dMax < d2) {
                                d2 = dMax;
                                i24 = i26;
                                i20 = i27;
                                i23 = i39;
                                iArr2 = iArr4;
                                i17 = i38;
                            } else {
                                i23 = i18;
                            }
                            i27 += i19;
                            iMax6 = i39;
                            iArr3 = iArr4;
                            iMin = i37;
                            iMax5 = i38;
                            iMax = i40;
                            iMin2 = i36;
                        }
                    }
                    i26 += i19;
                    i22 = i17;
                    i23 = i18;
                }
                i14 = iMin2;
                i15 = iMin;
                i16 = iMax;
                i22 = i17;
            }
            i21++;
            str8 = str9;
            fArr = fArr2;
            length = i25;
            bitmapLoadTemplate = bitmap;
            iMin = i15;
            iMax = i16;
            str4 = str7;
            iMin2 = i14;
        }
        String str10 = str8;
        int i41 = iMin2;
        String str11 = str4;
        int i42 = iMin;
        Bitmap bitmap2 = bitmapLoadTemplate;
        int i43 = iMax;
        if (iArr2 == null) {
            if (z4) {
                matchMinimapReference(str, str2, str3, iArr, i, i2, i3, i4, i5, i6, i7, i8, i9, j, editor, false);
                return;
            }
            return;
        }
        if (iArr2 != null) {
            int iMax8 = Math.max(1, (Math.max(i22, i23) + 23) / 24);
            int iMax9 = Math.max(iMax2, i24 - 4);
            int i44 = i20;
            int i45 = i24;
            while (true) {
                i10 = i41 - i23;
                if (iMax9 > Math.min(i10, i24 + 4)) {
                    break;
                }
                int i46 = i43;
                int iMax10 = Math.max(i46, i20 - 4);
                while (iMax10 <= Math.min(i42 - i22, i20 + 4)) {
                    int i47 = 0;
                    int iAbs2 = 0;
                    int i48 = 0;
                    while (i47 < i23) {
                        int i49 = i44;
                        int i50 = 0;
                        while (i50 < i22) {
                            int i51 = i45;
                            int i52 = iArr[((iMax9 + i47) * i) + iMax10 + i50];
                            int i53 = iMax2;
                            int i54 = iArr2[(i47 * i22) + i50];
                            iAbs2 += Math.abs(((i52 >> 16) & 255) - ((i54 >> 16) & 255)) + Math.abs(((i52 >> 8) & 255) - ((i54 >> 8) & 255)) + Math.abs((i52 & 255) - (i54 & 255));
                            i48 += 3;
                            i50 += iMax8;
                            i45 = i51;
                            iMax2 = i53;
                            i46 = i46;
                        }
                        i47 += iMax8;
                        i44 = i49;
                    }
                    int i55 = i44;
                    int i56 = i45;
                    int i57 = iMax2;
                    int i58 = i46;
                    double dMax2 = ((double) iAbs2) / ((double) Math.max(1, i48));
                    if (dMax2 < d2) {
                        d2 = dMax2;
                        i44 = iMax10;
                        i45 = iMax9;
                    } else {
                        i44 = i55;
                        i45 = i56;
                    }
                    iMax10++;
                    iMax2 = i57;
                    i46 = i58;
                }
                i43 = i46;
                iMax9++;
            }
            int iMax11 = Math.max(1, (Math.max(i22, i23) + 15) / 16);
            int iMax12 = Math.max(6, Math.round(Math.max(i22, i23) * 0.75f));
            int i59 = iMax2;
            while (true) {
                float f5 = 0.5f;
                if (i59 > i10) {
                    break;
                }
                int i60 = i43;
                while (i60 <= i42 - i22) {
                    float f6 = i22 * f5;
                    float f7 = i23 * f5;
                    if (Math.hypot((i60 + f6) - (i44 + f6), (i59 + f7) - (i45 + f7)) < iMax12) {
                        i11 = iMax12;
                        z2 = z4;
                        i12 = i10;
                        i13 = i23;
                    } else {
                        int iAbs3 = 0;
                        int i61 = 0;
                        for (int i62 = 0; i62 < i23; i62 += iMax11) {
                            int i63 = 0;
                            while (i63 < i22) {
                                int i64 = iArr[((i59 + i62) * i) + i60 + i63];
                                int i65 = iMax12;
                                int i66 = iArr2[(i62 * i22) + i63];
                                iAbs3 += Math.abs(((i64 >> 16) & 255) - ((i66 >> 16) & 255)) + Math.abs(((i64 >> 8) & 255) - ((i66 >> 8) & 255)) + Math.abs((i64 & 255) - (i66 & 255));
                                i61 += 3;
                                i63 += iMax11;
                                i10 = i10;
                                iMax12 = i65;
                                z4 = z4;
                                i23 = i23;
                            }
                        }
                        i11 = iMax12;
                        z2 = z4;
                        i12 = i10;
                        i13 = i23;
                        double dMax3 = ((double) iAbs3) / ((double) Math.max(1, i61));
                        if (dMax3 < d) {
                            d = dMax3;
                        }
                    }
                    i60 += i19;
                    i10 = i12;
                    iMax12 = i11;
                    z4 = z2;
                    i23 = i13;
                    f5 = 0.5f;
                }
                i59 += i19;
            }
            boolean z5 = z4;
            int i67 = i23;
            boolean z6 = d2 < 34.0d && d - d2 >= 2.5d;
            float f8 = i22;
            float f9 = i44 + (f8 * 0.5f);
            float f10 = i9;
            float f11 = ((f9 * f10) * 100.0f) / i7;
            float f12 = (((i45 + (i67 * 0.5f)) * f10) * 100.0f) / i8;
            if (!z6 && z5) {
                matchMinimapReference(str, str2, str3, iArr, i, i2, i3, i4, i5, i6, i7, i8, i9, j, editor, false);
            } else if (z6) {
                if (str.equals(obj)) {
                    this.lastNavigateFactor = f8 / Math.max(1, bitmap2.getWidth());
                }
                editor.putBoolean(str11 + str10, true).putFloat(str11 + str6, f11).putFloat(str11 + str5, f12).putLong(str11 + "At", j);
            }
        }
    }

    private Bitmap loadTemplate(String str, String str2) {
        try {
            if (str.equals("target") && str2.equals(this.targetTemplateUri)) {
                return this.targetTemplate;
            }
            if (str.equals("mine") && str2.equals(this.mineTemplateUri)) {
                return this.mineTemplate;
            }
            if (str.equals("navigate") && str2.equals(this.navigateTemplateUri)) {
                return this.navigateTemplate;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 1;
            InputStream inputStreamOpen = str2.startsWith("asset://") ? getAssets().open(str2.substring("asset://".length())) : getContentResolver().openInputStream(Uri.parse(str2));
            try {
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen, null, options);
                if (bitmapDecodeStream == null) {
                    return null;
                }
                float fMin = Math.min(1.0f, 320.0f / Math.max(bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight()));
                Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmapDecodeStream, Math.max(1, (int) ((bitmapDecodeStream.getWidth() * fMin) / 2.0f)), Math.max(1, (int) ((bitmapDecodeStream.getHeight() * fMin) / 2.0f)), true);
                if (bitmapDecodeStream != bitmapCreateScaledBitmap) {
                    bitmapDecodeStream.recycle();
                }
                if (str.equals("target")) {
                    this.targetTemplateUri = str2;
                    this.targetTemplate = bitmapCreateScaledBitmap;
                } else if (str.equals("mine")) {
                    this.mineTemplateUri = str2;
                    this.mineTemplate = bitmapCreateScaledBitmap;
                } else {
                    this.navigateTemplateUri = str2;
                    this.navigateTemplate = bitmapCreateScaledBitmap;
                }
                return bitmapCreateScaledBitmap;
            } finally {
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
            }
        } catch (Exception e) {
            return null;
        }
    }

    private boolean detectMonsterHealthBar(ByteBuffer byteBuffer, int i, int i2, int i3, int i4) {
        ByteBuffer byteBuffer2 = byteBuffer;
        float f = i3;
        int i5 = 0;
        int iClamp = clamp((int) (0.16f * f), 0, i3 - 1);
        int iClamp2 = clamp((int) (0.84f * f), iClamp + 1, i3);
        float f2 = i4;
        int iClamp3 = clamp((int) (0.06f * f2), 0, i4 - 1);
        int iClamp4 = clamp((int) (f2 * 0.48f), iClamp3 + 1, i4);
        int iMax = Math.max(24, (int) (0.018f * f));
        int i6 = (int) (f * 0.3f);
        int i7 = iClamp4 - iClamp3;
        int[] iArr = new int[i7];
        int i8 = iClamp3;
        while (i8 < iClamp4) {
            int i9 = iClamp;
            int iMax2 = i5;
            int i10 = iMax2;
            while (i9 < iClamp2) {
                int i11 = (i8 * i) + (i9 * i2);
                int i12 = i11 + 2;
                if (i12 >= byteBuffer.limit()) {
                    break;
                }
                int i13 = byteBuffer2.get(i11) & 255;
                int i14 = byteBuffer2.get(i11 + 1) & 255;
                int i15 = byteBuffer2.get(i12) & 255;
                if (i13 >= 115 && i13 <= 190 && i14 <= 38 && i15 <= 30 && i13 - i14 >= 90 && i13 - i15 >= 90) {
                    i10++;
                    iMax2 = Math.max(iMax2, i10);
                } else {
                    i10 = 0;
                }
                i9++;
                byteBuffer2 = byteBuffer;
            }
            if (iMax2 >= iMax && iMax2 <= i6) {
                iArr[i8 - iClamp3] = iMax2;
            }
            i8++;
            byteBuffer2 = byteBuffer;
            i5 = 0;
        }
        int i16 = 0;
        while (i16 < i7) {
            if (iArr[i16] >= iMax) {
                int i17 = i16 + 1;
                if (Math.max(i16 > 0 ? iArr[i16 - 1] : 0, i17 < i7 ? iArr[i17] : 0) >= Math.max(16, (int) (iMax * 0.7f))) {
                    return true;
                }
            }
            i16++;
        }
        return false;
    }

    private boolean matches(ByteBuffer byteBuffer, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {
        int i11;
        int i12;
        return i5 >= 0 && i6 >= 0 && i5 < i3 && i6 < i4 && (i12 = (i11 = (i6 * i) + (i5 * i2)) + 2) < byteBuffer.limit() && Math.abs((byteBuffer.get(i11) & 255) - i7) <= i10 && Math.abs((byteBuffer.get(i11 + 1) & 255) - i8) <= i10 && Math.abs((byteBuffer.get(i12) & 255) - i9) <= i10;
    }

    private int[] read(ByteBuffer byteBuffer, int i, int i2, int i3, int i4, int i5, int i6) {
        int i7;
        int i8;
        if (i5 < 0 || i6 < 0 || i5 >= i3 || i6 >= i4 || (i8 = (i7 = (i6 * i) + (i5 * i2)) + 2) >= byteBuffer.limit()) {
            return null;
        }
        return new int[]{byteBuffer.get(i7) & 255, byteBuffer.get(i7 + 1) & 255, byteBuffer.get(i8) & 255};
    }

    private int displayRotation() {
        try {
            return ((WindowManager) getSystemService("window")).getDefaultDisplay().getRotation();
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean isReverseLandscape() {
        int iDisplayRotation = displayRotation();
        return iDisplayRotation == 1 || iDisplayRotation == 3;
    }

    private float miniPct(String str, float f) {
        String str2 = str + "_rot" + displayRotation();
        if (this.prefs.contains(str2)) {
            return this.prefs.getFloat(str2, f);
        }
        if (isReverseLandscape()) {
            if (str.equals("miniX")) {
                return 76.5f;
            }
            if (str.equals("miniY")) {
                return 0.0f;
            }
            if (str.equals("miniW")) {
                return 15.7f;
            }
            if (str.equals("miniH")) {
                return 23.0f;
            }
        }
        return pct(str, f);
    }

    private float pct(String str, float f) {
        try {
            return Float.parseFloat(this.prefs.getString(str, String.valueOf(f)));
        } catch (Exception e) {
            return f;
        }
    }

    private int clamp(int i, int i2, int i3) {
        return Math.max(i2, Math.min(i3, i));
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            ((NotificationManager) getSystemService("notification")).createNotificationChannel(new NotificationChannel(CHANNEL, "Macro screen capture", 2));
        }
    }

    private Notification notification() {
        return (Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL).setContentTitle("Diablo M Bot is active").setContentText("Screen capture is active").setSmallIcon(android.R.drawable.ic_media_play).setOngoing(true) : new Notification.Builder(this).setContentTitle("Diablo M Bot is active").setSmallIcon(android.R.drawable.ic_media_play)).build();
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).apply();
        if (this.displayManager != null && this.displayListener != null) {
            try {
                this.displayManager.unregisterDisplayListener(this.displayListener);
            } catch (Exception e) {
            }
            this.displayListener = null;
        }
        if (this.display != null) {
            try {
                this.display.setSurface(null);
                this.display.release();
            } catch (Exception e2) {
            }
            this.display = null;
        }
        if (this.reader != null) {
            try {
                this.reader.close();
            } catch (Exception e3) {
            }
            this.reader = null;
        }
        if (this.projection != null) {
            this.projection.stop();
        }
        if (this.thread != null) {
            this.thread.quitSafely();
        }
        if (this.targetTemplate != null) {
            this.targetTemplate.recycle();
        }
        if (this.navigateTemplate != null) {
            this.navigateTemplate.recycle();
        }
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
