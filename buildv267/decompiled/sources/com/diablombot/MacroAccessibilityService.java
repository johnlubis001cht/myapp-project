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
    private static final long MINIMAP_EXPLORE_DURATION_MS = 5000;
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
    private final byte[][][] blockedMoveCount = (byte[][][]) Array.newInstance((Class<?>) byte.class, EDGE_GRID_SIZE, EDGE_GRID_SIZE, 8);
    private final byte[][][] visitedMoveCount = (byte[][][]) Array.newInstance((Class<?>) byte.class, EDGE_GRID_SIZE, EDGE_GRID_SIZE, 8);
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
        MiniMapView miniMapView = this.miniMapView;
        if (miniMapView != null) {
            miniMapView.postInvalidate();
        }
        View view = this.miniWindow;
        if (view != null && this.miniWm != null) {
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) view.getLayoutParams();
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
        SharedPreferences sharedPreferences;
        if (keyEvent.getKeyCode() == 25 && keyEvent.getAction() == 0 && (sharedPreferences = this.prefs) != null && sharedPreferences.getBoolean("running", false)) {
            stopBotKeepMini();
            return true;
        }
        return super.onKeyEvent(keyEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:1067:0x2374  */
    /* JADX WARN: Removed duplicated region for block: B:1082:0x2562  */
    /* JADX WARN: Removed duplicated region for block: B:1160:0x2803  */
    /* JADX WARN: Removed duplicated region for block: B:1174:0x2878  */
    /* JADX WARN: Removed duplicated region for block: B:1175:0x2880  */
    /* JADX WARN: Removed duplicated region for block: B:1179:0x2890  */
    /* JADX WARN: Removed duplicated region for block: B:1180:0x2898  */
    /* JADX WARN: Removed duplicated region for block: B:1185:0x28f1  */
    /* JADX WARN: Removed duplicated region for block: B:1186:0x28fc A[PHI: r49 r50 r53 r54 r55 r58 r59
      0x28fc: PHI (r49v10 int) = (r49v8 int), (r49v11 int) binds: [B:1184:0x28ef, B:1169:0x285c] A[DONT_GENERATE, DONT_INLINE]
      0x28fc: PHI (r50v6 int[]) = (r50v4 int[]), (r50v7 int[]) binds: [B:1184:0x28ef, B:1169:0x285c] A[DONT_GENERATE, DONT_INLINE]
      0x28fc: PHI (r53v6 float[]) = (r53v4 float[]), (r53v7 float[]) binds: [B:1184:0x28ef, B:1169:0x285c] A[DONT_GENERATE, DONT_INLINE]
      0x28fc: PHI (r54v6 float[]) = (r54v4 float[]), (r54v7 float[]) binds: [B:1184:0x28ef, B:1169:0x285c] A[DONT_GENERATE, DONT_INLINE]
      0x28fc: PHI (r55v4 int) = (r55v3 int), (r55v5 int) binds: [B:1184:0x28ef, B:1169:0x285c] A[DONT_GENERATE, DONT_INLINE]
      0x28fc: PHI (r58v9 float[]) = (r58v7 float[]), (r58v10 float[]) binds: [B:1184:0x28ef, B:1169:0x285c] A[DONT_GENERATE, DONT_INLINE]
      0x28fc: PHI (r59v5 int) = (r59v3 int), (r59v6 int) binds: [B:1184:0x28ef, B:1169:0x285c] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:1204:0x2a16  */
    /* JADX WARN: Removed duplicated region for block: B:1229:0x2b0c  */
    /* JADX WARN: Removed duplicated region for block: B:1234:0x2b30  */
    /* JADX WARN: Removed duplicated region for block: B:1238:0x2b3c  */
    /* JADX WARN: Removed duplicated region for block: B:1239:0x2b3f  */
    /* JADX WARN: Removed duplicated region for block: B:1242:0x2b4a A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:1268:0x2c58  */
    /* JADX WARN: Removed duplicated region for block: B:1273:0x2c60  */
    /* JADX WARN: Removed duplicated region for block: B:127:0x055b  */
    /* JADX WARN: Removed duplicated region for block: B:1285:0x2cc8  */
    /* JADX WARN: Removed duplicated region for block: B:1288:0x2cee A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:1290:0x2cf7  */
    /* JADX WARN: Removed duplicated region for block: B:1292:0x2cfb  */
    /* JADX WARN: Removed duplicated region for block: B:1294:0x2d98  */
    /* JADX WARN: Removed duplicated region for block: B:1296:0x2da2  */
    /* JADX WARN: Removed duplicated region for block: B:1305:0x2ce8 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:133:0x0575  */
    /* JADX WARN: Removed duplicated region for block: B:147:0x05d2  */
    /* JADX WARN: Removed duplicated region for block: B:150:0x05e8  */
    /* JADX WARN: Removed duplicated region for block: B:153:0x05ef  */
    /* JADX WARN: Removed duplicated region for block: B:156:0x05f8  */
    /* JADX WARN: Removed duplicated region for block: B:159:0x060b  */
    /* JADX WARN: Removed duplicated region for block: B:162:0x0611 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:165:0x0616  */
    /* JADX WARN: Removed duplicated region for block: B:168:0x0622  */
    /* JADX WARN: Removed duplicated region for block: B:171:0x0637  */
    /* JADX WARN: Removed duplicated region for block: B:175:0x067f  */
    /* JADX WARN: Removed duplicated region for block: B:178:0x0695  */
    /* JADX WARN: Removed duplicated region for block: B:182:0x06a5 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:185:0x06ab  */
    /* JADX WARN: Removed duplicated region for block: B:191:0x06bf  */
    /* JADX WARN: Removed duplicated region for block: B:195:0x06d5  */
    /* JADX WARN: Removed duplicated region for block: B:202:0x0710  */
    /* JADX WARN: Removed duplicated region for block: B:204:0x0724  */
    /* JADX WARN: Removed duplicated region for block: B:211:0x0829  */
    /* JADX WARN: Removed duplicated region for block: B:214:0x083e  */
    /* JADX WARN: Removed duplicated region for block: B:218:0x08a1 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:221:0x08a7  */
    /* JADX WARN: Removed duplicated region for block: B:224:0x08ba  */
    /* JADX WARN: Removed duplicated region for block: B:227:0x08e7  */
    /* JADX WARN: Removed duplicated region for block: B:230:0x08ec  */
    /* JADX WARN: Removed duplicated region for block: B:231:0x0900  */
    /* JADX WARN: Removed duplicated region for block: B:233:0x0906  */
    /* JADX WARN: Removed duplicated region for block: B:236:0x090c  */
    /* JADX WARN: Removed duplicated region for block: B:238:0x090f  */
    /* JADX WARN: Removed duplicated region for block: B:241:0x0915  */
    /* JADX WARN: Removed duplicated region for block: B:243:0x0918  */
    /* JADX WARN: Removed duplicated region for block: B:253:0x095e  */
    /* JADX WARN: Removed duplicated region for block: B:257:0x096c  */
    /* JADX WARN: Removed duplicated region for block: B:263:0x097f  */
    /* JADX WARN: Removed duplicated region for block: B:266:0x098e  */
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
    /* JADX WARN: Removed duplicated region for block: B:338:0x0b12  */
    /* JADX WARN: Removed duplicated region for block: B:358:0x0bd0  */
    /* JADX WARN: Removed duplicated region for block: B:362:0x0bd8  */
    /* JADX WARN: Removed duplicated region for block: B:385:0x0c74  */
    /* JADX WARN: Removed duplicated region for block: B:389:0x0c82  */
    /* JADX WARN: Removed duplicated region for block: B:392:0x0c91 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:397:0x0ca0  */
    /* JADX WARN: Removed duplicated region for block: B:400:0x0cd8 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:408:0x0d06  */
    /* JADX WARN: Removed duplicated region for block: B:464:0x0e66  */
    /* JADX WARN: Removed duplicated region for block: B:467:0x0e8c  */
    /* JADX WARN: Removed duplicated region for block: B:474:0x0eb9  */
    /* JADX WARN: Removed duplicated region for block: B:477:0x0ec1 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:499:0x0f28  */
    /* JADX WARN: Removed duplicated region for block: B:500:0x0f2a  */
    /* JADX WARN: Removed duplicated region for block: B:504:0x0f36  */
    /* JADX WARN: Removed duplicated region for block: B:509:0x0f51  */
    /* JADX WARN: Removed duplicated region for block: B:510:0x0f53  */
    /* JADX WARN: Removed duplicated region for block: B:513:0x0f69  */
    /* JADX WARN: Removed duplicated region for block: B:514:0x0f6c  */
    /* JADX WARN: Removed duplicated region for block: B:518:0x0f79 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:525:0x0f8f  */
    /* JADX WARN: Removed duplicated region for block: B:527:0x0f92  */
    /* JADX WARN: Removed duplicated region for block: B:533:0x0fa2  */
    /* JADX WARN: Removed duplicated region for block: B:534:0x0fd3  */
    /* JADX WARN: Removed duplicated region for block: B:536:0x0fe7 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:549:0x10b7  */
    /* JADX WARN: Removed duplicated region for block: B:552:0x10e0  */
    /* JADX WARN: Removed duplicated region for block: B:553:0x10e2  */
    /* JADX WARN: Removed duplicated region for block: B:556:0x10e7  */
    /* JADX WARN: Removed duplicated region for block: B:563:0x1102  */
    /* JADX WARN: Removed duplicated region for block: B:566:0x1108  */
    /* JADX WARN: Removed duplicated region for block: B:67:0x027b  */
    /* JADX WARN: Removed duplicated region for block: B:738:0x14e3  */
    /* JADX WARN: Removed duplicated region for block: B:741:0x14f4 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:77:0x0302  */
    /* JADX WARN: Removed duplicated region for block: B:948:0x1d68  */
    /* JADX WARN: Removed duplicated region for block: B:949:0x1d6b  */
    /* JADX WARN: Removed duplicated region for block: B:951:0x1d71  */
    /* JADX WARN: Removed duplicated region for block: B:964:0x1e34  */
    /* JADX WARN: Removed duplicated region for block: B:970:0x1e59  */
    /* JADX WARN: Removed duplicated region for block: B:971:0x1e5c  */
    /* JADX WARN: Removed duplicated region for block: B:976:0x1e80  */
    /* JADX WARN: Removed duplicated region for block: B:979:0x1e85  */
    /* JADX WARN: Removed duplicated region for block: B:980:0x1e8e  */
    /* JADX WARN: Removed duplicated region for block: B:983:0x1ec5  */
    /* JADX WARN: Removed duplicated region for block: B:984:0x1ed0  */
    /* JADX WARN: Removed duplicated region for block: B:987:0x1ed9  */
    /* JADX WARN: Removed duplicated region for block: B:988:0x1ee4  */
    /* JADX WARN: Removed duplicated region for block: B:991:0x1ef7  */
    /* JADX WARN: Removed duplicated region for block: B:992:0x1f09  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public void step() {
        /*
            Method dump skipped, instruction units count: 11777
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.diablombot.MacroAccessibilityService.step():void");
    }

    private int nextRandomExploreDirection() {
        int[] iArr;
        if (this.randomExploreDirectionBagIndex >= this.randomExploreDirectionBag.length) {
            int i = 0;
            while (true) {
                iArr = this.randomExploreDirectionBag;
                if (i >= iArr.length) {
                    break;
                }
                iArr[i] = i;
                i++;
            }
            for (int length = iArr.length - 1; length > 0; length--) {
                int iNextInt = this.movementRandom.nextInt(length + 1);
                int[] iArr2 = this.randomExploreDirectionBag;
                int i2 = iArr2[length];
                iArr2[length] = iArr2[iNextInt];
                iArr2[iNextInt] = i2;
            }
            if (this.randomExploreDirectionBag[0] == this.lastRandomExploreDirection) {
                int iNextInt2 = this.movementRandom.nextInt(r1.length - 1) + 1;
                int[] iArr3 = this.randomExploreDirectionBag;
                int i3 = iArr3[0];
                iArr3[0] = iArr3[iNextInt2];
                iArr3[iNextInt2] = i3;
            }
            this.randomExploreDirectionBagIndex = 0;
        }
        int[] iArr4 = this.randomExploreDirectionBag;
        int i4 = this.randomExploreDirectionBagIndex;
        this.randomExploreDirectionBagIndex = i4 + 1;
        int i5 = iArr4[i4];
        this.lastRandomExploreDirection = i5;
        return i5;
    }

    private int nextRandomDirectionIndex(float f, float f2) {
        int i;
        int[] iArr;
        int length;
        int[] iArr2;
        if (this.randomDirectionBagIndex >= this.randomDirectionBag.length) {
            int i2 = 0;
            while (true) {
                iArr2 = this.randomDirectionBag;
                if (i2 >= iArr2.length) {
                    break;
                }
                iArr2[i2] = i2;
                i2++;
            }
            for (int length2 = iArr2.length - 1; length2 > 0; length2--) {
                int iNextInt = this.movementRandom.nextInt(length2 + 1);
                int[] iArr3 = this.randomDirectionBag;
                int i3 = iArr3[length2];
                iArr3[length2] = iArr3[iNextInt];
                iArr3[iNextInt] = i3;
            }
            this.randomDirectionBagIndex = 0;
        }
        int iGridCell = gridCell(f);
        int iGridCell2 = gridCell(f2);
        int i4 = this.randomDirectionBagIndex;
        this.randomDirectionBagIndex = i4 + 1;
        this.edgeAvoidingMove = false;
        int[] iArr4 = new int[8];
        int i5 = Integer.MAX_VALUE;
        int i6 = 0;
        int i7 = 0;
        byte b = 2147483647;
        while (true) {
            int[] iArr5 = this.randomDirectionBag;
            if (i6 >= iArr5.length) {
                break;
            }
            int i8 = iArr5[(i4 + i6) % iArr5.length];
            int iPredictedHeading = predictedHeading(i8);
            if (directionBlockedNear(iGridCell, iGridCell2, iPredictedHeading)) {
                this.edgeAvoidingMove = true;
            } else {
                byte b2 = this.visitedMoveCount[iGridCell2][iGridCell][iPredictedHeading];
                if (b2 < b) {
                    i7 = 0;
                    b = b2;
                }
                if (b2 == b) {
                    iArr4[i7] = i8;
                    i7++;
                }
            }
            i6++;
        }
        if (i7 <= 0) {
            i = -1;
        } else {
            i = iArr4[this.movementRandom.nextInt(i7)];
            int i9 = 0;
            while (true) {
                iArr = this.randomDirectionBag;
                if (i9 >= iArr.length) {
                    length = i4;
                    break;
                }
                int i10 = i4 + i9;
                if (iArr[i10 % iArr.length] == i) {
                    length = i10 % iArr.length;
                    break;
                }
                i9++;
            }
            int i11 = iArr[i4];
            iArr[i4] = i;
            iArr[length] = i11;
        }
        if (i < 0) {
            int[] iArr6 = new int[8];
            int i12 = 0;
            for (int i13 = 0; i13 < 8; i13++) {
                int iBlockedScoreNear = blockedScoreNear(iGridCell, iGridCell2, predictedHeading(i13));
                if (iBlockedScoreNear < i5) {
                    i12 = 0;
                    i5 = iBlockedScoreNear;
                }
                if (iBlockedScoreNear == i5) {
                    iArr6[i12] = i13;
                    i12++;
                }
            }
            i = iArr6[this.movementRandom.nextInt(Math.max(1, i12))];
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
        SharedPreferences sharedPreferences = this.prefs;
        return "learned_" + (sharedPreferences != null ? sharedPreferences.getString("macroMap", "Sw-Moonlit") : "Sw-Moonlit").replaceAll("[^A-Za-z0-9]", "_") + "_" + str;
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
        To view partially-correct add '--show-bad-code' argument
    */
    private void recordMonsterLocation(float r13, float r14) {
        /*
            Method dump skipped, instruction units count: 326
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.diablombot.MacroAccessibilityService.recordMonsterLocation(float, float):void");
    }

    private boolean hasRevisitMonsterLocation(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        return nearestMonsterLocation(f, f2, f3, f4, f5, f6, f7, f8) != null;
    }

    private float[] nearestMonsterLocation(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        boolean z;
        char c;
        double d;
        float f9;
        float f10;
        float f11;
        float f12 = f7;
        String string = this.prefs.getString(learningKey("monsters"), "");
        float[] fArr = null;
        if (string.isEmpty()) {
            return null;
        }
        float f13 = this.prefs.getFloat("learningIgnoredX", -10.0f);
        float f14 = this.prefs.getFloat("learningIgnoredY", -10.0f);
        char c2 = 1;
        char c3 = 0;
        boolean z2 = this.prefs.getLong("learningIgnoreUntil", 0L) > System.currentTimeMillis();
        double d2 = Double.MAX_VALUE;
        String[] strArrSplit = string.split(";");
        int length = strArrSplit.length;
        int i = 0;
        while (i < length) {
            String[] strArrSplit2 = strArrSplit[i].split(",");
            if (strArrSplit2.length != 2) {
                z = z2;
                d = d2;
                f9 = f14;
            } else {
                try {
                    f10 = Float.parseFloat(strArrSplit2[c3]);
                    f11 = Float.parseFloat(strArrSplit2[c2]);
                } catch (Exception e) {
                    z = z2;
                    c = c3;
                    d = d2;
                    f9 = f14;
                }
                if (z2) {
                    d = d2;
                    f9 = f14;
                    z = z2;
                    try {
                        if (Math.hypot(f10 - f13, f11 - f14) < 0.035d) {
                        }
                    } catch (Exception e2) {
                        c = 0;
                        c2 = 1;
                        i++;
                        f12 = f7;
                        c3 = c;
                        f14 = f9;
                        d2 = d;
                        z2 = z;
                    }
                    i++;
                    f12 = f7;
                    c3 = c;
                    f14 = f9;
                    d2 = d;
                    z2 = z;
                } else {
                    z = z2;
                    d = d2;
                    f9 = f14;
                }
                if (f12 <= 0.0f || Math.hypot((f10 - f3) * f5, (f11 - f4) * f6) <= f12) {
                    double d3 = (f10 - f) * f5;
                    double d4 = (f11 - f2) * f6;
                    if (Math.hypot(d3, d4) <= f8) {
                        try {
                            double dHypot = Math.hypot(d3, d4);
                            if (dHypot < d) {
                                try {
                                    float[] fArr2 = new float[2];
                                    c = 0;
                                    try {
                                        fArr2[0] = f10;
                                        c2 = 1;
                                    } catch (Exception e3) {
                                        c2 = 1;
                                        d = dHypot;
                                        i++;
                                        f12 = f7;
                                        c3 = c;
                                        f14 = f9;
                                        d2 = d;
                                        z2 = z;
                                    }
                                    try {
                                        fArr2[1] = f11;
                                        fArr = fArr2;
                                    } catch (Exception e4) {
                                        d = dHypot;
                                    }
                                } catch (Exception e5) {
                                    c = 0;
                                }
                            } else {
                                c = 0;
                                c2 = 1;
                                dHypot = d;
                            }
                            d = dHypot;
                        } catch (Exception e6) {
                            c = 0;
                            c2 = 1;
                        }
                    }
                    i++;
                    f12 = f7;
                    c3 = c;
                    f14 = f9;
                    d2 = d;
                    z2 = z;
                }
            }
            c = 0;
            c2 = 1;
            i++;
            f12 = f7;
            c3 = c;
            f14 = f9;
            d2 = d;
            z2 = z;
        }
        return fArr;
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
                    byte[] bArr = this.blockedMoveCount[iMax][iMax2];
                    byte b = bArr[i3];
                    if (b < 3) {
                        bArr[i3] = (byte) (b + 1);
                    }
                } else {
                    byte[] bArr2 = this.blockedMoveCount[iMax][iMax2];
                    byte b2 = bArr2[i3];
                    if (b2 > 0) {
                        bArr2[i3] = (byte) (b2 - 1);
                    }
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
        int i = this.pendingRandomDirection;
        if (i < 0 || i >= 8) {
            return;
        }
        int iGridCell = gridCell(this.randomMoveStartX);
        int iGridCell2 = gridCell(this.randomMoveStartY);
        if (z) {
            updateBlockedNeighborhood(iGridCell, iGridCell2, headingIndex(f, f2), false);
            int iLearnedHeadingForInput = learnedHeadingForInput(this.pendingRandomDirection);
            byte[] bArr = this.visitedMoveCount[iGridCell2][iGridCell];
            byte b = bArr[iLearnedHeadingForInput];
            if (b < 9) {
                bArr[iLearnedHeadingForInput] = (byte) (b + 1);
            }
            float fHypot = (float) Math.hypot(f, f2);
            if (fHypot > 1.0E-4f) {
                float f3 = f / fHypot;
                float f4 = f2 / fHypot;
                int i2 = this.pendingRandomDirection;
                if (this.learnedMoveHeading[i2]) {
                    float f5 = (this.learnedMoveHeadingX[i2] * 0.35f) + (f3 * 0.65f);
                    float f6 = (this.learnedMoveHeadingY[i2] * 0.35f) + (f4 * 0.65f);
                    float fHypot2 = (float) Math.hypot(f5, f6);
                    float f7 = f5 / fHypot2;
                    f4 = f6 / fHypot2;
                    f3 = f7;
                }
                this.learnedMoveHeadingX[i2] = f3;
                this.learnedMoveHeadingY[i2] = f4;
                this.learnedMoveHeading[i2] = true;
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
        if (!this.prefs.getBoolean("randomMode", false) || !this.prefs.getBoolean("returnEnabled", false) || this.lostTargetReturning) {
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
        float f6 = f3 * this.joystickAxisX;
        float f7 = f4 * this.joystickAxisY;
        float fHypot = (float) Math.hypot(f6, f7);
        if (fHypot < 0.5f) {
            return;
        }
        this.lastJoystickMoveX = f3;
        this.lastJoystickMoveY = f4;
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
                this.targetRecoveryMoves.remove(r0.size() - 1);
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
        this.skillCountWaypointIndex = i;
        this.attacksAtWaypoint = 0;
        this.progressWaypoint = i;
        this.bestWaypointDistance = Float.MAX_VALUE;
        this.waypointProgressAt = j;
        if (z2) {
            sb = new StringBuilder().append("SKIPPING WAYPOINT ").append(i2);
            str = " · NEXT ";
        } else {
            if (i == 0) {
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
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences == null) {
            return;
        }
        if (sharedPreferences.getBoolean("mainMinimized", false)) {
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
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda0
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
        View view = this.mainTab;
        if (view != null) {
            try {
                this.miniWm.removeView(view);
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
        View view = this.minimapOutline;
        if (view == null) {
            View view2 = new View(this) { // from class: com.diablombot.MacroAccessibilityService.5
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
                        MacroAccessibilityService macroAccessibilityService = MacroAccessibilityService.this;
                        float fClamp = fMiniPct + (macroAccessibilityService.clamp(macroAccessibilityService.prefs.getFloat("returnPlayerAnchorX", 0.5f), 0.0f, 1.0f) * (fMiniPct3 - fMiniPct));
                        MacroAccessibilityService macroAccessibilityService2 = MacroAccessibilityService.this;
                        float fClamp2 = (macroAccessibilityService2.clamp(macroAccessibilityService2.prefs.getFloat("returnPlayerAnchorY", 0.5f), 0.0f, 1.0f) * (fMiniPct4 - fMiniPct2)) + fMiniPct2;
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
            this.minimapOutline = view2;
            view2.setWillNotDraw(false);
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
        view.invalidate();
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
            TextView textView2 = new TextView(this);
            this.miniState = textView2;
            textView2.setTextColor(-1);
            this.miniState.setTextSize(12.0f);
            linearLayout.addView(this.miniState);
            TextView textView3 = new TextView(this);
            this.miniActions = textView3;
            textView3.setTextColor(Color.rgb(255, 235, 100));
            this.miniActions.setTextSize(12.0f);
            linearLayout.addView(this.miniActions);
            TextView textView4 = new TextView(this);
            this.miniTargetStatus = textView4;
            textView4.setTextColor(Color.rgb(110, 255, 170));
            this.miniTargetStatus.setTextSize(12.0f);
            this.miniTargetStatus.setTypeface(null, 1);
            this.miniTargetStatus.setVisibility(8);
            linearLayout.addView(this.miniTargetStatus);
            this.miniWindow = linearLayout;
            this.miniWm = (WindowManager) getSystemService("window");
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(dp(260.0f), -2, 2032, 40, -3);
            layoutParams.gravity = 51;
            int iDp = this.miniWindowX;
            if (iDp < 0) {
                iDp = dp(12.0f);
            }
            layoutParams.x = iDp;
            int iDp2 = this.miniWindowY;
            if (iDp2 < 0) {
                iDp2 = dp(70.0f);
            }
            layoutParams.y = iDp2;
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
        Button button6 = this.miniStartButton;
        if (button6 != null) {
            button6.setEnabled(!this.prefs.getBoolean("running", false));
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
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MacroAccessibilityService$$ExternalSyntheticLambda1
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
        View view = this.miniTab;
        if (view != null) {
            try {
                this.miniWm.removeView(view);
            } catch (Exception e) {
            }
            this.miniTab = null;
        }
    }

    private void removeMiniWindow() {
        View view = this.miniWindow;
        if (view != null) {
            try {
                this.miniWm.removeView(view);
            } catch (Exception e) {
            }
            this.miniWindow = null;
            this.miniMapView = null;
            this.miniState = null;
            this.miniActions = null;
            this.miniTargetStatus = null;
            this.miniStartButton = null;
        }
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences != null) {
            sharedPreferences.edit().putBoolean("routeWindowVisible", false).apply();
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
                MacroAccessibilityService macroAccessibilityService = MacroAccessibilityService.this;
                float fClamp = macroAccessibilityService.clamp((macroAccessibilityService.prefs.getFloat("returnNavigateX", 50.0f) - fMiniPct) / fMax, 0.0f, 1.0f);
                MacroAccessibilityService macroAccessibilityService2 = MacroAccessibilityService.this;
                float fClamp2 = macroAccessibilityService2.clamp((macroAccessibilityService2.prefs.getFloat("returnNavigateY", 50.0f) - fMiniPct2) / fMax2, 0.0f, 1.0f);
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
                long j2 = this.smoothNavigateSampleAt;
                if (j > j2 && j > 0) {
                    if (j2 > 0) {
                        float fMax2 = Math.max(0.05f, Math.min(1.0f, (j - j2) / 1000.0f));
                        float f3 = 1.0f / ((1.0f / (9.42477f * fMax2)) + 1.0f);
                        float f4 = (f - this.rawPlayerX) / fMax2;
                        float f5 = (f2 - this.rawPlayerY) / fMax2;
                        float f6 = this.smoothVelocityX;
                        this.smoothVelocityX = f6 + ((f4 - f6) * f3);
                        float f7 = this.smoothVelocityY;
                        this.smoothVelocityY = f7 + (f3 * (f5 - f7));
                    }
                    this.rawPlayerX = f;
                    this.rawPlayerY = f2;
                    this.smoothNavigateSampleAt = j;
                }
                float fAbs = (Math.abs(this.smoothVelocityX) * 2.8f) + 0.55f;
                float fAbs2 = 1.0f / ((1.0f / ((((Math.abs(this.smoothVelocityY) * 2.8f) + 0.55f) * 6.28318f) * fMax)) + 1.0f);
                float f8 = this.smoothPlayerX;
                this.smoothPlayerX = f8 + ((1.0f / ((1.0f / ((fAbs * 6.28318f) * fMax)) + 1.0f)) * (f - f8));
                float f9 = this.smoothPlayerY;
                this.smoothPlayerY = f9 + (fAbs2 * (f2 - f9));
                this.smoothPlayerAt = jCurrentTimeMillis;
            }
            boolean z = Math.hypot((double) (f - this.smoothPlayerX), (double) (f2 - this.smoothPlayerY)) > 8.0E-4d;
            this.playerSmoothing = z;
            postInvalidateDelayed(z ? 16L : 32L);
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
        /* JADX WARN: Type inference failed for: r14v18 */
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
            float fDp;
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
            MacroAccessibilityService.this.drawRandomTrail(canvas, this.paint, width, height, r2.dp(3.0f));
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
                                Paint paint2 = this.paint;
                                if (MacroAccessibilityService.this.prefs.getBoolean("running", false)) {
                                    try {
                                        fDp = MacroAccessibilityService.this.dp(3.0f);
                                    } catch (Exception e2) {
                                        i2 = i8;
                                        i3 = length;
                                        strArr = strArrSplit;
                                        f = height;
                                        i4 = i6;
                                        c = 0;
                                        i = i7;
                                    }
                                } else {
                                    try {
                                        fDp = MacroAccessibilityService.this.dp(2.0f);
                                    } catch (Exception e3) {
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
                                }
                                paint2.setStrokeWidth(fDp);
                                i = i7;
                                i2 = i8;
                                i3 = length;
                                f = height;
                                i4 = i6;
                                strArr = strArrSplit;
                                try {
                                    canvas.drawLine(f6, f7, fMapViewX, fMapViewY, this.paint);
                                } catch (Exception e4) {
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
                            } catch (Exception e5) {
                                i = i7;
                                i2 = i8;
                                i3 = length;
                                strArr = strArrSplit;
                                f = height;
                                i4 = i6;
                                c = c3;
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
                        Paint paint3 = this.paint;
                        if (i == i4 && MacroAccessibilityService.this.prefs.getBoolean("running", false)) {
                            iRgb2 = -256;
                        } else if (i == 0) {
                            try {
                                iRgb2 = Color.rgb(105, 168, 255);
                            } catch (Exception e6) {
                                c = 0;
                            }
                        } else {
                            iRgb2 = Color.rgb(245, 168, 75);
                        }
                        paint3.setColor(iRgb2);
                        canvas.drawCircle(fMapViewX, fMapViewY, MacroAccessibilityService.this.dp(8.0f), this.paint);
                        this.paint.setColor(-16777216);
                        this.paint.setTextSize(MacroAccessibilityService.this.dp(10.0f));
                        i7 = i + 1;
                        c = 0;
                        try {
                            canvas.drawText(String.valueOf(i7), fMapViewX - MacroAccessibilityService.this.dp(3.0f), MacroAccessibilityService.this.dp(3.0f) + fMapViewY, this.paint);
                            f6 = fMapViewX;
                            f7 = fMapViewY;
                        } catch (Exception e7) {
                            i7 = i;
                        }
                    } catch (Exception e8) {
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
        TextView textView;
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences != null) {
            sharedPreferences.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("miniHiddenByUser", false).putBoolean("routeWindowVisible", true).putLong("returnNextAt", 0L).putInt("currentWaypoint", -1).apply();
        }
        stopService(new Intent(this, (Class<?>) CaptureService.class));
        removeMinimapOutline();
        this.wasRunning = false;
        this.busy = false;
        this.handler.removeCallbacks(this.tick);
        clearSkillIndicators();
        removePicker();
        if (this.miniWindow != null && (textView = this.miniState) != null) {
            textView.setText("BOT STOPPED");
            this.miniActions.setText("Skills: idle");
            MiniMapView miniMapView = this.miniMapView;
            if (miniMapView != null) {
                miniMapView.invalidate();
            }
        }
        this.handler.postDelayed(this.tick, 350L);
    }

    private void stopBotKeepMini() {
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences != null) {
            sharedPreferences.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putLong("returnNextAt", 0L).putInt("currentWaypoint", -1).apply();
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
        View view = this.miniTab;
        if (view instanceof TextView) {
            ((TextView) view).setText("Bot");
        }
        this.handler.postDelayed(this.tick, 350L);
    }

    private void stopMacro() {
        removeMinimapOutline();
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences != null) {
            sharedPreferences.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("returnNavigateFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putLong("returnNextAt", 0L).apply();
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
        BroadcastReceiver broadcastReceiver = this.mainTabReceiver;
        if (broadcastReceiver != null) {
            try {
                unregisterReceiver(broadcastReceiver);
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
