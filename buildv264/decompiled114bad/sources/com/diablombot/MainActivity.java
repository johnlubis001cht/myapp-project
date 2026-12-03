package com.diablombot;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final int CAPTURE_REQUEST = 741;
    private static final int STORAGE_REQUEST = 781;
    private EditText arrival;
    private CheckBox autoMining;
    private EditText healthBottom;
    private EditText healthLeft;
    private EditText healthRight;
    private EditText healthTop;
    private CheckBox learnMap;
    private WaypointView map;
    private EditText markerTolerance;
    private EditText miniH;
    private EditText miniW;
    private EditText miniX;
    private EditText miniY;
    private EditText minimapReturnRadius;
    private EditText minimapStickMoveX;
    private EditText minimapStickMoveY;
    private SharedPreferences prefs;
    private EditText randomDelay;
    private EditText randomDuration;
    private CheckBox randomMode;
    private EditText randomRadius;
    private EditText randomRouteRadius;
    private CheckBox returnEnabled;
    private CheckBox returnUsePlayerAnchor;
    private TextView status;
    private EditText stickRadius;
    private EditText stickX;
    private EditText stickY;
    private EditText waypointAttackSkillLimit;
    private EditText waypointDelay;
    private CheckBox waypointMode;
    private EditText waypointStallTimeout;
    private EditText waypointTapAmount;
    private EditText[] miningArea = new EditText[8];
    private EditText[] attackDelay = new EditText[6];
    private EditText[] otherDelay = new EditText[6];
    private CheckBox[] attackEnabled = new CheckBox[6];
    private CheckBox[] otherEnabled = new CheckBox[6];
    private Button[] macroMapButtons = new Button[3];
    private boolean startRequestedFromMini = false;
    private boolean captureRequestPending = false;
    private boolean startBotAfterCapture = false;
    private boolean captureDeniedThisSession = false;
    private boolean saveFilePending = false;
    private boolean loadFilePending = false;

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.prefs = getSharedPreferences("macro", 0);
        if (canUseSettingsFile()) {
            loadSettingsFileIfPresent();
        } else {
            this.loadFilePending = settingsFile().isFile();
            if (this.loadFilePending) {
                requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, STORAGE_REQUEST);
            }
        }
        if (this.prefs.getInt("referenceAssetsVersion", 0) < 1) {
            this.prefs.edit().remove("returnTargetUri").remove("returnNavigateUri").putInt("referenceAssetsVersion", 1).apply();
        }
        if (this.prefs.getInt("referenceAssetsVersion", 0) < 2) {
            this.prefs.edit().remove("returnTargetUri").putInt("referenceAssetsVersion", 2).apply();
        }
        if (this.prefs.getInt("referenceAssetsVersion", 0) < 3) {
            this.prefs.edit().remove("returnNavigateUri").putInt("referenceAssetsVersion", 3).apply();
        }
        if (this.prefs.getInt("referenceAssetsVersion", 0) < 4) {
            this.prefs.edit().remove("returnNavigateUri").putInt("referenceAssetsVersion", 4).apply();
        }
        migrateReturnSearchLocations();
        migrateMinimapStickScales();
        ensureMacroMapOrigin();
        migrateOldSkillPositions();
        enableAttackSkillsIfNoneSelected();
        if (!this.prefs.getBoolean("running", false)) {
            this.prefs.edit().putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("mainMinimized", false).putBoolean("routeWindowVisible", false).putBoolean("returnNavigateFound", false).putBoolean("returnTargetFound", false).apply();
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(Color.argb(224, 17, 23, 30));
        ScrollView scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(true);
        scrollView.setScrollbarFadingEnabled(false);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(10.0f), dp(4.0f), dp(10.0f), dp(14.0f));
        linearLayout2.setBackgroundColor(0);
        scrollView.addView(linearLayout2);
        setContentView(linearLayout);
        configureFloatingWindow();
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        linearLayout3.setPadding(dp(8.0f), 0, dp(4.0f), 0);
        linearLayout3.setBackgroundColor(Color.rgb(10, 15, 20));
        TextView textView = new TextView(this);
        textView.setText("Diablo M Bot");
        textView.setTextColor(-1);
        textView.setTextSize(15.0f);
        textView.setContentDescription("Drag to move main window");
        linearLayout3.addView(textView, new LinearLayout.LayoutParams(0, dp(44.0f), 1.0f));
        Button button = button("_");
        button.setTextSize(17.0f);
        button.setPadding(0, 0, 0, 0);
        button.setContentDescription("Minimize main window to fixed Main sidebar");
        button.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m15lambda$onCreate$0$comdiablombotMainActivity(view);
            }
        });
        linearLayout3.addView(button, new LinearLayout.LayoutParams(dp(48.0f), dp(42.0f)));
        final float[] fArr = {0.0f, 0.0f};
        final int[] iArr = {0, 0};
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda13
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return this.f$0.m16lambda$onCreate$1$comdiablombotMainActivity(fArr, iArr, view, motionEvent);
            }
        });
        linearLayout.addView(linearLayout3, match());
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        addText(linearLayout2, "Created by JSGD", 16, -256);
        addText(linearLayout2, "Sharval Wilds · joystick movement and combat actions", 14, -3355444);
        addText(linearLayout2, "Screen capture and Accessibility are required. When Android asks what to capture, choose Entire screen so the minimap and game remain visible to detection. Player color is sampled automatically at the center of the screen when capture starts. Calibrate the minimap, health-bar target, and tap targets on your own HUD.", 14, Color.rgb(255, 205, 135));
        addText(linearLayout2, "Movement joystick", 19, -1);
        Button button2 = button("Set Movement Joystick");
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m27lambda$onCreate$2$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button2, match());
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.minimapStickMoveX = field(linearLayout4, "Small joystick move X", get("minimapStickMoveX", "0.80"));
        this.minimapStickMoveY = field(linearLayout4, "Small joystick move Y", get("minimapStickMoveY", "0.80"));
        linearLayout2.addView(linearLayout4);
        addText(linearLayout2, "Minimap return steers from the yellow center + toward the blue target +. X/Y are joystick pixels per projected screen pixel; both default to 0.80.", 12, -3355444);
        LinearLayout linearLayout5 = new LinearLayout(this);
        this.stickX = field(linearLayout5, "Stick X %", get("stickX", "28"));
        this.stickY = field(linearLayout5, "Stick Y %", get("stickY", "84"));
        this.stickRadius = field(linearLayout5, "Travel %", get("radius", "8"));
        linearLayout2.addView(linearLayout5);
        addText(linearLayout2, "Movement mode", 19, -1);
        LinearLayout linearLayout6 = new LinearLayout(this);
        this.waypointMode = new CheckBox(this);
        this.waypointMode.setText("Waypoint move");
        this.waypointMode.setTextColor(-1);
        this.randomMode = new CheckBox(this);
        this.randomMode.setText("Random move");
        this.randomMode.setTextColor(-1);
        boolean z = this.prefs.getBoolean("randomMode", false);
        this.randomMode.setChecked(z);
        this.waypointMode.setChecked(!z);
        this.waypointMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda16
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                this.f$0.m29lambda$onCreate$3$comdiablombotMainActivity(compoundButton, z2);
            }
        });
        this.randomMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda17
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                this.f$0.m30lambda$onCreate$4$comdiablombotMainActivity(compoundButton, z2);
            }
        });
        linearLayout6.addView(this.waypointMode, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        linearLayout6.addView(this.randomMode, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        linearLayout2.addView(linearLayout6);
        LinearLayout linearLayout7 = new LinearLayout(this);
        this.randomRadius = field(linearLayout7, "Random stick radius %", get("randomRadius", "8"));
        this.randomDelay = field(linearLayout7, "Delay between moves sec", get("randomDelay", "2"));
        linearLayout2.addView(linearLayout7);
        LinearLayout linearLayout8 = new LinearLayout(this);
        this.randomRouteRadius = field(linearLayout8, "Return-to-start radius %", get("randomRouteRadius", "25"));
        linearLayout2.addView(linearLayout8);
        addText(linearLayout2, "In Random move mode, exceeding this radius returns along the recorded route to its start when Minimap random move is off. The old map route is cleared when the player reaches the start.", 13, -3355444);
        LinearLayout linearLayout9 = new LinearLayout(this);
        this.randomDuration = field(linearLayout9, "Roam before return (sec)", get("randomDuration", "300"));
        linearLayout2.addView(linearLayout9);
        addText(linearLayout2, "With Minimap random move on, exceeding this radius pauses roaming and forces the bot to return to the target. Random movement resumes after the target is reached.", 13, -3355444);
        this.returnEnabled = new CheckBox(this);
        this.returnEnabled.setText("Minimap random move");
        this.returnEnabled.setTextColor(-1);
        this.returnEnabled.setChecked(this.prefs.getBoolean("returnEnabled", false));
        linearLayout2.addView(this.returnEnabled);
        this.learnMap = new CheckBox(this);
        this.learnMap.setText("Learn safe routes and monster locations");
        this.learnMap.setTextColor(-1);
        this.learnMap.setChecked(this.prefs.getBoolean("learnMap", true));
        linearLayout2.addView(this.learnMap);
        addText(linearLayout2, "Saves clear and blocked movement directions and monster sightings for the selected map. Random move can revisit saved monster locations. Learning is stored on this device; learned movement stays inside the Return radius.", 12, -3355444);
        LinearLayout linearLayout10 = new LinearLayout(this);
        this.minimapReturnRadius = field(linearLayout10, "Return radius % of minimap", get("returnRadius", get("minimapReturnRadius", "25")));
        linearLayout2.addView(linearLayout10);
        this.autoMining = new CheckBox(this);
        this.autoMining.setText("Auto mining");
        this.autoMining.setTextColor(-1);
        this.autoMining.setChecked(this.prefs.getBoolean("autoMining", false));
        linearLayout2.addView(this.autoMining);
        addText(linearLayout2, "Requires Random move and Minimap random move. Searches Mines.jpg on the minimap inside the return radius. The purple screen area is searched for the gem; the orange area is searched for pickaxe and hand buttons. Adjust these percentage rectangles to match your landscape HUD.", 12, -3355444);
        LinearLayout linearLayout11 = new LinearLayout(this);
        this.miningArea[0] = field(linearLayout11, "Gem left %", get("gemAreaX", "26.6"));
        this.miningArea[1] = field(linearLayout11, "Top %", get("gemAreaY", "8.5"));
        this.miningArea[2] = field(linearLayout11, "Width %", get("gemAreaW", "49"));
        this.miningArea[3] = field(linearLayout11, "Height %", get("gemAreaH", "58.5"));
        linearLayout2.addView(linearLayout11);
        LinearLayout linearLayout12 = new LinearLayout(this);
        this.miningArea[4] = field(linearLayout12, "Buttons left %", get("buttonAreaX", "65.5"));
        this.miningArea[5] = field(linearLayout12, "Top %", get("buttonAreaY", "26.6"));
        this.miningArea[6] = field(linearLayout12, "Width %", get("buttonAreaW", "16.7"));
        this.miningArea[7] = field(linearLayout12, "Height %", get("buttonAreaH", "30"));
        linearLayout2.addView(linearLayout12);
        addText(linearLayout2, "Random movement returns to the selected minimap target when the player moves beyond this radius. During return, monster attacks pause movement; after fresh scans show no monster for 1 second, return resumes. Random movement resumes after reaching the target.", 13, -3355444);
        this.returnUsePlayerAnchor = new CheckBox(this);
        this.returnUsePlayerAnchor.setText("Use player + on minimap as return origin");
        this.returnUsePlayerAnchor.setTextColor(-1);
        this.returnUsePlayerAnchor.setChecked(this.prefs.getBoolean("returnUsePlayerAnchor", true));
        linearLayout2.addView(this.returnUsePlayerAnchor);
        Button button3 = button("Set player + on minimap");
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda18
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m31lambda$onCreate$5$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button3, match());
        Button button4 = button("Calibrate minimap point");
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda19
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m32lambda$onCreate$6$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button4, match());
        addText(linearLayout2, "Drag the yellow + onto the player point. Use Calibrate minimap point to drag the green minimap box into place; its position is saved for the current screen orientation.", 13, -3355444);
        LinearLayout linearLayout13 = new LinearLayout(this);
        LinearLayout linearLayout14 = new LinearLayout(this);
        linearLayout14.setOrientation(1);
        Button button5 = button("Replace target.jpg");
        button5.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda20
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m33lambda$onCreate$7$comdiablombotMainActivity(view);
            }
        });
        linearLayout14.addView(button5, match());
        linearLayout13.addView(linearLayout14, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout linearLayout15 = new LinearLayout(this);
        linearLayout15.setOrientation(1);
        Button button6 = button("Replace navigate.jpg");
        button6.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda21
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m34lambda$onCreate$8$comdiablombotMainActivity(view);
            }
        });
        linearLayout15.addView(button6, match());
        linearLayout13.addView(linearLayout15, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(linearLayout13);
        addText(linearLayout2, "Minimap calibration", 19, -1);
        addText(linearLayout2, "Light-green search rectangle on the landscape minimap (% of screen): left, top, width, height. Target and Navigate references are tracked inside this area; the player marker color is sampled at capture start.", 13, -3355444);
        LinearLayout linearLayout16 = new LinearLayout(this);
        this.miniX = field(linearLayout16, "Left %", get("miniX", "76"));
        this.miniY = field(linearLayout16, "Top %", get("miniY", "0"));
        linearLayout2.addView(linearLayout16);
        LinearLayout linearLayout17 = new LinearLayout(this);
        this.miniW = field(linearLayout17, "Width %", get("miniW", "15.3"));
        this.miniH = field(linearLayout17, "Height %", get("miniH", "21"));
        linearLayout2.addView(linearLayout17);
        LinearLayout linearLayout18 = new LinearLayout(this);
        this.markerTolerance = field(linearLayout18, "Color tolerance", get("markerTol", "55"));
        linearLayout2.addView(linearLayout18);
        addText(linearLayout2, "Monster health-bar detection", 19, -1);
        addText(linearLayout2, "Checks the reference red health-bar color at the top center of the screen continuously. Attack skills run while the color is visible; route movement resumes when it disappears.", 13, -3355444);
        addText(linearLayout2, "Macro map waypoints", 19, -1);
        addText(linearLayout2, "The player stays at the map center. Tap anywhere on the map to add route waypoints; waypoint and random movement steer the configured joystick from the screen joystick center toward the route direction. Skill and item actions still tap their configured targets.", 13, -3355444);
        addText(linearLayout2, "Select leveling map", 14, -1);
        LinearLayout linearLayout19 = new LinearLayout(this);
        String[] strArr = {"Sw-Moonlit", "Sw-Glade", "Sw-Wicker"};
        String[] strArr2 = {"Moonlit", "Glade", "Wicker"};
        for (int i = 0; i < 3; i++) {
            final String str = strArr[i];
            Button button7 = button(strArr2[i]);
            this.macroMapButtons[i] = button7;
            button7.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda22
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m35lambda$onCreate$9$comdiablombotMainActivity(str, view);
                }
            });
            linearLayout19.addView(button7, new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f));
        }
        linearLayout2.addView(linearLayout19);
        this.map = new WaypointView(this);
        LinearLayout.LayoutParams layoutParamsMatch = match();
        layoutParamsMatch.height = dp(240.0f);
        linearLayout2.addView(this.map, layoutParamsMatch);
        this.map.setPoints(this.prefs.getString("waypoints", ""));
        updateMacroMapButtons();
        addText(linearLayout2, "After screen-capture approval, drag the light-cyan point to your known location. To measure projection scale, move your character to a second known map location, then tap Calibrate projection scale and tap that location. Live Navigate tracking and minimap overlays run only while the bot is started.", 12, -3355444);
        LinearLayout linearLayout20 = new LinearLayout(this);
        Button button8 = button("Add waypoint");
        button8.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m17lambda$onCreate$10$comdiablombotMainActivity(view);
            }
        });
        linearLayout20.addView(button8, new LinearLayout.LayoutParams(0, dp(54.0f), 1.0f));
        Button button9 = button("Calibrate player point");
        button9.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m18lambda$onCreate$11$comdiablombotMainActivity(view);
            }
        });
        linearLayout20.addView(button9, new LinearLayout.LayoutParams(0, dp(54.0f), 1.0f));
        linearLayout2.addView(linearLayout20);
        LinearLayout linearLayout21 = new LinearLayout(this);
        Button button10 = button("Calibrate projection scale");
        button10.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m19lambda$onCreate$12$comdiablombotMainActivity(view);
            }
        });
        linearLayout21.addView(button10, match());
        linearLayout2.addView(linearLayout21);
        LinearLayout linearLayout22 = new LinearLayout(this);
        Button button11 = button("Clear waypoints");
        button11.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m20lambda$onCreate$13$comdiablombotMainActivity(view);
            }
        });
        linearLayout22.addView(button11, new LinearLayout.LayoutParams(0, dp(54.0f), 1.0f));
        final Button button12 = button("Loop route: " + (this.prefs.getBoolean("loop", true) ? "On" : "Off"));
        button12.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m21lambda$onCreate$14$comdiablombotMainActivity(button12, view);
            }
        });
        linearLayout22.addView(button12, new LinearLayout.LayoutParams(0, dp(54.0f), 1.0f));
        linearLayout2.addView(linearLayout22);
        LinearLayout linearLayout23 = new LinearLayout(this);
        this.arrival = field(linearLayout23, "Arrive radius %", get("arrival", "4"));
        linearLayout2.addView(linearLayout23);
        LinearLayout linearLayout24 = new LinearLayout(this);
        this.waypointDelay = field(linearLayout24, "Wait duration at waypoint (sec)", get("waypointDelay", "0"));
        linearLayout2.addView(linearLayout24);
        LinearLayout linearLayout25 = new LinearLayout(this);
        this.waypointTapAmount = field(linearLayout25, "Joystick pushes per waypoint", get("waypointTapAmount", "10"));
        linearLayout2.addView(linearLayout25);
        LinearLayout linearLayout26 = new LinearLayout(this);
        this.waypointStallTimeout = field(linearLayout26, "Skip waypoint after no progress (sec)", get("waypointStallTimeout", "15"));
        linearLayout2.addView(linearLayout26);
        addText(linearLayout2, "Waypoint unstuck", 19, -1);
        addText(linearLayout2, "Advance to the next waypoint after this many attack skills have been used while it is active. Set 0 to disable.", 13, -3355444);
        LinearLayout linearLayout27 = new LinearLayout(this);
        this.waypointAttackSkillLimit = field(linearLayout27, "Attack skills before next waypoint (0 = off)", get("waypointAttackSkillLimit", "0"));
        linearLayout2.addView(linearLayout27);
        addText(linearLayout2, "Attack skills · sequence 1 to 6", 19, -1);
        addText(linearLayout2, "Set each skill's tap point anywhere on the phone screen. Enabled attack skills run in order and stay pressed for the configured time.", 13, -3355444);
        addActionRows(linearLayout2, true);
        addText(linearLayout2, "Other actions · potion / passive", 19, -1);
        addText(linearLayout2, "Set each action's tap point anywhere on the phone screen. Enabled actions run in order: potion, passive skill, then other actions 1 to 4. Each action has its own initial delay and repeat interval.", 13, -3355444);
        addActionRows(linearLayout2, false);
        this.status = new TextView(this);
        this.status.setTextColor(Color.rgb(110, 220, 180));
        this.status.setText("Bot stopped");
        linearLayout2.addView(this.status);
        Button button13 = button("Save settings");
        button13.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m22lambda$onCreate$15$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button13, match());
        Button button14 = button("Start bot");
        button14.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m23lambda$onCreate$16$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button14, match());
        Button button15 = button("Stop bot");
        button15.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m24lambda$onCreate$17$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button15, match());
        Button button16 = button("Open Accessibility settings");
        button16.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m25lambda$onCreate$18$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button16, match());
        Button button17 = button("Exit app");
        button17.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m26lambda$onCreate$19$comdiablombotMainActivity(view);
            }
        });
        linearLayout2.addView(button17, match());
        if (bundle == null && getIntent().getBooleanExtra("start_bot", false)) {
            this.startRequestedFromMini = true;
            getIntent().removeExtra("start_bot");
            scrollView.post(new Runnable() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m28lambda$onCreate$20$comdiablombotMainActivity();
                }
            });
        }
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m15lambda$onCreate$0$comdiablombotMainActivity(View view) {
        minimizeMainWindow();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ boolean m16lambda$onCreate$1$comdiablombotMainActivity(float[] fArr, int[] iArr, View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            fArr[0] = motionEvent.getRawX();
            fArr[1] = motionEvent.getRawY();
            iArr[0] = attributes.x;
            iArr[1] = attributes.y;
            return true;
        }
        if (motionEvent.getAction() != 2) {
            return motionEvent.getAction() == 1 || motionEvent.getAction() == 3;
        }
        WindowManager.LayoutParams attributes2 = getWindow().getAttributes();
        int i = getResources().getDisplayMetrics().widthPixels;
        int i2 = getResources().getDisplayMetrics().heightPixels;
        attributes2.x = (int) Math.max(0.0f, Math.min(i - attributes2.width, (iArr[0] + motionEvent.getRawX()) - fArr[0]));
        attributes2.y = (int) Math.max(0.0f, Math.min(i2 - attributes2.height, (iArr[1] + motionEvent.getRawY()) - fArr[1]));
        getWindow().setAttributes(attributes2);
        return true;
    }

    /* JADX INFO: renamed from: lambda$onCreate$2$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m27lambda$onCreate$2$comdiablombotMainActivity(View view) {
        pick("stick");
    }

    /* JADX INFO: renamed from: lambda$onCreate$3$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m29lambda$onCreate$3$comdiablombotMainActivity(CompoundButton compoundButton, boolean z) {
        boolean z2;
        CheckBox checkBox = this.randomMode;
        if (z) {
            z2 = false;
        } else {
            if (checkBox.isChecked()) {
                return;
            }
            checkBox = this.waypointMode;
            z2 = true;
        }
        checkBox.setChecked(z2);
    }

    /* JADX INFO: renamed from: lambda$onCreate$4$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m30lambda$onCreate$4$comdiablombotMainActivity(CompoundButton compoundButton, boolean z) {
        boolean z2;
        CheckBox checkBox = this.waypointMode;
        if (z) {
            z2 = false;
        } else {
            if (checkBox.isChecked()) {
                return;
            }
            checkBox = this.randomMode;
            z2 = true;
        }
        checkBox.setChecked(z2);
    }

    /* JADX INFO: renamed from: lambda$onCreate$5$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m31lambda$onCreate$5$comdiablombotMainActivity(View view) {
        setPlayerReturnAnchor();
    }

    /* JADX INFO: renamed from: lambda$onCreate$6$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m32lambda$onCreate$6$comdiablombotMainActivity(View view) {
        calibrateMinimapBox();
    }

    /* JADX INFO: renamed from: lambda$onCreate$7$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m33lambda$onCreate$7$comdiablombotMainActivity(View view) {
        chooseReferenceImage(742);
    }

    /* JADX INFO: renamed from: lambda$onCreate$8$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m34lambda$onCreate$8$comdiablombotMainActivity(View view) {
        chooseReferenceImage(743);
    }

    /* JADX INFO: renamed from: lambda$onCreate$9$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m35lambda$onCreate$9$comdiablombotMainActivity(String str, View view) {
        selectMacroMap(str);
    }

    /* JADX INFO: renamed from: lambda$onCreate$10$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m17lambda$onCreate$10$comdiablombotMainActivity(View view) {
        this.map.setMode(2);
    }

    /* JADX INFO: renamed from: lambda$onCreate$11$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m18lambda$onCreate$11$comdiablombotMainActivity(View view) {
        this.map.setMode(3);
    }

    /* JADX INFO: renamed from: lambda$onCreate$12$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m19lambda$onCreate$12$comdiablombotMainActivity(View view) {
        this.map.setMode(4);
    }

    /* JADX INFO: renamed from: lambda$onCreate$13$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m20lambda$onCreate$13$comdiablombotMainActivity(View view) {
        this.map.setPoints("");
        this.prefs.edit().putString("waypointTrail", "").putString("randomTrail", "").putBoolean("waypointStartValid", false).putBoolean("waypointStartPending", false).putInt("currentWaypoint", -1).apply();
        saveSettings();
        this.map.invalidate();
        this.status.setText("Waypoints and drawn movement cleared");
    }

    /* JADX INFO: renamed from: lambda$onCreate$14$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m21lambda$onCreate$14$comdiablombotMainActivity(Button button, View view) {
        boolean z = !this.prefs.getBoolean("loop", true);
        this.prefs.edit().putBoolean("loop", z).apply();
        button.setText("Loop route: " + (z ? "On" : "Off"));
    }

    /* JADX INFO: renamed from: lambda$onCreate$15$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m22lambda$onCreate$15$comdiablombotMainActivity(View view) {
        saveSettings();
        saveSettingsFile();
    }

    /* JADX INFO: renamed from: lambda$onCreate$16$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m23lambda$onCreate$16$comdiablombotMainActivity(View view) {
        m36lambda$onNewIntent$25$comdiablombotMainActivity();
    }

    /* JADX INFO: renamed from: lambda$onCreate$17$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m24lambda$onCreate$17$comdiablombotMainActivity(View view) {
        stopBotFromMain();
    }

    /* JADX INFO: renamed from: lambda$onCreate$18$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m25lambda$onCreate$18$comdiablombotMainActivity(View view) {
        startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
    }

    /* JADX INFO: renamed from: lambda$onCreate$19$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m26lambda$onCreate$19$comdiablombotMainActivity(View view) {
        this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("returnNavigateFound", false).putLong("returnNextAt", 0L).apply();
        stopService(new Intent(this, (Class<?>) CaptureService.class));
        finishAndRemoveTask();
    }

    private void migrateMinimapStickScales() {
        if (this.prefs.getInt("minimapStickScaleVersion", 0) >= 4) {
            return;
        }
        this.prefs.edit().putString("minimapStickMoveX", "0.80").putString("minimapStickMoveY", "0.80").putInt("minimapStickScaleVersion", 4).apply();
    }

    private void selectMacroMap(String str) {
        this.prefs.edit().putString("macroMap", str).apply();
        if (this.map != null) {
            this.map.setMap(str);
        }
        updateMacroMapButtons();
    }

    private void updateMacroMapButtons() {
        String string = this.prefs.getString("macroMap", "Sw-Moonlit");
        String[] strArr = {"Sw-Moonlit", "Sw-Glade", "Sw-Wicker"};
        for (int i = 0; i < 3; i++) {
            if (this.macroMapButtons[i] != null) {
                boolean zEquals = strArr[i].equals(string);
                this.macroMapButtons[i].setBackgroundTintList(ColorStateList.valueOf(zEquals ? -3355444 : -12303292));
                this.macroMapButtons[i].setTextColor(zEquals ? -16777216 : -1);
            }
        }
    }

    private void migrateReturnSearchLocations() {
        boolean z;
        SharedPreferences.Editor editorEdit = this.prefs.edit();
        boolean z2 = true;
        if (!this.prefs.getBoolean("returnTargetAreaSet", false) && this.prefs.contains("returnTargetAreaX") && this.prefs.contains("returnTargetAreaY")) {
            editorEdit.putBoolean("returnTargetAreaSet", true);
            z = true;
        } else {
            z = false;
        }
        if (!this.prefs.getBoolean("returnNavigateAreaSet", false) && this.prefs.contains("returnNavigateAreaX") && this.prefs.contains("returnNavigateAreaY")) {
            editorEdit.putBoolean("returnNavigateAreaSet", true);
            z = true;
        }
        if ("70".equals(this.prefs.getString("miniX", "70")) && "3".equals(this.prefs.getString("miniY", "3")) && "28".equals(this.prefs.getString("miniW", "28")) && "35".equals(this.prefs.getString("miniH", "35"))) {
            editorEdit.putString("miniX", "76").putString("miniY", "0").putString("miniW", "15.3").putString("miniH", "21");
            z = true;
        }
        if ("76".equals(this.prefs.getString("miniX", "76")) && "0".equals(this.prefs.getString("miniY", "0")) && "18".equals(this.prefs.getString("miniW", "18")) && "21".equals(this.prefs.getString("miniH", "21"))) {
            editorEdit.putString("miniW", "15.3");
            z = true;
        }
        if ("18".equals(this.prefs.getString("stickX", "18")) && "78".equals(this.prefs.getString("stickY", "78"))) {
            editorEdit.putString("stickX", "28").putString("stickY", "84");
        } else {
            z2 = z;
        }
        if (z2) {
            editorEdit.apply();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ensureMacroMapOrigin() {
        if (!this.prefs.getBoolean("macroOriginReady", false) && !this.prefs.getString("waypoints", "").isEmpty()) {
            this.prefs.edit().putFloat("macroOriginX", this.prefs.getFloat("playerX", 0.5f)).putFloat("macroOriginY", this.prefs.getFloat("playerY", 0.5f)).putBoolean("macroOriginReady", true).apply();
        }
    }

    private void configureFloatingWindow() {
        Window window = getWindow();
        window.setFormat(-3);
        window.setBackgroundDrawable(new ColorDrawable(0));
        window.clearFlags(2);
        window.addFlags(32);
        window.setDimAmount(0.0f);
        window.setGravity(51);
        int i = getResources().getDisplayMetrics().widthPixels;
        int i2 = getResources().getDisplayMetrics().heightPixels;
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.gravity = 51;
        attributes.x = dp(14.0f);
        attributes.y = dp(54.0f);
        attributes.width = Math.min(i - dp(24.0f), dp(260.0f));
        attributes.height = Math.min(i2 - dp(80.0f), dp(360.0f));
        window.setAttributes(attributes);
    }

    private void minimizeMainWindow() {
        saveSettings();
        this.prefs.edit().putBoolean("mainMinimized", true).apply();
        sendBroadcast(new Intent("com.diablombot.SHOW_MAIN_TAB").setPackage(getPackageName()));
        getWindow().getDecorView().postDelayed(new Runnable() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda25
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m14lambda$minimizeMainWindow$21$comdiablombotMainActivity();
            }
        }, 150L);
    }

    /* JADX INFO: renamed from: lambda$minimizeMainWindow$21$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m14lambda$minimizeMainWindow$21$comdiablombotMainActivity() {
        moveTaskToBack(true);
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        minimizeMainWindow();
    }

    /* JADX WARN: Removed duplicated region for block: B:20:0x00a9  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x00ae  */
    /* JADX WARN: Removed duplicated region for block: B:24:0x00f0  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00f2  */
    /* JADX WARN: Removed duplicated region for block: B:27:0x0115  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x013b  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x0140  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void addActionRows(LinearLayout linearLayout, boolean z) {
        StringBuilder sbAppend;
        int i;
        String string;
        for (int i2 = 0; i2 < 6; i2++) {
            final String str = (z ? "a" : "o") + i2;
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.setPadding(dp(8.0f), dp(4.0f), dp(8.0f), dp(4.0f));
            linearLayout2.setBackgroundColor(Color.rgb(30, 41, 51));
            if (z) {
                sbAppend = new StringBuilder().append("Attack skill ");
                i = i2 + 1;
            } else {
                if (i2 == 0) {
                    string = "Potion";
                } else if (i2 == 1) {
                    string = "Passive skill";
                } else {
                    sbAppend = new StringBuilder().append("Other action ");
                    i = i2 - 1;
                }
                CheckBox checkBox = new CheckBox(this);
                checkBox.setText(string);
                checkBox.setTextColor(-1);
                checkBox.setChecked(this.prefs.getBoolean(str + "on", false));
                linearLayout2.addView(checkBox);
                if (z) {
                    this.otherEnabled[i2] = checkBox;
                } else {
                    this.attackEnabled[i2] = checkBox;
                }
                Button button = button("Set Tap Location");
                button.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda0
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        this.f$0.m11lambda$addActionRows$22$comdiablombotMainActivity(str, view);
                    }
                });
                linearLayout2.addView(button, match());
                LinearLayout linearLayout3 = new LinearLayout(this);
                EditText editTextField = field(linearLayout3, "Initial delay sec", this.prefs.getString(str + "delay", "0"));
                EditText editTextField2 = !z ? null : field(linearLayout3, "Repeat sec", this.prefs.getString(str + "interval", "30"));
                EditText editTextField3 = z ? field(linearLayout3, "Hold time sec", this.prefs.getString(str + "hold", "1")) : null;
                linearLayout2.addView(linearLayout3);
                if (z) {
                    this.otherDelay[i2] = editTextField2;
                } else {
                    this.attackDelay[i2] = editTextField;
                }
                linearLayout2.setTag(new Object[]{str, editTextField, editTextField2, editTextField3});
                LinearLayout.LayoutParams layoutParamsMatch = match();
                layoutParamsMatch.bottomMargin = dp(6.0f);
                linearLayout.addView(linearLayout2, layoutParamsMatch);
            }
            string = sbAppend.append(i).toString();
            CheckBox checkBox2 = new CheckBox(this);
            checkBox2.setText(string);
            checkBox2.setTextColor(-1);
            checkBox2.setChecked(this.prefs.getBoolean(str + "on", false));
            linearLayout2.addView(checkBox2);
            if (z) {
            }
            Button button2 = button("Set Tap Location");
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m11lambda$addActionRows$22$comdiablombotMainActivity(str, view);
                }
            });
            linearLayout2.addView(button2, match());
            LinearLayout linearLayout32 = new LinearLayout(this);
            EditText editTextField4 = field(linearLayout32, "Initial delay sec", this.prefs.getString(str + "delay", "0"));
            if (!z) {
            }
            if (z) {
            }
            linearLayout2.addView(linearLayout32);
            if (z) {
            }
            linearLayout2.setTag(new Object[]{str, editTextField4, editTextField2, editTextField3});
            LinearLayout.LayoutParams layoutParamsMatch2 = match();
            layoutParamsMatch2.bottomMargin = dp(6.0f);
            linearLayout.addView(linearLayout2, layoutParamsMatch2);
        }
    }

    /* JADX INFO: renamed from: lambda$addActionRows$22$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m11lambda$addActionRows$22$comdiablombotMainActivity(String str, View view) {
        pick(str);
    }

    private void pick(String str) {
        saveSettings();
        this.prefs.edit().putString("picker", str).apply();
        this.status.setText("Drag the marker anywhere on the phone screen; release to save the tap point");
    }

    private boolean liveCaptureFresh() {
        return this.prefs != null && this.prefs.getBoolean("mapTracking", false) && System.currentTimeMillis() - this.prefs.getLong("captureScanAt", 0L) < 1500;
    }

    private void stopLiveCaptureWhenBotStopped() {
        if (this.prefs == null || this.prefs.getBoolean("running", false)) {
            return;
        }
        this.prefs.edit().putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("returnNavigateFound", false).putBoolean("returnTargetFound", false).apply();
        stopService(new Intent(this, (Class<?>) CaptureService.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: startBot, reason: merged with bridge method [inline-methods] and merged with bridge method [inline-methods] */
    public void m36lambda$onNewIntent$25$comdiablombotMainActivity() {
        saveSettings();
        if (liveCaptureFresh()) {
            beginBotRun();
        } else {
            requestScreenCapture(true);
        }
    }

    private void requestScreenCapture(boolean z) {
        this.captureDeniedThisSession = false;
        if (this.captureRequestPending) {
            this.startBotAfterCapture = z | this.startBotAfterCapture;
            return;
        }
        this.startBotAfterCapture = z;
        this.captureRequestPending = true;
        startActivityForResult(fullDisplayCaptureIntent((MediaProjectionManager) getSystemService("media_projection")), CAPTURE_REQUEST);
    }

    private void beginBotRun() {
        this.prefs.edit().putBoolean("mapTracking", true).putBoolean("running", true).putBoolean("miniHiddenByUser", false).putBoolean("routeWindowVisible", false).putBoolean("mainMinimized", false).putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("returnNavigateFound", false).putString("waypointTrail", "").putString("randomTrail", "").putBoolean("macroOriginReady", false).putBoolean("playerValid", false).putLong("playerAt", 0L).putString("markerx", "50").putString("markery", "50").putBoolean("sampleMarker", true).putBoolean("markerSampled", false).putLong("sampleMarkerAt", System.currentTimeMillis() + 500).putBoolean("sampleHealth", this.prefs.getBoolean("healthPointSet", false)).putBoolean("healthColorSampled", false).putLong("sampleHealthAt", System.currentTimeMillis() + 700).apply();
        this.startRequestedFromMini = false;
        this.status.setText("Bot running · live map capture active");
        getWindow().getDecorView().postDelayed(new Runnable() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda24
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.m12lambda$beginBotRun$23$comdiablombotMainActivity();
            }
        }, 100L);
    }

    /* JADX INFO: renamed from: lambda$beginBotRun$23$com-diablombot-MainActivity, reason: not valid java name */
    /* synthetic */ void m12lambda$beginBotRun$23$comdiablombotMainActivity() {
        m13lambda$hideMainAfterRouteWindow$24$comdiablombotMainActivity(1200L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: hideMainAfterRouteWindow, reason: merged with bridge method [inline-methods] */
    public void m13lambda$hideMainAfterRouteWindow$24$comdiablombotMainActivity(final long j) {
        if (this.prefs == null || !this.prefs.getBoolean("running", false)) {
            return;
        }
        if (this.prefs.getBoolean("routeWindowVisible", false)) {
            this.prefs.edit().putBoolean("mainMinimized", false).apply();
            sendBroadcast(new Intent("com.diablombot.SHOW_MAIN_TAB").setPackage(getPackageName()));
        } else if (System.currentTimeMillis() < j) {
            getWindow().getDecorView().postDelayed(new Runnable() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda23
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m13lambda$hideMainAfterRouteWindow$24$comdiablombotMainActivity(j);
                }
            }, 100L);
            return;
        }
        finish();
    }

    private Intent fullDisplayCaptureIntent(MediaProjectionManager mediaProjectionManager) {
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                Class<?> cls = Class.forName("android.media.projection.MediaProjectionConfig");
                return (Intent) MediaProjectionManager.class.getMethod("createScreenCaptureIntent", cls).invoke(mediaProjectionManager, cls.getMethod("createConfigForDefaultDisplay", new Class[0]).invoke(null, new Object[0]));
            } catch (Exception e) {
            }
        }
        return mediaProjectionManager.createScreenCaptureIntent();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.prefs != null) {
            this.prefs.edit().putBoolean("mainMinimized", false).apply();
        }
        refreshBotStatus();
        if (!this.loadFilePending) {
            stopLiveCaptureWhenBotStopped();
        }
    }

    private void refreshBotStatus() {
        if (this.status == null || this.prefs == null) {
            return;
        }
        this.status.setText(this.prefs.getBoolean("running", false) ? this.prefs.getString("botState", "BOT RUNNING") : "BOT STOPPED");
    }

    private void stopBotFromMain() {
        SharedPreferences.Editor editorPutInt = this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("returnNavigateFound", false).putBoolean("returnTargetFound", false).putString("botState", "BOT STOPPED").putString("returnFlow", "").putLong("returnNextAt", 0L).putInt("currentWaypoint", -1);
        for (int i = 0; i < 6; i++) {
            editorPutInt.putBoolean("a" + i + "active", false);
        }
        editorPutInt.apply();
        stopService(new Intent(this, (Class<?>) CaptureService.class));
        this.status.setText("BOT STOPPED · live map tracking stopped");
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra("start_bot", false)) {
            this.startRequestedFromMini = true;
            intent.removeExtra("start_bot");
            getWindow().getDecorView().post(new Runnable() { // from class: com.diablombot.MainActivity$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    this.f$0.m36lambda$onNewIntent$25$comdiablombotMainActivity();
                }
            });
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if ((i == 742 || i == 743) && i2 == -1 && intent != null && intent.getData() != null) {
            Uri data = intent.getData();
            try {
                getContentResolver().takePersistableUriPermission(data, 1);
            } catch (Exception e) {
            }
            this.prefs.edit().putString(i == 742 ? "returnTargetUri" : "returnNavigateUri", data.toString()).apply();
            if (this.status != null) {
                this.status.setText(i == 742 ? "Target point image selected" : "Navigate marker image selected");
                return;
            }
            return;
        }
        if (i == CAPTURE_REQUEST) {
            this.captureRequestPending = false;
            if (i2 != -1 || intent == null) {
                this.prefs.edit().putBoolean("running", false).putBoolean("mapTracking", false).putBoolean("miniHiddenByUser", true).putBoolean("routeWindowVisible", false).putBoolean("mainMinimized", false).apply();
                this.startRequestedFromMini = false;
                this.startBotAfterCapture = false;
                this.captureDeniedThisSession = true;
                this.status.setText("Screen capture permission is needed to start the bot");
                return;
            }
            boolean z = this.startBotAfterCapture;
            this.startBotAfterCapture = false;
            this.prefs.edit().putBoolean("mapTracking", true).putBoolean("running", z).apply();
            Intent intentPutExtra = new Intent(this, (Class<?>) CaptureService.class).putExtra("result", i2).putExtra("data", intent);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intentPutExtra);
            } else {
                startService(intentPutExtra);
            }
            if (z) {
                beginBotRun();
            } else {
                this.status.setText("Live map tracking · bot stopped");
            }
        }
    }

    private void setPlayerReturnAnchor() {
        this.prefs.edit().putBoolean("returnUsePlayerAnchor", true).putFloat("returnPlayerAnchorX", this.prefs.getFloat("returnPlayerAnchorX", 0.5f)).putFloat("returnPlayerAnchorY", this.prefs.getFloat("returnPlayerAnchorY", 0.5f)).putBoolean("returnPlayerAnchorSet", false).putBoolean("returnPlayerScreenAnchorSet", false).putFloat("returnPlayerScreenX", 50.0f).putFloat("returnPlayerScreenY", 50.0f).putString("picker", "playerMinimapAnchor").apply();
        if (this.returnUsePlayerAnchor != null) {
            this.returnUsePlayerAnchor.setChecked(true);
        }
        this.status.setText("Drag the yellow + to the player point on the minimap, then release to save it");
    }

    private void calibrateMinimapBox() {
        saveSettings();
        this.prefs.edit().putString("picker", "minimapBox").apply();
        this.status.setText("Drag the green minimap box into place for this screen orientation, then release to save");
    }

    private File settingsFile() {
        return new File(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Diablo M Bot"), "DMB-Settings.txt");
    }

    private boolean canUseSettingsFile() {
        return checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") == 0;
    }

    private void saveSettingsFile() {
        StringBuilder sbAppend;
        if (!canUseSettingsFile()) {
            this.saveFilePending = true;
            requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, STORAGE_REQUEST);
            this.status.setText("Allow storage access to save DMB-Settings.txt");
            return;
        }
        try {
            File file = settingsFile();
            File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs()) {
                throw new IOException("Could not create Downloads/Diablo M Bot");
            }
            Properties properties = new Properties();
            for (Map.Entry<String, ?> entry : this.prefs.getAll().entrySet()) {
                String key = entry.getKey();
                if (!isTransientSetting(key)) {
                    Object value = entry.getValue();
                    if (value instanceof Boolean) {
                        sbAppend = new StringBuilder().append("B:").append(value);
                    } else if (value instanceof Integer) {
                        sbAppend = new StringBuilder().append("I:").append(value);
                    } else if (value instanceof Long) {
                        sbAppend = new StringBuilder().append("L:").append(value);
                    } else if (value instanceof Float) {
                        sbAppend = new StringBuilder().append("F:").append(value);
                    } else if (value instanceof String) {
                        sbAppend = new StringBuilder().append("S:").append(value);
                    }
                    properties.setProperty("setting." + key, sbAppend.toString());
                }
            }
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            try {
                properties.store(fileOutputStream, "Diablo M Bot settings");
                fileOutputStream.close();
                this.status.setText("Settings saved to Downloads/Diablo M Bot/DMB-Settings.txt");
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
        } catch (Exception e) {
            this.status.setText("Could not save DMB-Settings.txt: " + e.getMessage());
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:23:0x006a. Please report as an issue. */
    private void loadSettingsFileIfPresent() {
        try {
            File file = settingsFile();
            if (file.isFile()) {
                Properties properties = new Properties();
                FileInputStream fileInputStream = new FileInputStream(file);
                try {
                    properties.load(fileInputStream);
                    fileInputStream.close();
                    SharedPreferences.Editor editorClear = this.prefs.edit().clear();
                    for (String str : properties.stringPropertyNames()) {
                        if (str.startsWith("setting.")) {
                            String strSubstring = str.substring(8);
                            String property = properties.getProperty(str);
                            if (property != null && property.length() >= 2 && property.charAt(1) == ':') {
                                String strSubstring2 = property.substring(2);
                                try {
                                    switch (property.charAt(0)) {
                                        case 'B':
                                            editorClear.putBoolean(strSubstring, Boolean.parseBoolean(strSubstring2));
                                            break;
                                        case 'F':
                                            editorClear.putFloat(strSubstring, Float.parseFloat(strSubstring2));
                                            break;
                                        case 'I':
                                            editorClear.putInt(strSubstring, Integer.parseInt(strSubstring2));
                                            break;
                                        case 'L':
                                            editorClear.putLong(strSubstring, Long.parseLong(strSubstring2));
                                            break;
                                        case 'S':
                                            editorClear.putString(strSubstring, strSubstring2);
                                            break;
                                    }
                                } catch (Exception e) {
                                }
                            }
                        }
                    }
                    editorClear.putBoolean("running", false).putString("picker", "").putString("returnFlow", "").putBoolean("returnTargetFound", false).putBoolean("returnNavigateFound", false).putInt("currentWaypoint", -1).commit();
                } finally {
                }
            }
        } catch (Exception e2) {
        }
    }

    private boolean isTransientSetting(String str) {
        return str.equals("running") || str.equals("picker") || str.equals("pickerUpdated") || str.equals("botState") || str.equals("captureScanAt") || str.equals("playerAt") || str.equals("playerValid") || str.equals("playerX") || str.equals("playerY") || str.equals("monster") || str.equals("monsterAt") || str.equals("returnTargetFound") || str.equals("returnTargetAt") || str.equals("returnTargetX") || str.equals("returnTargetY") || str.equals("returnNavigateFound") || str.equals("returnNavigateAt") || str.equals("returnNavigateX") || str.equals("returnNavigateY") || str.equals("returnFlow") || str.equals("returnPhaseAt") || str.equals("returnNextAt") || str.equals("returnReferenceScanAt") || str.equals("lastAction") || str.equals("lastActionAt") || str.equals("currentWaypoint") || str.equals("waypointTrail") || str.equals("randomTrail") || str.startsWith("macroNavigateTrail_") || str.equals("mapTracking") || str.equals("routeWindowVisible") || str.equals("miniHiddenByUser") || str.equals("mainMinimized") || str.equals("potionAutoEnabledMigrationV10") || str.matches("[ao][0-5]active");
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i != STORAGE_REQUEST) {
            return;
        }
        if (!canUseSettingsFile()) {
            this.loadFilePending = false;
            if (this.saveFilePending) {
                this.saveFilePending = false;
                if (this.status != null) {
                    this.status.setText("Storage access denied; settings remain saved in the app");
                    return;
                }
                return;
            }
            return;
        }
        if (this.loadFilePending) {
            this.loadFilePending = false;
            loadSettingsFileIfPresent();
            recreate();
        } else if (this.saveFilePending) {
            this.saveFilePending = false;
            saveSettingsFile();
        }
    }

    private void chooseReferenceImage(int i) {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("image/*");
        intent.addFlags(65);
        startActivityForResult(intent, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveSettings() {
        String string = this.prefs.getString("pickerUpdated", "");
        SharedPreferences.Editor editorPutString = this.prefs.edit().putString("stickX", "stick".equals(string) ? this.prefs.getString("stickX", value(this.stickX)) : value(this.stickX)).putString("stickY", "stick".equals(string) ? this.prefs.getString("stickY", value(this.stickY)) : value(this.stickY)).putString("pickerUpdated", "").putString("radius", value(this.stickRadius)).putString("minimapStickMoveX", value(this.minimapStickMoveX)).putString("minimapStickMoveY", value(this.minimapStickMoveY)).putString("miniX", value(this.miniX)).putString("miniY", value(this.miniY)).putString("miniW", value(this.miniW)).putString("miniH", value(this.miniH));
        editorPutString.putString("healthLeft", value(this.healthLeft)).putString("healthRight", value(this.healthRight)).putString("healthTop", value(this.healthTop)).putString("healthBottom", value(this.healthBottom));
        editorPutString.putString("arrival", value(this.arrival)).putString("waypointDelay", value(this.waypointDelay)).putString("waypointTapAmount", value(this.waypointTapAmount)).putString("waypointStallTimeout", value(this.waypointStallTimeout)).putString("waypointAttackSkillLimit", value(this.waypointAttackSkillLimit));
        editorPutString.putBoolean("randomMode", this.randomMode != null && this.randomMode.isChecked()).putString("randomRadius", value(this.randomRadius)).putString("randomDelay", value(this.randomDelay)).putString("randomDuration", value(this.randomDuration)).putString("randomRouteRadius", value(this.randomRouteRadius));
        editorPutString.putBoolean("returnEnabled", this.returnEnabled != null && this.returnEnabled.isChecked()).putBoolean("returnUsePlayerAnchor", this.returnUsePlayerAnchor != null && this.returnUsePlayerAnchor.isChecked()).putString("returnRadius", value(this.minimapReturnRadius)).putString("minimapReturnRadius", value(this.minimapReturnRadius)).putBoolean("autoMining", this.autoMining != null && this.autoMining.isChecked()).putBoolean("learnMap", this.learnMap != null && this.learnMap.isChecked());
        String[] strArr = {"gemAreaX", "gemAreaY", "gemAreaW", "gemAreaH", "buttonAreaX", "buttonAreaY", "buttonAreaW", "buttonAreaH"};
        for (int i = 0; i < 8; i++) {
            editorPutString.putString(strArr[i], value(this.miningArea[i]));
        }
        editorPutString.putString("waypoints", this.map == null ? this.prefs.getString("waypoints", "") : this.map.getPoints());
        for (int i2 = 0; i2 < 6; i2++) {
            saveAction(editorPutString, true, i2, this.attackEnabled[i2], this.attackDelay[i2]);
        }
        for (int i3 = 0; i3 < 6; i3++) {
            saveAction(editorPutString, false, i3, this.otherEnabled[i3], this.otherDelay[i3]);
        }
        editorPutString.apply();
    }

    private void saveAction(SharedPreferences.Editor editor, boolean z, int i, CheckBox checkBox, EditText editText) {
        String str = (z ? "a" : "o") + i;
        editor.putBoolean(str + "on", checkBox.isChecked());
        Object[] objArr = (Object[]) ((LinearLayout) checkBox.getParent()).getTag();
        editor.putString(str + "delay", value((EditText) objArr[1]));
        if (z) {
            editor.putString(str + "hold", value((EditText) objArr[3]));
        } else {
            editor.putString(str + "interval", value((EditText) objArr[2]));
        }
    }

    private void enableAttackSkillsIfNoneSelected() {
        if (this.prefs.getBoolean("attackSkillsUncheckedV32", false)) {
            return;
        }
        SharedPreferences.Editor editorPutBoolean = this.prefs.edit().putBoolean("attackSkillsUncheckedV32", true);
        for (int i = 0; i < 6; i++) {
            editorPutBoolean.putBoolean("a" + i + "on", false);
        }
        editorPutBoolean.apply();
    }

    private void migrateOldSkillPositions() {
        SharedPreferences.Editor editorEdit = this.prefs.edit();
        for (int i = 0; i < 6; i++) {
            String str = "a" + i;
            if (!this.prefs.contains(str + "x") && this.prefs.contains("s" + i + "x")) {
                editorEdit.putString(str + "x", this.prefs.getString("s" + i + "x", "50"));
            }
            if (!this.prefs.contains(str + "y") && this.prefs.contains("s" + i + "y")) {
                editorEdit.putString(str + "y", this.prefs.getString("s" + i + "y", "50"));
            }
            if (!this.prefs.contains(str + "on") && this.prefs.contains("s" + i + "on")) {
                editorEdit.putBoolean(str + "on", this.prefs.getBoolean("s" + i + "on", false));
            }
            if (!this.prefs.contains(str + "interval") && this.prefs.contains("s" + i + "t")) {
                editorEdit.putString(str + "interval", this.prefs.getString("s" + i + "t", "4"));
            }
        }
        for (int i2 = 0; i2 < 2; i2++) {
            String str2 = "o" + i2;
            int i3 = i2 + 6;
            if (!this.prefs.contains(str2 + "x") && this.prefs.contains("s" + i3 + "x")) {
                editorEdit.putString(str2 + "x", this.prefs.getString("s" + i3 + "x", "50"));
            }
            if (!this.prefs.contains(str2 + "y") && this.prefs.contains("s" + i3 + "y")) {
                editorEdit.putString(str2 + "y", this.prefs.getString("s" + i3 + "y", "50"));
            }
            if (!this.prefs.contains(str2 + "on") && this.prefs.contains("s" + i3 + "on")) {
                editorEdit.putBoolean(str2 + "on", this.prefs.getBoolean("s" + i3 + "on", false));
            }
            if (!this.prefs.contains(str2 + "interval") && this.prefs.contains("s" + i3 + "t")) {
                editorEdit.putString(str2 + "interval", this.prefs.getString("s" + i3 + "t", "30"));
            }
        }
        if (!this.prefs.getBoolean("potionAutoEnabledMigrationV10", false)) {
            editorEdit.putBoolean("o0on", true).putBoolean("potionAutoEnabledMigrationV10", true);
        }
        editorEdit.apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String get(String str, String str2) {
        return this.prefs.getString(str, str2);
    }

    private String value(EditText editText) {
        return editText == null ? "" : editText.getText().toString().trim();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float parseNumber(String str, float f) {
        try {
            return Float.parseFloat(str);
        } catch (Exception e) {
            return f;
        }
    }

    private EditText field(LinearLayout linearLayout, String str, String str2) {
        EditText editText = new EditText(this);
        editText.setHint(str);
        editText.setText(str2);
        editText.setSingleLine(true);
        editText.setInputType(8194);
        editText.setTextColor(-1);
        editText.setHintTextColor(-7829368);
        editText.setTextSize(12.0f);
        editText.setPadding(dp(5.0f), dp(5.0f), dp(5.0f), dp(5.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(48.0f), 1.0f);
        layoutParams.setMargins(dp(2.0f), dp(2.0f), dp(2.0f), dp(2.0f));
        linearLayout.addView(editText, layoutParams);
        return editText;
    }

    private TextView addText(LinearLayout linearLayout, String str, int i, int i2) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        textView.setPadding(0, dp(7.0f), 0, dp(7.0f));
        linearLayout.addView(textView);
        return textView;
    }

    private Button button(String str) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextSize(12.0f);
        button.setAllCaps(false);
        return button;
    }

    private LinearLayout.LayoutParams match() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int systemAccentColor() {
        TypedValue typedValue = new TypedValue();
        if (getTheme().resolveAttribute(android.R.attr.colorAccent, typedValue, true)) {
            return typedValue.data;
        }
        return -16711681;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int dp(float f) {
        return (int) ((f * getResources().getDisplayMetrics().density) + 0.5f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    class WaypointView extends View {
        private float lastX;
        private float lastY;
        private Bitmap mapImage;
        private int mode;
        private final Paint p;
        private boolean playerSmoothing;
        private float playerX;
        private float playerY;
        private String points;
        private float previewX;
        private float previewY;
        private float rawPlayerX;
        private float rawPlayerY;
        private long smoothNavigateSampleAt;
        private long smoothPlayerAt;
        private String smoothPlayerMap;
        private float smoothPlayerX;
        private float smoothPlayerY;
        private float smoothVelocityX;
        private float smoothVelocityY;

        WaypointView(Context context) {
            super(context);
            this.p = new Paint(3);
            this.points = "";
            this.mode = 0;
            this.playerX = -1.0f;
            this.playerY = -1.0f;
            this.previewX = -1.0f;
            this.previewY = -1.0f;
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
            setBackgroundColor(Color.rgb(20, 30, 37));
            setMap(MainActivity.this.prefs.getString("macroMap", "Sw-Moonlit"));
            setOnClickListener(new View.OnClickListener() { // from class: com.diablombot.MainActivity$WaypointView$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m37lambda$new$0$comdiablombotMainActivity$WaypointView(view);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$new$0$com-diablombot-MainActivity$WaypointView, reason: not valid java name */
        /* synthetic */ void m37lambda$new$0$comdiablombotMainActivity$WaypointView(View view) {
            addPoint(getXFromLastTap(), getYFromLastTap());
        }

        void setMap(String str) {
            String str2;
            if ("Sw-Glade".equals(str)) {
                str2 = "maps/sw-glade.jpg";
            } else {
                str2 = "Sw-Wicker".equals(str) ? "maps/sw-wicker.jpg" : "maps/sw-moonlit.jpg";
            }
            try {
                InputStream inputStreamOpen = MainActivity.this.getAssets().open(str2);
                try {
                    this.mapImage = BitmapFactory.decodeStream(inputStreamOpen);
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                } finally {
                }
            } catch (Exception e) {
                this.mapImage = null;
            }
            invalidate();
        }

        private String calibrationKey(String str) {
            return "macroPlayer" + str + "_" + MainActivity.this.prefs.getString("macroMap", "Sw-Moonlit");
        }

        private float[] detectedNavigatePosition() {
            float fMiniPercent = miniPercent("miniX", 76.0f) / 100.0f;
            float fMiniPercent2 = miniPercent("miniY", 0.0f) / 100.0f;
            float fMax = Math.max(0.001f, miniPercent("miniW", 15.3f) / 100.0f);
            float fMax2 = Math.max(0.001f, miniPercent("miniH", 21.0f) / 100.0f);
            return new float[]{Math.max(0.0f, Math.min(1.0f, ((MainActivity.this.prefs.getFloat("returnNavigateX", -1.0f) / 100.0f) - fMiniPercent) / fMax)), Math.max(0.0f, Math.min(1.0f, ((MainActivity.this.prefs.getFloat("returnNavigateY", -1.0f) / 100.0f) - fMiniPercent2) / fMax2))};
        }

        private float miniPercent(String str, float f) {
            int rotation = MainActivity.this.getWindowManager().getDefaultDisplay().getRotation();
            String str2 = str + "_rot" + rotation;
            if (MainActivity.this.prefs.contains(str2)) {
                return MainActivity.this.prefs.getFloat(str2, f);
            }
            if (rotation == 1 || rotation == 3) {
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
            return MainActivity.this.parseNumber(MainActivity.this.get(str, String.valueOf(f)), f);
        }

        private boolean navigateFresh() {
            long jCurrentTimeMillis = System.currentTimeMillis();
            return MainActivity.this.prefs.getBoolean("returnNavigateFound", false) && jCurrentTimeMillis - MainActivity.this.prefs.getLong("returnReferenceScanAt", 0L) < 1800 && jCurrentTimeMillis - MainActivity.this.prefs.getLong("returnNavigateAt", 0L) < 1800;
        }

        private boolean playerPointVisible() {
            return true;
        }

        private float[] playerMapPosition() {
            float f = MainActivity.this.prefs.getFloat(calibrationKey("MapX"), 0.5f);
            float f2 = MainActivity.this.prefs.getFloat(calibrationKey("MapY"), 0.5f);
            if (MainActivity.this.prefs.getBoolean(calibrationKey("Calibrated"), false) && MainActivity.this.prefs.getBoolean(calibrationKey("NavValid"), false) && MainActivity.this.prefs.getLong("returnNavigateAt", 0L) > 0) {
                float[] fArrDetectedNavigatePosition = detectedNavigatePosition();
                float f3 = MainActivity.this.prefs.getFloat(calibrationKey("ScaleX"), 1.0f);
                float f4 = MainActivity.this.prefs.getFloat(calibrationKey("ScaleY"), 1.0f);
                f -= (fArrDetectedNavigatePosition[0] - MainActivity.this.prefs.getFloat(calibrationKey("NavX"), 0.5f)) * f3;
                f2 -= (fArrDetectedNavigatePosition[1] - MainActivity.this.prefs.getFloat(calibrationKey("NavY"), 0.5f)) * f4;
            }
            return new float[]{Math.max(0.0f, Math.min(1.0f, f)), Math.max(0.0f, Math.min(1.0f, f2))};
        }

        private float[] smoothPlayerMapPosition(float f, float f2, long j) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            String string = MainActivity.this.prefs.getString("macroMap", "Sw-Moonlit");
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

        /* JADX WARN: Removed duplicated region for block: B:63:0x028d  */
        /* JADX WARN: Removed duplicated region for block: B:73:0x02bb  */
        @Override // android.view.View
        /*
            Code decompiled incorrectly, please refer to instructions dump.
        */
        public boolean onTouchEvent(MotionEvent motionEvent) {
            boolean z;
            boolean z2;
            if (motionEvent.getAction() == 0) {
                if ((this.mode == 3 || this.mode == 4) && getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                this.lastX = motionEvent.getX();
                this.lastY = motionEvent.getY();
                this.previewX = this.lastX;
                this.previewY = this.lastY;
                return true;
            }
            if (motionEvent.getAction() == 2) {
                if (this.mode == 3) {
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    this.previewX = motionEvent.getX();
                    this.previewY = motionEvent.getY();
                    invalidate();
                }
                return true;
            }
            if (motionEvent.getAction() != 1) {
                return true;
            }
            this.lastX = motionEvent.getX();
            this.lastY = motionEvent.getY();
            if (this.mode == 3) {
                if (MainActivity.this.prefs.getBoolean("running", false)) {
                    this.mode = 0;
                    MainActivity.this.status.setText("Stop the bot before calibrating the map point");
                } else {
                    float[] fArrDetectedNavigatePosition = detectedNavigatePosition();
                    boolean zNavigateFresh = navigateFresh();
                    MainActivity.this.prefs.edit().putFloat(calibrationKey("MapX"), Math.max(0.0f, Math.min(1.0f, this.lastX / Math.max(1, getWidth())))).putFloat(calibrationKey("MapY"), Math.max(0.0f, Math.min(1.0f, this.lastY / Math.max(1, getHeight())))).putFloat(calibrationKey("NavX"), fArrDetectedNavigatePosition[0]).putFloat(calibrationKey("NavY"), fArrDetectedNavigatePosition[1]).putFloat(calibrationKey("BoxX"), miniPercent("miniX", 76.0f) / 100.0f).putFloat(calibrationKey("BoxY"), miniPercent("miniY", 0.0f) / 100.0f).putFloat(calibrationKey("BoxW"), miniPercent("miniW", 15.3f) / 100.0f).putFloat(calibrationKey("BoxH"), miniPercent("miniH", 21.0f) / 100.0f).putBoolean(calibrationKey("NavValid"), zNavigateFresh).putBoolean(calibrationKey("Calibrated"), true).apply();
                    this.mode = 0;
                    this.previewY = -1.0f;
                    this.previewX = -1.0f;
                    MainActivity.this.status.setText(zNavigateFresh ? "Player point calibrated for this leveling map" : "Navigate was not detected; keep the bot running and calibrate again");
                }
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                invalidate();
                performClick();
                return true;
            }
            if (this.mode == 4) {
                float[] fArrDetectedNavigatePosition2 = detectedNavigatePosition();
                float fMax = Math.max(0.0f, Math.min(1.0f, this.lastX / Math.max(1, getWidth())));
                float fMax2 = Math.max(0.0f, Math.min(1.0f, this.lastY / Math.max(1, getHeight())));
                boolean z3 = navigateFresh() && MainActivity.this.prefs.getBoolean(calibrationKey("Calibrated"), false) && MainActivity.this.prefs.getBoolean(calibrationKey("NavValid"), false);
                if (MainActivity.this.prefs.getBoolean("running", false)) {
                    MainActivity.this.status.setText("Stop the bot before calibrating projection scale");
                } else if (!z3) {
                    MainActivity.this.status.setText("Calibrate the player point first and wait for Navigate detection");
                } else {
                    float f = MainActivity.this.prefs.getFloat(calibrationKey("MapX"), 0.5f);
                    float f2 = MainActivity.this.prefs.getFloat(calibrationKey("MapY"), 0.5f);
                    float f3 = MainActivity.this.prefs.getFloat(calibrationKey("NavX"), 0.5f);
                    float f4 = MainActivity.this.prefs.getFloat(calibrationKey("NavY"), 0.5f);
                    float f5 = fArrDetectedNavigatePosition2[0] - f3;
                    float f6 = fArrDetectedNavigatePosition2[1] - f4;
                    SharedPreferences.Editor editorEdit = MainActivity.this.prefs.edit();
                    if (Math.abs(f5) >= 0.02f) {
                        float f7 = f - fMax;
                        if (Math.abs(f7) >= 0.005f) {
                            float f8 = f7 / f5;
                            if (Math.abs(f8) >= 0.01f && Math.abs(f8) <= 10.0f) {
                                editorEdit.putFloat(calibrationKey("ScaleX"), f8);
                                z = true;
                            } else {
                                z = false;
                            }
                            if (Math.abs(f6) >= 0.02f) {
                                float f9 = f2 - fMax2;
                                if (Math.abs(f9) >= 0.005f) {
                                    float f10 = f9 / f6;
                                    if (Math.abs(f10) >= 0.01f && Math.abs(f10) <= 10.0f) {
                                        editorEdit.putFloat(calibrationKey("ScaleY"), f10);
                                        z2 = true;
                                    } else {
                                        z2 = false;
                                    }
                                    if (!z && !z2) {
                                        MainActivity.this.status.setText("Move farther from the reference point, then tap your known player location on the map");
                                    } else {
                                        editorEdit.apply();
                                        MainActivity.this.status.setText("Projection scale calibrated" + ((z && z2) ? " (X and Y)" : z ? " (X; move vertically to calibrate Y)" : " (Y; move horizontally to calibrate X)"));
                                        invalidate();
                                    }
                                }
                            }
                        }
                    }
                }
                this.mode = 0;
                this.previewY = -1.0f;
                this.previewX = -1.0f;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                invalidate();
                performClick();
                return true;
            }
            if (this.mode == 2) {
                addPoint(this.lastX / Math.max(1, getWidth()), this.lastY / Math.max(1, getHeight()));
            }
            performClick();
            return true;
        }

        @Override // android.view.View
        public boolean performClick() {
            super.performClick();
            return true;
        }

        private float getXFromLastTap() {
            return this.lastX / getWidth();
        }

        private float getYFromLastTap() {
            return this.lastY / getHeight();
        }

        private float mapX(float f, float f2) {
            SharedPreferences sharedPreferences;
            String str;
            if (MainActivity.this.prefs.getBoolean("macroOriginReady", false)) {
                sharedPreferences = MainActivity.this.prefs;
                str = "macroOriginX";
            } else {
                sharedPreferences = MainActivity.this.prefs;
                str = "playerX";
            }
            return keepInsideMap(((f - sharedPreferences.getFloat(str, 0.5f)) + 0.5f) * f2, f2);
        }

        private float mapY(float f, float f2) {
            SharedPreferences sharedPreferences;
            String str;
            if (MainActivity.this.prefs.getBoolean("macroOriginReady", false)) {
                sharedPreferences = MainActivity.this.prefs;
                str = "macroOriginY";
            } else {
                sharedPreferences = MainActivity.this.prefs;
                str = "playerY";
            }
            return keepInsideMap(((f - sharedPreferences.getFloat(str, 0.5f)) + 0.5f) * f2, f2);
        }

        private float keepInsideMap(float f, float f2) {
            float fMin = Math.min(MainActivity.this.dp(11.0f), Math.max(0.0f, 0.5f * f2));
            return Math.max(fMin, Math.min(Math.max(fMin, f2 - fMin), f));
        }

        void setMode(int i) {
            if (!MainActivity.this.prefs.getBoolean("running", false) || i == 3) {
                this.mode = i;
                MainActivity.this.status.setText(i == 3 ? "Drag the light-cyan player point to its known location" : i == 4 ? "Tap the known current player location on the map" : "Tap map to add waypoint");
            } else {
                this.mode = 0;
                MainActivity.this.status.setText("Stop the bot before calibrating or editing the map");
            }
        }

        String getPoints() {
            return this.points;
        }

        void setPoints(String str) {
            if (str == null) {
                str = "";
            }
            this.points = str;
            invalidate();
        }

        private void addPoint(float f, float f2) {
            if (this.mode == 0 || MainActivity.this.prefs.getBoolean("running", false)) {
                this.mode = 0;
                return;
            }
            MainActivity.this.ensureMacroMapOrigin();
            String str = String.format(Locale.US, "%.4f,%.4f", Float.valueOf(f + (MainActivity.this.prefs.getFloat("macroOriginX", MainActivity.this.prefs.getFloat("playerX", 0.5f)) - 0.5f)), Float.valueOf(f2 + (MainActivity.this.prefs.getFloat("macroOriginY", MainActivity.this.prefs.getFloat("playerY", 0.5f)) - 0.5f)));
            if (!this.points.isEmpty()) {
                str = this.points + ";" + str;
            }
            this.points = str;
            this.mode = 0;
            invalidate();
            MainActivity.this.saveSettings();
            MainActivity.this.status.setText("Waypoint added");
        }

        private void drawRandomTrail(Canvas canvas, float f, float f2) {
            if (MainActivity.this.prefs.getBoolean("randomMode", false)) {
                String string = MainActivity.this.prefs.getString("randomTrail", "");
                String[] strArrSplit = string.isEmpty() ? new String[0] : string.split(";");
                this.p.setColor(-65281);
                this.p.setStrokeWidth(MainActivity.this.dp(3.0f));
                this.p.setStyle(Paint.Style.STROKE);
                float f3 = -1.0f;
                float f4 = -1.0f;
                for (String str : strArrSplit) {
                    String[] strArrSplit2 = str.split(",");
                    if (strArrSplit2.length == 2) {
                        try {
                            try {
                                float fMapX = mapX(Float.parseFloat(strArrSplit2[0]), f);
                                float fMapY = mapY(Float.parseFloat(strArrSplit2[1]), f2);
                                if (f3 >= 0.0f) {
                                    canvas.drawLine(f3, f4, fMapX, fMapY, this.p);
                                }
                                f3 = fMapX;
                                f4 = fMapY;
                            } catch (Exception e) {
                            }
                        } catch (Exception e2) {
                        }
                    }
                }
                if (f3 >= 0.0f) {
                    this.p.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(f3, f4, MainActivity.this.dp(5.0f), this.p);
                }
                this.p.setStyle(Paint.Style.FILL);
            }
        }

        private void drawWaypointTrail(Canvas canvas, float f, float f2) {
            if (MainActivity.this.prefs.getBoolean("randomMode", false)) {
                return;
            }
            String string = MainActivity.this.prefs.getString("waypointTrail", "");
            if (string.isEmpty()) {
                return;
            }
            this.p.setColor(Color.rgb(60, 225, 255));
            this.p.setStrokeWidth(MainActivity.this.dp(3.0f));
            this.p.setStyle(Paint.Style.STROKE);
            float f3 = -1.0f;
            float f4 = -1.0f;
            for (String str : string.split(";")) {
                String[] strArrSplit = str.split(",");
                if (strArrSplit.length == 2) {
                    try {
                        try {
                            float fMapX = mapX(Float.parseFloat(strArrSplit[0]), f);
                            float fMapY = mapY(Float.parseFloat(strArrSplit[1]), f2);
                            if (f3 >= 0.0f) {
                                canvas.drawLine(f3, f4, fMapX, fMapY, this.p);
                            }
                            f3 = fMapX;
                            f4 = fMapY;
                        } catch (Exception e) {
                        }
                    } catch (Exception e2) {
                    }
                }
            }
            if (f3 >= 0.0f) {
                this.p.setStyle(Paint.Style.FILL);
                canvas.drawCircle(f3, f4, MainActivity.this.dp(5.0f), this.p);
            }
            this.p.setStyle(Paint.Style.FILL);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float f;
            int i;
            String[] strArr;
            float f2;
            float f3;
            int i2;
            int i3;
            float f4;
            float f5;
            float f6;
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            float f7 = 0.0f;
            char c = 0;
            if (this.mapImage != null) {
                this.p.setAlpha(255);
                this.p.setColor(-1);
                this.p.setStyle(Paint.Style.FILL);
                canvas.drawBitmap(this.mapImage, (Rect) null, new RectF(0.0f, 0.0f, width, height), this.p);
                this.p.setColor(Color.argb(42, 0, 0, 0));
                canvas.drawRect(0.0f, 0.0f, width, height, this.p);
            } else {
                this.p.setColor(Color.rgb(20, 30, 37));
                canvas.drawRect(0.0f, 0.0f, width, height, this.p);
            }
            this.p.setColor(Color.rgb(44, 62, 72));
            this.p.setStrokeWidth(1.0f);
            char c2 = 1;
            for (int i4 = 1; i4 < 10; i4++) {
                float f8 = i4;
                float f9 = (width * f8) / 10.0f;
                canvas.drawLine(f9, 0.0f, f9, height, this.p);
                float f10 = (height * f8) / 10.0f;
                canvas.drawLine(0.0f, f10, width, f10, this.p);
            }
            drawRandomTrail(canvas, width, height);
            drawWaypointTrail(canvas, width, height);
            float[] fArrPlayerMapPosition = playerMapPosition();
            float[] fArrSmoothPlayerMapPosition = smoothPlayerMapPosition(fArrPlayerMapPosition[0], fArrPlayerMapPosition[1], MainActivity.this.prefs.getLong("returnNavigateAt", 0L));
            float f11 = (this.mode != 3 || this.previewX < 0.0f) ? fArrSmoothPlayerMapPosition[0] * width : this.previewX;
            if (this.mode == 3 && this.previewY >= 0.0f) {
                f = this.previewY;
            } else {
                f = fArrSmoothPlayerMapPosition[1] * height;
            }
            float f12 = f;
            String[] strArrSplit = this.points.isEmpty() ? new String[0] : this.points.split(";");
            boolean z = MainActivity.this.prefs.getBoolean("running", false);
            int i5 = MainActivity.this.prefs.getInt("currentWaypoint", -1);
            int length = strArrSplit.length;
            float f13 = -1.0f;
            float f14 = -1.0f;
            int i6 = 0;
            int i7 = 0;
            while (i6 < length) {
                String[] strArrSplit2 = strArrSplit[i6].split(",");
                if (strArrSplit2.length != 2) {
                    i = i5;
                    strArr = strArrSplit;
                    f2 = width;
                    f3 = height;
                    i2 = length;
                    i3 = i7;
                    f4 = f12;
                    f5 = f11;
                } else {
                    try {
                        float fMapX = mapX(Float.parseFloat(strArrSplit2[c]), width);
                        float fMapY = mapY(Float.parseFloat(strArrSplit2[c2]), height);
                        if (f13 >= f7) {
                            try {
                                this.p.setColor(z ? Color.rgb(55, 235, 190) : Color.rgb(73, 198, 166));
                                this.p.setStrokeWidth(z ? MainActivity.this.dp(3.0f) : MainActivity.this.dp(2.0f));
                                i = i5;
                                strArr = strArrSplit;
                                f2 = width;
                                f5 = f11;
                                f3 = height;
                                f4 = f12;
                                i2 = length;
                                f6 = fMapY;
                            } catch (Exception e) {
                                i = i5;
                                strArr = strArrSplit;
                                f2 = width;
                                f3 = height;
                                i2 = length;
                                f4 = f12;
                                f5 = f11;
                            }
                            try {
                                canvas.drawLine(f13, f14, fMapX, fMapY, this.p);
                            } catch (Exception e2) {
                                i3 = i7;
                            }
                        } else {
                            i = i5;
                            strArr = strArrSplit;
                            f2 = width;
                            f3 = height;
                            i2 = length;
                            f4 = f12;
                            f5 = f11;
                            f6 = fMapY;
                        }
                        if (z) {
                            i3 = i7;
                            if (i3 == i) {
                                try {
                                    this.p.setStyle(Paint.Style.STROKE);
                                    this.p.setColor(-256);
                                    this.p.setStrokeWidth(MainActivity.this.dp(3.0f));
                                    canvas.drawCircle(fMapX, f6, MainActivity.this.dp(15.0f), this.p);
                                    this.p.setStyle(Paint.Style.FILL);
                                } catch (Exception e3) {
                                    i7 = i3;
                                }
                            }
                        } else {
                            i3 = i7;
                        }
                        this.p.setColor(i3 == 0 ? Color.rgb(105, 168, 255) : Color.rgb(245, 168, 75));
                        if (z && i3 == i) {
                            this.p.setColor(-256);
                        }
                        canvas.drawCircle(fMapX, f6, MainActivity.this.dp(8.0f), this.p);
                        this.p.setColor(-16777216);
                        this.p.setTextSize(MainActivity.this.dp(10.0f));
                        i7 = i3 + 1;
                        canvas.drawText(String.valueOf(i7), fMapX - MainActivity.this.dp(3.0f), f6 + MainActivity.this.dp(3.0f), this.p);
                        f13 = fMapX;
                        f14 = f6;
                    } catch (Exception e4) {
                        i = i5;
                        strArr = strArrSplit;
                        f2 = width;
                        f3 = height;
                        i2 = length;
                        i3 = i7;
                        f4 = f12;
                        f5 = f11;
                    }
                    i6++;
                    f11 = f5;
                    f12 = f4;
                    i5 = i;
                    strArrSplit = strArr;
                    length = i2;
                    width = f2;
                    height = f3;
                    f7 = 0.0f;
                    c = 0;
                    c2 = 1;
                }
                i7 = i3;
                i6++;
                f11 = f5;
                f12 = f4;
                i5 = i;
                strArrSplit = strArr;
                length = i2;
                width = f2;
                height = f3;
                f7 = 0.0f;
                c = 0;
                c2 = 1;
            }
            float f15 = f12;
            float f16 = f11;
            if (playerPointVisible()) {
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(MainActivity.this.dp(2.0f));
                this.p.setColor(-1);
                canvas.drawCircle(f16, f15, MainActivity.this.dp(10.0f), this.p);
                this.p.setStyle(Paint.Style.FILL);
                this.p.setColor(-16711681);
                canvas.drawCircle(f16, f15, MainActivity.this.dp(6.0f), this.p);
                this.p.setColor(-1);
                this.p.setTextSize(MainActivity.this.dp(10.0f));
                this.p.setTextAlign(Paint.Align.CENTER);
                canvas.drawText("PLAYER", f16, f15 + MainActivity.this.dp(22.0f), this.p);
                this.p.setTextAlign(Paint.Align.LEFT);
            }
            if (z) {
                this.p.setColor(-1);
                this.p.setTextSize(MainActivity.this.dp(12.0f));
                canvas.drawText(MainActivity.this.prefs.getString("botState", "ROUTE ACTIVE"), getPaddingLeft() + MainActivity.this.dp(4.0f), MainActivity.this.dp(18.0f), this.p);
                StringBuilder sb = new StringBuilder();
                for (int i8 = 0; i8 < 6; i8++) {
                    if (MainActivity.this.prefs.getBoolean("a" + i8 + "active", false)) {
                        if (sb.length() > 0) {
                            sb.append("  ");
                        }
                        sb.append("SKILL ").append(i8 + 1);
                    }
                }
                long j = MainActivity.this.prefs.getLong("lastActionAt", 0L);
                String string = MainActivity.this.prefs.getString("lastAction", "");
                if (!string.isEmpty() && System.currentTimeMillis() - j < 1200) {
                    if (sb.length() > 0) {
                        sb.append("  ");
                    }
                    sb.append(string);
                }
                if (sb.length() > 0) {
                    this.p.setColor(Color.rgb(255, 235, 100));
                    canvas.drawText("USING: " + sb.toString(), getPaddingLeft() + MainActivity.this.dp(4.0f), MainActivity.this.dp(36.0f), this.p);
                }
            }
        }
    }
}
