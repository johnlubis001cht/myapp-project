package com.diablombot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/* JADX INFO: loaded from: classes.dex */
public class MacroAccessibilityService extends AccessibilityService {
    private static final int EDGE_GRID_SIZE = 12;
    private final boolean[] attackInitialized;
    private int attackRoundSkillMask;
    private int attackSequenceIndex;
    private int attacksAtWaypoint;
    private float bestWaypointDistance;
    private final byte[][][] blockedMoveCount;
    private boolean busy;
    private boolean combatRandomMovePending;
    private int completedAttackSkillRounds;
    private boolean edgeAvoidingMove;
    private final Handler handler;
    private float joystickAxisX;
    private float joystickAxisY;
    private long lastCombatNudgeAt;
    private int lastIssuedJoystickHeading;
    private float lastJoystickMoveX;
    private float lastJoystickMoveY;
    private long lastMinimapArrivalScanAt;
    private long lastMinimapMoveScanAt;
    private String lastPicker;
    private int lastRandomDirectionIndex;
    private float lastRandomDirectionX;
    private float lastRandomDirectionY;
    private int lastRandomExploreDirection;
    private final boolean[] learnedMoveHeading;
    private final float[] learnedMoveHeadingX;
    private final float[] learnedMoveHeadingY;
    private long learningNextSpotAt;
    private String loadedLearningMap;
    private boolean lostTargetReturning;
    private View mainTab;
    private BroadcastReceiver mainTabReceiver;
    private TextView miniActions;
    private MiniMapView miniMapView;
    private boolean miniMinimized;
    private Button miniStartButton;
    private TextView miniState;
    private View miniTab;
    private TextView miniTargetStatus;
    private View miniWindow;
    private int miniWindowX;
    private int miniWindowY;
    private WindowManager miniWm;
    private int minimapArrivalConfirmations;
    private long minimapEnemyClearSince;
    private long minimapMoveFeedbackDelay;
    private boolean minimapMovePending;
    private long minimapMoveStartScanAt;
    private float minimapMoveStartTargetDistance;
    private float minimapMoveStartTargetX;
    private float minimapMoveStartTargetY;
    private View minimapOutline;
    private float minimapRecoveryBaseTargetDistance;
    private boolean minimapReturnEnemyPause;
    private boolean minimapReturning;
    private float minimapSteeringRotation;
    private boolean minimapTargetReached;
    private long minimapTrackingWaitSince;
    private final Random movementRandom;
    private long navigateStationarySince;
    private float navigateStationaryX;
    private float navigateStationaryY;
    private final long[] nextAttack;
    private final long[] nextOther;
    private long nextRandomMoveAt;
    private final boolean[] otherInitialized;
    private int otherSequenceIndex;
    private int pendingRandomDirection;
    private boolean pendingTargetRecoveryStep;
    private Picker picker;
    private SharedPreferences prefs;
    private int progressWaypoint;
    private final int[] randomDirectionBag;
    private int randomDirectionBagIndex;
    private int randomExploreDirection;
    private final int[] randomExploreDirectionBag;
    private int randomExploreDirectionBagIndex;
    private long randomExploreUntil;
    private boolean randomExploreWaitingAtBoundary;
    private float randomMapX;
    private float randomMapY;
    private long randomMoveIssuedAt;
    private boolean randomMovePending;
    private boolean randomMoveStartNavigateValid;
    private float randomMoveStartNavigateX;
    private float randomMoveStartNavigateY;
    private float randomMoveStartX;
    private float randomMoveStartY;
    private final List<RandomStep> randomMoves;
    private long randomReturnAt;
    private boolean randomReturning;
    private int randomStallCount;
    private float randomStartX;
    private float randomStartY;
    private boolean repeatedMoveRecoveryPending;
    private int returnMoveIndex;
    private long returnStatusUnchangedSince;
    private int routeDirection;
    private int routeIndex;
    private boolean routeStallRecovery;
    private int sameJoystickMoveCount;
    private int skillCountWaypointIndex;
    private long targetLastSeenThisRunAt;
    private boolean targetRecoveryExhausted;
    private final ArrayList<RandomStep> targetRecoveryMoves;
    private final Runnable tick;
    private String trackedReturnStatus;
    private final byte[][][] visitedMoveCount;
    private boolean wasRunning;
    private boolean waypointMovePending;
    private long waypointPauseUntil;
    private long waypointProgressAt;
    private int waypointTapCount;
    private int waypointTapIndex;
    private boolean waypointWaiting;
    private int wrongXDirectionCount;
    private int wrongYDirectionCount;

    private class MiniMapView extends View {
        private String loadedMap;
        private Bitmap mapBitmap;
        private final Paint paint;
        private boolean playerSmoothing;
        private float rawPlayerX;
        private float rawPlayerY;
        private long smoothNavigateSampleAt;
        private long smoothPlayerAt;
        private String smoothPlayerMap;
        private float smoothPlayerX;
        private float smoothPlayerY;
        private float smoothVelocityX;
        private float smoothVelocityY;
        final /* synthetic */ MacroAccessibilityService this$0;

        MiniMapView(MacroAccessibilityService r4) {
            this.this$0 = r4;
            super(r4);
            this.paint = new Paint(1);
            this.loadedMap = "";
            this.smoothPlayerX = Float.NaN;
            this.smoothPlayerY = Float.NaN;
            this.rawPlayerX = Float.NaN;
            this.rawPlayerY = Float.NaN;
            this.smoothVelocityX = 0.0f;
            this.smoothVelocityY = 0.0f;
            this.smoothPlayerAt = 0;
            this.smoothNavigateSampleAt = 0;
            this.smoothPlayerMap = "";
            this.playerSmoothing = false;
            setMap(MacroAccessibilityService.access$900(r4).getString("macroMap", "Sw-Moonlit"));
        }

        private void setMap(String r2) {
            if (r2.equals(this.loadedMap) == false) goto L5;
            return;
        L5:
            this.loadedMap = r2;
            if ("Sw-Glade".equals(r2) == false) goto L9;
            String r22 = "maps/sw-glade.jpg";
        L31:
            InputStream r23 = this.this$0.getAssets().open(r22);     // Catch: Exception -> L24
            this.mapBitmap = BitmapFactory.decodeStream(r23);     // Catch: Throwable -> L17
            if (r23 == null) goto L33;
            r23.close();     // Catch: Exception -> L24
            return;
        L33:
            return;
        L17:
            th = move-exception;
            if (r23 != null) goto L27;
        L23:
            throw th;     // Catch: Exception -> L24
        L27:
            r23.close();     // Catch: Throwable -> L21
        L21:
            th = move-exception;
            th.addSuppressed(th);     // Catch: Exception -> L24
        L25:
            this.mapBitmap = null;
            return;
        L9:
            if ("Sw-Wicker".equals(r2) == false) goto L11;
            r22 = "maps/sw-wicker.jpg";
            goto L31
        L11:
            r22 = "maps/sw-moonlit.jpg";
            goto L31
        }

        private String calibrationKey(String r4) {
            return "macroPlayer" + r4 + "_" + MacroAccessibilityService.access$900(this.this$0).getString("macroMap", "Sw-Moonlit");
        }

        private boolean navigateFresh() {
            long r0 = System.currentTimeMillis();
            if (MacroAccessibilityService.access$900(this.this$0).getBoolean("returnNavigateFound", false) == true) goto L5;
            return false;
        L5:
            if ((r0 - MacroAccessibilityService.access$900(this.this$0).getLong("returnReferenceScanAt", 0)) < 1800) goto L7;
            return false;
        L7:
            if ((r0 - MacroAccessibilityService.access$900(this.this$0).getLong("returnNavigateAt", 0)) >= 1800) goto L12;
            return true;
        L12:
            return false;
        }

        private boolean playerPointVisible() {
            return true;
        }

        private float[] playerMapPosition() {
            float r0 = MacroAccessibilityService.access$900(this.this$0).getFloat(calibrationKey("MapX"), 0.5f);
            float r1 = MacroAccessibilityService.access$900(this.this$0).getFloat(calibrationKey("MapY"), 0.5f);
            if (playerPointVisible() == false) goto L6;
            float r3 = MacroAccessibilityService.access$3000(this.this$0, "miniX", "76");
            float r6 = MacroAccessibilityService.access$3000(this.this$0, "miniY", "0");
            float r7 = Math.max(0.1f, MacroAccessibilityService.access$3000(this.this$0, "miniW", "15.3"));
            float r8 = Math.max(0.1f, MacroAccessibilityService.access$3000(this.this$0, "miniH", "21"));
            float r32 = MacroAccessibilityService.access$3300(this.this$0, (MacroAccessibilityService.access$900(this.this$0).getFloat("returnNavigateX", 50.0f) - r3) / r7, 0.0f, 1.0f);
            float r62 = MacroAccessibilityService.access$3300(this.this$0, (MacroAccessibilityService.access$900(this.this$0).getFloat("returnNavigateY", 50.0f) - r6) / r8, 0.0f, 1.0f);
            float r72 = MacroAccessibilityService.access$900(this.this$0).getFloat(calibrationKey("ScaleX"), 1.0f);
            float r82 = MacroAccessibilityService.access$900(this.this$0).getFloat(calibrationKey("ScaleY"), 1.0f);
            r0 = r0 - ((r32 - MacroAccessibilityService.access$900(this.this$0).getFloat(calibrationKey("NavX"), 0.5f)) * r72);
            r1 = r1 - ((r62 - MacroAccessibilityService.access$900(this.this$0).getFloat(calibrationKey("NavY"), 0.5f)) * r82);
        L6:
            return new float[]{MacroAccessibilityService.access$3300(this.this$0, r0, 0.0f, 1.0f), MacroAccessibilityService.access$3300(this.this$0, r1, 0.0f, 1.0f)};
        }

        private float[] smoothPlayerMapPosition(float r11, float r12, long r13) {
            long r0 = System.currentTimeMillis();
            String r2 = MacroAccessibilityService.access$900(this.this$0).getString("macroMap", "Sw-Moonlit");
            if (r2.equals(this.smoothPlayerMap) == true) goto L5;
        L18:
            this.smoothPlayerMap = r2;
            this.rawPlayerX = r11;
            this.smoothPlayerX = r11;
            this.rawPlayerY = r12;
            this.smoothPlayerY = r12;
            this.smoothVelocityY = 0.0f;
            this.smoothVelocityX = 0.0f;
            this.smoothPlayerAt = r0;
            this.smoothNavigateSampleAt = r13;
        L20:
            if (Math.hypot(r11 - this.smoothPlayerX, r12 - this.smoothPlayerY) <= 8.0E-4d) goto L22;
            boolean r112 = true;
        L23:
            this.playerSmoothing = r112;
            if (this.playerSmoothing == false) goto L26;
            long r02 = 16;
        L27:
            postInvalidateDelayed(r02);
            return new float[]{this.smoothPlayerX, this.smoothPlayerY};
        L26:
            r02 = 32;
            goto L27
        L22:
            r112 = false;
            goto L23
        L5:
            if (Float.isNaN(this.smoothPlayerX) == true) goto L18;
            if (Float.isNaN(this.smoothPlayerY) == true) goto L18;
            float r22 = Math.max(0.008f, Math.min(0.1f, (r0 - this.smoothPlayerAt) / 1000.0f));
            if (r13 > this.smoothNavigateSampleAt) goto L12;
        L17:
            float r132 = (Math.abs(this.smoothVelocityX) * 2.8f) + 0.55f;
            float r5 = 1.0f / ((1.0f / ((((Math.abs(this.smoothVelocityY) * 2.8f) + 0.55f) * 6.28318f) * r22)) + 1.0f);
            this.smoothPlayerX += (1.0f / ((1.0f / ((r132 * 6.28318f) * r22)) + 1.0f)) * (r11 - this.smoothPlayerX);
            this.smoothPlayerY += r5 * (r12 - this.smoothPlayerY);
            this.smoothPlayerAt = r0;
            goto L20
        L12:
            if (r13 <= 0) goto L17;
            if (this.smoothNavigateSampleAt <= 0) goto L16;
            float r3 = Math.max(0.05f, Math.min(1.0f, (r13 - this.smoothNavigateSampleAt) / 1000.0f));
            float r4 = 1.0f / ((1.0f / (9.42477f * r3)) + 1.0f);
            float r6 = (r11 - this.rawPlayerX) / r3;
            float r7 = (r12 - this.rawPlayerY) / r3;
            this.smoothVelocityX += (r6 - this.smoothVelocityX) * r4;
            this.smoothVelocityY += r4 * (r7 - this.smoothVelocityY);
        L16:
            this.rawPlayerX = r11;
            this.rawPlayerY = r12;
            this.smoothNavigateSampleAt = r13;
            goto L17
        }

        private void drawWaypointTrail(Canvas r19, float r20, float r21, float r22) {
            if (MacroAccessibilityService.access$900(this.this$0).getBoolean("randomMode", false) == false) goto L5;
            return;
        L5:
            String r0 = MacroAccessibilityService.access$900(this.this$0).getString("waypointTrail", "");
            if (r0.isEmpty() == false) goto L8;
            return;
        L8:
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(r22);
            this.paint.setColor(Color.rgb(60, 225, 255));
            String[] r3 = r0.split(";");
            int r5 = r3.length;
            float r12 = -1.0f;
            float r13 = -1.0f;
            int r14 = 0;
        L10:
            if (r14 >= r5) goto L26;
            String[] r6 = r3[r14].split(",");
            if (r6.length != 2) goto L24;
            float r16 = MacroAccessibilityService.access$3500(this.this$0, Float.parseFloat(r6[0]), r20);     // Catch: Exception -> L20
            float r17 = MacroAccessibilityService.access$3600(this.this$0, Float.parseFloat(r6[1]), r21);     // Catch: Exception -> L20
            if (r12 < 0.0f) goto L19;
            r19.drawLine(r12, r13, r16, r17, this.paint);     // Catch: Exception -> L20
        L19:
            r12 = r16;
            r13 = r17;
        L24:
            r14 = r14 + 1;
            goto L10
        L26:
            if (r12 < 0.0f) goto L28;
            this.paint.setStyle(Paint.Style.FILL);
            r19.drawCircle(r12, r13, 1.8f * r22, this.paint);
        L28:
            this.paint.setStyle(Paint.Style.FILL);
        }

