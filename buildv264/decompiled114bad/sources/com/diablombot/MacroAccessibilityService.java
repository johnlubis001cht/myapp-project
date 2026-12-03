package com.diablombot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.BroadcastReceiver;
import android.content.Context;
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
import android.graphics.Rect;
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
    private View mainTab;
    private BroadcastReceiver mainTabReceiver;
    private TextView miniActions;
    private MiniMapView miniMapView;
    private Button miniStartButton;
    private TextView miniState;
    private View miniTab;
    private TextView miniTargetStatus;
    private View miniWindow;
    private WindowManager miniWm;
    private View minimapOutline;
    private Picker picker;
    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final long[] nextAttack = new long[6];
    private final long[] nextOther = new long[6];
    private final boolean[] attackInitialized = new boolean[6];
    private final boolean[] otherInitialized = new boolean[6];
    private int attackSequenceIndex = 0;
    private int otherSequenceIndex = 0;
    private int attackRoundSkillMask = 0;
    private int completedAttackSkillRounds = 0;
    private boolean combatRandomMovePending = false;
    private boolean repeatedMoveRecoveryPending = false;
    private int lastIssuedJoystickHeading = -1;
    private int sameJoystickMoveCount = 0;
    private boolean wasRunning = false;
    private boolean busy = false;
    private int routeIndex = 0;
    private int skillCountWaypointIndex = -1;
    private int attacksAtWaypoint = 0;
    private int waypointTapCount = 0;
    private int waypointTapIndex = -1;
    private boolean waypointMovePending = false;
    private boolean waypointWaiting = false;
    private int routeDirection = 1;
    private long waypointPauseUntil = 0;
    private long nextRandomMoveAt = 0;
    private float randomMapX = 0.5f;
    private float randomMapY = 0.5f;
    private float randomStartX = 0.5f;
    private float randomStartY = 0.5f;
    private long randomReturnAt = 0;
    private boolean randomReturning = false;
    private boolean minimapReturning = false;
    private boolean minimapTargetReached = false;
    private boolean minimapReturnEnemyPause = false;
    private long minimapEnemyClearSince = 0;
    private long minimapTrackingWaitSince = 0;
    private int minimapArrivalConfirmations = 0;
    private long lastMinimapArrivalScanAt = 0;
    private long lastMinimapMoveScanAt = 0;
    private long minimapMoveStartScanAt = 0;
    private boolean minimapMovePending = false;
    private long minimapMoveFeedbackDelay = 430;
    private float minimapSteeringRotation = 0.0f;
    private float minimapMoveStartTargetDistance = 0.0f;
    private float minimapMoveStartTargetX = 50.0f;
    private float minimapMoveStartTargetY = 50.0f;
    private float minimapRecoveryBaseTargetDistance = Float.NaN;
    private boolean randomMovePending = false;
    private float randomMoveStartX = 0.5f;
    private float randomMoveStartY = 0.5f;
    private float lastRandomDirectionX = 0.0f;
    private float lastRandomDirectionY = 0.0f;
    private float randomMoveStartNavigateX = Float.NaN;
    private float randomMoveStartNavigateY = Float.NaN;
    private boolean randomMoveStartNavigateValid = false;
    private long randomMoveIssuedAt = 0;
    private int randomStallCount = 0;
    private int wrongXDirectionCount = 0;
    private int wrongYDirectionCount = 0;
    private final byte[][][] blockedMoveCount = (byte[][][]) Array.newInstance((Class<?>) Byte.TYPE, EDGE_GRID_SIZE, EDGE_GRID_SIZE, 8);
    private final byte[][][] visitedMoveCount = (byte[][][]) Array.newInstance((Class<?>) Byte.TYPE, EDGE_GRID_SIZE, EDGE_GRID_SIZE, 8);
    private final float[] learnedMoveHeadingX = new float[8];
    private final float[] learnedMoveHeadingY = new float[8];
    private final boolean[] learnedMoveHeading = new boolean[8];
    private int pendingRandomDirection = -1;
    private String loadedLearningMap = "";
    private long learningNextSpotAt = 0;
    private long lastCombatNudgeAt = 0;
    private boolean edgeAvoidingMove = false;
    private long navigateStationarySince = 0;
    private float navigateStationaryX = Float.NaN;
    private float navigateStationaryY = Float.NaN;
    private int returnMoveIndex = -1;
    private final ArrayList<RandomStep> targetRecoveryMoves = new ArrayList<>();
    private long targetLastSeenThisRunAt = 0;
    private long returnStatusUnchangedSince = 0;
    private String trackedReturnStatus = "";
    private boolean lostTargetReturning = false;
    private boolean targetRecoveryExhausted = false;
    private boolean pendingTargetRecoveryStep = false;
    private boolean routeStallRecovery = false;
    private final List<RandomStep> randomMoves = new ArrayList();
    private final Random movementRandom = new Random();
    private final int[] randomDirectionBag = new int[8];
    private int randomDirectionBagIndex = 8;
    private int lastRandomDirectionIndex = -1;
    private long randomExploreUntil = 0;
    private boolean randomExploreWaitingAtBoundary = false;
    private int randomExploreDirection = -1;
    private int lastRandomExploreDirection = -1;
    private int randomExploreDirectionBagIndex = 8;
    private final int[] randomExploreDirectionBag = new int[8];
    private float joystickAxisX = 1.0f;
    private float joystickAxisY = 1.0f;
    private float lastJoystickMoveX = 0.0f;
    private float lastJoystickMoveY = 0.0f;
    private long waypointProgressAt = 0;
    private float bestWaypointDistance = Float.MAX_VALUE;
    private int progressWaypoint = -1;
    private String lastPicker = "";
    private boolean miniMinimized = false;
    private int miniWindowX = -1;
    private int miniWindowY = -1;
    private final Runnable tick = new Runnable() { // from class: com.diablombot.MacroAccessibilityService.1
        @Override // java.lang.Runnable
        public void run() {
            MacroAccessibilityService.this.step();
        }
    };

    static /* synthetic */ int access$1676(MacroAccessibilityService macroAccessibilityService, int i) {
        int i2 = i | macroAccessibilityService.attackRoundSkillMask;
        macroAccessibilityService.attackRoundSkillMask = i2;
        return i2;
    }

    static /* synthetic */ int access$1708(MacroAccessibilityService macroAccessibilityService) {
        int i = macroAccessibilityService.completedAttackSkillRounds;
        macroAccessibilityService.completedAttackSkillRounds = i + 1;
        return i;
    }

    static /* synthetic */ int access$2108(MacroAccessibilityService macroAccessibilityService) {
        int i = macroAccessibilityService.attacksAtWaypoint;
        macroAccessibilityService.attacksAtWaypoint = i + 1;
        return i;
    }

    static /* synthetic */ int access$2408(MacroAccessibilityService macroAccessibilityService) {
        int i = macroAccessibilityService.waypointTapCount;
        macroAccessibilityService.waypointTapCount = i + 1;
        return i;
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onServiceConnected() {
        this.prefs = getSharedPreferences("macro", 0);
        this.mainTabReceiver = new BroadcastReceiver() { // from class: com.diablombot.MacroAccessibilityService.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                MacroAccessibilityService.this.updateMainTab();
            }
        };
        IntentFilter intentFilter = new IntentFilter("com.diablombot.SHOW_MAIN_TAB");
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.mainTabReceiver, intentFilter, 4);
        } else {
            registerReceiver(this.mainTabReceiver, intentFilter);
        }
        this.handler.post(this.tick);
    }

    @Override // android.app.Service, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        refreshMinimapOverlay();
        if (this.miniMapView != null) {
            this.miniMapView.postInvalidate();
        }
        if (this.miniWindow != null && this.miniWm != null) {
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
            int i = getResources().getDisplayMetrics().widthPixels;
            int i2 = getResources().getDisplayMetrics().heightPixels;
            layoutParams.x = (int) clamp(layoutParams.x, 0.0f, Math.max(0, i - this.miniWindow.getWidth()));
            layoutParams.y = (int) clamp(layoutParams.y, 0.0f, Math.max(0, i2 - this.miniWindow.getHeight()));
            try {
                this.miniWm.updateViewLayout(this.miniWindow, layoutParams);
            } catch (Exception e) {
            }
        }
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
        stopMacro();
    }

    @Override // android.accessibilityservice.AccessibilityService
    protected boolean onKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getKeyCode() == 25 && keyEvent.getAction() == 0 && this.prefs != null && this.prefs.getBoolean("running", false)) {
            stopBotKeepMini();
            return true;
        }
        return super.onKeyEvent(keyEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:1084:0x268e  */
    /* JADX WARN: Removed duplicated region for block: B:1085:0x2696  */
    /* JADX WARN: Removed duplicated region for block: B:1089:0x26a9  */
    /* JADX WARN: Removed duplicated region for block: B:1090:0x26ae  */
    /* JADX WARN: Removed duplicated region for block: B:1095:0x26f2  */
    /* JADX WARN: Removed duplicated region for block: B:1096:0x26fd A[PHI: r8 r40 r45 r47 r52 r53 r54
      0x26fd: PHI (r8v54 int) = (r8v52 int), (r8v55 int) binds: [B:1094:0x26f0, B:1079:0x2669] A[DONT_GENERATE, DONT_INLINE]
      0x26fd: PHI (r40v14 int) = (r40v12 int), (r40v16 int) binds: [B:1094:0x26f0, B:1079:0x2669] A[DONT_GENERATE, DONT_INLINE]
      0x26fd: PHI (r45v6 int[]) = (r45v4 int[]), (r45v8 int[]) binds: [B:1094:0x26f0, B:1079:0x2669] A[DONT_GENERATE, DONT_INLINE]
      0x26fd: PHI (r47v7 float[]) = (r47v5 float[]), (r47v8 float[]) binds: [B:1094:0x26f0, B:1079:0x2669] A[DONT_GENERATE, DONT_INLINE]
      0x26fd: PHI (r52v6 float[]) = (r52v4 float[]), (r52v7 float[]) binds: [B:1094:0x26f0, B:1079:0x2669] A[DONT_GENERATE, DONT_INLINE]
      0x26fd: PHI (r53v5 float) = (r53v3 float), (r53v6 float) binds: [B:1094:0x26f0, B:1079:0x2669] A[DONT_GENERATE, DONT_INLINE]
      0x26fd: PHI (r54v6 float[]) = (r54v4 float[]), (r54v7 float[]) binds: [B:1094:0x26f0, B:1079:0x2669] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:1118:0x283d  */
    /* JADX WARN: Removed duplicated region for block: B:1121:0x28ae  */
    /* JADX WARN: Removed duplicated region for block: B:1122:0x28b1  */
    /* JADX WARN: Removed duplicated region for block: B:1140:0x290f  */
    /* JADX WARN: Removed duplicated region for block: B:1145:0x2933  */
    /* JADX WARN: Removed duplicated region for block: B:1149:0x293f  */
    /* JADX WARN: Removed duplicated region for block: B:1150:0x2942  */
    /* JADX WARN: Removed duplicated region for block: B:1153:0x294d A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:1179:0x2a61  */
    /* JADX WARN: Removed duplicated region for block: B:1184:0x2a69  */
    /* JADX WARN: Removed duplicated region for block: B:1196:0x2ad1  */
    /* JADX WARN: Removed duplicated region for block: B:1199:0x2af7 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:1201:0x2b00  */
    /* JADX WARN: Removed duplicated region for block: B:1203:0x2b04  */
    /* JADX WARN: Removed duplicated region for block: B:1205:0x2b9b  */
    /* JADX WARN: Removed duplicated region for block: B:1207:0x2ba5  */
    /* JADX WARN: Removed duplicated region for block: B:1216:0x2af1 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:126:0x0552  */
    /* JADX WARN: Removed duplicated region for block: B:132:0x0569  */
    /* JADX WARN: Removed duplicated region for block: B:134:0x056d  */
    /* JADX WARN: Removed duplicated region for block: B:137:0x058a  */
    /* JADX WARN: Removed duplicated region for block: B:147:0x05d0  */
    /* JADX WARN: Removed duplicated region for block: B:150:0x05e5  */
    /* JADX WARN: Removed duplicated region for block: B:153:0x05eb  */
    /* JADX WARN: Removed duplicated region for block: B:156:0x05f4  */
    /* JADX WARN: Removed duplicated region for block: B:159:0x0607  */
    /* JADX WARN: Removed duplicated region for block: B:162:0x060d A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:165:0x0612  */
    /* JADX WARN: Removed duplicated region for block: B:168:0x0620  */
    /* JADX WARN: Removed duplicated region for block: B:171:0x0636  */
    /* JADX WARN: Removed duplicated region for block: B:175:0x067d  */
    /* JADX WARN: Removed duplicated region for block: B:178:0x0693  */
    /* JADX WARN: Removed duplicated region for block: B:182:0x06a3 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:185:0x06a9  */
    /* JADX WARN: Removed duplicated region for block: B:191:0x06bd  */
    /* JADX WARN: Removed duplicated region for block: B:194:0x06d2  */
    /* JADX WARN: Removed duplicated region for block: B:202:0x0709  */
    /* JADX WARN: Removed duplicated region for block: B:204:0x071d  */
    /* JADX WARN: Removed duplicated region for block: B:211:0x082c  */
    /* JADX WARN: Removed duplicated region for block: B:214:0x0841  */
    /* JADX WARN: Removed duplicated region for block: B:218:0x08a1 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:221:0x08a7  */
    /* JADX WARN: Removed duplicated region for block: B:224:0x08ba  */
    /* JADX WARN: Removed duplicated region for block: B:227:0x08e8  */
    /* JADX WARN: Removed duplicated region for block: B:230:0x08ed  */
    /* JADX WARN: Removed duplicated region for block: B:231:0x0901  */
    /* JADX WARN: Removed duplicated region for block: B:233:0x0907  */
    /* JADX WARN: Removed duplicated region for block: B:236:0x090d  */
    /* JADX WARN: Removed duplicated region for block: B:238:0x0910  */
    /* JADX WARN: Removed duplicated region for block: B:241:0x0916  */
    /* JADX WARN: Removed duplicated region for block: B:243:0x0919  */
    /* JADX WARN: Removed duplicated region for block: B:253:0x095d  */
    /* JADX WARN: Removed duplicated region for block: B:257:0x096b  */
    /* JADX WARN: Removed duplicated region for block: B:263:0x097e  */
    /* JADX WARN: Removed duplicated region for block: B:266:0x098d  */
    /* JADX WARN: Removed duplicated region for block: B:269:0x09c2  */
    /* JADX WARN: Removed duplicated region for block: B:272:0x09cf A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:279:0x09e8  */
    /* JADX WARN: Removed duplicated region for block: B:285:0x09f8  */
    /* JADX WARN: Removed duplicated region for block: B:287:0x09fb A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:289:0x09ff  */
    /* JADX WARN: Removed duplicated region for block: B:292:0x0a14  */
    /* JADX WARN: Removed duplicated region for block: B:293:0x0a16  */
    /* JADX WARN: Removed duplicated region for block: B:295:0x0a19 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:299:0x0a20  */
    /* JADX WARN: Removed duplicated region for block: B:301:0x0a23 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:304:0x0a29  */
    /* JADX WARN: Removed duplicated region for block: B:307:0x0a32 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:313:0x0a6e  */
    /* JADX WARN: Removed duplicated region for block: B:320:0x0a88  */
    /* JADX WARN: Removed duplicated region for block: B:322:0x0a8b A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:327:0x0a95  */
    /* JADX WARN: Removed duplicated region for block: B:329:0x0a98  */
    /* JADX WARN: Removed duplicated region for block: B:337:0x0b0f  */
    /* JADX WARN: Removed duplicated region for block: B:357:0x0bcb  */
    /* JADX WARN: Removed duplicated region for block: B:361:0x0bd2  */
    /* JADX WARN: Removed duplicated region for block: B:384:0x0c6c  */
    /* JADX WARN: Removed duplicated region for block: B:388:0x0c7b  */
    /* JADX WARN: Removed duplicated region for block: B:391:0x0c8d A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:396:0x0c9c  */
    /* JADX WARN: Removed duplicated region for block: B:399:0x0cd4 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:407:0x0d02  */
    /* JADX WARN: Removed duplicated region for block: B:462:0x0e51  */
    /* JADX WARN: Removed duplicated region for block: B:465:0x0e76 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:479:0x0ecc  */
    /* JADX WARN: Removed duplicated region for block: B:481:0x0ed0  */
    /* JADX WARN: Removed duplicated region for block: B:484:0x0eda  */
    /* JADX WARN: Removed duplicated region for block: B:489:0x0ef5  */
    /* JADX WARN: Removed duplicated region for block: B:490:0x0ef7  */
    /* JADX WARN: Removed duplicated region for block: B:493:0x0f0d  */
    /* JADX WARN: Removed duplicated region for block: B:494:0x0f10  */
    /* JADX WARN: Removed duplicated region for block: B:498:0x0f1d A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:505:0x0f35  */
    /* JADX WARN: Removed duplicated region for block: B:507:0x0f38  */
    /* JADX WARN: Removed duplicated region for block: B:513:0x0f48  */
    /* JADX WARN: Removed duplicated region for block: B:514:0x0f79  */
    /* JADX WARN: Removed duplicated region for block: B:516:0x0f8d A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:529:0x1057  */
    /* JADX WARN: Removed duplicated region for block: B:532:0x107f  */
    /* JADX WARN: Removed duplicated region for block: B:533:0x1081  */
    /* JADX WARN: Removed duplicated region for block: B:535:0x1084  */
    /* JADX WARN: Removed duplicated region for block: B:67:0x0277  */
    /* JADX WARN: Removed duplicated region for block: B:704:0x143d  */
    /* JADX WARN: Removed duplicated region for block: B:707:0x144c A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:77:0x0300  */
    /* JADX WARN: Removed duplicated region for block: B:868:0x1c19  */
    /* JADX WARN: Removed duplicated region for block: B:869:0x1c1c  */
    /* JADX WARN: Removed duplicated region for block: B:871:0x1c22  */
    /* JADX WARN: Removed duplicated region for block: B:884:0x1cf1  */
    /* JADX WARN: Removed duplicated region for block: B:890:0x1d15  */
    /* JADX WARN: Removed duplicated region for block: B:891:0x1d18  */
    /* JADX WARN: Removed duplicated region for block: B:896:0x1d3d  */
    /* JADX WARN: Removed duplicated region for block: B:899:0x1d42  */
    /* JADX WARN: Removed duplicated region for block: B:900:0x1d4c  */
    /* JADX WARN: Removed duplicated region for block: B:903:0x1d7c  */
    /* JADX WARN: Removed duplicated region for block: B:904:0x1d87  */
    /* JADX WARN: Removed duplicated region for block: B:907:0x1d90  */
    /* JADX WARN: Removed duplicated region for block: B:908:0x1d9b  */
    /* JADX WARN: Removed duplicated region for block: B:911:0x1dae  */
    /* JADX WARN: Removed duplicated region for block: B:912:0x1dc0  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void step() {
        int i;
        boolean z;
        int i2;
        boolean z2;
        boolean z3;
        int i3;
        String str;
        String str2;
        String str3;
        boolean z4;
        boolean z5;
        boolean z6;
        String str4;
        boolean z7;
        String str5;
        String str6;
        boolean z8;
        int i4;
        String str7;
        GestureDescription.Builder builder;
        boolean z9;
        boolean z10;
        boolean z11;
        GestureDescription.Builder builder2;
        boolean z12;
        boolean z13;
        boolean z14;
        float f;
        float f2;
        String str8;
        float f3;
        float fClamp;
        float f4;
        String str9;
        boolean z15;
        float f5;
        boolean z16;
        float fHypot;
        String str10;
        float f6;
        boolean z17;
        float f7;
        float fHypot2;
        boolean z18;
        float f8;
        String str11;
        String str12;
        boolean z19;
        float f9;
        String str13;
        String str14;
        boolean z20;
        String str15;
        float f10;
        String str16;
        String str17;
        boolean z21;
        boolean z22;
        boolean z23;
        GestureDescription.Builder builder3;
        boolean z24;
        String str18;
        GestureDescription.Builder builder4;
        String str19;
        boolean z25;
        float fMax;
        String str20;
        String str21;
        String str22;
        boolean z26;
        float f11;
        float f12;
        String str23;
        float f13;
        String str24;
        String str25;
        float f14;
        float f15;
        float f16;
        float f17;
        boolean z27;
        float f18;
        boolean z28;
        String str26;
        float f19;
        boolean z29;
        float f20;
        long j;
        String str27;
        String str28;
        int i5;
        String str29;
        String str30;
        int i6;
        List<Point> list;
        boolean z30;
        int i7;
        int iNextSequenceAction;
        boolean z31;
        int i8;
        float f21;
        float f22;
        String str31;
        String str32;
        String str33;
        int i9;
        float f23;
        float f24;
        int i10;
        boolean z32;
        float f25;
        String str34;
        float f26;
        float f27;
        int i11;
        String str35;
        int i12;
        String str36;
        String str37;
        String str38;
        int iNextRandomDirectionIndex;
        float f28;
        int i13;
        long jMin;
        long j2;
        float f29;
        int i14;
        String str39;
        String str40;
        long j3;
        float f30;
        float f31;
        float f32;
        boolean z33;
        long j4;
        int i15;
        float f33;
        String str41;
        float fCosineRotation;
        float f34;
        long jMax;
        int i16;
        int i17;
        int[] iArr;
        float[] fArr;
        float f35;
        float[] fArr2;
        int i18;
        int[] iArr2;
        float f36;
        int i19;
        float[] fArr3;
        float fMaxMoveInsideReturnRadius;
        int i20;
        int i21;
        int i22;
        String str42;
        int i23;
        String str43;
        String str44;
        long j5;
        int i24;
        int i25;
        String str45;
        String str46;
        float f37;
        boolean z34;
        float f38;
        float f39;
        float f40;
        long j6;
        float f41;
        String str47;
        String str48;
        float f42;
        int i26;
        float f43;
        float f44;
        long jRound;
        float f45;
        float f46;
        float f47;
        int i27;
        String str49;
        String str50;
        float f48;
        String str51;
        float f49;
        RandomStep randomStep;
        String str52;
        boolean z35;
        long j7;
        boolean z36;
        float f50;
        String str53;
        float f51;
        float fMax2;
        String str54;
        int i28;
        int i29;
        boolean z37;
        boolean z38;
        String str55;
        final int iNextSequenceAction2;
        if (this.prefs == null) {
            return;
        }
        updateMainTab();
        String str56 = "";
        if (!this.prefs.getBoolean("running", false)) {
            if (this.prefs.getBoolean("mapTracking", false)) {
                updateMinimapOutline();
            } else {
                removeMinimapOutline();
            }
            updatePicker();
            if (this.wasRunning) {
                clearSkillIndicators();
                this.prefs.edit().putString("botState", "BOT STOPPED").putString("returnFlow", "").putLong("returnNextAt", 0L).putInt("currentWaypoint", -1).apply();
            }
            this.wasRunning = false;
            if (this.prefs.getBoolean("miniHiddenByUser", false)) {
                removeMiniWindow();
            } else {
                updateMiniWindow();
            }
            this.handler.postDelayed(this.tick, 350L);
            return;
        }
        if (!this.wasRunning) {
            resetTimers();
            this.routeIndex = 0;
            this.routeDirection = 1;
            this.waypointTapCount = 0;
            this.waypointTapIndex = 0;
            this.waypointMovePending = false;
            this.waypointWaiting = false;
            this.waypointPauseUntil = 0L;
            this.nextRandomMoveAt = 0L;
            float f52 = (!this.prefs.getBoolean("randomMode", false) && this.prefs.getBoolean("macroOriginReady", false)) ? this.prefs.getFloat("macroOriginX", 0.5f) : this.prefs.getFloat("playerX", 0.5f);
            this.randomMapX = f52;
            this.randomStartX = f52;
            float f53 = (!this.prefs.getBoolean("randomMode", false) && this.prefs.getBoolean("macroOriginReady", false)) ? this.prefs.getFloat("macroOriginY", 0.5f) : this.prefs.getFloat("playerY", 0.5f);
            this.randomMapY = f53;
            this.randomStartY = f53;
            this.randomReturnAt = 0L;
            this.randomExploreUntil = 0L;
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
            this.returnStatusUnchangedSince = 0L;
            this.targetLastSeenThisRunAt = 0L;
            this.targetRecoveryMoves.clear();
            this.minimapArrivalConfirmations = 0;
            this.minimapReturnEnemyPause = false;
            this.minimapEnemyClearSince = 0L;
            this.minimapTrackingWaitSince = 0L;
            this.lastMinimapArrivalScanAt = 0L;
            this.lastMinimapMoveScanAt = 0L;
            this.minimapMoveStartScanAt = 0L;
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
            this.navigateStationarySince = 0L;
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
            this.waypointProgressAt = 0L;
            this.bestWaypointDistance = Float.MAX_VALUE;
            this.progressWaypoint = -1;
            this.wasRunning = true;
            this.miniMinimized = false;
            removeMiniTab();
            if (this.prefs.getBoolean("randomMode", false)) {
                resetRandomTrailAtPlayer(this.randomStartX, this.randomStartY);
            }
            this.prefs.edit().putBoolean("miniHiddenByUser", false).putBoolean("minimapTargetReached", false).putInt("currentWaypoint", this.routeIndex).putString("botState", "ROUTE ACTIVE").apply();
        }
        updateMiniWindow();
        updateMinimapOutline();
        updatePicker();
        if (this.busy) {
            return;
        }
        int i30 = getResources().getDisplayMetrics().widthPixels;
        int i31 = getResources().getDisplayMetrics().heightPixels;
        GestureDescription.Builder builder5 = new GestureDescription.Builder();
        List<Point> points = parsePoints(this.prefs.getString("waypoints", ""));
        boolean z39 = this.prefs.getBoolean("playerValid", false);
        boolean z40 = z39 && System.currentTimeMillis() - this.prefs.getLong("playerAt", 0L) < 1800;
        long jCurrentTimeMillis = System.currentTimeMillis();
        final boolean z41 = this.prefs.getBoolean("randomMode", false);
        if (this.prefs.getBoolean("learnMap", true)) {
            String string = this.prefs.getString("macroMap", "Sw-Moonlit");
            if (!string.equals(this.loadedLearningMap)) {
                loadMapLearning(string);
            }
        }
        String string2 = this.prefs.getBoolean("returnEnabled", false) ? "" : this.prefs.getString("returnFlow", "");
        boolean z42 = !string2.isEmpty();
        if (z42) {
            i = i30;
            z = z40;
            i2 = i31;
        } else {
            if (this.prefs.getBoolean("monster", false)) {
                z = z40;
                boolean z43 = jCurrentTimeMillis - this.prefs.getLong("captureScanAt", 0L) < 650;
                iNextSequenceAction2 = nextSequenceAction(false, jCurrentTimeMillis, z43);
                if (iNextSequenceAction2 >= 0) {
                    i = i30;
                    i2 = i31;
                } else {
                    GestureDescription.Builder builder6 = new GestureDescription.Builder();
                    addTap(builder6, "o" + iNextSequenceAction2, iNextSequenceAction2, false, i30, i31);
                    this.prefs.edit().putString("lastAction", iNextSequenceAction2 == 0 ? "POTION" : iNextSequenceAction2 == 1 ? "PASSIVE" : "OTHER " + (iNextSequenceAction2 - 1)).putLong("lastActionAt", jCurrentTimeMillis).apply();
                    this.busy = true;
                    if (!dispatchGesture(builder6.build(), new AccessibilityService.GestureResultCallback() { // from class: com.diablombot.MacroAccessibilityService.3
                        @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                        public void onCompleted(GestureDescription gestureDescription) {
                            MacroAccessibilityService.this.otherSequenceIndex = (iNextSequenceAction2 + 1) % 6;
                            MacroAccessibilityService.this.nextOther[iNextSequenceAction2] = System.currentTimeMillis() + MacroAccessibilityService.this.interval("o" + iNextSequenceAction2, 30.0f);
                            MacroAccessibilityService.this.busy = false;
                            MacroAccessibilityService.this.handler.post(MacroAccessibilityService.this.tick);
                        }

                        @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                        public void onCancelled(GestureDescription gestureDescription) {
                            MacroAccessibilityService.this.nextOther[iNextSequenceAction2] = System.currentTimeMillis() + 1000;
                            MacroAccessibilityService.this.otherInitialized[iNextSequenceAction2] = true;
                            MacroAccessibilityService.this.busy = false;
                            MacroAccessibilityService.this.handler.postDelayed(MacroAccessibilityService.this.tick, 250L);
                        }
                    }, this.handler)) {
                        this.nextOther[iNextSequenceAction2] = jCurrentTimeMillis + 1000;
                        this.otherInitialized[iNextSequenceAction2] = true;
                        this.busy = false;
                        this.handler.postDelayed(this.tick, 250L);
                        return;
                    }
                    return;
                }
            } else {
                z = z40;
            }
            iNextSequenceAction2 = nextSequenceAction(false, jCurrentTimeMillis, z43);
            if (iNextSequenceAction2 >= 0) {
            }
        }
        if (z42) {
            float f54 = i;
            float fPct = (pct("returnMapx", "50") * f54) / 100.0f;
            z3 = z42;
            float f55 = i2;
            float fPct2 = (pct("returnMapy", "50") * f55) / 100.0f;
            z2 = z39;
            if (string2.equals("TAP_MAP")) {
                addScreenTap(builder5, fPct, fPct2);
                this.prefs.edit().putString("botState", "OPENING GAME MAP").apply();
                str3 = "MAP";
                i3 = i2;
                str = "playerY";
                str2 = "playerX";
                z4 = true;
            } else {
                if (string2.equals("WAIT_TARGET_SEARCH")) {
                    i3 = i2;
                    str55 = "";
                    if (jCurrentTimeMillis >= this.prefs.getLong("returnPhaseAt", jCurrentTimeMillis + 60000)) {
                        this.prefs.edit().putString("returnFlow", "SEARCH_TARGET").putString("botState", "SEARCHING FOR MAP POINT").apply();
                        str = "playerY";
                        str2 = "playerX";
                        str56 = str55;
                    }
                } else {
                    i3 = i2;
                    str55 = "";
                }
                if (string2.equals("SEARCH_TARGET") && this.prefs.getBoolean("returnTargetFound", false) && jCurrentTimeMillis - this.prefs.getLong("returnTargetAt", 0L) < 2500) {
                    addScreenTap(builder5, (this.prefs.getFloat("returnTargetX", 50.0f) * f54) / 100.0f, (this.prefs.getFloat("returnTargetY", 50.0f) * f55) / 100.0f);
                    str3 = "TARGET";
                    str = "playerY";
                    str2 = "playerX";
                    str56 = str55;
                    z4 = true;
                } else if (string2.equals("WAIT_NAV_SEARCH") && jCurrentTimeMillis >= this.prefs.getLong("returnPhaseAt", 60000 + jCurrentTimeMillis)) {
                    this.prefs.edit().putString("returnFlow", "SEARCH_NAVIGATE").putString("botState", "SEARCHING FOR NAVIGATE BUTTON").apply();
                    str = "playerY";
                    str2 = "playerX";
                    str56 = str55;
                } else if (string2.equals("SEARCH_NAVIGATE") && this.prefs.getBoolean("returnNavigateFound", false) && jCurrentTimeMillis - this.prefs.getLong("returnNavigateAt", 0L) < 2500) {
                    addScreenTap(builder5, (this.prefs.getFloat("returnNavigateX", 50.0f) * f54) / 100.0f, (this.prefs.getFloat("returnNavigateY", 50.0f) * f55) / 100.0f);
                    str3 = "NAVIGATE";
                    str = "playerY";
                    str2 = "playerX";
                    str56 = str55;
                    z4 = true;
                } else if (!string2.equals("WAIT_TRAVEL") || jCurrentTimeMillis < this.prefs.getLong("returnPhaseAt", Long.MAX_VALUE)) {
                    str = "playerY";
                    str2 = "playerX";
                    str56 = str55;
                } else {
                    str56 = str55;
                    SharedPreferences.Editor editorPutString = this.prefs.edit().putString("returnFlow", str56).putString("waypointTrail", str56).putString("randomTrail", str56).putBoolean("macroOriginReady", false).putLong("returnNextAt", ((long) (Math.max(1.0f, parse(this.prefs.getString("returnMinutes", "30"), 30.0f)) * 60000.0f)) + jCurrentTimeMillis).putString("botState", "RETURN COMPLETE · MOVEMENT RESUMED");
                    if (z) {
                        str2 = "playerX";
                        str = "playerY";
                        editorPutString.putFloat("macroOriginX", this.prefs.getFloat(str2, 0.5f)).putFloat("macroOriginY", this.prefs.getFloat(str, 0.5f)).putBoolean("macroOriginReady", true);
                    } else {
                        str = "playerY";
                        str2 = "playerX";
                    }
                    editorPutString.apply();
                    this.randomMoves.clear();
                    resetRandomTrailAtPlayer();
                    this.randomReturning = false;
                    this.returnMoveIndex = -1;
                    this.randomReturnAt = ((long) (Math.max(1.0f, parse(this.prefs.getString("randomDuration", "300"), 300.0f)) * 1000.0f)) + jCurrentTimeMillis;
                    this.nextRandomMoveAt = jCurrentTimeMillis;
                    str3 = str56;
                    z4 = false;
                    z3 = false;
                }
            }
            boolean z44 = z4;
            String str57 = str3;
            long j8 = this.prefs.getLong("captureScanAt", 0L);
            boolean z45 = j8 <= 0 && jCurrentTimeMillis - j8 < 350;
            z5 = !this.prefs.getBoolean("monster", false) && jCurrentTimeMillis - j8 < 650;
            if (z5) {
                z6 = z44;
                str4 = "botState";
                if (jCurrentTimeMillis - this.prefs.getLong("monsterAt", 0L) > 1200) {
                    this.attackRoundSkillMask = 0;
                    this.completedAttackSkillRounds = 0;
                    this.combatRandomMovePending = false;
                }
            } else {
                z6 = z44;
                str4 = "botState";
            }
            if (z5 && this.prefs.getBoolean("learnMap", true) && z && jCurrentTimeMillis - this.prefs.getLong("playerAt", 0L) < 1800) {
                recordMonsterLocation(this.prefs.getFloat(str2, 0.5f), this.prefs.getFloat(str, 0.5f));
            }
            z7 = this.prefs.getBoolean("returnEnabled", false);
            if (this.prefs.getBoolean("returnTargetFound", false)) {
                str5 = str56;
                str6 = "minimapTargetReached";
            } else {
                str5 = str56;
                str6 = "minimapTargetReached";
                z8 = jCurrentTimeMillis - this.prefs.getLong("returnTargetAt", 0L) < 1800;
                if (z8) {
                    this.targetLastSeenThisRunAt = jCurrentTimeMillis;
                    this.targetRecoveryExhausted = false;
                }
                if (this.minimapReturning) {
                    i4 = i;
                    str7 = str6;
                    boolean z46 = this.prefs.getLong("returnTargetAt", 0L) > 0;
                    boolean z47 = !z8 || z46;
                    boolean z48 = z6;
                    if (this.prefs.getBoolean("returnNavigateFound", false)) {
                        builder = builder5;
                        z9 = z46;
                    } else {
                        builder = builder5;
                        z9 = z46;
                        z10 = jCurrentTimeMillis - this.prefs.getLong("returnNavigateAt", 0L) < 1800;
                        float fMiniPct = miniPct("miniX", "76");
                        float fMiniPct2 = miniPct("miniY", "0");
                        float fMax3 = Math.max(1.0f, miniPct("miniW", "15.3"));
                        float fMax4 = Math.max(1.0f, miniPct("miniH", "21"));
                        boolean z49 = z45;
                        float f56 = this.prefs.getFloat("returnTargetX", 50.0f);
                        float f57 = this.prefs.getFloat("returnTargetY", 50.0f);
                        if (z) {
                            z11 = z47;
                            builder2 = builder;
                            boolean z50 = jCurrentTimeMillis - this.prefs.getLong("playerAt", 0L) < 1800;
                            z12 = this.prefs.getBoolean("returnPlayerAnchorSet", false);
                            if (z41 || !z7) {
                                z13 = z8;
                                z14 = !this.prefs.getBoolean("returnUsePlayerAnchor", true) && z12;
                                if (z14) {
                                    f4 = this.prefs.getFloat("returnPlayerAnchorX", 0.5f);
                                } else {
                                    f = 0.0f;
                                    f2 = 1.0f;
                                    if (z10) {
                                        f4 = (this.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / fMax3;
                                    } else {
                                        if (z50) {
                                            str8 = str7;
                                            f3 = this.prefs.getFloat(str2, 0.5f);
                                        } else {
                                            str8 = str7;
                                            f3 = (this.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / fMax3;
                                            f = 0.0f;
                                        }
                                        fClamp = clamp(f3, f, 1.0f);
                                        float f58 = fClamp;
                                        if (!z14) {
                                            str9 = str2;
                                            z15 = z14;
                                            f5 = this.prefs.getFloat("returnPlayerAnchorY", 0.5f);
                                        } else {
                                            str9 = str2;
                                            z15 = z14;
                                            f5 = (!z10 && z50) ? this.prefs.getFloat(str, 0.5f) : (this.prefs.getFloat("returnNavigateY", 50.0f) - fMiniPct2) / fMax4;
                                        }
                                        float fClamp2 = clamp(f5, f, f2);
                                        float fClamp3 = clamp((f56 - fMiniPct) / fMax3, f, f2);
                                        float fClamp4 = clamp((f57 - fMiniPct2) / fMax4, f, f2);
                                        int i32 = i4;
                                        float f59 = i32;
                                        float f60 = (fMax3 * f59) / 100.0f;
                                        String str58 = str;
                                        int i33 = i3;
                                        float f61 = i33;
                                        int i34 = i33;
                                        float f62 = (fMax4 * f61) / 100.0f;
                                        float f63 = f59 * 0.5f;
                                        float f64 = f61 * 0.5f;
                                        z16 = z50;
                                        float fMax5 = Math.max(1.0f, Math.min(f60, f62));
                                        fHypot = (float) Math.hypot(((f56 - (fMiniPct + (f58 * fMax3))) * f59) / 100.0f, ((f57 - (fMiniPct2 + (fClamp2 * fMax4))) * f61) / 100.0f);
                                        float fMax6 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax5) / 100.0f);
                                        float f65 = 0.025f * fMax5;
                                        float fMax7 = Math.max(1.0f, fMax6 - Math.max(dp(4.0f), f65));
                                        float fMax8 = Math.max(1.0f, Math.min(fMax6 * 0.75f, Math.max(dp(8.0f), fMax5 * 0.16f)));
                                        float f66 = 0.2f * fMax6;
                                        float f67 = fMax5 * 0.06f;
                                        float fMax9 = Math.max(dp(6.0f), Math.min(f66, f67));
                                        String string3 = this.prefs.getString("miningPhase", "IDLE");
                                        if (this.prefs.getBoolean("mineFound", false)) {
                                            str10 = "miningPhase";
                                            f6 = fMax6;
                                        } else {
                                            str10 = "miningPhase";
                                            f6 = fMax6;
                                            boolean z51 = jCurrentTimeMillis - this.prefs.getLong("mineAt", 0L) < 1800;
                                            float f68 = this.prefs.getFloat("mineX", f56);
                                            float f69 = this.prefs.getFloat("mineY", f57);
                                            z17 = z51;
                                            f7 = f6;
                                            float fClamp5 = clamp((f68 - fMiniPct) / fMax3, 0.0f, 1.0f);
                                            float fClamp6 = clamp((f69 - fMiniPct2) / fMax4, 0.0f, 1.0f);
                                            fHypot2 = (float) Math.hypot(((f68 - f56) * f59) / 100.0f, ((f69 - f57) * f61) / 100.0f);
                                            float f70 = (fClamp5 - f58) * f60;
                                            float f71 = (fClamp6 - fClamp2) * f62;
                                            float fHypot3 = (float) Math.hypot(f70, f71);
                                            z18 = this.prefs.getBoolean("autoMining", false) && z7 && z41;
                                            if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
                                                f8 = f56;
                                                boolean z52 = Math.hypot((double) ((f68 - this.prefs.getFloat("miningIgnoredMineX", -100.0f)) / fMax3), (double) ((f69 - this.prefs.getFloat("miningIgnoredMineY", -100.0f)) / fMax4)) < 0.07999999821186066d;
                                                if (z18) {
                                                    str11 = str10;
                                                    this.prefs.edit().putString(str11, "IDLE").apply();
                                                    str12 = "IDLE";
                                                } else {
                                                    str11 = str10;
                                                    str12 = string3;
                                                }
                                                z19 = !z17 && fHypot2 <= f7;
                                                boolean z53 = !z19 && fHypot <= f7;
                                                if (z18) {
                                                    f9 = f70;
                                                } else {
                                                    f9 = f70;
                                                    if (str12.equals("IDLE") && z53 && !z5 && !z52) {
                                                        if (this.minimapReturning) {
                                                            z38 = false;
                                                            this.minimapReturning = false;
                                                            this.minimapArrivalConfirmations = 0;
                                                            this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                            this.randomMovePending = false;
                                                            this.minimapMovePending = false;
                                                        } else {
                                                            z38 = false;
                                                        }
                                                        str14 = str8;
                                                        str13 = str4;
                                                        this.prefs.edit().putBoolean(str14, z38).putString(str11, "SEEK").putString(str13, "MINE FOUND · MOVING TO ORE").apply();
                                                        str12 = "SEEK";
                                                    }
                                                    z20 = str12.equals("DIG") || str12.equals("DIG_TAPPED") || str12.equals("WAIT_GEM");
                                                    str15 = str12;
                                                    long j9 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                                                    if (!z20 || jCurrentTimeMillis - j9 < 5000) {
                                                        f10 = f69;
                                                        str16 = str14;
                                                        str17 = str15;
                                                    } else {
                                                        f10 = f69;
                                                        str16 = str14;
                                                        this.prefs.edit().putLong("miningIgnoreUntil", jCurrentTimeMillis + 20000).putLong("miningCompletedAt", jCurrentTimeMillis).putString(str11, "IDLE").putString(str13, "MINE COMPLETE · RESUMING BOT").apply();
                                                        str17 = "IDLE";
                                                    }
                                                    if (str17.equals("SEEK") && z19 && fHypot <= f7 && this.minimapReturning) {
                                                        this.minimapReturning = false;
                                                        this.minimapArrivalConfirmations = 0;
                                                        this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                        this.randomMovePending = false;
                                                        this.minimapMovePending = false;
                                                    }
                                                    boolean z54 = z18 && str17.equals("SEEK") && !z5 && z17 && z19;
                                                    z21 = z41 && z7;
                                                    boolean z55 = z18;
                                                    boolean z56 = jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800;
                                                    z22 = z15 || z10 || z16;
                                                    boolean z57 = z11 && z22 && z56;
                                                    if (str17.equals("SEEK") && z57 && z17 && fHypot3 <= fMax9) {
                                                        this.prefs.edit().putFloat("miningIgnoredMineX", f68).putFloat("miningIgnoredMineY", f10).putLong("miningIgnoreUntil", 20000 + jCurrentTimeMillis).putString(str11, "DIG").putLong("miningPhaseAt", jCurrentTimeMillis).putString(str13, "MINE REACHED · WAITING FOR PICKAXE").apply();
                                                        str17 = "DIG";
                                                    }
                                                    boolean z58 = z55 && (str17.equals("DIG") || str17.equals("DIG_TAPPED") || str17.equals("WAIT_GEM"));
                                                    z23 = (!z58 || z3 || this.minimapReturning || z5) ? false : true;
                                                    if (!z23 || !str17.equals("DIG")) {
                                                        builder3 = builder2;
                                                        if (z23 || !str17.equals("WAIT_GEM")) {
                                                            z24 = z22;
                                                        } else {
                                                            if (this.prefs.getBoolean("gemFound", false)) {
                                                                z24 = z22;
                                                                if (jCurrentTimeMillis - this.prefs.getLong("gemAt", 0L) < 700 && this.prefs.getBoolean("handFound", false) && jCurrentTimeMillis - this.prefs.getLong("handAt", 0L) < 700 && jCurrentTimeMillis >= this.prefs.getLong("miningNextHandAt", 0L)) {
                                                                    addScreenTap(builder3, (this.prefs.getFloat("handX", 50.0f) * f59) / 100.0f, (this.prefs.getFloat("handY", 50.0f) * f61) / 100.0f);
                                                                    this.prefs.edit().putLong("miningNextHandAt", 900 + jCurrentTimeMillis).putString(str13, "MINE REACHED · COLLECTING GEM").apply();
                                                                    str18 = "MINE_HAND";
                                                                    z48 = true;
                                                                }
                                                            } else {
                                                                z24 = z22;
                                                            }
                                                            if (this.prefs.getBoolean("gemFound", false)) {
                                                                this.prefs.edit().putString(str13, "GEM FOUND · WAITING FOR HAND BUTTON").apply();
                                                            } else {
                                                                this.prefs.edit().putString(str13, "MINE REACHED · CHECKING FOR GEM").apply();
                                                            }
                                                        }
                                                        str18 = str57;
                                                    } else if (this.prefs.getBoolean("pickaxeFound", false) && jCurrentTimeMillis - this.prefs.getLong("pickaxeAt", 0L) < 700) {
                                                        builder3 = builder2;
                                                        addScreenTap(builder3, (this.prefs.getFloat("pickaxeX", 50.0f) * f59) / 100.0f, (this.prefs.getFloat("pickaxeY", 50.0f) * f61) / 100.0f);
                                                        this.prefs.edit().putString(str11, "DIG_TAPPED").putString(str13, "MINE REACHED · USING PICKAXE").apply();
                                                        z24 = z22;
                                                        z48 = true;
                                                        str18 = "MINE_DIG";
                                                    } else {
                                                        builder3 = builder2;
                                                        this.prefs.edit().putString(str13, "MINE REACHED · WAITING FOR PICKAXE").apply();
                                                        z24 = z22;
                                                        str18 = str57;
                                                    }
                                                    if (!z21 || this.minimapReturning || !z10) {
                                                        builder4 = builder3;
                                                    } else {
                                                        builder4 = builder3;
                                                        if (jCurrentTimeMillis - this.prefs.getLong("returnNavigateAt", 0L) < 900) {
                                                            float fClamp7 = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / fMax3, 0.0f, 1.0f);
                                                            float fClamp8 = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - fMiniPct2) / fMax4, 0.0f, 1.0f);
                                                            if (this.navigateStationarySince == 0 || Float.isNaN(this.navigateStationaryX) || Float.isNaN(this.navigateStationaryY)) {
                                                                str19 = str18;
                                                                this.navigateStationarySince = jCurrentTimeMillis;
                                                                this.navigateStationaryX = fClamp7;
                                                                this.navigateStationaryY = fClamp8;
                                                                z37 = false;
                                                                if (z37 && !this.randomMovePending) {
                                                                    this.nextRandomMoveAt = Math.min(this.nextRandomMoveAt, jCurrentTimeMillis);
                                                                }
                                                                z25 = z37;
                                                            } else {
                                                                str19 = str18;
                                                                if (Math.hypot((fClamp7 - this.navigateStationaryX) * f60, (fClamp8 - this.navigateStationaryY) * f62) > 0.012f * fMax5) {
                                                                    this.navigateStationarySince = jCurrentTimeMillis;
                                                                    this.navigateStationaryX = fClamp7;
                                                                    this.navigateStationaryY = fClamp8;
                                                                    z37 = false;
                                                                    if (z37) {
                                                                        this.nextRandomMoveAt = Math.min(this.nextRandomMoveAt, jCurrentTimeMillis);
                                                                    }
                                                                    z25 = z37;
                                                                } else {
                                                                    z37 = jCurrentTimeMillis - this.navigateStationarySince >= 3000;
                                                                    if (z37) {
                                                                    }
                                                                    z25 = z37;
                                                                }
                                                            }
                                                        }
                                                        if (z21 || z57 || z9) {
                                                            this.minimapTrackingWaitSince = 0L;
                                                        } else if (this.minimapTrackingWaitSince == 0) {
                                                            this.minimapTrackingWaitSince = jCurrentTimeMillis;
                                                        }
                                                        float fHypot4 = (float) Math.hypot((f58 - this.randomStartX) * f60, (fClamp2 - this.randomStartY) * f62);
                                                        fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax5) / 100.0f);
                                                        if (z41 && !z7 && !this.randomReturning && z16 && fHypot4 > fMax) {
                                                            this.randomReturning = true;
                                                            this.returnMoveIndex = this.randomMoves.size() - 1;
                                                            this.randomStallCount = 0;
                                                            this.nextRandomMoveAt = jCurrentTimeMillis;
                                                            this.prefs.edit().putString(str13, "RANDOM RADIUS EXCEEDED · RETURNING TO START").apply();
                                                        }
                                                        if (z21) {
                                                            str20 = str16;
                                                            this.minimapReturning = false;
                                                            this.minimapTargetReached = false;
                                                            this.minimapArrivalConfirmations = 0;
                                                            this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                            this.minimapReturnEnemyPause = false;
                                                            this.minimapEnemyClearSince = 0L;
                                                        } else {
                                                            boolean z59 = z41 && z11;
                                                            if (!z59 || this.minimapReturning || this.randomExploreUntil != 0) {
                                                                str20 = str16;
                                                            } else if (fHypot <= fMax8) {
                                                                this.randomExploreDirection = nextRandomExploreDirection();
                                                                this.randomExploreUntil = 7000 + jCurrentTimeMillis;
                                                                this.randomExploreWaitingAtBoundary = false;
                                                                this.prefs.edit().putString(str13, "AT TARGET · EXPLORING " + randomDirectionName(this.randomExploreDirection)).apply();
                                                                str20 = str16;
                                                            } else {
                                                                this.minimapReturning = true;
                                                                this.minimapTargetReached = false;
                                                                this.minimapArrivalConfirmations = 0;
                                                                this.randomExploreWaitingAtBoundary = false;
                                                                str20 = str16;
                                                                this.prefs.edit().putBoolean(str20, false).putString(str13, "RETURNING TO TARGET BEFORE EXPLORING").apply();
                                                            }
                                                            if (z59 && !this.minimapReturning && this.randomExploreUntil > 0 && jCurrentTimeMillis >= this.randomExploreUntil) {
                                                                this.minimapReturning = true;
                                                                this.randomExploreWaitingAtBoundary = false;
                                                                this.minimapTargetReached = false;
                                                                this.minimapArrivalConfirmations = 0;
                                                                this.randomStallCount = 0;
                                                                this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                this.prefs.edit().putBoolean(str20, false).putString(str13, "7 SECOND EXPLORE COMPLETE · RETURNING TO TARGET").apply();
                                                            }
                                                            if (z57 && this.minimapReturning && fHypot <= fMax8) {
                                                                this.minimapTargetReached = true;
                                                            }
                                                            if (z57 && !this.minimapReturning && fHypot >= fMax7) {
                                                                if (!z59 || this.randomExploreUntil <= jCurrentTimeMillis) {
                                                                    this.minimapReturning = true;
                                                                    this.randomExploreWaitingAtBoundary = false;
                                                                    this.minimapTargetReached = false;
                                                                    this.minimapArrivalConfirmations = 0;
                                                                    this.randomStallCount = 0;
                                                                    this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                    this.prefs.edit().putBoolean(str20, false).apply();
                                                                } else {
                                                                    this.randomExploreWaitingAtBoundary = false;
                                                                    this.prefs.edit().putString(str13, "RADIUS EDGE · SURVEYING " + randomDirectionName(this.randomExploreDirection)).apply();
                                                                }
                                                            }
                                                            if (this.minimapReturning && z5) {
                                                                this.minimapReturnEnemyPause = true;
                                                                this.minimapEnemyClearSince = 0L;
                                                            } else if (this.minimapReturning && this.minimapReturnEnemyPause) {
                                                                if (this.minimapEnemyClearSince == 0) {
                                                                    this.minimapEnemyClearSince = jCurrentTimeMillis;
                                                                }
                                                                if (jCurrentTimeMillis - this.minimapEnemyClearSince >= 1000) {
                                                                    this.minimapReturnEnemyPause = false;
                                                                    this.minimapEnemyClearSince = 0L;
                                                                }
                                                            } else {
                                                                this.minimapReturnEnemyPause = false;
                                                                this.minimapEnemyClearSince = 0L;
                                                            }
                                                        }
                                                        str21 = str5;
                                                        String string4 = this.prefs.getString(str13, str21);
                                                        boolean zEquals = string4.equals("RETURNING TOWARD MINIMAP TARGET");
                                                        if (this.routeStallRecovery && z21 && this.minimapReturning && zEquals) {
                                                            if (!string4.equals(this.trackedReturnStatus)) {
                                                                this.trackedReturnStatus = string4;
                                                                this.returnStatusUnchangedSince = jCurrentTimeMillis;
                                                            } else if (this.returnStatusUnchangedSince > 0 && jCurrentTimeMillis - this.returnStatusUnchangedSince >= 3000 && !this.targetRecoveryMoves.isEmpty()) {
                                                                this.routeStallRecovery = true;
                                                                this.lostTargetReturning = true;
                                                                this.targetRecoveryExhausted = false;
                                                                this.returnMoveIndex = this.targetRecoveryMoves.size() - 1;
                                                                this.randomMovePending = false;
                                                                this.minimapMovePending = false;
                                                                this.pendingTargetRecoveryStep = false;
                                                                this.nextRandomMoveAt = jCurrentTimeMillis;
                                                                this.prefs.edit().putBoolean(str20, false).apply();
                                                            }
                                                        } else if (!this.routeStallRecovery) {
                                                            this.trackedReturnStatus = str21;
                                                            this.returnStatusUnchangedSince = 0L;
                                                        }
                                                        if (this.lostTargetReturning && !this.routeStallRecovery && z13) {
                                                            this.lostTargetReturning = false;
                                                            this.returnMoveIndex = -1;
                                                            this.randomMovePending = false;
                                                            this.minimapMovePending = false;
                                                            this.pendingTargetRecoveryStep = false;
                                                            this.targetRecoveryMoves.clear();
                                                            this.minimapReturning = fHypot <= f7;
                                                            this.minimapArrivalConfirmations = 0;
                                                            this.randomStallCount = 0;
                                                            this.prefs.edit().putBoolean(str20, false).putString(str13, !this.minimapReturning ? "TARGET DETECTED · RESUMING RETURN" : "TARGET DETECTED · RESUMING RANDOM MOVE").apply();
                                                        }
                                                        if ((this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) && !this.lostTargetReturning && !this.targetRecoveryExhausted) {
                                                            if (this.targetRecoveryMoves.isEmpty()) {
                                                                this.lostTargetReturning = true;
                                                                this.randomReturning = false;
                                                                this.minimapReturning = false;
                                                                this.minimapTargetReached = false;
                                                                this.minimapArrivalConfirmations = 0;
                                                                this.randomMovePending = false;
                                                                this.minimapMovePending = false;
                                                                this.pendingTargetRecoveryStep = false;
                                                                this.returnMoveIndex = this.targetRecoveryMoves.size() - 1;
                                                                this.nextRandomMoveAt = jCurrentTimeMillis;
                                                                this.prefs.edit().putBoolean(str20, false).putString(str13, "TARGET LOST · RETRACING RECORDED ROUTE").apply();
                                                            } else {
                                                                this.targetRecoveryExhausted = true;
                                                                this.prefs.edit().putString(str13, "TARGET LOST · NO RECORDED ROUTE TO RETRACE").apply();
                                                            }
                                                        }
                                                        if (!z3 || z41 || points.isEmpty() || !this.waypointWaiting) {
                                                            str22 = str21;
                                                            z26 = z54;
                                                            f11 = fMax;
                                                            f12 = fClamp2;
                                                            str23 = str11;
                                                            f13 = fMax4;
                                                            str24 = str58;
                                                            str25 = str9;
                                                            f14 = fMax3;
                                                            f15 = f60;
                                                            f16 = f8;
                                                            f17 = 100.0f;
                                                        } else if (jCurrentTimeMillis >= this.waypointPauseUntil) {
                                                            this.waypointWaiting = false;
                                                            f16 = f8;
                                                            f17 = 100.0f;
                                                            z26 = z54;
                                                            str23 = str11;
                                                            f13 = fMax4;
                                                            f11 = fMax;
                                                            f15 = f60;
                                                            str22 = str21;
                                                            f14 = fMax3;
                                                            f12 = fClamp2;
                                                            str24 = str58;
                                                            str25 = str9;
                                                            if (advanceWaypoint(points, this.prefs.getBoolean("loop", true), false, jCurrentTimeMillis)) {
                                                                this.waypointTapCount = 0;
                                                                this.waypointTapIndex = this.routeIndex;
                                                                jCurrentTimeMillis = jCurrentTimeMillis;
                                                            } else {
                                                                this.handler.postDelayed(this.tick, 180L);
                                                                return;
                                                            }
                                                        } else {
                                                            str22 = str21;
                                                            z26 = z54;
                                                            f12 = fClamp2;
                                                            str23 = str11;
                                                            f13 = fMax4;
                                                            str24 = str58;
                                                            str25 = str9;
                                                            f14 = fMax3;
                                                            f16 = f8;
                                                            f17 = 100.0f;
                                                            f11 = fMax;
                                                            f15 = f60;
                                                            this.prefs.edit().putInt("currentWaypoint", this.routeIndex).putString(str13, "WAIT AT WAYPOINT " + (this.routeIndex + 1) + " · " + Math.max(1L, ((this.waypointPauseUntil - jCurrentTimeMillis) + 999) / 1000) + "s").apply();
                                                        }
                                                        boolean z60 = this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt;
                                                        if (z41 || !this.randomMovePending) {
                                                            z27 = z58;
                                                        } else {
                                                            long j10 = jCurrentTimeMillis - this.randomMoveIssuedAt;
                                                            if (this.minimapMovePending) {
                                                                z35 = z58;
                                                                j7 = this.minimapMoveFeedbackDelay;
                                                            } else {
                                                                z35 = z58;
                                                                j7 = 900;
                                                            }
                                                            if (j10 >= j7) {
                                                                if (this.minimapReturning && this.minimapMovePending && !z60) {
                                                                    z27 = z35;
                                                                    f18 = f15;
                                                                    z28 = z57;
                                                                    str26 = str25;
                                                                    f19 = f13;
                                                                    z29 = z21;
                                                                    f20 = 0.0f;
                                                                } else {
                                                                    boolean z61 = !this.minimapReturning && z21 && this.randomMoveStartNavigateValid && z10;
                                                                    if (this.minimapReturning) {
                                                                        z36 = z57;
                                                                    } else {
                                                                        z36 = this.randomMoveStartNavigateValid ? z61 : z && jCurrentTimeMillis - this.prefs.getLong("playerAt", 0L) < 1500;
                                                                    }
                                                                    boolean z62 = this.minimapReturning ? z24 : z61 || z16;
                                                                    if (z36) {
                                                                        float f72 = (this.minimapReturning ? f58 : this.prefs.getFloat(str25, 0.5f)) - this.randomMoveStartX;
                                                                        if (this.minimapReturning) {
                                                                            f50 = f72;
                                                                            z29 = z21;
                                                                            f51 = f12;
                                                                            str53 = str24;
                                                                        } else {
                                                                            f50 = f72;
                                                                            z29 = z21;
                                                                            str53 = str24;
                                                                            f51 = this.prefs.getFloat(str53, 0.5f);
                                                                        }
                                                                        float fMax10 = f51 - this.randomMoveStartY;
                                                                        if (this.minimapReturning) {
                                                                            str24 = str53;
                                                                            fMax2 = (-(f16 - this.minimapMoveStartTargetX)) / Math.max(1.0f, f14);
                                                                            fMax10 = (-(f57 - this.minimapMoveStartTargetY)) / Math.max(1.0f, f13);
                                                                            f20 = 0.0f;
                                                                        } else {
                                                                            str24 = str53;
                                                                            float f73 = f14;
                                                                            if (z61) {
                                                                                float fClamp9 = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / f73, 0.0f, 1.0f);
                                                                                f14 = f73;
                                                                                float fClamp10 = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - fMiniPct2) / f13, 0.0f, 1.0f);
                                                                                float f74 = -(fClamp9 - this.randomMoveStartNavigateX);
                                                                                f20 = 0.0f;
                                                                                fMax10 = -(fClamp10 - this.randomMoveStartNavigateY);
                                                                                fMax2 = f74;
                                                                            } else {
                                                                                f14 = f73;
                                                                                f20 = 0.0f;
                                                                                fMax2 = f50;
                                                                            }
                                                                        }
                                                                        z27 = z35;
                                                                        str26 = str25;
                                                                        f19 = f13;
                                                                        float fHypot5 = (float) Math.hypot(fMax2, fMax10);
                                                                        if (!this.minimapReturning) {
                                                                            learnEdgeFromMove(fMax2, fMax10, fHypot5 >= 0.006f);
                                                                        }
                                                                        if (fHypot5 >= 0.006f) {
                                                                            this.pendingTargetRecoveryStep = false;
                                                                            if (!this.routeStallRecovery || !this.minimapMovePending) {
                                                                                str54 = str22;
                                                                            } else {
                                                                                this.routeStallRecovery = false;
                                                                                this.lostTargetReturning = false;
                                                                                this.returnMoveIndex = -1;
                                                                                this.randomMovePending = false;
                                                                                this.minimapMovePending = false;
                                                                                str54 = str22;
                                                                                this.trackedReturnStatus = str54;
                                                                                this.returnStatusUnchangedSince = 0L;
                                                                                this.prefs.edit().putString(str13, "ROUTE RECOVERY · RESUMING MINIMAP RETURN").apply();
                                                                            }
                                                                            if (!this.minimapMovePending || !this.minimapReturning) {
                                                                                this.randomStallCount = 0;
                                                                                if (this.minimapReturning) {
                                                                                    this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                                }
                                                                            } else if (fHypot >= this.minimapMoveStartTargetDistance - Math.max(3.0f, f65)) {
                                                                                this.randomStallCount = Math.min(7, this.randomStallCount + 1);
                                                                                if (Float.isNaN(this.minimapRecoveryBaseTargetDistance)) {
                                                                                    this.minimapRecoveryBaseTargetDistance = this.minimapMoveStartTargetDistance;
                                                                                }
                                                                            } else {
                                                                                this.randomStallCount = 0;
                                                                                this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                            }
                                                                            if (this.minimapMovePending) {
                                                                                if (z62) {
                                                                                    float f75 = fMax10 * f62;
                                                                                    float f76 = this.lastJoystickMoveX * this.joystickAxisX;
                                                                                    float f77 = this.lastJoystickMoveY * this.joystickAxisY;
                                                                                    f18 = f15;
                                                                                    z28 = z57;
                                                                                    double d = fMax2 * f15;
                                                                                    double d2 = f75;
                                                                                    if (Math.hypot(d, d2) > 4.0d) {
                                                                                        str22 = str54;
                                                                                        double d3 = f76;
                                                                                        double d4 = f77;
                                                                                        if (Math.hypot(d3, d4) > 4.0d) {
                                                                                            float fAtan2 = (float) Math.atan2(d4, d3);
                                                                                            float fAtan22 = (float) Math.atan2(d2, d);
                                                                                            while (true) {
                                                                                                fAtan2 -= fAtan22;
                                                                                                if (fAtan2 <= 3.1415927f) {
                                                                                                    break;
                                                                                                } else {
                                                                                                    fAtan22 = 6.2831855f;
                                                                                                }
                                                                                            }
                                                                                            while (fAtan2 < -3.1415927f) {
                                                                                                fAtan2 += 6.2831855f;
                                                                                            }
                                                                                            float f78 = this.minimapSteeringRotation;
                                                                                            while (true) {
                                                                                                fAtan2 -= f78;
                                                                                                if (fAtan2 <= 3.1415927f) {
                                                                                                    break;
                                                                                                } else {
                                                                                                    f78 = 6.2831855f;
                                                                                                }
                                                                                            }
                                                                                            while (fAtan2 < -3.1415927f) {
                                                                                                fAtan2 += 6.2831855f;
                                                                                            }
                                                                                            this.minimapSteeringRotation += fAtan2 * 0.85f;
                                                                                            while (this.minimapSteeringRotation > 3.1415927f) {
                                                                                                this.minimapSteeringRotation -= 6.2831855f;
                                                                                            }
                                                                                            while (this.minimapSteeringRotation < -3.1415927f) {
                                                                                                this.minimapSteeringRotation += 6.2831855f;
                                                                                            }
                                                                                            this.prefs.edit().putFloat("minimapSteeringRotation_rot" + displayRotation(), this.minimapSteeringRotation).apply();
                                                                                        }
                                                                                    } else {
                                                                                        str22 = str54;
                                                                                    }
                                                                                } else {
                                                                                    f18 = f15;
                                                                                    z28 = z57;
                                                                                    str22 = str54;
                                                                                }
                                                                                this.minimapMovePending = false;
                                                                            } else {
                                                                                f18 = f15;
                                                                                z28 = z57;
                                                                                str22 = str54;
                                                                                if (Math.abs(this.lastJoystickMoveX) > 0.3f && Math.abs(fMax2) > 0.003f) {
                                                                                    if (this.lastJoystickMoveX * fMax2 * this.joystickAxisX < f20) {
                                                                                        this.wrongXDirectionCount++;
                                                                                        i29 = 0;
                                                                                    } else {
                                                                                        i29 = 0;
                                                                                        this.wrongXDirectionCount = 0;
                                                                                    }
                                                                                    if (this.wrongXDirectionCount >= 2) {
                                                                                        this.joystickAxisX = -this.joystickAxisX;
                                                                                        this.wrongXDirectionCount = i29;
                                                                                    }
                                                                                }
                                                                                if (Math.abs(this.lastJoystickMoveY) > 0.3f && Math.abs(fMax10) > 0.003f) {
                                                                                    if (this.lastJoystickMoveY * fMax10 * this.joystickAxisY < f20) {
                                                                                        this.wrongYDirectionCount++;
                                                                                        i28 = 0;
                                                                                    } else {
                                                                                        i28 = 0;
                                                                                        this.wrongYDirectionCount = 0;
                                                                                    }
                                                                                    if (this.wrongYDirectionCount >= 2) {
                                                                                        this.joystickAxisY = -this.joystickAxisY;
                                                                                        this.wrongYDirectionCount = i28;
                                                                                    }
                                                                                }
                                                                            }
                                                                        } else {
                                                                            discardPendingTargetRecoveryMove();
                                                                            this.randomStallCount = Math.min(7, this.randomStallCount + 1);
                                                                            if (this.minimapReturning && Float.isNaN(this.minimapRecoveryBaseTargetDistance)) {
                                                                                this.minimapRecoveryBaseTargetDistance = this.minimapMoveStartTargetDistance;
                                                                            }
                                                                            if (this.minimapMovePending) {
                                                                                if (!this.minimapReturning) {
                                                                                    float f79 = this.minimapSteeringRotation + 0.72f;
                                                                                    while (true) {
                                                                                        this.minimapSteeringRotation = f79;
                                                                                        if (this.minimapSteeringRotation <= 3.1415927f) {
                                                                                            break;
                                                                                        } else {
                                                                                            f79 = this.minimapSteeringRotation - 6.2831855f;
                                                                                        }
                                                                                    }
                                                                                }
                                                                                this.minimapMovePending = false;
                                                                            }
                                                                            f18 = f15;
                                                                            z28 = z57;
                                                                        }
                                                                    } else {
                                                                        z27 = z35;
                                                                        f18 = f15;
                                                                        z28 = z57;
                                                                        str26 = str25;
                                                                        f19 = f13;
                                                                        z29 = z21;
                                                                        f20 = 0.0f;
                                                                    }
                                                                    if (!z36) {
                                                                        discardPendingTargetRecoveryMove();
                                                                    }
                                                                    this.randomMovePending = false;
                                                                    this.randomMoveStartNavigateValid = false;
                                                                    if (this.randomStallCount >= 2) {
                                                                        if (this.randomReturning) {
                                                                            this.randomReturning = false;
                                                                            this.randomMoves.clear();
                                                                            resetRandomTrailAtPlayer();
                                                                            this.randomReturnAt = ((long) (Math.max(1.0f, parse(this.prefs.getString("randomDuration", "300"), 300.0f)) * 1000.0f)) + jCurrentTimeMillis;
                                                                            this.returnMoveIndex = -1;
                                                                            this.randomStallCount = 0;
                                                                        } else {
                                                                            this.randomStallCount = Math.min(this.randomStallCount, 6);
                                                                            this.randomDirectionBagIndex = 8;
                                                                        }
                                                                        this.prefs.edit().putString(str13, "RANDOM MOVE · RECOVERING FROM BLOCK · TRY " + this.randomStallCount).apply();
                                                                    }
                                                                }
                                                                if (z41 && !z3) {
                                                                    long jMax2 = (long) (Math.max(1.0f, parse(this.prefs.getString("randomDuration", "300"), 300.0f)) * 1000.0f);
                                                                    long jMax3 = (long) (Math.max(f20, parse(this.prefs.getString("randomDelay", "2"), 2.0f)) * 1000.0f);
                                                                    if (this.randomReturnAt == 0) {
                                                                        this.randomReturnAt = jCurrentTimeMillis + jMax2;
                                                                    }
                                                                    if (z7) {
                                                                        this.randomReturning = false;
                                                                        this.randomReturnAt = jCurrentTimeMillis + jMax2;
                                                                    } else if (!this.randomReturning && jCurrentTimeMillis >= this.randomReturnAt) {
                                                                        this.randomReturning = true;
                                                                        this.returnMoveIndex = this.randomMoves.size() - 1;
                                                                        this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, jCurrentTimeMillis);
                                                                    }
                                                                    float fPct3 = (pct("stickX", "28") * f59) / f17;
                                                                    float fPct4 = (pct("stickY", "84") * f61) / f17;
                                                                    if (this.lostTargetReturning) {
                                                                        if (z13 && !this.routeStallRecovery) {
                                                                            j = jCurrentTimeMillis;
                                                                            str27 = str13;
                                                                            str28 = str26;
                                                                            i5 = i32;
                                                                            str29 = str23;
                                                                            str30 = str24;
                                                                            i6 = -1;
                                                                        } else if (this.returnMoveIndex < 0) {
                                                                            this.lostTargetReturning = false;
                                                                            this.targetRecoveryExhausted = !this.routeStallRecovery;
                                                                            this.targetRecoveryMoves.clear();
                                                                            if (this.routeStallRecovery) {
                                                                                this.routeStallRecovery = false;
                                                                                this.trackedReturnStatus = str22;
                                                                                this.returnStatusUnchangedSince = 0L;
                                                                                this.prefs.edit().putString(str13, "ROUTE RECOVERY COMPLETE · RESUMING MINIMAP RETURN").apply();
                                                                                j = jCurrentTimeMillis;
                                                                                str27 = str13;
                                                                                str28 = str26;
                                                                                i5 = i32;
                                                                                str29 = str23;
                                                                                str30 = str24;
                                                                                i6 = -1;
                                                                            } else {
                                                                                this.prefs.edit().putString(str13, "ROUTE RETRACED · TARGET STILL MISSING · MOVEMENT PAUSED").apply();
                                                                                j = jCurrentTimeMillis;
                                                                                str27 = str13;
                                                                                str28 = str26;
                                                                                i5 = i32;
                                                                                str29 = str23;
                                                                                str30 = str24;
                                                                                i6 = -1;
                                                                            }
                                                                        } else if (jCurrentTimeMillis < this.nextRandomMoveAt) {
                                                                            String str59 = str13;
                                                                            str29 = str23;
                                                                            long j11 = jCurrentTimeMillis;
                                                                            String str60 = str26;
                                                                            String str61 = str24;
                                                                            if (!this.routeStallRecovery) {
                                                                                this.prefs.edit().putString(str59, "TARGET LOST · WAITING BEFORE ROUTE STEP").apply();
                                                                            }
                                                                            str30 = str61;
                                                                            str27 = str59;
                                                                            j = j11;
                                                                            i34 = i34;
                                                                            i5 = i32;
                                                                            i6 = -1;
                                                                            str28 = str60;
                                                                        } else {
                                                                            ArrayList<RandomStep> arrayList = this.targetRecoveryMoves;
                                                                            int i35 = this.returnMoveIndex;
                                                                            this.returnMoveIndex = i35 - 1;
                                                                            RandomStep randomStep2 = arrayList.get(i35);
                                                                            String str62 = str13;
                                                                            long j12 = jCurrentTimeMillis;
                                                                            float f80 = f16;
                                                                            str29 = str23;
                                                                            addJoystickMove(builder4, fPct3, fPct4, -randomStep2.dx, -randomStep2.dy, randomStep2.joystickRadius, randomStep2.duration, i32, i34);
                                                                            this.randomMovePending = true;
                                                                            this.minimapMovePending = this.routeStallRecovery;
                                                                            this.randomMoveIssuedAt = j12;
                                                                            if (this.minimapReturning) {
                                                                                str50 = str26;
                                                                                f48 = f58;
                                                                            } else {
                                                                                str50 = str26;
                                                                                f48 = this.prefs.getFloat(str50, 0.5f);
                                                                            }
                                                                            this.randomMoveStartX = f48;
                                                                            if (this.minimapReturning) {
                                                                                f49 = f12;
                                                                                str51 = str24;
                                                                            } else {
                                                                                str51 = str24;
                                                                                f49 = this.prefs.getFloat(str51, 0.5f);
                                                                            }
                                                                            this.randomMoveStartY = f49;
                                                                            if (this.routeStallRecovery) {
                                                                                this.minimapMoveStartTargetDistance = fHypot;
                                                                                this.minimapMoveStartTargetX = f80;
                                                                                this.minimapMoveStartTargetY = f57;
                                                                                this.minimapMoveStartScanAt = this.prefs.getLong("returnReferenceScanAt", 0L);
                                                                                this.lastMinimapMoveScanAt = this.minimapMoveStartScanAt;
                                                                                randomStep = randomStep2;
                                                                                this.minimapMoveFeedbackDelay = randomStep.duration;
                                                                            } else {
                                                                                randomStep = randomStep2;
                                                                            }
                                                                            this.nextRandomMoveAt = randomStep.duration + j12 + 300;
                                                                            if (this.routeStallRecovery) {
                                                                                str52 = str62;
                                                                            } else {
                                                                                str52 = str62;
                                                                                this.prefs.edit().putString(str52, "TARGET LOST · RETRACING ROUTE · " + (this.returnMoveIndex + 1) + " MOVES LEFT").apply();
                                                                            }
                                                                            str30 = str51;
                                                                            str27 = str52;
                                                                            j = j12;
                                                                            i34 = i34;
                                                                            i5 = i32;
                                                                            z32 = true;
                                                                            i6 = -1;
                                                                            str28 = str50;
                                                                            z48 = z32;
                                                                        }
                                                                        z32 = z48;
                                                                        z48 = z32;
                                                                    } else {
                                                                        String str63 = str13;
                                                                        str29 = str23;
                                                                        float f81 = f16;
                                                                        String str64 = str22;
                                                                        long j13 = jCurrentTimeMillis;
                                                                        String str65 = str26;
                                                                        String str66 = str24;
                                                                        if (z27 && !z3 && !this.minimapReturning) {
                                                                            str30 = str66;
                                                                            j = j13;
                                                                            str27 = str63;
                                                                            i34 = i34;
                                                                            i5 = i32;
                                                                            i6 = -1;
                                                                            str28 = str65;
                                                                        } else {
                                                                            if (this.combatRandomMovePending || this.repeatedMoveRecoveryPending) {
                                                                                if (z5 && z41 && z29) {
                                                                                    f21 = f81;
                                                                                    f22 = f57;
                                                                                    if (this.prefs.getBoolean("learnMap", true) && !this.minimapReturning) {
                                                                                        if (!z11 || !z24) {
                                                                                            String str67 = str66;
                                                                                            String str68 = str65;
                                                                                            i34 = i34;
                                                                                            this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, j13 + 250);
                                                                                            this.prefs.edit().putString(str63, "WAITING FOR MINIMAP TARGET · COMBAT MOVE PAUSED").apply();
                                                                                            j = j13;
                                                                                            str27 = str63;
                                                                                            i5 = i32;
                                                                                            str30 = str67;
                                                                                            str28 = str68;
                                                                                            i6 = -1;
                                                                                        } else if (fHypot >= fMax7) {
                                                                                            this.minimapReturning = true;
                                                                                            this.minimapArrivalConfirmations = 0;
                                                                                            this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                                            this.prefs.edit().putBoolean(str20, false).putString(str63, "COMBAT MOVE AT RADIUS · RETURNING TO TARGET").apply();
                                                                                            str30 = str66;
                                                                                            j = j13;
                                                                                            str27 = str63;
                                                                                            i34 = i34;
                                                                                            i5 = i32;
                                                                                            i6 = -1;
                                                                                            str28 = str65;
                                                                                        } else if (j13 < this.nextRandomMoveAt) {
                                                                                            i34 = i34;
                                                                                            j = j13;
                                                                                            str27 = str63;
                                                                                            i5 = i32;
                                                                                            str30 = str66;
                                                                                            str28 = str65;
                                                                                            i6 = -1;
                                                                                        } else {
                                                                                            float f82 = this.prefs.getFloat(str65, 0.5f);
                                                                                            float f83 = this.prefs.getFloat(str66, 0.5f);
                                                                                            float fMax11 = Math.max(dp(8.0f), Math.min((pct("randomRadius", "8") * Math.min(i32, i34)) / f17, (Math.min(i32, i34) * f66) / Math.max(1.0f, fMax5)));
                                                                                            float[] fArrChooseRadiusSafeRandomMove = chooseRadiusSafeRandomMove((fClamp3 - f58) * f18, (fClamp4 - f12) * f62, fMax7, (fMax11 * fMax5) / Math.max(1.0f, Math.min(i32, i34)), f82, f83);
                                                                                            if (fArrChooseRadiusSafeRandomMove == null) {
                                                                                                this.nextRandomMoveAt = j13 + 350;
                                                                                                this.prefs.edit().putString(str63, "WAITING FOR SAFE IN-RADIUS COMBAT MOVE").apply();
                                                                                                i10 = i32;
                                                                                                i34 = i34;
                                                                                                z32 = z48;
                                                                                            } else {
                                                                                                float f84 = fArrChooseRadiusSafeRandomMove[0];
                                                                                                float f85 = fArrChooseRadiusSafeRandomMove[1];
                                                                                                float f86 = fArrChooseRadiusSafeRandomMove[2];
                                                                                                int i36 = (int) fArrChooseRadiusSafeRandomMove[3];
                                                                                                float f87 = fMax11 * f86;
                                                                                                long jMax4 = Math.max(160, Math.round(f86 * 520.0f));
                                                                                                boolean z63 = this.combatRandomMovePending;
                                                                                                this.combatRandomMovePending = false;
                                                                                                this.repeatedMoveRecoveryPending = false;
                                                                                                i34 = i34;
                                                                                                i10 = i32;
                                                                                                addJoystickMove(builder4, fPct3, fPct4, f84, f85, f87, jMax4, i32, i34);
                                                                                                this.randomMovePending = true;
                                                                                                this.minimapMovePending = false;
                                                                                                this.randomMoveIssuedAt = j13;
                                                                                                this.randomMoveStartX = f82;
                                                                                                this.randomMoveStartY = f83;
                                                                                                this.pendingRandomDirection = headingIndex(this.joystickAxisX * f84, this.joystickAxisY * f85);
                                                                                                this.nextRandomMoveAt = j13 + jMax4 + 350;
                                                                                                this.lastCombatNudgeAt = j13;
                                                                                                str63 = str63;
                                                                                                this.prefs.edit().putString(str63, (z63 ? "COMBAT · RANDOM MOVE AFTER 3 SKILL ROUNDS · " : "COMBAT · RANDOM MOVE AFTER 3 REPEATED MOVES · ") + randomDirectionName(i36)).apply();
                                                                                                z32 = true;
                                                                                            }
                                                                                            j = j13;
                                                                                            str27 = str63;
                                                                                            i5 = i10;
                                                                                            str30 = str66;
                                                                                            str28 = str65;
                                                                                            i6 = -1;
                                                                                            z48 = z32;
                                                                                        }
                                                                                    }
                                                                                } else {
                                                                                    f21 = f81;
                                                                                    f22 = f57;
                                                                                }
                                                                                str31 = str66;
                                                                                str32 = str65;
                                                                                str33 = str64;
                                                                                i34 = i34;
                                                                                i9 = i32;
                                                                                f23 = fMax5;
                                                                                f24 = f58;
                                                                            } else {
                                                                                f21 = f81;
                                                                                f22 = f57;
                                                                                str31 = str66;
                                                                                str32 = str65;
                                                                                str33 = str64;
                                                                                i34 = i34;
                                                                                i9 = i32;
                                                                                f23 = fMax5;
                                                                                f24 = f58;
                                                                            }
                                                                            if (!z29 || !this.minimapReturning || !this.minimapReturnEnemyPause) {
                                                                                if (!z29 || !this.minimapReturning || z28) {
                                                                                    if (z26 && !this.minimapReturning && z28) {
                                                                                        f25 = f24;
                                                                                        if (j13 >= this.nextRandomMoveAt) {
                                                                                            float fClamp11 = f9 * clamp(parse(this.prefs.getString("minimapStickMoveX", "0.80"), 0.8f), 0.0f, 10.0f);
                                                                                            float fClamp12 = f71 * clamp(parse(this.prefs.getString("minimapStickMoveY", "0.80"), 0.8f), 0.0f, 10.0f);
                                                                                            float fCos = (float) Math.cos(this.minimapSteeringRotation);
                                                                                            float fSin = (float) Math.sin(this.minimapSteeringRotation);
                                                                                            float f88 = ((fClamp11 * fCos) - (fClamp12 * fSin)) / this.joystickAxisX;
                                                                                            float f89 = ((fClamp11 * fSin) + (fClamp12 * fCos)) / this.joystickAxisY;
                                                                                            float fHypot6 = (float) Math.hypot(this.joystickAxisX * f88, this.joystickAxisY * f89);
                                                                                            int i37 = i34;
                                                                                            float fMin = Math.min(Math.max(dp(12.0f), (pct("radius", "8") * Math.min(i9, i37)) / f17), fHypot6);
                                                                                            if (fHypot6 > 0.0f) {
                                                                                                float f90 = fMin / fHypot6;
                                                                                                long jRound2 = Math.round(clamp((1.4f * fMin) + 120.0f, 140.0f, 650.0f));
                                                                                                i27 = i9;
                                                                                                addJoystickOffset(builder4, fPct3, fPct4, f88 * f90, f89 * f90, Math.max(dp(14.0f), fMin), jRound2, i27, i37);
                                                                                                this.randomMovePending = true;
                                                                                                this.minimapMovePending = false;
                                                                                                this.randomMoveIssuedAt = j13;
                                                                                                str49 = str32;
                                                                                                this.randomMoveStartX = this.prefs.getFloat(str49, 0.5f);
                                                                                                str30 = str31;
                                                                                                this.randomMoveStartY = this.prefs.getFloat(str30, 0.5f);
                                                                                                this.nextRandomMoveAt = j13 + jRound2 + Math.max(0L, (long) (parse(this.prefs.getString("randomDelay", "2"), 2.0f) * 1000.0f));
                                                                                                this.prefs.edit().putString(str63, "MINING · MOVING TO ORE").apply();
                                                                                                z32 = true;
                                                                                            } else {
                                                                                                i27 = i9;
                                                                                                str30 = str31;
                                                                                                str49 = str32;
                                                                                                z32 = z48;
                                                                                            }
                                                                                            i34 = i37;
                                                                                            j = j13;
                                                                                            str27 = str63;
                                                                                            i5 = i27;
                                                                                            i6 = -1;
                                                                                            str28 = str49;
                                                                                        }
                                                                                        z48 = z32;
                                                                                    } else {
                                                                                        f25 = f24;
                                                                                    }
                                                                                    int i38 = i9;
                                                                                    float f91 = f23;
                                                                                    int i39 = i34;
                                                                                    String str69 = str31;
                                                                                    if (z29 && this.minimapReturning && z28) {
                                                                                        long j14 = this.prefs.getLong("returnReferenceScanAt", 0L);
                                                                                        if (fHypot <= fMax8) {
                                                                                            if (j14 > this.lastMinimapArrivalScanAt && j13 - j14 < 700) {
                                                                                                this.lastMinimapArrivalScanAt = j14;
                                                                                                this.minimapArrivalConfirmations++;
                                                                                            }
                                                                                            if (this.minimapArrivalConfirmations >= 2) {
                                                                                                this.minimapReturning = false;
                                                                                                this.minimapTargetReached = true;
                                                                                                this.minimapArrivalConfirmations = 0;
                                                                                                this.lastMinimapArrivalScanAt = 0L;
                                                                                                this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                                                this.randomReturning = false;
                                                                                                this.randomMoves.clear();
                                                                                                this.targetRecoveryMoves.clear();
                                                                                                this.targetRecoveryExhausted = false;
                                                                                                this.waypointProgressAt = 0L;
                                                                                                this.bestWaypointDistance = Float.MAX_VALUE;
                                                                                                resetRandomTrailAtPlayer(f25, f12);
                                                                                                this.randomReturnAt = j13 + jMax2;
                                                                                                this.nextRandomMoveAt = j13;
                                                                                                if (z41 && z29) {
                                                                                                    this.randomExploreDirection = nextRandomExploreDirection();
                                                                                                    this.randomExploreUntil = 7000 + j13;
                                                                                                    this.randomExploreWaitingAtBoundary = false;
                                                                                                }
                                                                                                this.prefs.edit().putString("waypoints", str33).putString("waypointTrail", str33).putInt("currentWaypoint", -1).putBoolean("waypointStartValid", false).putBoolean("waypointStartPending", false).putBoolean(str20, true).putString(str63, "TARGET REACHED · ROUTE CLEARED · RANDOM MOVE RESUMED").apply();
                                                                                                j5 = j13;
                                                                                                i24 = i39;
                                                                                                i25 = i38;
                                                                                                str45 = str69;
                                                                                                str46 = str32;
                                                                                            } else {
                                                                                                this.prefs.edit().putString(str63, "CONFIRMING MINIMAP TARGET · " + this.minimapArrivalConfirmations + "/2").apply();
                                                                                                j5 = j13;
                                                                                                i24 = i39;
                                                                                                i25 = i38;
                                                                                                str45 = str69;
                                                                                                str46 = str32;
                                                                                            }
                                                                                        } else {
                                                                                            float f92 = f12;
                                                                                            float f93 = f25;
                                                                                            this.minimapArrivalConfirmations = 0;
                                                                                            if (j13 < this.nextRandomMoveAt || j14 <= this.lastMinimapMoveScanAt) {
                                                                                                j5 = j13;
                                                                                                i24 = i39;
                                                                                                i25 = i38;
                                                                                                str45 = str69;
                                                                                                str46 = str32;
                                                                                                this.prefs.edit().putString(str63, "RETURNING TO MINIMAP TARGET · TRACKING NEXT CORRECTION").apply();
                                                                                            } else {
                                                                                                float f94 = (fClamp3 - f93) * f18;
                                                                                                float f95 = (fClamp4 - f92) * f62;
                                                                                                float fMax12 = (f63 + ((f94 * f59) / Math.max(1.0f, f18))) - f63;
                                                                                                float fMax13 = (f64 + ((f95 * f61) / Math.max(1.0f, f62))) - f64;
                                                                                                float fClamp13 = clamp(parse(this.prefs.getString("minimapStickMoveX", "0.80"), 0.8f), 0.0f, 10.0f) * fMax12;
                                                                                                float fClamp14 = clamp(parse(this.prefs.getString("minimapStickMoveY", "0.80"), 0.8f), 0.0f, 10.0f) * fMax13;
                                                                                                float fCos2 = (float) Math.cos(this.minimapSteeringRotation);
                                                                                                float fSin2 = (float) Math.sin(this.minimapSteeringRotation);
                                                                                                float f96 = ((fClamp13 * fCos2) - (fClamp14 * fSin2)) / this.joystickAxisX;
                                                                                                float f97 = ((fClamp13 * fSin2) + (fClamp14 * fCos2)) / this.joystickAxisY;
                                                                                                i25 = i38;
                                                                                                float fMax14 = (Math.max(1.0f, pct("radius", "8")) * Math.min(i25, i39)) / f17;
                                                                                                float fHypot7 = (float) Math.hypot(fMax12, fMax13);
                                                                                                float fHypot8 = (float) Math.hypot(this.joystickAxisX * f96, this.joystickAxisY * f97);
                                                                                                boolean z64 = this.randomStallCount >= 2 && !Float.isNaN(this.minimapRecoveryBaseTargetDistance);
                                                                                                float fMax15 = Math.max(dp(8.0f), Math.min(0.45f * f7, 0.2f * f91));
                                                                                                if (z64) {
                                                                                                    f37 = fMax7;
                                                                                                    z34 = fHypot <= Math.min(f37, this.minimapRecoveryBaseTargetDistance + fMax15);
                                                                                                    float f98 = !this.movementRandom.nextBoolean() ? 1.0f : -1.0f;
                                                                                                    if (!z34) {
                                                                                                        float fMax16 = (fHypot8 * f91) / Math.max(1.0f, Math.min(i25, i39));
                                                                                                        String str70 = str32;
                                                                                                        float f99 = this.prefs.getFloat(str70, f93);
                                                                                                        float f100 = this.prefs.getFloat(str69, f92);
                                                                                                        j6 = j14;
                                                                                                        str47 = str69;
                                                                                                        f39 = f93;
                                                                                                        f41 = f22;
                                                                                                        f38 = fHypot;
                                                                                                        f42 = f92;
                                                                                                        i26 = i39;
                                                                                                        float f101 = f37;
                                                                                                        str48 = str70;
                                                                                                        f21 = f21;
                                                                                                        f40 = fMax14;
                                                                                                        float[] fArrChooseRadiusSafeRandomMove2 = chooseRadiusSafeRandomMove(f94, f95, f101, Math.max(1.0f, fMax16), f99, f100);
                                                                                                        if (fArrChooseRadiusSafeRandomMove2 == null) {
                                                                                                            float fMin2 = Math.min(fHypot8, Math.max(dp(8.0f), f40 * 0.15f));
                                                                                                            float fMax17 = fMin2 / Math.max(1.0f, fHypot8);
                                                                                                            f47 = f96 * fMax17;
                                                                                                            f44 = f97 * fMax17;
                                                                                                            fHypot8 = fMin2;
                                                                                                        } else {
                                                                                                            float fMin3 = Math.min(f40, fHypot8 * fArrChooseRadiusSafeRandomMove2[2]);
                                                                                                            f47 = fArrChooseRadiusSafeRandomMove2[0] * fMin3;
                                                                                                            f44 = fArrChooseRadiusSafeRandomMove2[1] * fMin3;
                                                                                                            double dAtan2 = ((float) Math.atan2(fArrChooseRadiusSafeRandomMove2[1] * this.joystickAxisY, fArrChooseRadiusSafeRandomMove2[0] * this.joystickAxisX)) - this.minimapSteeringRotation;
                                                                                                            f98 = (f94 * ((float) Math.sin(dAtan2))) - (f95 * ((float) Math.cos(dAtan2))) < 0.0f ? 1.0f : -1.0f;
                                                                                                            fHypot8 = fMin3;
                                                                                                        }
                                                                                                        this.prefs.edit().putString(str63, f98 > 0.0f ? "OBSTACLE RECOVERY · SIDE-STEP LEFT" : "OBSTACLE RECOVERY · SIDE-STEP RIGHT").apply();
                                                                                                        f43 = f47;
                                                                                                    } else {
                                                                                                        f38 = fHypot;
                                                                                                        f39 = f93;
                                                                                                        f40 = fMax14;
                                                                                                        j6 = j14;
                                                                                                        f41 = f22;
                                                                                                        str47 = str69;
                                                                                                        str48 = str32;
                                                                                                        f42 = f92;
                                                                                                        i26 = i39;
                                                                                                        if (z64) {
                                                                                                            this.randomStallCount = 1;
                                                                                                        }
                                                                                                        f43 = f96;
                                                                                                        f44 = f97;
                                                                                                    }
                                                                                                    if (fHypot7 >= Math.min(i25, i26) * 0.025f) {
                                                                                                        jRound = 220;
                                                                                                    } else {
                                                                                                        jRound = fHypot8 < f40 * 0.7f ? 300L : Math.round(clamp((((fHypot8 / f40) - 0.7f) * 160.0f) + 420.0f, 420.0f, 900.0f));
                                                                                                    }
                                                                                                    if (z34) {
                                                                                                        jRound = 520;
                                                                                                    }
                                                                                                    long j15 = jRound;
                                                                                                    float fMin4 = !z34 ? Math.min(f40 * 0.75f, fHypot8) : f40;
                                                                                                    i24 = i26;
                                                                                                    float f102 = f42;
                                                                                                    addJoystickOffset(builder4, fPct3, fPct4, f43, f44, fMin4, j15, i25, i24);
                                                                                                    this.randomMovePending = true;
                                                                                                    this.minimapMovePending = true;
                                                                                                    this.minimapMoveFeedbackDelay = j15;
                                                                                                    this.minimapMoveStartTargetDistance = f38;
                                                                                                    this.minimapMoveStartTargetX = f21;
                                                                                                    this.minimapMoveStartTargetY = f41;
                                                                                                    j5 = j13;
                                                                                                    this.randomMoveIssuedAt = j5;
                                                                                                    if (z15) {
                                                                                                        str46 = str48;
                                                                                                        f45 = f39;
                                                                                                    } else {
                                                                                                        str46 = str48;
                                                                                                        f45 = this.prefs.getFloat(str46, f39);
                                                                                                    }
                                                                                                    this.randomMoveStartX = f45;
                                                                                                    if (z15) {
                                                                                                        str45 = str47;
                                                                                                        f46 = f102;
                                                                                                    } else {
                                                                                                        str45 = str47;
                                                                                                        f46 = this.prefs.getFloat(str45, f102);
                                                                                                    }
                                                                                                    this.randomMoveStartY = f46;
                                                                                                    long j16 = j6;
                                                                                                    this.minimapMoveStartScanAt = j16;
                                                                                                    this.lastMinimapMoveScanAt = j16;
                                                                                                    this.nextRandomMoveAt = j5 + j15;
                                                                                                    if (z34) {
                                                                                                        str63 = str63;
                                                                                                        this.prefs.edit().putString(str63, "RETURNING TOWARD MINIMAP TARGET").apply();
                                                                                                    } else {
                                                                                                        str63 = str63;
                                                                                                    }
                                                                                                    z48 = true;
                                                                                                } else {
                                                                                                    f37 = fMax7;
                                                                                                }
                                                                                                if (!this.movementRandom.nextBoolean()) {
                                                                                                }
                                                                                                if (!z34) {
                                                                                                }
                                                                                                if (fHypot7 >= Math.min(i25, i26) * 0.025f) {
                                                                                                }
                                                                                                if (z34) {
                                                                                                }
                                                                                                long j152 = jRound;
                                                                                                if (!z34) {
                                                                                                }
                                                                                                i24 = i26;
                                                                                                float f1022 = f42;
                                                                                                addJoystickOffset(builder4, fPct3, fPct4, f43, f44, fMin4, j152, i25, i24);
                                                                                                this.randomMovePending = true;
                                                                                                this.minimapMovePending = true;
                                                                                                this.minimapMoveFeedbackDelay = j152;
                                                                                                this.minimapMoveStartTargetDistance = f38;
                                                                                                this.minimapMoveStartTargetX = f21;
                                                                                                this.minimapMoveStartTargetY = f41;
                                                                                                j5 = j13;
                                                                                                this.randomMoveIssuedAt = j5;
                                                                                                if (z15) {
                                                                                                }
                                                                                                this.randomMoveStartX = f45;
                                                                                                if (z15) {
                                                                                                }
                                                                                                this.randomMoveStartY = f46;
                                                                                                long j162 = j6;
                                                                                                this.minimapMoveStartScanAt = j162;
                                                                                                this.lastMinimapMoveScanAt = j162;
                                                                                                this.nextRandomMoveAt = j5 + j152;
                                                                                                if (z34) {
                                                                                                }
                                                                                                z48 = true;
                                                                                            }
                                                                                        }
                                                                                        str28 = str46;
                                                                                        i5 = i25;
                                                                                        i34 = i24;
                                                                                        str27 = str63;
                                                                                        z32 = z48;
                                                                                        i6 = -1;
                                                                                        j = j5;
                                                                                        str30 = str45;
                                                                                    } else {
                                                                                        long j17 = j13;
                                                                                        float f103 = f12;
                                                                                        float f104 = f25;
                                                                                        String str71 = str32;
                                                                                        if (!z5) {
                                                                                            if (!z41 || !this.prefs.getBoolean("learnMap", true) || !z16) {
                                                                                                str34 = str33;
                                                                                                f26 = f104;
                                                                                                f27 = f103;
                                                                                                i11 = i38;
                                                                                                str35 = "8";
                                                                                                i12 = i39;
                                                                                                str36 = str69;
                                                                                                str37 = str63;
                                                                                                str38 = str71;
                                                                                                j = j17;
                                                                                            } else if (!z29 || fHypot <= f7) {
                                                                                                float f105 = this.prefs.getFloat(str71, 0.5f);
                                                                                                float f106 = 0.22f * f91;
                                                                                                f27 = f103;
                                                                                                j = j17;
                                                                                                f26 = f104;
                                                                                                str34 = str33;
                                                                                                String str72 = str20;
                                                                                                if (!hasRevisitMonsterLocation(f105, this.prefs.getFloat(str69, 0.5f), fClamp3, fClamp4, f18, f62, z29 ? fMax7 : 0.0f, Math.max(dp(24.0f), f106)) || j < this.learningNextSpotAt) {
                                                                                                    i11 = i38;
                                                                                                    str36 = str69;
                                                                                                    str38 = str71;
                                                                                                    str37 = str63;
                                                                                                    i12 = i39;
                                                                                                    str35 = "8";
                                                                                                } else {
                                                                                                    float f107 = this.prefs.getFloat(str71, 0.5f);
                                                                                                    float f108 = this.prefs.getFloat(str69, 0.5f);
                                                                                                    float[] fArrNearestMonsterLocation = nearestMonsterLocation(f107, f108, fClamp3, fClamp4, f18, f62, z29 ? fMax7 : 0.0f, Math.max(dp(24.0f), f106));
                                                                                                    if (fArrNearestMonsterLocation == null) {
                                                                                                        this.learningNextSpotAt = j + 800;
                                                                                                        i22 = i38;
                                                                                                        str42 = str63;
                                                                                                        i34 = i39;
                                                                                                    } else {
                                                                                                        float f109 = (fArrNearestMonsterLocation[0] - f107) * f18;
                                                                                                        float f110 = (fArrNearestMonsterLocation[1] - f108) * f62;
                                                                                                        if (((float) Math.hypot(f109, f110)) <= Math.max(dp(6.0f), 0.04f * f91)) {
                                                                                                            this.learningNextSpotAt = j + 60000;
                                                                                                            this.prefs.edit().putFloat("learningIgnoredX", fArrNearestMonsterLocation[0]).putFloat("learningIgnoredY", fArrNearestMonsterLocation[1]).putLong("learningIgnoreUntil", this.learningNextSpotAt).putLong("learningNextSpotAt", this.learningNextSpotAt).apply();
                                                                                                            i22 = i38;
                                                                                                            str42 = str63;
                                                                                                            i34 = i39;
                                                                                                        } else if (j < this.nextRandomMoveAt) {
                                                                                                            i22 = i38;
                                                                                                            str42 = str63;
                                                                                                            i34 = i39;
                                                                                                        } else {
                                                                                                            float fCos3 = (float) Math.cos(this.minimapSteeringRotation);
                                                                                                            float fSin3 = (float) Math.sin(this.minimapSteeringRotation);
                                                                                                            float f111 = ((f109 * fCos3) - (f110 * fSin3)) / this.joystickAxisX;
                                                                                                            float f112 = ((f109 * fSin3) + (f110 * fCos3)) / this.joystickAxisY;
                                                                                                            float fHypot9 = (float) Math.hypot(this.joystickAxisX * f111, this.joystickAxisY * f112);
                                                                                                            float fMin5 = Math.min(Math.max(dp(12.0f), (pct("radius", "8") * Math.min(i38, i39)) / f17), fHypot9);
                                                                                                            float fMax18 = (((fMin5 * f91) / Math.max(1.0f, Math.min(i38, i39))) * 1.5f) + dp(5.0f);
                                                                                                            if (z29 && fHypot + fMax18 >= fMax7) {
                                                                                                                this.minimapReturning = true;
                                                                                                                this.minimapArrivalConfirmations = 0;
                                                                                                                this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                                                                this.randomMovePending = false;
                                                                                                                this.minimapMovePending = false;
                                                                                                                this.prefs.edit().putBoolean(str72, false).putString(str63, "LEARNED ROUTE AT RADIUS · RETURNING TO TARGET").apply();
                                                                                                                i34 = i39;
                                                                                                                i22 = i38;
                                                                                                                str42 = str63;
                                                                                                            } else if (fHypot9 > 0.0f) {
                                                                                                                float f113 = fMin5 / fHypot9;
                                                                                                                float f114 = f112 * f113;
                                                                                                                long jRound3 = Math.round(clamp((1.25f * fMin5) + 140.0f, 180.0f, 650.0f));
                                                                                                                i34 = i39;
                                                                                                                i22 = i38;
                                                                                                                addJoystickOffset(builder4, fPct3, fPct4, f111 * f113, f114, Math.max(dp(14.0f), fMin5), jRound3, i38, i34);
                                                                                                                this.randomMovePending = true;
                                                                                                                this.randomMoveIssuedAt = j;
                                                                                                                this.randomMoveStartX = f107;
                                                                                                                this.randomMoveStartY = f108;
                                                                                                                this.nextRandomMoveAt = j + jRound3 + Math.max(0L, (long) (parse(this.prefs.getString("randomDelay", "2"), 2.0f) * 1000.0f));
                                                                                                                str42 = str63;
                                                                                                                this.prefs.edit().putString(str42, "REVISITING MONSTER LOCATION").apply();
                                                                                                                z32 = true;
                                                                                                                str27 = str42;
                                                                                                                str30 = str69;
                                                                                                                str28 = str71;
                                                                                                                i5 = i22;
                                                                                                                i6 = -1;
                                                                                                            } else {
                                                                                                                i34 = i39;
                                                                                                                i22 = i38;
                                                                                                                str42 = str63;
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                    z32 = z48;
                                                                                                    str27 = str42;
                                                                                                    str30 = str69;
                                                                                                    str28 = str71;
                                                                                                    i5 = i22;
                                                                                                    i6 = -1;
                                                                                                }
                                                                                            } else {
                                                                                                str34 = str33;
                                                                                                f26 = f104;
                                                                                                f27 = f103;
                                                                                                i11 = i38;
                                                                                                str35 = "8";
                                                                                                i12 = i39;
                                                                                                str36 = str69;
                                                                                                str37 = str63;
                                                                                                str38 = str71;
                                                                                                j = j17;
                                                                                            }
                                                                                            if (this.randomReturning) {
                                                                                                if (this.returnMoveIndex < 0) {
                                                                                                    float f115 = f26;
                                                                                                    if (((float) Math.hypot((this.randomStartX - f115) * f18, (this.randomStartY - f27) * f62)) <= Math.max(1.0f, Math.min(0.08f * f91, 0.75f * f11))) {
                                                                                                        this.randomReturning = false;
                                                                                                        this.randomMoves.clear();
                                                                                                        this.randomStallCount = 0;
                                                                                                        this.randomMapX = f115;
                                                                                                        this.randomStartX = f115;
                                                                                                        float f116 = f27;
                                                                                                        this.randomMapY = f116;
                                                                                                        this.randomStartY = f116;
                                                                                                        resetRandomTrailAtPlayer(f115, f116);
                                                                                                        this.randomReturnAt = j + jMax2;
                                                                                                        this.nextRandomMoveAt = j + jMax3;
                                                                                                        String str73 = str34;
                                                                                                        this.prefs.edit().putString("waypoints", str73).putString("waypointTrail", str73).putInt("currentWaypoint", -1).putBoolean("waypointStartValid", false).putBoolean("waypointStartPending", false).putString(str37, "START REACHED · ROUTE RESET · RANDOM MOVE RESUMED").apply();
                                                                                                        i6 = -1;
                                                                                                        i20 = i12;
                                                                                                        i21 = i11;
                                                                                                    } else {
                                                                                                        float f117 = f27;
                                                                                                        if (j < this.nextRandomMoveAt) {
                                                                                                            i6 = -1;
                                                                                                            i20 = i12;
                                                                                                            i21 = i11;
                                                                                                            this.prefs.edit().putString(str37, "RETURNING TO START · FINAL ALIGNMENT WAITING").apply();
                                                                                                        } else {
                                                                                                            float f118 = (this.randomStartX - f115) * f18;
                                                                                                            float f119 = (this.randomStartY - f117) * f62;
                                                                                                            float fCos4 = (float) Math.cos(this.minimapSteeringRotation);
                                                                                                            float fSin4 = (float) Math.sin(this.minimapSteeringRotation);
                                                                                                            float f120 = ((f118 * fCos4) - (f119 * fSin4)) / this.joystickAxisX;
                                                                                                            float f121 = ((f118 * fSin4) + (f119 * fCos4)) / this.joystickAxisY;
                                                                                                            float fMax19 = Math.max(1.0f, pct("radius", str35));
                                                                                                            i20 = i12;
                                                                                                            i21 = i11;
                                                                                                            i6 = -1;
                                                                                                            addJoystickMove(builder4, fPct3, fPct4, f120, f121, (fMax19 * Math.min(r5, r3)) / f17, 520L, i21, i20);
                                                                                                            this.randomMovePending = true;
                                                                                                            this.minimapMovePending = true;
                                                                                                            this.randomMoveIssuedAt = j;
                                                                                                            this.randomMoveStartX = f115;
                                                                                                            this.randomMoveStartY = f117;
                                                                                                            this.nextRandomMoveAt = j + 900 + jMax3;
                                                                                                            str37 = str37;
                                                                                                            this.prefs.edit().putString(str37, "RETURNING TO START · FINAL ALIGNMENT").apply();
                                                                                                            z32 = true;
                                                                                                            str27 = str37;
                                                                                                            i34 = i20;
                                                                                                            i5 = i21;
                                                                                                            str30 = str36;
                                                                                                            str28 = str38;
                                                                                                        }
                                                                                                    }
                                                                                                    z32 = z48;
                                                                                                    str27 = str37;
                                                                                                    i34 = i20;
                                                                                                    i5 = i21;
                                                                                                    str30 = str36;
                                                                                                    str28 = str38;
                                                                                                } else {
                                                                                                    float f122 = f27;
                                                                                                    int i40 = i12;
                                                                                                    float f123 = f26;
                                                                                                    int i41 = i11;
                                                                                                    i6 = -1;
                                                                                                    if (j >= this.nextRandomMoveAt) {
                                                                                                        List<RandomStep> list2 = this.randomMoves;
                                                                                                        int i42 = this.returnMoveIndex;
                                                                                                        this.returnMoveIndex = i42 - 1;
                                                                                                        RandomStep randomStep3 = list2.get(i42);
                                                                                                        String str74 = str37;
                                                                                                        addJoystickMove(builder4, fPct3, fPct4, -randomStep3.dx, -randomStep3.dy, randomStep3.joystickRadius, randomStep3.duration, i41, i40);
                                                                                                        this.randomMovePending = true;
                                                                                                        this.minimapMovePending = true;
                                                                                                        this.randomMoveIssuedAt = j;
                                                                                                        this.randomMoveStartX = f123;
                                                                                                        this.randomMoveStartY = f122;
                                                                                                        this.lastRandomDirectionX = -randomStep3.dx;
                                                                                                        this.lastRandomDirectionY = -randomStep3.dy;
                                                                                                        recordRandomMove(-randomStep3.dx, -randomStep3.dy, randomStep3.mapStep);
                                                                                                        this.nextRandomMoveAt = j + randomStep3.duration + jMax3;
                                                                                                        this.prefs.edit().putString(str74, "RETURNING TO START · " + (this.returnMoveIndex + 1) + " MOVES").apply();
                                                                                                        str27 = str74;
                                                                                                        i34 = i40;
                                                                                                        i5 = i41;
                                                                                                        str30 = str36;
                                                                                                        str28 = str38;
                                                                                                        z32 = true;
                                                                                                    } else {
                                                                                                        this.prefs.edit().putString(str37, "RETURNING TO START · WAITING").apply();
                                                                                                        str27 = str37;
                                                                                                        i34 = i40;
                                                                                                        i5 = i41;
                                                                                                        str30 = str36;
                                                                                                        str28 = str38;
                                                                                                    }
                                                                                                }
                                                                                            } else {
                                                                                                float f124 = f27;
                                                                                                int i43 = i12;
                                                                                                float f125 = f26;
                                                                                                int i44 = i11;
                                                                                                i6 = -1;
                                                                                                if (z29 && !z13 && this.targetRecoveryExhausted) {
                                                                                                    this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, j + 500);
                                                                                                    this.prefs.edit().putString(str37, "TARGET LOST · WAITING FOR TARGET ON MINIMAP").apply();
                                                                                                    str27 = str37;
                                                                                                    i34 = i43;
                                                                                                    i5 = i44;
                                                                                                    str30 = str36;
                                                                                                    str28 = str38;
                                                                                                } else if (z29 && !z11) {
                                                                                                    this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, j + 250);
                                                                                                    this.prefs.edit().putString(str37, "WAITING FOR MINIMAP TARGET · RANDOM MOVE PAUSED").apply();
                                                                                                    str27 = str37;
                                                                                                    i34 = i43;
                                                                                                    i5 = i44;
                                                                                                    str30 = str36;
                                                                                                    str28 = str38;
                                                                                                } else if (j >= this.nextRandomMoveAt) {
                                                                                                    String str75 = str38;
                                                                                                    float f126 = this.prefs.getFloat(str75, 0.5f);
                                                                                                    String str76 = str36;
                                                                                                    float f127 = this.prefs.getFloat(str76, 0.5f);
                                                                                                    boolean z65 = z29 && (this.randomStallCount >= 2 || this.repeatedMoveRecoveryPending);
                                                                                                    if (z65) {
                                                                                                        iNextRandomDirectionIndex = this.movementRandom.nextInt(8);
                                                                                                        this.edgeAvoidingMove = false;
                                                                                                        clearBlockedNeighborhood(gridCell(f126), gridCell(f127));
                                                                                                    } else {
                                                                                                        iNextRandomDirectionIndex = (!z29 || this.randomExploreDirection < 0) ? nextRandomDirectionIndex(f126, f127) : this.randomExploreDirection;
                                                                                                    }
                                                                                                    int i45 = iNextRandomDirectionIndex;
                                                                                                    this.pendingRandomDirection = i45;
                                                                                                    double d5 = ((double) i45) * 0.7853981633974483d;
                                                                                                    double dNextDouble = d5 + ((!z29 || z65) ? (this.movementRandom.nextDouble() - 0.5d) * 0.2d : 0.0d);
                                                                                                    String str77 = str35;
                                                                                                    float fCos5 = (float) Math.cos(dNextDouble);
                                                                                                    float fSin5 = (float) Math.sin(dNextDouble);
                                                                                                    if (z29 && !z65) {
                                                                                                        double d6 = d5 + ((double) this.minimapSteeringRotation);
                                                                                                        fCos5 = ((float) Math.cos(d6)) / Math.max(0.1f, this.joystickAxisX);
                                                                                                        fSin5 = ((float) Math.sin(d6)) / Math.max(0.1f, this.joystickAxisY);
                                                                                                    }
                                                                                                    if (f126 < 0.12f) {
                                                                                                        f28 = 0.8f;
                                                                                                        fCos5 = Math.max(fCos5, 0.8f);
                                                                                                    } else {
                                                                                                        f28 = 0.8f;
                                                                                                        if (f126 > 0.88f) {
                                                                                                            fCos5 = Math.min(fCos5, -0.8f);
                                                                                                        }
                                                                                                    }
                                                                                                    if (f127 < 0.12f) {
                                                                                                        fSin5 = Math.max(fSin5, f28);
                                                                                                    } else if (f127 > 0.88f) {
                                                                                                        fSin5 = Math.min(fSin5, -0.8f);
                                                                                                    }
                                                                                                    float fHypot10 = (float) Math.hypot(fCos5, fSin5);
                                                                                                    float f128 = fCos5 / fHypot10;
                                                                                                    float f129 = fSin5 / fHypot10;
                                                                                                    this.pendingRandomDirection = headingIndex(this.joystickAxisX * f128, this.joystickAxisY * f129);
                                                                                                    float fClamp15 = clamp(Math.max(pct("randomRadius", str77), this.randomStallCount >= 2 ? Math.min(24.0f, (this.randomStallCount * 2.0f) + 12.0f) : this.randomStallCount > 0 ? 12.0f : 1.0f), 1.0f, 25.0f) / f17;
                                                                                                    float fMin6 = Math.min(i44, i43) * fClamp15;
                                                                                                    if (this.randomStallCount >= 2) {
                                                                                                        i13 = i45;
                                                                                                        jMin = Math.min(1500, (this.randomStallCount * 100) + 900);
                                                                                                    } else {
                                                                                                        i13 = i45;
                                                                                                        jMin = this.randomStallCount > 0 ? 900L : 850L;
                                                                                                    }
                                                                                                    if (z29) {
                                                                                                        fMin6 = Math.min(fMin6, (Math.min(i44, i43) / f91) * 0.4f * f7);
                                                                                                        j2 = jMin;
                                                                                                        f29 = 1.0f;
                                                                                                        fClamp15 = fMin6 / Math.max(1.0f, Math.min(i44, i43));
                                                                                                    } else {
                                                                                                        j2 = jMin;
                                                                                                        f29 = 1.0f;
                                                                                                    }
                                                                                                    float f130 = fClamp15;
                                                                                                    float f131 = fMin6;
                                                                                                    float fMax20 = (f131 * f91) / Math.max(f29, Math.min(i44, i43));
                                                                                                    if (!z29 || !z11) {
                                                                                                        i34 = i43;
                                                                                                        i5 = i44;
                                                                                                        i14 = i13;
                                                                                                        str39 = str75;
                                                                                                        str40 = str37;
                                                                                                        j3 = j2;
                                                                                                        f30 = f128;
                                                                                                    } else {
                                                                                                        float f132 = (fClamp3 - f125) * f18;
                                                                                                        float f133 = (fClamp4 - f124) * f62;
                                                                                                        str39 = str75;
                                                                                                        str40 = str37;
                                                                                                        j3 = j2;
                                                                                                        i14 = i13;
                                                                                                        long j18 = j;
                                                                                                        int i46 = i43;
                                                                                                        i5 = i44;
                                                                                                        if (maxMoveInsideReturnRadius(f132, f133, f128, f129, fMax7) + 0.5f >= fMax20) {
                                                                                                            f30 = f128;
                                                                                                            i34 = i46;
                                                                                                            j = j18;
                                                                                                        } else {
                                                                                                            float[] fArr4 = new float[8];
                                                                                                            float[] fArr5 = new float[8];
                                                                                                            float[] fArr6 = new float[8];
                                                                                                            int[] iArr3 = new int[8];
                                                                                                            int iNextInt = this.movementRandom.nextInt(8);
                                                                                                            int i47 = 0;
                                                                                                            int i48 = 0;
                                                                                                            for (int i49 = 8; i48 < i49; i49 = 8) {
                                                                                                                float f134 = f128;
                                                                                                                int i50 = (iNextInt + i48) % 8;
                                                                                                                int i51 = i46;
                                                                                                                double d7 = ((double) i50) * 0.7853981633974483d;
                                                                                                                if (z29) {
                                                                                                                    i16 = i47;
                                                                                                                    if (this.randomExploreDirection >= 0 && !z65) {
                                                                                                                        i17 = i48;
                                                                                                                        double d8 = ((float) d7) - this.minimapSteeringRotation;
                                                                                                                        iArr = iArr3;
                                                                                                                        fArr = fArr6;
                                                                                                                        int iAbs = Math.abs(headingIndex((float) Math.cos(d8), (float) Math.sin(d8)) - this.randomExploreDirection);
                                                                                                                        if (Math.min(iAbs, 8 - iAbs) > 2) {
                                                                                                                            fArr2 = fArr5;
                                                                                                                            fArr3 = fArr4;
                                                                                                                            f36 = f127;
                                                                                                                            i19 = i16;
                                                                                                                            i18 = i17;
                                                                                                                            iArr2 = iArr;
                                                                                                                        }
                                                                                                                        i47 = i19;
                                                                                                                        i48 = i18 + 1;
                                                                                                                        f128 = f134;
                                                                                                                        iArr3 = iArr2;
                                                                                                                        fArr6 = fArr;
                                                                                                                        fArr5 = fArr2;
                                                                                                                        f127 = f36;
                                                                                                                        fArr4 = fArr3;
                                                                                                                        i46 = i51;
                                                                                                                    }
                                                                                                                    float fCos6 = (float) Math.cos(d7);
                                                                                                                    float fSin6 = (float) Math.sin(d7);
                                                                                                                    if (f126 >= 0.12f) {
                                                                                                                        f35 = 0.8f;
                                                                                                                        fCos6 = Math.max(fCos6, 0.8f);
                                                                                                                    } else {
                                                                                                                        f35 = 0.8f;
                                                                                                                        if (f126 > 0.88f) {
                                                                                                                            fCos6 = Math.min(fCos6, -0.8f);
                                                                                                                        }
                                                                                                                    }
                                                                                                                    if (f127 >= 0.12f) {
                                                                                                                        fSin6 = Math.max(fSin6, f35);
                                                                                                                    } else if (f127 > 0.88f) {
                                                                                                                        fSin6 = Math.min(fSin6, -0.8f);
                                                                                                                    }
                                                                                                                    fArr2 = fArr5;
                                                                                                                    float fHypot11 = (float) Math.hypot(fCos6, fSin6);
                                                                                                                    float f135 = fCos6 / fHypot11;
                                                                                                                    float f136 = fSin6 / fHypot11;
                                                                                                                    int i52 = i16;
                                                                                                                    i18 = i17;
                                                                                                                    iArr2 = iArr;
                                                                                                                    f36 = f127;
                                                                                                                    i19 = i52;
                                                                                                                    fArr3 = fArr4;
                                                                                                                    fMaxMoveInsideReturnRadius = maxMoveInsideReturnRadius(f132, f133, f135, f136, fMax7);
                                                                                                                    if (fMaxMoveInsideReturnRadius > Math.max(1.0f, fMax20 * 0.12f)) {
                                                                                                                        i47 = i19;
                                                                                                                    } else {
                                                                                                                        fArr3[i19] = f135;
                                                                                                                        fArr2[i19] = f136;
                                                                                                                        fArr[i19] = fMaxMoveInsideReturnRadius;
                                                                                                                        iArr2[i19] = i50;
                                                                                                                        i47 = i19 + 1;
                                                                                                                    }
                                                                                                                    i48 = i18 + 1;
                                                                                                                    f128 = f134;
                                                                                                                    iArr3 = iArr2;
                                                                                                                    fArr6 = fArr;
                                                                                                                    fArr5 = fArr2;
                                                                                                                    f127 = f36;
                                                                                                                    fArr4 = fArr3;
                                                                                                                    i46 = i51;
                                                                                                                } else {
                                                                                                                    i16 = i47;
                                                                                                                }
                                                                                                                i17 = i48;
                                                                                                                iArr = iArr3;
                                                                                                                fArr = fArr6;
                                                                                                                float fCos62 = (float) Math.cos(d7);
                                                                                                                float fSin62 = (float) Math.sin(d7);
                                                                                                                if (f126 >= 0.12f) {
                                                                                                                }
                                                                                                                if (f127 >= 0.12f) {
                                                                                                                }
                                                                                                                fArr2 = fArr5;
                                                                                                                float fHypot112 = (float) Math.hypot(fCos62, fSin62);
                                                                                                                float f1352 = fCos62 / fHypot112;
                                                                                                                float f1362 = fSin62 / fHypot112;
                                                                                                                int i522 = i16;
                                                                                                                i18 = i17;
                                                                                                                iArr2 = iArr;
                                                                                                                f36 = f127;
                                                                                                                i19 = i522;
                                                                                                                fArr3 = fArr4;
                                                                                                                fMaxMoveInsideReturnRadius = maxMoveInsideReturnRadius(f132, f133, f1352, f1362, fMax7);
                                                                                                                if (fMaxMoveInsideReturnRadius > Math.max(1.0f, fMax20 * 0.12f)) {
                                                                                                                }
                                                                                                                i48 = i18 + 1;
                                                                                                                f128 = f134;
                                                                                                                iArr3 = iArr2;
                                                                                                                fArr6 = fArr;
                                                                                                                fArr5 = fArr2;
                                                                                                                f127 = f36;
                                                                                                                fArr4 = fArr3;
                                                                                                                i46 = i51;
                                                                                                            }
                                                                                                            int i53 = i47;
                                                                                                            int[] iArr4 = iArr3;
                                                                                                            float[] fArr7 = fArr6;
                                                                                                            float[] fArr8 = fArr5;
                                                                                                            float[] fArr9 = fArr4;
                                                                                                            float f137 = f128;
                                                                                                            i34 = i46;
                                                                                                            if (i53 <= 0) {
                                                                                                                if (((float) Math.hypot(f132, f133)) > 0.0f) {
                                                                                                                    fCosineRotation = ((cosineRotation() * f132) - (sineRotation() * f133)) / this.joystickAxisX;
                                                                                                                    float fSineRotation = ((sineRotation() * f132) + (cosineRotation() * f133)) / this.joystickAxisY;
                                                                                                                    float fHypot12 = (float) Math.hypot(fCosineRotation, fSineRotation);
                                                                                                                    if (fHypot12 > 0.0f) {
                                                                                                                        fCosineRotation /= fHypot12;
                                                                                                                        f129 = fSineRotation / fHypot12;
                                                                                                                    } else {
                                                                                                                        f129 = fSineRotation;
                                                                                                                    }
                                                                                                                } else {
                                                                                                                    fCosineRotation = f137;
                                                                                                                }
                                                                                                                float fClamp16 = clamp(Math.min(fMax20 * 0.7f, maxMoveInsideReturnRadius(f132, f133, fCosineRotation, f129, fMax7) * 0.7f) / Math.max(1.0f, fMax20), 0.0f, 1.0f);
                                                                                                                f131 *= fClamp16;
                                                                                                                f34 = f130 * fClamp16;
                                                                                                                jMax = Math.max(180, Math.round(j3 * fClamp16));
                                                                                                            } else {
                                                                                                                int iNextInt2 = this.movementRandom.nextInt(i53);
                                                                                                                float f138 = fArr9[iNextInt2];
                                                                                                                float f139 = fArr8[iNextInt2];
                                                                                                                int i54 = iArr4[iNextInt2];
                                                                                                                float fClamp17 = clamp(Math.min(0.7f * fMax20, fArr7[iNextInt2] * 0.7f) / Math.max(1.0f, fMax20), 0.0f, 1.0f);
                                                                                                                f131 *= fClamp17;
                                                                                                                f34 = f130 * fClamp17;
                                                                                                                fCosineRotation = f138;
                                                                                                                f129 = f139;
                                                                                                                i14 = i54;
                                                                                                                jMax = Math.max(180, Math.round(j3 * fClamp17));
                                                                                                            }
                                                                                                            this.pendingRandomDirection = headingIndex(this.joystickAxisX * fCosineRotation, this.joystickAxisY * f129);
                                                                                                            if (z25) {
                                                                                                                j = j18;
                                                                                                                this.navigateStationarySince = j;
                                                                                                                this.navigateStationaryX = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / f14, 0.0f, 1.0f);
                                                                                                                this.navigateStationaryY = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - fMiniPct2) / f19, 0.0f, 1.0f);
                                                                                                            } else {
                                                                                                                j = j18;
                                                                                                            }
                                                                                                            f33 = fCosineRotation;
                                                                                                            f31 = f34;
                                                                                                            i15 = i14;
                                                                                                            f32 = f129;
                                                                                                            z33 = true;
                                                                                                            j4 = jMax;
                                                                                                            if (z65) {
                                                                                                                this.repeatedMoveRecoveryPending = false;
                                                                                                            }
                                                                                                            float f140 = f31;
                                                                                                            float f141 = f32;
                                                                                                            boolean z66 = z33;
                                                                                                            float f142 = f33;
                                                                                                            str28 = str39;
                                                                                                            int i55 = i15;
                                                                                                            String str78 = str40;
                                                                                                            addJoystickMove(builder4, fPct3, fPct4, f33, f32, f131, j4, i5, i34);
                                                                                                            RandomStep randomStep4 = new RandomStep(f142, f141, f131, f140, j4);
                                                                                                            this.randomMoves.add(randomStep4);
                                                                                                            recordRandomMove(f142, f141, f140);
                                                                                                            this.lastRandomDirectionX = f142;
                                                                                                            this.lastRandomDirectionY = f141;
                                                                                                            this.randomMovePending = true;
                                                                                                            this.randomMoveIssuedAt = j;
                                                                                                            this.randomMoveStartX = this.prefs.getFloat(str28, 0.5f);
                                                                                                            str30 = str76;
                                                                                                            this.randomMoveStartY = this.prefs.getFloat(str30, 0.5f);
                                                                                                            this.nextRandomMoveAt = j + randomStep4.duration + jMax3;
                                                                                                            SharedPreferences.Editor editorEdit = this.prefs.edit();
                                                                                                            if (!z65) {
                                                                                                                str41 = "MINIMAP STUCK · FORCING NEW DIRECTION";
                                                                                                            } else if (this.edgeAvoidingMove) {
                                                                                                                str41 = "LEARNED BLOCK · TURNING AWAY";
                                                                                                            } else if (z25) {
                                                                                                                str41 = z66 ? "MINIMAP STATIONARY · TARGET NUDGE" : "MINIMAP STATIONARY · RANDOM MOVE";
                                                                                                            } else if (z66) {
                                                                                                                str41 = "RANDOM MOVE · RADIUS EDGE · SAFE RANDOM STEP";
                                                                                                            } else {
                                                                                                                str41 = (this.randomStallCount > 0 ? "RANDOM MOVE · RECOVERY · " : "RANDOM MOVE · ") + randomDirectionName(i55);
                                                                                                            }
                                                                                                            str27 = str78;
                                                                                                            editorEdit.putString(str27, str41).apply();
                                                                                                            z32 = true;
                                                                                                        }
                                                                                                    }
                                                                                                    f31 = f130;
                                                                                                    f32 = f129;
                                                                                                    z33 = false;
                                                                                                    j4 = j3;
                                                                                                    i15 = i14;
                                                                                                    f33 = f30;
                                                                                                    if (z65) {
                                                                                                    }
                                                                                                    float f1402 = f31;
                                                                                                    float f1412 = f32;
                                                                                                    boolean z662 = z33;
                                                                                                    float f1422 = f33;
                                                                                                    str28 = str39;
                                                                                                    int i552 = i15;
                                                                                                    String str782 = str40;
                                                                                                    addJoystickMove(builder4, fPct3, fPct4, f33, f32, f131, j4, i5, i34);
                                                                                                    RandomStep randomStep42 = new RandomStep(f1422, f1412, f131, f1402, j4);
                                                                                                    this.randomMoves.add(randomStep42);
                                                                                                    recordRandomMove(f1422, f1412, f1402);
                                                                                                    this.lastRandomDirectionX = f1422;
                                                                                                    this.lastRandomDirectionY = f1412;
                                                                                                    this.randomMovePending = true;
                                                                                                    this.randomMoveIssuedAt = j;
                                                                                                    this.randomMoveStartX = this.prefs.getFloat(str28, 0.5f);
                                                                                                    str30 = str76;
                                                                                                    this.randomMoveStartY = this.prefs.getFloat(str30, 0.5f);
                                                                                                    this.nextRandomMoveAt = j + randomStep42.duration + jMax3;
                                                                                                    SharedPreferences.Editor editorEdit2 = this.prefs.edit();
                                                                                                    if (!z65) {
                                                                                                    }
                                                                                                    str27 = str782;
                                                                                                    editorEdit2.putString(str27, str41).apply();
                                                                                                    z32 = true;
                                                                                                } else {
                                                                                                    str27 = str37;
                                                                                                    i34 = i43;
                                                                                                    i5 = i44;
                                                                                                    str30 = str36;
                                                                                                    str28 = str38;
                                                                                                    this.prefs.edit().putString(str27, "RANDOM MOVE · WAITING").apply();
                                                                                                }
                                                                                            }
                                                                                        } else {
                                                                                            if (!(z41 && z29 && !this.minimapReturning && z25 && j17 - this.lastCombatNudgeAt >= 2200 && j17 >= this.nextRandomMoveAt)) {
                                                                                                i23 = i38;
                                                                                                str43 = str71;
                                                                                                str44 = str69;
                                                                                                this.prefs.edit().putString(str63, "MONSTER FOUND · ATTACKING").apply();
                                                                                                z32 = z48;
                                                                                            } else {
                                                                                                float f143 = this.prefs.getFloat(str71, 0.5f);
                                                                                                float f144 = this.prefs.getFloat(str69, 0.5f);
                                                                                                double dNextInt = this.movementRandom.nextInt(8) * 0.7853982f;
                                                                                                float fCos7 = (float) Math.cos(dNextInt);
                                                                                                float fSin7 = (float) Math.sin(dNextInt);
                                                                                                float fMax21 = Math.max(dp(14.0f), Math.min((pct("randomRadius", "8") * Math.min(i38, i39)) / f17, Math.max(dp(18.0f), (Math.min(f66, f67) * Math.min(i38, i39)) / Math.max(1.0f, f91))));
                                                                                                float fMax22 = (((fMax21 * f91) / Math.max(1.0f, Math.min(i38, i39))) * 1.5f) + dp(5.0f);
                                                                                                this.lastCombatNudgeAt = j17;
                                                                                                if (fMax22 + fHypot >= fMax7) {
                                                                                                    this.minimapReturning = true;
                                                                                                    this.minimapArrivalConfirmations = 0;
                                                                                                    this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                                                                    this.randomMovePending = false;
                                                                                                    this.minimapMovePending = false;
                                                                                                    this.prefs.edit().putBoolean(str20, false).putString(str63, "COMBAT STALL AT RADIUS · RETURNING TO TARGET").apply();
                                                                                                    i23 = i38;
                                                                                                    z32 = z48;
                                                                                                    str44 = str69;
                                                                                                    str43 = str71;
                                                                                                } else {
                                                                                                    str43 = str71;
                                                                                                    i23 = i38;
                                                                                                    str44 = str69;
                                                                                                    addJoystickMove(builder4, fPct3, fPct4, fCos7, fSin7, fMax21, 520L, i38, i39);
                                                                                                    this.randomMovePending = true;
                                                                                                    j17 = j17;
                                                                                                    this.randomMoveIssuedAt = j17;
                                                                                                    this.randomMoveStartX = f143;
                                                                                                    this.randomMoveStartY = f144;
                                                                                                    this.pendingRandomDirection = headingIndex(fCos7 * this.joystickAxisX, fSin7 * this.joystickAxisY);
                                                                                                    this.nextRandomMoveAt = j17 + 1100;
                                                                                                    str63 = str63;
                                                                                                    this.prefs.edit().putString(str63, "COMBAT STALLED · SIDESTEP TO REPOSITION").apply();
                                                                                                    z32 = true;
                                                                                                }
                                                                                            }
                                                                                            i34 = i39;
                                                                                            str27 = str63;
                                                                                            i5 = i23;
                                                                                            i6 = -1;
                                                                                            j = j17;
                                                                                            str30 = str44;
                                                                                            str28 = str43;
                                                                                        }
                                                                                    }
                                                                                    z48 = z32;
                                                                                } else {
                                                                                    this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, 250 + j13);
                                                                                    this.prefs.edit().putString(str63, (!z11 ? "WAITING FOR MINIMAP TARGET" : !z24 ? "WAITING FOR PLAYER POSITION" : "WAITING FOR MINIMAP SCAN") + " · RANDOM MOVE PAUSED").apply();
                                                                                    i5 = i9;
                                                                                    j = j13;
                                                                                    str27 = str63;
                                                                                    str30 = str31;
                                                                                    str28 = str32;
                                                                                    i6 = -1;
                                                                                }
                                                                            } else {
                                                                                this.nextRandomMoveAt = Math.max(this.nextRandomMoveAt, 250 + j13);
                                                                                this.prefs.edit().putString(str63, z5 ? "ATTACKING MONSTER · RETURN PAUSED" : !z49 ? "WAITING FOR FRESH COMBAT SCAN · RETURN PAUSED" : "MONSTER CLEAR · WAITING 1 SECOND BEFORE RETURN").apply();
                                                                                i5 = i9;
                                                                                j = j13;
                                                                                str27 = str63;
                                                                                str30 = str31;
                                                                                str28 = str32;
                                                                                i6 = -1;
                                                                            }
                                                                        }
                                                                        z32 = z48;
                                                                        z48 = z32;
                                                                    }
                                                                } else {
                                                                    j = jCurrentTimeMillis;
                                                                    str27 = str13;
                                                                    str28 = str26;
                                                                    i5 = i32;
                                                                    str29 = str23;
                                                                    str30 = str24;
                                                                    i6 = -1;
                                                                    if (z3 && points.isEmpty()) {
                                                                        this.prefs.edit().putString(str27, "NO WAYPOINTS SET").apply();
                                                                    } else if (!z3 && !z) {
                                                                        this.prefs.edit().putString(str27, !z2 ? "PLAYER MARKER STALE" : "PLAYER MARKER NOT FOUND").apply();
                                                                    }
                                                                }
                                                                if (z3 || z5 || z41 || points.isEmpty() || !z) {
                                                                    list = points;
                                                                } else {
                                                                    if (this.routeIndex >= points.size()) {
                                                                        i8 = 0;
                                                                        this.routeIndex = 0;
                                                                    } else {
                                                                        i8 = 0;
                                                                    }
                                                                    if (this.waypointTapIndex != this.routeIndex) {
                                                                        this.waypointTapIndex = this.routeIndex;
                                                                        this.waypointTapCount = i8;
                                                                    }
                                                                    if (this.skillCountWaypointIndex != this.routeIndex) {
                                                                        this.skillCountWaypointIndex = this.routeIndex;
                                                                        this.attacksAtWaypoint = i8;
                                                                    }
                                                                    if (this.waypointWaiting) {
                                                                        list = points;
                                                                    } else {
                                                                        float f145 = this.prefs.getFloat(str28, 0.5f);
                                                                        float f146 = this.prefs.getFloat(str30, 0.5f);
                                                                        float f147 = this.prefs.getFloat("macroOriginX", f145);
                                                                        float f148 = this.prefs.getFloat("macroOriginY", f146);
                                                                        list = points;
                                                                        Point point = list.get(this.routeIndex);
                                                                        float f149 = point.x - f147;
                                                                        float f150 = point.y - f148;
                                                                        float fHypot13 = (float) Math.hypot(point.x - f145, point.y - f146);
                                                                        if (Math.hypot(f149, f150) < 0.0020000000949949026d) {
                                                                            this.waypointTapCount = 0;
                                                                            if (advanceWaypoint(list, this.prefs.getBoolean("loop", true), false, j)) {
                                                                                this.waypointTapIndex = this.routeIndex;
                                                                            } else {
                                                                                this.handler.post(this.tick);
                                                                                return;
                                                                            }
                                                                        } else {
                                                                            addWaypointMove(builder4, f149, f150, fHypot13, i5, i34);
                                                                            this.waypointMovePending = true;
                                                                            this.prefs.edit().putInt("currentWaypoint", this.routeIndex).putString(str27, "JOYSTICK TO WAYPOINT " + (this.routeIndex + 1) + " · PUSH " + (this.waypointTapCount + 1) + "/" + Math.max(1, (int) parse(this.prefs.getString("waypointTapAmount", "10"), 10.0f))).apply();
                                                                            z30 = true;
                                                                            for (i7 = 0; i7 < 6; i7++) {
                                                                                String str79 = "a" + i7;
                                                                                if (z5 || j - this.prefs.getLong("monsterAt", 0L) <= 1200) {
                                                                                    z31 = false;
                                                                                    if (!this.prefs.getBoolean(str79 + "on", false)) {
                                                                                    }
                                                                                    if (!this.prefs.getBoolean(str79 + "active", false)) {
                                                                                        this.prefs.edit().putBoolean(str79 + "active", false).apply();
                                                                                    }
                                                                                } else {
                                                                                    z31 = false;
                                                                                }
                                                                                this.attackInitialized[i7] = z31;
                                                                                if (!this.prefs.getBoolean(str79 + "active", false)) {
                                                                                }
                                                                            }
                                                                            iNextSequenceAction = (z3 && z5) ? nextSequenceAction(true, j, true) : i6;
                                                                            if (iNextSequenceAction >= 0) {
                                                                                String str80 = "a" + iNextSequenceAction;
                                                                                addHold(builder4, str80, iNextSequenceAction, i5, i34, (long) (Math.max(0.05f, Math.min(30.0f, parse(this.prefs.getString(str80 + "hold", "1"), 1.0f))) * 1000.0f));
                                                                                this.prefs.edit().putBoolean(str80 + "active", true).putString("lastAction", "SKILL " + (iNextSequenceAction + 1)).putLong("lastActionAt", j).apply();
                                                                                z30 = true;
                                                                            }
                                                                            if (z30) {
                                                                                this.handler.postDelayed(this.tick, 180L);
                                                                                return;
                                                                            }
                                                                            this.busy = true;
                                                                            final String str81 = str19;
                                                                            final int i56 = iNextSequenceAction;
                                                                            final boolean z67 = z29;
                                                                            final boolean z68 = z3;
                                                                            final List<Point> list3 = list;
                                                                            if (!dispatchGesture(builder4.build(), new AccessibilityService.GestureResultCallback() { // from class: com.diablombot.MacroAccessibilityService.4
                                                                                @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                                                                                public void onCompleted(GestureDescription gestureDescription) {
                                                                                    if (str81.equals("MINE_DIG")) {
                                                                                        MacroAccessibilityService.this.prefs.edit().putString("miningPhase", "WAIT_GEM").putLong("miningGemLastSeenAt", System.currentTimeMillis()).putString("botState", "PICKAXE USED · CHECKING FOR GEM").apply();
                                                                                    }
                                                                                    if (str81.equals("MAP")) {
                                                                                        MacroAccessibilityService.this.prefs.edit().putString("returnFlow", "WAIT_TARGET_SEARCH").putString("botState", "GAME MAP OPEN · WAITING TO SEARCH").putLong("returnPhaseAt", System.currentTimeMillis() + ((long) (Math.max(0.0f, Math.min(120.0f, MacroAccessibilityService.this.parse(MacroAccessibilityService.this.prefs.getString("returnSearchDelay", "2"), 2.0f))) * 1000.0f))).apply();
                                                                                    }
                                                                                    if (str81.equals("TARGET")) {
                                                                                        MacroAccessibilityService.this.prefs.edit().putBoolean("returnTargetFound", false).putString("returnFlow", "WAIT_NAV_SEARCH").putString("botState", "MAP POINT SELECTED · WAITING FOR NAVIGATE").putLong("returnPhaseAt", System.currentTimeMillis() + ((long) (Math.max(0.2f, Math.min(30.0f, MacroAccessibilityService.this.parse(MacroAccessibilityService.this.prefs.getString("returnSearchDelay", "2"), 2.0f))) * 1000.0f))).apply();
                                                                                    }
                                                                                    if (str81.equals("NAVIGATE")) {
                                                                                        MacroAccessibilityService.this.prefs.edit().putBoolean("returnNavigateFound", false).putString("returnFlow", "WAIT_TRAVEL").putString("botState", "NAVIGATE TAPPED · WAITING FOR RETURN").putLong("returnPhaseAt", System.currentTimeMillis() + ((long) (Math.max(1.0f, Math.min(3600.0f, MacroAccessibilityService.this.parse(MacroAccessibilityService.this.prefs.getString("returnTravelWait", "60"), 60.0f))) * 1000.0f))).apply();
                                                                                    }
                                                                                    if (i56 >= 0) {
                                                                                        MacroAccessibilityService.this.attackSequenceIndex = (i56 + 1) % 6;
                                                                                        MacroAccessibilityService.this.nextAttack[i56] = System.currentTimeMillis() + Math.max(700L, (long) MacroAccessibilityService.this.delay("a" + i56));
                                                                                        MacroAccessibilityService.this.attackInitialized[i56] = true;
                                                                                        int iEnabledAttackSkillMask = MacroAccessibilityService.this.enabledAttackSkillMask();
                                                                                        if (iEnabledAttackSkillMask == 0) {
                                                                                            MacroAccessibilityService.this.attackRoundSkillMask = 0;
                                                                                            MacroAccessibilityService.this.completedAttackSkillRounds = 0;
                                                                                        } else {
                                                                                            MacroAccessibilityService.access$1676(MacroAccessibilityService.this, 1 << i56);
                                                                                            if ((MacroAccessibilityService.this.attackRoundSkillMask & iEnabledAttackSkillMask) == iEnabledAttackSkillMask) {
                                                                                                MacroAccessibilityService.this.attackRoundSkillMask = 0;
                                                                                                MacroAccessibilityService.access$1708(MacroAccessibilityService.this);
                                                                                                if (MacroAccessibilityService.this.completedAttackSkillRounds >= 3) {
                                                                                                    MacroAccessibilityService.this.completedAttackSkillRounds = 0;
                                                                                                    if (z41 && z67 && MacroAccessibilityService.this.prefs.getBoolean("learnMap", true)) {
                                                                                                        MacroAccessibilityService.this.combatRandomMovePending = true;
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                        if (!z41 && !z68 && !list3.isEmpty() && MacroAccessibilityService.this.prefs.getBoolean("running", false)) {
                                                                                            if (MacroAccessibilityService.this.skillCountWaypointIndex != MacroAccessibilityService.this.routeIndex) {
                                                                                                MacroAccessibilityService.this.skillCountWaypointIndex = MacroAccessibilityService.this.routeIndex;
                                                                                                MacroAccessibilityService.this.attacksAtWaypoint = 0;
                                                                                            }
                                                                                            MacroAccessibilityService.access$2108(MacroAccessibilityService.this);
                                                                                            int iMax = Math.max(0, Math.min(10000, (int) MacroAccessibilityService.this.parse(MacroAccessibilityService.this.prefs.getString("waypointAttackSkillLimit", "0"), 0.0f)));
                                                                                            if (iMax > 0 && MacroAccessibilityService.this.attacksAtWaypoint >= iMax) {
                                                                                                MacroAccessibilityService.this.attacksAtWaypoint = 0;
                                                                                                if (MacroAccessibilityService.this.advanceWaypoint(MacroAccessibilityService.this.parsePoints(MacroAccessibilityService.this.prefs.getString("waypoints", "")), MacroAccessibilityService.this.prefs.getBoolean("loop", true), true, System.currentTimeMillis())) {
                                                                                                    MacroAccessibilityService.this.waypointTapCount = 0;
                                                                                                    MacroAccessibilityService.this.waypointTapIndex = MacroAccessibilityService.this.routeIndex;
                                                                                                    MacroAccessibilityService.this.skillCountWaypointIndex = MacroAccessibilityService.this.routeIndex;
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                    if (MacroAccessibilityService.this.waypointMovePending) {
                                                                                        MacroAccessibilityService.this.waypointMovePending = false;
                                                                                        if (MacroAccessibilityService.this.prefs.getBoolean("running", false) && MacroAccessibilityService.this.waypointTapIndex == MacroAccessibilityService.this.routeIndex) {
                                                                                            MacroAccessibilityService.access$2408(MacroAccessibilityService.this);
                                                                                            int iMax2 = Math.max(1, Math.min(10000, (int) MacroAccessibilityService.this.parse(MacroAccessibilityService.this.prefs.getString("waypointTapAmount", "10"), 10.0f)));
                                                                                            if (MacroAccessibilityService.this.waypointTapCount < iMax2) {
                                                                                                MacroAccessibilityService.this.prefs.edit().putString("botState", "JOYSTICK TO WAYPOINT " + (MacroAccessibilityService.this.routeIndex + 1) + " · PUSH " + MacroAccessibilityService.this.waypointTapCount + "/" + iMax2).apply();
                                                                                            } else {
                                                                                                long jCurrentTimeMillis2 = System.currentTimeMillis();
                                                                                                long jMax5 = (long) (Math.max(0.0f, MacroAccessibilityService.this.parse(MacroAccessibilityService.this.prefs.getString("waypointDelay", "0"), 0.0f)) * 1000.0f);
                                                                                                if (jMax5 > 0) {
                                                                                                    MacroAccessibilityService.this.waypointWaiting = true;
                                                                                                    MacroAccessibilityService.this.waypointPauseUntil = jCurrentTimeMillis2 + jMax5;
                                                                                                    MacroAccessibilityService.this.prefs.edit().putInt("currentWaypoint", MacroAccessibilityService.this.routeIndex).putString("botState", "WAIT AT WAYPOINT " + (MacroAccessibilityService.this.routeIndex + 1)).apply();
                                                                                                } else {
                                                                                                    if (MacroAccessibilityService.this.advanceWaypoint(MacroAccessibilityService.this.parsePoints(MacroAccessibilityService.this.prefs.getString("waypoints", "")), MacroAccessibilityService.this.prefs.getBoolean("loop", true), false, jCurrentTimeMillis2)) {
                                                                                                        MacroAccessibilityService.this.waypointTapCount = 0;
                                                                                                        MacroAccessibilityService.this.waypointTapIndex = MacroAccessibilityService.this.routeIndex;
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                    MacroAccessibilityService.this.busy = false;
                                                                                    MacroAccessibilityService.this.handler.post(MacroAccessibilityService.this.tick);
                                                                                }

                                                                                @Override // android.accessibilityservice.AccessibilityService.GestureResultCallback
                                                                                public void onCancelled(GestureDescription gestureDescription) {
                                                                                    MacroAccessibilityService.this.discardPendingTargetRecoveryMove();
                                                                                    if (str81.equals("MINE_DIG")) {
                                                                                        MacroAccessibilityService.this.prefs.edit().putString("miningPhase", "DIG").apply();
                                                                                    }
                                                                                    MacroAccessibilityService.this.waypointMovePending = false;
                                                                                    MacroAccessibilityService.this.busy = false;
                                                                                    MacroAccessibilityService.this.prefs.edit().putString("botState", str81.isEmpty() ? "TOUCH INPUT CANCELLED" : "RETURN TAP CANCELLED · RETRYING").apply();
                                                                                    MacroAccessibilityService.this.handler.postDelayed(MacroAccessibilityService.this.tick, str81.isEmpty() ? 180L : 900L);
                                                                                }
                                                                            }, this.handler)) {
                                                                                discardPendingTargetRecoveryMove();
                                                                                if (str19.equals("MINE_DIG")) {
                                                                                    this.prefs.edit().putString(str29, "DIG").apply();
                                                                                }
                                                                                this.waypointMovePending = false;
                                                                                this.busy = false;
                                                                                this.prefs.edit().putString(str27, "TOUCH INPUT REJECTED").apply();
                                                                                this.handler.postDelayed(this.tick, 250L);
                                                                                return;
                                                                            }
                                                                            return;
                                                                        }
                                                                    }
                                                                }
                                                                z30 = z48;
                                                                while (i7 < 6) {
                                                                }
                                                                if (z3) {
                                                                }
                                                                if (iNextSequenceAction >= 0) {
                                                                }
                                                                if (z30) {
                                                                }
                                                            } else {
                                                                z27 = z35;
                                                            }
                                                        }
                                                        f18 = f15;
                                                        z28 = z57;
                                                        str26 = str25;
                                                        f19 = f13;
                                                        z29 = z21;
                                                        f20 = 0.0f;
                                                        if (z41) {
                                                            j = jCurrentTimeMillis;
                                                            str27 = str13;
                                                            str28 = str26;
                                                            i5 = i32;
                                                            str29 = str23;
                                                            str30 = str24;
                                                            i6 = -1;
                                                            if (z3) {
                                                                if (!z3) {
                                                                    this.prefs.edit().putString(str27, !z2 ? "PLAYER MARKER STALE" : "PLAYER MARKER NOT FOUND").apply();
                                                                }
                                                            }
                                                        }
                                                        if (z3) {
                                                            list = points;
                                                            z30 = z48;
                                                        }
                                                        while (i7 < 6) {
                                                        }
                                                        if (z3) {
                                                        }
                                                        if (iNextSequenceAction >= 0) {
                                                        }
                                                        if (z30) {
                                                        }
                                                    }
                                                    str19 = str18;
                                                    this.navigateStationarySince = 0L;
                                                    this.navigateStationaryY = Float.NaN;
                                                    this.navigateStationaryX = Float.NaN;
                                                    z25 = false;
                                                    if (z21) {
                                                        this.minimapTrackingWaitSince = 0L;
                                                    }
                                                    float fHypot42 = (float) Math.hypot((f58 - this.randomStartX) * f60, (fClamp2 - this.randomStartY) * f62);
                                                    fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax5) / 100.0f);
                                                    if (z41) {
                                                        this.randomReturning = true;
                                                        this.returnMoveIndex = this.randomMoves.size() - 1;
                                                        this.randomStallCount = 0;
                                                        this.nextRandomMoveAt = jCurrentTimeMillis;
                                                        this.prefs.edit().putString(str13, "RANDOM RADIUS EXCEEDED · RETURNING TO START").apply();
                                                    }
                                                    if (z21) {
                                                    }
                                                    str21 = str5;
                                                    String string42 = this.prefs.getString(str13, str21);
                                                    boolean zEquals2 = string42.equals("RETURNING TOWARD MINIMAP TARGET");
                                                    if (this.routeStallRecovery) {
                                                        if (!this.routeStallRecovery) {
                                                        }
                                                    }
                                                    if (this.lostTargetReturning) {
                                                        this.lostTargetReturning = false;
                                                        this.returnMoveIndex = -1;
                                                        this.randomMovePending = false;
                                                        this.minimapMovePending = false;
                                                        this.pendingTargetRecoveryStep = false;
                                                        this.targetRecoveryMoves.clear();
                                                        this.minimapReturning = fHypot <= f7;
                                                        this.minimapArrivalConfirmations = 0;
                                                        this.randomStallCount = 0;
                                                        this.prefs.edit().putBoolean(str20, false).putString(str13, !this.minimapReturning ? "TARGET DETECTED · RESUMING RETURN" : "TARGET DETECTED · RESUMING RANDOM MOVE").apply();
                                                    }
                                                    if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                                                        if (this.targetRecoveryMoves.isEmpty()) {
                                                        }
                                                    }
                                                    if (z3) {
                                                        str22 = str21;
                                                        z26 = z54;
                                                        f11 = fMax;
                                                        f12 = fClamp2;
                                                        str23 = str11;
                                                        f13 = fMax4;
                                                        str24 = str58;
                                                        str25 = str9;
                                                        f14 = fMax3;
                                                        f15 = f60;
                                                        f16 = f8;
                                                        f17 = 100.0f;
                                                    }
                                                    if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                                                    }
                                                    if (z41) {
                                                        z27 = z58;
                                                        f18 = f15;
                                                        z28 = z57;
                                                        str26 = str25;
                                                        f19 = f13;
                                                        z29 = z21;
                                                        f20 = 0.0f;
                                                    }
                                                    if (z41) {
                                                    }
                                                    if (z3) {
                                                    }
                                                    while (i7 < 6) {
                                                    }
                                                    if (z3) {
                                                    }
                                                    if (iNextSequenceAction >= 0) {
                                                    }
                                                    if (z30) {
                                                    }
                                                }
                                                str13 = str4;
                                                str14 = str8;
                                                if (str12.equals("DIG")) {
                                                }
                                                str15 = str12;
                                                long j92 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                                                if (!z20) {
                                                    f10 = f69;
                                                    str16 = str14;
                                                    str17 = str15;
                                                }
                                                if (str17.equals("SEEK")) {
                                                    this.minimapReturning = false;
                                                    this.minimapArrivalConfirmations = 0;
                                                    this.minimapRecoveryBaseTargetDistance = Float.NaN;
                                                    this.randomMovePending = false;
                                                    this.minimapMovePending = false;
                                                }
                                                if (z18) {
                                                }
                                                if (z41) {
                                                }
                                                boolean z552 = z18;
                                                if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                                                }
                                                if (z15) {
                                                }
                                                if (z11) {
                                                }
                                                if (str17.equals("SEEK")) {
                                                    this.prefs.edit().putFloat("miningIgnoredMineX", f68).putFloat("miningIgnoredMineY", f10).putLong("miningIgnoreUntil", 20000 + jCurrentTimeMillis).putString(str11, "DIG").putLong("miningPhaseAt", jCurrentTimeMillis).putString(str13, "MINE REACHED · WAITING FOR PICKAXE").apply();
                                                    str17 = "DIG";
                                                }
                                                if (z552) {
                                                }
                                                if (!z58) {
                                                }
                                                if (!z23) {
                                                    builder3 = builder2;
                                                    if (z23) {
                                                        z24 = z22;
                                                        str18 = str57;
                                                    }
                                                }
                                                if (!z21) {
                                                    builder4 = builder3;
                                                    str19 = str18;
                                                    this.navigateStationarySince = 0L;
                                                    this.navigateStationaryY = Float.NaN;
                                                    this.navigateStationaryX = Float.NaN;
                                                    z25 = false;
                                                }
                                                if (z21) {
                                                }
                                                float fHypot422 = (float) Math.hypot((f58 - this.randomStartX) * f60, (fClamp2 - this.randomStartY) * f62);
                                                fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax5) / 100.0f);
                                                if (z41) {
                                                }
                                                if (z21) {
                                                }
                                                str21 = str5;
                                                String string422 = this.prefs.getString(str13, str21);
                                                boolean zEquals22 = string422.equals("RETURNING TOWARD MINIMAP TARGET");
                                                if (this.routeStallRecovery) {
                                                }
                                                if (this.lostTargetReturning) {
                                                }
                                                if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                                                }
                                                if (z3) {
                                                }
                                                if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                                                }
                                                if (z41) {
                                                }
                                                if (z41) {
                                                }
                                                if (z3) {
                                                }
                                                while (i7 < 6) {
                                                }
                                                if (z3) {
                                                }
                                                if (iNextSequenceAction >= 0) {
                                                }
                                                if (z30) {
                                                }
                                            } else {
                                                f8 = f56;
                                            }
                                            if (z18) {
                                            }
                                            if (z17) {
                                            }
                                            if (z19) {
                                            }
                                            if (z18) {
                                            }
                                            str13 = str4;
                                            str14 = str8;
                                            if (str12.equals("DIG")) {
                                            }
                                            str15 = str12;
                                            long j922 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                                            if (!z20) {
                                            }
                                            if (str17.equals("SEEK")) {
                                            }
                                            if (z18) {
                                            }
                                            if (z41) {
                                            }
                                            boolean z5522 = z18;
                                            if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                                            }
                                            if (z15) {
                                            }
                                            if (z11) {
                                            }
                                            if (str17.equals("SEEK")) {
                                            }
                                            if (z5522) {
                                            }
                                            if (!z58) {
                                            }
                                            if (!z23) {
                                            }
                                            if (!z21) {
                                            }
                                            if (z21) {
                                            }
                                            float fHypot4222 = (float) Math.hypot((f58 - this.randomStartX) * f60, (fClamp2 - this.randomStartY) * f62);
                                            fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax5) / 100.0f);
                                            if (z41) {
                                            }
                                            if (z21) {
                                            }
                                            str21 = str5;
                                            String string4222 = this.prefs.getString(str13, str21);
                                            boolean zEquals222 = string4222.equals("RETURNING TOWARD MINIMAP TARGET");
                                            if (this.routeStallRecovery) {
                                            }
                                            if (this.lostTargetReturning) {
                                            }
                                            if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                                            }
                                            if (z3) {
                                            }
                                            if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                                            }
                                            if (z41) {
                                            }
                                            if (z41) {
                                            }
                                            if (z3) {
                                            }
                                            while (i7 < 6) {
                                            }
                                            if (z3) {
                                            }
                                            if (iNextSequenceAction >= 0) {
                                            }
                                            if (z30) {
                                            }
                                        }
                                        float f682 = this.prefs.getFloat("mineX", f56);
                                        float f692 = this.prefs.getFloat("mineY", f57);
                                        z17 = z51;
                                        f7 = f6;
                                        float fClamp52 = clamp((f682 - fMiniPct) / fMax3, 0.0f, 1.0f);
                                        float fClamp62 = clamp((f692 - fMiniPct2) / fMax4, 0.0f, 1.0f);
                                        fHypot2 = (float) Math.hypot(((f682 - f56) * f59) / 100.0f, ((f692 - f57) * f61) / 100.0f);
                                        float f702 = (fClamp52 - f58) * f60;
                                        float f712 = (fClamp62 - fClamp2) * f62;
                                        float fHypot32 = (float) Math.hypot(f702, f712);
                                        if (this.prefs.getBoolean("autoMining", false)) {
                                        }
                                        if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
                                        }
                                        if (z18) {
                                        }
                                        if (z17) {
                                        }
                                        if (z19) {
                                        }
                                        if (z18) {
                                        }
                                        str13 = str4;
                                        str14 = str8;
                                        if (str12.equals("DIG")) {
                                        }
                                        str15 = str12;
                                        long j9222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                                        if (!z20) {
                                        }
                                        if (str17.equals("SEEK")) {
                                        }
                                        if (z18) {
                                        }
                                        if (z41) {
                                        }
                                        boolean z55222 = z18;
                                        if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                                        }
                                        if (z15) {
                                        }
                                        if (z11) {
                                        }
                                        if (str17.equals("SEEK")) {
                                        }
                                        if (z55222) {
                                        }
                                        if (!z58) {
                                        }
                                        if (!z23) {
                                        }
                                        if (!z21) {
                                        }
                                        if (z21) {
                                        }
                                        float fHypot42222 = (float) Math.hypot((f58 - this.randomStartX) * f60, (fClamp2 - this.randomStartY) * f62);
                                        fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax5) / 100.0f);
                                        if (z41) {
                                        }
                                        if (z21) {
                                        }
                                        str21 = str5;
                                        String string42222 = this.prefs.getString(str13, str21);
                                        boolean zEquals2222 = string42222.equals("RETURNING TOWARD MINIMAP TARGET");
                                        if (this.routeStallRecovery) {
                                        }
                                        if (this.lostTargetReturning) {
                                        }
                                        if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                                        }
                                        if (z3) {
                                        }
                                        if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                                        }
                                        if (z41) {
                                        }
                                        if (z41) {
                                        }
                                        if (z3) {
                                        }
                                        while (i7 < 6) {
                                        }
                                        if (z3) {
                                        }
                                        if (iNextSequenceAction >= 0) {
                                        }
                                        if (z30) {
                                        }
                                    }
                                }
                                f = 0.0f;
                                f2 = 1.0f;
                                fClamp = clamp(f4, 0.0f, 1.0f);
                                str8 = str7;
                                float f582 = fClamp;
                                if (!z14) {
                                }
                                float fClamp22 = clamp(f5, f, f2);
                                float fClamp32 = clamp((f56 - fMiniPct) / fMax3, f, f2);
                                float fClamp42 = clamp((f57 - fMiniPct2) / fMax4, f, f2);
                                int i322 = i4;
                                float f592 = i322;
                                float f602 = (fMax3 * f592) / 100.0f;
                                String str582 = str;
                                int i332 = i3;
                                float f612 = i332;
                                int i342 = i332;
                                float f622 = (fMax4 * f612) / 100.0f;
                                float f632 = f592 * 0.5f;
                                float f642 = f612 * 0.5f;
                                z16 = z50;
                                float fMax52 = Math.max(1.0f, Math.min(f602, f622));
                                fHypot = (float) Math.hypot(((f56 - (fMiniPct + (f582 * fMax3))) * f592) / 100.0f, ((f57 - (fMiniPct2 + (fClamp22 * fMax4))) * f612) / 100.0f);
                                float fMax62 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax52) / 100.0f);
                                float f652 = 0.025f * fMax52;
                                float fMax72 = Math.max(1.0f, fMax62 - Math.max(dp(4.0f), f652));
                                float fMax82 = Math.max(1.0f, Math.min(fMax62 * 0.75f, Math.max(dp(8.0f), fMax52 * 0.16f)));
                                float f662 = 0.2f * fMax62;
                                float f672 = fMax52 * 0.06f;
                                float fMax92 = Math.max(dp(6.0f), Math.min(f662, f672));
                                String string32 = this.prefs.getString("miningPhase", "IDLE");
                                if (this.prefs.getBoolean("mineFound", false)) {
                                }
                                float f6822 = this.prefs.getFloat("mineX", f56);
                                float f6922 = this.prefs.getFloat("mineY", f57);
                                z17 = z51;
                                f7 = f6;
                                float fClamp522 = clamp((f6822 - fMiniPct) / fMax3, 0.0f, 1.0f);
                                float fClamp622 = clamp((f6922 - fMiniPct2) / fMax4, 0.0f, 1.0f);
                                fHypot2 = (float) Math.hypot(((f6822 - f56) * f592) / 100.0f, ((f6922 - f57) * f612) / 100.0f);
                                float f7022 = (fClamp522 - f582) * f602;
                                float f7122 = (fClamp622 - fClamp22) * f622;
                                float fHypot322 = (float) Math.hypot(f7022, f7122);
                                if (this.prefs.getBoolean("autoMining", false)) {
                                }
                                if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
                                }
                                if (z18) {
                                }
                                if (z17) {
                                }
                                if (z19) {
                                }
                                if (z18) {
                                }
                                str13 = str4;
                                str14 = str8;
                                if (str12.equals("DIG")) {
                                }
                                str15 = str12;
                                long j92222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                                if (!z20) {
                                }
                                if (str17.equals("SEEK")) {
                                }
                                if (z18) {
                                }
                                if (z41) {
                                }
                                boolean z552222 = z18;
                                if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                                }
                                if (z15) {
                                }
                                if (z11) {
                                }
                                if (str17.equals("SEEK")) {
                                }
                                if (z552222) {
                                }
                                if (!z58) {
                                }
                                if (!z23) {
                                }
                                if (!z21) {
                                }
                                if (z21) {
                                }
                                float fHypot422222 = (float) Math.hypot((f582 - this.randomStartX) * f602, (fClamp22 - this.randomStartY) * f622);
                                fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax52) / 100.0f);
                                if (z41) {
                                }
                                if (z21) {
                                }
                                str21 = str5;
                                String string422222 = this.prefs.getString(str13, str21);
                                boolean zEquals22222 = string422222.equals("RETURNING TOWARD MINIMAP TARGET");
                                if (this.routeStallRecovery) {
                                }
                                if (this.lostTargetReturning) {
                                }
                                if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                                }
                                if (z3) {
                                }
                                if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                                }
                                if (z41) {
                                }
                                if (z41) {
                                }
                                if (z3) {
                                }
                                while (i7 < 6) {
                                }
                                if (z3) {
                                }
                                if (iNextSequenceAction >= 0) {
                                }
                                if (z30) {
                                }
                            } else {
                                z13 = z8;
                            }
                            if (z14) {
                            }
                            f = 0.0f;
                            f2 = 1.0f;
                            fClamp = clamp(f4, 0.0f, 1.0f);
                            str8 = str7;
                            float f5822 = fClamp;
                            if (!z14) {
                            }
                            float fClamp222 = clamp(f5, f, f2);
                            float fClamp322 = clamp((f56 - fMiniPct) / fMax3, f, f2);
                            float fClamp422 = clamp((f57 - fMiniPct2) / fMax4, f, f2);
                            int i3222 = i4;
                            float f5922 = i3222;
                            float f6022 = (fMax3 * f5922) / 100.0f;
                            String str5822 = str;
                            int i3322 = i3;
                            float f6122 = i3322;
                            int i3422 = i3322;
                            float f6222 = (fMax4 * f6122) / 100.0f;
                            float f6322 = f5922 * 0.5f;
                            float f6422 = f6122 * 0.5f;
                            z16 = z50;
                            float fMax522 = Math.max(1.0f, Math.min(f6022, f6222));
                            fHypot = (float) Math.hypot(((f56 - (fMiniPct + (f5822 * fMax3))) * f5922) / 100.0f, ((f57 - (fMiniPct2 + (fClamp222 * fMax4))) * f6122) / 100.0f);
                            float fMax622 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax522) / 100.0f);
                            float f6522 = 0.025f * fMax522;
                            float fMax722 = Math.max(1.0f, fMax622 - Math.max(dp(4.0f), f6522));
                            float fMax822 = Math.max(1.0f, Math.min(fMax622 * 0.75f, Math.max(dp(8.0f), fMax522 * 0.16f)));
                            float f6622 = 0.2f * fMax622;
                            float f6722 = fMax522 * 0.06f;
                            float fMax922 = Math.max(dp(6.0f), Math.min(f6622, f6722));
                            String string322 = this.prefs.getString("miningPhase", "IDLE");
                            if (this.prefs.getBoolean("mineFound", false)) {
                            }
                            float f68222 = this.prefs.getFloat("mineX", f56);
                            float f69222 = this.prefs.getFloat("mineY", f57);
                            z17 = z51;
                            f7 = f6;
                            float fClamp5222 = clamp((f68222 - fMiniPct) / fMax3, 0.0f, 1.0f);
                            float fClamp6222 = clamp((f69222 - fMiniPct2) / fMax4, 0.0f, 1.0f);
                            fHypot2 = (float) Math.hypot(((f68222 - f56) * f5922) / 100.0f, ((f69222 - f57) * f6122) / 100.0f);
                            float f70222 = (fClamp5222 - f5822) * f6022;
                            float f71222 = (fClamp6222 - fClamp222) * f6222;
                            float fHypot3222 = (float) Math.hypot(f70222, f71222);
                            if (this.prefs.getBoolean("autoMining", false)) {
                            }
                            if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
                            }
                            if (z18) {
                            }
                            if (z17) {
                            }
                            if (z19) {
                            }
                            if (z18) {
                            }
                            str13 = str4;
                            str14 = str8;
                            if (str12.equals("DIG")) {
                            }
                            str15 = str12;
                            long j922222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                            if (!z20) {
                            }
                            if (str17.equals("SEEK")) {
                            }
                            if (z18) {
                            }
                            if (z41) {
                            }
                            boolean z5522222 = z18;
                            if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                            }
                            if (z15) {
                            }
                            if (z11) {
                            }
                            if (str17.equals("SEEK")) {
                            }
                            if (z5522222) {
                            }
                            if (!z58) {
                            }
                            if (!z23) {
                            }
                            if (!z21) {
                            }
                            if (z21) {
                            }
                            float fHypot4222222 = (float) Math.hypot((f5822 - this.randomStartX) * f6022, (fClamp222 - this.randomStartY) * f6222);
                            fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax522) / 100.0f);
                            if (z41) {
                            }
                            if (z21) {
                            }
                            str21 = str5;
                            String string4222222 = this.prefs.getString(str13, str21);
                            boolean zEquals222222 = string4222222.equals("RETURNING TOWARD MINIMAP TARGET");
                            if (this.routeStallRecovery) {
                            }
                            if (this.lostTargetReturning) {
                            }
                            if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                            }
                            if (z3) {
                            }
                            if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                            }
                            if (z41) {
                            }
                            if (z41) {
                            }
                            if (z3) {
                            }
                            while (i7 < 6) {
                            }
                            if (z3) {
                            }
                            if (iNextSequenceAction >= 0) {
                            }
                            if (z30) {
                            }
                        } else {
                            z11 = z47;
                            builder2 = builder;
                        }
                        z12 = this.prefs.getBoolean("returnPlayerAnchorSet", false);
                        if (z41) {
                            z13 = z8;
                            if (this.prefs.getBoolean("returnUsePlayerAnchor", true)) {
                            }
                        }
                        if (z14) {
                        }
                        f = 0.0f;
                        f2 = 1.0f;
                        fClamp = clamp(f4, 0.0f, 1.0f);
                        str8 = str7;
                        float f58222 = fClamp;
                        if (!z14) {
                        }
                        float fClamp2222 = clamp(f5, f, f2);
                        float fClamp3222 = clamp((f56 - fMiniPct) / fMax3, f, f2);
                        float fClamp4222 = clamp((f57 - fMiniPct2) / fMax4, f, f2);
                        int i32222 = i4;
                        float f59222 = i32222;
                        float f60222 = (fMax3 * f59222) / 100.0f;
                        String str58222 = str;
                        int i33222 = i3;
                        float f61222 = i33222;
                        int i34222 = i33222;
                        float f62222 = (fMax4 * f61222) / 100.0f;
                        float f63222 = f59222 * 0.5f;
                        float f64222 = f61222 * 0.5f;
                        z16 = z50;
                        float fMax5222 = Math.max(1.0f, Math.min(f60222, f62222));
                        fHypot = (float) Math.hypot(((f56 - (fMiniPct + (f58222 * fMax3))) * f59222) / 100.0f, ((f57 - (fMiniPct2 + (fClamp2222 * fMax4))) * f61222) / 100.0f);
                        float fMax6222 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax5222) / 100.0f);
                        float f65222 = 0.025f * fMax5222;
                        float fMax7222 = Math.max(1.0f, fMax6222 - Math.max(dp(4.0f), f65222));
                        float fMax8222 = Math.max(1.0f, Math.min(fMax6222 * 0.75f, Math.max(dp(8.0f), fMax5222 * 0.16f)));
                        float f66222 = 0.2f * fMax6222;
                        float f67222 = fMax5222 * 0.06f;
                        float fMax9222 = Math.max(dp(6.0f), Math.min(f66222, f67222));
                        String string3222 = this.prefs.getString("miningPhase", "IDLE");
                        if (this.prefs.getBoolean("mineFound", false)) {
                        }
                        float f682222 = this.prefs.getFloat("mineX", f56);
                        float f692222 = this.prefs.getFloat("mineY", f57);
                        z17 = z51;
                        f7 = f6;
                        float fClamp52222 = clamp((f682222 - fMiniPct) / fMax3, 0.0f, 1.0f);
                        float fClamp62222 = clamp((f692222 - fMiniPct2) / fMax4, 0.0f, 1.0f);
                        fHypot2 = (float) Math.hypot(((f682222 - f56) * f59222) / 100.0f, ((f692222 - f57) * f61222) / 100.0f);
                        float f702222 = (fClamp52222 - f58222) * f60222;
                        float f712222 = (fClamp62222 - fClamp2222) * f62222;
                        float fHypot32222 = (float) Math.hypot(f702222, f712222);
                        if (this.prefs.getBoolean("autoMining", false)) {
                        }
                        if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
                        }
                        if (z18) {
                        }
                        if (z17) {
                        }
                        if (z19) {
                        }
                        if (z18) {
                        }
                        str13 = str4;
                        str14 = str8;
                        if (str12.equals("DIG")) {
                        }
                        str15 = str12;
                        long j9222222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                        if (!z20) {
                        }
                        if (str17.equals("SEEK")) {
                        }
                        if (z18) {
                        }
                        if (z41) {
                        }
                        boolean z55222222 = z18;
                        if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                        }
                        if (z15) {
                        }
                        if (z11) {
                        }
                        if (str17.equals("SEEK")) {
                        }
                        if (z55222222) {
                        }
                        if (!z58) {
                        }
                        if (!z23) {
                        }
                        if (!z21) {
                        }
                        if (z21) {
                        }
                        float fHypot42222222 = (float) Math.hypot((f58222 - this.randomStartX) * f60222, (fClamp2222 - this.randomStartY) * f62222);
                        fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax5222) / 100.0f);
                        if (z41) {
                        }
                        if (z21) {
                        }
                        str21 = str5;
                        String string42222222 = this.prefs.getString(str13, str21);
                        boolean zEquals2222222 = string42222222.equals("RETURNING TOWARD MINIMAP TARGET");
                        if (this.routeStallRecovery) {
                        }
                        if (this.lostTargetReturning) {
                        }
                        if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                        }
                        if (z3) {
                        }
                        if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                        }
                        if (z41) {
                        }
                        if (z41) {
                        }
                        if (z3) {
                        }
                        while (i7 < 6) {
                        }
                        if (z3) {
                        }
                        if (iNextSequenceAction >= 0) {
                        }
                        if (z30) {
                        }
                    }
                    float fMiniPct3 = miniPct("miniX", "76");
                    float fMiniPct22 = miniPct("miniY", "0");
                    float fMax32 = Math.max(1.0f, miniPct("miniW", "15.3"));
                    float fMax42 = Math.max(1.0f, miniPct("miniH", "21"));
                    boolean z492 = z45;
                    float f562 = this.prefs.getFloat("returnTargetX", 50.0f);
                    float f572 = this.prefs.getFloat("returnTargetY", 50.0f);
                    if (z) {
                    }
                    z12 = this.prefs.getBoolean("returnPlayerAnchorSet", false);
                    if (z41) {
                    }
                    if (z14) {
                    }
                    f = 0.0f;
                    f2 = 1.0f;
                    fClamp = clamp(f4, 0.0f, 1.0f);
                    str8 = str7;
                    float f582222 = fClamp;
                    if (!z14) {
                    }
                    float fClamp22222 = clamp(f5, f, f2);
                    float fClamp32222 = clamp((f562 - fMiniPct3) / fMax32, f, f2);
                    float fClamp42222 = clamp((f572 - fMiniPct22) / fMax42, f, f2);
                    int i322222 = i4;
                    float f592222 = i322222;
                    float f602222 = (fMax32 * f592222) / 100.0f;
                    String str582222 = str;
                    int i332222 = i3;
                    float f612222 = i332222;
                    int i342222 = i332222;
                    float f622222 = (fMax42 * f612222) / 100.0f;
                    float f632222 = f592222 * 0.5f;
                    float f642222 = f612222 * 0.5f;
                    z16 = z50;
                    float fMax52222 = Math.max(1.0f, Math.min(f602222, f622222));
                    fHypot = (float) Math.hypot(((f562 - (fMiniPct3 + (f582222 * fMax32))) * f592222) / 100.0f, ((f572 - (fMiniPct22 + (fClamp22222 * fMax42))) * f612222) / 100.0f);
                    float fMax62222 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax52222) / 100.0f);
                    float f652222 = 0.025f * fMax52222;
                    float fMax72222 = Math.max(1.0f, fMax62222 - Math.max(dp(4.0f), f652222));
                    float fMax82222 = Math.max(1.0f, Math.min(fMax62222 * 0.75f, Math.max(dp(8.0f), fMax52222 * 0.16f)));
                    float f662222 = 0.2f * fMax62222;
                    float f672222 = fMax52222 * 0.06f;
                    float fMax92222 = Math.max(dp(6.0f), Math.min(f662222, f672222));
                    String string32222 = this.prefs.getString("miningPhase", "IDLE");
                    if (this.prefs.getBoolean("mineFound", false)) {
                    }
                    float f6822222 = this.prefs.getFloat("mineX", f562);
                    float f6922222 = this.prefs.getFloat("mineY", f572);
                    z17 = z51;
                    f7 = f6;
                    float fClamp522222 = clamp((f6822222 - fMiniPct3) / fMax32, 0.0f, 1.0f);
                    float fClamp622222 = clamp((f6922222 - fMiniPct22) / fMax42, 0.0f, 1.0f);
                    fHypot2 = (float) Math.hypot(((f6822222 - f562) * f592222) / 100.0f, ((f6922222 - f572) * f612222) / 100.0f);
                    float f7022222 = (fClamp522222 - f582222) * f602222;
                    float f7122222 = (fClamp622222 - fClamp22222) * f622222;
                    float fHypot322222 = (float) Math.hypot(f7022222, f7122222);
                    if (this.prefs.getBoolean("autoMining", false)) {
                    }
                    if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
                    }
                    if (z18) {
                    }
                    if (z17) {
                    }
                    if (z19) {
                    }
                    if (z18) {
                    }
                    str13 = str4;
                    str14 = str8;
                    if (str12.equals("DIG")) {
                    }
                    str15 = str12;
                    long j92222222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                    if (!z20) {
                    }
                    if (str17.equals("SEEK")) {
                    }
                    if (z18) {
                    }
                    if (z41) {
                    }
                    boolean z552222222 = z18;
                    if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                    }
                    if (z15) {
                    }
                    if (z11) {
                    }
                    if (str17.equals("SEEK")) {
                    }
                    if (z552222222) {
                    }
                    if (!z58) {
                    }
                    if (!z23) {
                    }
                    if (!z21) {
                    }
                    if (z21) {
                    }
                    float fHypot422222222 = (float) Math.hypot((f582222 - this.randomStartX) * f602222, (fClamp22222 - this.randomStartY) * f622222);
                    fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax52222) / 100.0f);
                    if (z41) {
                    }
                    if (z21) {
                    }
                    str21 = str5;
                    String string422222222 = this.prefs.getString(str13, str21);
                    boolean zEquals22222222 = string422222222.equals("RETURNING TOWARD MINIMAP TARGET");
                    if (this.routeStallRecovery) {
                    }
                    if (this.lostTargetReturning) {
                    }
                    if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                    }
                    if (z3) {
                    }
                    if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                    }
                    if (z41) {
                    }
                    if (z41) {
                    }
                    if (z3) {
                    }
                    while (i7 < 6) {
                    }
                    if (z3) {
                    }
                    if (iNextSequenceAction >= 0) {
                    }
                    if (z30) {
                    }
                } else {
                    i4 = i;
                    str7 = str6;
                }
                if (z8) {
                }
                boolean z482 = z6;
                if (this.prefs.getBoolean("returnNavigateFound", false)) {
                }
                float fMiniPct32 = miniPct("miniX", "76");
                float fMiniPct222 = miniPct("miniY", "0");
                float fMax322 = Math.max(1.0f, miniPct("miniW", "15.3"));
                float fMax422 = Math.max(1.0f, miniPct("miniH", "21"));
                boolean z4922 = z45;
                float f5622 = this.prefs.getFloat("returnTargetX", 50.0f);
                float f5722 = this.prefs.getFloat("returnTargetY", 50.0f);
                if (z) {
                }
                z12 = this.prefs.getBoolean("returnPlayerAnchorSet", false);
                if (z41) {
                }
                if (z14) {
                }
                f = 0.0f;
                f2 = 1.0f;
                fClamp = clamp(f4, 0.0f, 1.0f);
                str8 = str7;
                float f5822222 = fClamp;
                if (!z14) {
                }
                float fClamp222222 = clamp(f5, f, f2);
                float fClamp322222 = clamp((f5622 - fMiniPct32) / fMax322, f, f2);
                float fClamp422222 = clamp((f5722 - fMiniPct222) / fMax422, f, f2);
                int i3222222 = i4;
                float f5922222 = i3222222;
                float f6022222 = (fMax322 * f5922222) / 100.0f;
                String str5822222 = str;
                int i3322222 = i3;
                float f6122222 = i3322222;
                int i3422222 = i3322222;
                float f6222222 = (fMax422 * f6122222) / 100.0f;
                float f6322222 = f5922222 * 0.5f;
                float f6422222 = f6122222 * 0.5f;
                z16 = z50;
                float fMax522222 = Math.max(1.0f, Math.min(f6022222, f6222222));
                fHypot = (float) Math.hypot(((f5622 - (fMiniPct32 + (f5822222 * fMax322))) * f5922222) / 100.0f, ((f5722 - (fMiniPct222 + (fClamp222222 * fMax422))) * f6122222) / 100.0f);
                float fMax622222 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax522222) / 100.0f);
                float f6522222 = 0.025f * fMax522222;
                float fMax722222 = Math.max(1.0f, fMax622222 - Math.max(dp(4.0f), f6522222));
                float fMax822222 = Math.max(1.0f, Math.min(fMax622222 * 0.75f, Math.max(dp(8.0f), fMax522222 * 0.16f)));
                float f6622222 = 0.2f * fMax622222;
                float f6722222 = fMax522222 * 0.06f;
                float fMax922222 = Math.max(dp(6.0f), Math.min(f6622222, f6722222));
                String string322222 = this.prefs.getString("miningPhase", "IDLE");
                if (this.prefs.getBoolean("mineFound", false)) {
                }
                float f68222222 = this.prefs.getFloat("mineX", f5622);
                float f69222222 = this.prefs.getFloat("mineY", f5722);
                z17 = z51;
                f7 = f6;
                float fClamp5222222 = clamp((f68222222 - fMiniPct32) / fMax322, 0.0f, 1.0f);
                float fClamp6222222 = clamp((f69222222 - fMiniPct222) / fMax422, 0.0f, 1.0f);
                fHypot2 = (float) Math.hypot(((f68222222 - f5622) * f5922222) / 100.0f, ((f69222222 - f5722) * f6122222) / 100.0f);
                float f70222222 = (fClamp5222222 - f5822222) * f6022222;
                float f71222222 = (fClamp6222222 - fClamp222222) * f6222222;
                float fHypot3222222 = (float) Math.hypot(f70222222, f71222222);
                if (this.prefs.getBoolean("autoMining", false)) {
                }
                if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
                }
                if (z18) {
                }
                if (z17) {
                }
                if (z19) {
                }
                if (z18) {
                }
                str13 = str4;
                str14 = str8;
                if (str12.equals("DIG")) {
                }
                str15 = str12;
                long j922222222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
                if (!z20) {
                }
                if (str17.equals("SEEK")) {
                }
                if (z18) {
                }
                if (z41) {
                }
                boolean z5522222222 = z18;
                if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
                }
                if (z15) {
                }
                if (z11) {
                }
                if (str17.equals("SEEK")) {
                }
                if (z5522222222) {
                }
                if (!z58) {
                }
                if (!z23) {
                }
                if (!z21) {
                }
                if (z21) {
                }
                float fHypot4222222222 = (float) Math.hypot((f5822222 - this.randomStartX) * f6022222, (fClamp222222 - this.randomStartY) * f6222222);
                fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax522222) / 100.0f);
                if (z41) {
                }
                if (z21) {
                }
                str21 = str5;
                String string4222222222 = this.prefs.getString(str13, str21);
                boolean zEquals222222222 = string4222222222.equals("RETURNING TOWARD MINIMAP TARGET");
                if (this.routeStallRecovery) {
                }
                if (this.lostTargetReturning) {
                }
                if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
                }
                if (z3) {
                }
                if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
                }
                if (z41) {
                }
                if (z41) {
                }
                if (z3) {
                }
                while (i7 < 6) {
                }
                if (z3) {
                }
                if (iNextSequenceAction >= 0) {
                }
                if (z30) {
                }
            }
            if (z8) {
            }
            if (this.minimapReturning) {
            }
            if (z8) {
            }
            boolean z4822 = z6;
            if (this.prefs.getBoolean("returnNavigateFound", false)) {
            }
            float fMiniPct322 = miniPct("miniX", "76");
            float fMiniPct2222 = miniPct("miniY", "0");
            float fMax3222 = Math.max(1.0f, miniPct("miniW", "15.3"));
            float fMax4222 = Math.max(1.0f, miniPct("miniH", "21"));
            boolean z49222 = z45;
            float f56222 = this.prefs.getFloat("returnTargetX", 50.0f);
            float f57222 = this.prefs.getFloat("returnTargetY", 50.0f);
            if (z) {
            }
            z12 = this.prefs.getBoolean("returnPlayerAnchorSet", false);
            if (z41) {
            }
            if (z14) {
            }
            f = 0.0f;
            f2 = 1.0f;
            fClamp = clamp(f4, 0.0f, 1.0f);
            str8 = str7;
            float f58222222 = fClamp;
            if (!z14) {
            }
            float fClamp2222222 = clamp(f5, f, f2);
            float fClamp3222222 = clamp((f56222 - fMiniPct322) / fMax3222, f, f2);
            float fClamp4222222 = clamp((f57222 - fMiniPct2222) / fMax4222, f, f2);
            int i32222222 = i4;
            float f59222222 = i32222222;
            float f60222222 = (fMax3222 * f59222222) / 100.0f;
            String str58222222 = str;
            int i33222222 = i3;
            float f61222222 = i33222222;
            int i34222222 = i33222222;
            float f62222222 = (fMax4222 * f61222222) / 100.0f;
            float f63222222 = f59222222 * 0.5f;
            float f64222222 = f61222222 * 0.5f;
            z16 = z50;
            float fMax5222222 = Math.max(1.0f, Math.min(f60222222, f62222222));
            fHypot = (float) Math.hypot(((f56222 - (fMiniPct322 + (f58222222 * fMax3222))) * f59222222) / 100.0f, ((f57222 - (fMiniPct2222 + (fClamp2222222 * fMax4222))) * f61222222) / 100.0f);
            float fMax6222222 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax5222222) / 100.0f);
            float f65222222 = 0.025f * fMax5222222;
            float fMax7222222 = Math.max(1.0f, fMax6222222 - Math.max(dp(4.0f), f65222222));
            float fMax8222222 = Math.max(1.0f, Math.min(fMax6222222 * 0.75f, Math.max(dp(8.0f), fMax5222222 * 0.16f)));
            float f66222222 = 0.2f * fMax6222222;
            float f67222222 = fMax5222222 * 0.06f;
            float fMax9222222 = Math.max(dp(6.0f), Math.min(f66222222, f67222222));
            String string3222222 = this.prefs.getString("miningPhase", "IDLE");
            if (this.prefs.getBoolean("mineFound", false)) {
            }
            float f682222222 = this.prefs.getFloat("mineX", f56222);
            float f692222222 = this.prefs.getFloat("mineY", f57222);
            z17 = z51;
            f7 = f6;
            float fClamp52222222 = clamp((f682222222 - fMiniPct322) / fMax3222, 0.0f, 1.0f);
            float fClamp62222222 = clamp((f692222222 - fMiniPct2222) / fMax4222, 0.0f, 1.0f);
            fHypot2 = (float) Math.hypot(((f682222222 - f56222) * f59222222) / 100.0f, ((f692222222 - f57222) * f61222222) / 100.0f);
            float f702222222 = (fClamp52222222 - f58222222) * f60222222;
            float f712222222 = (fClamp62222222 - fClamp2222222) * f62222222;
            float fHypot32222222 = (float) Math.hypot(f702222222, f712222222);
            if (this.prefs.getBoolean("autoMining", false)) {
            }
            if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
            }
            if (z18) {
            }
            if (z17) {
            }
            if (z19) {
            }
            if (z18) {
            }
            str13 = str4;
            str14 = str8;
            if (str12.equals("DIG")) {
            }
            str15 = str12;
            long j9222222222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
            if (!z20) {
            }
            if (str17.equals("SEEK")) {
            }
            if (z18) {
            }
            if (z41) {
            }
            boolean z55222222222 = z18;
            if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
            }
            if (z15) {
            }
            if (z11) {
            }
            if (str17.equals("SEEK")) {
            }
            if (z55222222222) {
            }
            if (!z58) {
            }
            if (!z23) {
            }
            if (!z21) {
            }
            if (z21) {
            }
            float fHypot42222222222 = (float) Math.hypot((f58222222 - this.randomStartX) * f60222222, (fClamp2222222 - this.randomStartY) * f62222222);
            fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax5222222) / 100.0f);
            if (z41) {
            }
            if (z21) {
            }
            str21 = str5;
            String string42222222222 = this.prefs.getString(str13, str21);
            boolean zEquals2222222222 = string42222222222.equals("RETURNING TOWARD MINIMAP TARGET");
            if (this.routeStallRecovery) {
            }
            if (this.lostTargetReturning) {
            }
            if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
            }
            if (z3) {
            }
            if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
            }
            if (z41) {
            }
            if (z41) {
            }
            if (z3) {
            }
            while (i7 < 6) {
            }
            if (z3) {
            }
            if (iNextSequenceAction >= 0) {
            }
            if (z30) {
            }
        } else {
            z2 = z39;
            z3 = z42;
            i3 = i2;
            str = "playerY";
            str2 = "playerX";
        }
        str3 = str56;
        z4 = false;
        boolean z442 = z4;
        String str572 = str3;
        long j82 = this.prefs.getLong("captureScanAt", 0L);
        if (j82 <= 0) {
        }
        if (this.prefs.getBoolean("monster", false)) {
        }
        if (z5) {
        }
        if (z5) {
            recordMonsterLocation(this.prefs.getFloat(str2, 0.5f), this.prefs.getFloat(str, 0.5f));
        }
        z7 = this.prefs.getBoolean("returnEnabled", false);
        if (this.prefs.getBoolean("returnTargetFound", false)) {
        }
        if (z8) {
        }
        if (this.minimapReturning) {
        }
        if (z8) {
        }
        boolean z48222 = z6;
        if (this.prefs.getBoolean("returnNavigateFound", false)) {
        }
        float fMiniPct3222 = miniPct("miniX", "76");
        float fMiniPct22222 = miniPct("miniY", "0");
        float fMax32222 = Math.max(1.0f, miniPct("miniW", "15.3"));
        float fMax42222 = Math.max(1.0f, miniPct("miniH", "21"));
        boolean z492222 = z45;
        float f562222 = this.prefs.getFloat("returnTargetX", 50.0f);
        float f572222 = this.prefs.getFloat("returnTargetY", 50.0f);
        if (z) {
        }
        z12 = this.prefs.getBoolean("returnPlayerAnchorSet", false);
        if (z41) {
        }
        if (z14) {
        }
        f = 0.0f;
        f2 = 1.0f;
        fClamp = clamp(f4, 0.0f, 1.0f);
        str8 = str7;
        float f582222222 = fClamp;
        if (!z14) {
        }
        float fClamp22222222 = clamp(f5, f, f2);
        float fClamp32222222 = clamp((f562222 - fMiniPct3222) / fMax32222, f, f2);
        float fClamp42222222 = clamp((f572222 - fMiniPct22222) / fMax42222, f, f2);
        int i322222222 = i4;
        float f592222222 = i322222222;
        float f602222222 = (fMax32222 * f592222222) / 100.0f;
        String str582222222 = str;
        int i332222222 = i3;
        float f612222222 = i332222222;
        int i342222222 = i332222222;
        float f622222222 = (fMax42222 * f612222222) / 100.0f;
        float f632222222 = f592222222 * 0.5f;
        float f642222222 = f612222222 * 0.5f;
        z16 = z50;
        float fMax52222222 = Math.max(1.0f, Math.min(f602222222, f622222222));
        fHypot = (float) Math.hypot(((f562222 - (fMiniPct3222 + (f582222222 * fMax32222))) * f592222222) / 100.0f, ((f572222 - (fMiniPct22222 + (fClamp22222222 * fMax42222))) * f612222222) / 100.0f);
        float fMax62222222 = Math.max(1.0f, (clamp(parse(this.prefs.getString("returnRadius", this.prefs.getString("minimapReturnRadius", "25")), 25.0f), 1.0f, 100.0f) * fMax52222222) / 100.0f);
        float f652222222 = 0.025f * fMax52222222;
        float fMax72222222 = Math.max(1.0f, fMax62222222 - Math.max(dp(4.0f), f652222222));
        float fMax82222222 = Math.max(1.0f, Math.min(fMax62222222 * 0.75f, Math.max(dp(8.0f), fMax52222222 * 0.16f)));
        float f662222222 = 0.2f * fMax62222222;
        float f672222222 = fMax52222222 * 0.06f;
        float fMax92222222 = Math.max(dp(6.0f), Math.min(f662222222, f672222222));
        String string32222222 = this.prefs.getString("miningPhase", "IDLE");
        if (this.prefs.getBoolean("mineFound", false)) {
        }
        float f6822222222 = this.prefs.getFloat("mineX", f562222);
        float f6922222222 = this.prefs.getFloat("mineY", f572222);
        z17 = z51;
        f7 = f6;
        float fClamp522222222 = clamp((f6822222222 - fMiniPct3222) / fMax32222, 0.0f, 1.0f);
        float fClamp622222222 = clamp((f6922222222 - fMiniPct22222) / fMax42222, 0.0f, 1.0f);
        fHypot2 = (float) Math.hypot(((f6822222222 - f562222) * f592222222) / 100.0f, ((f6922222222 - f572222) * f612222222) / 100.0f);
        float f7022222222 = (fClamp522222222 - f582222222) * f602222222;
        float f7122222222 = (fClamp622222222 - fClamp22222222) * f622222222;
        float fHypot322222222 = (float) Math.hypot(f7022222222, f7122222222);
        if (this.prefs.getBoolean("autoMining", false)) {
        }
        if (this.prefs.getLong("miningIgnoreUntil", 0L) > jCurrentTimeMillis) {
        }
        if (z18) {
        }
        if (z17) {
        }
        if (z19) {
        }
        if (z18) {
        }
        str13 = str4;
        str14 = str8;
        if (str12.equals("DIG")) {
        }
        str15 = str12;
        long j92222222222 = this.prefs.getLong("miningPhaseAt", jCurrentTimeMillis);
        if (!z20) {
        }
        if (str17.equals("SEEK")) {
        }
        if (z18) {
        }
        if (z41) {
        }
        boolean z552222222222 = z18;
        if (jCurrentTimeMillis - this.prefs.getLong("returnReferenceScanAt", 0L) < 1800) {
        }
        if (z15) {
        }
        if (z11) {
        }
        if (str17.equals("SEEK")) {
        }
        if (z552222222222) {
        }
        if (!z58) {
        }
        if (!z23) {
        }
        if (!z21) {
        }
        if (z21) {
        }
        float fHypot422222222222 = (float) Math.hypot((f582222222 - this.randomStartX) * f602222222, (fClamp22222222 - this.randomStartY) * f622222222);
        fMax = Math.max(1.0f, (clamp(parse(this.prefs.getString("randomRouteRadius", "25"), 25.0f), 1.0f, 100.0f) * fMax52222222) / 100.0f);
        if (z41) {
        }
        if (z21) {
        }
        str21 = str5;
        String string422222222222 = this.prefs.getString(str13, str21);
        boolean zEquals22222222222 = string422222222222.equals("RETURNING TOWARD MINIMAP TARGET");
        if (this.routeStallRecovery) {
        }
        if (this.lostTargetReturning) {
        }
        if (this.routeStallRecovery && z21 && !z13 && this.targetLastSeenThisRunAt > 0 && jCurrentTimeMillis - this.targetLastSeenThisRunAt >= 2800) {
        }
        if (z3) {
        }
        if (this.prefs.getLong("returnReferenceScanAt", 0L) <= this.minimapMoveStartScanAt) {
        }
        if (z41) {
        }
        if (z41) {
        }
        if (z3) {
        }
        while (i7 < 6) {
        }
        if (z3) {
        }
        if (iNextSequenceAction >= 0) {
        }
        if (z30) {
        }
    }

    private int nextRandomExploreDirection() {
        if (this.randomExploreDirectionBagIndex >= this.randomExploreDirectionBag.length) {
            for (int i = 0; i < this.randomExploreDirectionBag.length; i++) {
                this.randomExploreDirectionBag[i] = i;
            }
            for (int length = this.randomExploreDirectionBag.length - 1; length > 0; length--) {
                int iNextInt = this.movementRandom.nextInt(length + 1);
                int i2 = this.randomExploreDirectionBag[length];
                this.randomExploreDirectionBag[length] = this.randomExploreDirectionBag[iNextInt];
                this.randomExploreDirectionBag[iNextInt] = i2;
            }
            if (this.randomExploreDirectionBag[0] == this.lastRandomExploreDirection) {
                int iNextInt2 = this.movementRandom.nextInt(this.randomExploreDirectionBag.length - 1) + 1;
                int i3 = this.randomExploreDirectionBag[0];
                this.randomExploreDirectionBag[0] = this.randomExploreDirectionBag[iNextInt2];
                this.randomExploreDirectionBag[iNextInt2] = i3;
            }
            this.randomExploreDirectionBagIndex = 0;
        }
        int[] iArr = this.randomExploreDirectionBag;
        int i4 = this.randomExploreDirectionBagIndex;
        this.randomExploreDirectionBagIndex = i4 + 1;
        int i5 = iArr[i4];
        this.lastRandomExploreDirection = i5;
        return i5;
    }

    private int nextRandomDirectionIndex(float f, float f2) {
        int i;
        int length;
        if (this.randomDirectionBagIndex >= this.randomDirectionBag.length) {
            for (int i2 = 0; i2 < this.randomDirectionBag.length; i2++) {
                this.randomDirectionBag[i2] = i2;
            }
            for (int length2 = this.randomDirectionBag.length - 1; length2 > 0; length2--) {
                int iNextInt = this.movementRandom.nextInt(length2 + 1);
                int i3 = this.randomDirectionBag[length2];
                this.randomDirectionBag[length2] = this.randomDirectionBag[iNextInt];
                this.randomDirectionBag[iNextInt] = i3;
            }
            this.randomDirectionBagIndex = 0;
        }
        int iGridCell = gridCell(f);
        int iGridCell2 = gridCell(f2);
        int i4 = this.randomDirectionBagIndex;
        this.randomDirectionBagIndex = i4 + 1;
        this.edgeAvoidingMove = false;
        int[] iArr = new int[8];
        int i5 = Integer.MAX_VALUE;
        int i6 = 0;
        byte b = 2147483647;
        for (int i7 = 0; i7 < this.randomDirectionBag.length; i7++) {
            int i8 = this.randomDirectionBag[(i4 + i7) % this.randomDirectionBag.length];
            int iPredictedHeading = predictedHeading(i8);
            if (directionBlockedNear(iGridCell, iGridCell2, iPredictedHeading)) {
                this.edgeAvoidingMove = true;
            } else {
                byte b2 = this.visitedMoveCount[iGridCell2][iGridCell][iPredictedHeading];
                if (b2 < b) {
                    i6 = 0;
                    b = b2;
                }
                if (b2 == b) {
                    iArr[i6] = i8;
                    i6++;
                }
            }
        }
        if (i6 <= 0) {
            i = -1;
        } else {
            i = iArr[this.movementRandom.nextInt(i6)];
            int i9 = 0;
            while (true) {
                if (i9 >= this.randomDirectionBag.length) {
                    length = i4;
                    break;
                }
                int i10 = i4 + i9;
                if (this.randomDirectionBag[i10 % this.randomDirectionBag.length] == i) {
                    length = i10 % this.randomDirectionBag.length;
                    break;
                }
                i9++;
            }
            int i11 = this.randomDirectionBag[i4];
            this.randomDirectionBag[i4] = i;
            this.randomDirectionBag[length] = i11;
        }
        if (i < 0) {
            int[] iArr2 = new int[8];
            int i12 = 0;
            for (int i13 = 0; i13 < 8; i13++) {
                int iBlockedScoreNear = blockedScoreNear(iGridCell, iGridCell2, predictedHeading(i13));
                if (iBlockedScoreNear < i5) {
                    i12 = 0;
                    i5 = iBlockedScoreNear;
                }
                if (iBlockedScoreNear == i5) {
                    iArr2[i12] = i13;
                    i12++;
                }
            }
            i = iArr2[this.movementRandom.nextInt(Math.max(1, i12))];
            updateBlockedNeighborhood(iGridCell, iGridCell2, predictedHeading(i), false);
            if (this.prefs.getBoolean("learnMap", true)) {
                saveMapLearning();
            }
        }
        this.lastRandomDirectionIndex = i;
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String learningKey(String str) {
        return "learned_" + (this.prefs != null ? this.prefs.getString("macroMap", "Sw-Moonlit") : "Sw-Moonlit").replaceAll("[^A-Za-z0-9]", "_") + "_" + str;
    }

    private void loadMapLearning(String str) {
        int i;
        int iMax;
        int i2;
        int iMax2;
        this.loadedLearningMap = str;
        String string = this.prefs.getString(learningKey("edges"), "");
        int i3 = 0;
        for (int i4 = 0; i4 < EDGE_GRID_SIZE; i4++) {
            for (int i5 = 0; i5 < EDGE_GRID_SIZE; i5++) {
                int i6 = 0;
                while (i6 < 8) {
                    byte[] bArr = this.blockedMoveCount[i4][i5];
                    if (i3 < string.length()) {
                        i2 = i3 + 1;
                        iMax2 = Math.max(0, Math.min(3, string.charAt(i3) - '0'));
                    } else {
                        i2 = i3;
                        iMax2 = 0;
                    }
                    bArr[i6] = (byte) iMax2;
                    i6++;
                    i3 = i2;
                }
            }
        }
        String string2 = this.prefs.getString(learningKey("visited"), "");
        int i7 = 0;
        for (int i8 = 0; i8 < EDGE_GRID_SIZE; i8++) {
            for (int i9 = 0; i9 < EDGE_GRID_SIZE; i9++) {
                int i10 = 0;
                while (i10 < 8) {
                    byte[] bArr2 = this.visitedMoveCount[i8][i9];
                    if (i7 < string2.length()) {
                        i = i7 + 1;
                        iMax = Math.max(0, Math.min(9, string2.charAt(i7) - '0'));
                    } else {
                        i = i7;
                        iMax = 0;
                    }
                    bArr2[i10] = (byte) iMax;
                    i10++;
                    i7 = i;
                }
            }
        }
        String[] strArrSplit = this.prefs.getString(learningKey("headings"), "").split(",");
        for (int i11 = 0; i11 < 8; i11++) {
            this.learnedMoveHeading[i11] = false;
            int i12 = i11 * 2;
            int i13 = i12 + 1;
            if (strArrSplit.length > i13) {
                try {
                    this.learnedMoveHeadingX[i11] = Float.parseFloat(strArrSplit[i12]);
                    this.learnedMoveHeadingY[i11] = Float.parseFloat(strArrSplit[i13]);
                    this.learnedMoveHeading[i11] = Math.hypot((double) this.learnedMoveHeadingX[i11], (double) this.learnedMoveHeadingY[i11]) > 0.1d;
                } catch (Exception e) {
                }
            }
        }
        this.learningNextSpotAt = this.prefs.getLong("learningNextSpotAt", 0L);
    }

    private void saveMapLearning() {
        StringBuilder sb = new StringBuilder(1152);
        StringBuilder sb2 = new StringBuilder(1152);
        StringBuilder sb3 = new StringBuilder();
        for (int i = 0; i < EDGE_GRID_SIZE; i++) {
            for (int i2 = 0; i2 < EDGE_GRID_SIZE; i2++) {
                for (int i3 = 0; i3 < 8; i3++) {
                    sb.append((char) (Math.max(0, Math.min(3, (int) this.blockedMoveCount[i][i2][i3])) + 48));
                    sb2.append((char) (Math.max(0, Math.min(9, (int) this.visitedMoveCount[i][i2][i3])) + 48));
                }
            }
        }
        for (int i4 = 0; i4 < 8; i4++) {
            if (i4 > 0) {
                sb3.append(',');
            }
            String string = "0";
            StringBuilder sbAppend = sb3.append(this.learnedMoveHeading[i4] ? Float.toString(this.learnedMoveHeadingX[i4]) : "0").append(',');
            if (this.learnedMoveHeading[i4]) {
                string = Float.toString(this.learnedMoveHeadingY[i4]);
            }
            sbAppend.append(string);
        }
        this.prefs.edit().putString(learningKey("edges"), sb.toString()).putString(learningKey("visited"), sb2.toString()).putString(learningKey("headings"), sb3.toString()).apply();
    }

    /* JADX WARN: Removed duplicated region for block: B:40:0x00b7  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void recordMonsterLocation(float f, float f2) {
        String strLearningKey = learningKey("monsters");
        String string = this.prefs.getString(strLearningKey, "");
        String[] strArrSplit = string.isEmpty() ? new String[0] : string.split(";");
        for (String str : strArrSplit) {
            if (str.split(",").length == 2) {
                try {
                    if (Math.hypot(f - Float.parseFloat(r7[0]), f2 - Float.parseFloat(r7[1])) < 0.035d) {
                        return;
                    }
                } catch (Exception e) {
                }
            }
        }
        float fClamp = clamp(f, 0.0f, 1.0f);
        float fClamp2 = clamp(f2, 0.0f, 1.0f);
        String str2 = this.prefs.getBoolean("randomMode", false) ? "randomTrail" : "waypointTrail";
        String string2 = this.prefs.getString(str2, "");
        String[] strArrSplit2 = string2.isEmpty() ? new String[0] : string2.split(";");
        boolean z = strArrSplit2.length == 0;
        if (!z) {
            String[] strArrSplit3 = strArrSplit2[strArrSplit2.length - 1].split(",");
            try {
                if (strArrSplit3.length == 2) {
                    z = Math.hypot((double) (fClamp - Float.parseFloat(strArrSplit3[0])), (double) (fClamp2 - Float.parseFloat(strArrSplit3[1]))) >= 0.0035d;
                }
            } catch (Exception e2) {
                z = true;
            }
        }
        String str3 = String.format(Locale.US, "%.4f,%.4f", Float.valueOf(fClamp), Float.valueOf(fClamp2));
        SharedPreferences.Editor editorEdit = this.prefs.edit();
        if (z) {
            StringBuilder sb = new StringBuilder();
            for (int iMax = Math.max(0, strArrSplit2.length - 1998); iMax < strArrSplit2.length; iMax++) {
                if (sb.length() > 0) {
                    sb.append(';');
                }
                sb.append(strArrSplit2[iMax]);
            }
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(str3);
            editorEdit.putString(str2, sb.toString());
        }
        StringBuilder sb2 = new StringBuilder();
        for (int iMax2 = Math.max(0, strArrSplit.length - 119); iMax2 < strArrSplit.length; iMax2++) {
            if (sb2.length() > 0) {
                sb2.append(';');
            }
            sb2.append(strArrSplit[iMax2]);
        }
        if (sb2.length() > 0) {
            sb2.append(';');
        }
        sb2.append(str3);
        editorEdit.putString(strLearningKey, sb2.toString()).apply();
    }

    private boolean hasRevisitMonsterLocation(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return nearestMonsterLocation(f, f2, f3, f4, f5, f6, f7, f8) != null;
    }

    private float[] nearestMonsterLocation(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        float f9;
        boolean z;
        char c;
        String[] strArr;
        float f10;
        float f11;
        float[] fArr;
        float f12 = f7;
        String string = this.prefs.getString(learningKey("monsters"), "");
        float[] fArr2 = null;
        if (string.isEmpty()) {
            return null;
        }
        float f13 = this.prefs.getFloat("learningIgnoredX", -10.0f);
        float f14 = this.prefs.getFloat("learningIgnoredY", -10.0f);
        char c2 = 1;
        char c3 = 0;
        boolean z2 = this.prefs.getLong("learningIgnoreUntil", 0L) > System.currentTimeMillis();
        String[] strArrSplit = string.split(";");
        int length = strArrSplit.length;
        double d = Double.MAX_VALUE;
        int i = 0;
        while (i < length) {
            String[] strArrSplit2 = strArrSplit[i].split(",");
            if (strArrSplit2.length != 2) {
                f9 = f14;
                z = z2;
                strArr = strArrSplit;
            } else {
                try {
                    f10 = Float.parseFloat(strArrSplit2[c3]);
                    f11 = Float.parseFloat(strArrSplit2[c2]);
                    if (z2) {
                        strArr = strArrSplit;
                        f9 = f14;
                        z = z2;
                        try {
                            if (Math.hypot(f10 - f13, f11 - f14) >= 0.035d) {
                            }
                        } catch (Exception e) {
                            c = 0;
                            c2 = 1;
                            i++;
                            f12 = f7;
                            c3 = c;
                            strArrSplit = strArr;
                            f14 = f9;
                            z2 = z;
                        }
                    } else {
                        f9 = f14;
                        z = z2;
                        strArr = strArrSplit;
                    }
                } catch (Exception e2) {
                    f9 = f14;
                    z = z2;
                    c = c3;
                    strArr = strArrSplit;
                }
                if (f12 <= 0.0f || Math.hypot((f10 - f3) * f5, (f11 - f4) * f6) <= f12) {
                    double d2 = (f10 - f) * f5;
                    double d3 = (f11 - f2) * f6;
                    if (Math.hypot(d2, d3) > f8) {
                        c = 0;
                        c2 = 1;
                    } else {
                        try {
                            double dHypot = Math.hypot(d2, d3);
                            if (dHypot < d) {
                                try {
                                    fArr = new float[2];
                                    c = 0;
                                } catch (Exception e3) {
                                    c = 0;
                                }
                                try {
                                    fArr[0] = f10;
                                    c2 = 1;
                                } catch (Exception e4) {
                                    c2 = 1;
                                    d = dHypot;
                                    i++;
                                    f12 = f7;
                                    c3 = c;
                                    strArrSplit = strArr;
                                    f14 = f9;
                                    z2 = z;
                                }
                                try {
                                    fArr[1] = f11;
                                    d = dHypot;
                                    fArr2 = fArr;
                                } catch (Exception e5) {
                                    d = dHypot;
                                }
                            } else {
                                c = 0;
                                c2 = 1;
                            }
                        } catch (Exception e6) {
                            c = 0;
                            c2 = 1;
                        }
                    }
                    i++;
                    f12 = f7;
                    c3 = c;
                    strArrSplit = strArr;
                    f14 = f9;
                    z2 = z;
                }
            }
            c = 0;
            c2 = 1;
            i++;
            f12 = f7;
            c3 = c;
            strArrSplit = strArr;
            f14 = f9;
            z2 = z;
        }
        return fArr2;
    }

    private int gridCell(float f) {
        return Math.max(0, Math.min(11, (int) (clamp(f, 0.0f, 1.0f) * 12.0f)));
    }

    private int headingIndex(float f, float f2) {
        double d = f;
        double d2 = f2;
        if (Math.hypot(d, d2) < 1.0E-4d) {
            return 0;
        }
        return ((Math.round(((float) Math.atan2(d2, d)) / 0.7853982f) % 8) + 8) % 8;
    }

    private int learnedHeadingForInput(int i) {
        return this.learnedMoveHeading[i] ? headingIndex(this.learnedMoveHeadingX[i], this.learnedMoveHeadingY[i]) : i;
    }

    private int predictedHeading(int i) {
        double d = i * 0.7853982f;
        return learnedHeadingForInput(headingIndex(((float) Math.cos(d)) * this.joystickAxisX, ((float) Math.sin(d)) * this.joystickAxisY));
    }

    private void clearBlockedNeighborhood(int i, int i2) {
        for (int iMax = Math.max(0, i2 - 1); iMax <= Math.min(11, i2 + 1); iMax++) {
            for (int iMax2 = Math.max(0, i - 1); iMax2 <= Math.min(11, i + 1); iMax2++) {
                for (int i3 = 0; i3 < 8; i3++) {
                    this.blockedMoveCount[iMax][iMax2][i3] = 0;
                }
            }
        }
        if (this.prefs.getBoolean("learnMap", true)) {
            saveMapLearning();
        }
    }

    private int blockedScoreNear(int i, int i2, int i3) {
        int i4 = 0;
        for (int iMax = Math.max(0, i2 - 1); iMax <= Math.min(11, i2 + 1); iMax++) {
            for (int iMax2 = Math.max(0, i - 1); iMax2 <= Math.min(11, i + 1); iMax2++) {
                i4 += this.blockedMoveCount[iMax][iMax2][i3];
            }
        }
        return i4;
    }

    private boolean directionBlockedNear(int i, int i2, int i3) {
        for (int iMax = Math.max(0, i2 - 1); iMax <= Math.min(11, i2 + 1); iMax++) {
            for (int iMax2 = Math.max(0, i - 1); iMax2 <= Math.min(11, i + 1); iMax2++) {
                if (this.blockedMoveCount[iMax][iMax2][i3] > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private void updateBlockedNeighborhood(int i, int i2, int i3, boolean z) {
        for (int iMax = Math.max(0, i2 - 1); iMax <= Math.min(11, i2 + 1); iMax++) {
            for (int iMax2 = Math.max(0, i - 1); iMax2 <= Math.min(11, i + 1); iMax2++) {
                if (z) {
                    if (this.blockedMoveCount[iMax][iMax2][i3] < 3) {
                        byte[] bArr = this.blockedMoveCount[iMax][iMax2];
                        bArr[i3] = (byte) (bArr[i3] + 1);
                    }
                } else if (this.blockedMoveCount[iMax][iMax2][i3] > 0) {
                    this.blockedMoveCount[iMax][iMax2][i3] = (byte) (r4[i3] - 1);
                }
            }
        }
    }

    private int closestCommandForHeading(float f, float f2) {
        if (Math.hypot(f, f2) < 1.0E-4d) {
            return this.movementRandom.nextInt(8);
        }
        float f3 = -3.4028235E38f;
        int i = 0;
        for (int i2 = 0; i2 < 8; i2++) {
            double dPredictedHeading = (((double) predictedHeading(i2)) * 3.141592653589793d) / 4.0d;
            float fCos = (((float) Math.cos(dPredictedHeading)) * f) + (((float) Math.sin(dPredictedHeading)) * f2);
            if (fCos > f3) {
                i = i2;
                f3 = fCos;
            }
        }
        return i;
    }

    private void learnEdgeFromMove(float f, float f2, boolean z) {
        if (this.pendingRandomDirection < 0 || this.pendingRandomDirection >= 8) {
            return;
        }
        int iGridCell = gridCell(this.randomMoveStartX);
        int iGridCell2 = gridCell(this.randomMoveStartY);
        if (z) {
            updateBlockedNeighborhood(iGridCell, iGridCell2, headingIndex(f, f2), false);
            int iLearnedHeadingForInput = learnedHeadingForInput(this.pendingRandomDirection);
            if (this.visitedMoveCount[iGridCell2][iGridCell][iLearnedHeadingForInput] < 9) {
                byte[] bArr = this.visitedMoveCount[iGridCell2][iGridCell];
                bArr[iLearnedHeadingForInput] = (byte) (bArr[iLearnedHeadingForInput] + 1);
            }
            float fHypot = (float) Math.hypot(f, f2);
            if (fHypot > 1.0E-4f) {
                float f3 = f / fHypot;
                float f4 = f2 / fHypot;
                int i = this.pendingRandomDirection;
                if (this.learnedMoveHeading[i]) {
                    float f5 = (this.learnedMoveHeadingX[i] * 0.35f) + (f3 * 0.65f);
                    float f6 = (this.learnedMoveHeadingY[i] * 0.35f) + (f4 * 0.65f);
                    float fHypot2 = (float) Math.hypot(f5, f6);
                    float f7 = f5 / fHypot2;
                    f4 = f6 / fHypot2;
                    f3 = f7;
                }
                this.learnedMoveHeadingX[i] = f3;
                this.learnedMoveHeadingY[i] = f4;
                this.learnedMoveHeading[i] = true;
            }
        } else {
            updateBlockedNeighborhood(iGridCell, iGridCell2, learnedHeadingForInput(this.pendingRandomDirection), true);
        }
        this.pendingRandomDirection = -1;
        if (this.prefs.getBoolean("learnMap", true)) {
            saveMapLearning();
        }
    }

    private String randomDirectionName(int i) {
        return new String[]{"E", "SE", "S", "SW", "W", "NW", "N", "NE"}[i];
    }

    private void trackRepeatedJoystickHeading(float f, float f2) {
        if (!this.prefs.getBoolean("randomMode", false) || !this.prefs.getBoolean("returnEnabled", false) || !this.prefs.getBoolean("learnMap", true)) {
            this.lastIssuedJoystickHeading = -1;
            this.sameJoystickMoveCount = 0;
            return;
        }
        int iHeadingIndex = headingIndex(f, f2);
        if (iHeadingIndex == this.lastIssuedJoystickHeading) {
            this.sameJoystickMoveCount++;
        } else {
            this.lastIssuedJoystickHeading = iHeadingIndex;
            this.sameJoystickMoveCount = 1;
        }
        if (this.sameJoystickMoveCount >= 3) {
            this.repeatedMoveRecoveryPending = true;
            this.sameJoystickMoveCount = 0;
        }
    }

    private void addJoystickMove(GestureDescription.Builder builder, float f, float f2, float f3, float f4, float f5, long j, int i, int i2) {
        captureRandomMoveNavigateOrigin();
        this.lastJoystickMoveX = f3;
        this.lastJoystickMoveY = f4;
        float f6 = f3 * this.joystickAxisX;
        float f7 = f4 * this.joystickAxisY;
        float fHypot = (float) Math.hypot(f6, f7);
        if (fHypot < 1.0E-4f) {
            return;
        }
        recordTargetRecoveryMove(f3, f4, f5, j);
        trackRepeatedJoystickHeading(f6, f7);
        float fClamp = clamp(f + ((f6 / fHypot) * f5), 2.0f, i - 2);
        float fClamp2 = clamp(f2 + ((f7 / fHypot) * f5), 2.0f, i2 - 2);
        Path path = new Path();
        path.moveTo(f, f2);
        path.lineTo(fClamp, fClamp2);
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0L, Math.max(100L, j)));
    }

    private void addJoystickRecoveryArc(GestureDescription.Builder builder, float f, float f2, float f3, float f4, float f5, long j, int i, int i2, float f6, float f7) {
        this.lastJoystickMoveX = f3;
        this.lastJoystickMoveY = f4;
        float f8 = f3 * this.joystickAxisX;
        float f9 = f4 * this.joystickAxisY;
        float fHypot = (float) Math.hypot(f8, f9);
        if (fHypot < 0.5f) {
            return;
        }
        if (fHypot > f5) {
            float f10 = f5 / fHypot;
            f8 *= f10;
            f9 *= f10;
            fHypot = f5;
        }
        float f11 = f8 / fHypot;
        float f12 = f9 / fHypot;
        float f13 = i - 2;
        float fClamp = clamp(f8 + f, 2.0f, f13);
        float f14 = i2 - 2;
        float fClamp2 = clamp(f9 + f2, 2.0f, f14);
        float fMin = Math.min(fHypot * 0.48f, 0.48f * f5);
        float fMin2 = Math.min(f7, 0.3f * f5);
        float fClamp3 = clamp(((f11 * fMin) + f) - ((f12 * fMin2) * f6), 2.0f, f13);
        float fClamp4 = clamp(f2 + (f12 * fMin) + (f11 * fMin2 * f6), 2.0f, f14);
        Path path = new Path();
        path.moveTo(f, f2);
        path.quadTo(fClamp3, fClamp4, fClamp, fClamp2);
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0L, Math.max(100L, j)));
    }

    private void addJoystickOffset(GestureDescription.Builder builder, float f, float f2, float f3, float f4, float f5, long j, int i, int i2) {
        captureRandomMoveNavigateOrigin();
        this.lastJoystickMoveX = f3;
        this.lastJoystickMoveY = f4;
        float f6 = f3 * this.joystickAxisX;
        float f7 = f4 * this.joystickAxisY;
        float fHypot = (float) Math.hypot(f6, f7);
        if (fHypot < 0.5f) {
            return;
        }
        recordTargetRecoveryMove(f3, f4, Math.min(fHypot, f5), j);
        trackRepeatedJoystickHeading(f6, f7);
        if (fHypot > f5) {
            float f8 = f5 / fHypot;
            f6 *= f8;
            f7 *= f8;
        }
        float fClamp = clamp(f + f6, 2.0f, i - 2);
        float fClamp2 = clamp(f2 + f7, 2.0f, i2 - 2);
        Path path = new Path();
        path.moveTo(f, f2);
        path.lineTo(fClamp, fClamp2);
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0L, Math.max(100L, j)));
    }

    private void captureRandomMoveNavigateOrigin() {
        this.randomMoveStartNavigateValid = false;
        if (!this.prefs.getBoolean("randomMode", false) || !this.prefs.getBoolean("returnEnabled", false)) {
            return;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!this.prefs.getBoolean("returnNavigateFound", false) || jCurrentTimeMillis - this.prefs.getLong("returnNavigateAt", 0L) >= 1800) {
            return;
        }
        float fMiniPct = miniPct("miniX", "76");
        float fMiniPct2 = miniPct("miniY", "0");
        float fMax = Math.max(1.0f, miniPct("miniW", "15.3"));
        float fMax2 = Math.max(1.0f, miniPct("miniH", "21"));
        this.randomMoveStartNavigateX = clamp((this.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / fMax, 0.0f, 1.0f);
        this.randomMoveStartNavigateY = clamp((this.prefs.getFloat("returnNavigateY", 50.0f) - fMiniPct2) / fMax2, 0.0f, 1.0f);
        this.randomMoveStartNavigateValid = true;
        if (this.prefs.getBoolean("minimapTargetReached", false)) {
            this.prefs.edit().putBoolean("minimapTargetReached", false).apply();
        }
    }

    private void recordTargetRecoveryMove(float f, float f2, float f3, long j) {
        if (!this.prefs.getBoolean("randomMode", false) || !this.prefs.getBoolean("returnEnabled", false) || this.lostTargetReturning) {
            return;
        }
        this.targetRecoveryMoves.add(new RandomStep(f, f2, Math.max(dp(8.0f), f3), 0.0f, Math.max(180L, j)));
        if (this.targetRecoveryMoves.size() > 80) {
            this.targetRecoveryMoves.remove(0);
        }
        this.pendingTargetRecoveryStep = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void discardPendingTargetRecoveryMove() {
        if (this.pendingTargetRecoveryStep) {
            if (!this.targetRecoveryMoves.isEmpty()) {
                this.targetRecoveryMoves.remove(this.targetRecoveryMoves.size() - 1);
            }
            this.pendingTargetRecoveryStep = false;
        }
    }

    private void addWaypointMove(GestureDescription.Builder builder, float f, float f2, float f3, int i, int i2) {
        float f4 = i;
        float fMiniPct = (miniPct("miniX", "70") * f4) / 100.0f;
        float f5 = i2;
        float fMiniPct2 = (miniPct("miniY", "3") * f5) / 100.0f;
        float fMax = Math.max(1.0f, (miniPct("miniW", "15.3") * f4) / 100.0f);
        float fMax2 = Math.max(1.0f, (miniPct("miniH", "21") * f5) / 100.0f);
        float f6 = this.prefs.getFloat("playerX", 0.5f);
        float f7 = this.prefs.getFloat("playerY", 0.5f);
        float f8 = (fMiniPct + ((f6 + f) * fMax)) - ((f6 * fMax) + fMiniPct);
        float f9 = (fMiniPct2 + ((f7 + f2) * fMax2)) - ((f7 * fMax2) + fMiniPct2);
        if (((float) Math.hypot(f8, f9)) < 0.5f) {
            return;
        }
        addJoystickMove(builder, (pct("stickX", "28") * f4) / 100.0f, (pct("stickY", "84") * f5) / 100.0f, f8, f9, Math.max(1.0f, (pct("radius", "8") * Math.min(i, i2)) / 100.0f), f3 < 0.08f ? 220L : f3 < 0.2f ? 340L : 460L, i, i2);
    }

    private void resetRandomTrailAtPlayer() {
        resetRandomTrailAtPlayer(this.prefs.getFloat("playerX", 0.5f), this.prefs.getFloat("playerY", 0.5f));
    }

    private void resetRandomTrailAtPlayer(float f, float f2) {
        this.randomMapX = f;
        this.randomStartX = f;
        this.randomMapY = f2;
        this.randomStartY = f2;
        this.prefs.edit().putFloat("macroOriginX", this.randomStartX).putFloat("macroOriginY", this.randomStartY).putBoolean("macroOriginReady", true).putString("randomTrail", String.format(Locale.US, "%.4f,%.4f", Float.valueOf(this.randomStartX), Float.valueOf(this.randomStartY))).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float mapViewX(float f, float f2) {
        SharedPreferences sharedPreferences;
        String str;
        float fMin = Math.min(dp(11.0f), Math.max(0.0f, f2 * 0.5f));
        if (this.prefs.getBoolean("macroOriginReady", false)) {
            sharedPreferences = this.prefs;
            str = "macroOriginX";
        } else {
            sharedPreferences = this.prefs;
            str = "playerX";
        }
        return clamp(((f - sharedPreferences.getFloat(str, 0.5f)) + 0.5f) * f2, fMin, Math.max(fMin, f2 - fMin));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float mapViewY(float f, float f2) {
        SharedPreferences sharedPreferences;
        String str;
        float fMin = Math.min(dp(11.0f), Math.max(0.0f, f2 * 0.5f));
        if (this.prefs.getBoolean("macroOriginReady", false)) {
            sharedPreferences = this.prefs;
            str = "macroOriginY";
        } else {
            sharedPreferences = this.prefs;
            str = "playerY";
        }
        return clamp(((f - sharedPreferences.getFloat(str, 0.5f)) + 0.5f) * f2, fMin, Math.max(fMin, f2 - fMin));
    }

    private void recordRandomMove(float f, float f2, float f3) {
        this.randomMapX = clamp(this.randomMapX + (f * f3), 0.02f, 0.98f);
        this.randomMapY = clamp(this.randomMapY + (f2 * f3), 0.02f, 0.98f);
    }

    private static class RandomStep {
        final long duration;
        final float dx;
        final float dy;
        final float joystickRadius;
        final float mapStep;

        RandomStep(float f, float f2, float f3, float f4, long j) {
            this.dx = f;
            this.dy = f2;
            this.joystickRadius = f3;
            this.mapStep = f4;
            this.duration = j;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawRandomTrail(Canvas canvas, Paint paint, float f, float f2, float f3) {
        if (this.prefs.getBoolean("randomMode", false)) {
            String string = this.prefs.getString("randomTrail", "");
            String[] strArrSplit = string.isEmpty() ? new String[0] : string.split(";");
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(f3);
            paint.setColor(-65281);
            float f4 = -1.0f;
            float f5 = -1.0f;
            for (String str : strArrSplit) {
                String[] strArrSplit2 = str.split(",");
                if (strArrSplit2.length == 2) {
                    try {
                        float fMapViewX = mapViewX(Float.parseFloat(strArrSplit2[0]), f);
                        float fMapViewY = mapViewY(Float.parseFloat(strArrSplit2[1]), f2);
                        if (f4 >= 0.0f) {
                            canvas.drawLine(f4, f5, fMapViewX, fMapViewY, paint);
                        }
                        f4 = fMapViewX;
                        f5 = fMapViewY;
                    } catch (Exception e) {
                    }
                }
            }
            if (f4 >= 0.0f) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(f4, f5, 1.8f * f3, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean advanceWaypoint(List<Point> list, boolean z, boolean z2, long j) {
        int i;
        StringBuilder sb;
        String str;
        String string;
        if (list.isEmpty()) {
            return false;
        }
        int i2 = this.routeIndex + 1;
        if (i2 < list.size()) {
            i = i2;
        } else {
            if (!z) {
                this.prefs.edit().putBoolean("running", false).putString("botState", z2 ? "ROUTE COMPLETE · WAYPOINT SKIPPED" : "ROUTE COMPLETE").apply();
                return false;
            }
            i = 0;
        }
        this.routeIndex = i;
        this.routeDirection = 1;
        this.waypointPauseUntil = 0L;
        this.skillCountWaypointIndex = this.routeIndex;
        this.attacksAtWaypoint = 0;
        this.progressWaypoint = this.routeIndex;
        this.bestWaypointDistance = Float.MAX_VALUE;
        this.waypointProgressAt = j;
        if (z2) {
            sb = new StringBuilder().append("SKIPPING WAYPOINT ").append(i2);
            str = " · NEXT ";
        } else {
            if (this.routeIndex == 0) {
                string = "LOOPING TO WAYPOINT 1";
                this.prefs.edit().putInt("currentWaypoint", this.routeIndex).putString("botState", string).apply();
                return true;
            }
            sb = new StringBuilder();
            str = "MOVING TO WAYPOINT ";
        }
        string = sb.append(str).append(this.routeIndex + 1).toString();
        this.prefs.edit().putInt("currentWaypoint", this.routeIndex).putString("botState", string).apply();
        return true;
    }

    private void addScreenTap(GestureDescription.Builder builder, float f, float f2) {
        Path path = new Path();
        path.moveTo(f, f2);
        path.lineTo(f + 0.1f, f2 + 0.1f);
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0L, 90L));
    }

    private void addHold(GestureDescription.Builder builder, String str, int i, int i2, int i3, long j) {
        float fPct = pct(str + "x", this.prefs.getString("s" + i + "x", new String[]{"74", "79", "85", "91", "94", "91"}[i]));
        float fPct2 = pct(str + "y", this.prefs.getString("s" + i + "y", new String[]{"88", "77", "72", "77", "85", "92"}[i]));
        int[] iArrRealScreenSize = realScreenSize();
        int i4 = iArrRealScreenSize[0];
        int i5 = iArrRealScreenSize[1];
        float f = i4 - 1;
        float fClamp = clamp((fPct * f) / 100.0f, 0.0f, f);
        float f2 = i5 - 1;
        float fClamp2 = clamp((fPct2 * f2) / 100.0f, 0.0f, f2);
        Path path = new Path();
        path.moveTo(fClamp, fClamp2);
        path.lineTo(fClamp + 0.1f, fClamp2 + 0.1f);
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0L, j));
    }

    private void addTap(GestureDescription.Builder builder, String str, int i, boolean z, int i2, int i3) {
        StringBuilder sb;
        StringBuilder sbAppend;
        StringBuilder sb2;
        StringBuilder sbAppend2;
        String str2 = str + "x";
        String str3 = str + "y";
        if (z) {
            sb = new StringBuilder();
            sbAppend = sb.append("s").append(i);
        } else {
            sb = new StringBuilder();
            sbAppend = sb.append("s").append(i + 6);
        }
        String string = sbAppend.append("x").toString();
        if (z) {
            sb2 = new StringBuilder();
            sbAppend2 = sb2.append("s").append(i);
        } else {
            sb2 = new StringBuilder();
            sbAppend2 = sb2.append("s").append(i + 6);
        }
        String string2 = sbAppend2.append("y").toString();
        float fPct = pct(str2, this.prefs.getString(string, z ? new String[]{"74", "79", "85", "91", "94", "91"}[i] : new String[]{"85", "78", "72", "94", "88", "82"}[i]));
        float fPct2 = pct(str3, this.prefs.getString(string2, z ? new String[]{"88", "77", "72", "77", "85", "92"}[i] : new String[]{"94", "94", "80", "88", "82", "89"}[i]));
        int[] iArrRealScreenSize = realScreenSize();
        int i4 = iArrRealScreenSize[0];
        int i5 = iArrRealScreenSize[1];
        float f = i4 - 1;
        float fClamp = clamp((fPct * f) / 100.0f, 0.0f, f);
        float f2 = i5 - 1;
        float fClamp2 = clamp((fPct2 * f2) / 100.0f, 0.0f, f2);
        Path path = new Path();
        path.moveTo(fClamp, fClamp2);
        path.lineTo(fClamp + 0.1f, fClamp2 + 0.1f);
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0L, 70L));
    }

    private void updatePicker() {
        float f;
        float f2;
        WindowManager.LayoutParams layoutParams;
        String string = this.prefs.getString("picker", "");
        if (string.equals(this.lastPicker)) {
            return;
        }
        removePicker();
        this.lastPicker = string;
        if (string.isEmpty()) {
            return;
        }
        this.picker = new Picker(string);
        WindowManager windowManager = (WindowManager) getSystemService("window");
        int iDp = dp(string.equals("playerMinimapAnchor") ? 32.0f : 96.0f);
        int[] iArrRealScreenSize = realScreenSize();
        int i = iArrRealScreenSize[0];
        int i2 = iArrRealScreenSize[1];
        float fMiniPct = miniPct("miniX", "76");
        float fMiniPct2 = miniPct("miniY", "0");
        float fMiniPct3 = miniPct("miniW", "15.3");
        float fMiniPct4 = miniPct("miniH", "21");
        if (string.equals("minimapBox")) {
            float f3 = i;
            float f4 = i2;
            layoutParams = new WindowManager.LayoutParams(Math.max(1, Math.round((fMiniPct3 * f3) / 100.0f)), Math.max(1, Math.round((fMiniPct4 * f4) / 100.0f)), 2032, 808, -3);
            layoutParams.x = Math.round((fMiniPct * f3) / 100.0f);
            layoutParams.y = Math.round((fMiniPct2 * f4) / 100.0f);
        } else {
            WindowManager.LayoutParams layoutParams2 = new WindowManager.LayoutParams(iDp, iDp, 2032, 808, -3);
            String strPickerKey = pickerKey(string, true);
            String strPickerKey2 = pickerKey(string, false);
            if (string.equals("playerScreenAnchor")) {
                f = this.prefs.getFloat("returnPlayerScreenX", 50.0f);
            } else {
                f = string.equals("playerMinimapAnchor") ? fMiniPct + (this.prefs.getFloat("returnPlayerAnchorX", 0.5f) * fMiniPct3) : pct(strPickerKey, "50");
            }
            if (string.equals("playerScreenAnchor")) {
                f2 = this.prefs.getFloat("returnPlayerScreenY", 50.0f);
            } else {
                f2 = string.equals("playerMinimapAnchor") ? fMiniPct2 + (this.prefs.getFloat("returnPlayerAnchorY", 0.5f) * fMiniPct4) : pct(strPickerKey2, "50");
            }
            int i3 = (int) ((f * i) / 100.0f);
            int i4 = iDp / 2;
            float f5 = (-iDp) / 2;
            layoutParams2.x = (int) clamp(i3 - i4, f5, Math.max(r5, i - i4));
            layoutParams2.y = (int) clamp(((int) ((f2 * i2) / 100.0f)) - i4, f5, Math.max(r5, i2 - i4));
            layoutParams = layoutParams2;
        }
        layoutParams.gravity = 51;
        try {
            windowManager.addView(this.picker, layoutParams);
        } catch (Exception e) {
            this.picker = null;
            this.lastPicker = "";
            this.prefs.edit().putString("botState", "ENABLE ACCESSIBILITY SERVICE TO SHOW PLAYER +").apply();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int[] realScreenSize() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((WindowManager) getSystemService("window")).getDefaultDisplay().getRealMetrics(displayMetrics);
        return new int[]{displayMetrics.widthPixels, displayMetrics.heightPixels};
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String pickerKey(String str, boolean z) {
        if (str.equals("stick")) {
            return z ? "stickX" : "stickY";
        }
        return str + (z ? "x" : "y");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removePicker() {
        if (this.picker != null) {
            try {
                ((WindowManager) getSystemService("window")).removeView(this.picker);
            } catch (Exception e) {
            }
            this.picker = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMainTab() {
        if (this.prefs == null) {
            return;
        }
        if (this.prefs.getBoolean("mainMinimized", false)) {
            ensureMainTab();
        } else {
            removeMainTab();
        }
    }

    private void ensureMainTab() {
        if (this.mainTab != null) {
            return;
        }
        TextView textView = new TextView(this);
        textView.setText("Main");
        textView.setContentDescription("Open main settings window");
        textView.setTextColor(-1);
        textView.setTextSize(12.0f);
        textView.setGravity(17);
        textView.setBackgroundColor(Color.rgb(32, 74, 124));
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m2lambda$ensureMainTab$0$comdiablombotMacroAccessibilityService(view);
            }
        });
        this.mainTab = textView;
        this.miniWm = (WindowManager) getSystemService("window");
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(dp(54.0f), dp(76.0f), 2032, 40, -3);
        layoutParams.gravity = 51;
        int i = getResources().getDisplayMetrics().heightPixels;
        layoutParams.x = 0;
        layoutParams.y = Math.max(0, (i / 2) - dp(38.0f));
        try {
            this.miniWm.addView(this.mainTab, layoutParams);
        } catch (Exception e) {
            this.mainTab = null;
        }
    }

    /* JADX INFO: renamed from: lambda$ensureMainTab$0$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m2lambda$ensureMainTab$0$comdiablombotMacroAccessibilityService(View view) {
        this.prefs.edit().putBoolean("mainMinimized", false).apply();
        removeMainTab();
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.addFlags(872415232);
        startActivity(intent);
    }

    private void removeMainTab() {
        if (this.mainTab != null) {
            try {
                this.miniWm.removeView(this.mainTab);
            } catch (Exception e) {
            }
            this.mainTab = null;
        }
    }

    private void updateMinimapOutline() {
        if (!this.prefs.getBoolean("running", false) && !this.prefs.getBoolean("mapTracking", false)) {
            removeMinimapOutline();
            return;
        }
        if (this.minimapOutline == null) {
            this.minimapOutline = new View(this) { // from class: com.diablombot.MacroAccessibilityService.5
                private final Paint outline = new Paint(1);

                @Override // android.view.View
                protected void onDraw(Canvas canvas) {
                    int i;
                    super.onDraw(canvas);
                    float width = getWidth();
                    float height = getHeight();
                    if (MacroAccessibilityService.this.prefs.getBoolean("running", false) || MacroAccessibilityService.this.prefs.getBoolean("mapTracking", false)) {
                        float fMiniPct = (MacroAccessibilityService.this.miniPct("miniX", "76") * width) / 100.0f;
                        float fMiniPct2 = (MacroAccessibilityService.this.miniPct("miniY", "0") * height) / 100.0f;
                        float fMiniPct3 = fMiniPct + ((MacroAccessibilityService.this.miniPct("miniW", "15.3") * width) / 100.0f);
                        float fMiniPct4 = fMiniPct2 + ((MacroAccessibilityService.this.miniPct("miniH", "21") * height) / 100.0f);
                        this.outline.setStyle(Paint.Style.STROKE);
                        this.outline.setStrokeWidth(MacroAccessibilityService.this.dp(3.0f));
                        this.outline.setColor(Color.rgb(150, 255, 110));
                        canvas.drawRect(fMiniPct, fMiniPct2, fMiniPct3, fMiniPct4, this.outline);
                        long jCurrentTimeMillis = System.currentTimeMillis();
                        boolean z = (MacroAccessibilityService.this.prefs.getBoolean("returnTargetFound", false) && jCurrentTimeMillis - MacroAccessibilityService.this.prefs.getLong("returnTargetAt", 0L) < 1800) || (MacroAccessibilityService.this.minimapReturning && MacroAccessibilityService.this.prefs.getLong("returnTargetAt", 0L) > 0);
                        if (!MacroAccessibilityService.this.prefs.getBoolean("returnNavigateFound", false) || jCurrentTimeMillis - MacroAccessibilityService.this.prefs.getLong("returnNavigateAt", 0L) < 1800) {
                        }
                        float f = (MacroAccessibilityService.this.prefs.getFloat("returnTargetX", -1.0f) * width) / 100.0f;
                        float f2 = (MacroAccessibilityService.this.prefs.getFloat("returnTargetY", -1.0f) * height) / 100.0f;
                        MacroAccessibilityService.this.prefs.getFloat("returnNavigateX", -1.0f);
                        MacroAccessibilityService.this.prefs.getFloat("returnNavigateY", -1.0f);
                        this.outline.setStyle(Paint.Style.STROKE);
                        this.outline.setStrokeCap(Paint.Cap.ROUND);
                        this.outline.setStrokeJoin(Paint.Join.ROUND);
                        boolean z2 = MacroAccessibilityService.this.prefs.getBoolean("returnPlayerAnchorSet", false);
                        float fClamp = fMiniPct + (MacroAccessibilityService.this.clamp(MacroAccessibilityService.this.prefs.getFloat("returnPlayerAnchorX", 0.5f), 0.0f, 1.0f) * (fMiniPct3 - fMiniPct));
                        float fClamp2 = (MacroAccessibilityService.this.clamp(MacroAccessibilityService.this.prefs.getFloat("returnPlayerAnchorY", 0.5f), 0.0f, 1.0f) * (fMiniPct4 - fMiniPct2)) + fMiniPct2;
                        if (!MacroAccessibilityService.this.prefs.getBoolean("running", false)) {
                            if (z && z2) {
                                i = 255;
                                this.outline.setColor(Color.rgb(190, 70, 255));
                                this.outline.setStrokeWidth(MacroAccessibilityService.this.dp(2.0f));
                                canvas.drawLine(fClamp, fClamp2, f, f2, this.outline);
                            } else {
                                i = 255;
                            }
                            if (z) {
                                MacroAccessibilityService.this.drawMinimapMarker(canvas, f, f2, Color.rgb(70, 160, i), this.outline);
                            }
                            if (z2) {
                                MacroAccessibilityService.this.drawMinimapMarker(canvas, fClamp, fClamp2, -256, this.outline);
                            }
                        }
                    }
                }
            };
            this.minimapOutline.setWillNotDraw(false);
            WindowManager windowManager = (WindowManager) getSystemService("window");
            int[] iArrRealScreenSize = realScreenSize();
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(iArrRealScreenSize[0], iArrRealScreenSize[1], 2032, 792, -3);
            layoutParams.gravity = 51;
            try {
                windowManager.addView(this.minimapOutline, layoutParams);
                return;
            } catch (Exception e) {
                this.minimapOutline = null;
                return;
            }
        }
        this.minimapOutline.invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawMinimapMarker(Canvas canvas, float f, float f2, int i, Paint paint) {
        float fDp = dp(8.0f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.SQUARE);
        paint.setStrokeWidth(dp(4.0f));
        paint.setColor(-16777216);
        float f3 = f - fDp;
        float f4 = f + fDp;
        canvas.drawLine(f3, f2, f4, f2, paint);
        float f5 = f2 - fDp;
        float f6 = fDp + f2;
        canvas.drawLine(f, f5, f, f6, paint);
        paint.setStrokeWidth(dp(2.0f));
        paint.setColor(i);
        canvas.drawLine(f3, f2, f4, f2, paint);
        canvas.drawLine(f, f5, f, f6, paint);
    }

    private void drawPlayerAnchorX(Canvas canvas, float f, float f2, Paint paint) {
        float fDp = dp(9.0f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.SQUARE);
        paint.setStrokeWidth(dp(4.0f));
        paint.setColor(-16777216);
        float f3 = f - fDp;
        float f4 = f2 - fDp;
        float f5 = f + fDp;
        float f6 = f2 + fDp;
        canvas.drawLine(f3, f4, f5, f6, paint);
        canvas.drawLine(f3, f6, f5, f4, paint);
        paint.setStrokeWidth(dp(2.0f));
        paint.setColor(-256);
        canvas.drawLine(f3, f4, f5, f6, paint);
        canvas.drawLine(f3, f6, f5, f4, paint);
    }

    private void refreshMinimapOverlay() {
        if (this.minimapOutline == null) {
            return;
        }
        WindowManager windowManager = (WindowManager) getSystemService("window");
        try {
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) this.minimapOutline.getLayoutParams();
            int[] iArrRealScreenSize = realScreenSize();
            layoutParams.width = iArrRealScreenSize[0];
            layoutParams.height = iArrRealScreenSize[1];
            layoutParams.gravity = 51;
            windowManager.updateViewLayout(this.minimapOutline, layoutParams);
            this.minimapOutline.invalidate();
        } catch (Exception e) {
            removeMinimapOutline();
            updateMinimapOutline();
        }
    }

    private void removeMinimapOutline() {
        if (this.minimapOutline != null) {
            try {
                ((WindowManager) getSystemService("window")).removeView(this.minimapOutline);
            } catch (Exception e) {
            }
            this.minimapOutline = null;
        }
    }

    private void updateMiniWindow() {
        if (this.prefs.getBoolean("miniHiddenByUser", false)) {
            removeMiniWindow();
            removeMiniTab();
            this.prefs.edit().putBoolean("routeWindowVisible", false).apply();
            return;
        }
        if (this.miniMinimized) {
            removeMiniWindow();
            ensureMiniTab();
            this.prefs.edit().putBoolean("routeWindowVisible", false).apply();
            return;
        }
        removeMiniTab();
        if (this.miniWindow == null) {
            this.miniMapView = new MiniMapView();
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(dp(8.0f), dp(6.0f), dp(8.0f), dp(8.0f));
            linearLayout.setBackgroundColor(Color.rgb(18, 26, 34));
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setGravity(16);
            TextView textView = new TextView(this);
            textView.setText("ROUTE");
            textView.setContentDescription("Drag to move mini map");
            textView.setTextColor(-1);
            textView.setTextSize(13.0f);
            textView.setGravity(16);
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, dp(42.0f), 1.0f));
            final float[] fArr = {0.0f, 0.0f};
            final int[] iArr = {0, 0};
            textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda2
                @Override // android.view.View.OnTouchListener
                public final boolean onTouch(View view, MotionEvent motionEvent) {
                    return this.f$0.m4x9548fbff(fArr, iArr, view, motionEvent);
                }
            });
            Button button = new Button(this);
            button.setText("_");
            button.setTextSize(9.0f);
            button.setAllCaps(false);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m5x9cae311e(view);
                }
            });
            linearLayout2.addView(button, new LinearLayout.LayoutParams(dp(42.0f), dp(42.0f)));
            Button button2 = new Button(this);
            button2.setText("X");
            button2.setTextSize(9.0f);
            button2.setAllCaps(false);
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m6xa413663d(view);
                }
            });
            linearLayout2.addView(button2, new LinearLayout.LayoutParams(dp(42.0f), dp(42.0f)));
            linearLayout.addView(linearLayout2);
            LinearLayout linearLayout3 = new LinearLayout(this);
            Button button3 = new Button(this);
            button3.setText("MAIN");
            button3.setTextSize(9.0f);
            button3.setAllCaps(false);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda5
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m7xab789b5c(view);
                }
            });
            linearLayout3.addView(button3, new LinearLayout.LayoutParams(0, dp(40.0f), 1.0f));
            Button button4 = new Button(this);
            button4.setText("START");
            button4.setTextSize(9.0f);
            button4.setAllCaps(false);
            button4.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda6
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m8xb2ddd07b(view);
                }
            });
            this.miniStartButton = button4;
            linearLayout3.addView(button4, new LinearLayout.LayoutParams(0, dp(40.0f), 1.0f));
            Button button5 = new Button(this);
            button5.setText("STOP");
            button5.setTextSize(9.0f);
            button5.setAllCaps(false);
            button5.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda7
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m9xba43059a(view);
                }
            });
            linearLayout3.addView(button5, new LinearLayout.LayoutParams(0, dp(40.0f), 1.0f));
            linearLayout.addView(linearLayout3);
            this.miniMapView.setBackgroundColor(Color.rgb(20, 30, 37));
            linearLayout.addView(this.miniMapView, new LinearLayout.LayoutParams(-1, dp(190.0f)));
            this.miniState = new TextView(this);
            this.miniState.setTextColor(-1);
            this.miniState.setTextSize(12.0f);
            linearLayout.addView(this.miniState);
            this.miniActions = new TextView(this);
            this.miniActions.setTextColor(Color.rgb(255, 235, 100));
            this.miniActions.setTextSize(12.0f);
            linearLayout.addView(this.miniActions);
            this.miniTargetStatus = new TextView(this);
            this.miniTargetStatus.setTextColor(Color.rgb(110, 255, 170));
            this.miniTargetStatus.setTextSize(12.0f);
            this.miniTargetStatus.setTypeface(null, 1);
            this.miniTargetStatus.setVisibility(8);
            linearLayout.addView(this.miniTargetStatus);
            this.miniWindow = linearLayout;
            this.miniWm = (WindowManager) getSystemService("window");
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(dp(260.0f), -2, 2032, 40, -3);
            layoutParams.gravity = 51;
            layoutParams.x = this.miniWindowX < 0 ? dp(12.0f) : this.miniWindowX;
            layoutParams.y = this.miniWindowY < 0 ? dp(70.0f) : this.miniWindowY;
            this.miniWindowX = layoutParams.x;
            this.miniWindowY = layoutParams.y;
            try {
                this.miniWm.addView(this.miniWindow, layoutParams);
            } catch (Exception e) {
                this.miniWindow = null;
                this.miniMapView = null;
                this.miniState = null;
                this.miniActions = null;
                this.miniTargetStatus = null;
                return;
            }
        }
        this.prefs.edit().putBoolean("routeWindowVisible", this.miniWindow != null).apply();
        this.miniState.setText(this.prefs.getString("botState", "BOT RUNNING"));
        boolean z = this.prefs.getBoolean("minimapTargetReached", false);
        this.miniTargetStatus.setText(z ? "MINIMAP TARGET REACHED" : "");
        this.miniTargetStatus.setVisibility(z ? 0 : 8);
        if (this.miniStartButton != null) {
            this.miniStartButton.setEnabled(!this.prefs.getBoolean("running", false));
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            if (this.prefs.getBoolean("a" + i + "active", false)) {
                if (sb.length() > 0) {
                    sb.append("  ");
                }
                sb.append("SKILL ").append(i + 1);
            }
        }
        String string = this.prefs.getString("lastAction", "");
        if (!string.isEmpty() && System.currentTimeMillis() - this.prefs.getLong("lastActionAt", 0L) < 1200) {
            if (sb.length() > 0) {
                sb.append("  ");
            }
            sb.append(string);
        }
        this.miniActions.setText(sb.length() == 0 ? "Skills: idle" : "USING: " + ((Object) sb));
        this.miniMapView.invalidate();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$1$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ boolean m4x9548fbff(float[] fArr, int[] iArr, View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
            fArr[0] = motionEvent.getRawX();
            fArr[1] = motionEvent.getRawY();
            iArr[0] = layoutParams.x;
            iArr[1] = layoutParams.y;
            return true;
        }
        if (motionEvent.getAction() != 2) {
            return motionEvent.getAction() == 1 || motionEvent.getAction() == 3;
        }
        WindowManager.LayoutParams layoutParams2 = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
        int i = getResources().getDisplayMetrics().widthPixels;
        int i2 = getResources().getDisplayMetrics().heightPixels;
        layoutParams2.x = (int) clamp((iArr[0] + motionEvent.getRawX()) - fArr[0], 0.0f, Math.max(0, i - this.miniWindow.getWidth()));
        layoutParams2.y = (int) clamp((iArr[1] + motionEvent.getRawY()) - fArr[1], 0.0f, Math.max(0, i2 - this.miniWindow.getHeight()));
        this.miniWindowX = layoutParams2.x;
        this.miniWindowY = layoutParams2.y;
        try {
            this.miniWm.updateViewLayout(this.miniWindow, layoutParams2);
        } catch (Exception e) {
        }
        return true;
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$2$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m5x9cae311e(View view) {
        WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) this.miniWindow.getLayoutParams();
        this.miniWindowX = layoutParams.x;
        this.miniWindowY = layoutParams.y;
        this.miniMinimized = true;
        removeMiniWindow();
        ensureMiniTab();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$3$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m6xa413663d(View view) {
        closeMiniAndReturnMain();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$4$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m7xab789b5c(View view) {
        closeMiniAndReturnMain();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$5$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m8xb2ddd07b(View view) {
        if (this.prefs.getBoolean("running", false)) {
            return;
        }
        launchMainToStartBot();
    }

    /* JADX INFO: renamed from: lambda$updateMiniWindow$6$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m9xba43059a(View view) {
        stopBotKeepRoute();
    }

    private void launchMainToStartBot() {
        this.prefs.edit().putBoolean("miniHiddenByUser", true).apply();
        this.miniMinimized = false;
        removeMiniWindow();
        removeMiniTab();
        Intent intentPutExtra = new Intent(this, (Class<?>) MainActivity.class).putExtra("start_bot", true);
        intentPutExtra.addFlags(872415232);
        startActivity(intentPutExtra);
    }

    private void closeMiniAndReturnMain() {
        stopBotKeepMini();
        this.prefs.edit().putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("mainMinimized", false).apply();
        this.miniMinimized = false;
        removeMiniWindow();
        removeMiniTab();
        removeMainTab();
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.addFlags(872415232);
        startActivity(intent);
    }

    private void ensureMiniTab() {
        if (this.miniTab != null) {
            return;
        }
        TextView textView = new TextView(this);
        textView.setText("Bot");
        textView.setTextColor(-1);
        textView.setTextSize(12.0f);
        textView.setGravity(17);
        textView.setBackgroundColor(Color.rgb(25, 130, 115));
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m3lambda$ensureMiniTab$7$comdiablombotMacroAccessibilityService(view);
            }
        });
        this.miniTab = textView;
        this.miniWm = (WindowManager) getSystemService("window");
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(dp(48.0f), dp(96.0f), 2032, 40, -3);
        layoutParams.gravity = 51;
        int i = getResources().getDisplayMetrics().widthPixels;
        int i2 = getResources().getDisplayMetrics().heightPixels;
        layoutParams.x = Math.max(0, i - dp(48.0f));
        layoutParams.y = Math.max(0, (i2 / 2) - dp(48.0f));
        try {
            this.miniWm.addView(this.miniTab, layoutParams);
        } catch (Exception e) {
            this.miniTab = null;
        }
    }

    /* JADX INFO: renamed from: lambda$ensureMiniTab$7$com-diablombot-MacroAccessibilityService, reason: not valid java name */
    /* synthetic */ void m3lambda$ensureMiniTab$7$comdiablombotMacroAccessibilityService(View view) {
        this.miniMinimized = false;
        removeMiniTab();
        updateMiniWindow();
    }

    private void removeMiniTab() {
        if (this.miniTab != null) {
            try {
                this.miniWm.removeView(this.miniTab);
            } catch (Exception e) {
            }
            this.miniTab = null;
        }
    }

    private void removeMiniWindow() {
        if (this.miniWindow != null) {
            try {
                this.miniWm.removeView(this.miniWindow);
            } catch (Exception e) {
            }
            this.miniWindow = null;
            this.miniMapView = null;
            this.miniState = null;
            this.miniActions = null;
            this.miniTargetStatus = null;
            this.miniStartButton = null;
        }
        if (this.prefs != null) {
            this.prefs.edit().putBoolean("routeWindowVisible", false).apply();
        }
    }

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

        MiniMapView() {
            super(MacroAccessibilityService.this);
            this.paint = new Paint(1);
            this.loadedMap = "";
            this.smoothPlayerX = Float.NaN;
            this.smoothPlayerY = Float.NaN;
            this.rawPlayerX = Float.NaN;
            this.rawPlayerY = Float.NaN;
            this.smoothVelocityX = 0.0f;
            this.smoothVelocityY = 0.0f;
            this.smoothPlayerAt = 0L;
            this.smoothNavigateSampleAt = 0L;
            this.smoothPlayerMap = "";
            this.playerSmoothing = false;
            setMap(MacroAccessibilityService.this.prefs.getString("macroMap", "Sw-Moonlit"));
        }

        private void setMap(String str) {
            String str2;
            if (str.equals(this.loadedMap)) {
                return;
            }
            this.loadedMap = str;
            if ("Sw-Glade".equals(str)) {
                str2 = "maps/sw-glade.jpg";
            } else {
                str2 = "Sw-Wicker".equals(str) ? "maps/sw-wicker.jpg" : "maps/sw-moonlit.jpg";
            }
            try {
                InputStream inputStreamOpen = MacroAccessibilityService.this.getAssets().open(str2);
                try {
                    this.mapBitmap = BitmapFactory.decodeStream(inputStreamOpen);
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                this.mapBitmap = null;
            }
        }

        private String calibrationKey(String str) {
            return "macroPlayer" + str + "_" + MacroAccessibilityService.this.prefs.getString("macroMap", "Sw-Moonlit");
        }

        private boolean navigateFresh() {
            long jCurrentTimeMillis = System.currentTimeMillis();
            return MacroAccessibilityService.this.prefs.getBoolean("returnNavigateFound", false) && jCurrentTimeMillis - MacroAccessibilityService.this.prefs.getLong("returnReferenceScanAt", 0L) < 1800 && jCurrentTimeMillis - MacroAccessibilityService.this.prefs.getLong("returnNavigateAt", 0L) < 1800;
        }

        private boolean playerPointVisible() {
            return true;
        }

        private float[] playerMapPosition() {
            float f = MacroAccessibilityService.this.prefs.getFloat(calibrationKey("MapX"), 0.5f);
            float f2 = MacroAccessibilityService.this.prefs.getFloat(calibrationKey("MapY"), 0.5f);
            if (playerPointVisible()) {
                float fMiniPct = MacroAccessibilityService.this.miniPct("miniX", "76");
                float fMiniPct2 = MacroAccessibilityService.this.miniPct("miniY", "0");
                float fMax = Math.max(0.1f, MacroAccessibilityService.this.miniPct("miniW", "15.3"));
                float fMax2 = Math.max(0.1f, MacroAccessibilityService.this.miniPct("miniH", "21"));
                float fClamp = MacroAccessibilityService.this.clamp((MacroAccessibilityService.this.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / fMax, 0.0f, 1.0f);
                float fClamp2 = MacroAccessibilityService.this.clamp((MacroAccessibilityService.this.prefs.getFloat("returnNavigateY", 50.0f) - fMiniPct2) / fMax2, 0.0f, 1.0f);
                float f3 = MacroAccessibilityService.this.prefs.getFloat(calibrationKey("ScaleX"), 1.0f);
                float f4 = MacroAccessibilityService.this.prefs.getFloat(calibrationKey("ScaleY"), 1.0f);
                f -= (fClamp - MacroAccessibilityService.this.prefs.getFloat(calibrationKey("NavX"), 0.5f)) * f3;
                f2 -= (fClamp2 - MacroAccessibilityService.this.prefs.getFloat(calibrationKey("NavY"), 0.5f)) * f4;
            }
            return new float[]{MacroAccessibilityService.this.clamp(f, 0.0f, 1.0f), MacroAccessibilityService.this.clamp(f2, 0.0f, 1.0f)};
        }

        private float[] smoothPlayerMapPosition(float f, float f2, long j) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            String string = MacroAccessibilityService.this.prefs.getString("macroMap", "Sw-Moonlit");
            if (!string.equals(this.smoothPlayerMap) || Float.isNaN(this.smoothPlayerX) || Float.isNaN(this.smoothPlayerY)) {
                this.smoothPlayerMap = string;
                this.rawPlayerX = f;
                this.smoothPlayerX = f;
                this.rawPlayerY = f2;
                this.smoothPlayerY = f2;
                this.smoothVelocityY = 0.0f;
                this.smoothVelocityX = 0.0f;
                this.smoothPlayerAt = jCurrentTimeMillis;
                this.smoothNavigateSampleAt = j;
            } else {
                float fMax = Math.max(0.008f, Math.min(0.1f, (jCurrentTimeMillis - this.smoothPlayerAt) / 1000.0f));
                if (j > this.smoothNavigateSampleAt && j > 0) {
                    if (this.smoothNavigateSampleAt > 0) {
                        float fMax2 = Math.max(0.05f, Math.min(1.0f, (j - this.smoothNavigateSampleAt) / 1000.0f));
                        float f3 = 1.0f / ((1.0f / (9.42477f * fMax2)) + 1.0f);
                        float f4 = (f - this.rawPlayerX) / fMax2;
                        float f5 = (f2 - this.rawPlayerY) / fMax2;
                        this.smoothVelocityX += (f4 - this.smoothVelocityX) * f3;
                        this.smoothVelocityY += f3 * (f5 - this.smoothVelocityY);
                    }
                    this.rawPlayerX = f;
                    this.rawPlayerY = f2;
                    this.smoothNavigateSampleAt = j;
                }
                float fAbs = (Math.abs(this.smoothVelocityX) * 2.8f) + 0.55f;
                float fAbs2 = 1.0f / ((1.0f / ((((Math.abs(this.smoothVelocityY) * 2.8f) + 0.55f) * 6.28318f) * fMax)) + 1.0f);
                this.smoothPlayerX += (1.0f / ((1.0f / ((fAbs * 6.28318f) * fMax)) + 1.0f)) * (f - this.smoothPlayerX);
                this.smoothPlayerY += fAbs2 * (f2 - this.smoothPlayerY);
                this.smoothPlayerAt = jCurrentTimeMillis;
            }
            this.playerSmoothing = Math.hypot((double) (f - this.smoothPlayerX), (double) (f2 - this.smoothPlayerY)) > 8.0E-4d;
            postInvalidateDelayed(this.playerSmoothing ? 16L : 32L);
            return new float[]{this.smoothPlayerX, this.smoothPlayerY};
        }

        private void drawWaypointTrail(Canvas canvas, float f, float f2, float f3) {
            if (MacroAccessibilityService.this.prefs.getBoolean("randomMode", false)) {
                return;
            }
            String string = MacroAccessibilityService.this.prefs.getString("waypointTrail", "");
            if (string.isEmpty()) {
                return;
            }
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(f3);
            this.paint.setColor(Color.rgb(60, 225, 255));
            float f4 = -1.0f;
            float f5 = -1.0f;
            for (String str : string.split(";")) {
                String[] strArrSplit = str.split(",");
                if (strArrSplit.length == 2) {
                    try {
                        try {
                            float fMapViewX = MacroAccessibilityService.this.mapViewX(Float.parseFloat(strArrSplit[0]), f);
                            float fMapViewY = MacroAccessibilityService.this.mapViewY(Float.parseFloat(strArrSplit[1]), f2);
                            if (f4 >= 0.0f) {
                                canvas.drawLine(f4, f5, fMapViewX, fMapViewY, this.paint);
                            }
                            f4 = fMapViewX;
                            f5 = fMapViewY;
                        } catch (Exception e) {
                        }
                    } catch (Exception e2) {
                    }
                }
            }
            if (f4 >= 0.0f) {
                this.paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(f4, f5, 1.8f * f3, this.paint);
            }
            this.paint.setStyle(Paint.Style.FILL);
        }

        private void drawMonsterLocations(Canvas canvas, float f, float f2) {
            if (MacroAccessibilityService.this.prefs.getBoolean("learnMap", true)) {
                String string = MacroAccessibilityService.this.prefs.getString(MacroAccessibilityService.this.learningKey("monsters"), "");
                if (string.isEmpty()) {
                    return;
                }
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(2.0f));
                this.paint.setColor(Color.rgb(255, 145, 35));
                for (String str : string.split(";")) {
                    String[] strArrSplit = str.split(",");
                    if (strArrSplit.length == 2) {
                        try {
                            float fMapViewX = MacroAccessibilityService.this.mapViewX(Float.parseFloat(strArrSplit[0]), f);
                            float fMapViewY = MacroAccessibilityService.this.mapViewY(Float.parseFloat(strArrSplit[1]), f2);
                            canvas.drawCircle(fMapViewX, fMapViewY, MacroAccessibilityService.this.dp(7.0f), this.paint);
                            this.paint.setStyle(Paint.Style.FILL);
                            canvas.drawCircle(fMapViewX, fMapViewY, MacroAccessibilityService.this.dp(2.0f), this.paint);
                            this.paint.setStyle(Paint.Style.STROKE);
                        } catch (Exception e) {
                        }
                    }
                }
                this.paint.setStyle(Paint.Style.FILL);
            }
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r14v0 */
        /* JADX WARN: Type inference failed for: r14v1, types: [boolean] */
        /* JADX WARN: Type inference failed for: r14v16 */
        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            int i;
            int i2;
            int i3;
            String[] strArr;
            float f;
            int i4;
            char c;
            int iRgb;
            int iRgb2;
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            String string = MacroAccessibilityService.this.prefs.getString("macroMap", "Sw-Moonlit");
            if (!string.equals(this.loadedMap)) {
                setMap(string);
            }
            float f2 = 0.0f;
            ?? r14 = 0;
            if (this.mapBitmap != null) {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setAlpha(255);
                this.paint.setColor(-1);
                canvas.drawBitmap(this.mapBitmap, (Rect) null, new RectF(0.0f, 0.0f, width, height), this.paint);
                this.paint.setColor(Color.argb(42, 0, 0, 0));
                canvas.drawRect(0.0f, 0.0f, width, height, this.paint);
            } else {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(Color.rgb(20, 30, 37));
                canvas.drawRect(0.0f, 0.0f, width, height, this.paint);
            }
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(1.0f));
            this.paint.setColor(Color.rgb(44, 62, 72));
            char c2 = 1;
            for (int i5 = 1; i5 < 10; i5++) {
                float f3 = i5;
                float f4 = (width * f3) / 10.0f;
                canvas.drawLine(f4, 0.0f, f4, height, this.paint);
                float f5 = (height * f3) / 10.0f;
                canvas.drawLine(0.0f, f5, width, f5, this.paint);
            }
            this.paint.setStyle(Paint.Style.FILL);
            char c3 = 0;
            MacroAccessibilityService.this.drawRandomTrail(canvas, this.paint, width, height, MacroAccessibilityService.this.dp(3.0f));
            drawWaypointTrail(canvas, width, height, MacroAccessibilityService.this.dp(3.0f));
            drawMonsterLocations(canvas, width, height);
            String string2 = MacroAccessibilityService.this.prefs.getString("waypoints", "");
            String[] strArrSplit = string2.isEmpty() ? new String[0] : string2.split(";");
            int i6 = MacroAccessibilityService.this.prefs.getInt("currentWaypoint", -1);
            int length = strArrSplit.length;
            float f6 = -1.0f;
            float f7 = -1.0f;
            int i7 = 0;
            int i8 = 0;
            while (i8 < length) {
                String[] strArrSplit2 = strArrSplit[i8].split(",");
                if (strArrSplit2.length != 2) {
                    i = i7;
                    i2 = i8;
                    i3 = length;
                    strArr = strArrSplit;
                    f = height;
                    i4 = i6;
                    c = c3;
                } else {
                    try {
                        float fMapViewX = MacroAccessibilityService.this.mapViewX(Float.parseFloat(strArrSplit2[r14]), width);
                        float fMapViewY = MacroAccessibilityService.this.mapViewY(Float.parseFloat(strArrSplit2[c2]), height);
                        if (f6 >= f2) {
                            try {
                                this.paint.setStyle(Paint.Style.STROKE);
                                Paint paint = this.paint;
                                if (MacroAccessibilityService.this.prefs.getBoolean("running", r14)) {
                                    try {
                                        iRgb = Color.rgb(55, 235, 190);
                                    } catch (Exception e) {
                                        i = i7;
                                        i2 = i8;
                                        i3 = length;
                                        strArr = strArrSplit;
                                        f = height;
                                        i4 = i6;
                                        c = 0;
                                        i7 = i;
                                        i8 = i2 + 1;
                                        c3 = c;
                                        i6 = i4;
                                        length = i3;
                                        height = f;
                                        strArrSplit = strArr;
                                        f2 = 0.0f;
                                        r14 = 0;
                                        c2 = 1;
                                    }
                                } else {
                                    iRgb = Color.rgb(73, 198, 166);
                                }
                                paint.setColor(iRgb);
                                this.paint.setStrokeWidth(MacroAccessibilityService.this.prefs.getBoolean("running", false) ? MacroAccessibilityService.this.dp(3.0f) : MacroAccessibilityService.this.dp(2.0f));
                                i = i7;
                                i2 = i8;
                                i3 = length;
                                f = height;
                                i4 = i6;
                                strArr = strArrSplit;
                            } catch (Exception e2) {
                                i = i7;
                                i2 = i8;
                                i3 = length;
                                strArr = strArrSplit;
                                f = height;
                                i4 = i6;
                                c = 0;
                                i7 = i;
                                i8 = i2 + 1;
                                c3 = c;
                                i6 = i4;
                                length = i3;
                                height = f;
                                strArrSplit = strArr;
                                f2 = 0.0f;
                                r14 = 0;
                                c2 = 1;
                            }
                            try {
                                canvas.drawLine(f6, f7, fMapViewX, fMapViewY, this.paint);
                            } catch (Exception e3) {
                                c = 0;
                                i7 = i;
                                i8 = i2 + 1;
                                c3 = c;
                                i6 = i4;
                                length = i3;
                                height = f;
                                strArrSplit = strArr;
                                f2 = 0.0f;
                                r14 = 0;
                                c2 = 1;
                            }
                        } else {
                            i = i7;
                            i2 = i8;
                            i3 = length;
                            strArr = strArrSplit;
                            f = height;
                            i4 = i6;
                        }
                        this.paint.setStyle(Paint.Style.FILL);
                        Paint paint2 = this.paint;
                        if (i == i4 && MacroAccessibilityService.this.prefs.getBoolean("running", false)) {
                            iRgb2 = -256;
                        } else if (i == 0) {
                            try {
                                iRgb2 = Color.rgb(105, 168, 255);
                            } catch (Exception e4) {
                                c = 0;
                            }
                        } else {
                            iRgb2 = Color.rgb(245, 168, 75);
                        }
                        paint2.setColor(iRgb2);
                        canvas.drawCircle(fMapViewX, fMapViewY, MacroAccessibilityService.this.dp(8.0f), this.paint);
                        this.paint.setColor(-16777216);
                        this.paint.setTextSize(MacroAccessibilityService.this.dp(10.0f));
                        i7 = i + 1;
                        c = 0;
                        try {
                            canvas.drawText(String.valueOf(i7), fMapViewX - MacroAccessibilityService.this.dp(3.0f), MacroAccessibilityService.this.dp(3.0f) + fMapViewY, this.paint);
                            f6 = fMapViewX;
                            f7 = fMapViewY;
                        } catch (Exception e5) {
                            i7 = i;
                        }
                    } catch (Exception e6) {
                        i = i7;
                        i2 = i8;
                        i3 = length;
                        strArr = strArrSplit;
                        f = height;
                        i4 = i6;
                        c = c3;
                    }
                    i8 = i2 + 1;
                    c3 = c;
                    i6 = i4;
                    length = i3;
                    height = f;
                    strArrSplit = strArr;
                    f2 = 0.0f;
                    r14 = 0;
                    c2 = 1;
                }
                i7 = i;
                i8 = i2 + 1;
                c3 = c;
                i6 = i4;
                length = i3;
                height = f;
                strArrSplit = strArr;
                f2 = 0.0f;
                r14 = 0;
                c2 = 1;
            }
            float[] fArrPlayerMapPosition = playerMapPosition();
            float[] fArrSmoothPlayerMapPosition = smoothPlayerMapPosition(fArrPlayerMapPosition[0], fArrPlayerMapPosition[1], MacroAccessibilityService.this.prefs.getLong("returnNavigateAt", 0L));
            float f8 = fArrSmoothPlayerMapPosition[0] * width;
            float f9 = fArrSmoothPlayerMapPosition[1] * height;
            if (playerPointVisible()) {
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(2.0f));
                this.paint.setColor(-1);
                canvas.drawCircle(f8, f9, MacroAccessibilityService.this.dp(10.0f), this.paint);
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(-16711681);
                canvas.drawCircle(f8, f9, MacroAccessibilityService.this.dp(6.0f), this.paint);
                this.paint.setColor(-1);
                this.paint.setTextSize(MacroAccessibilityService.this.dp(10.0f));
                this.paint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText("PLAYER", f8, f9 + MacroAccessibilityService.this.dp(22.0f), this.paint);
                this.paint.setTextAlign(Paint.Align.LEFT);
            }
        }
    }

    private int systemAccentColor() {
        TypedValue typedValue = new TypedValue();
        if (getTheme().resolveAttribute(android.R.attr.colorAccent, typedValue, true)) {
            return typedValue.data;
        }
        return -16711681;
    }

    private void clearSkillIndicators() {
        SharedPreferences.Editor editorEdit = this.prefs.edit();
        for (int i = 0; i < 6; i++) {
            editorEdit.putBoolean("a" + i + "active", false);
        }
        editorEdit.apply();
    }

    private void resetTimers() {
        for (int i = 0; i < 6; i++) {
            this.attackInitialized[i] = false;
        }
        for (int i2 = 0; i2 < 6; i2++) {
            this.otherInitialized[i2] = false;
        }
        this.attackSequenceIndex = 0;
        this.otherSequenceIndex = 0;
    }

    private void stopBotKeepRoute() {
        if (this.prefs != null) {
            this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("miniHiddenByUser", false).putBoolean("routeWindowVisible", true).putLong("returnNextAt", 0L).putInt("currentWaypoint", -1).apply();
        }
        stopService(new Intent(this, (Class<?>) CaptureService.class));
        removeMinimapOutline();
        this.wasRunning = false;
        this.busy = false;
        this.handler.removeCallbacks(this.tick);
        clearSkillIndicators();
        removePicker();
        if (this.miniWindow != null && this.miniState != null) {
            this.miniState.setText("BOT STOPPED");
            this.miniActions.setText("Skills: idle");
            if (this.miniMapView != null) {
                this.miniMapView.invalidate();
            }
        }
        this.handler.postDelayed(this.tick, 350L);
    }

    private void stopBotKeepMini() {
        if (this.prefs != null) {
            this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putLong("returnNextAt", 0L).putInt("currentWaypoint", -1).apply();
        }
        stopService(new Intent(this, (Class<?>) CaptureService.class));
        removeMinimapOutline();
        this.wasRunning = false;
        this.busy = false;
        this.handler.removeCallbacks(this.tick);
        clearSkillIndicators();
        removePicker();
        if (this.miniWindow != null) {
            this.miniState.setText("BOT STOPPED");
            this.miniActions.setText("Skills: idle");
            this.miniMapView.invalidate();
        }
        if (this.miniTab instanceof TextView) {
            ((TextView) this.miniTab).setText("Bot");
        }
        this.handler.postDelayed(this.tick, 350L);
    }

    private void stopMacro() {
        removeMinimapOutline();
        if (this.prefs != null) {
            this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putLong("returnNextAt", 0L).apply();
        }
        stopService(new Intent(this, (Class<?>) CaptureService.class));
        this.wasRunning = false;
        this.busy = false;
        this.handler.removeCallbacks(this.tick);
        removePicker();
        removeMiniWindow();
        removeMiniTab();
        removeMainTab();
    }

    private int nextSequenceAction(boolean z, long j, boolean z2) {
        int i = z ? this.attackSequenceIndex : this.otherSequenceIndex;
        for (int i2 = 0; i2 < 6; i2++) {
            int i3 = (i + i2) % 6;
            String str = (z ? "a" : "o") + i3;
            if ((z || i3 <= 0 || z2) && this.prefs.getBoolean(str + "on", false)) {
                boolean[] zArr = z ? this.attackInitialized : this.otherInitialized;
                long[] jArr = z ? this.nextAttack : this.nextOther;
                if (!zArr[i3]) {
                    jArr[i3] = ((long) delay(str)) + j;
                    zArr[i3] = true;
                }
                if (j >= jArr[i3]) {
                    return i3;
                }
            }
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float delay(String str) {
        return Math.max(0.0f, parse(this.prefs.getString(str + "delay", "0"), 0.0f)) * 1000.0f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long interval(String str, float f) {
        return (long) (Math.max(0.25f, parse(this.prefs.getString(str + "interval", String.valueOf(f)), f)) * 1000.0f);
    }

    private float pct(String str, String str2) {
        return parse(this.prefs.getString(str, str2), parse(str2, 50.0f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float parse(String str, float f) {
        try {
            return Float.parseFloat(str);
        } catch (Exception e) {
            return f;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public List<Point> parsePoints(String str) {
        ArrayList arrayList = new ArrayList();
        for (String str2 : str.split(";")) {
            String[] strArrSplit = str2.trim().split(",");
            if (strArrSplit.length == 2) {
                try {
                    arrayList.add(new Point(Float.parseFloat(strArrSplit[0]), Float.parseFloat(strArrSplit[1])));
                } catch (Exception e) {
                }
            }
        }
        return arrayList;
    }

    private static class Point {
        final float x;
        final float y;

        Point(float f, float f2) {
            this.x = f;
            this.y = f2;
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.handler.removeCallbacks(this.tick);
        if (this.mainTabReceiver != null) {
            try {
                unregisterReceiver(this.mainTabReceiver);
            } catch (Exception e) {
            }
            this.mainTabReceiver = null;
        }
        removePicker();
        removeMinimapOutline();
        removeMiniWindow();
        removeMiniTab();
        removeMainTab();
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int enabledAttackSkillMask() {
        int i = 0;
        for (int i2 = 0; i2 < 6; i2++) {
            if (this.prefs.getBoolean("a" + i2 + "on", false)) {
                i |= 1 << i2;
            }
        }
        return i;
    }

    private float[] chooseRadiusSafeRandomMove(float f, float f2, float f3, float f4, float f5, float f6) {
        int i;
        int i2;
        float fAtan2 = (float) Math.atan2(f2, f);
        float[] fArr = new float[8];
        float[] fArr2 = new float[8];
        float[] fArr3 = new float[8];
        int[] iArr = new int[8];
        int iNextInt = this.movementRandom.nextInt(8);
        int i3 = 0;
        int i4 = 0;
        for (int i5 = 8; i4 < i5; i5 = 8) {
            int i6 = (iNextInt + i4) % 8;
            double radians = ((i6 % 2 == 0 ? 1.0f : -1.0f) * ((float) Math.toRadians(this.movementRandom.nextInt(59) + 62))) + fAtan2 + this.minimapSteeringRotation;
            int i7 = i3;
            float fCos = ((float) Math.cos(radians)) / Math.max(0.1f, this.joystickAxisX);
            float fSin = ((float) Math.sin(radians)) / Math.max(0.1f, this.joystickAxisY);
            float[] fArr4 = fArr;
            float fHypot = (float) Math.hypot(this.joystickAxisX * fCos, this.joystickAxisY * fSin);
            float f7 = fCos / fHypot;
            float f8 = fSin / fHypot;
            if (f5 < 0.12f && this.joystickAxisX * f7 < 0.0f) {
                i = i7;
                i2 = i4;
            } else if (f5 > 0.88f && this.joystickAxisX * f7 > 0.0f) {
                i = i7;
                i2 = i4;
            } else if (f6 < 0.12f && this.joystickAxisY * f8 < 0.0f) {
                i = i7;
                i2 = i4;
            } else if (f6 <= 0.88f || this.joystickAxisY * f8 <= 0.0f) {
                i = i7;
                i2 = i4;
                float fMin = Math.min(0.65f, (maxMoveInsideReturnRadius(f, f2, f7, f8, f3) * 0.6f) / Math.max(1.0f, f4));
                if (fMin >= 0.2f) {
                    fArr4[i] = f7;
                    fArr2[i] = f8;
                    fArr3[i] = fMin;
                    iArr[i] = i6;
                    i3 = i + 1;
                }
                i4 = i2 + 1;
                fArr = fArr4;
            } else {
                i = i7;
                i2 = i4;
            }
            i3 = i;
            i4 = i2 + 1;
            fArr = fArr4;
        }
        int i8 = i3;
        float[] fArr5 = fArr;
        if (i8 == 0) {
            return null;
        }
        int iNextInt2 = this.movementRandom.nextInt(i8);
        return new float[]{fArr5[iNextInt2], fArr2[iNextInt2], fArr3[iNextInt2], iArr[iNextInt2]};
    }

    private float cosineRotation() {
        return (float) Math.cos(this.minimapSteeringRotation);
    }

    private float sineRotation() {
        return (float) Math.sin(this.minimapSteeringRotation);
    }

    private float maxMoveInsideReturnRadius(float f, float f2, float f3, float f4, float f5) {
        double dAtan2 = ((float) Math.atan2(f4 * this.joystickAxisY, f3 * this.joystickAxisX)) - this.minimapSteeringRotation;
        float fCos = (((float) Math.cos(dAtan2)) * f) + (((float) Math.sin(dAtan2)) * f2);
        float f6 = (fCos * fCos) - (((f * f) + (f2 * f2)) - (f5 * f5));
        if (f6 < 0.0f) {
            return 0.0f;
        }
        return Math.max(0.0f, fCos + ((float) Math.sqrt(f6)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int displayRotation() {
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

    /* JADX INFO: Access modifiers changed from: private */
    public float miniPct(String str, String str2) {
        String str3 = str + "_rot" + displayRotation();
        if (this.prefs.contains(str3)) {
            return this.prefs.getFloat(str3, parse(str2, 50.0f));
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
        return pct(str, str2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dp(float f) {
        return (int) ((f * getResources().getDisplayMetrics().density) + 0.5f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    class Picker extends View {
        float downX;
        float downY;
        int originX;
        int originY;
        final Paint paint;
        final String target;

        Picker(final String str) {
            super(MacroAccessibilityService.this);
            this.paint = new Paint(1);
            this.target = str;
            setOnTouchListener(new View.OnTouchListener() { // from class: com.diablombot.MacroAccessibilityService$Picker$$ExternalSyntheticLambda0
                @Override // android.view.View.OnTouchListener
                public final boolean onTouch(View view, MotionEvent motionEvent) {
                    return this.f$0.m10lambda$new$0$comdiablombotMacroAccessibilityService$Picker(str, view, motionEvent);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$new$0$com-diablombot-MacroAccessibilityService$Picker, reason: not valid java name */
        /* synthetic */ boolean m10lambda$new$0$comdiablombotMacroAccessibilityService$Picker(String str, View view, MotionEvent motionEvent) {
            SharedPreferences.Editor editorPutBoolean;
            String str2;
            SharedPreferences.Editor editorPutBoolean2;
            int iRound;
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) getLayoutParams();
            WindowManager windowManager = (WindowManager) MacroAccessibilityService.this.getSystemService("window");
            if (motionEvent.getAction() == 0) {
                this.downX = motionEvent.getRawX();
                this.downY = motionEvent.getRawY();
                this.originX = layoutParams.x;
                this.originY = layoutParams.y;
                return true;
            }
            if (motionEvent.getAction() == 2) {
                int[] iArrRealScreenSize = MacroAccessibilityService.this.realScreenSize();
                int i = iArrRealScreenSize[0];
                int i2 = iArrRealScreenSize[1];
                if (str.equals("minimapBox")) {
                    layoutParams.x = Math.round(MacroAccessibilityService.this.clamp((this.originX + motionEvent.getRawX()) - this.downX, 0.0f, Math.max(0, i - getWidth())));
                    iRound = Math.round(MacroAccessibilityService.this.clamp((this.originY + motionEvent.getRawY()) - this.downY, 0.0f, Math.max(0, i2 - getHeight())));
                } else {
                    float fClamp = MacroAccessibilityService.this.clamp(((this.originX + motionEvent.getRawX()) - this.downX) + (getWidth() / 2.0f), 0.0f, Math.max(0, i - 1));
                    float fClamp2 = MacroAccessibilityService.this.clamp(((this.originY + motionEvent.getRawY()) - this.downY) + (getHeight() / 2.0f), 0.0f, Math.max(0, i2 - 1));
                    layoutParams.x = Math.round(fClamp - (getWidth() / 2.0f));
                    iRound = Math.round(fClamp2 - (getHeight() / 2.0f));
                }
                layoutParams.y = iRound;
                try {
                    windowManager.updateViewLayout(this, layoutParams);
                } catch (Exception e) {
                }
                return true;
            }
            if (motionEvent.getAction() != 1) {
                return true;
            }
            int[] iArrRealScreenSize2 = MacroAccessibilityService.this.realScreenSize();
            int i3 = iArrRealScreenSize2[0];
            int i4 = iArrRealScreenSize2[1];
            if (str.equals("minimapBox")) {
                WindowManager.LayoutParams layoutParams2 = (WindowManager.LayoutParams) getLayoutParams();
                int iDisplayRotation = MacroAccessibilityService.this.displayRotation();
                editorPutBoolean2 = MacroAccessibilityService.this.prefs.edit().putFloat("miniX_rot" + iDisplayRotation, MacroAccessibilityService.this.clamp((layoutParams2.x * 100.0f) / Math.max(1, i3), 0.0f, 100.0f)).putFloat("miniY_rot" + iDisplayRotation, MacroAccessibilityService.this.clamp((layoutParams2.y * 100.0f) / Math.max(1, i4), 0.0f, 100.0f)).putFloat("miniW_rot" + iDisplayRotation, (getWidth() * 100.0f) / Math.max(1, i3)).putFloat("miniH_rot" + iDisplayRotation, (getHeight() * 100.0f) / Math.max(1, i4)).putInt("miniBoxCalibratedRotation", iDisplayRotation).putString("miniBoxOrientation", iDisplayRotation == 1 ? "landscape_left" : iDisplayRotation == 3 ? "landscape_right" : iDisplayRotation == 2 ? "portrait_upside_down" : "portrait");
            } else {
                getLocationOnScreen(new int[2]);
                float width = r0[0] + (getWidth() / 2.0f);
                float fClamp3 = MacroAccessibilityService.this.clamp((width * 100.0f) / Math.max(1, i3 - 1), 0.0f, 100.0f);
                float fClamp4 = MacroAccessibilityService.this.clamp(((r0[1] + (getHeight() / 2.0f)) * 100.0f) / Math.max(1, i4 - 1), 0.0f, 100.0f);
                if (str.equals("playerScreenAnchor")) {
                    editorPutBoolean = MacroAccessibilityService.this.prefs.edit().putFloat("returnPlayerScreenX", fClamp3).putFloat("returnPlayerScreenY", fClamp4);
                    str2 = "returnPlayerScreenAnchorSet";
                } else if (str.equals("playerMinimapAnchor")) {
                    editorPutBoolean = MacroAccessibilityService.this.prefs.edit().putFloat("returnPlayerAnchorX", MacroAccessibilityService.this.clamp((fClamp3 - MacroAccessibilityService.this.miniPct("miniX", "76")) / Math.max(1.0f, MacroAccessibilityService.this.miniPct("miniW", "15.3")), 0.0f, 1.0f)).putFloat("returnPlayerAnchorY", MacroAccessibilityService.this.clamp((fClamp4 - MacroAccessibilityService.this.miniPct("miniY", "0")) / Math.max(1.0f, MacroAccessibilityService.this.miniPct("miniH", "21")), 0.0f, 1.0f)).putBoolean("returnPlayerAnchorSet", true);
                    str2 = "returnUsePlayerAnchor";
                } else {
                    SharedPreferences.Editor editorPutString = MacroAccessibilityService.this.prefs.edit().putString(MacroAccessibilityService.this.pickerKey(str, true), String.valueOf(fClamp3)).putString(MacroAccessibilityService.this.pickerKey(str, false), String.valueOf(fClamp4)).putString("pickerUpdated", str).putString("picker", "");
                    if (str.equals("health")) {
                        editorPutString.putBoolean("healthPointSet", true).putBoolean("healthColorSampled", false).putBoolean("sampleHealth", true).putLong("sampleHealthAt", System.currentTimeMillis() + 250);
                    }
                    if (str.equals("returnTargetArea")) {
                        editorPutString.putBoolean("returnTargetAreaSet", true);
                    }
                    if (str.equals("returnNavigateArea")) {
                        editorPutString.putBoolean("returnNavigateAreaSet", true);
                    }
                    editorPutString.apply();
                    MacroAccessibilityService.this.lastPicker = "";
                    MacroAccessibilityService.this.removePicker();
                    return true;
                }
                editorPutBoolean2 = editorPutBoolean.putBoolean(str2, true);
            }
            editorPutBoolean2.putString("picker", "").apply();
            MacroAccessibilityService.this.lastPicker = "";
            MacroAccessibilityService.this.removePicker();
            return true;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            Object obj;
            int i;
            super.onDraw(canvas);
            float width = getWidth() / 2.0f;
            float height = getHeight() / 2.0f;
            if (this.target.equals("minimapBox")) {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(Color.argb(28, 150, 255, 110));
                canvas.drawRect(0.0f, 0.0f, getWidth(), getHeight(), this.paint);
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(3.0f));
                this.paint.setColor(Color.rgb(150, 255, 110));
                canvas.drawRect(MacroAccessibilityService.this.dp(2.0f), MacroAccessibilityService.this.dp(2.0f), getWidth() - MacroAccessibilityService.this.dp(2.0f), getHeight() - MacroAccessibilityService.this.dp(2.0f), this.paint);
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setTextAlign(Paint.Align.CENTER);
                this.paint.setTextSize(MacroAccessibilityService.this.dp(12.0f));
                this.paint.setColor(-1);
                canvas.drawText("DRAG MINIMAP BOX", width, height, this.paint);
                return;
            }
            if (this.target.equals("playerMinimapAnchor")) {
                float fDp = MacroAccessibilityService.this.dp(8.0f);
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeCap(Paint.Cap.SQUARE);
                this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(4.0f));
                this.paint.setColor(-16777216);
                float f = width - fDp;
                float f2 = width + fDp;
                canvas.drawLine(f, height, f2, height, this.paint);
                float f3 = height - fDp;
                float f4 = fDp + height;
                canvas.drawLine(width, f3, width, f4, this.paint);
                this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(2.0f));
                this.paint.setColor(-256);
                canvas.drawLine(f, height, f2, height, this.paint);
                canvas.drawLine(width, f3, width, f4, this.paint);
                return;
            }
            this.paint.setStyle(Paint.Style.FILL);
            if (this.target.equals("health")) {
                this.paint.setColor(-16777216);
                canvas.drawCircle(width, height, MacroAccessibilityService.this.dp(13.0f), this.paint);
                this.paint.setColor(-1);
                canvas.drawCircle(width, height, MacroAccessibilityService.this.dp(9.0f), this.paint);
                this.paint.setColor(Color.rgb(255, 45, 45));
                canvas.drawCircle(width, height, MacroAccessibilityService.this.dp(6.0f), this.paint);
                obj = "playerScreenAnchor";
                i = -16777216;
            } else {
                float fDp2 = this.target.equals("playerScreenAnchor") ? MacroAccessibilityService.this.dp(30.0f) : MacroAccessibilityService.this.dp(22.0f);
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeCap(Paint.Cap.SQUARE);
                this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(this.target.equals("playerScreenAnchor") ? 14.0f : 11.0f));
                this.paint.setColor(-16777216);
                float f5 = width - fDp2;
                float f6 = height - fDp2;
                float f7 = width + fDp2;
                float f8 = height + fDp2;
                obj = "playerScreenAnchor";
                i = -16777216;
                canvas.drawLine(f5, f6, f7, f8, this.paint);
                canvas.drawLine(f5, f8, f7, f6, this.paint);
                this.paint.setStrokeWidth(MacroAccessibilityService.this.dp(this.target.equals(obj) ? 8.0f : 6.0f));
                this.paint.setColor(this.target.equals(obj) ? -256 : Color.rgb(255, 45, 45));
                canvas.drawLine(f5, f6, f7, f8, this.paint);
                canvas.drawLine(f5, f8, f7, f6, this.paint);
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(-1);
                canvas.drawCircle(width, height, MacroAccessibilityService.this.dp(3.0f), this.paint);
            }
            this.paint.setColor(i);
            this.paint.setTextAlign(Paint.Align.CENTER);
            this.paint.setTextSize(MacroAccessibilityService.this.dp(10.0f));
            String upperCase = this.target.equals(obj) ? "PLAYER X" : this.target.toUpperCase(Locale.US);
            canvas.drawText(upperCase, width, MacroAccessibilityService.this.dp(31.0f) + height, this.paint);
            this.paint.setColor(-1);
            canvas.drawText(upperCase, width, height + MacroAccessibilityService.this.dp(30.0f), this.paint);
        }
    }
}
