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
    private Bitmap target2Template;
    private Bitmap targetTemplate;
    private HandlerThread thread;
    private long lastScan = 0;
    private long lastReturnScan = 0;
    private long lastMiningImageScanAt = 0;
    private String targetTemplateUri = "";
    private String target2TemplateUri = "";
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
        HandlerThread handlerThread = new HandlerThread("macro-screen-reader");
        this.thread = handlerThread;
        handlerThread.start();
        this.handler = new Handler(this.thread.getLooper());
        this.displayManager = (DisplayManager) getSystemService("display");
        DisplayManager.DisplayListener displayListener = new DisplayManager.DisplayListener() { // from class: com.diablombot.CaptureService.1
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
        this.displayListener = displayListener;
        this.displayManager.registerDisplayListener(displayListener, this.handler);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent == null) {
            return 2;
        }
        try {
            MediaProjection mediaProjection = ((MediaProjectionManager) getSystemService("media_projection")).getMediaProjection(intent.getIntExtra("result", 0), (Intent) intent.getParcelableExtra("data"));
            this.projection = mediaProjection;
            if (mediaProjection == null) {
                stopSelf();
                return 2;
            }
            DisplayMetrics displayMetricsRealDisplayMetrics = realDisplayMetrics();
            int i3 = displayMetricsRealDisplayMetrics.widthPixels;
            int i4 = displayMetricsRealDisplayMetrics.heightPixels;
            this.captureWidth = i3;
            this.captureHeight = i4;
            this.captureDensityDpi = displayMetricsRealDisplayMetrics.densityDpi;
            ImageReader imageReaderNewInstance = ImageReader.newInstance(i3, i4, 1, 3);
            this.reader = imageReaderNewInstance;
            imageReaderNewInstance.setOnImageAvailableListener(new ImageReader.OnImageAvailableListener() { // from class: com.diablombot.CaptureService$$ExternalSyntheticLambda1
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
    /* JADX WARN: Removed duplicated region for block: B:206:0x05b7 A[Catch: all -> 0x0653, Exception -> 0x0655, TRY_ENTER, TryCatch #3 {all -> 0x0653, blocks: (B:130:0x041a, B:138:0x043c, B:140:0x045e, B:141:0x046d, B:143:0x047a, B:145:0x0485, B:147:0x04ad, B:149:0x04b7, B:154:0x04c0, B:156:0x04cb, B:158:0x04df, B:170:0x04fb, B:171:0x0508, B:173:0x050b, B:175:0x0511, B:176:0x0514, B:177:0x051c, B:179:0x0522, B:180:0x0525, B:182:0x0535, B:184:0x053e, B:186:0x0548, B:188:0x0570, B:190:0x057a, B:195:0x0583, B:197:0x058f, B:206:0x05b7, B:207:0x05c4, B:209:0x05c7, B:211:0x05cd, B:212:0x05d0, B:213:0x05d8, B:215:0x05de, B:216:0x05e1, B:189:0x0574, B:224:0x05ff, B:226:0x0611, B:228:0x0631, B:231:0x0636, B:233:0x0645, B:234:0x064a, B:227:0x0622, B:148:0x04b1, B:219:0x05f1, B:223:0x05fc), top: B:259:0x041a }] */
    /* JADX WARN: Removed duplicated region for block: B:250:0x0665  */
    /* JADX WARN: Removed duplicated region for block: B:255:0x066d  */
    /* JADX WARN: Removed duplicated region for block: B:290:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r15v1 */
    /* JADX WARN: Type inference failed for: r15v13 */
    /* JADX WARN: Type inference failed for: r15v2, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r1v15, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r1v17, types: [android.content.SharedPreferences] */
    /* JADX WARN: Type inference failed for: r1v31, types: [android.content.SharedPreferences$Editor] */
    /* JADX WARN: Type inference failed for: r22v0 */
    /* JADX WARN: Type inference failed for: r22v1 */
    /* JADX WARN: Type inference failed for: r22v3 */
    /* JADX WARN: Type inference failed for: r23v0 */
    /* JADX WARN: Type inference failed for: r23v1 */
    /* JADX WARN: Type inference failed for: r23v3 */
    /* JADX WARN: Type inference failed for: r54v0, types: [com.diablombot.CaptureService] */
    /* JADX WARN: Type inference failed for: r5v21 */
    /* JADX WARN: Type inference failed for: r5v22 */
    /* JADX WARN: Type inference failed for: r5v53 */
    /* JADX INFO: renamed from: scan, reason: merged with bridge method [inline-methods] and merged with bridge method [inline-methods] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void m1lambda$resizeCaptureDisplay$1$comdiablombotCaptureService(android.media.ImageReader r55) throws java.lang.Throwable {
        /*
            Method dump skipped, instruction units count: 1649
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.diablombot.CaptureService.m1lambda$resizeCaptureDisplay$1$comdiablombotCaptureService(android.media.ImageReader):void");
    }

    private void scanReturnReference(ByteBuffer byteBuffer, int i, int i2, int i3, int i4, long j) {
        SharedPreferences.Editor editor;
        CaptureService captureService;
        long j2;
        SharedPreferences.Editor editor2;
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
        matchMinimapReference("target2", "returnTarget2Uri", "asset://target2.jpg", iArr, iMax, iMax2, iClamp, iClamp2, iClamp3, iClamp4, i3, i4, 2, j, editorPutLong);
        long j3 = this.prefs.getLong("returnTarget2At", 0L);
        if (!this.prefs.getBoolean("returnTarget2Found", false) || j - j3 >= 500) {
            editor = editorPutLong;
        } else {
            editor = editorPutLong;
            editor.putBoolean("returnTargetFound", true).putFloat("returnTargetX", this.prefs.getFloat("returnTarget2X", 50.0f)).putFloat("returnTargetY", this.prefs.getFloat("returnTarget2Y", 50.0f)).putLong("returnTargetAt", j3);
        }
        SharedPreferences.Editor editor3 = editor;
        matchMinimapReference("navigate", "returnNavigateUri", "asset://navigate.jpg", iArr, iMax, iMax2, iClamp, iClamp2, iClamp3, iClamp4, i3, i4, 2, j, editor3);
        if (this.prefs.getBoolean("autoMining", false)) {
            matchMinimapReference("mine", "minesUri", "asset://mines.jpg", iArr, iMax, iMax2, iClamp, iClamp2, iClamp3, iClamp4, i3, i4, 2, j, editor3, false);
            captureService = this;
            j2 = j;
            if (j2 - captureService.lastMiningImageScanAt < 350) {
                editor2 = editor3;
            } else {
                captureService.lastMiningImageScanAt = j2;
                matchScreenAsset("gem", "gems.jpg", "gemArea", iArr, iMax, iMax2, i3, i4, j, editor3);
                matchScreenAsset("pickaxe", "pickaxe.jpg", "buttonArea", iArr, iMax, iMax2, i3, i4, j, editor3);
                matchScreenAsset("hand", "hand.jpg", "buttonArea", iArr, iMax, iMax2, i3, i4, j, editor3);
                editor2 = editor3;
            }
        } else {
            captureService = this;
            j2 = j;
            editor2 = editor3;
            editor2.putBoolean("gemFound", false).putBoolean("pickaxeFound", false).putBoolean("handFound", false).putBoolean("mineFound", false);
        }
        editor2.apply();
        captureService.ensureNavigateMapAnchor(j2);
    }

    private void matchScreenAsset(String str, String str2, String str3, int[] iArr, int i, int i2, int i3, int i4, long j, SharedPreferences.Editor editor) {
        SharedPreferences.Editor editor2;
        int i5;
        int i6;
        int i7;
        int i8;
        boolean z;
        int i9;
        Bitmap bitmap;
        int i10;
        int i11;
        int i12;
        float[] fArr;
        boolean z2;
        int[] iArr2;
        int i13;
        int i14 = i;
        try {
            float fMiniPct = miniPct(str3 + "X", str.equals("gem") ? 26.6f : 65.5f);
            float fMiniPct2 = miniPct(str3 + "Y", str.equals("gem") ? 8.5f : 26.6f);
            float fMiniPct3 = miniPct(str3 + "W", str.equals("gem") ? 49.0f : 16.7f);
            float fMiniPct4 = miniPct(str3 + "H", str.equals("gem") ? 58.5f : 30.0f);
            float f = i14;
            int iClamp = clamp(Math.round((fMiniPct * f) / 100.0f), 0, i14 - 1);
            float f2 = i2;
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
                int[] iArr3 = null;
                int i15 = 6;
                int i16 = 5;
                float[] fArr2 = {0.3f, 0.4f, 0.52f, 0.66f, 0.82f, 1.0f};
                double d = 1.0E9d;
                i5 = -1;
                i6 = -1;
                double d2 = 1.0E9d;
                int i17 = 0;
                i7 = 0;
                i8 = 0;
                while (i17 < i15) {
                    float f3 = fArr2[i17];
                    int iMax = Math.max(i16, Math.round(bitmapCreateScaledBitmap.getWidth() * f3));
                    int iMax2 = Math.max(i16, Math.round(bitmapCreateScaledBitmap.getHeight() * f3));
                    if (iMax > iClamp3 - iClamp) {
                        i9 = iClamp4;
                        bitmap = bitmapCreateScaledBitmap;
                        i10 = iClamp3;
                        i11 = iClamp;
                        i12 = iClamp2;
                        fArr = fArr2;
                        z2 = true;
                    } else if (iMax2 > iClamp4 - iClamp2) {
                        i9 = iClamp4;
                        bitmap = bitmapCreateScaledBitmap;
                        i10 = iClamp3;
                        i11 = iClamp;
                        i12 = iClamp2;
                        fArr = fArr2;
                        z2 = true;
                    } else {
                        Bitmap bitmapCreateScaledBitmap2 = Bitmap.createScaledBitmap(bitmapCreateScaledBitmap, iMax, iMax2, true);
                        int[] iArr4 = new int[iMax * iMax2];
                        bitmapCreateScaledBitmap2.getPixels(iArr4, 0, iMax, 0, 0, iMax, iMax2);
                        if (bitmapCreateScaledBitmap2 != bitmapCreateScaledBitmap) {
                            bitmapCreateScaledBitmap2.recycle();
                        }
                        bitmap = bitmapCreateScaledBitmap;
                        int iMax3 = Math.max(1, Math.max(iMax, iMax2) / 8);
                        int i18 = iClamp2;
                        while (true) {
                            iArr2 = iArr3;
                            if (i18 > iClamp4 - iMax2) {
                                break;
                            }
                            int i19 = iClamp;
                            while (true) {
                                i13 = iClamp4;
                                if (i19 <= iClamp3 - iMax) {
                                    int i20 = iClamp3;
                                    int i21 = iClamp;
                                    int i22 = 0;
                                    int i23 = 0;
                                    int i24 = 0;
                                    while (i22 < iMax2) {
                                        int i25 = i24;
                                        int iAbs = i23;
                                        int i26 = 0;
                                        while (i26 < iMax) {
                                            int i27 = iArr[((i18 + i22) * i14) + i19 + i26];
                                            int i28 = iClamp2;
                                            int i29 = iArr4[(i22 * iMax) + i26];
                                            iAbs += Math.abs(((i27 >> 16) & 255) - ((i29 >> 16) & 255)) + Math.abs(((i27 >> 8) & 255) - ((i29 >> 8) & 255)) + Math.abs((i27 & 255) - (i29 & 255));
                                            i25 += 3;
                                            i26 += iMax3;
                                            i14 = i;
                                            fArr2 = fArr2;
                                            iClamp2 = i28;
                                            iArr4 = iArr4;
                                            i7 = i7;
                                        }
                                        i22 += iMax3;
                                        i14 = i;
                                        i23 = iAbs;
                                        i24 = i25;
                                    }
                                    int i30 = iClamp2;
                                    float[] fArr3 = fArr2;
                                    int[] iArr5 = iArr4;
                                    int i31 = i7;
                                    double dMax = ((double) i23) / ((double) Math.max(1, i24));
                                    if (dMax < d) {
                                        i5 = i19;
                                        i6 = i18;
                                        i8 = iMax2;
                                        i7 = iMax;
                                        d2 = d;
                                        iArr2 = iArr5;
                                        d = dMax;
                                    } else {
                                        if (Math.hypot(i19 - i5, i18 - i6) > Math.max(iMax, iMax2) && dMax < d2) {
                                            d2 = dMax;
                                        }
                                        i7 = i31;
                                    }
                                    i19 += 6;
                                    i14 = i;
                                    iClamp4 = i13;
                                    iClamp3 = i20;
                                    iClamp = i21;
                                    fArr2 = fArr3;
                                    iClamp2 = i30;
                                    iArr4 = iArr5;
                                }
                            }
                            i18 += 6;
                            i14 = i;
                            iArr3 = iArr2;
                            iClamp4 = i13;
                            iClamp3 = iClamp3;
                        }
                        i9 = iClamp4;
                        i10 = iClamp3;
                        i11 = iClamp;
                        i12 = iClamp2;
                        fArr = fArr2;
                        z2 = true;
                        iArr3 = iArr2;
                    }
                    i17++;
                    i14 = i;
                    z3 = z2;
                    bitmapCreateScaledBitmap = bitmap;
                    iClamp4 = i9;
                    iClamp3 = i10;
                    iClamp = i11;
                    fArr2 = fArr;
                    iClamp2 = i12;
                    i15 = 6;
                    i16 = 5;
                }
                z = z3;
                if (iArr3 == null || d >= 38.0d || d2 - d <= 1.0d) {
                    z = false;
                }
                editor2 = editor;
            } catch (Exception e) {
                editor2 = editor;
            }
        } catch (Exception e2) {
            editor2 = editor;
        }
        try {
            editor2.putBoolean(str + "Found", z).putLong(str + "At", j);
            if (z) {
                editor2.putFloat(str + "X", (((i5 + (i7 * 0.5f)) * 2.0f) * 100.0f) / i3).putFloat(str + "Y", (((i6 + (i8 * 0.5f)) * 2.0f) * 100.0f) / i4);
            }
        } catch (Exception e3) {
            editor2.putBoolean(str + "Found", false);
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

    /* JADX WARN: Removed duplicated region for block: B:50:0x01b9  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void matchMinimapReference(java.lang.String r45, java.lang.String r46, java.lang.String r47, int[] r48, int r49, int r50, int r51, int r52, int r53, int r54, int r55, int r56, int r57, long r58, android.content.SharedPreferences.Editor r60, boolean r61) {
        /*
            Method dump skipped, instruction units count: 1550
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.diablombot.CaptureService.matchMinimapReference(java.lang.String, java.lang.String, java.lang.String, int[], int, int, int, int, int, int, int, int, int, long, android.content.SharedPreferences$Editor, boolean):void");
    }

    private Bitmap loadTemplate(String str, String str2) {
        try {
            if (str.equals("target") && str2.equals(this.targetTemplateUri)) {
                return this.targetTemplate;
            }
            if (str.equals("target2") && str2.equals(this.target2TemplateUri)) {
                return this.target2Template;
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
                } else if (str.equals("target2")) {
                    this.target2TemplateUri = str2;
                    this.target2Template = bitmapCreateScaledBitmap;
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
        DisplayManager.DisplayListener displayListener;
        this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).apply();
        DisplayManager displayManager = this.displayManager;
        if (displayManager != null && (displayListener = this.displayListener) != null) {
            try {
                displayManager.unregisterDisplayListener(displayListener);
            } catch (Exception e) {
            }
            this.displayListener = null;
        }
        VirtualDisplay virtualDisplay = this.display;
        if (virtualDisplay != null) {
            try {
                virtualDisplay.setSurface(null);
                this.display.release();
            } catch (Exception e2) {
            }
            this.display = null;
        }
        ImageReader imageReader = this.reader;
        if (imageReader != null) {
            try {
                imageReader.close();
            } catch (Exception e3) {
            }
            this.reader = null;
        }
        MediaProjection mediaProjection = this.projection;
        if (mediaProjection != null) {
            mediaProjection.stop();
        }
        HandlerThread handlerThread = this.thread;
        if (handlerThread != null) {
            handlerThread.quitSafely();
        }
        Bitmap bitmap = this.targetTemplate;
        if (bitmap != null) {
            bitmap.recycle();
        }
        Bitmap bitmap2 = this.target2Template;
        if (bitmap2 != null) {
            bitmap2.recycle();
        }
        Bitmap bitmap3 = this.navigateTemplate;
        if (bitmap3 != null) {
            bitmap3.recycle();
        }
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