        private void drawMonsterLocations(Canvas r11, float r12, float r13) {
            if (MacroAccessibilityService.access$900(this.this$0).getBoolean("learnMap", true) == true) goto L5;
            return;
        L5:
            String r0 = MacroAccessibilityService.access$900(this.this$0).getString(MacroAccessibilityService.access$3700(this.this$0, "monsters"), "");
            if (r0.isEmpty() == false) goto L8;
            return;
        L8:
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(MacroAccessibilityService.access$3100(this.this$0, 2.0f));
            this.paint.setColor(Color.rgb(255, 145, 35));
            String[] r02 = r0.split(";");
            int r1 = r02.length;
            int r5 = 0;
        L9:
            if (r5 >= r1) goto L18;
            String[] r6 = r02[r5].split(",");
            if (r6.length != 2) goto L17;
            float r7 = MacroAccessibilityService.access$3500(this.this$0, Float.parseFloat(r6[0]), r12);     // Catch: Exception -> L15
            float r62 = MacroAccessibilityService.access$3600(this.this$0, Float.parseFloat(r6[1]), r13);     // Catch: Exception -> L15
            r11.drawCircle(r7, r62, MacroAccessibilityService.access$3100(this.this$0, 7.0f), this.paint);     // Catch: Exception -> L15
            this.paint.setStyle(Paint.Style.FILL);     // Catch: Exception -> L15
            r11.drawCircle(r7, r62, MacroAccessibilityService.access$3100(this.this$0, 2.0f), this.paint);     // Catch: Exception -> L15
            this.paint.setStyle(Paint.Style.STROKE);     // Catch: Exception -> L15
        L17:
            r5 = r5 + 1;
            goto L9
        L18:
            this.paint.setStyle(Paint.Style.FILL);
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r14v0 */
        /* JADX WARN: Type inference failed for: r14v1, types: [boolean] */
        /* JADX WARN: Type inference failed for: r14v16 */
        @Override // android.view.View
        protected void onDraw(Canvas r23) {
            super.onDraw(r23);
            float r9 = getWidth();
            float r10 = getHeight();
            String r0 = MacroAccessibilityService.access$900(this.this$0).getString("macroMap", "Sw-Moonlit");
            if (r0.equals(this.loadedMap) == true) goto L5;
            setMap(r0);
        L5:
            float r12 = 0.0f;
            ?? r14 = 0;
            if (this.mapBitmap == null) goto L8;
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setAlpha(255);
            this.paint.setColor(-1);
            r23.drawBitmap(this.mapBitmap, null, new RectF(0.0f, 0.0f, r9, r10), this.paint);
            this.paint.setColor(Color.argb(42, 0, 0, 0));
            r23.drawRect(0.0f, 0.0f, r9, r10, this.paint);
        L9:
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(MacroAccessibilityService.access$3100(this.this$0, 1.0f));
            this.paint.setColor(Color.rgb(44, 62, 72));
            char r15 = 1;
            int r02 = 1;
        L11:
            if (r02 >= 10) goto L13;
            float r6 = r02;
            float r5 = (r9 * r6) / 10.0f;
            r23.drawLine(r5, 0.0f, r5, r10, this.paint);
            float r62 = (r10 * r6) / 10.0f;
            r23.drawLine(0.0f, r62, r9, r62, this.paint);
            r02 = r02 + 1;
            goto L11
        L13:
            this.paint.setStyle(Paint.Style.FILL);
            char r11 = 0;
            MacroAccessibilityService.access$3800(this.this$0, r23, this.paint, r9, r10, MacroAccessibilityService.access$3100(this.this$0, 3.0f));
            drawWaypointTrail(r23, r9, r10, MacroAccessibilityService.access$3100(this.this$0, 3.0f));
            drawMonsterLocations(r23, r9, r10);
            String r03 = MacroAccessibilityService.access$900(this.this$0).getString("waypoints", "");
            if (r03.isEmpty() == false) goto L16;
            String[] r04 = new String[0];
        L17:
            String[] r7 = r04;
            int r63 = MacroAccessibilityService.access$900(this.this$0).getInt("currentWaypoint", -1);
            int r52 = r7.length;
            float r17 = -1.0f;
            float r18 = -1.0f;
            int r3 = 0;
            int r4 = 0;
        L18:
            if (r4 >= r52) goto L70;
            String[] r2 = r7[r4].split(",");
            if (r2.length == 2) goto L80;
            int r142 = r3;
            int r152 = r4;
            int r19 = r52;
            String[] r21 = r7;
            float r20 = r10;
            int r102 = r63;
            char r64 = r11;
        L68:
            r3 = r142;
        L69:
            r4 = r152 + 1;
            r11 = r64;
            r63 = r102;
            r52 = r19;
            r10 = r20;
            r7 = r21;
            r12 = 0.0f;
            r14 = 0;
            r15 = 1;
            goto L18
        L80:
            float r05 = MacroAccessibilityService.access$3500(this.this$0, Float.parseFloat(r2[r14]), r9);     // Catch: Exception -> L66
            float r13 = MacroAccessibilityService.access$3600(this.this$0, Float.parseFloat(r2[r15]), r10);     // Catch: Exception -> L66
            if (r17 >= r12) goto L78;
            r142 = r3;
            r152 = r4;
            r19 = r52;
            r21 = r7;
            r20 = r10;
            r102 = r63;
        L45:
            this.paint.setStyle(Paint.Style.FILL);     // Catch: Exception -> L63
            Paint r22 = this.paint;     // Catch: Exception -> L63
            if (r142 != r102) goto L51;
            if (MacroAccessibilityService.access$900(this.this$0).getBoolean("running", false) == false) goto L51;
            int r32 = -256;
        L55:
            r22.setColor(r32);     // Catch: Exception -> L61
            r23.drawCircle(r05, r13, MacroAccessibilityService.access$3100(this.this$0, 8.0f), this.paint);     // Catch: Exception -> L61
            this.paint.setColor(-16777216);     // Catch: Exception -> L61
            this.paint.setTextSize(MacroAccessibilityService.access$3100(this.this$0, 10.0f));     // Catch: Exception -> L61
            r3 = r142 + 1;     // Catch: Exception -> L61
            r64 = 0;
            r23.drawText(String.valueOf(r3), r05 - MacroAccessibilityService.access$3100(this.this$0, 3.0f), MacroAccessibilityService.access$3100(this.this$0, 3.0f) + r13, this.paint);     // Catch: Exception -> L59
            r17 = r05;
            r18 = r13;
        L51:
            if (r142 == 0) goto L74;
            r32 = Color.rgb(245, 168, 75);     // Catch: Exception -> L61
            goto L55
        L74:
            r32 = Color.rgb(105, 168, 255);     // Catch: Exception -> L61
        L65:
            r64 = 0;
            goto L68
        L78:
            this.paint.setStyle(Paint.Style.STROKE);     // Catch: Exception -> L42
            Paint r24 = this.paint;     // Catch: Exception -> L42
            if (MacroAccessibilityService.access$900(this.this$0).getBoolean("running", r14) == false) goto L33;
            int r112 = Color.rgb(55, 235, 190);     // Catch: Exception -> L30
        L34:
            r24.setColor(r112);     // Catch: Exception -> L42
            Paint r25 = this.paint;     // Catch: Exception -> L42
            if (MacroAccessibilityService.access$900(this.this$0).getBoolean("running", false) == true) goto L37;
            float r113 = MacroAccessibilityService.access$3100(this.this$0, 2.0f);     // Catch: Exception -> L42
        L39:
            r25.setStrokeWidth(r113);     // Catch: Exception -> L42
            r142 = r3;
            r152 = r4;
            r19 = r52;
            r20 = r10;
            r102 = r63;
            r21 = r7;
            r23.drawLine(r17, r18, r05, r13, this.paint);     // Catch: Exception -> L63
            goto L45
        L37:
            r113 = MacroAccessibilityService.access$3100(this.this$0, 3.0f);     // Catch: Exception -> L30
        L31:
            r142 = r3;
            r152 = r4;
            r19 = r52;
            r21 = r7;
            r20 = r10;
            r102 = r63;
            goto L65
        L33:
            r112 = Color.rgb(73, 198, 166);     // Catch: Exception -> L42
        L43:
            r142 = r3;
            r152 = r4;
            r19 = r52;
            r21 = r7;
            r20 = r10;
            r102 = r63;
        L67:
            r142 = r3;
            r152 = r4;
            r19 = r52;
            r21 = r7;
            r20 = r10;
            r102 = r63;
            r64 = r11;
            goto L68
        L70:
            float[] r06 = playerMapPosition();
            float[] r07 = smoothPlayerMapPosition(r06[0], r06[1], MacroAccessibilityService.access$900(this.this$0).getLong("returnNavigateAt", 0));
            float r26 = r07[0] * r9;
            float r08 = r07[1] * r10;
            if (playerPointVisible() == false) goto L90;
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(MacroAccessibilityService.access$3100(this.this$0, 2.0f));
            this.paint.setColor(-1);
            r23.drawCircle(r26, r08, MacroAccessibilityService.access$3100(this.this$0, 10.0f), this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(-16711681);
            r23.drawCircle(r26, r08, MacroAccessibilityService.access$3100(this.this$0, 6.0f), this.paint);
            this.paint.setColor(-1);
            this.paint.setTextSize(MacroAccessibilityService.access$3100(this.this$0, 10.0f));
            this.paint.setTextAlign(Paint.Align.CENTER);
            r23.drawText("PLAYER", r26, r08 + MacroAccessibilityService.access$3100(this.this$0, 22.0f), this.paint);
            this.paint.setTextAlign(Paint.Align.LEFT);
            return;
        L90:
            return;
        L16:
            r04 = r03.split(";");
            goto L17
        L8:
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(Color.rgb(20, 30, 37));
            r23.drawRect(0.0f, 0.0f, r9, r10, this.paint);
            goto L9
        }
    }

    private class Picker extends View {
        float downX;
        float downY;
        int originX;
        int originY;
        final Paint paint;
        final String target;
        final /* synthetic */ MacroAccessibilityService this$0;

        Picker(MacroAccessibilityService r2, final String r3) {
            this.this$0 = r2;
            super(r2);
            this.paint = new Paint(1);
            this.target = r3;
            setOnTouchListener(new MacroAccessibilityService$Picker$$ExternalSyntheticLambda0(this, r3));
        }

        /* JADX INFO: renamed from: lambda$new$0$com-diablombot-MacroAccessibilityService$Picker, reason: not valid java name */
        /* synthetic */ boolean m10lambda$new$0$comdiablombotMacroAccessibilityService$Picker(String r11, View r12, MotionEvent r13) {
            WindowManager.LayoutParams r122 = (WindowManager.LayoutParams) getLayoutParams();
            WindowManager r0 = (WindowManager) this.this$0.getSystemService("window");
            if (r13.getAction() != 0) goto L7;
            this.downX = r13.getRawX();
            this.downY = r13.getRawY();
            this.originX = r122.x;
            this.originY = r122.y;
            return true;
        L7:
            if (r13.getAction() != 2) goto L18;
            int[] r1 = MacroAccessibilityService.access$3900(this.this$0);
            int r4 = r1[0];
            int r14 = r1[1];
            if (r11.equals("minimapBox") == false) goto L11;
            r122.x = Math.round(MacroAccessibilityService.access$3300(this.this$0, (this.originX + r13.getRawX()) - this.downX, 0.0f, Math.max(0, r4 - getWidth())));
            int r112 = Math.round(MacroAccessibilityService.access$3300(this.this$0, (this.originY + r13.getRawY()) - this.downY, 0.0f, Math.max(0, r14 - getHeight())));
        L12:
            r122.y = r112;
            r0.updateViewLayout(this, r122);     // Catch: Exception -> L15
        L16:
            return true;
        L11:
            float r113 = MacroAccessibilityService.access$3300(this.this$0, ((this.originX + r13.getRawX()) - this.downX) + (getWidth() / 2.0f), 0.0f, Math.max(0, r4 - 1));
            float r132 = MacroAccessibilityService.access$3300(this.this$0, ((this.originY + r13.getRawY()) - this.downY) + (getHeight() / 2.0f), 0.0f, Math.max(0, r14 - 1));
            r122.x = Math.round(r113 - (getWidth() / 2.0f));
            r112 = Math.round(r132 - (getHeight() / 2.0f));
            goto L12
        L18:
            if (r13.getAction() != 1) goto L51;
            int[] r123 = MacroAccessibilityService.access$3900(this.this$0);
            int r133 = r123[0];
            int r124 = r123[1];
            if (r11.equals("minimapBox") == false) goto L34;
            WindowManager.LayoutParams r114 = (WindowManager.LayoutParams) getLayoutParams();
            int r02 = MacroAccessibilityService.access$4000(this.this$0);
            float r5 = MacroAccessibilityService.access$3300(this.this$0, (r114.x * 100.0f) / Math.max(1, r133), 0.0f, 100.0f);
            float r6 = (getWidth() * 100.0f) / Math.max(1, r133);
            float r134 = (getHeight() * 100.0f) / Math.max(1, r124);
            SharedPreferences.Editor r115 = MacroAccessibilityService.access$900(this.this$0).edit().putFloat("miniX_rot" + r02, r5).putFloat("miniY_rot" + r02, MacroAccessibilityService.access$3300(this.this$0, (r114.y * 100.0f) / Math.max(1, r124), 0.0f, 100.0f)).putFloat("miniW_rot" + r02, r6).putFloat("miniH_rot" + r02, r134).putInt("miniBoxCalibratedRotation", r02);
            if (r02 != 1) goto L25;
            String r125 = "landscape_left";
        L30:
            SharedPreferences.Editor r116 = r115.putString("miniBoxOrientation", r125);
        L31:
            r116.putString("picker", "").apply();
        L32:
            MacroAccessibilityService.access$4102(this.this$0, "");
            MacroAccessibilityService.access$4200(this.this$0);
            return true;
        L25:
            if (r02 != 3) goto L27;
            r125 = "landscape_right";
            goto L30
        L27:
            if (r02 != 2) goto L29;
            r125 = "portrait_upside_down";
            goto L30
        L29:
            r125 = "portrait";
            goto L30
        L34:
            getLocationOnScreen(new int[2]);
            float r42 = r0[0] + (getWidth() / 2.0f);
            float r135 = MacroAccessibilityService.access$3300(this.this$0, (r42 * 100.0f) / Math.max(1, r133 - 1), 0.0f, 100.0f);
            float r126 = MacroAccessibilityService.access$3300(this.this$0, ((r0[1] + (getHeight() / 2.0f)) * 100.0f) / Math.max(1, r124 - 1), 0.0f, 100.0f);
            if (r11.equals("playerScreenAnchor") == false) goto L39;
            SharedPreferences.Editor r117 = MacroAccessibilityService.access$900(this.this$0).edit().putFloat("returnPlayerScreenX", r135).putFloat("returnPlayerScreenY", r126);
            String r127 = "returnPlayerScreenAnchorSet";
        L37:
            r116 = r117.putBoolean(r127, true);
            goto L31
        L39:
            if (r11.equals("playerMinimapAnchor") == false) goto L41;
            float r118 = MacroAccessibilityService.access$3000(this.this$0, "miniX", "76");
            float r03 = MacroAccessibilityService.access$3000(this.this$0, "miniY", "0");
            r117 = MacroAccessibilityService.access$900(this.this$0).edit().putFloat("returnPlayerAnchorX", MacroAccessibilityService.access$3300(this.this$0, (r135 - r118) / Math.max(1.0f, MacroAccessibilityService.access$3000(this.this$0, "miniW", "15.3")), 0.0f, 1.0f)).putFloat("returnPlayerAnchorY", MacroAccessibilityService.access$3300(this.this$0, (r126 - r03) / Math.max(1.0f, MacroAccessibilityService.access$3000(this.this$0, "miniH", "21")), 0.0f, 1.0f)).putBoolean("returnPlayerAnchorSet", true);
            r127 = "returnUsePlayerAnchor";
            goto L37
        L41:
            SharedPreferences.Editor r128 = MacroAccessibilityService.access$900(this.this$0).edit().putString(MacroAccessibilityService.access$4300(this.this$0, r11, true), String.valueOf(r135)).putString(MacroAccessibilityService.access$4300(this.this$0, r11, false), String.valueOf(r126)).putString("pickerUpdated", r11).putString("picker", "");
            if (r11.equals("health") == false) goto L45;
            r128.putBoolean("healthPointSet", true).putBoolean("healthColorSampled", false).putBoolean("sampleHealth", true).putLong("sampleHealthAt", System.currentTimeMillis() + 250);
        L45:
            if (r11.equals("returnTargetArea") == false) goto L48;
            r128.putBoolean("returnTargetAreaSet", true);
        L48:
            if (r11.equals("returnNavigateArea") == false) goto L50;
            r128.putBoolean("returnNavigateAreaSet", true);
        L50:
            r128.apply();
            goto L32
        L51:
            return true;
        }

        @Override // android.view.View
        protected void onDraw(Canvas r23) {
            super.onDraw(r23);
            float r9 = getWidth() / 2.0f;
            float r10 = getHeight() / 2.0f;
            if (this.target.equals("minimapBox") == false) goto L7;
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(Color.argb(28, 150, 255, 110));
            r23.drawRect(0.0f, 0.0f, getWidth(), getHeight(), this.paint);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(MacroAccessibilityService.access$3100(this.this$0, 3.0f));
            this.paint.setColor(Color.rgb(150, 255, 110));
            r23.drawRect(MacroAccessibilityService.access$3100(this.this$0, 2.0f), MacroAccessibilityService.access$3100(this.this$0, 2.0f), getWidth() - MacroAccessibilityService.access$3100(this.this$0, 2.0f), getHeight() - MacroAccessibilityService.access$3100(this.this$0, 2.0f), this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setTextAlign(Paint.Align.CENTER);
            this.paint.setTextSize(MacroAccessibilityService.access$3100(this.this$0, 12.0f));
            this.paint.setColor(-1);
            r23.drawText("DRAG MINIMAP BOX", r9, r10, this.paint);
            return;
        L7:
            if (this.target.equals("playerMinimapAnchor") == false) goto L10;
            float r11 = MacroAccessibilityService.access$3100(this.this$0, 8.0f);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeCap(Paint.Cap.SQUARE);
            this.paint.setStrokeWidth(MacroAccessibilityService.access$3100(this.this$0, 4.0f));
            this.paint.setColor(-16777216);
            float r12 = r9 - r11;
            float r13 = r9 + r11;
            r23.drawLine(r12, r10, r13, r10, this.paint);
            float r15 = r10 - r11;
            float r112 = r11 + r10;
            r23.drawLine(r9, r15, r9, r112, this.paint);
            this.paint.setStrokeWidth(MacroAccessibilityService.access$3100(this.this$0, 2.0f));
            this.paint.setColor(-256);
            r23.drawLine(r12, r10, r13, r10, this.paint);
            r23.drawLine(r9, r15, r9, r112, this.paint);
            return;
        L10:
            this.paint.setStyle(Paint.Style.FILL);
            if (this.target.equals("health") == false) goto L14;
            this.paint.setColor(-16777216);
            r23.drawCircle(r9, r10, MacroAccessibilityService.access$3100(this.this$0, 13.0f), this.paint);
            this.paint.setColor(-1);
            r23.drawCircle(r9, r10, MacroAccessibilityService.access$3100(this.this$0, 9.0f), this.paint);
            this.paint.setColor(Color.rgb(255, 45, 45));
            r23.drawCircle(r9, r10, MacroAccessibilityService.access$3100(this.this$0, 6.0f), this.paint);
            Object r152 = "playerScreenAnchor";
            int r8 = -16777216;
        L30:
            this.paint.setColor(r8);
            this.paint.setTextAlign(Paint.Align.CENTER);
            this.paint.setTextSize(MacroAccessibilityService.access$3100(this.this$0, 10.0f));
            if (this.target.equals(r152) == false) goto L33;
            String r1 = "PLAYER X";
        L34:
            r23.drawText(r1, r9, MacroAccessibilityService.access$3100(this.this$0, 31.0f) + r10, this.paint);
            this.paint.setColor(-1);
            r23.drawText(r1, r9, r10 + MacroAccessibilityService.access$3100(this.this$0, 30.0f), this.paint);
            return;
        L33:
            r1 = this.target.toUpperCase(Locale.US);
            goto L34
        L14:
            if (this.target.equals("playerScreenAnchor") == false) goto L16;
            int r14 = MacroAccessibilityService.access$3100(this.this$0, 30.0f);
        L17:
            float r16 = r14;
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeCap(Paint.Cap.SQUARE);
            Paint r2 = this.paint;
            MacroAccessibilityService r4 = this.this$0;
            if (this.target.equals("playerScreenAnchor") == false) goto L20;
            float r5 = 14.0f;
        L21:
            r2.setStrokeWidth(MacroAccessibilityService.access$3100(r4, r5));
            this.paint.setColor(-16777216);
            float r17 = r9 - r16;
            float r18 = r10 - r16;
            float r19 = r9 + r16;
            float r20 = r10 + r16;
            r152 = "playerScreenAnchor";
            r8 = -16777216;
            r23.drawLine(r17, r18, r19, r20, this.paint);
            r23.drawLine(r17, r20, r19, r18, this.paint);
            Paint r110 = this.paint;
            MacroAccessibilityService r22 = this.this$0;
            if (this.target.equals(r152) == false) goto L24;
            float r3 = 8.0f;
        L25:
            r110.setStrokeWidth(MacroAccessibilityService.access$3100(r22, r3));
            Paint r111 = this.paint;
            if (this.target.equals(r152) == false) goto L28;
            int r142 = -256;
        L29:
            r111.setColor(r142);
            r23.drawLine(r17, r18, r19, r20, this.paint);
            r23.drawLine(r17, r20, r19, r18, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(-1);
            r23.drawCircle(r9, r10, MacroAccessibilityService.access$3100(this.this$0, 3.0f), this.paint);
            goto L30
        L28:
            r142 = Color.rgb(255, 45, 45);
            goto L29
        L24:
            r3 = 6.0f;
            goto L25
        L20:
            r5 = 11.0f;
            goto L21
        L16:
            r14 = MacroAccessibilityService.access$3100(this.this$0, 22.0f);
            goto L17
        }
    }

    private static class Point {
        final float x;
        final float y;

        Point(float r1, float r2) {
            this.x = r1;
            this.y = r2;
        }
    }

    private static class RandomStep {
        final long duration;
        final float dx;
        final float dy;
        final float joystickRadius;
        final float mapStep;

        RandomStep(float r1, float r2, float r3, float r4, long r5) {
            this.dx = r1;
            this.dy = r2;
            this.joystickRadius = r3;
            this.mapStep = r4;
            this.duration = r5;
        }
    }

    public MacroAccessibilityService() {
        this.handler = new Handler(Looper.getMainLooper());
        this.nextAttack = new long[6];
        this.nextOther = new long[6];
        this.attackInitialized = new boolean[6];
        this.otherInitialized = new boolean[6];
        this.attackSequenceIndex = 0;
        this.otherSequenceIndex = 0;
        this.attackRoundSkillMask = 0;
        this.completedAttackSkillRounds = 0;
        this.combatRandomMovePending = false;
        this.repeatedMoveRecoveryPending = false;
        this.lastIssuedJoystickHeading = -1;
        this.sameJoystickMoveCount = 0;
        this.wasRunning = false;
        this.busy = false;
        this.routeIndex = 0;
        this.skillCountWaypointIndex = -1;
        this.attacksAtWaypoint = 0;
        this.waypointTapCount = 0;
        this.waypointTapIndex = -1;
        this.waypointMovePending = false;
        this.waypointWaiting = false;
        this.routeDirection = 1;
        this.waypointPauseUntil = 0;
        this.nextRandomMoveAt = 0;
        this.randomMapX = 0.5f;
        this.randomMapY = 0.5f;
        this.randomStartX = 0.5f;
        this.randomStartY = 0.5f;
        this.randomReturnAt = 0;
        this.randomReturning = false;
        this.minimapReturning = false;
        this.minimapTargetReached = false;
        this.minimapReturnEnemyPause = false;
        this.minimapEnemyClearSince = 0;
        this.minimapTrackingWaitSince = 0;
        this.minimapArrivalConfirmations = 0;
        this.lastMinimapArrivalScanAt = 0;
        this.lastMinimapMoveScanAt = 0;
        this.minimapMoveStartScanAt = 0;
        this.minimapMovePending = false;
        this.minimapMoveFeedbackDelay = 430;
        this.minimapSteeringRotation = 0.0f;
        this.minimapMoveStartTargetDistance = 0.0f;
        this.minimapMoveStartTargetX = 50.0f;
        this.minimapMoveStartTargetY = 50.0f;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.randomMovePending = false;
        this.randomMoveStartX = 0.5f;
        this.randomMoveStartY = 0.5f;
        this.lastRandomDirectionX = 0.0f;
        this.lastRandomDirectionY = 0.0f;
        this.randomMoveStartNavigateX = Float.NaN;
        this.randomMoveStartNavigateY = Float.NaN;
        this.randomMoveStartNavigateValid = false;
        this.randomMoveIssuedAt = 0;
        this.randomStallCount = 0;
        this.wrongXDirectionCount = 0;
        this.wrongYDirectionCount = 0;
        this.blockedMoveCount = (byte[][][]) Array.newInstance(Byte.TYPE, new int[]{EDGE_GRID_SIZE, EDGE_GRID_SIZE, 8});
        this.visitedMoveCount = (byte[][][]) Array.newInstance(Byte.TYPE, new int[]{EDGE_GRID_SIZE, EDGE_GRID_SIZE, 8});
        this.learnedMoveHeadingX = new float[8];
        this.learnedMoveHeadingY = new float[8];
        this.learnedMoveHeading = new boolean[8];
        this.pendingRandomDirection = -1;
        this.loadedLearningMap = "";
        this.learningNextSpotAt = 0;
        this.lastCombatNudgeAt = 0;
        this.edgeAvoidingMove = false;
        this.navigateStationarySince = 0;
        this.navigateStationaryX = Float.NaN;
        this.navigateStationaryY = Float.NaN;
        this.returnMoveIndex = -1;
        this.targetRecoveryMoves = new ArrayList();
        this.targetLastSeenThisRunAt = 0;
        this.returnStatusUnchangedSince = 0;
        this.trackedReturnStatus = "";
        this.lostTargetReturning = false;
        this.targetRecoveryExhausted = false;
        this.pendingTargetRecoveryStep = false;
        this.routeStallRecovery = false;
        this.randomMoves = new ArrayList();
        this.movementRandom = new Random();
        this.randomDirectionBag = new int[8];
        this.randomDirectionBagIndex = 8;
        this.lastRandomDirectionIndex = -1;
        this.randomExploreUntil = 0;
        this.randomExploreWaitingAtBoundary = false;
        this.randomExploreDirection = -1;
        this.lastRandomExploreDirection = -1;
        this.randomExploreDirectionBagIndex = 8;
        this.randomExploreDirectionBag = new int[8];
        this.joystickAxisX = 1.0f;
        this.joystickAxisY = 1.0f;
        this.lastJoystickMoveX = 0.0f;
        this.lastJoystickMoveY = 0.0f;
        this.waypointProgressAt = 0;
        this.bestWaypointDistance = Float.MAX_VALUE;
        this.progressWaypoint = -1;
        this.lastPicker = "";
        this.miniMinimized = false;
        this.miniWindowX = -1;
        this.miniWindowY = -1;
        this.tick = new AnonymousClass1(this);
    }

    static /* synthetic */ void access$000(MacroAccessibilityService r0) {
        r0.step();
    }

    static /* synthetic */ void access$100(MacroAccessibilityService r0) {
        r0.updateMainTab();
    }

    static /* synthetic */ float access$1000(MacroAccessibilityService r0, String r1, float r2) {
        return r0.parse(r1, r2);
    }

    static /* synthetic */ int access$1102(MacroAccessibilityService r0, int r1) {
        r0.attackSequenceIndex = r1;
        return r1;
    }

    static /* synthetic */ long[] access$1200(MacroAccessibilityService r0) {
        return r0.nextAttack;
    }

    static /* synthetic */ float access$1300(MacroAccessibilityService r0, String r1) {
        return r0.delay(r1);
    }

    static /* synthetic */ boolean[] access$1400(MacroAccessibilityService r0) {
        return r0.attackInitialized;
    }

    static /* synthetic */ int access$1500(MacroAccessibilityService r0) {
        return r0.enabledAttackSkillMask();
    }

    static /* synthetic */ int access$1600(MacroAccessibilityService r0) {
        return r0.attackRoundSkillMask;
    }

    static /* synthetic */ int access$1602(MacroAccessibilityService r0, int r1) {
        r0.attackRoundSkillMask = r1;
        return r1;
    }

    static /* synthetic */ int access$1676(MacroAccessibilityService r1, int r2) {
        int r22 = r2 | r1.attackRoundSkillMask;
        r1.attackRoundSkillMask = r22;
        return r22;
    }

    static /* synthetic */ int access$1700(MacroAccessibilityService r0) {
        return r0.completedAttackSkillRounds;
    }

    static /* synthetic */ int access$1702(MacroAccessibilityService r0, int r1) {
        r0.completedAttackSkillRounds = r1;
        return r1;
    }

    static /* synthetic */ int access$1708(MacroAccessibilityService r2) {
        int r0 = r2.completedAttackSkillRounds;
        r2.completedAttackSkillRounds = r0 + 1;
        return r0;
    }

    static /* synthetic */ boolean access$1802(MacroAccessibilityService r0, boolean r1) {
        r0.combatRandomMovePending = r1;
        return r1;
    }

    static /* synthetic */ int access$1900(MacroAccessibilityService r0) {
        return r0.skillCountWaypointIndex;
    }

    static /* synthetic */ int access$1902(MacroAccessibilityService r0, int r1) {
        r0.skillCountWaypointIndex = r1;
        return r1;
    }

    static /* synthetic */ int access$2000(MacroAccessibilityService r0) {
        return r0.routeIndex;
    }

    static /* synthetic */ int access$202(MacroAccessibilityService r0, int r1) {
        r0.otherSequenceIndex = r1;
        return r1;
    }

    static /* synthetic */ int access$2100(MacroAccessibilityService r0) {
        return r0.attacksAtWaypoint;
    }

    static /* synthetic */ int access$2102(MacroAccessibilityService r0, int r1) {
        r0.attacksAtWaypoint = r1;
        return r1;
    }

    static /* synthetic */ int access$2108(MacroAccessibilityService r2) {
        int r0 = r2.attacksAtWaypoint;
        r2.attacksAtWaypoint = r0 + 1;
        return r0;
    }

    static /* synthetic */ List access$2200(MacroAccessibilityService r0, String r1) {
        return r0.parsePoints(r1);
    }

    static /* synthetic */ boolean access$2300(MacroAccessibilityService r0, List r1, boolean r2, boolean r3, long r4) {
        return r0.advanceWaypoint(r1, r2, r3, r4);
    }

    static /* synthetic */ int access$2400(MacroAccessibilityService r0) {
        return r0.waypointTapCount;
    }

    static /* synthetic */ int access$2402(MacroAccessibilityService r0, int r1) {
        r0.waypointTapCount = r1;
        return r1;
    }

    static /* synthetic */ int access$2408(MacroAccessibilityService r2) {
        int r0 = r2.waypointTapCount;
        r2.waypointTapCount = r0 + 1;
        return r0;
    }

    static /* synthetic */ int access$2500(MacroAccessibilityService r0) {
        return r0.waypointTapIndex;
    }

    static /* synthetic */ int access$2502(MacroAccessibilityService r0, int r1) {
        r0.waypointTapIndex = r1;
        return r1;
    }

    static /* synthetic */ boolean access$2600(MacroAccessibilityService r0) {
        return r0.waypointMovePending;
    }

    static /* synthetic */ boolean access$2602(MacroAccessibilityService r0, boolean r1) {
        r0.waypointMovePending = r1;
        return r1;
    }

    static /* synthetic */ boolean access$2702(MacroAccessibilityService r0, boolean r1) {
        r0.waypointWaiting = r1;
        return r1;
    }

    static /* synthetic */ long access$2802(MacroAccessibilityService r0, long r1) {
        r0.waypointPauseUntil = r1;
        return r1;
    }

    static /* synthetic */ void access$2900(MacroAccessibilityService r0) {
        r0.discardPendingTargetRecoveryMove();
    }

    static /* synthetic */ long[] access$300(MacroAccessibilityService r0) {
        return r0.nextOther;
    }

    static /* synthetic */ float access$3000(MacroAccessibilityService r0, String r1, String r2) {
        return r0.miniPct(r1, r2);
    }

    static /* synthetic */ int access$3100(MacroAccessibilityService r0, float r1) {
        return r0.dp(r1);
    }

    static /* synthetic */ boolean access$3200(MacroAccessibilityService r0) {
        return r0.minimapReturning;
    }

    static /* synthetic */ float access$3300(MacroAccessibilityService r0, float r1, float r2, float r3) {
        return r0.clamp(r1, r2, r3);
    }

    static /* synthetic */ void access$3400(MacroAccessibilityService r0, Canvas r1, float r2, float r3, int r4, Paint r5) {
        r0.drawMinimapMarker(r1, r2, r3, r4, r5);
    }

    static /* synthetic */ float access$3500(MacroAccessibilityService r0, float r1, float r2) {
        return r0.mapViewX(r1, r2);
    }

    static /* synthetic */ float access$3600(MacroAccessibilityService r0, float r1, float r2) {
        return r0.mapViewY(r1, r2);
    }

    static /* synthetic */ String access$3700(MacroAccessibilityService r0, String r1) {
        return r0.learningKey(r1);
    }

    static /* synthetic */ void access$3800(MacroAccessibilityService r0, Canvas r1, Paint r2, float r3, float r4, float r5) {
        r0.drawRandomTrail(r1, r2, r3, r4, r5);
    }

    static /* synthetic */ int[] access$3900(MacroAccessibilityService r0) {
        return r0.realScreenSize();
    }

    static /* synthetic */ long access$400(MacroAccessibilityService r0, String r1, float r2) {
        return r0.interval(r1, r2);
    }

    static /* synthetic */ int access$4000(MacroAccessibilityService r0) {
        return r0.displayRotation();
    }

    static /* synthetic */ String access$4102(MacroAccessibilityService r0, String r1) {
        r0.lastPicker = r1;
        return r1;
    }

    static /* synthetic */ void access$4200(MacroAccessibilityService r0) {
        r0.removePicker();
    }

    static /* synthetic */ String access$4300(MacroAccessibilityService r0, String r1, boolean r2) {
        return r0.pickerKey(r1, r2);
    }

    static /* synthetic */ boolean access$502(MacroAccessibilityService r0, boolean r1) {
        r0.busy = r1;
        return r1;
    }

    static /* synthetic */ Runnable access$600(MacroAccessibilityService r0) {
        return r0.tick;
    }

    static /* synthetic */ Handler access$700(MacroAccessibilityService r0) {
        return r0.handler;
    }

    static /* synthetic */ boolean[] access$800(MacroAccessibilityService r0) {
        return r0.otherInitialized;
    }

    static /* synthetic */ SharedPreferences access$900(MacroAccessibilityService r0) {
        return r0.prefs;
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onServiceConnected() {
        this.prefs = getSharedPreferences("macro", 0);
        this.mainTabReceiver = new AnonymousClass2(this);
        IntentFilter r0 = new IntentFilter("com.diablombot.SHOW_MAIN_TAB");
        if (Build.VERSION.SDK_INT < 33) goto L5;
        registerReceiver(this.mainTabReceiver, r0, 4);
    L6:
        this.handler.post(this.tick);
        return;
    L5:
        registerReceiver(this.mainTabReceiver, r0);
        goto L6
    }

    @Override // android.app.Service, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration r6) {
        super.onConfigurationChanged(r6);
        refreshMinimapOverlay();
        if (this.miniMapView == null) goto L6;
        this.miniMapView.postInvalidate();
    L6:
        if (this.miniWindow != null) goto L8;
        return;
    L8:
        if (this.miniWm == null) goto L17;
        WindowManager.LayoutParams r62 = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
        int r0 = getResources().getDisplayMetrics().widthPixels;
        int r1 = getResources().getDisplayMetrics().heightPixels;
        r62.x = (int) clamp(r62.x, 0.0f, Math.max(0, r0 - this.miniWindow.getWidth()));
        r62.y = (int) clamp(r62.y, 0.0f, Math.max(0, r1 - this.miniWindow.getHeight()));
        this.miniWm.updateViewLayout(this.miniWindow, r62);     // Catch: Exception -> L12
        return;
    L13:
        return;
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onAccessibilityEvent(AccessibilityEvent r1) {
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
        stopMacro();
    }

    @Override // android.accessibilityservice.AccessibilityService
    protected boolean onKeyEvent(KeyEvent r4) {
        if (r4.getKeyCode() != 25) goto L13;
        if (r4.getAction() != 0) goto L13;
        if (this.prefs == null) goto L13;
        if (this.prefs.getBoolean("running", false) == false) goto L13;
        stopBotKeepMini();
        return true;
    L13:
        return super.onKeyEvent(r4);
    }

    private void step() {
        if (this.prefs != null) goto L5;
        return;
    L5:
        updateMainTab();
        String r9 = "";
        if (this.prefs.getBoolean("running", false) == true) goto L21;
        if (this.prefs.getBoolean("mapTracking", false) == false) goto L10;
        updateMinimapOutline();
    L11:
        updatePicker();
        if (this.wasRunning == false) goto L14;
        clearSkillIndicators();
        this.prefs.edit().putString("botState", "BOT STOPPED").putString("returnFlow", "").putLong("returnNextAt", 0).putInt("currentWaypoint", -1).apply();
    L14:
        this.wasRunning = false;
        if (this.prefs.getBoolean("miniHiddenByUser", false) == false) goto L17;
        removeMiniWindow();
    L18:
        this.handler.postDelayed(this.tick, 350);
        return;
    L17:
        updateMiniWindow();
        goto L18
    L10:
        removeMinimapOutline();
        goto L11
    L21:
        if (this.wasRunning == true) goto L38;
        resetTimers();
        this.routeIndex = 0;
        this.routeDirection = 1;
        this.waypointTapCount = 0;
        this.waypointTapIndex = 0;
        this.waypointMovePending = false;
        this.waypointWaiting = false;
        this.waypointPauseUntil = 0;
        this.nextRandomMoveAt = 0;
        if (this.prefs.getBoolean("randomMode", false) == false) goto L26;
    L24:
        float r0 = this.prefs.getFloat("playerX", 0.5f);
    L28:
        this.randomMapX = r0;
        this.randomStartX = r0;
        if (this.prefs.getBoolean("randomMode", false) == false) goto L32;
    L30:
        float r02 = this.prefs.getFloat("playerY", 0.5f);
    L34:
        this.randomMapY = r02;
        this.randomStartY = r02;
        this.randomReturnAt = 0;
        this.randomExploreUntil = 0;
        this.randomExploreWaitingAtBoundary = false;
        this.randomExploreDirection = -1;
        this.lastRandomExploreDirection = -1;
        this.randomExploreDirectionBagIndex = 8;
        this.randomReturning = false;
        this.minimapReturning = false;
        this.minimapTargetReached = false;
        this.lostTargetReturning = false;
        this.targetRecoveryExhausted = false;
        this.pendingTargetRecoveryStep = false;
        this.routeStallRecovery = false;
        this.trackedReturnStatus = "";
        this.returnStatusUnchangedSince = 0;
        this.targetLastSeenThisRunAt = 0;
        this.targetRecoveryMoves.clear();
        this.minimapArrivalConfirmations = 0;
        this.minimapReturnEnemyPause = false;
        this.minimapEnemyClearSince = 0;
        this.minimapTrackingWaitSince = 0;
        this.lastMinimapArrivalScanAt = 0;
        this.lastMinimapMoveScanAt = 0;
        this.minimapMoveStartScanAt = 0;
        this.minimapMovePending = false;
        this.minimapSteeringRotation = this.prefs.getFloat("minimapSteeringRotation_rot" + displayRotation(), 0.0f);
        this.randomMovePending = false;
        this.randomStallCount = 0;
        this.attackRoundSkillMask = 0;
        this.completedAttackSkillRounds = 0;
        this.combatRandomMovePending = false;
        this.repeatedMoveRecoveryPending = false;
        this.lastIssuedJoystickHeading = -1;
        this.sameJoystickMoveCount = 0;
        this.navigateStationarySince = 0;
        this.navigateStationaryY = Float.NaN;
        this.navigateStationaryX = Float.NaN;
        this.lastRandomDirectionY = 0.0f;
        this.lastRandomDirectionX = 0.0f;
        this.returnMoveIndex = -1;
        this.randomMoves.clear();
        this.randomDirectionBagIndex = 8;
        this.lastRandomDirectionIndex = -1;
        this.joystickAxisY = 1.0f;
        this.joystickAxisX = 1.0f;
        this.waypointProgressAt = 0;
        this.bestWaypointDistance = Float.MAX_VALUE;
        this.progressWaypoint = -1;
        this.wasRunning = true;
        this.miniMinimized = false;
        removeMiniTab();
        if (this.prefs.getBoolean("randomMode", false) == false) goto L37;
        resetRandomTrailAtPlayer(this.randomStartX, this.randomStartY);
    L37:
        this.prefs.edit().putBoolean("miniHiddenByUser", false).putBoolean("minimapTargetReached", false).putInt("currentWaypoint", this.routeIndex).putString("botState", "ROUTE ACTIVE").apply();
        goto L38
    L32:
        if (this.prefs.getBoolean("macroOriginReady", false) == false) goto L30;
        r02 = this.prefs.getFloat("macroOriginY", 0.5f);
        goto L34
    L26:
        if (this.prefs.getBoolean("macroOriginReady", false) == false) goto L24;
        r0 = this.prefs.getFloat("macroOriginX", 0.5f);
    L38:
        updateMiniWindow();
        updateMinimapOutline();
        updatePicker();
        if (this.busy == false) goto L41;
        return;
    L41:
        int r2 = getResources().getDisplayMetrics().widthPixels;
        int r1 = getResources().getDisplayMetrics().heightPixels;
        GestureDescription.Builder r03 = new GestureDescription.Builder();
        List<Point> r15 = parsePoints(this.prefs.getString("waypoints", ""));
        boolean r6 = this.prefs.getBoolean("playerValid", false);
        long r22 = System.currentTimeMillis() - this.prefs.getLong("playerAt", 0);
        if (r6 == true) goto L44;
    L46:
        boolean r13 = false;
    L47:
        long r4 = System.currentTimeMillis();
        final boolean r29 = this.prefs.getBoolean("randomMode", false);
        if (this.prefs.getBoolean("learnMap", true) == false) goto L53;
        String r3 = this.prefs.getString("macroMap", "Sw-Moonlit");
        if (r3.equals(this.loadedLearningMap) == true) goto L53;
        loadMapLearning(r3);
    L53:
        if (this.prefs.getBoolean("returnEnabled", false) == false) goto L55;
        String r32 = "";
    L56:
        boolean r7 = !r32.isEmpty();
        if (r7 == false) goto L59;
        int r12 = r2;
        boolean r31 = r13;
        int r8 = r1;
    L80:
        if (r7 == false) goto L119;
        float r132 = r12;
        float r23 = (pct("returnMapx", "50") * r132) / 100.0f;
        boolean r34 = r7;
        float r72 = r8;
        float r14 = (pct("returnMapy", "50") * r72) / 100.0f;
        boolean r35 = r6;
        if (r32.equals("TAP_MAP") == false) goto L85;
        addScreenTap(r03, r23, r14);
        this.prefs.edit().putString("botState", "OPENING GAME MAP").apply();
        String r24 = "MAP";
        int r39 = r8;
        String r82 = "playerY";
        String r62 = "playerX";
        boolean r16 = true;
    L121:
        boolean r133 = r16;
        String r222 = r24;
        long r36 = this.prefs.getLong("captureScanAt", 0);
        if (r36 > 0) goto L124;
    L126:
        boolean r73 = false;
    L128:
        if (this.prefs.getBoolean("monster", false) == true) goto L130;
    L132:
        boolean r232 = false;
    L133:
        if (r232 == true) goto L137;
        boolean r33 = r133;
        String r362 = "botState";
        if ((r4 - this.prefs.getLong("monsterAt", 0)) <= 1200) goto L138;
        this.attackRoundSkillMask = 0;
        this.completedAttackSkillRounds = 0;
        this.combatRandomMovePending = false;
    L138:
        if (r232 == true) goto L140;
    L145:
        boolean r142 = this.prefs.getBoolean("returnEnabled", false);
        if (this.prefs.getBoolean("returnTargetFound", false) == false) goto L150;
        String r38 = r9;
        String r134 = "minimapTargetReached";
        if ((r4 - this.prefs.getLong("returnTargetAt", 0)) >= 1800) goto L151;
        boolean r92 = true;
    L152:
        if (r92 == false) goto L155;
        this.targetLastSeenThisRunAt = r4;
        this.targetRecoveryExhausted = false;
    L155:
        if (this.minimapReturning == false) goto L159;
        int r37 = r12;
        String r10 = r134;
        if (this.prefs.getLong("returnTargetAt", 0) <= 0) goto L160;
        boolean r17 = true;
    L161:
        if (r92 == true) goto L165;
        if (r17 == true) goto L165;
        boolean r122 = false;
    L166:
        boolean r40 = r33;
        if (this.prefs.getBoolean("returnNavigateFound", false) == false) goto L171;
        GestureDescription.Builder r135 = r03;
        boolean r41 = r17;
        if ((r4 - this.prefs.getLong("returnNavigateAt", 0)) >= 1800) goto L172;
        boolean r42 = true;
    L173:
        float r43 = miniPct("miniX", "76");
        float r44 = miniPct("miniY", "0");
        float r310 = Math.max(1.0f, miniPct("miniW", "15.3"));
        float r25 = Math.max(1.0f, miniPct("miniH", "21"));
        boolean r45 = r73;
        float r18 = this.prefs.getFloat("returnTargetX", 50.0f);
        float r152 = this.prefs.getFloat("returnTargetY", 50.0f);
        if (r31 == false) goto L178;
        boolean r47 = r122;
        GestureDescription.Builder r48 = r135;
        if ((r4 - this.prefs.getLong("playerAt", 0)) >= 1800) goto L179;
        boolean r74 = true;
    L180:
        boolean r04 = this.prefs.getBoolean("returnPlayerAnchorSet", false);
        if (r29 == false) goto L185;
        if (r142 == false) goto L185;
        boolean r49 = r92;
    L188:
        boolean r123 = true;
    L190:
        if (r123 == false) goto L194;
        float r05 = this.prefs.getFloat("returnPlayerAnchorX", 0.5f);
    L192:
        float r93 = 0.0f;
        float r136 = 1.0f;
        float r06 = clamp(r05, 0.0f, 1.0f);
        String r50 = r10;
    L193:
        float r102 = r06;
        if (r123 == false) goto L204;
        String r51 = r62;
        boolean r52 = r123;
        float r07 = this.prefs.getFloat("returnPlayerAnchorY", 0.5f);
    L203:
        float r08 = clamp(r07, r93, r136);
        float r53 = clamp((r18 - r43) / r310, r93, r136);
        float r54 = clamp((r152 - r44) / r25, r93, r136);
        int r137 = r37;
        float r63 = r137;
        float r09 = (r310 * r63) / 100.0f;
        String r372 = r82;
        int r94 = r39;
        float r83 = r94;
        int r55 = r94;
        float r95 = (r25 * r83) / 100.0f;
        float r392 = r63 * 0.5f;
        float r56 = r83 * 0.5f;
        boolean r60 = r74;
        float r138 = Math.max(1.0f, Math.min(r09, r95));
        float r103 = (float) Math.hypot(((r18 - (r43 + (r102 * r310))) * r63) / 100.0f, ((r152 - (r44 + (r08 * r25))) * r83) / 100.0f);
        float r104 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * r138) / 100.0f);
        float r84 = 0.025f * r138;
        float r75 = Math.max(1.0f, r104 - Math.max(dp(4.0f), r84));
        float r76 = Math.max(1.0f, Math.min(r104 * 0.75f, Math.max(dp(8.0f), r138 * 0.16f)));
        float r96 = 0.2f * r104;
        float r77 = r138 * 0.06f;
        float r85 = Math.max(dp(6.0f), Math.min(r96, r77));
        String r78 = this.prefs.getString("miningPhase", "IDLE");
        if (this.prefs.getBoolean("mineFound", false) == false) goto L214;
        String r71 = "miningPhase";
        float r139 = r104;
        if ((r4 - this.prefs.getLong("mineAt", 0)) >= 1800) goto L215;
        boolean r79 = true;
    L216:
        float r86 = this.prefs.getFloat("mineX", r18);
        float r97 = this.prefs.getFloat("mineY", r152);
        boolean r732 = r79;
        float r722 = r139;
        float r105 = clamp((r86 - r43) / r310, 0.0f, 1.0f);
        float r311 = clamp((r97 - r44) / r25, 0.0f, 1.0f);
        float r64 = (float) Math.hypot(((r86 - r18) * r63) / 100.0f, ((r97 - r152) * r83) / 100.0f);
        float r106 = (r105 - r102) * r09;
        float r710 = (r311 - r08) * r95;
        float r010 = (float) Math.hypot(r106, r710);
        if (this.prefs.getBoolean("autoMining", false) == false) goto L221;
        if (r142 == false) goto L221;
        if (r29 == false) goto L221;
        boolean r19 = true;
    L223:
        if (this.prefs.getLong("miningIgnoreUntil", 0) <= r4) goto L227;
        float r80 = r18;
        if (Math.hypot((r86 - this.prefs.getFloat("miningIgnoredMineX", -100.0f)) / r310, (r97 - this.prefs.getFloat("miningIgnoredMineY", -100.0f)) / r25) >= 0.07999999821186066d) goto L228;
        boolean r312 = true;
    L229:
        if (r19 == true) goto L231;
        String r1310 = r71;
        this.prefs.edit().putString(r1310, "IDLE").apply();
        String r711 = "IDLE";
    L232:
        if (r732 == true) goto L234;
    L236:
        boolean r65 = false;
    L237:
        if (r65 == true) goto L239;
    L241:
        boolean r143 = false;
    L242:
        if (r19 == false) goto L253;
        float r69 = r106;
        if (r711.equals("IDLE") == false) goto L254;
        if (r143 == false) goto L254;
        if (r232 == true) goto L254;
        if (r312 == true) goto L254;
        if (this.minimapReturning == false) goto L251;
        boolean r313 = false;
        this.minimapReturning = false;
        this.minimapArrivalConfirmations = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.randomMovePending = false;
        this.minimapMovePending = false;
    L252:
        String r107 = r50;
        String r144 = r362;
        this.prefs.edit().putBoolean(r107, r313).putString(r1310, "SEEK").putString(r144, "MINE FOUND · MOVING TO ORE").apply();
        r711 = "SEEK";
    L256:
        if (r711.equals("DIG") == false) goto L258;
    L263:
        boolean r314 = true;
    L264:
        String r363 = r711;
        long r81 = this.prefs.getLong("miningPhaseAt", r4);
        if (r314 == true) goto L267;
    L269:
        float r712 = r97;
        String r713 = r107;
        String r315 = r363;
    L271:
        if (r315.equals("SEEK") == false) goto L278;
        if (r65 == false) goto L278;
        if (r103 > r722) goto L278;
        if (this.minimapReturning == false) goto L278;
        this.minimapReturning = false;
        this.minimapArrivalConfirmations = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.randomMovePending = false;
        this.minimapMovePending = false;
    L278:
        if (r19 == true) goto L280;
    L285:
        boolean r66 = false;
    L286:
        if (r29 == false) goto L289;
        if (r142 == false) goto L289;
        boolean r153 = true;
    L290:
        boolean r782 = r19;
        if ((r4 - this.prefs.getLong("returnReferenceScanAt", 0)) >= 1800) goto L293;
        boolean r110 = true;
    L294:
        if (r52 == true) goto L299;
        if (r42 == true) goto L299;
        if (r60 == true) goto L299;
        boolean r98 = false;
    L300:
        if (r47 == false) goto L304;
        if (r98 == false) goto L304;
        if (r110 == false) goto L304;
        boolean r108 = true;
    L306:
        if (r315.equals("SEEK") == false) goto L312;
        if (r108 == false) goto L312;
        if (r732 == false) goto L312;
        if (r010 > r85) goto L312;
        this.prefs.edit().putFloat("miningIgnoredMineX", r86).putFloat("miningIgnoredMineY", r712).putLong("miningIgnoreUntil", 20000 + r4).putString(r1310, "DIG").putLong("miningPhaseAt", r4).putString(r144, "MINE REACHED · WAITING FOR PICKAXE").apply();
        r315 = "DIG";
    L312:
        if (r782 == true) goto L314;
    L320:
        boolean r714 = false;
    L321:
        if (r714 == false) goto L327;
        if (r34 == true) goto L327;
        if (this.minimapReturning == true) goto L327;
        if (r232 == true) goto L327;
        boolean r111 = true;
    L328:
        if (r111 == true) goto L330;
    L337:
        GestureDescription.Builder r26 = r48;
        if (r111 == true) goto L340;
    L357:
        boolean r252 = r98;
    L358:
        String r99 = r222;
    L360:
        if (r153 == true) goto L362;
    L388:
        GestureDescription.Builder r482 = r26;
    L389:
        String r223 = r99;
        this.navigateStationarySince = 0;
        this.navigateStationaryY = Float.NaN;
        this.navigateStationaryX = Float.NaN;
        boolean r262 = false;
    L390:
        if (r153 == false) goto L396;
        if (r108 == true) goto L396;
        if (r41 == true) goto L396;
        if (this.minimapTrackingWaitSince != 0) goto L397;
        this.minimapTrackingWaitSince = r4;
    L397:
        float r011 = (float) Math.hypot((r102 - this.randomStartX) * r09, (r08 - this.randomStartY) * r95);
        float r910 = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * r138) / 100.0f);
        if (r29 == false) goto L406;
        if (r142 == true) goto L406;
        if (this.randomReturning == true) goto L406;
        if (r60 == false) goto L406;
        if (r011 <= r910) goto L406;
        this.randomReturning = true;
        this.returnMoveIndex = this.randomMoves.size() - 1;
        this.randomStallCount = 0;
        this.nextRandomMoveAt = r4;
        this.prefs.edit().putString(r144, "RANDOM RADIUS EXCEEDED · RETURNING TO START").apply();
    L406:
        if (r153 == false) goto L462;
        if (r29 == false) goto L410;
        if (r47 == false) goto L410;
        boolean r112 = true;
    L411:
        if (r112 == true) goto L413;
    L420:
        String r87 = r713;
    L421:
        if (r112 == true) goto L423;
    L429:
        if (r108 == true) goto L431;
    L435:
        if (r108 == false) goto L446;
        if (this.minimapReturning == true) goto L446;
        if (r103 < r75) goto L446;
        if (r112 == true) goto L442;
    L444:
        this.minimapReturning = true;
        this.randomExploreWaitingAtBoundary = false;
        this.minimapTargetReached = false;
        this.minimapArrivalConfirmations = 0;
        this.randomStallCount = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.prefs.edit().putBoolean(r87, false).apply();
        goto L446
    L442:
        if (this.randomExploreUntil <= r4) goto L444;
        this.randomExploreWaitingAtBoundary = false;
        this.prefs.edit().putString(r144, "RADIUS EDGE · SURVEYING " + randomDirectionName(this.randomExploreDirection)).apply();
    L446:
        if (this.minimapReturning == false) goto L450;
        if (r232 == false) goto L450;
        this.minimapReturnEnemyPause = true;
        this.minimapEnemyClearSince = 0;
    L463:
        String r316 = r38;
        String r012 = this.prefs.getString(r144, r316);
        boolean r113 = r012.equals("RETURNING TOWARD MINIMAP TARGET");
        if (this.routeStallRecovery == true) goto L480;
        if (r153 == false) goto L480;
        if (this.minimapReturning == false) goto L480;
        if (r113 == false) goto L480;
        if (r012.equals(this.trackedReturnStatus) == true) goto L473;
        this.trackedReturnStatus = r012;
        this.returnStatusUnchangedSince = r4;
    L483:
        if (this.lostTargetReturning == false) goto L497;
        if (this.routeStallRecovery == true) goto L497;
        if (r49 == false) goto L497;
        this.lostTargetReturning = false;
        this.returnMoveIndex = -1;
        this.randomMovePending = false;
        this.minimapMovePending = false;
        this.pendingTargetRecoveryStep = false;
        this.targetRecoveryMoves.clear();
        if (r103 <= r722) goto L490;
        boolean r114 = true;
    L491:
        this.minimapReturning = r114;
        this.minimapArrivalConfirmations = 0;
        this.randomStallCount = 0;
        SharedPreferences.Editor r115 = this.prefs.edit().putBoolean(r87, false);
        if (this.minimapReturning == false) goto L494;
        String r013 = "TARGET DETECTED · RESUMING RETURN";
    L495:
        r115.putString(r144, r013).apply();
        goto L497
    L494:
        r013 = "TARGET DETECTED · RESUMING RANDOM MOVE";
        goto L495
    L490:
        r114 = false;
    L497:
        if (this.routeStallRecovery == true) goto L505;
        if (r153 == false) goto L505;
        if (r49 == true) goto L505;
        if (this.targetLastSeenThisRunAt <= 0) goto L505;
        if ((r4 - this.targetLastSeenThisRunAt) < 2800) goto L505;
        boolean r116 = true;
    L506:
        if (r116 == true) goto L508;
    L515:
        if (r34 == true) goto L529;
        if (r29 == true) goto L529;
        if (r15.isEmpty() == true) goto L529;
        if (this.waypointWaiting == false) goto L529;
        if (r4 < this.waypointPauseUntil) goto L528;
        this.waypointWaiting = false;
        float r852 = r80;
        float r162 = 100.0f;
        boolean r322 = r66;
        String r715 = r1310;
        float r1311 = r25;
        float r182 = r910;
        float r911 = r09;
        String r872 = r316;
        float r862 = r310;
        float r21 = r08;
        String r88 = r372;
        String r124 = r51;
        if (advanceWaypoint(r15, this.prefs.getBoolean("loop", true), false, r4) == false) goto L526;
        this.waypointTapCount = 0;
        this.waypointTapIndex = this.routeIndex;
        r4 = r4;
    L531:
        if (this.prefs.getLong("returnReferenceScanAt", 0) <= this.minimapMoveStartScanAt) goto L533;
        boolean r117 = true;
    L534:
        if (r29 == true) goto L536;
    L704:
        boolean r364 = r714;
    L705:
        float r772 = r911;
        boolean r317 = r108;
        String r512 = r124;
        float r422 = r1311;
        boolean r382 = r153;
        float r154 = 0.0f;
    L706:
        if (r29 == false) goto L1140;
        if (r34 == true) goto L1140;
        long r912 = (long) (Math.max(1.0f, parse(this.prefs.getString("randomDuration", "300"), 300.0f)) * 1000.0f);
        long r125 = (long) (Math.max(r154, parse(this.prefs.getString("randomDelay", "2"), 2.0f)) * 1000.0f);
        if (this.randomReturnAt != 0) goto L711;
        this.randomReturnAt = r4 + r912;
    L711:
        if (r142 == false) goto L714;
        this.randomReturning = false;
        this.randomReturnAt = r4 + r912;
    L718:
        float r352 = (pct("stickX", "28") * r63) / r162;
        float r373 = (pct("stickY", "84") * r83) / r162;
        if (this.lostTargetReturning == false) goto L753;
        if (r49 == false) goto L725;
        if (this.routeStallRecovery == true) goto L725;
        long r126 = r4;
        String r89 = r144;
        String r145 = r512;
        int r27 = r137;
        String r892 = r715;
        String r28 = r88;
        int r20 = -1;
    L1138:
        boolean r118 = r40;
    L1139:
        r40 = r118;
    L1152:
        if (r34 == true) goto L1179;
        if (r232 == true) goto L1179;
        if (r29 == true) goto L1179;
        if (r15.isEmpty() == true) goto L1179;
        if (r31 == false) goto L1179;
        if (this.routeIndex < r15.size()) goto L1161;
        int r014 = 0;
        this.routeIndex = 0;
    L1163:
        if (this.waypointTapIndex == this.routeIndex) goto L1166;
        this.waypointTapIndex = this.routeIndex;
        this.waypointTapCount = r014;
    L1166:
        if (this.skillCountWaypointIndex == this.routeIndex) goto L1169;
        this.skillCountWaypointIndex = this.routeIndex;
        this.attacksAtWaypoint = r014;
    L1169:
        if (this.waypointWaiting == false) goto L1171;
        List<Point> r913 = r15;
    L1180:
        boolean r119 = r40;
    L1181:
        int r015 = 0;
    L1183:
        if (r015 >= 6) goto L1198;
        String r210 = "a" + r015;
        if (r232 == true) goto L1191;
        if ((r126 - this.prefs.getLong("monsterAt", 0)) <= 1200) goto L1191;
        boolean r716 = false;
    L1193:
        this.attackInitialized[r015] = r716;
    L1195:
        if (this.prefs.getBoolean(r210 + "active", false) == false) goto L1197;
        this.prefs.edit().putBoolean(r210 + "active", false).apply();
    L1197:
        r015 = r015 + 1;
    L1191:
        r716 = false;
        if (this.prefs.getBoolean(r210 + "on", false) == true) goto L1195;
    L1198:
        if (r34 == true) goto L1201;
        if (r232 == false) goto L1201;
        int r109 = nextSequenceAction(true, r126, true);
    L1202:
        if (r109 < 0) goto L1204;
        String r146 = "a" + r109;
        addHold(r482, r146, r109, r27, r55, (long) (Math.max(0.05f, Math.min(30.0f, parse(this.prefs.getString(r146 + "hold", "1"), 1.0f))) * 1000.0f));
        this.prefs.edit().putBoolean(r146 + "active", true).putString("lastAction", "SKILL " + (r109 + 1)).putLong("lastActionAt", r126).apply();
        r119 = true;
    L1204:
        if (r119 == true) goto L1207;
        this.handler.postDelayed(this.tick, 180);
        return;
    L1207:
        this.busy = true;
        final String r211 = r223;
        final int r318 = r109;
        final boolean r5 = r382;
        final boolean r67 = r34;
        final List<Point> r717 = r913;
        if (dispatchGesture(r482.build(), new AnonymousClass4(this, r211, r318, r29, r5, r67, r717), this.handler) == true) goto L1228;
        discardPendingTargetRecoveryMove();
        if (r223.equals("MINE_DIG") == false) goto L1212;
        this.prefs.edit().putString(r892, "DIG").apply();
    L1212:
        this.waypointMovePending = false;
        this.busy = false;
        this.prefs.edit().putString(r89, "TOUCH INPUT REJECTED").apply();
        this.handler.postDelayed(this.tick, 250);
        return;
    L1228:
        return;
    L1201:
        r109 = r20;
        goto L1202
    L1171:
        float r016 = this.prefs.getFloat(r145, 0.5f);
        float r120 = this.prefs.getFloat(r28, 0.5f);
        float r212 = this.prefs.getFloat("macroOriginX", r016);
        float r319 = this.prefs.getFloat("macroOriginY", r120);
        r913 = r15;
        Point r46 = r913.get(this.routeIndex);
        float r213 = r46.x - r212;
        float r320 = r46.y - r319;
        float r410 = (float) Math.hypot(r46.x - r016, r46.y - r120);
        if (Math.hypot(r213, r320) >= 0.0020000000949949026d) goto L1178;
        this.waypointTapCount = 0;
        if (advanceWaypoint(r913, this.prefs.getBoolean("loop", true), false, r126) == false) goto L1176;
        this.waypointTapIndex = this.routeIndex;
        goto L1180
    L1176:
        this.handler.post(this.tick);
        return;
    L1178:
        addWaypointMove(r482, r213, r320, r410, r27, r55);
        this.waypointMovePending = true;
        this.prefs.edit().putInt("currentWaypoint", this.routeIndex).putString(r89, "JOYSTICK TO WAYPOINT " + (this.routeIndex + 1) + " · PUSH " + (this.waypointTapCount + 1) + "/" + Math.max(1, (int) parse(this.prefs.getString("waypointTapAmount", "10"), 10.0f))).apply();
        r119 = true;
        goto L1181
    L1161:
        r014 = 0;
    L1179:
        r913 = r15;
    L725:
        if (this.returnMoveIndex >= 0) goto L731;
        this.lostTargetReturning = false;
        this.targetRecoveryExhausted = !this.routeStallRecovery;
        this.targetRecoveryMoves.clear();
        if (this.routeStallRecovery == false) goto L729;
        this.routeStallRecovery = false;
        this.trackedReturnStatus = r872;
        this.returnStatusUnchangedSince = 0;
        this.prefs.edit().putString(r144, "ROUTE RECOVERY COMPLETE · RESUMING MINIMAP RETURN").apply();
        r126 = r4;
        r89 = r144;
        r145 = r512;
        r27 = r137;
        r892 = r715;
        r28 = r88;
        r20 = -1;
        goto L1138
    L729:
        this.prefs.edit().putString(r144, "ROUTE RETRACED · TARGET STILL MISSING · MOVEMENT PAUSED").apply();
        r126 = r4;
        r89 = r144;
        r145 = r512;
        r27 = r137;
        r892 = r715;
        r28 = r88;
        r20 = -1;
        goto L1138
    L731:
        if (r4 < this.nextRandomMoveAt) goto L749;
        ArrayList<RandomStep> r017 = this.targetRecoveryMoves;
        int r121 = this.returnMoveIndex;
        this.returnMoveIndex = r121 - 1;
        RandomStep r127 = r017.get(r121);
        String r272 = r144;
        long r1312 = r4;
        float r914 = r852;
        r892 = r715;
        addJoystickMove(r482, r352, r373, -r127.dx, -r127.dy, r127.joystickRadius, r127.duration, r137, r55);
        this.randomMovePending = true;
        this.minimapMovePending = this.routeStallRecovery;
        this.randomMoveIssuedAt = r1312;
        if (this.minimapReturning == false) goto L735;
        String r57 = r512;
        float r1010 = r102;
    L736:
        this.randomMoveStartX = r1010;
        if (this.minimapReturning == false) goto L739;
        float r018 = r21;
        String r411 = r88;
    L740:
        this.randomMoveStartY = r018;
        if (this.routeStallRecovery == false) goto L743;
        this.minimapMoveStartTargetDistance = r103;
        this.minimapMoveStartTargetX = r914;
        this.minimapMoveStartTargetY = r152;
        this.minimapMoveStartScanAt = this.prefs.getLong("returnReferenceScanAt", 0);
        this.lastMinimapMoveScanAt = this.minimapMoveStartScanAt;
        RandomStep r019 = r127;
        this.minimapMoveFeedbackDelay = r019.duration;
    L744:
        this.nextRandomMoveAt = (r019.duration + r1312) + 300;
        if (this.routeStallRecovery == true) goto L747;
        String r68 = r272;
        this.prefs.edit().putString(r68, "TARGET LOST · RETRACING ROUTE · " + (this.returnMoveIndex + 1) + " MOVES LEFT").apply();
    L748:
        r28 = r411;
        r89 = r68;
        r126 = r1312;
        r55 = r55;
        r27 = r137;
        r118 = true;
        r20 = -1;
        r145 = r57;
        goto L1139
    L747:
        r68 = r272;
        goto L748
    L743:
        r019 = r127;
        goto L744
    L739:
        r411 = r88;
        r018 = this.prefs.getFloat(r411, 0.5f);
        goto L740
    L735:
        r57 = r512;
        r1010 = this.prefs.getFloat(r57, 0.5f);
        goto L736
    L749:
        String r610 = r144;
        r892 = r715;
        long r1313 = r4;
        String r58 = r512;
        String r412 = r88;
        if (this.routeStallRecovery == true) goto L752;
        this.prefs.edit().putString(r610, "TARGET LOST · WAITING BEFORE ROUTE STEP").apply();
    L752:
        r28 = r412;
        r89 = r610;
        r126 = r1313;
        r55 = r55;
        r27 = r137;
        r20 = -1;
        r145 = r58;
        goto L1138
    L753:
        String r155 = r144;
        r892 = r715;
        float r020 = r852;
        String r718 = r872;
        long r1142 = r4;
        String r59 = r512;
        String r413 = r88;
        if (r364 == false) goto L760;
        if (r34 == true) goto L760;
        if (this.minimapReturning == true) goto L760;
        r28 = r413;
        r126 = r1142;
        r89 = r155;
        r55 = r55;
        r27 = r137;
        r20 = -1;
        r145 = r59;
    L760:
        if (this.combatRandomMovePending == false) goto L762;
    L765:
        if (r232 == false) goto L792;
        if (r29 == false) goto L792;
        if (r382 == false) goto L792;
        float r853 = r020;
        float r414 = r152;
        if (this.prefs.getBoolean("learnMap", true) == true) goto L771;
    L793:
        String r922 = r413;
        String r932 = r59;
        String r415 = r718;
        r55 = r55;
        int r510 = r137;
        float r611 = r138;
        float r128 = r102;
    L794:
        if (r382 == true) goto L796;
    L806:
        if (r382 == true) goto L808;
    L817:
        if (r322 == true) goto L819;
    L828:
        float r90 = r128;
    L829:
        int r592 = r510;
        float r632 = r611;
        int r129 = r55;
        String r021 = r922;
        if (r382 == true) goto L832;
    L916:
        long r214 = r1142;
        float r915 = r21;
        float r511 = r90;
        String r130 = r932;
        if (r232 == false) goto L938;
        if (r29 == false) goto L928;
        if (r382 == false) goto L928;
        if (this.minimapReturning == true) goto L928;
        if (r262 == false) goto L928;
        if ((r214 - this.lastCombatNudgeAt) < 2200) goto L928;
        if (r214 < this.nextRandomMoveAt) goto L928;
        boolean r416 = true;
    L929:
        if (r416 == false) goto L935;
        float r916 = this.prefs.getFloat(r130, 0.5f);
        float r612 = this.prefs.getFloat(r021, 0.5f);
        double r417 = this.movementRandom.nextInt(8) * 0.7853982f;
        float r1011 = (float) Math.cos(r417);
        float r917 = (float) Math.sin(r417);
        float r1210 = Math.max(dp(14.0f), Math.min((pct("randomRadius", "8") * Math.min(r592, r129)) / r162, Math.max(dp(18.0f), (Math.min(r96, r77) * Math.min(r592, r129)) / Math.max(1.0f, r632))));
        float r131 = (((r1210 * r632) / Math.max(1.0f, Math.min(r592, r129))) * 1.5f) + dp(5.0f);
        this.lastCombatNudgeAt = r214;
        if ((r131 + r103) < r75) goto L933;
        this.minimapReturning = true;
        this.minimapArrivalConfirmations = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.randomMovePending = false;
        this.minimapMovePending = false;
        this.prefs.edit().putBoolean(r87, false).putString(r155, "COMBAT STALL AT RADIUS · RETURNING TO TARGET").apply();
        int r593 = r592;
        r118 = r40;
        String r147 = r021;
        String r1032 = r130;
    L936:
        r55 = r129;
        r89 = r155;
        r27 = r593;
        r20 = -1;
        r126 = r214;
        r28 = r147;
        r145 = r1032;
        goto L1139
    L933:
        r1032 = r130;
        r593 = r592;
        r147 = r021;
        addJoystickMove(r482, r352, r373, r1011, r917, r1210, 520, r592, r129);
        this.randomMovePending = true;
        r214 = r214;
        this.randomMoveIssuedAt = r214;
        this.randomMoveStartX = r916;
        this.randomMoveStartY = r612;
        this.pendingRandomDirection = headingIndex(r1011 * this.joystickAxisX, r917 * this.joystickAxisY);
        this.nextRandomMoveAt = r214 + 1100;
        r155 = r155;
        this.prefs.edit().putString(r155, "COMBAT STALLED · SIDESTEP TO REPOSITION").apply();
        r118 = true;
        goto L936
    L935:
        r593 = r592;
        r1032 = r130;
        r147 = r021;
        this.prefs.edit().putString(r155, "MONSTER FOUND · ATTACKING").apply();
        r118 = r40;
    L928:
        r416 = false;
        goto L929
    L938:
        if (r29 == true) goto L940;
    L980:
        String r1052 = r415;
        float r1042 = r511;
        float r418 = r915;
        int r1082 = r592;
        String r513 = "8";
        int r552 = r129;
        String r882 = r021;
        String r1012 = r155;
        String r933 = r130;
        r126 = r214;
    L982:
        if (this.randomReturning == true) goto L984;
        float r156 = r418;
        int r282 = r552;
        float r148 = r1042;
        int r594 = r1082;
        r20 = -1;
        if (r382 == false) goto L1004;
        if (r49 == true) goto L1004;
        if (this.targetRecoveryExhausted == false) goto L1004;
        this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, r126 + 500);
        this.prefs.edit().putString(r1012, "TARGET LOST · WAITING FOR TARGET ON MINIMAP").apply();
        r89 = r1012;
        r55 = r282;
        r27 = r594;
        r28 = r882;
        r145 = r933;
    L1004:
        if (r382 == false) goto L1008;
        if (r47 == true) goto L1008;
        this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, r126 + 250);
        this.prefs.edit().putString(r1012, "WAITING FOR MINIMAP TARGET · RANDOM MOVE PAUSED").apply();
        r89 = r1012;
        r55 = r282;
        r27 = r594;
        r28 = r882;
        r145 = r933;
    L1008:
        if (r126 < this.nextRandomMoveAt) goto L1137;
        String r918 = r933;
        float r613 = this.prefs.getFloat(r918, 0.5f);
        String r719 = r882;
        float r810 = this.prefs.getFloat(r719, 0.5f);
        if (r382 == false) goto L1017;
        if (this.randomStallCount < 2) goto L1014;
    L1015:
        boolean r183 = true;
    L1018:
        if (r183 == false) goto L1022;
        int r022 = this.movementRandom.nextInt(8);
        this.edgeAvoidingMove = false;
        clearBlockedNeighborhood(gridCell(r613), gridCell(r810));
    L1020:
        int r215 = r022;
        this.pendingRandomDirection = r215;
        double r023 = ((double) r215) * 0.7853981633974483d;
        if (r382 == false) goto L1031;
        if (r183 == true) goto L1031;
        double r323 = 0.0d;
    L1032:
        double r324 = r023 + r323;
        String r572 = r513;
        float r321 = (float) Math.cos(r324);
        float r419 = (float) Math.sin(r324);
        if (r382 == false) goto L1037;
        if (r183 == true) goto L1037;
        double r024 = r023 + ((double) this.minimapSteeringRotation);
        r321 = ((float) Math.cos(r024)) / Math.max(0.1f, this.joystickAxisX);
        r419 = ((float) Math.sin(r024)) / Math.max(0.1f, this.joystickAxisY);
    L1037:
        if (r613 >= 0.12f) goto L1039;
        float r514 = 0.8f;
        r321 = Math.max(r321, 0.8f);
    L1043:
        if (r810 >= 0.12f) goto L1046;
        r419 = Math.max(r419, r514);
    L1048:
        float r025 = (float) Math.hypot(r321, r419);
        float r614 = r321 / r025;
        float r332 = r419 / r025;
        this.pendingRandomDirection = headingIndex(this.joystickAxisX * r614, this.joystickAxisY * r332);
        if (this.randomStallCount < 2) goto L1052;
        float r140 = Math.min(24.0f, (this.randomStallCount * 2.0f) + 12.0f);
    L1055:
        float r026 = clamp(Math.max(pct("randomRadius", r572), r140), 1.0f, 25.0f) / r162;
        float r141 = Math.min(r594, r282) * r026;
        if (this.randomStallCount < 2) goto L1058;
        int r720 = r215;
        long r216 = Math.min(1500, (this.randomStallCount * 100) + 900);
    L1062:
        if (r382 == false) goto L1064;
        r141 = Math.min(r141, (Math.min(r594, r282) / r632) * (0.4f * r722));
        long r402 = r216;
        float r217 = 1.0f;
        r026 = r141 / Math.max(1.0f, Math.min(r594, r282));
    L1065:
        float r163 = r026;
        float r283 = r141;
        float r325 = (r283 * r632) / Math.max(r217, Math.min(r594, r282));
        if (r382 == false) goto L1115;
        if (r47 == false) goto L1115;
        float r149 = (r53 - r148) * r772;
        float r157 = (r54 - r156) * r95;
        String r934 = r918;
        String r1072 = r1012;
        long r919 = r402;
        int r192 = r720;
        long r733 = r126;
        int r1211 = 8;
        int r1314 = r282;
        r27 = r594;
        if ((maxMoveInsideReturnRadius(r149, r157, r614, r332, r75) + 0.5f) >= r325) goto L1114;
        float[] r515 = new float[8];
        float[] r420 = new float[8];
        float[] r326 = new float[8];
        int[] r218 = new int[8];
        int r393 = this.movementRandom.nextInt(8);
        int r027 = 0;
        int r150 = 0;
    L1071:
        if (r150 >= r1211) goto L1098;
        float r4110 = r614;
        int r615 = (r393 + r150) % 8;
        int r553 = r1314;
        double r1212 = ((double) r615) * 0.7853981633974483d;
        if (r382 == false) goto L1080;
        int r403 = r027;
        if (this.randomExploreDirection < 0) goto L1081;
        if (r183 == true) goto L1081;
        int r452 = r150;
        double r028 = ((float) r1212) - this.minimapSteeringRotation;
        int[] r492 = r218;
        float[] r472 = r326;
        int r029 = Math.abs(headingIndex((float) Math.cos(r028), (float) Math.sin(r028)) - this.randomExploreDirection);
        if (Math.min(r029, 8 - r029) <= 2) goto L1082;
        float[] r522 = r420;
        float[] r542 = r515;
        float r532 = r810;
        int r811 = r403;
        int r404 = r452;
        int[] r453 = r492;
    L1096:
        r027 = r811;
    L1097:
        r150 = r404 + 1;
        r614 = r4110;
        r218 = r453;
        r326 = r472;
        r420 = r522;
        r810 = r532;
        r515 = r542;
        r1314 = r553;
        r1211 = 8;
    L1082:
        float r030 = (float) Math.cos(r1212);
        float r151 = (float) Math.sin(r1212);
        if (r613 >= 0.12f) goto L1085;
        float r1213 = 0.8f;
        r030 = Math.max(r030, 0.8f);
    L1088:
        if (r810 >= 0.12f) goto L1091;
        r151 = Math.max(r151, r1213);
    L1093:
        r522 = r420;
        float r219 = (float) Math.hypot(r030, r151);
        float r1214 = r030 / r219;
        float r1315 = r151 / r219;
        int r421 = r403;
        r404 = r452;
        r453 = r492;
        r532 = r810;
        r811 = r421;
        r542 = r515;
        float r031 = maxMoveInsideReturnRadius(r149, r157, r1214, r1315, r75);
        if (r031 <= Math.max(1.0f, r325 * 0.12f)) goto L1096;
        r542[r811] = r1214;
        r522[r811] = r1315;
        r472[r811] = r031;
        r453[r811] = r615;
        r027 = r811 + 1;
        goto L1097
    L1091:
        if (r810 <= 0.88f) goto L1093;
        r151 = Math.min(r151, -0.8f);
        goto L1093
    L1085:
        r1213 = 0.8f;
        if (r613 <= 0.88f) goto L1088;
        r030 = Math.min(r030, -0.8f);
    L1081:
        r452 = r150;
        r492 = r218;
        r472 = r326;
        goto L1082
    L1080:
        r403 = r027;
        goto L1081
    L1098:
        int r812 = r027;
        int[] r454 = r218;
        float[] r473 = r326;
        float[] r523 = r420;
        float[] r543 = r515;
        float r4111 = r614;
        r55 = r1314;
        if (r812 <= 0) goto L1102;
        int r032 = this.movementRandom.nextInt(r812);
        float r158 = r543[r032];
        float r220 = r523[r032];
        int r327 = r454[r032];
        float r033 = clamp(Math.min(0.7f * r325, r473[r032] * 0.7f) / Math.max(1.0f, r325), 0.0f, 1.0f);
        r283 = r283 * r033;
        float r164 = r163 * r033;
        float r616 = r158;
        r332 = r220;
        r192 = r327;
        long r221 = Math.max(180, Math.round(r919 * r033));
    L1109:
        this.pendingRandomDirection = headingIndex(this.joystickAxisX * r616, this.joystickAxisY * r332);
        if (r262 == false) goto L1112;
        r126 = r733;
        this.navigateStationarySince = r126;
        this.navigateStationaryX = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - r43) / r862, 0.0f, 1.0f);
        this.navigateStationaryY = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - r44) / r422, 0.0f, 1.0f);
    L1113:
        float r920 = r616;
        float r721 = r164;
        int r1013 = r192;
        float r813 = r332;
        boolean r1410 = true;
        long r159 = r221;
    L1117:
        if (r183 == false) goto L1119;
        this.repeatedMoveRecoveryPending = false;
    L1119:
        float r193 = r721;
        float r2110 = r813;
        boolean r242 = r1410;
        float r253 = r920;
        r145 = r934;
        int r1122 = r1013;
        String r1132 = r1072;
        addJoystickMove(r482, r352, r373, r920, r813, r283, r159, r27, r55);
        RandomStep r723 = new RandomStep(r253, r2110, r283, r193, r159);
        this.randomMoves.add(r723);
        recordRandomMove(r253, r2110, r193);
        this.lastRandomDirectionX = r253;
        this.lastRandomDirectionY = r2110;
        this.randomMovePending = true;
        this.randomMoveIssuedAt = r126;
        this.randomMoveStartX = this.prefs.getFloat(r145, 0.5f);
        r28 = r719;
        this.randomMoveStartY = this.prefs.getFloat(r28, 0.5f);
        this.nextRandomMoveAt = (r126 + r723.duration) + r125;
        SharedPreferences.Editor r034 = this.prefs.edit();
        if (r183 == false) goto L1123;
        String r160 = "MINIMAP STUCK · FORCING NEW DIRECTION";
    L1136:
        r89 = r1132;
        r034.putString(r89, r160).apply();
        r118 = true;
        goto L1139
    L1123:
        if (this.edgeAvoidingMove == false) goto L1125;
        r160 = "LEARNED BLOCK · TURNING AWAY";
        goto L1136
    L1125:
        if (r262 == false) goto L1129;
        if (r242 == false) goto L1128;
        r160 = "MINIMAP STATIONARY · TARGET NUDGE";
        goto L1136
    L1128:
        r160 = "MINIMAP STATIONARY · RANDOM MOVE";
        goto L1136
    L1129:
        if (r242 == false) goto L1131;
        r160 = "RANDOM MOVE · RADIUS EDGE · SAFE RANDOM STEP";
        goto L1136
    L1131:
        StringBuilder r161 = new StringBuilder();
        if (this.randomStallCount <= 0) goto L1134;
        String r328 = "RANDOM MOVE · RECOVERY · ";
    L1135:
        r160 = r161.append(r328).append(randomDirectionName(r1122)).toString();
        goto L1136
    L1134:
        r328 = "RANDOM MOVE · ";
        goto L1135
    L1112:
        r126 = r733;
        goto L1113
    L1102:
        if (((float) Math.hypot(r149, r157)) <= 0.0f) goto L1107;
        r616 = ((cosineRotation() * r149) - (sineRotation() * r157)) / this.joystickAxisX;
        float r035 = ((sineRotation() * r149) + (cosineRotation() * r157)) / this.joystickAxisY;
        float r165 = (float) Math.hypot(r616, r035);
        if (r165 <= 0.0f) goto L1106;
        r616 = r616 / r165;
        r332 = r035 / r165;
    L1108:
        float r036 = clamp(Math.min(r325 * 0.7f, maxMoveInsideReturnRadius(r149, r157, r616, r332, r75) * 0.7f) / Math.max(1.0f, r325), 0.0f, 1.0f);
        r283 = r283 * r036;
        r164 = r163 * r036;
        r221 = Math.max(180, Math.round(r919 * r036));
        goto L1109
    L1106:
        r332 = r035;
        goto L1108
    L1107:
        r616 = r4111;
        goto L1108
    L1114:
        float r4112 = r614;
        r55 = r1314;
        r126 = r733;
    L1116:
        r721 = r163;
        r813 = r332;
        r1410 = false;
        r159 = r919;
        r1013 = r192;
        r920 = r4112;
    L1115:
        r55 = r282;
        r27 = r594;
        r192 = r720;
        r934 = r918;
        r1072 = r1012;
        r919 = r402;
        r4112 = r614;
        goto L1116
    L1064:
        r402 = r216;
        r217 = 1.0f;
        goto L1065
    L1058:
        r720 = r215;
        if (this.randomStallCount <= 0) goto L1061;
        r216 = 900;
        goto L1062
    L1061:
        r216 = 850;
        goto L1062
    L1052:
        if (this.randomStallCount <= 0) goto L1054;
        r140 = 12.0f;
        goto L1055
    L1054:
        r140 = 1.0f;
        goto L1055
    L1046:
        if (r810 <= 0.88f) goto L1048;
        r419 = Math.min(r419, -0.8f);
        goto L1048
    L1039:
        r514 = 0.8f;
        if (r613 <= 0.88f) goto L1043;
        r321 = Math.min(r321, -0.8f);
    L1031:
        r323 = (this.movementRandom.nextDouble() - 0.5d) * 0.2d;
        goto L1032
    L1022:
        if (r382 == true) goto L1024;
    L1026:
        r022 = nextRandomDirectionIndex(r613, r810);
        goto L1020
    L1024:
        if (this.randomExploreDirection < 0) goto L1026;
        r022 = this.randomExploreDirection;
        goto L1020
    L1014:
        if (this.repeatedMoveRecoveryPending == true) goto L1015;
    L1017:
        r183 = false;
        goto L1018
    L1137:
        r89 = r1012;
        r55 = r282;
        r27 = r594;
        r28 = r882;
        r145 = r933;
        this.prefs.edit().putString(r89, "RANDOM MOVE · WAITING").apply();
        goto L1138
    L984:
        if (this.returnMoveIndex >= 0) goto L994;
        float r921 = r1042;
        if (((float) Math.hypot((this.randomStartX - r921) * r772, (this.randomStartY - r418) * r95)) > Math.max(1.0f, Math.min(0.08f * r632, 0.75f * r182))) goto L988;
        this.randomReturning = false;
        this.randomMoves.clear();
        this.randomStallCount = 0;
        this.randomMapX = r921;
        this.randomStartX = r921;
        float r724 = r418;
        this.randomMapY = r724;
        this.randomStartY = r724;
        resetRandomTrailAtPlayer(r921, r724);
        this.randomReturnAt = r126 + r912;
        this.nextRandomMoveAt = r126 + r125;
        String r224 = r1052;
        this.prefs.edit().putString("waypoints", r224).putString("waypointTrail", r224).putInt("currentWaypoint", -1).putBoolean("waypointStartValid", false).putBoolean("waypointStartPending", false).putString(r1012, "START REACHED · ROUTE RESET · RANDOM MOVE RESUMED").apply();
        r20 = -1;
        int r284 = r552;
        int r595 = r1082;
    L992:
        r118 = r40;
    L993:
        r89 = r1012;
        r55 = r284;
        r27 = r595;
        r28 = r882;
        r145 = r933;
        goto L1139
    L988:
        float r725 = r418;
        if (r126 < this.nextRandomMoveAt) goto L991;
        float r037 = (this.randomStartX - r921) * r772;
        float r166 = (this.randomStartY - r725) * r95;
        float r225 = (float) Math.cos(this.minimapSteeringRotation);
        float r329 = (float) Math.sin(this.minimapSteeringRotation);
        float r423 = ((r037 * r225) - (r166 * r329)) / this.joystickAxisX;
        float r617 = ((r037 * r329) + (r166 * r225)) / this.joystickAxisY;
        float r038 = Math.max(1.0f, pct("radius", r513));
        r284 = r552;
        r595 = r1082;
        r20 = -1;
        addJoystickMove(r482, r352, r373, r423, r617, (r038 * Math.min(r5, r3)) / r162, 520, r595, r284);
        this.randomMovePending = true;
        this.minimapMovePending = true;
        this.randomMoveIssuedAt = r126;
        this.randomMoveStartX = r921;
        this.randomMoveStartY = r725;
        this.nextRandomMoveAt = (r126 + 900) + r125;
        r1012 = r1012;
        this.prefs.edit().putString(r1012, "RETURNING TO START · FINAL ALIGNMENT").apply();
        r118 = true;
        goto L993
    L991:
        r20 = -1;
        r284 = r552;
        r595 = r1082;
        this.prefs.edit().putString(r1012, "RETURNING TO START · FINAL ALIGNMENT WAITING").apply();
        goto L992
    L994:
        float r1510 = r418;
        int r285 = r552;
        float r1411 = r1042;
        int r596 = r1082;
        r20 = -1;
        if (r126 < this.nextRandomMoveAt) goto L997;
        List<RandomStep> r039 = this.randomMoves;
        int r167 = this.returnMoveIndex;
        this.returnMoveIndex = r167 - 1;
        RandomStep r923 = r039.get(r167);
        String r1112 = r1012;
        addJoystickMove(r482, r352, r373, -r923.dx, -r923.dy, r923.joystickRadius, r923.duration, r596, r285);
        this.randomMovePending = true;
        this.minimapMovePending = true;
        this.randomMoveIssuedAt = r126;
        this.randomMoveStartX = r1411;
        this.randomMoveStartY = r1510;
        this.lastRandomDirectionX = -r923.dx;
        this.lastRandomDirectionY = -r923.dy;
        recordRandomMove(-r923.dx, -r923.dy, r923.mapStep);
        this.nextRandomMoveAt = (r126 + r923.duration) + r125;
        this.prefs.edit().putString(r1112, "RETURNING TO START · " + (this.returnMoveIndex + 1) + " MOVES").apply();
        r89 = r1112;
        r55 = r285;
        r27 = r596;
        r28 = r882;
        r145 = r933;
        r118 = true;
        goto L1139
    L997:
        this.prefs.edit().putString(r1012, "RETURNING TO START · WAITING").apply();
        r89 = r1012;
        r55 = r285;
        r27 = r596;
        r28 = r882;
        r145 = r933;
        goto L1138
    L940:
        if (this.prefs.getBoolean("learnMap", true) == false) goto L980;
        if (r60 == false) goto L980;
        if (r382 == true) goto L944;
    L947:
        float r455 = this.prefs.getFloat(r130, 0.5f);
        float r524 = this.prefs.getFloat(r021, 0.5f);
        if (r382 == false) goto L950;
        float r554 = r75;
    L951:
        float r168 = 0.22f * r632;
        r418 = r915;
        r126 = r214;
        r1042 = r511;
        r1052 = r415;
        String r1062 = r87;
        if (hasRevisitMonsterLocation(r455, r524, r53, r54, r772, r95, r554, Math.max(dp(24.0f), r168)) == true) goto L954;
    L979:
        r1082 = r592;
        r882 = r021;
        r933 = r130;
        r1012 = r155;
        r552 = r129;
        r513 = "8";
        goto L982
    L954:
        if (r126 < this.learningNextSpotAt) goto L979;
        float r814 = this.prefs.getFloat(r130, 0.5f);
        float r726 = this.prefs.getFloat(r021, 0.5f);
        if (r382 == false) goto L958;
        float r184 = r75;
    L959:
        float[] r040 = nearestMonsterLocation(r814, r726, r53, r54, r772, r95, r184, Math.max(dp(24.0f), r168));
        if (r040 != null) goto L962;
        this.learningNextSpotAt = r126 + 800;
        int r1083 = r592;
        String r1014 = r155;
        r55 = r129;
    L977:
        r118 = r40;
    L978:
        r89 = r1014;
        r28 = r021;
        r145 = r130;
        r27 = r1083;
        r20 = -1;
        goto L1139
    L962:
        float r226 = (r040[0] - r814) * r772;
        float r330 = (r040[1] - r726) * r95;
        if (((float) Math.hypot(r226, r330)) > Math.max(dp(6.0f), 0.04f * r632)) goto L966;
        this.learningNextSpotAt = r126 + 60000;
        this.prefs.edit().putFloat("learningIgnoredX", r040[0]).putFloat("learningIgnoredY", r040[1]).putLong("learningIgnoreUntil", this.learningNextSpotAt).putLong("learningNextSpotAt", this.learningNextSpotAt).apply();
        r1083 = r592;
        r1014 = r155;
        r55 = r129;
        goto L977
    L966:
        if (r126 < this.nextRandomMoveAt) goto L976;
        float r041 = (float) Math.cos(this.minimapSteeringRotation);
        float r169 = (float) Math.sin(this.minimapSteeringRotation);
        float r424 = ((r226 * r041) - (r330 * r169)) / this.joystickAxisX;
        float r227 = ((r226 * r169) + (r330 * r041)) / this.joystickAxisY;
        float r042 = (float) Math.hypot(this.joystickAxisX * r424, this.joystickAxisY * r227);
        float r170 = Math.min(Math.max(dp(12.0f), (pct("radius", "8") * Math.min(r592, r129)) / r162), r042);
        float r331 = (((r170 * r632) / Math.max(1.0f, Math.min(r592, r129))) * 1.5f) + dp(5.0f);
        if (r382 == false) goto L973;
        if ((r103 + r331) < r75) goto L973;
        this.minimapReturning = true;
        this.minimapArrivalConfirmations = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.randomMovePending = false;
        this.minimapMovePending = false;
        this.prefs.edit().putBoolean(r1062, false).putString(r155, "LEARNED ROUTE AT RADIUS · RETURNING TO TARGET").apply();
        r55 = r129;
        r1083 = r592;
        r1014 = r155;
    L973:
        if (r042 <= 0.0f) goto L975;
        float r043 = r170 / r042;
        float r516 = r227 * r043;
        long r228 = Math.round(clamp((1.25f * r170) + 140.0f, 180.0f, 650.0f));
        r55 = r129;
        r1083 = r592;
        addJoystickOffset(r482, r352, r373, r424 * r043, r516, Math.max(dp(14.0f), r170), r228, r592, r55);
        this.randomMovePending = true;
        this.randomMoveIssuedAt = r126;
        this.randomMoveStartX = r814;
        this.randomMoveStartY = r726;
        this.nextRandomMoveAt = (r126 + r228) + Math.max(0, (long) (parse(this.prefs.getString("randomDelay", "2"), 2.0f) * 1000.0f));
        r1014 = r155;
        this.prefs.edit().putString(r1014, "REVISITING MONSTER LOCATION").apply();
        r118 = true;
        goto L978
    L975:
        r55 = r129;
        r1083 = r592;
        r1014 = r155;
        goto L977
    L976:
        r1083 = r592;
        r1014 = r155;
        r55 = r129;
        goto L977
    L958:
        r184 = 0.0f;
        goto L959
    L950:
        r554 = 0.0f;
        goto L951
    L944:
        if (r103 <= r722) goto L947;
        r1052 = r415;
        r1042 = r511;
        r418 = r915;
        r1082 = r592;
        r513 = "8";
        r552 = r129;
        r882 = r021;
        r1012 = r155;
        r933 = r130;
        r126 = r214;
        goto L982
    L832:
        if (this.minimapReturning == false) goto L916;
        if (r317 == false) goto L916;
        long r044 = this.prefs.getLong("returnReferenceScanAt", 0);
        if (r103 <= r76) goto L837;
        float r727 = r21;
        float r333 = r90;
        this.minimapArrivalConfirmations = 0;
        if (r1142 >= this.nextRandomMoveAt) goto L852;
    L914:
        long r229 = r1142;
        int r1316 = r129;
        int r1215 = r592;
        String r517 = r021;
        String r171 = r932;
        this.prefs.edit().putString(r155, "RETURNING TO MINIMAP TARGET · TRACKING NEXT CORRECTION").apply();
    L915:
        r145 = r171;
        r27 = r1215;
        r55 = r1316;
        r89 = r155;
        r118 = r40;
        r20 = -1;
        r126 = r229;
        r28 = r517;
        goto L1139
    L852:
        if (r044 <= this.lastMinimapMoveScanAt) goto L914;
        float r533 = (r53 - r333) * r772;
        float r544 = (r54 - r727) * r95;
        float r425 = (r392 + ((r533 * r63) / Math.max(1.0f, r772))) - r392;
        float r815 = (r56 + ((r544 * r83) / Math.max(1.0f, r95))) - r56;
        float r518 = clamp(parse(this.prefs.getString("minimapStickMoveX", "0.80"), 0.8f), 0.0f, 10.0f) * r425;
        float r045 = clamp(parse(this.prefs.getString("minimapStickMoveY", "0.80"), 0.8f), 0.0f, 10.0f) * r815;
        float r172 = (float) Math.cos(this.minimapSteeringRotation);
        float r618 = (float) Math.sin(this.minimapSteeringRotation);
        float r924 = ((r518 * r172) - (r045 * r618)) / this.joystickAxisX;
        float r1015 = ((r518 * r618) + (r045 * r172)) / this.joystickAxisY;
        r1215 = r592;
        float r619 = (Math.max(1.0f, pct("radius", "8")) * Math.min(r1215, r129)) / r162;
        float r816 = (float) Math.hypot(r425, r815);
        float r1317 = (float) Math.hypot(this.joystickAxisX * r924, this.joystickAxisY * r1015);
        if (this.randomStallCount >= 2) goto L856;
    L858:
        boolean r046 = false;
    L859:
        float r426 = Math.max(dp(8.0f), Math.min(0.45f * r722, 0.2f * r632));
        if (r046 == false) goto L864;
        float r1412 = r75;
        if (r103 > Math.min(r1412, this.minimapRecoveryBaseTargetDistance + r426)) goto L865;
        boolean r1610 = true;
    L867:
        if (this.movementRandom.nextBoolean() == false) goto L869;
        float r202 = 1.0f;
    L870:
        if (r1610 == false) goto L884;
        float r047 = (r1317 * r632) / Math.max(1.0f, Math.min(r1215, r129));
        String r519 = r932;
        float r2111 = this.prefs.getFloat(r519, r333);
        float r254 = this.prefs.getFloat(r021, r727);
        long r942 = r044;
        String r982 = r021;
        float r972 = r333;
        float r962 = r414;
        float r992 = r103;
        float r185 = r727;
        int r728 = r129;
        float r334 = r1412;
        String r100 = r519;
        r853 = r853;
        float r1413 = r619;
        float[] r048 = chooseRadiusSafeRandomMove(r533, r544, r334, Math.max(1.0f, r047), r2111, r254);
        if (r048 == null) goto L878;
        float r173 = Math.min(r1413, r1317 * r048[2]);
        float r335 = r048[0] * r173;
        float r520 = r048[1] * r173;
        double r049 = ((float) Math.atan2(r048[1] * this.joystickAxisY, r048[0] * this.joystickAxisX)) - this.minimapSteeringRotation;
        if (((r533 * ((float) Math.sin(r049))) - (r544 * ((float) Math.cos(r049)))) >= 0.0f) goto L876;
        float r174 = 1.0f;
    L877:
        r202 = r174;
        r1317 = r173;
    L879:
        SharedPreferences.Editor r050 = this.prefs.edit();
        if (r202 <= 0.0f) goto L882;
        String r175 = "OBSTACLE RECOVERY · SIDE-STEP LEFT";
    L883:
        r050.putString(r155, r175).apply();
        float r427 = r335;
    L889:
        if (r816 >= (Math.min(r1215, r728) * 0.025f)) goto L892;
        long r051 = 220;
    L895:
        if (r1610 == false) goto L897;
        r051 = 520;
    L897:
        long r925 = r051;
        if (r1610 == false) goto L900;
        float r620 = Math.min(r1413 * 0.75f, r1317);
    L901:
        r1316 = r728;
        float r1414 = r185;
        addJoystickOffset(r482, r352, r373, r427, r520, r620, r925, r1215, r1316);
        this.randomMovePending = true;
        this.minimapMovePending = true;
        this.minimapMoveFeedbackDelay = r925;
        this.minimapMoveStartTargetDistance = r992;
        this.minimapMoveStartTargetX = r853;
        this.minimapMoveStartTargetY = r962;
        r229 = r1142;
        this.randomMoveIssuedAt = r229;
        if (r52 == false) goto L904;
        r171 = r100;
        float r1016 = this.prefs.getFloat(r171, r972);
    L905:
        this.randomMoveStartX = r1016;
        if (r52 == false) goto L908;
        r517 = r982;
        float r052 = this.prefs.getFloat(r517, r1414);
    L909:
        this.randomMoveStartY = r052;
        long r621 = r942;
        this.minimapMoveStartScanAt = r621;
        this.lastMinimapMoveScanAt = r621;
        this.nextRandomMoveAt = r229 + r925;
        if (r1610 == true) goto L912;
        r155 = r155;
        this.prefs.edit().putString(r155, "RETURNING TOWARD MINIMAP TARGET").apply();
    L913:
        r40 = true;
        goto L915
    L912:
        r155 = r155;
        goto L913
    L908:
        r517 = r982;
        r052 = r1414;
        goto L909
    L904:
        r171 = r100;
        r1016 = r972;
        goto L905
    L900:
        r620 = r1413;
        goto L901
    L892:
        if (r1317 >= (r1413 * 0.7f)) goto L894;
        r051 = 300;
        goto L895
    L894:
        r051 = Math.round(clamp((((r1317 / r1413) - 0.7f) * 160.0f) + 420.0f, 420.0f, 900.0f));
        goto L895
    L882:
        r175 = "OBSTACLE RECOVERY · SIDE-STEP RIGHT";
        goto L883
    L876:
        r174 = -1.0f;
        goto L877
    L878:
        float r053 = Math.min(r1317, Math.max(dp(8.0f), r1413 * 0.15f));
        float r176 = r053 / Math.max(1.0f, r1317);
        r335 = r924 * r176;
        r520 = r1015 * r176;
        r1317 = r053;
        goto L879
    L884:
        r992 = r103;
        r972 = r333;
        r1413 = r619;
        r942 = r044;
        r962 = r414;
        r982 = r021;
        r100 = r932;
        r185 = r727;
        r728 = r129;
        if (r046 == false) goto L887;
        this.randomStallCount = 1;
    L887:
        r427 = r924;
        r520 = r1015;
        goto L889
    L869:
        r202 = -1.0f;
    L865:
        r1610 = false;
        goto L867
    L864:
        r1412 = r75;
        goto L865
    L856:
        if (Float.isNaN(this.minimapRecoveryBaseTargetDistance) == true) goto L858;
        r046 = true;
        goto L859
    L837:
        if (r044 <= this.lastMinimapArrivalScanAt) goto L842;
        if ((r1142 - r044) >= 700) goto L842;
        this.lastMinimapArrivalScanAt = r044;
        this.minimapArrivalConfirmations++;
    L842:
        if (this.minimapArrivalConfirmations < 2) goto L848;
        this.minimapReturning = false;
        this.minimapTargetReached = true;
        this.minimapArrivalConfirmations = 0;
        this.lastMinimapArrivalScanAt = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.randomReturning = false;
        this.randomMoves.clear();
        this.targetRecoveryMoves.clear();
        this.targetRecoveryExhausted = false;
        this.waypointProgressAt = 0;
        this.bestWaypointDistance = Float.MAX_VALUE;
        resetRandomTrailAtPlayer(r90, r21);
        this.randomReturnAt = r1142 + r912;
        this.nextRandomMoveAt = r1142;
        if (r29 == false) goto L847;
        if (r382 == false) goto L847;
        this.randomExploreDirection = nextRandomExploreDirection();
        this.randomExploreUntil = 7000 + r1142;
        this.randomExploreWaitingAtBoundary = false;
    L847:
        this.prefs.edit().putString("waypoints", r415).putString("waypointTrail", r415).putInt("currentWaypoint", -1).putBoolean("waypointStartValid", false).putBoolean("waypointStartPending", false).putBoolean(r87, true).putString(r155, "TARGET REACHED · ROUTE CLEARED · RANDOM MOVE RESUMED").apply();
        r229 = r1142;
        r1316 = r129;
        r1215 = r592;
        r517 = r021;
        r171 = r932;
        goto L915
    L848:
        this.prefs.edit().putString(r155, "CONFIRMING MINIMAP TARGET · " + this.minimapArrivalConfirmations + "/2").apply();
        r229 = r1142;
        r1316 = r129;
        r1215 = r592;
        r517 = r021;
        r171 = r932;
        goto L915
    L819:
        if (this.minimapReturning == true) goto L828;
        if (r317 == false) goto L828;
        r90 = r128;
        if (r1142 < this.nextRandomMoveAt) goto L829;
        float r1017 = r69 * clamp(parse(this.prefs.getString("minimapStickMoveX", "0.80"), 0.8f), 0.0f, 10.0f);
        float r729 = r710 * clamp(parse(this.prefs.getString("minimapStickMoveY", "0.80"), 0.8f), 0.0f, 10.0f);
        float r054 = (float) Math.cos(this.minimapSteeringRotation);
        float r177 = (float) Math.sin(this.minimapSteeringRotation);
        float r230 = ((r1017 * r054) - (r729 * r177)) / this.joystickAxisX;
        float r1018 = ((r1017 * r177) + (r729 * r054)) / this.joystickAxisY;
        float r055 = (float) Math.hypot(this.joystickAxisX * r230, this.joystickAxisY * r1018);
        int r1216 = r55;
        float r178 = Math.min(Math.max(dp(12.0f), (pct("radius", "8") * Math.min(r510, r1216)) / r162), r055);
        if (r055 <= 0.0f) goto L826;
        float r056 = r178 / r055;
        long r926 = Math.round(clamp((1.4f * r178) + 120.0f, 140.0f, 650.0f));
        int r597 = r510;
        addJoystickOffset(r482, r352, r373, r230 * r056, r1018 * r056, Math.max(dp(14.0f), r178), r926, r597, r1216);
        this.randomMovePending = true;
        this.minimapMovePending = false;
        this.randomMoveIssuedAt = r1142;
        String r521 = r932;
        this.randomMoveStartX = this.prefs.getFloat(r521, 0.5f);
        r28 = r922;
        this.randomMoveStartY = this.prefs.getFloat(r28, 0.5f);
        this.nextRandomMoveAt = (r1142 + r926) + Math.max(0, (long) (parse(this.prefs.getString("randomDelay", "2"), 2.0f) * 1000.0f));
        this.prefs.edit().putString(r155, "MINING · MOVING TO ORE").apply();
        r118 = true;
    L827:
        r55 = r1216;
        r126 = r1142;
        r89 = r155;
        r27 = r597;
        r20 = -1;
        r145 = r521;
        goto L1139
    L826:
        r597 = r510;
        r28 = r922;
        r521 = r932;
        r118 = r40;
        goto L827
    L808:
        if (this.minimapReturning == false) goto L817;
        if (r317 == true) goto L817;
        this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, 250 + r1142);
        if (r47 == true) goto L813;
        String r057 = "WAITING FOR MINIMAP TARGET";
    L816:
        this.prefs.edit().putString(r155, r057 + " · RANDOM MOVE PAUSED").apply();
        r27 = r510;
        r126 = r1142;
        r89 = r155;
        r28 = r922;
        r145 = r932;
        r20 = -1;
        goto L1138
    L813:
        if (r252 == true) goto L815;
        r057 = "WAITING FOR PLAYER POSITION";
        goto L816
    L815:
        r057 = "WAITING FOR MINIMAP SCAN";
        goto L816
    L796:
        if (this.minimapReturning == false) goto L806;
        if (this.minimapReturnEnemyPause == false) goto L806;
        this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, 250 + r1142);
        if (r232 == false) goto L802;
        String r058 = "ATTACKING MONSTER · RETURN PAUSED";
    L805:
        this.prefs.edit().putString(r155, r058).apply();
        r27 = r510;
        r126 = r1142;
        r89 = r155;
        r28 = r922;
        r145 = r932;
        r20 = -1;
        goto L1138
    L802:
        if (r45 == true) goto L804;
        r058 = "WAITING FOR FRESH COMBAT SCAN · RETURN PAUSED";
        goto L805
    L804:
        r058 = "MONSTER CLEAR · WAITING 1 SECOND BEFORE RETURN";
        goto L805
    L771:
        if (this.minimapReturning == true) goto L793;
        if (r47 == false) goto L790;
        if (r252 == true) goto L776;
        String r927 = r413;
        String r935 = r59;
        r55 = r55;
    L791:
        this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, r1142 + 250);
        this.prefs.edit().putString(r155, "WAITING FOR MINIMAP TARGET · COMBAT MOVE PAUSED").apply();
        r126 = r1142;
        r89 = r155;
        r27 = r137;
        r28 = r927;
        r145 = r935;
        r20 = -1;
        goto L1138
    L776:
        if (r103 < r75) goto L779;
        this.minimapReturning = true;
        this.minimapArrivalConfirmations = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.prefs.edit().putBoolean(r87, false).putString(r155, "COMBAT MOVE AT RADIUS · RETURNING TO TARGET").apply();
        r28 = r413;
        r126 = r1142;
        r89 = r155;
        r55 = r55;
        r27 = r137;
        r20 = -1;
        r145 = r59;
        goto L1138
    L779:
        if (r1142 < this.nextRandomMoveAt) goto L789;
        float r1019 = this.prefs.getFloat(r59, 0.5f);
        float r928 = this.prefs.getFloat(r413, 0.5f);
        float r817 = Math.max(dp(8.0f), Math.min((pct("randomRadius", "8") * Math.min(r137, r55)) / r162, (Math.min(r137, r55) * r96) / Math.max(1.0f, r138)));
        float[] r059 = chooseRadiusSafeRandomMove((r53 - r102) * r772, (r54 - r21) * r95, r75, (r817 * r138) / Math.max(1.0f, Math.min(r137, r55)), r1019, r928);
        if (r059 != null) goto L783;
        this.nextRandomMoveAt = r1142 + 350;
        this.prefs.edit().putString(r155, "WAITING FOR SAFE IN-RADIUS COMBAT MOVE").apply();
        int r598 = r137;
        r55 = r55;
        r118 = r40;
    L788:
        r126 = r1142;
        r89 = r155;
        r27 = r598;
        r28 = r413;
        r145 = r59;
        r20 = -1;
        goto L1139
    L783:
        float r1611 = r059[0];
        float r186 = r059[1];
        float r179 = r059[2];
        int r730 = (int) r059[3];
        float r622 = r817 * r179;
        long r428 = Math.max(160, Math.round(r179 * 520.0f));
        boolean r818 = this.combatRandomMovePending;
        this.combatRandomMovePending = false;
        this.repeatedMoveRecoveryPending = false;
        r55 = r55;
        r598 = r137;
        addJoystickMove(r482, r352, r373, r1611, r186, r622, r428, r137, r55);
        this.randomMovePending = true;
        this.minimapMovePending = false;
        this.randomMoveIssuedAt = r1142;
        this.randomMoveStartX = r1019;
        this.randomMoveStartY = r928;
        this.pendingRandomDirection = headingIndex(this.joystickAxisX * r1611, this.joystickAxisY * r186);
        this.nextRandomMoveAt = (r1142 + r428) + 350;
        this.lastCombatNudgeAt = r1142;
        SharedPreferences.Editor r060 = this.prefs.edit();
        StringBuilder r180 = new StringBuilder();
        if (r818 == false) goto L786;
        String r231 = "COMBAT · RANDOM MOVE AFTER 3 SKILL ROUNDS · ";
    L787:
        r155 = r155;
        r060.putString(r155, r180.append(r231).append(randomDirectionName(r730)).toString()).apply();
        r118 = true;
        goto L788
    L786:
        r231 = "COMBAT · RANDOM MOVE AFTER 3 REPEATED MOVES · ";
        goto L787
    L789:
        r55 = r55;
        r126 = r1142;
        r89 = r155;
        r27 = r137;
        r28 = r413;
        r145 = r59;
        r20 = -1;
        goto L1138
    L790:
        r927 = r413;
        r935 = r59;
        r55 = r55;
    L792:
        r853 = r020;
        r414 = r152;
        goto L793
    L762:
        if (this.repeatedMoveRecoveryPending == true) goto L765;
        r853 = r020;
        r414 = r152;
        r922 = r413;
        r932 = r59;
        r415 = r718;
        r55 = r55;
        r510 = r137;
        r611 = r138;
        r128 = r102;
        goto L794
    L714:
        if (this.randomReturning == true) goto L718;
        if (r4 < this.randomReturnAt) goto L718;
        this.randomReturning = true;
        this.returnMoveIndex = this.randomMoves.size() - 1;
        this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, r4);
    L1140:
        r126 = r4;
        r89 = r144;
        r145 = r512;
        r27 = r137;
        r892 = r715;
        r28 = r88;
        r20 = -1;
        if (r34 == false) goto L1143;
    L1145:
        if (r34 == true) goto L1152;
        if (r31 == true) goto L1152;
        SharedPreferences.Editor r061 = this.prefs.edit();
        if (r35 == false) goto L1150;
        String r181 = "PLAYER MARKER STALE";
    L1151:
        r061.putString(r89, r181).apply();
        goto L1152
    L1150:
        r181 = "PLAYER MARKER NOT FOUND";
        goto L1151
    L1143:
        if (r15.isEmpty() == false) goto L1145;
        this.prefs.edit().putString(r89, "NO WAYPOINTS SET").apply();
        goto L1152
    L536:
        if (this.randomMovePending == false) goto L704;
        long r233 = r4 - this.randomMoveIssuedAt;
        if (this.minimapMovePending == false) goto L540;
        boolean r062 = r714;
        long r623 = this.minimapMoveFeedbackDelay;
    L542:
        if (r233 >= r623) goto L544;
        r364 = r062;
        goto L705
    L544:
        if (this.minimapReturning == false) goto L551;
        if (this.minimapMovePending == false) goto L551;
        if (r117 == true) goto L551;
        r364 = r062;
        r772 = r911;
        r317 = r108;
        r512 = r124;
        r422 = r1311;
        r382 = r153;
        r154 = 0.0f;
    L551:
        if (this.minimapReturning == true) goto L557;
        if (r153 == false) goto L557;
        if (this.randomMoveStartNavigateValid == false) goto L557;
        if (r42 == false) goto L557;
        boolean r187 = true;
    L559:
        if (this.minimapReturning == false) goto L562;
        boolean r234 = r108;
    L570:
        if (this.minimapReturning == false) goto L572;
        boolean r336 = r252;
    L577:
        if (r234 == true) goto L579;
        r364 = r062;
        r772 = r911;
        r317 = r108;
        r512 = r124;
        r422 = r1311;
        r382 = r153;
        r154 = 0.0f;
    L694:
        if (r234 == true) goto L696;
        discardPendingTargetRecoveryMove();
    L696:
        this.randomMovePending = false;
        this.randomMoveStartNavigateValid = false;
        if (this.randomStallCount < 2) goto L706;
        if (this.randomReturning == false) goto L701;
        this.randomReturning = false;
        this.randomMoves.clear();
        resetRandomTrailAtPlayer();
        this.randomReturnAt = ((long) (Math.max(1.0f, parse(this.prefs.getString("randomDuration", "300"), 300.0f)) * 1000.0f)) + r4;
        this.returnMoveIndex = -1;
        this.randomStallCount = 0;
    L702:
        this.prefs.edit().putString(r144, "RANDOM MOVE · RECOVERING FROM BLOCK · TRY " + this.randomStallCount).apply();
        goto L706
    L701:
        this.randomStallCount = Math.min(this.randomStallCount, 6);
        this.randomDirectionBagIndex = 8;
        goto L702
    L579:
        if (this.minimapReturning == false) goto L581;
        float r624 = r102;
    L582:
        float r625 = r624 - this.randomMoveStartX;
        if (this.minimapReturning == false) goto L585;
        float r365 = r625;
        r382 = r153;
        float r731 = r21;
        String r1511 = r88;
    L586:
        float r734 = r731 - this.randomMoveStartY;
        if (this.minimapReturning == false) goto L589;
        r88 = r1511;
        float r626 = (-(r852 - this.minimapMoveStartTargetX)) / Math.max(1.0f, r862);
        r734 = (-(r152 - this.minimapMoveStartTargetY)) / Math.max(1.0f, r1311);
        r154 = 0.0f;
    L593:
        r364 = r062;
        r512 = r124;
        r422 = r1311;
        float r063 = (float) Math.hypot(r626, r734);
        if (this.minimapReturning == true) goto L601;
        if (r063 < 0.006f) goto L598;
        boolean r188 = true;
    L599:
        learnEdgeFromMove(r626, r734, r188);
        goto L601
    L598:
        r188 = false;
    L601:
        if (r063 >= 0.006f) goto L618;
        discardPendingTargetRecoveryMove();
        this.randomStallCount = Math.min(7, this.randomStallCount + 1);
        if (this.minimapReturning == false) goto L608;
        if (Float.isNaN(this.minimapRecoveryBaseTargetDistance) == false) goto L608;
        this.minimapRecoveryBaseTargetDistance = this.minimapMoveStartTargetDistance;
    L608:
        if (this.minimapMovePending == false) goto L617;
        if (this.minimapReturning == true) goto L615;
        float r064 = this.minimapSteeringRotation + 0.72f;
    L612:
        this.minimapSteeringRotation = r064;
        if (this.minimapSteeringRotation <= 3.1415927f) goto L615;
        r064 = this.minimapSteeringRotation - 6.2831855f;
    L615:
        this.minimapMovePending = false;
    L617:
        r772 = r911;
        r317 = r108;
        goto L694
    L618:
        this.pendingTargetRecoveryStep = false;
        if (this.routeStallRecovery == true) goto L621;
    L623:
        String r1217 = r872;
    L625:
        if (this.minimapMovePending == true) goto L627;
    L635:
        this.randomStallCount = 0;
        if (this.minimapReturning == false) goto L640;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
    L640:
        if (this.minimapMovePending == false) goto L671;
        if (r336 == false) goto L669;
        float r735 = r734 * r95;
        float r065 = this.lastJoystickMoveX * this.joystickAxisX;
        float r189 = this.lastJoystickMoveY * this.joystickAxisY;
        r772 = r911;
        r317 = r108;
        double r929 = r626 * r911;
        double r627 = r735;
        if (Math.hypot(r929, r627) <= 4.0d) goto L668;
        r872 = r1217;
        double r1218 = r065;
        double r066 = r189;
        if (Math.hypot(r1218, r066) <= 4.0d) goto L670;
        float r067 = (float) Math.atan2(r066, r1218);
        float r190 = (float) Math.atan2(r627, r929);
    L647:
        r067 = r067 - r190;
        if (r067 <= 3.1415927f) goto L651;
        r190 = 6.2831855f;
    L651:
        if (r067 >= (-3.1415927f)) goto L653;
        r067 = r067 + 6.2831855f;
        goto L651
    L653:
        float r191 = this.minimapSteeringRotation;
    L654:
        r067 = r067 - r191;
        if (r067 <= 3.1415927f) goto L658;
        r191 = 6.2831855f;
    L658:
        if (r067 >= (-3.1415927f)) goto L660;
        r067 = r067 + 6.2831855f;
        goto L658
    L660:
        this.minimapSteeringRotation += r067 * 0.85f;
    L662:
        if (this.minimapSteeringRotation <= 3.1415927f) goto L665;
        this.minimapSteeringRotation -= 6.2831855f;
    L665:
        if (this.minimapSteeringRotation >= (-3.1415927f)) goto L667;
        this.minimapSteeringRotation += 6.2831855f;
        goto L665
    L667:
        this.prefs.edit().putFloat("minimapSteeringRotation_rot" + displayRotation(), this.minimapSteeringRotation).apply();
    L670:
        this.minimapMovePending = false;
        goto L694
    L668:
        r872 = r1217;
        goto L670
    L669:
        r772 = r911;
        r317 = r108;
        r872 = r1217;
        goto L670
    L671:
        r772 = r911;
        r317 = r108;
        r872 = r1217;
        if (Math.abs(this.lastJoystickMoveX) <= 0.3f) goto L683;
        if (Math.abs(r626) <= 0.003f) goto L683;
        if (((this.lastJoystickMoveX * r626) * this.joystickAxisX) >= r154) goto L678;
        this.wrongXDirectionCount++;
        int r068 = 0;
    L680:
        if (this.wrongXDirectionCount < 2) goto L683;
        this.joystickAxisX = -this.joystickAxisX;
        this.wrongXDirectionCount = r068;
        goto L683
    L678:
        r068 = 0;
        this.wrongXDirectionCount = 0;
    L683:
        if (Math.abs(this.lastJoystickMoveY) <= 0.3f) goto L694;
        if (Math.abs(r734) <= 0.003f) goto L694;
        if (((this.lastJoystickMoveY * r734) * this.joystickAxisY) >= r154) goto L689;
        this.wrongYDirectionCount++;
        int r069 = 0;
    L691:
        if (this.wrongYDirectionCount < 2) goto L694;
        this.joystickAxisY = -this.joystickAxisY;
        this.wrongYDirectionCount = r069;
        goto L694
    L689:
        r069 = 0;
        this.wrongYDirectionCount = 0;
        goto L691
    L627:
        if (this.minimapReturning == false) goto L635;
        if (r103 < (this.minimapMoveStartTargetDistance - Math.max(3.0f, r84))) goto L634;
        this.randomStallCount = Math.min(7, this.randomStallCount + 1);
        if (Float.isNaN(this.minimapRecoveryBaseTargetDistance) == false) goto L640;
        this.minimapRecoveryBaseTargetDistance = this.minimapMoveStartTargetDistance;
        goto L640
    L634:
        this.randomStallCount = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        goto L640
    L621:
        if (this.minimapMovePending == false) goto L623;
        this.routeStallRecovery = false;
        this.lostTargetReturning = false;
        this.returnMoveIndex = -1;
        this.randomMovePending = false;
        this.minimapMovePending = false;
        r1217 = r872;
        this.trackedReturnStatus = r1217;
        this.returnStatusUnchangedSince = 0;
        this.prefs.edit().putString(r144, "ROUTE RECOVERY · RESUMING MINIMAP RETURN").apply();
        goto L625
    L589:
        r88 = r1511;
        float r1512 = r862;
        if (r187 == false) goto L592;
        float r194 = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - r43) / r1512, 0.0f, 1.0f);
        r862 = r1512;
        float r628 = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - r44) / r1311, 0.0f, 1.0f);
        float r195 = -(r194 - this.randomMoveStartNavigateX);
        r154 = 0.0f;
        r734 = -(r628 - this.randomMoveStartNavigateY);
        r626 = r195;
        goto L593
    L592:
        r862 = r1512;
        r154 = 0.0f;
        r626 = r365;
        goto L593
    L585:
        r365 = r625;
        r382 = r153;
        r1511 = r88;
        r731 = this.prefs.getFloat(r1511, 0.5f);
        goto L586
    L581:
        r624 = this.prefs.getFloat(r124, 0.5f);
        goto L582
    L572:
        if (r187 == true) goto L576;
        if (r60 == true) goto L576;
        r336 = false;
    L576:
        r336 = true;
        goto L577
    L562:
        if (this.randomMoveStartNavigateValid == false) goto L564;
        r234 = r187;
        goto L570
    L564:
        if (r31 == true) goto L566;
    L568:
        r234 = false;
        goto L570
    L566:
        if ((r4 - this.prefs.getLong("playerAt", 0)) >= 1500) goto L568;
        r234 = true;
    L557:
        r187 = false;
        goto L559
    L540:
        r062 = r714;
        r623 = 900;
        goto L542
    L533:
        r117 = false;
        goto L534
    L526:
        this.handler.postDelayed(this.tick, 180);
        return;
    L528:
        r872 = r316;
        r322 = r66;
        r21 = r08;
        r715 = r1310;
        r1311 = r25;
        r88 = r372;
        r124 = r51;
        r862 = r310;
        r852 = r80;
        r162 = 100.0f;
        r182 = r910;
        r911 = r09;
        this.prefs.edit().putInt("currentWaypoint", this.routeIndex).putString(r144, "WAIT AT WAYPOINT " + (this.routeIndex + 1) + " · " + Math.max(1, ((this.waypointPauseUntil - r4) + 999) / 1000) + "s").apply();
    L529:
        r872 = r316;
        r322 = r66;
        r182 = r910;
        r21 = r08;
        r715 = r1310;
        r1311 = r25;
        r88 = r372;
        r124 = r51;
        r862 = r310;
        r911 = r09;
        r852 = r80;
        r162 = 100.0f;
        goto L531
    L508:
        if (this.lostTargetReturning == true) goto L515;
        if (this.targetRecoveryExhausted == true) goto L515;
        if (this.targetRecoveryMoves.isEmpty() == true) goto L514;
        this.lostTargetReturning = true;
        this.randomReturning = false;
        this.minimapReturning = false;
        this.minimapTargetReached = false;
        this.minimapArrivalConfirmations = 0;
        this.randomMovePending = false;
        this.minimapMovePending = false;
        this.pendingTargetRecoveryStep = false;
        this.returnMoveIndex = this.targetRecoveryMoves.size() - 1;
        this.nextRandomMoveAt = r4;
        this.prefs.edit().putBoolean(r87, false).putString(r144, "TARGET LOST · RETRACING RECORDED ROUTE").apply();
        goto L515
    L514:
        this.targetRecoveryExhausted = true;
        this.prefs.edit().putString(r144, "TARGET LOST · NO RECORDED ROUTE TO RETRACE").apply();
    L505:
        r116 = false;
        goto L506
    L473:
        if (this.returnStatusUnchangedSince <= 0) goto L483;
        if ((r4 - this.returnStatusUnchangedSince) < 3000) goto L483;
        if (this.targetRecoveryMoves.isEmpty() == true) goto L483;
        this.routeStallRecovery = true;
        this.lostTargetReturning = true;
        this.targetRecoveryExhausted = false;
        this.returnMoveIndex = this.targetRecoveryMoves.size() - 1;
        this.randomMovePending = false;
        this.minimapMovePending = false;
        this.pendingTargetRecoveryStep = false;
        this.nextRandomMoveAt = r4;
        this.prefs.edit().putBoolean(r87, false).apply();
    L480:
        if (this.routeStallRecovery == true) goto L483;
        this.trackedReturnStatus = r316;
        this.returnStatusUnchangedSince = 0;
    L450:
        if (this.minimapReturning == true) goto L452;
    L460:
        this.minimapReturnEnemyPause = false;
        this.minimapEnemyClearSince = 0;
        goto L463
    L452:
        if (this.minimapReturnEnemyPause == false) goto L460;
        if (this.minimapEnemyClearSince != 0) goto L457;
        this.minimapEnemyClearSince = r4;
    L457:
        if ((r4 - this.minimapEnemyClearSince) < 1000) goto L463;
        this.minimapReturnEnemyPause = false;
        this.minimapEnemyClearSince = 0;
        goto L463
    L431:
        if (this.minimapReturning == false) goto L435;
        if (r103 > r76) goto L435;
        this.minimapTargetReached = true;
        goto L435
    L423:
        if (this.minimapReturning == true) goto L429;
        if (this.randomExploreUntil <= 0) goto L429;
        if (r4 < this.randomExploreUntil) goto L429;
        this.minimapReturning = true;
        this.randomExploreWaitingAtBoundary = false;
        this.minimapTargetReached = false;
        this.minimapArrivalConfirmations = 0;
        this.randomStallCount = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.prefs.edit().putBoolean(r87, false).putString(r144, "7 SECOND EXPLORE COMPLETE · RETURNING TO TARGET").apply();
        goto L429
    L413:
        if (this.minimapReturning == true) goto L420;
        if (this.randomExploreUntil != 0) goto L420;
        if (r103 > r76) goto L419;
        this.randomExploreDirection = nextRandomExploreDirection();
        this.randomExploreUntil = 7000 + r4;
        this.randomExploreWaitingAtBoundary = false;
        this.prefs.edit().putString(r144, "AT TARGET · EXPLORING " + randomDirectionName(this.randomExploreDirection)).apply();
        r87 = r713;
        goto L421
    L419:
        this.minimapReturning = true;
        this.minimapTargetReached = false;
        this.minimapArrivalConfirmations = 0;
        this.randomExploreWaitingAtBoundary = false;
        r87 = r713;
        this.prefs.edit().putBoolean(r87, false).putString(r144, "RETURNING TO TARGET BEFORE EXPLORING").apply();
    L410:
        r112 = false;
        goto L411
    L462:
        r87 = r713;
        this.minimapReturning = false;
        this.minimapTargetReached = false;
        this.minimapArrivalConfirmations = 0;
        this.minimapRecoveryBaseTargetDistance = Float.NaN;
        this.minimapReturnEnemyPause = false;
        this.minimapEnemyClearSince = 0;
    L396:
        this.minimapTrackingWaitSince = 0;
        goto L397
    L362:
        if (this.minimapReturning == true) goto L388;
        if (r42 == false) goto L388;
        r482 = r26;
        if ((r4 - this.prefs.getLong("returnNavigateAt", 0)) >= 900) goto L389;
        float r070 = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - r43) / r310, 0.0f, 1.0f);
        float r196 = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - r44) / r25, 0.0f, 1.0f);
        if (this.navigateStationarySince != 0) goto L369;
    L380:
        r223 = r99;
    L381:
        this.navigateStationarySince = r4;
        this.navigateStationaryX = r070;
        this.navigateStationaryY = r196;
    L382:
        boolean r197 = false;
    L383:
        if (r197 == true) goto L385;
    L387:
        r262 = r197;
        goto L390
    L385:
        if (this.randomMovePending == true) goto L387;
        this.nextRandomMoveAt = Math.min(this.nextRandomMoveAt, r4);
        goto L387
    L369:
        if (Float.isNaN(this.navigateStationaryX) == true) goto L380;
        if (Float.isNaN(this.navigateStationaryY) == false) goto L373;
        r223 = r99;
        goto L381
    L373:
        r223 = r99;
        if (Math.hypot((r070 - this.navigateStationaryX) * r09, (r196 - this.navigateStationaryY) * r95) <= (0.012f * r138)) goto L377;
        this.navigateStationarySince = r4;
        this.navigateStationaryX = r070;
        this.navigateStationaryY = r196;
        goto L382
    L377:
        if ((r4 - this.navigateStationarySince) < 3000) goto L379;
        r197 = true;
        goto L383
    L379:
        r197 = false;
        goto L383
    L340:
        if (r315.equals("WAIT_GEM") == false) goto L357;
        if (this.prefs.getBoolean("gemFound", false) == false) goto L352;
        r252 = r98;
        if ((r4 - this.prefs.getLong("gemAt", 0)) >= 700) goto L354;
        if (this.prefs.getBoolean("handFound", false) == false) goto L354;
        if ((r4 - this.prefs.getLong("handAt", 0)) >= 700) goto L354;
        if (r4 < this.prefs.getLong("miningNextHandAt", 0)) goto L354;
        addScreenTap(r26, (this.prefs.getFloat("handX", 50.0f) * r63) / 100.0f, (this.prefs.getFloat("handY", 50.0f) * r83) / 100.0f);
        this.prefs.edit().putLong("miningNextHandAt", 900 + r4).putString(r144, "MINE REACHED · COLLECTING GEM").apply();
        r99 = "MINE_HAND";
        r40 = true;
    L354:
        if (this.prefs.getBoolean("gemFound", false) == false) goto L356;
        this.prefs.edit().putString(r144, "GEM FOUND · WAITING FOR HAND BUTTON").apply();
        goto L358
    L356:
        this.prefs.edit().putString(r144, "MINE REACHED · CHECKING FOR GEM").apply();
        goto L358
    L352:
        r252 = r98;
        goto L354
    L330:
        if (r315.equals("DIG") == false) goto L337;
        if (this.prefs.getBoolean("pickaxeFound", false) == true) goto L334;
    L336:
        r26 = r48;
        this.prefs.edit().putString(r144, "MINE REACHED · WAITING FOR PICKAXE").apply();
        r252 = r98;
        goto L358
    L334:
        if ((r4 - this.prefs.getLong("pickaxeAt", 0)) >= 700) goto L336;
        r26 = r48;
        addScreenTap(r26, (this.prefs.getFloat("pickaxeX", 50.0f) * r63) / 100.0f, (this.prefs.getFloat("pickaxeY", 50.0f) * r83) / 100.0f);
        this.prefs.edit().putString(r1310, "DIG_TAPPED").putString(r144, "MINE REACHED · USING PICKAXE").apply();
        r252 = r98;
        r40 = true;
        r99 = "MINE_DIG";
    L327:
        r111 = false;
        goto L328
    L314:
        if (r315.equals("DIG") == false) goto L316;
    L319:
        r714 = true;
        goto L321
    L316:
        if (r315.equals("DIG_TAPPED") == true) goto L319;
        if (r315.equals("WAIT_GEM") == false) goto L320;
    L304:
        r108 = false;
    L299:
        r98 = true;
        goto L300
    L293:
        r110 = false;
    L289:
        r153 = false;
        goto L290
    L280:
        if (r315.equals("SEEK") == false) goto L285;
        if (r232 == true) goto L285;
        if (r732 == false) goto L285;
        if (r65 == false) goto L285;
        r66 = true;
        goto L286
    L267:
        if ((r4 - r81) < 5000) goto L269;
        r712 = r97;
        r713 = r107;
        this.prefs.edit().putLong("miningIgnoreUntil", r4 + 20000).putLong("miningCompletedAt", r4).putString(r1310, "IDLE").putString(r144, "MINE COMPLETE · RESUMING BOT").apply();
        r315 = "IDLE";
        goto L271
    L258:
        if (r711.equals("DIG_TAPPED") == true) goto L263;
        if (r711.equals("WAIT_GEM") == true) goto L263;
        r314 = false;
        goto L264
    L251:
        r313 = false;
    L254:
        r144 = r362;
        r107 = r50;
        goto L256
    L253:
        r69 = r106;
        goto L254
    L239:
        if (r103 > r722) goto L241;
        r143 = true;
        goto L242
    L234:
        if (r64 > r722) goto L236;
        r65 = true;
        goto L237
    L231:
        r1310 = r71;
        r711 = r78;
    L228:
        r312 = false;
        goto L229
    L227:
        r80 = r18;
    L221:
        r19 = false;
    L215:
        r79 = false;
        goto L216
    L214:
        r71 = "miningPhase";
        r139 = r104;
        goto L215
    L204:
        r51 = r62;
        r52 = r123;
        if (r42 == false) goto L207;
    L206:
        r07 = (this.prefs.getFloat("returnNavigateY", 50.0f) - r44) / r25;
        goto L203
    L207:
        if (r74 == false) goto L206;
        r07 = this.prefs.getFloat(r82, 0.5f);
        goto L203
    L194:
        r93 = 0.0f;
        r136 = 1.0f;
        if (r42 == false) goto L197;
        r05 = (this.prefs.getFloat("returnNavigateX", 50.0f) - r43) / r310;
        goto L192
    L197:
        if (r74 == false) goto L199;
        r50 = r10;
        float r071 = this.prefs.getFloat(r62, 0.5f);
    L200:
        r06 = clamp(r071, r93, 1.0f);
        goto L193
    L199:
        r50 = r10;
        r071 = (this.prefs.getFloat("returnNavigateX", 50.0f) - r43) / r310;
        r93 = 0.0f;
    L185:
        r49 = r92;
        if (this.prefs.getBoolean("returnUsePlayerAnchor", true) == false) goto L189;
        if (r04 == true) goto L188;
    L189:
        r123 = false;
    L179:
        r74 = false;
        goto L180
    L178:
        r47 = r122;
        r48 = r135;
    L172:
        r42 = false;
        goto L173
    L171:
        r135 = r03;
        r41 = r17;
    L165:
        r122 = true;
    L160:
        r17 = false;
        goto L161
    L159:
        r37 = r12;
        r10 = r134;
    L151:
        r92 = false;
        goto L152
    L150:
        r38 = r9;
        r134 = "minimapTargetReached";
        goto L151
    L140:
        if (this.prefs.getBoolean("learnMap", true) == false) goto L145;
        if (r31 == false) goto L145;
        if ((r4 - this.prefs.getLong("playerAt", 0)) >= 1800) goto L145;
        recordMonsterLocation(this.prefs.getFloat(r62, 0.5f), this.prefs.getFloat(r82, 0.5f));
        goto L145
    L137:
        r33 = r133;
        r362 = "botState";
        goto L138
    L130:
        if ((r4 - r36) >= 650) goto L132;
        r232 = true;
        goto L133
    L124:
        if ((r4 - r36) >= 350) goto L126;
        r73 = true;
        goto L128
    L85:
        if (r32.equals("WAIT_TARGET_SEARCH") == false) goto L89;
        r39 = r8;
        String r383 = "";
        if (r4 < this.prefs.getLong("returnPhaseAt", r4 + 60000)) goto L91;
        this.prefs.edit().putString("returnFlow", "SEARCH_TARGET").putString("botState", "SEARCHING FOR MAP POINT").apply();
        r82 = "playerY";
        r62 = "playerX";
        r9 = r383;
    L120:
        r24 = r9;
        r16 = false;
    L91:
        if (r32.equals("SEARCH_TARGET") == false) goto L98;
        if (this.prefs.getBoolean("returnTargetFound", false) == false) goto L98;
        if ((r4 - this.prefs.getLong("returnTargetAt", 0)) >= 2500) goto L98;
        addScreenTap(r03, (this.prefs.getFloat("returnTargetX", 50.0f) * r132) / 100.0f, (this.prefs.getFloat("returnTargetY", 50.0f) * r72) / 100.0f);
        r24 = "TARGET";
        r82 = "playerY";
        r62 = "playerX";
        r9 = r383;
        r16 = true;
    L98:
        if (r32.equals("WAIT_NAV_SEARCH") == false) goto L103;
        if (r4 < this.prefs.getLong("returnPhaseAt", 60000 + r4)) goto L103;
        this.prefs.edit().putString("returnFlow", "SEARCH_NAVIGATE").putString("botState", "SEARCHING FOR NAVIGATE BUTTON").apply();
        r82 = "playerY";
        r62 = "playerX";
        r9 = r383;
    L103:
        if (r32.equals("SEARCH_NAVIGATE") == false) goto L110;
        if (this.prefs.getBoolean("returnNavigateFound", false) == false) goto L110;
        if ((r4 - this.prefs.getLong("returnNavigateAt", 0)) >= 2500) goto L110;
        addScreenTap(r03, (this.prefs.getFloat("returnNavigateX", 50.0f) * r132) / 100.0f, (this.prefs.getFloat("returnNavigateY", 50.0f) * r72) / 100.0f);
        r24 = "NAVIGATE";
        r82 = "playerY";
        r62 = "playerX";
        r9 = r383;
        r16 = true;
    L110:
        if (r32.equals("WAIT_TRAVEL") == true) goto L112;
    L118:
        r82 = "playerY";
        r62 = "playerX";
        r9 = r383;
        goto L120
    L112:
        if (r4 < this.prefs.getLong("returnPhaseAt", Long.MAX_VALUE)) goto L118;
        r9 = r383;
        SharedPreferences.Editor r198 = this.prefs.edit().putString("returnFlow", r9).putString("waypointTrail", r9).putString("randomTrail", r9).putBoolean("macroOriginReady", false).putLong("returnNextAt", ((long) (Math.max(1.0f, parse(this.prefs.getString("returnMinutes", "30"), 30.0f)) * 60000.0f)) + r4).putString("botState", "RETURN COMPLETE · MOVEMENT RESUMED");
        if (r31 == false) goto L116;
        r62 = "playerX";
        r82 = "playerY";
        r198.putFloat("macroOriginX", this.prefs.getFloat(r62, 0.5f)).putFloat("macroOriginY", this.prefs.getFloat(r82, 0.5f)).putBoolean("macroOriginReady", true);
    L117:
        r198.apply();
        this.randomMoves.clear();
        resetRandomTrailAtPlayer();
        this.randomReturning = false;
        this.returnMoveIndex = -1;
        this.randomReturnAt = ((long) (Math.max(1.0f, parse(this.prefs.getString("randomDuration", "300"), 300.0f)) * 1000.0f)) + r4;
        this.nextRandomMoveAt = r4;
        r24 = r9;
        r16 = false;
        r34 = false;
        goto L121
    L116:
        r82 = "playerY";
        r62 = "playerX";
        goto L117
    L89:
        r39 = r8;
        r383 = "";
        goto L91
    L119:
        r35 = r6;
        r34 = r7;
        r39 = r8;
        r82 = "playerY";
        r62 = "playerX";
        goto L120
    L59:
        if (this.prefs.getBoolean("monster", false) == false) goto L63;
        r31 = r13;
        if ((r4 - this.prefs.getLong("captureScanAt", 0)) >= 650) goto L64;
        boolean r199 = true;
    L65:
        final int r1219 = nextSequenceAction(false, r4, r199);
        if (r1219 < 0) goto L77;
        GestureDescription.Builder r736 = new GestureDescription.Builder();
        addTap(r736, "o" + r1219, r1219, false, r2, r1);
        if (r1219 != 0) goto L70;
        String r072 = "POTION";
    L73:
        this.prefs.edit().putString("lastAction", r072).putLong("lastActionAt", r4).apply();
        this.busy = true;
        if (dispatchGesture(r736.build(), new AnonymousClass3(this, r1219), this.handler) == true) goto L1227;
        this.nextOther[r1219] = r4 + 1000;
        this.otherInitialized[r1219] = true;
        this.busy = false;
        this.handler.postDelayed(this.tick, 250);
        return;
    L1227:
        return;
    L70:
        if (r1219 != 1) goto L72;
        r072 = "PASSIVE";
        goto L73
    L72:
        r072 = "OTHER " + (r1219 - 1);
        goto L73
    L77:
        r12 = r2;
        r8 = r1;
    L64:
        r199 = false;
        goto L65
    L63:
        r31 = r13;
        goto L64
    L55:
        r32 = this.prefs.getString("returnFlow", "");
        goto L56
    L44:
        if (r22 >= 1800) goto L46;
        r13 = true;
        goto L47
    }

    private int nextRandomExploreDirection() {
        if (this.randomExploreDirectionBagIndex < this.randomExploreDirectionBag.length) goto L15;
        int r1 = 0;
    L6:
        if (r1 >= this.randomExploreDirectionBag.length) goto L8;
        this.randomExploreDirectionBag[r1] = r1;
        r1 = r1 + 1;
        goto L6
    L8:
        int r12 = this.randomExploreDirectionBag.length - 1;
    L9:
        if (r12 <= 0) goto L12;
        int r2 = this.movementRandom.nextInt(r12 + 1);
        int r3 = this.randomExploreDirectionBag[r12];
        this.randomExploreDirectionBag[r12] = this.randomExploreDirectionBag[r2];
        this.randomExploreDirectionBag[r2] = r3;
        r12 = r12 - 1;
        goto L9
    L12:
        if (this.randomExploreDirectionBag[0] != this.lastRandomExploreDirection) goto L14;
        int r13 = this.movementRandom.nextInt(this.randomExploreDirectionBag.length - 1) + 1;
        int r22 = this.randomExploreDirectionBag[0];
        this.randomExploreDirectionBag[0] = this.randomExploreDirectionBag[r13];
        this.randomExploreDirectionBag[r13] = r22;
    L14:
        this.randomExploreDirectionBagIndex = 0;
    L15:
        int[] r0 = this.randomExploreDirectionBag;
        int r14 = this.randomExploreDirectionBagIndex;
        this.randomExploreDirectionBagIndex = r14 + 1;
        int r02 = r0[r14];
        this.lastRandomExploreDirection = r02;
        return r02;
    }

    private int nextRandomDirectionIndex(float r13, float r14) {
        if (this.randomDirectionBagIndex < this.randomDirectionBag.length) goto L12;
        int r0 = 0;
    L6:
        if (r0 >= this.randomDirectionBag.length) goto L8;
        this.randomDirectionBag[r0] = r0;
        r0 = r0 + 1;
        goto L6
    L8:
        int r02 = this.randomDirectionBag.length - 1;
    L9:
        if (r02 <= 0) goto L11;
        int r1 = this.movementRandom.nextInt(r02 + 1);
        int r4 = this.randomDirectionBag[r02];
        this.randomDirectionBag[r02] = this.randomDirectionBag[r1];
        this.randomDirectionBag[r1] = r4;
        r02 = r02 - 1;
        goto L9
    L11:
        this.randomDirectionBagIndex = 0;
    L12:
        int r132 = gridCell(r13);
        int r142 = gridCell(r14);
        int r03 = this.randomDirectionBagIndex;
        this.randomDirectionBagIndex = r03 + 1;
        this.edgeAvoidingMove = false;
        int[] r42 = new int[8];
        int r5 = Integer.MAX_VALUE;
        int r6 = 0;
        int r7 = 0;
        byte r8 = 2147483647;
    L14:
        if (r6 >= this.randomDirectionBag.length) goto L25;
        int r9 = this.randomDirectionBag[(r03 + r6) % this.randomDirectionBag.length];
        int r10 = predictedHeading(r9);
        if (directionBlockedNear(r132, r142, r10) == true) goto L23;
        byte r102 = this.visitedMoveCount[r142][r132][r10];
        if (r102 >= r8) goto L20;
        r7 = 0;
        r8 = r102;
    L20:
        if (r102 != r8) goto L24;
        r42[r7] = r9;
        r7 = r7 + 1;
    L24:
        r6 = r6 + 1;
        goto L14
    L23:
        this.edgeAvoidingMove = true;
        goto L24
    L25:
        if (r7 <= 0) goto L35;
        int r43 = r42[this.movementRandom.nextInt(r7)];
        int r62 = 0;
    L28:
        if (r62 >= this.randomDirectionBag.length) goto L33;
        int r82 = r03 + r62;
        if (this.randomDirectionBag[r82 % this.randomDirectionBag.length] == r43) goto L31;
        r62 = r62 + 1;
        goto L28
    L31:
        int r83 = r82 % this.randomDirectionBag.length;
    L34:
        int r63 = this.randomDirectionBag[r03];
        this.randomDirectionBag[r03] = r43;
        this.randomDirectionBag[r83] = r63;
    L36:
        if (r43 >= 0) goto L48;
        int[] r04 = new int[8];
        int r44 = 0;
        int r64 = 0;
    L38:
        if (r44 >= 8) goto L45;
        int r72 = blockedScoreNear(r132, r142, predictedHeading(r44));
        if (r72 >= r5) goto L42;
        r64 = 0;
        r5 = r72;
    L42:
        if (r72 != r5) goto L44;
        r04[r64] = r44;
        r64 = r64 + 1;
    L44:
        r44 = r44 + 1;
        goto L38
    L45:
        r43 = r04[this.movementRandom.nextInt(Math.max(1, r64))];
        updateBlockedNeighborhood(r132, r142, predictedHeading(r43), false);
        if (this.prefs.getBoolean("learnMap", true) == false) goto L48;
        saveMapLearning();
    L48:
        this.lastRandomDirectionIndex = r43;
        return r43;
    L33:
        r83 = r03;
        goto L34
    L35:
        r43 = -1;
        goto L36
    }

    private String learningKey(String r5) {
        String r1 = "Sw-Moonlit";
        if (this.prefs == null) goto L7;
        r1 = this.prefs.getString("macroMap", "Sw-Moonlit");
    L7:
        return "learned_" + r1.replaceAll("[^A-Za-z0-9]", "_") + "_" + r5;
    }

    private void loadMapLearning(String r12) {
        this.loadedLearningMap = r12;
        String r122 = this.prefs.getString(learningKey("edges"), "");
        int r2 = 0;
        int r3 = 0;
    L4:
        if (r2 >= EDGE_GRID_SIZE) goto L16;
        int r6 = 0;
    L6:
        if (r6 >= EDGE_GRID_SIZE) goto L15;
        int r7 = 0;
    L8:
        if (r7 >= 8) goto L14;
        byte[] r8 = this.blockedMoveCount[r2][r6];
        if (r3 >= r122.length()) goto L12;
        int r9 = r3 + 1;
        int r32 = Math.max(0, Math.min(3, r122.charAt(r3) - '0'));
    L13:
        r8[r7] = (byte) r32;
        r7 = r7 + 1;
        r3 = r9;
        goto L8
    L12:
        r9 = r3;
        r32 = 0;
        goto L13
    L14:
        r6 = r6 + 1;
        goto L6
    L15:
        r2 = r2 + 1;
        goto L4
    L16:
        String r123 = this.prefs.getString(learningKey("visited"), "");
        int r22 = 0;
        int r33 = 0;
    L17:
        if (r22 >= EDGE_GRID_SIZE) goto L29;
        int r62 = 0;
    L19:
        if (r62 >= EDGE_GRID_SIZE) goto L28;
        int r72 = 0;
    L21:
        if (r72 >= 8) goto L27;
        byte[] r82 = this.visitedMoveCount[r22][r62];
        if (r33 >= r123.length()) goto L25;
        int r92 = r33 + 1;
        int r34 = Math.max(0, Math.min(9, r123.charAt(r33) - '0'));
    L26:
        r82[r72] = (byte) r34;
        r72 = r72 + 1;
        r33 = r92;
        goto L21
    L25:
        r92 = r33;
        r34 = 0;
        goto L26
    L27:
        r62 = r62 + 1;
        goto L19
    L28:
        r22 = r22 + 1;
        goto L17
    L29:
        String[] r124 = this.prefs.getString(learningKey("headings"), "").split(",");
        int r1 = 0;
    L30:
        if (r1 >= 8) goto L41;
        this.learnedMoveHeading[r1] = false;
        int r35 = r1 * 2;
        int r5 = r35 + 1;
        if (r124.length <= r5) goto L40;
        this.learnedMoveHeadingX[r1] = Float.parseFloat(r124[r35]);     // Catch: Exception -> L39
        this.learnedMoveHeadingY[r1] = Float.parseFloat(r124[r5]);     // Catch: Exception -> L39
        boolean[] r23 = this.learnedMoveHeading;     // Catch: Exception -> L39
        if (Math.hypot(this.learnedMoveHeadingX[r1], this.learnedMoveHeadingY[r1]) <= 0.1d) goto L36;
        boolean r36 = true;
    L37:
        r23[r1] = r36;     // Catch: Exception -> L39
        goto L40
    L36:
        r36 = false;
    L40:
        r1 = r1 + 1;
        goto L30
    L41:
        this.learningNextSpotAt = this.prefs.getLong("learningNextSpotAt", 0);
    }

    private void saveMapLearning() {
        StringBuilder r0 = new StringBuilder(1152);
        StringBuilder r2 = new StringBuilder(1152);
        StringBuilder r1 = new StringBuilder();
        int r3 = 0;
        int r4 = 0;
    L4:
        if (r4 >= EDGE_GRID_SIZE) goto L12;
        int r7 = 0;
    L6:
        if (r7 >= EDGE_GRID_SIZE) goto L11;
        int r8 = 0;
    L8:
        if (r8 >= 8) goto L10;
        r0.append((char) (Math.max(0, Math.min(3, this.blockedMoveCount[r4][r7][r8])) + 48));
        r2.append((char) (Math.max(0, Math.min(9, this.visitedMoveCount[r4][r7][r8])) + 48));
        r8 = r8 + 1;
        goto L8
    L10:
        r7 = r7 + 1;
        goto L6
    L11:
        r4 = r4 + 1;
    L12:
        if (r3 >= 8) goto L24;
        if (r3 <= 0) goto L16;
        r1.append(',');
    L16:
        String r72 = "0";
        if (this.learnedMoveHeading[r3] == false) goto L19;
        String r6 = Float.toString(this.learnedMoveHeadingX[r3]);
    L20:
        StringBuilder r42 = r1.append(r6).append(',');
        if (this.learnedMoveHeading[r3] == false) goto L23;
        r72 = Float.toString(this.learnedMoveHeadingY[r3]);
    L23:
        r42.append(r72);
        r3 = r3 + 1;
        goto L12
    L19:
        r6 = "0";
        goto L20
    L24:
        this.prefs.edit().putString(learningKey("edges"), r0.toString()).putString(learningKey("visited"), r2.toString()).putString(learningKey("headings"), r1.toString()).apply();
    }

    private void recordMonsterLocation(float r13, float r14) {
        String r0 = learningKey("monsters");
        String r1 = this.prefs.getString(r0, "");
        if (r1.isEmpty() == false) goto L5;
        String[] r12 = new String[0];
    L6:
        int r3 = r12.length;
        int r6 = 0;
    L8:
        if (r6 >= r3) goto L19;
        if (r12[r6].split(",").length != 2) goto L18;
        if (Math.hypot(r13 - Float.parseFloat(r7[0]), r14 - Float.parseFloat(r7[1])) >= 0.035d) goto L18;
        return;
    L18:
        r6 = r6 + 1;
        goto L8
    L19:
        float r132 = clamp(r13, 0.0f, 1.0f);
        float r142 = clamp(r14, 0.0f, 1.0f);
        if (this.prefs.getBoolean("randomMode", false) == false) goto L22;
        String r32 = "randomTrail";
    L23:
        String r2 = this.prefs.getString(r32, "");
        if (r2.isEmpty() == false) goto L26;
        String[] r22 = new String[0];
    L28:
        if (r22.length != 0) goto L30;
        boolean r4 = true;
    L31:
        if (r4 == false) goto L70;
    L43:
        String r133 = String.format(Locale.US, "%.4f,%.4f", new Object[]{Float.valueOf(r132), Float.valueOf(r142)});
        SharedPreferences.Editor r143 = this.prefs.edit();
        if (r4 == false) goto L56;
        StringBuilder r42 = new StringBuilder();
        int r7 = Math.max(0, r22.length - 1998);
    L47:
        if (r7 >= r22.length) goto L53;
        if (r42.length() <= 0) goto L51;
        r42.append(';');
    L51:
        r42.append(r22[r7]);
        r7 = r7 + 1;
        goto L47
    L53:
        if (r42.length() <= 0) goto L55;
        r42.append(';');
    L55:
        r42.append(r133);
        r143.putString(r32, r42.toString());
    L56:
        StringBuilder r23 = new StringBuilder();
        int r33 = Math.max(0, r12.length - 119);
    L58:
        if (r33 >= r12.length) goto L64;
        if (r23.length() <= 0) goto L62;
        r23.append(';');
    L62:
        r23.append(r12[r33]);
        r33 = r33 + 1;
        goto L58
    L64:
        if (r23.length() <= 0) goto L66;
        r23.append(';');
    L66:
        r23.append(r133);
        r143.putString(r0, r23.toString()).apply();
        return;
    L70:
        if (r22[r22.length - 1].split(",").length != 2) goto L40;
        if (Math.hypot(r132 - Float.parseFloat(r4[0]), r142 - Float.parseFloat(r4[1])) >= 0.0035d) goto L40;
        r4 = false;
    L40:
        r4 = true;
    L42:
        r4 = true;
        goto L43
    L30:
        r4 = false;
        goto L31
    L26:
        r22 = r2.split(";");
        goto L28
    L22:
        r32 = "waypointTrail";
        goto L23
    L5:
        r12 = r1.split(";");
        goto L6
    }

    private boolean hasRevisitMonsterLocation(float r1, float r2, float r3, float r4, float r5, float r6, float r7, float r8) {
        if (nearestMonsterLocation(r1, r2, r3, r4, r5, r6, r7, r8) == null) goto L5;
        return true;
    L5:
        return false;
    }

    private float[] nearestMonsterLocation(float r22, float r23, float r24, float r25, float r26, float r27, float r28, float r29) {
        float r2 = r28;
        String r0 = this.prefs.getString(learningKey("monsters"), "");
        float[] r4 = null;
        if (r0.isEmpty() == false) goto L5;
        return null;
    L5:
        float r3 = this.prefs.getFloat("learningIgnoredX", -10.0f);
        float r5 = this.prefs.getFloat("learningIgnoredY", -10.0f);
        char r7 = 1;
        char r8 = 0;
        if (this.prefs.getLong("learningIgnoreUntil", 0) <= System.currentTimeMillis()) goto L8;
        boolean r6 = true;
    L9:
        String[] r9 = r0.split(";");
        int r10 = r9.length;
        double r11 = Double.MAX_VALUE;
        int r13 = 0;
    L10:
        if (r13 >= r10) goto L57;
        String[] r02 = r9[r13].split(",");
        if (r02.length == 2) goto L60;
        float r17 = r5;
        boolean r18 = r6;
        String[] r16 = r9;
    L33:
        char r62 = 0;
        r7 = 1;
    L56:
        r13 = r13 + 1;
        r2 = r28;
        r8 = r62;
        r9 = r16;
        r5 = r17;
        r6 = r18;
        goto L10
    L60:
        float r14 = Float.parseFloat(r02[r8]);     // Catch: Exception -> L54
        float r03 = Float.parseFloat(r02[r7]);     // Catch: Exception -> L54
        if (r6 == false) goto L24;
        r16 = r9;
        r17 = r5;
        r18 = r6;
        if (Math.hypot(r14 - r3, r03 - r5) < 0.035d) goto L33;
    L26:
        if (r2 > 0.0f) goto L28;
    L30:
        double r52 = (r14 - r22) * r26;     // Catch: Exception -> L21
        double r72 = (r03 - r23) * r27;     // Catch: Exception -> L21
        if (Math.hypot(r52, r72) > r29) goto L33;
        double r1 = Math.hypot(r52, r72);     // Catch: Exception -> L52
        if (r1 < r11) goto L64;
        r62 = 0;
        r7 = 1;
        goto L56
    L64:
        float[] r53 = new float[2];     // Catch: Exception -> L47
        r62 = 0;
        r53[0] = r14;     // Catch: Exception -> L45
        r7 = 1;
        r53[1] = r03;     // Catch: Exception -> L43
        r11 = r1;
        r4 = r53;
    L50:
        r11 = r1;
    L49:
        r7 = 1;
    L48:
        r62 = 0;
        goto L49
    L28:
        if (Math.hypot((r14 - r24) * r26, (r03 - r25) * r27) <= r2) goto L30;
    L23:
        r62 = 0;
        r7 = 1;
        goto L56
    L24:
        r17 = r5;
        r18 = r6;
        r16 = r9;
    L55:
        r17 = r5;
        r18 = r6;
        r62 = r8;
        r16 = r9;
        goto L56
    L57:
        return r4;
    L8:
        r6 = false;
        goto L9
    }

    private int gridCell(float r3) {
        return Math.max(0, Math.min(11, (int) (clamp(r3, 0.0f, 1.0f) * 12.0f)));
    }

    private int headingIndex(float r7, float r8) {
        double r0 = r7;
        double r72 = r8;
        if (Math.hypot(r0, r72) >= 1.0E-4d) goto L7;
        return 0;
    L7:
        return ((Math.round(((float) Math.atan2(r72, r0)) / 0.7853982f) % 8) + 8) % 8;
    }

    private int learnedHeadingForInput(int r3) {
        if (this.learnedMoveHeading[r3] == true) goto L5;
        return r3;
    L5:
        return headingIndex(this.learnedMoveHeadingX[r3], this.learnedMoveHeadingY[r3]);
    }

    private int predictedHeading(int r5) {
        double r0 = r5 * 0.7853982f;
        return learnedHeadingForInput(headingIndex(((float) Math.cos(r0)) * this.joystickAxisX, ((float) Math.sin(r0)) * this.joystickAxisY));
    }

    private void clearBlockedNeighborhood(int r7, int r8) {
        int r0 = Math.max(0, r8 - 1);
    L4:
        if (r0 > Math.min(11, r8 + 1)) goto L15;
        int r2 = Math.max(0, r7 - 1);
    L7:
        if (r2 > Math.min(11, r7 + 1)) goto L13;
        int r3 = 0;
    L10:
        if (r3 >= 8) goto L12;
        this.blockedMoveCount[r0][r2][r3] = 0;
        r3 = r3 + 1;
        goto L10
    L12:
        r2 = r2 + 1;
        goto L7
    L13:
        r0 = r0 + 1;
        goto L4
    L15:
        if (this.prefs.getBoolean("learnMap", true) == false) goto L21;
        saveMapLearning();
        return;
    }

    private int blockedScoreNear(int r7, int r8, int r9) {
        int r0 = Math.max(0, r8 - 1);
        int r2 = 0;
    L4:
        if (r0 > Math.min(11, r8 + 1)) goto L10;
        int r3 = Math.max(0, r7 - 1);
    L7:
        if (r3 > Math.min(11, r7 + 1)) goto L9;
        r2 = r2 + this.blockedMoveCount[r0][r3][r9];
        r3 = r3 + 1;
        goto L7
    L9:
        r0 = r0 + 1;
        goto L4
    L10:
        return r2;
    }

    private boolean directionBlockedNear(int r7, int r8, int r9) {
        int r0 = Math.max(0, r8 - 1);
    L4:
        if (r0 > Math.min(11, r8 + 1)) goto L13;
        int r3 = Math.max(0, r7 - 1);
    L7:
        if (r3 > Math.min(11, r7 + 1)) goto L12;
        if (this.blockedMoveCount[r0][r3][r9] > 0) goto L10;
        r3 = r3 + 1;
        goto L7
    L10:
        return true;
    L12:
        r0 = r0 + 1;
        goto L4
    L13:
        return false;
    }

    private void updateBlockedNeighborhood(int r7, int r8, int r9, boolean r10) {
        int r0 = Math.max(0, r8 - 1);
    L4:
        if (r0 > Math.min(11, r8 + 1)) goto L17;
        int r2 = Math.max(0, r7 - 1);
    L7:
        if (r2 > Math.min(11, r7 + 1)) goto L16;
        if (r10 == false) goto L13;
        if (this.blockedMoveCount[r0][r2][r9] >= 3) goto L15;
        byte[] r4 = this.blockedMoveCount[r0][r2];
        r4[r9] = (byte) (r4[r9] + 1);
    L15:
        r2 = r2 + 1;
        goto L7
    L13:
        if (this.blockedMoveCount[r0][r2][r9] <= 0) goto L15;
        this.blockedMoveCount[r0][r2][r9] = (byte) (r4[r9] - 1);
        goto L15
    L16:
        r0 = r0 + 1;
        goto L4
    }

    private int closestCommandForHeading(float r9, float r10) {
        if (Math.hypot(r9, r10) < 1.0E-4d) goto L5;
        int r0 = 0;
        float r3 = -3.4028235E38f;
        int r2 = 0;
    L7:
        if (r0 >= 8) goto L12;
        double r4 = (((double) predictedHeading(r0)) * 3.141592653589793d) / 4.0d;
        float r6 = (((float) Math.cos(r4)) * r9) + (((float) Math.sin(r4)) * r10);
        if (r6 <= r3) goto L11;
        r2 = r0;
        r3 = r6;
    L11:
        r0 = r0 + 1;
        goto L7
    L12:
        return r2;
    L5:
        return this.movementRandom.nextInt(8);
    }

    private void learnEdgeFromMove(float r8, float r9, boolean r10) {
        if (this.pendingRandomDirection >= 0) goto L5;
        return;
    L5:
        if (this.pendingRandomDirection >= 8) goto L26;
        int r0 = gridCell(this.randomMoveStartX);
        int r1 = gridCell(this.randomMoveStartY);
        if (r10 == false) goto L19;
        updateBlockedNeighborhood(r0, r1, headingIndex(r8, r9), false);
        int r102 = learnedHeadingForInput(this.pendingRandomDirection);
        if (this.visitedMoveCount[r1][r0][r102] >= 9) goto L12;
        byte[] r02 = this.visitedMoveCount[r1][r0];
        r02[r102] = (byte) (r02[r102] + 1);
    L12:
        float r103 = (float) Math.hypot(r8, r9);
        if (r103 <= 1.0E-4f) goto L20;
        float r82 = r8 / r103;
        float r92 = r9 / r103;
        int r104 = this.pendingRandomDirection;
        if (this.learnedMoveHeading[r104] == false) goto L17;
        float r03 = (this.learnedMoveHeadingX[r104] * 0.35f) + (r82 * 0.65f);
        float r83 = (this.learnedMoveHeadingY[r104] * 0.35f) + (r92 * 0.65f);
        float r93 = (float) Math.hypot(r03, r83);
        float r04 = r03 / r93;
        r92 = r83 / r93;
        r82 = r04;
    L17:
        this.learnedMoveHeadingX[r104] = r82;
        this.learnedMoveHeadingY[r104] = r92;
        this.learnedMoveHeading[r104] = true;
    L20:
        this.pendingRandomDirection = -1;
        if (this.prefs.getBoolean("learnMap", true) == false) goto L25;
        saveMapLearning();
        return;
    L25:
        return;
    L19:
        updateBlockedNeighborhood(r0, r1, learnedHeadingForInput(this.pendingRandomDirection), true);
        goto L20
    }

    private String randomDirectionName(int r9) {
        return new String[]{"E", "SE", "S", "SW", "W", "NW", "N", "NE"}[r9];
    }

    private void trackRepeatedJoystickHeading(float r5, float r6) {
        if (this.prefs.getBoolean("randomMode", false) == true) goto L5;
    L17:
        this.lastIssuedJoystickHeading = -1;
        this.sameJoystickMoveCount = 0;
        return;
    L5:
        if (this.prefs.getBoolean("returnEnabled", false) == false) goto L17;
        if (this.prefs.getBoolean("learnMap", true) == false) goto L17;
        int r52 = headingIndex(r5, r6);
        if (r52 != this.lastIssuedJoystickHeading) goto L12;
        this.sameJoystickMoveCount++;
    L14:
        if (this.sameJoystickMoveCount < 3) goto L19;
        this.repeatedMoveRecoveryPending = true;
        this.sameJoystickMoveCount = 0;
        return;
    L19:
        return;
    L12:
        this.lastIssuedJoystickHeading = r52;
        this.sameJoystickMoveCount = 1;
        goto L14
    }

    private void addJoystickMove(GestureDescription.Builder r14, float r15, float r16, float r17, float r18, float r19, long r20, int r22, int r23) {
        captureRandomMoveNavigateOrigin();
        this.lastJoystickMoveX = r17;
        this.lastJoystickMoveY = r18;
        float r9 = r17 * this.joystickAxisX;
        float r10 = r18 * this.joystickAxisY;
        float r11 = (float) Math.hypot(r9, r10);
        if (r11 >= 1.0E-4f) goto L5;
        return;
    L5:
        recordTargetRecoveryMove(r17, r18, r19, r20);
        trackRepeatedJoystickHeading(r9, r10);
        float r0 = clamp(r15 + ((r9 / r11) * r19), 2.0f, r22 - 2);
        float r1 = clamp(r16 + ((r10 / r11) * r19), 2.0f, r23 - 2);
        Path r2 = new Path();
        r2.moveTo(r15, r16);
        r2.lineTo(r0, r1);
        r14.addStroke(new GestureDescription.StrokeDescription(r2, 0, Math.max(100, r20)));
    }

    private void addJoystickRecoveryArc(GestureDescription.Builder r15, float r16, float r17, float r18, float r19, float r20, long r21, int r23, int r24, float r25, float r26) {
        this.lastJoystickMoveX = r18;
        this.lastJoystickMoveY = r19;
        float r3 = r18 * this.joystickAxisX;
        float r4 = r19 * this.joystickAxisY;
        float r5 = (float) Math.hypot(r3, r4);
        if (r5 >= 0.5f) goto L6;
        return;
    L6:
        if (r5 <= r20) goto L8;
        float r52 = r20 / r5;
        r3 = r3 * r52;
        r4 = r4 * r52;
        r5 = r20;
    L8:
        float r6 = r3 / r5;
        float r7 = r4 / r5;
        float r8 = r23 - 2;
        float r32 = clamp(r3 + r16, 2.0f, r8);
        float r10 = r24 - 2;
        float r42 = clamp(r4 + r17, 2.0f, r10);
        float r53 = Math.min(r5 * 0.48f, 0.48f * r20);
        float r11 = Math.min(r26, 0.3f * r20);
        float r82 = clamp(((r6 * r53) + r16) - ((r7 * r11) * r25), 2.0f, r8);
        float r54 = clamp((r17 + (r7 * r53)) + ((r6 * r11) * r25), 2.0f, r10);
        Path r62 = new Path();
        r62.moveTo(r16, r17);
        r62.quadTo(r82, r54, r32, r42);
        r15.addStroke(new GestureDescription.StrokeDescription(r62, 0, Math.max(100, r21)));
    }

    private void addJoystickOffset(GestureDescription.Builder r15, float r16, float r17, float r18, float r19, float r20, long r21, int r23, int r24) {
        captureRandomMoveNavigateOrigin();
        this.lastJoystickMoveX = r18;
        this.lastJoystickMoveY = r19;
        float r10 = r18 * this.joystickAxisX;
        float r11 = r19 * this.joystickAxisY;
        float r12 = (float) Math.hypot(r10, r11);
        if (r12 >= 0.5f) goto L5;
        return;
    L5:
        recordTargetRecoveryMove(r18, r19, Math.min(r12, r20), r21);
        trackRepeatedJoystickHeading(r10, r11);
        if (r12 <= r20) goto L8;
        float r0 = r20 / r12;
        r10 = r10 * r0;
        r11 = r11 * r0;
    L8:
        float r02 = clamp(r16 + r10, 2.0f, r23 - 2);
        float r1 = clamp(r17 + r11, 2.0f, r24 - 2);
        Path r2 = new Path();
        r2.moveTo(r16, r17);
        r2.lineTo(r02, r1);
        r15.addStroke(new GestureDescription.StrokeDescription(r2, 0, Math.max(100, r21)));
    }

    private void captureRandomMoveNavigateOrigin() {
        this.randomMoveStartNavigateValid = false;
        if (this.prefs.getBoolean("randomMode", false) == true) goto L5;
        return;
    L5:
        if (this.prefs.getBoolean("returnEnabled", false) == false) goto L20;
        long r1 = System.currentTimeMillis();
        if (this.prefs.getBoolean("returnNavigateFound", false) == true) goto L10;
        return;
    L10:
        if ((r1 - this.prefs.getLong("returnNavigateAt", 0)) >= 1800) goto L19;
        float r12 = miniPct("miniX", "76");
        float r2 = miniPct("miniY", "0");
        float r3 = Math.max(1.0f, miniPct("miniW", "15.3"));
        float r5 = Math.max(1.0f, miniPct("miniH", "21"));
        this.randomMoveStartNavigateX = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - r12) / r3, 0.0f, 1.0f);
        this.randomMoveStartNavigateY = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - r2) / r5, 0.0f, 1.0f);
        this.randomMoveStartNavigateValid = true;
        if (this.prefs.getBoolean("minimapTargetReached", false) == false) goto L18;
        this.prefs.edit().putBoolean("minimapTargetReached", false).apply();
        return;
    L18:
        return;
    L19:
        return;
    }

    private void recordTargetRecoveryMove(float r11, float r12, float r13, long r14) {
        if (this.prefs.getBoolean("randomMode", false) == true) goto L5;
        return;
    L5:
        if (this.prefs.getBoolean("returnEnabled", false) == true) goto L7;
        return;
    L7:
        if (this.lostTargetReturning == true) goto L16;
        this.targetRecoveryMoves.add(new RandomStep(r11, r12, Math.max(dp(8.0f), r13), 0.0f, Math.max(180, r14)));
        if (this.targetRecoveryMoves.size() <= 80) goto L12;
        this.targetRecoveryMoves.remove(0);
    L12:
        this.pendingTargetRecoveryStep = true;
        return;
    }

    private void discardPendingTargetRecoveryMove() {
        if (this.pendingTargetRecoveryStep == true) goto L6;
        return;
    L6:
        if (this.targetRecoveryMoves.isEmpty() == true) goto L8;
        this.targetRecoveryMoves.remove(this.targetRecoveryMoves.size() - 1);
    L8:
        this.pendingTargetRecoveryStep = false;
    }

    private void addWaypointMove(GestureDescription.Builder r17, float r18, float r19, float r20, int r21, int r22) {
        float r1 = r21;
        float r0 = (miniPct("miniX", "70") * r1) / 100.0f;
        float r4 = r22;
        float r3 = (miniPct("miniY", "3") * r4) / 100.0f;
        float r5 = Math.max(1.0f, (miniPct("miniW", "15.3") * r1) / 100.0f);
        float r7 = Math.max(1.0f, (miniPct("miniH", "21") * r4) / 100.0f);
        float r8 = this.prefs.getFloat("playerX", 0.5f);
        float r12 = this.prefs.getFloat("playerY", 0.5f);
        float r14 = r8 + r18;
        float r15 = r12 + r19;
        float r52 = (r0 + (r14 * r5)) - ((r8 * r5) + r0);
        float r72 = (r3 + (r15 * r7)) - ((r12 * r7) + r3);
        if (((float) Math.hypot(r52, r72)) >= 0.5f) goto L5;
        return;
    L5:
        float r2 = (pct("stickX", "28") * r1) / 100.0f;
        float r32 = (pct("stickY", "84") * r4) / 100.0f;
        float r6 = Math.max(1.0f, (pct("radius", "8") * Math.min(r21, r22)) / 100.0f);
        if (r20 >= 0.08f) goto L10;
        long r02 = 220;
    L13:
        addJoystickMove(r17, r2, r32, r52, r72, r6, r02, r21, r22);
        return;
    L10:
        if (r20 >= 0.2f) goto L12;
        r02 = 340;
        goto L13
    L12:
        r02 = 460;
        goto L13
    }

    private void resetRandomTrailAtPlayer() {
        resetRandomTrailAtPlayer(this.prefs.getFloat("playerX", 0.5f), this.prefs.getFloat("playerY", 0.5f));
    }

    private void resetRandomTrailAtPlayer(float r6, float r7) {
        this.randomMapX = r6;
        this.randomStartX = r6;
        this.randomMapY = r7;
        this.randomStartY = r7;
        this.prefs.edit().putFloat("macroOriginX", this.randomStartX).putFloat("macroOriginY", this.randomStartY).putBoolean("macroOriginReady", true).putString("randomTrail", String.format(Locale.US, "%.4f,%.4f", new Object[]{Float.valueOf(this.randomStartX), Float.valueOf(this.randomStartY)})).apply();
    }

    private float mapViewX(float r6, float r7) {
        float r0 = Math.min(dp(11.0f), Math.max(0.0f, r7 * 0.5f));
        if (this.prefs.getBoolean("macroOriginReady", false) == false) goto L5;
        SharedPreferences r2 = this.prefs;
        String r3 = "macroOriginX";
    L7:
        return clamp(((r6 - r2.getFloat(r3, 0.5f)) + 0.5f) * r7, r0, Math.max(r0, r7 - r0));
    L5:
        r2 = this.prefs;
        r3 = "playerX";
        goto L7
    }

    private float mapViewY(float r6, float r7) {
        float r0 = Math.min(dp(11.0f), Math.max(0.0f, r7 * 0.5f));
        if (this.prefs.getBoolean("macroOriginReady", false) == false) goto L5;
        SharedPreferences r2 = this.prefs;
        String r3 = "macroOriginY";
    L7:
        return clamp(((r6 - r2.getFloat(r3, 0.5f)) + 0.5f) * r7, r0, Math.max(r0, r7 - r0));
    L5:
        r2 = this.prefs;
        r3 = "playerY";
        goto L7
    }

    private void recordRandomMove(float r3, float r4, float r5) {
        this.randomMapX = clamp(this.randomMapX + (r3 * r5), 0.02f, 0.98f);
        this.randomMapY = clamp(this.randomMapY + (r4 * r5), 0.02f, 0.98f);
    }

    private void drawRandomTrail(Canvas r19, Paint r20, float r21, float r22, float r23) {
        if (this.prefs.getBoolean("randomMode", false) == true) goto L5;
        return;
    L5:
        String r0 = this.prefs.getString("randomTrail", "");
        if (r0.isEmpty() == false) goto L8;
        String[] r02 = new String[0];
    L9:
        String[] r11 = r02;
        r20.setStyle(Paint.Style.STROKE);
        r20.setStrokeWidth(r23);
        r20.setColor(-65281);
        int r12 = r11.length;
        float r13 = -1.0f;
        float r14 = -1.0f;
        int r15 = 0;
    L11:
        if (r15 >= r12) goto L23;
        String[] r2 = r11[r15].split(",");
        if (r2.length != 2) goto L21;
        float r16 = mapViewX(Float.parseFloat(r2[0]), r21);     // Catch: Exception -> L19
        float r17 = mapViewY(Float.parseFloat(r2[1]), r22);     // Catch: Exception -> L19
        if (r13 < 0.0f) goto L18;
        r19.drawLine(r13, r14, r16, r17, r20);     // Catch: Exception -> L19
    L18:
        r13 = r16;
        r14 = r17;
    L21:
        r15 = r15 + 1;
        goto L11
    L23:
        if (r13 < 0.0f) goto L25;
        r20.setStyle(Paint.Style.FILL);
        r19.drawCircle(r13, r14, 1.8f * r23, r20);
    L25:
        r20.setStyle(Paint.Style.FILL);
        return;
    L8:
        r02 = r0.split(";");
        goto L9
    }

    private boolean advanceWaypoint(List<Point> r5, boolean r6, boolean r7, long r8) {
        if (r5.isEmpty() == false) goto L5;
        return false;
    L5:
        int r0 = this.routeIndex + 1;
        if (r0 < r5.size()) goto L15;
        if (r6 == true) goto L14;
        SharedPreferences.Editor r52 = this.prefs.edit().putBoolean("running", false);
        if (r7 == false) goto L11;
        String r62 = "ROUTE COMPLETE · WAYPOINT SKIPPED";
    L12:
        r52.putString("botState", r62).apply();
        return false;
    L11:
        r62 = "ROUTE COMPLETE";
        goto L12
    L14:
        int r53 = 0;
    L16:
        this.routeIndex = r53;
        this.routeDirection = 1;
        this.waypointPauseUntil = 0;
        this.skillCountWaypointIndex = this.routeIndex;
        this.attacksAtWaypoint = 0;
        this.progressWaypoint = this.routeIndex;
        this.bestWaypointDistance = Float.MAX_VALUE;
        this.waypointProgressAt = r8;
        if (r7 == false) goto L21;
        StringBuilder r54 = new StringBuilder().append("SKIPPING WAYPOINT ").append(r0);
        String r63 = " · NEXT ";
    L19:
        String r55 = r54.append(r63).append(this.routeIndex + 1).toString();
    L24:
        this.prefs.edit().putInt("currentWaypoint", this.routeIndex).putString("botState", r55).apply();
        return true;
    L21:
        if (this.routeIndex != 0) goto L23;
        r55 = "LOOPING TO WAYPOINT 1";
        goto L24
    L23:
        r54 = new StringBuilder();
        r63 = "MOVING TO WAYPOINT ";
        goto L19
    L15:
        r53 = r0;
        goto L16
    }

    private void addScreenTap(GestureDescription.Builder r7, float r8, float r9) {
        Path r1 = new Path();
        r1.moveTo(r8, r9);
        r1.lineTo(r8 + 0.1f, r9 + 0.1f);
        r7.addStroke(new GestureDescription.StrokeDescription(r1, 0, 90));
    }

    private void addHold(GestureDescription.Builder r15, String r16, int r17, int r18, int r19, long r20) {
        float r3 = pct(r16 + "x", this.prefs.getString("s" + r17 + "x", new String[]{"74", "79", "85", "91", "94", "91"}[r17]));
        float r1 = pct(r16 + "y", this.prefs.getString("s" + r17 + "y", new String[]{"88", "77", "72", "77", "85", "92"}[r17]));
        int[] r2 = realScreenSize();
        int r4 = r2[0];
        int r22 = r2[1];
        float r42 = r4 - 1;
        float r32 = clamp((r3 * r42) / 100.0f, 0.0f, r42);
        float r23 = r22 - 1;
        float r12 = clamp((r1 * r23) / 100.0f, 0.0f, r23);
        Path r5 = new Path();
        r5.moveTo(r32, r12);
        r5.lineTo(r32 + 0.1f, r12 + 0.1f);
        r15.addStroke(new GestureDescription.StrokeDescription(r5, 0, r20));
    }

    private void addTap(GestureDescription.Builder r10, String r11, int r12, boolean r13, int r14, int r15) {
        String r142 = r11 + "x";
        String r112 = r11 + "y";
        if (r13 == false) goto L5;
        StringBuilder r2 = new StringBuilder();
        StringBuilder r22 = r2.append("s").append(r12);
    L6:
        String r152 = r22.append("x").toString();
        if (r13 == false) goto L9;
        StringBuilder r23 = new StringBuilder();
        StringBuilder r1 = r23.append("s").append(r12);
    L10:
        String r0 = r1.append("y").toString();
        SharedPreferences r16 = this.prefs;
        if (r13 == false) goto L13;
        String r24 = new String[]{"74", "79", "85", "91", "94", "91"}[r12];
    L14:
        float r143 = pct(r142, r16.getString(r152, r24));
        SharedPreferences r153 = this.prefs;
        if (r13 == false) goto L17;
        String r122 = new String[]{"88", "77", "72", "77", "85", "92"}[r12];
    L18:
        float r113 = pct(r112, r153.getString(r0, r122));
        int[] r123 = realScreenSize();
        int r132 = r123[0];
        int r124 = r123[1];
        float r133 = r132 - 1;
        float r134 = clamp((r143 * r133) / 100.0f, 0.0f, r133);
        float r125 = r124 - 1;
        float r114 = clamp((r113 * r125) / 100.0f, 0.0f, r125);
        Path r17 = new Path();
        r17.moveTo(r134, r114);
        r17.lineTo(r134 + 0.1f, r114 + 0.1f);
        r10.addStroke(new GestureDescription.StrokeDescription(r17, 0, 70));
        return;
    L17:
        r122 = new String[]{"94", "94", "80", "88", "82", "89"}[r12];
        goto L18
    L13:
        r24 = new String[]{"85", "78", "72", "94", "88", "82"}[r12];
        goto L14
    L9:
        r23 = new StringBuilder();
        r1 = r23.append("s").append(r12 + 6);
        goto L10
    L5:
        r2 = new StringBuilder();
        r22 = r2.append("s").append(r12 + 6);
        goto L6
    }

    private void updatePicker() {
        String r0 = this.prefs.getString("picker", "");
        if (r0.equals(this.lastPicker) == false) goto L5;
        return;
    L5:
        removePicker();
        this.lastPicker = r0;
        if (r0.isEmpty() == false) goto L8;
        return;
    L8:
        this.picker = new Picker(this, r0);
        WindowManager r2 = (WindowManager) getSystemService("window");
        if (r0.equals("playerMinimapAnchor") == false) goto L11;
        float r5 = 32.0f;
    L12:
        int r52 = dp(r5);
        int[] r6 = realScreenSize();
        int r13 = r6[0];
        int r15 = r6[1];
        float r16 = miniPct("miniX", "76");
        float r17 = miniPct("miniY", "0");
        float r18 = miniPct("miniW", "15.3");
        float r19 = miniPct("miniH", "21");
        if (r0.equals("minimapBox") == false) goto L15;
        float r4 = r13;
        float r53 = r15;
        WindowManager.LayoutParams r02 = new WindowManager.LayoutParams(Math.max(1, Math.round((r18 * r4) / 100.0f)), Math.max(1, Math.round((r19 * r53) / 100.0f)), 2032, 808, -3);
        r02.x = Math.round((r16 * r4) / 100.0f);
        r02.y = Math.round((r17 * r53) / 100.0f);
    L30:
        r02.gravity = 51;
        r2.addView(this.picker, r02);     // Catch: Exception -> L33
        return;
    L34:
        this.picker = null;
        this.lastPicker = "";
        this.prefs.edit().putString("botState", "ENABLE ACCESSIBILITY SERVICE TO SHOW PLAYER +").apply();
        return;
    L15:
        WindowManager.LayoutParams r11 = new WindowManager.LayoutParams(r52, r52, 2032, 808, -3);
        String r62 = pickerKey(r0, true);
        String r7 = pickerKey(r0, false);
        if (r0.equals("playerScreenAnchor") == false) goto L19;
        float r63 = this.prefs.getFloat("returnPlayerScreenX", 50.0f);
    L23:
        if (r0.equals("playerScreenAnchor") == false) goto L26;
        float r03 = this.prefs.getFloat("returnPlayerScreenY", 50.0f);
    L29:
        int r42 = (int) ((r63 * r13) / 100.0f);
        int r64 = r52 / 2;
        float r72 = (-r52) / 2;
        r11.x = (int) clamp(r42 - r64, r72, Math.max(r5, r13 - r64));
        r11.y = (int) clamp(((int) ((r03 * r15) / 100.0f)) - r64, r72, Math.max(r5, r15 - r64));
        r02 = r11;
        goto L30
    L26:
        if (r0.equals("playerMinimapAnchor") == false) goto L28;
        r03 = r17 + (this.prefs.getFloat("returnPlayerAnchorY", 0.5f) * r19);
        goto L29
    L28:
        r03 = pct(r7, "50");
        goto L29
    L19:
        if (r0.equals("playerMinimapAnchor") == false) goto L21;
        r63 = r16 + (this.prefs.getFloat("returnPlayerAnchorX", 0.5f) * r18);
        goto L23
    L21:
        r63 = pct(r62, "50");
        goto L23
    L11:
        r5 = 96.0f;
        goto L12
    }

    private int[] realScreenSize() {
        DisplayMetrics r0 = new DisplayMetrics();
        ((WindowManager) getSystemService("window")).getDefaultDisplay().getRealMetrics(r0);
        return new int[]{r0.widthPixels, r0.heightPixels};
    }

    private String pickerKey(String r2, boolean r3) {
        if (r2.equals("stick") == false) goto L8;
        if (r3 == false) goto L6;
        return "stickX";
    L6:
        return "stickY";
    L8:
        StringBuilder r22 = new StringBuilder().append(r2);
        if (r3 == false) goto L11;
        String r32 = "x";
    L13:
        return r22.append(r32).toString();
    L11:
        r32 = "y";
        goto L13
    }

    private void removePicker() {
        if (this.picker == null) goto L11;
        ((WindowManager) getSystemService("window")).removeView(this.picker);     // Catch: Exception -> L6
    L7:
        this.picker = null;
        return;
    }

    private void updateMainTab() {
        if (this.prefs != null) goto L6;
        return;
    L6:
        if (this.prefs.getBoolean("mainMinimized", false) == false) goto L8;
        ensureMainTab();
        return;
    L8:
        removeMainTab();
    }

    private void ensureMainTab() {
        if (this.mainTab == null) goto L5;
        return;
    L5:
        TextView r0 = new TextView(this);
        r0.setText("Main");
        r0.setContentDescription("Open main settings window");
        r0.setTextColor(-1);
        r0.setTextSize(12.0f);
        r0.setGravity(17);
        r0.setBackgroundColor(Color.rgb(32, 74, 124));
        r0.setOnClickListener(new MacroAccessibilityService$$ExternalSyntheticLambda1(this));
        this.mainTab = r0;
        this.miniWm = (WindowManager) getSystemService("window");
        WindowManager.LayoutParams r02 = new WindowManager.LayoutParams(dp(54.0f), dp(76.0f), 2032, 40, -3);
        r02.gravity = 51;
        int r1 = getResources().getDisplayMetrics().heightPixels;
        r02.x = 0;
        r02.y = Math.max(0, (r1 / 2) - dp(38.0f));
        this.miniWm.addView(this.mainTab, r02);     // Catch: Exception -> L8
        return;
    L9:
        this.mainTab = null;
    }

    /* JADX INFO: renamed from: lambda$ensureMainTab$0$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m2lambda$ensureMainTab$0$comdiablombotMacroAccessibilityService(View r3) {
        this.prefs.edit().putBoolean("mainMinimized", false).apply();
        removeMainTab();
        Intent r32 = new Intent(this, MainActivity.class);
        r32.addFlags(872415232);
        startActivity(r32);
    }

    private void removeMainTab() {
        if (this.mainTab == null) goto L11;
        this.miniWm.removeView(this.mainTab);     // Catch: Exception -> L6
    L7:
        this.mainTab = null;
        return;
    }

    private void updateMinimapOutline() {
        if (this.prefs.getBoolean("running", false) == true) goto L9;
        if (this.prefs.getBoolean("mapTracking", false) == true) goto L9;
        removeMinimapOutline();
        return;
    L9:
        if (this.minimapOutline != null) goto L16;
        this.minimapOutline = new AnonymousClass5(this, this);
        this.minimapOutline.setWillNotDraw(false);
        WindowManager r0 = (WindowManager) getSystemService("window");
        int[] r1 = realScreenSize();
        WindowManager.LayoutParams r9 = new WindowManager.LayoutParams(r1[0], r1[1], 2032, 792, -3);
        r9.gravity = 51;
        r0.addView(this.minimapOutline, r9);     // Catch: Exception -> L13
        return;
    L14:
        this.minimapOutline = null;
        return;
    L16:
        this.minimapOutline.invalidate();
    }

    private void drawMinimapMarker(Canvas r11, float r12, float r13, int r14, Paint r15) {
        float r0 = dp(8.0f);
        r15.setStyle(Paint.Style.STROKE);
        r15.setStrokeCap(Paint.Cap.SQUARE);
        r15.setStrokeWidth(dp(4.0f));
        r15.setColor(-16777216);
        float r1 = r12 - r0;
        float r8 = r12 + r0;
        r11.drawLine(r1, r13, r8, r13, r15);
        float r9 = r13 - r0;
        float r02 = r0 + r13;
        r11.drawLine(r12, r9, r12, r02, r15);
        r15.setStrokeWidth(dp(2.0f));
        r15.setColor(r14);
        r11.drawLine(r1, r13, r8, r13, r15);
        r11.drawLine(r12, r9, r12, r02, r15);
    }

    private void drawPlayerAnchorX(Canvas r10, float r11, float r12, Paint r13) {
        float r0 = dp(9.0f);
        r13.setStyle(Paint.Style.STROKE);
        r13.setStrokeCap(Paint.Cap.SQUARE);
        r13.setStrokeWidth(dp(4.0f));
        r13.setColor(-16777216);
        float r1 = r11 - r0;
        float r8 = r12 - r0;
        float r112 = r11 + r0;
        float r122 = r12 + r0;
        r10.drawLine(r1, r8, r112, r122, r13);
        r10.drawLine(r1, r122, r112, r8, r13);
        r13.setStrokeWidth(dp(2.0f));
        r13.setColor(-256);
        r10.drawLine(r1, r8, r112, r122, r13);
        r10.drawLine(r1, r122, r112, r8, r13);
    }

    private void refreshMinimapOverlay() {
        if (this.minimapOutline != null) goto L5;
        return;
    L5:
        WindowManager r0 = (WindowManager) getSystemService("window");
        WindowManager.LayoutParams r1 = (WindowManager.LayoutParams) this.minimapOutline.getLayoutParams();     // Catch: Exception -> L8
        int[] r2 = realScreenSize();     // Catch: Exception -> L8
        r1.width = r2[0];     // Catch: Exception -> L8
        r1.height = r2[1];     // Catch: Exception -> L8
        r1.gravity = 51;     // Catch: Exception -> L8
        r0.updateViewLayout(this.minimapOutline, r1);     // Catch: Exception -> L8
        this.minimapOutline.invalidate();     // Catch: Exception -> L8
        return;
    L9:
        removeMinimapOutline();
        updateMinimapOutline();
    }

    private void removeMinimapOutline() {
        if (this.minimapOutline == null) goto L11;
        ((WindowManager) getSystemService("window")).removeView(this.minimapOutline);     // Catch: Exception -> L6
    L7:
        this.minimapOutline = null;
        return;
    }

    private void updateMiniWindow() {
        if (this.prefs.getBoolean("miniHiddenByUser", false) == false) goto L7;
        removeMiniWindow();
        removeMiniTab();
        this.prefs.edit().putBoolean("routeWindowVisible", false).apply();
        return;
    L7:
        if (this.miniMinimized == false) goto L10;
        removeMiniWindow();
        ensureMiniTab();
        this.prefs.edit().putBoolean("routeWindowVisible", false).apply();
        return;
    L10:
        removeMiniTab();
        int r3 = 8;
        if (this.miniWindow != null) goto L26;
        this.miniMapView = new MiniMapView(this);
        LinearLayout r0 = new LinearLayout(this);
        r0.setOrientation(1);
        r0.setPadding(dp(8.0f), dp(6.0f), dp(8.0f), dp(8.0f));
        r0.setBackgroundColor(Color.rgb(18, 26, 34));
        LinearLayout r5 = new LinearLayout(this);
        r5.setGravity(16);
        TextView r7 = new TextView(this);
        r7.setText("ROUTE");
        r7.setContentDescription("Drag to move mini map");
        r7.setTextColor(-1);
        r7.setTextSize(13.0f);
        r7.setGravity(16);
        r5.addView(r7, new LinearLayout.LayoutParams(0, dp(42.0f), 1.0f));
        final float[] r6 = {0.0f, 0.0f};
        final int[] r10 = {0, 0};
        r7.setOnTouchListener(new MacroAccessibilityService$$ExternalSyntheticLambda2(this, r6, r10));
        Button r62 = new Button(this);
        r62.setText("_");
        r62.setTextSize(9.0f);
        r62.setAllCaps(false);
        r62.setOnClickListener(new MacroAccessibilityService$$ExternalSyntheticLambda3(this));
        r5.addView(r62, new LinearLayout.LayoutParams(dp(42.0f), dp(42.0f)));
        Button r63 = new Button(this);
        r63.setText("X");
        r63.setTextSize(9.0f);
        r63.setAllCaps(false);
        r63.setOnClickListener(new MacroAccessibilityService$$ExternalSyntheticLambda4(this));
        r5.addView(r63, new LinearLayout.LayoutParams(dp(42.0f), dp(42.0f)));
        r0.addView(r5);
        LinearLayout r52 = new LinearLayout(this);
        Button r64 = new Button(this);
        r64.setText("MAIN");
        r64.setTextSize(9.0f);
        r64.setAllCaps(false);
        r64.setOnClickListener(new MacroAccessibilityService$$ExternalSyntheticLambda5(this));
        r52.addView(r64, new LinearLayout.LayoutParams(0, dp(40.0f), 1.0f));
        Button r65 = new Button(this);
        r65.setText("START");
        r65.setTextSize(9.0f);
        r65.setAllCaps(false);
        r65.setOnClickListener(new MacroAccessibilityService$$ExternalSyntheticLambda6(this));
        this.miniStartButton = r65;
        r52.addView(r65, new LinearLayout.LayoutParams(0, dp(40.0f), 1.0f));
        Button r66 = new Button(this);
        r66.setText("STOP");
        r66.setTextSize(9.0f);
        r66.setAllCaps(false);
        r66.setOnClickListener(new MacroAccessibilityService$$ExternalSyntheticLambda7(this));
        r52.addView(r66, new LinearLayout.LayoutParams(0, dp(40.0f), 1.0f));
        r0.addView(r52);
        this.miniMapView.setBackgroundColor(Color.rgb(20, 30, 37));
        r0.addView(this.miniMapView, new LinearLayout.LayoutParams(-1, dp(190.0f)));
        this.miniState = new TextView(this);
        this.miniState.setTextColor(-1);
        this.miniState.setTextSize(12.0f);
        r0.addView(this.miniState);
        this.miniActions = new TextView(this);
        this.miniActions.setTextColor(Color.rgb(255, 235, 100));
        this.miniActions.setTextSize(12.0f);
        r0.addView(this.miniActions);
        this.miniTargetStatus = new TextView(this);
        this.miniTargetStatus.setTextColor(Color.rgb(110, 255, 170));
        this.miniTargetStatus.setTextSize(12.0f);
        this.miniTargetStatus.setTypeface(null, 1);
        this.miniTargetStatus.setVisibility(8);
        r0.addView(this.miniTargetStatus);
        this.miniWindow = r0;
        this.miniWm = (WindowManager) getSystemService("window");
        WindowManager.LayoutParams r02 = new WindowManager.LayoutParams(dp(260.0f), -2, 2032, 40, -3);
        r02.gravity = 51;
        if (this.miniWindowX >= 0) goto L15;
        int r53 = dp(12.0f);
    L16:
        r02.x = r53;
        if (this.miniWindowY >= 0) goto L19;
        int r54 = dp(70.0f);
    L20:
        r02.y = r54;
        this.miniWindowX = r02.x;
        this.miniWindowY = r02.y;
        this.miniWm.addView(this.miniWindow, r02);     // Catch: Exception -> L23
    L24:
        this.miniWindow = null;
        this.miniMapView = null;
        this.miniState = null;
        this.miniActions = null;
        this.miniTargetStatus = null;
        return;
    L19:
        r54 = this.miniWindowY;
        goto L20
    L15:
        r53 = this.miniWindowX;
    L26:
        SharedPreferences.Editor r03 = this.prefs.edit();
        if (this.miniWindow == null) goto L29;
        boolean r55 = true;
    L30:
        r03.putBoolean("routeWindowVisible", r55).apply();
        this.miniState.setText(this.prefs.getString("botState", "BOT RUNNING"));
        boolean r04 = this.prefs.getBoolean("minimapTargetReached", false);
        TextView r1 = this.miniTargetStatus;
        if (r04 == false) goto L33;
        String r67 = "MINIMAP TARGET REACHED";
    L34:
        r1.setText(r67);
        TextView r12 = this.miniTargetStatus;
        if (r04 == false) goto L37;
        r3 = 0;
    L37:
        r12.setVisibility(r3);
        if (this.miniStartButton == null) goto L40;
        this.miniStartButton.setEnabled(!this.prefs.getBoolean("running", false));
    L40:
        StringBuilder r05 = new StringBuilder();
        int r13 = 0;
    L42:
        if (r13 >= 6) goto L50;
        if (this.prefs.getBoolean("a" + r13 + "active", false) == false) goto L49;
        if (r05.length() <= 0) goto L48;
        r05.append("  ");
    L48:
        r05.append("SKILL ").append(r13 + 1);
    L49:
        r13 = r13 + 1;
        goto L42
    L50:
        String r14 = this.prefs.getString("lastAction", "");
        if (r14.isEmpty() == false) goto L53;
    L58:
        TextView r15 = this.miniActions;
        if (r05.length() != 0) goto L61;
        String r06 = "Skills: idle";
    L62:
        r15.setText(r06);
        this.miniMapView.invalidate();
        return;
    L61:
        r06 = "USING: " + r05;
        goto L62
    L53:
        if ((System.currentTimeMillis() - this.prefs.getLong("lastActionAt", 0)) >= 1200) goto L58;
        if (r05.length() <= 0) goto L57;
        r05.append("  ");
    L57:
        r05.append(r14);
        goto L58
    L33:
        r67 = "";
        goto L34
    L29:
        r55 = false;
        goto L30
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$1$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ boolean m4x9548fbff(float[] r7, int[] r8, View r9, MotionEvent r10) {
        if (r10.getAction() != 0) goto L7;
        WindowManager.LayoutParams r92 = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
        r7[0] = r10.getRawX();
        r7[1] = r10.getRawY();
        r8[0] = r92.x;
        r8[1] = r92.y;
        return true;
    L7:
        if (r10.getAction() != 2) goto L14;
        WindowManager.LayoutParams r93 = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
        int r2 = getResources().getDisplayMetrics().widthPixels;
        int r3 = getResources().getDisplayMetrics().heightPixels;
        r93.x = (int) clamp((r8[0] + r10.getRawX()) - r7[0], 0.0f, Math.max(0, r2 - this.miniWindow.getWidth()));
        r93.y = (int) clamp((r8[1] + r10.getRawY()) - r7[1], 0.0f, Math.max(0, r3 - this.miniWindow.getHeight()));
        this.miniWindowX = r93.x;
        this.miniWindowY = r93.y;
        this.miniWm.updateViewLayout(this.miniWindow, r93);     // Catch: Exception -> L11
    L12:
        return true;
    L14:
        if (r10.getAction() == 1) goto L18;
        if (r10.getAction() == 3) goto L18;
        return false;
    L18:
        return true;
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$2$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m5x9cae311e(View r2) {
        WindowManager.LayoutParams r22 = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
        this.miniWindowX = r22.x;
        this.miniWindowY = r22.y;
        this.miniMinimized = true;
        removeMiniWindow();
        ensureMiniTab();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$3$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m6xa413663d(View r1) {
        closeMiniAndReturnMain();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$4$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m7xab789b5c(View r1) {
        closeMiniAndReturnMain();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$5$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m8xb2ddd07b(View r3) {
        if (this.prefs.getBoolean("running", false) == true) goto L6;
        launchMainToStartBot();
        return;
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$6$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m9xba43059a(View r1) {
        stopBotKeepRoute();
    }

    private void launchMainToStartBot() {
        this.prefs.edit().putBoolean("miniHiddenByUser", true).apply();
        this.miniMinimized = false;
        removeMiniWindow();
        removeMiniTab();
        Intent r0 = new Intent(this, MainActivity.class).putExtra("start_bot", true);
        r0.addFlags(872415232);
        startActivity(r0);
    }

    private void closeMiniAndReturnMain() {
        stopBotKeepMini();
        this.prefs.edit().putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("mainMinimized", false).apply();
        this.miniMinimized = false;
        removeMiniWindow();
        removeMiniTab();
        removeMainTab();
        Intent r0 = new Intent(this, MainActivity.class);
        r0.addFlags(872415232);
        startActivity(r0);
    }

    private void ensureMiniTab() {
        if (this.miniTab == null) goto L5;
        return;
    L5:
        TextView r0 = new TextView(this);
        r0.setText("Bot");
        r0.setTextColor(-1);
        r0.setTextSize(12.0f);
        r0.setGravity(17);
        r0.setBackgroundColor(Color.rgb(25, 130, 115));
        r0.setOnClickListener(new MacroAccessibilityService$$ExternalSyntheticLambda0(this));
        this.miniTab = r0;
        this.miniWm = (WindowManager) getSystemService("window");
        WindowManager.LayoutParams r02 = new WindowManager.LayoutParams(dp(48.0f), dp(96.0f), 2032, 40, -3);
        r02.gravity = 51;
        int r1 = getResources().getDisplayMetrics().widthPixels;
        int r2 = getResources().getDisplayMetrics().heightPixels;
        r02.x = Math.max(0, r1 - dp(48.0f));
        r02.y = Math.max(0, (r2 / 2) - dp(48.0f));
        this.miniWm.addView(this.miniTab, r02);     // Catch: Exception -> L8
        return;
    L9:
        this.miniTab = null;
    }

    /* JADX INFO: renamed from: lambda$ensureMiniTab$7$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m3lambda$ensureMiniTab$7$comdiablombotMacroAccessibilityService(View r1) {
        this.miniMinimized = false;
        removeMiniTab();
        updateMiniWindow();
    }

    private void removeMiniTab() {
        if (this.miniTab == null) goto L11;
        this.miniWm.removeView(this.miniTab);     // Catch: Exception -> L6
    L7:
        this.miniTab = null;
        return;
    }

    private void removeMiniWindow() {
        if (this.miniWindow == null) goto L9;
        this.miniWm.removeView(this.miniWindow);     // Catch: Exception -> L6
    L7:
        this.miniWindow = null;
        this.miniMapView = null;
        this.miniState = null;
        this.miniActions = null;
        this.miniTargetStatus = null;
        this.miniStartButton = null;
    L9:
        if (this.prefs == null) goto L14;
        this.prefs.edit().putBoolean("routeWindowVisible", false).apply();
        return;
    }

    private int systemAccentColor() {
        TypedValue r0 = new TypedValue();
        if (getTheme().resolveAttribute(android.R.attr.colorAccent, r0, true) == true) goto L7;
        return -16711681;
    L7:
        return r0.data;
    }

    private void clearSkillIndicators() {
        SharedPreferences.Editor r0 = this.prefs.edit();
        int r2 = 0;
    L4:
        if (r2 >= 6) goto L6;
        r0.putBoolean("a" + r2 + "active", false);
        r2 = r2 + 1;
        goto L4
    L6:
        r0.apply();
    }

    private void resetTimers() {
        int r1 = 0;
    L4:
        if (r1 >= 6) goto L6;
        this.attackInitialized[r1] = false;
        r1 = r1 + 1;
        goto L4
    L6:
        int r12 = 0;
    L7:
        if (r12 >= 6) goto L9;
        this.otherInitialized[r12] = false;
        r12 = r12 + 1;
        goto L7
    L9:
        this.attackSequenceIndex = 0;
        this.otherSequenceIndex = 0;
    }

    private void stopBotKeepRoute() {
        if (this.prefs == null) goto L5;
        this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("miniHiddenByUser", false).putBoolean("routeWindowVisible", true).putLong("returnNextAt", 0).putInt("currentWaypoint", -1).apply();
    L5:
        stopService(new Intent(this, CaptureService.class));
        removeMinimapOutline();
        this.wasRunning = false;
        this.busy = false;
        this.handler.removeCallbacks(this.tick);
        clearSkillIndicators();
        removePicker();
        if (this.miniWindow != null) goto L8;
    L12:
        this.handler.postDelayed(this.tick, 350);
        return;
    L8:
        if (this.miniState == null) goto L12;
        this.miniState.setText("BOT STOPPED");
        this.miniActions.setText("Skills: idle");
        if (this.miniMapView == null) goto L12;
        this.miniMapView.invalidate();
        goto L12
    }

    private void stopBotKeepMini() {
        if (this.prefs == null) goto L5;
        this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putLong("returnNextAt", 0).putInt("currentWaypoint", -1).apply();
    L5:
        stopService(new Intent(this, CaptureService.class));
        removeMinimapOutline();
        this.wasRunning = false;
        this.busy = false;
        this.handler.removeCallbacks(this.tick);
        clearSkillIndicators();
        removePicker();
        if (this.miniWindow == null) goto L9;
        this.miniState.setText("BOT STOPPED");
        this.miniActions.setText("Skills: idle");
        this.miniMapView.invalidate();
    L9:
        if ((this.miniTab instanceof TextView) == false) goto L11;
        ((TextView) this.miniTab).setText("Bot");
    L11:
        this.handler.postDelayed(this.tick, 350);
    }

    private void stopMacro() {
        removeMinimapOutline();
        if (this.prefs == null) goto L5;
        this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putLong("returnNextAt", 0).apply();
    L5:
        stopService(new Intent(this, CaptureService.class));
        this.wasRunning = false;
        this.busy = false;
        this.handler.removeCallbacks(this.tick);
        removePicker();
        removeMiniWindow();
        removeMiniTab();
        removeMainTab();
    }

    private int nextSequenceAction(boolean r10, long r11, boolean r13) {
        if (r10 == false) goto L4;
        int r0 = this.attackSequenceIndex;
    L5:
        int r2 = 0;
    L7:
        if (r2 >= 6) goto L33;
        int r4 = (r0 + r2) % 6;
        StringBuilder r3 = new StringBuilder();
        if (r10 == false) goto L11;
        String r5 = "a";
    L12:
        String r32 = r3.append(r5).append(r4).toString();
        if (r10 == true) goto L18;
        if (r4 <= 0) goto L18;
        if (r13 == true) goto L18;
    L32:
        r2 = r2 + 1;
    L18:
        if (this.prefs.getBoolean(r32 + "on", false) == false) goto L32;
        if (r10 == false) goto L22;
        boolean[] r52 = this.attackInitialized;
    L23:
        if (r10 == false) goto L25;
        long[] r6 = this.nextAttack;
    L27:
        if (r52[r4] == true) goto L30;
        r6[r4] = ((long) delay(r32)) + r11;
        r52[r4] = true;
    L30:
        if (r11 < r6[r4]) goto L32;
        return r4;
    L25:
        r6 = this.nextOther;
        goto L27
    L22:
        r52 = this.otherInitialized;
        goto L23
    L11:
        r5 = "o";
        goto L12
    L33:
        return -1;
    L4:
        r0 = this.otherSequenceIndex;
        goto L5
    }

    private float delay(String r3) {
        return Math.max(0.0f, parse(this.prefs.getString(r3 + "delay", "0"), 0.0f)) * 1000.0f;
    }

    private long interval(String r3, float r4) {
        return (long) (Math.max(0.25f, parse(this.prefs.getString(r3 + "interval", String.valueOf(r4)), r4)) * 1000.0f);
    }

    private float pct(String r2, String r3) {
        return parse(this.prefs.getString(r2, r3), parse(r3, 50.0f));
    }

    private float parse(String r1, float r2) {
        return Float.parseFloat(r1);
    L5:
        return r2;
    }

    private float clamp(float r1, float r2, float r3) {
        return Math.max(r2, Math.min(r3, r1));
    }

    private List<Point> parsePoints(String r9) {
        ArrayList r0 = new ArrayList();
        String[] r92 = r9.split(";");
        int r1 = r92.length;
        int r3 = 0;
    L3:
        if (r3 >= r1) goto L12;
        String[] r4 = r92[r3].trim().split(",");
        if (r4.length != 2) goto L11;
        r0.add(new Point(Float.parseFloat(r4[0]), Float.parseFloat(r4[1])));     // Catch: Exception -> L9
    L11:
        r3 = r3 + 1;
        goto L3
    L12:
        return r0;
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.handler.removeCallbacks(this.tick);
        if (this.mainTabReceiver != null) goto L10;
    L8:
        removePicker();
        removeMinimapOutline();
        removeMiniWindow();
        removeMiniTab();
        removeMainTab();
        super.onDestroy();
        return;
    L10:
        unregisterReceiver(this.mainTabReceiver);     // Catch: Exception -> L6
    L7:
        this.mainTabReceiver = null;
        goto L8
    }

    private int enabledAttackSkillMask() {
        int r1 = 0;
        int r2 = 0;
    L4:
        if (r1 >= 6) goto L9;
        if (this.prefs.getBoolean("a" + r1 + "on", false) == false) goto L8;
        r2 = r2 | (1 << r1);
    L8:
        r1 = r1 + 1;
        goto L4
    L9:
        return r2;
    }

    private float[] chooseRadiusSafeRandomMove(float r21, float r22, float r23, float r24, float r25, float r26) {
        float r9 = (float) Math.atan2(r22, r21);
        int r10 = 8;
        float[] r11 = new float[8];
        float[] r12 = new float[8];
        float[] r13 = new float[8];
        int[] r14 = new int[8];
        int r15 = this.movementRandom.nextInt(8);
        int r4 = 0;
        int r5 = 0;
    L3:
        if (r5 >= r10) goto L33;
        int r17 = (r15 + r5) % 8;
        if ((r17 % 2) != 0) goto L7;
        float r0 = 1.0f;
    L8:
        double r02 = ((r0 * ((float) Math.toRadians(this.movementRandom.nextInt(59) + 62))) + r9) + this.minimapSteeringRotation;
        int r18 = r4;
        float r2 = ((float) Math.cos(r02)) / Math.max(0.1f, this.joystickAxisX);
        float r03 = ((float) Math.sin(r02)) / Math.max(0.1f, this.joystickAxisY);
        float[] r19 = r11;
        float r1 = (float) Math.hypot(this.joystickAxisX * r2, this.joystickAxisY * r03);
        float r102 = r2 / r1;
        float r112 = r03 / r1;
        if (r25 >= 0.12f) goto L14;
        if ((this.joystickAxisX * r102) >= 0.0f) goto L14;
        int r7 = r18;
        int r182 = r5;
    L31:
        r4 = r7;
    L32:
        r5 = r182 + 1;
        r11 = r19;
        r10 = 8;
    L14:
        if (r25 <= 0.88f) goto L19;
        if ((this.joystickAxisX * r102) <= 0.0f) goto L19;
        r7 = r18;
        r182 = r5;
    L19:
        if (r26 >= 0.12f) goto L24;
        if ((this.joystickAxisY * r112) >= 0.0f) goto L24;
        r7 = r18;
        r182 = r5;
    L24:
        if (r26 > 0.88f) goto L26;
    L28:
        r7 = r18;
        r182 = r5;
        float r04 = Math.min(0.65f, (maxMoveInsideReturnRadius(r21, r22, r102, r112, r23) * 0.6f) / Math.max(1.0f, r24));
        if (r04 < 0.2f) goto L31;
        r19[r7] = r102;
        r12[r7] = r112;
        r13[r7] = r04;
        r14[r7] = r17;
        r4 = r7 + 1;
        goto L32
    L26:
        if ((this.joystickAxisY * r112) <= 0.0f) goto L28;
        r7 = r18;
        r182 = r5;
        goto L31
    L7:
        r0 = -1.0f;
        goto L8
    L33:
        int r72 = r4;
        float[] r192 = r11;
        if (r72 != 0) goto L37;
        return null;
    L37:
        int r05 = this.movementRandom.nextInt(r72);
        return new float[]{r192[r05], r12[r05], r13[r05], r14[r05]};
    }

    private float cosineRotation() {
        return (float) Math.cos(this.minimapSteeringRotation);
    }

    private float sineRotation() {
        return (float) Math.sin(this.minimapSteeringRotation);
    }

    private float maxMoveInsideReturnRadius(float r3, float r4, float r5, float r6, float r7) {
        double r52 = ((float) Math.atan2(r6 * this.joystickAxisY, r5 * this.joystickAxisX)) - this.minimapSteeringRotation;
        float r0 = (((float) Math.cos(r52)) * r3) + (((float) Math.sin(r52)) * r4);
        float r53 = (r0 * r0) - (((r3 * r3) + (r4 * r4)) - (r7 * r7));
        if (r53 >= 0.0f) goto L6;
        return 0.0f;
    L6:
        return Math.max(0.0f, r0 + ((float) Math.sqrt(r53)));
    }

    private int displayRotation() {
        return ((WindowManager) getSystemService("window")).getDefaultDisplay().getRotation();
    L5:
        return 0;
    }

    private boolean isReverseLandscape() {
        int r0 = displayRotation();
        if (r0 != 1) goto L5;
        return true;
    L5:
        if (r0 == 3) goto L10;
        return false;
    L10:
        return true;
    }

    private float miniPct(String r4, String r5) {
        String r0 = r4 + "_rot" + displayRotation();
        if (this.prefs.contains(r0) == false) goto L7;
        return this.prefs.getFloat(r0, parse(r5, 50.0f));
    L7:
        if (isReverseLandscape() == false) goto L25;
        if (r4.equals("miniX") == false) goto L13;
        return 76.5f;
    L13:
        if (r4.equals("miniY") == false) goto L17;
        return 0.0f;
    L17:
        if (r4.equals("miniW") == false) goto L21;
        return 15.7f;
    L21:
        if (r4.equals("miniH") == false) goto L25;
        return 23.0f;
    L25:
        return pct(r4, r5);
    }

    private int dp(float r2) {
        return (int) ((r2 * getResources().getDisplayMetrics().density) + 0.5f);
    }
}
