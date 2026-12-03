package com.diablombot;

import android.app.Activity;
import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.util.TypedValue;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Map;
import java.util.Properties;

public class MainActivity extends Activity {
  private static final int CAPTURE_REQUEST = 741;
  private SharedPreferences prefs;
  private EditText miniX, miniY, miniW, miniH, markerTolerance, healthLeft, healthRight, healthTop, healthBottom, stickX, stickY, stickRadius, minimapStickMoveX, minimapStickMoveY, arrival, waypointDelay, waypointTapAmount, waypointStallTimeout, waypointAttackSkillLimit, randomRadius, randomDelay, randomDuration, randomRouteRadius;
  private CheckBox waypointMode, randomMode;
  private CheckBox returnEnabled, returnUsePlayerAnchor, autoMining, learnMap;
  private EditText minimapReturnRadius;
  private EditText[] miningArea = new EditText[8];
  private EditText[] attackDelay = new EditText[6], otherDelay = new EditText[6];
  private CheckBox[] attackEnabled = new CheckBox[6], otherEnabled = new CheckBox[6];
  private TextView status;
  private WaypointView map;
  private Button[] macroMapButtons = new Button[3];
  private boolean startRequestedFromMini=false;
  private boolean captureRequestPending=false, startBotAfterCapture=false, captureDeniedThisSession=false;
  private static final int STORAGE_REQUEST=781;
  private boolean saveFilePending=false,loadFilePending=false;

  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    prefs = getSharedPreferences("macro", MODE_PRIVATE);
    if(Build.VERSION.SDK_INT>=23&&!canUseSettingsFile()){loadFilePending=settingsFile().isFile();if(loadFilePending)requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.WRITE_EXTERNAL_STORAGE},STORAGE_REQUEST);}else loadSettingsFileIfPresent();
    if (prefs.getInt("referenceAssetsVersion", 0) < 1) {
      prefs.edit().remove("returnTargetUri").remove("returnNavigateUri").putInt("referenceAssetsVersion", 1).apply();
    }
    if (prefs.getInt("referenceAssetsVersion", 0) < 2) {
      prefs.edit().remove("returnTargetUri").putInt("referenceAssetsVersion", 2).apply();
    }
    if (prefs.getInt("referenceAssetsVersion", 0) < 3) {
      // Refresh the built-in Navigate reference supplied for this minimap layout.
      prefs.edit().remove("returnNavigateUri").putInt("referenceAssetsVersion", 3).apply();
    }
    if (prefs.getInt("referenceAssetsVersion", 0) < 4) {
      // Use the clear Navigate symbol supplied for player-position calibration.
      prefs.edit().remove("returnNavigateUri").putInt("referenceAssetsVersion", 4).apply();
    }
    migrateReturnSearchLocations();
    migrateMinimapStickScales();
    ensureMacroMapOrigin();
    migrateOldSkillPositions();
    enableAttackSkillsIfNoneSelected();
    if(!prefs.getBoolean("running",false))prefs.edit().putBoolean("mapTracking",false).putBoolean("miniHiddenByUser",true).putBoolean("mainMinimized",false).putBoolean("routeWindowVisible",false).putBoolean("returnNavigateFound",false).putBoolean("returnTargetFound",false).apply();
    LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.argb(224, 17, 23, 30));
    ScrollView scroll = new ScrollView(this); scroll.setVerticalScrollBarEnabled(true); scroll.setScrollbarFadingEnabled(false);
    LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(10), dp(4), dp(10), dp(14)); page.setBackgroundColor(Color.TRANSPARENT);
    scroll.addView(page);
    setContentView(root);
    configureFloatingWindow();
    LinearLayout windowBar = new LinearLayout(this); windowBar.setGravity(android.view.Gravity.CENTER_VERTICAL); windowBar.setPadding(dp(8), 0, dp(4), 0); windowBar.setBackgroundColor(Color.rgb(10, 15, 20));
    TextView windowTitle = new TextView(this); windowTitle.setText("Diablo M Bot"); windowTitle.setTextColor(Color.WHITE); windowTitle.setTextSize(15); windowTitle.setContentDescription("Drag to move main window");
    windowBar.addView(windowTitle, new LinearLayout.LayoutParams(0, dp(44), 1));
    Button minimizeMain = button("_"); minimizeMain.setTextSize(17); minimizeMain.setPadding(0, 0, 0, 0); minimizeMain.setContentDescription("Minimize main window to fixed Main sidebar"); minimizeMain.setOnClickListener(v -> minimizeMainWindow()); windowBar.addView(minimizeMain, new LinearLayout.LayoutParams(dp(48), dp(42)));
    final float[] dragStart = {0, 0}; final int[] windowStart = {0, 0};
    windowTitle.setOnTouchListener((v, e) -> {
      if (e.getAction() == MotionEvent.ACTION_DOWN) { WindowManager.LayoutParams lp = getWindow().getAttributes(); dragStart[0] = e.getRawX(); dragStart[1] = e.getRawY(); windowStart[0] = lp.x; windowStart[1] = lp.y; return true; }
      if (e.getAction() == MotionEvent.ACTION_MOVE) { WindowManager.LayoutParams lp = getWindow().getAttributes(); int sw = getResources().getDisplayMetrics().widthPixels, sh = getResources().getDisplayMetrics().heightPixels; lp.x = (int)Math.max(0, Math.min(sw - lp.width, windowStart[0] + e.getRawX() - dragStart[0])); lp.y = (int)Math.max(0, Math.min(sh - lp.height, windowStart[1] + e.getRawY() - dragStart[1])); getWindow().setAttributes(lp); return true; }
      return e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL;
    });
    root.addView(windowBar, match());
    root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
    addText(page, "Created by JSGD", 16, Color.YELLOW);
    addText(page, "Sharval Wilds · joystick movement and combat actions", 14, Color.LTGRAY);
    addText(page, "Screen capture and Accessibility are required. When Android asks what to capture, choose Entire screen so the minimap and game remain visible to detection. Player color is sampled automatically at the center of the screen when capture starts. Calibrate the minimap, health-bar target, and tap targets on your own HUD.", 14, Color.rgb(255, 205, 135));

    addText(page, "Movement joystick", 19, Color.WHITE);
    Button setStick = button("Set Movement Joystick"); setStick.setOnClickListener(v -> pick("stick")); page.addView(setStick, match());
    LinearLayout minimapStickScaleRow = new LinearLayout(this);
    minimapStickMoveX = field(minimapStickScaleRow, "Small joystick move X", get("minimapStickMoveX", "0.80"));
    minimapStickMoveY = field(minimapStickScaleRow, "Small joystick move Y", get("minimapStickMoveY", "0.80"));
    page.addView(minimapStickScaleRow);
    addText(page, "Minimap return steers from the yellow center + toward the blue target +. X/Y are joystick pixels per projected screen pixel; both default to 0.80.", 12, Color.LTGRAY);
    LinearLayout stickRow = new LinearLayout(this);
    stickX = field(stickRow, "Stick X %", get("stickX", "28")); stickY = field(stickRow, "Stick Y %", get("stickY", "84")); stickRadius = field(stickRow, "Travel %", get("radius", "8")); page.addView(stickRow);
    addText(page, "Movement mode", 19, Color.WHITE);
    LinearLayout modeRow = new LinearLayout(this);
    waypointMode = new CheckBox(this); waypointMode.setText("Waypoint move"); waypointMode.setTextColor(Color.WHITE);
    randomMode = new CheckBox(this); randomMode.setText("Random move"); randomMode.setTextColor(Color.WHITE);
    boolean randomSelected=prefs.getBoolean("randomMode",false); randomMode.setChecked(randomSelected); waypointMode.setChecked(!randomSelected);
    waypointMode.setOnCheckedChangeListener((v,checked)->{if(checked)randomMode.setChecked(false);else if(!randomMode.isChecked())waypointMode.setChecked(true);});
    randomMode.setOnCheckedChangeListener((v,checked)->{if(checked)waypointMode.setChecked(false);else if(!waypointMode.isChecked())randomMode.setChecked(true);});
    modeRow.addView(waypointMode,new LinearLayout.LayoutParams(0,dp(48),1)); modeRow.addView(randomMode,new LinearLayout.LayoutParams(0,dp(48),1)); page.addView(modeRow);
    LinearLayout randomRow = new LinearLayout(this); randomRadius=field(randomRow,"Random stick radius %",get("randomRadius","8")); randomDelay=field(randomRow,"Delay between moves sec",get("randomDelay","2")); page.addView(randomRow);
    LinearLayout randomRouteRadiusRow = new LinearLayout(this); randomRouteRadius=field(randomRouteRadiusRow,"Return-to-start radius %",get("randomRouteRadius","25")); page.addView(randomRouteRadiusRow);
    addText(page, "In Random move mode, exceeding this radius returns along the recorded route to its start when Minimap random move is off. The old map route is cleared when the player reaches the start.", 13, Color.LTGRAY);
    LinearLayout durationRow = new LinearLayout(this); randomDuration=field(durationRow,"Roam before return (sec)",get("randomDuration","300")); page.addView(durationRow);
    addText(page, "With Minimap random move on, exceeding this radius pauses roaming and forces the bot to return to the target. Random movement resumes after the target is reached.", 13, Color.LTGRAY);
    returnEnabled = new CheckBox(this); returnEnabled.setText("Minimap random move"); returnEnabled.setTextColor(Color.WHITE); returnEnabled.setChecked(prefs.getBoolean("returnEnabled",false)); page.addView(returnEnabled);
    learnMap = new CheckBox(this); learnMap.setText("Learn safe routes and monster locations"); learnMap.setTextColor(Color.WHITE); learnMap.setChecked(prefs.getBoolean("learnMap",true)); page.addView(learnMap);
    addText(page, "Saves clear and blocked movement directions and monster sightings for the selected map. Random move can revisit saved monster locations. Learning is stored on this device; learned movement stays inside the Return radius.", 12, Color.LTGRAY);
    LinearLayout returnRow = new LinearLayout(this); minimapReturnRadius=field(returnRow,"Return radius % of minimap",get("returnRadius",get("minimapReturnRadius","25"))); page.addView(returnRow);
    autoMining = new CheckBox(this); autoMining.setText("Auto mining"); autoMining.setTextColor(Color.WHITE); autoMining.setChecked(prefs.getBoolean("autoMining",false)); page.addView(autoMining);
    addText(page, "Requires Random move and Minimap random move. Searches Mines.jpg on the minimap inside the return radius. The purple screen area is searched for the gem; the orange area is searched for pickaxe and hand buttons. Adjust these percentage rectangles to match your landscape HUD.", 12, Color.LTGRAY);
    LinearLayout miningPurpleRow = new LinearLayout(this);
    miningArea[0]=field(miningPurpleRow,"Gem left %",get("gemAreaX","26.6")); miningArea[1]=field(miningPurpleRow,"Top %",get("gemAreaY","8.5")); miningArea[2]=field(miningPurpleRow,"Width %",get("gemAreaW","49")); miningArea[3]=field(miningPurpleRow,"Height %",get("gemAreaH","58.5")); page.addView(miningPurpleRow);
    LinearLayout miningOrangeRow = new LinearLayout(this);
    miningArea[4]=field(miningOrangeRow,"Buttons left %",get("buttonAreaX","65.5")); miningArea[5]=field(miningOrangeRow,"Top %",get("buttonAreaY","26.6")); miningArea[6]=field(miningOrangeRow,"Width %",get("buttonAreaW","16.7")); miningArea[7]=field(miningOrangeRow,"Height %",get("buttonAreaH","30")); page.addView(miningOrangeRow);
    addText(page, "Random movement returns to the selected minimap target when the player moves beyond this radius. During return, monster attacks pause movement; after fresh scans show no monster for 1 second, return resumes. Random movement resumes after reaching the target.", 13, Color.LTGRAY);
    returnUsePlayerAnchor = new CheckBox(this); returnUsePlayerAnchor.setText("Use player + on minimap as return origin"); returnUsePlayerAnchor.setTextColor(Color.WHITE); returnUsePlayerAnchor.setChecked(prefs.getBoolean("returnUsePlayerAnchor",true)); page.addView(returnUsePlayerAnchor);
    Button setPlayerAnchor = button("Set player + on minimap"); setPlayerAnchor.setOnClickListener(v -> setPlayerReturnAnchor()); page.addView(setPlayerAnchor,match());
    Button calibrateMinimap = button("Calibrate minimap point"); calibrateMinimap.setOnClickListener(v -> calibrateMinimapBox()); page.addView(calibrateMinimap,match());
    addText(page, "Drag the yellow + onto the player point. Use Calibrate minimap point to drag the green minimap box into place; its position is saved for the current screen orientation.", 13, Color.LTGRAY);
    LinearLayout imageRow = new LinearLayout(this);
    LinearLayout targetColumn = new LinearLayout(this); targetColumn.setOrientation(LinearLayout.VERTICAL);
    Button targetImage = button("Replace target.jpg"); targetImage.setOnClickListener(v -> chooseReferenceImage(742)); targetColumn.addView(targetImage,match());
    imageRow.addView(targetColumn,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1));
    LinearLayout navigateColumn = new LinearLayout(this); navigateColumn.setOrientation(LinearLayout.VERTICAL);
    Button navigateImage = button("Replace navigate.jpg"); navigateImage.setOnClickListener(v -> chooseReferenceImage(743)); navigateColumn.addView(navigateImage,match());
    imageRow.addView(navigateColumn,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1)); page.addView(imageRow);
    addText(page, "Minimap calibration", 19, Color.WHITE);
    addText(page, "Light-green search rectangle on the landscape minimap (% of screen): left, top, width, height. Target and Navigate references are tracked inside this area; the player marker color is sampled at capture start.", 13, Color.LTGRAY);
    LinearLayout row = new LinearLayout(this);
    miniX = field(row, "Left %", get("miniX", "76")); miniY = field(row, "Top %", get("miniY", "0")); page.addView(row);
    row = new LinearLayout(this);
    miniW = field(row, "Width %", get("miniW", "15.3")); miniH = field(row, "Height %", get("miniH", "21")); page.addView(row);
    row = new LinearLayout(this);
    markerTolerance = field(row, "Color tolerance", get("markerTol", "55")); page.addView(row);

    addText(page, "Monster health-bar detection", 19, Color.WHITE);
    addText(page, "Checks the reference red health-bar color at the top center of the screen continuously. Attack skills run while the color is visible; route movement resumes when it disappears.", 13, Color.LTGRAY);

    addText(page, "Macro map waypoints", 19, Color.WHITE);
    addText(page, "The player stays at the map center. Tap anywhere on the map to add route waypoints; waypoint and random movement steer the configured joystick from the screen joystick center toward the route direction. Skill and item actions still tap their configured targets.", 13, Color.LTGRAY);
    addText(page, "Select leveling map", 14, Color.WHITE);
    LinearLayout mapChoices = new LinearLayout(this);
    String[] mapNames = {"Sw-Moonlit", "Sw-Glade", "Sw-Wicker"};
    String[] mapLabels = {"Moonlit", "Glade", "Wicker"};
    for (int i = 0; i < mapNames.length; i++) {
      final String name = mapNames[i];
      Button choice = button(mapLabels[i]);
      macroMapButtons[i] = choice;
      choice.setOnClickListener(v -> selectMacroMap(name));
      mapChoices.addView(choice, new LinearLayout.LayoutParams(0, dp(48), 1));
    }
    page.addView(mapChoices);
    map = new WaypointView(this); LinearLayout.LayoutParams mapParams = match(); mapParams.height = dp(240); page.addView(map, mapParams); map.setPoints(prefs.getString("waypoints", ""));
    updateMacroMapButtons();
    addText(page, "After screen-capture approval, drag the light-cyan point to your known location. To measure projection scale, move your character to a second known map location, then tap Calibrate projection scale and tap that location. Live Navigate tracking and minimap overlays run only while the bot is started.", 12, Color.LTGRAY);
    row = new LinearLayout(this);
    Button addWp = button("Add waypoint"); addWp.setOnClickListener(v -> map.setMode(2)); row.addView(addWp, new LinearLayout.LayoutParams(0, dp(54), 1));
    Button calibratePlayer = button("Calibrate player point"); calibratePlayer.setOnClickListener(v -> map.setMode(3)); row.addView(calibratePlayer, new LinearLayout.LayoutParams(0, dp(54), 1));
    page.addView(row);
    row = new LinearLayout(this);
    Button calibrateScale = button("Calibrate projection scale"); calibrateScale.setOnClickListener(v -> map.setMode(4)); row.addView(calibrateScale, match());
    page.addView(row);
    row = new LinearLayout(this);
    Button clearWp = button("Clear waypoints"); clearWp.setOnClickListener(v -> { map.setPoints(""); prefs.edit().putString("waypointTrail", "").putString("randomTrail", "").putBoolean("waypointStartValid",false).putBoolean("waypointStartPending",false).putInt("currentWaypoint", -1).apply(); saveSettings(); map.invalidate(); status.setText("Waypoints and drawn movement cleared"); }); row.addView(clearWp, new LinearLayout.LayoutParams(0, dp(54), 1));
    Button loop = button("Loop route: " + (prefs.getBoolean("loop", true) ? "On" : "Off")); loop.setOnClickListener(v -> { boolean enabled=!prefs.getBoolean("loop",true); prefs.edit().putBoolean("loop",enabled).apply(); loop.setText("Loop route: "+(enabled?"On":"Off")); }); row.addView(loop, new LinearLayout.LayoutParams(0, dp(54), 1)); page.addView(row);
    row = new LinearLayout(this); arrival = field(row, "Arrive radius %", get("arrival", "4")); page.addView(row);
    row = new LinearLayout(this); waypointDelay = field(row, "Wait duration at waypoint (sec)", get("waypointDelay", "0")); page.addView(row);
    row = new LinearLayout(this); waypointTapAmount = field(row, "Joystick pushes per waypoint", get("waypointTapAmount", "10")); page.addView(row);
    row = new LinearLayout(this); waypointStallTimeout = field(row, "Skip waypoint after no progress (sec)", get("waypointStallTimeout", "15")); page.addView(row);

    addText(page, "Waypoint unstuck", 19, Color.WHITE);
    addText(page, "Advance to the next waypoint after this many attack skills have been used while it is active. Set 0 to disable.", 13, Color.LTGRAY);
    LinearLayout unstuckRow = new LinearLayout(this); waypointAttackSkillLimit=field(unstuckRow,"Attack skills before next waypoint (0 = off)",get("waypointAttackSkillLimit","0")); page.addView(unstuckRow);
    addText(page, "Attack skills · sequence 1 to 6", 19, Color.WHITE);
    addText(page, "Set each skill's tap point anywhere on the phone screen. Enabled attack skills run in order and stay pressed for the configured time.", 13, Color.LTGRAY);
    addActionRows(page, true);
    addText(page, "Other actions · potion / passive", 19, Color.WHITE);
    addText(page, "Set each action's tap point anywhere on the phone screen. Enabled actions run in order: potion, passive skill, then other actions 1 to 4. Each action has its own initial delay and repeat interval.", 13, Color.LTGRAY);
    addActionRows(page, false);

    status = new TextView(this); status.setTextColor(Color.rgb(110, 220, 180)); status.setText("Bot stopped"); page.addView(status);
    Button save = button("Save settings"); save.setOnClickListener(v -> { saveSettings(); saveSettingsFile(); }); page.addView(save, match());
    Button start = button("Start bot"); start.setOnClickListener(v -> startBot()); page.addView(start, match());
    Button stop = button("Stop bot"); stop.setOnClickListener(v -> stopBotFromMain()); page.addView(stop, match());
    Button access = button("Open Accessibility settings"); access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); page.addView(access, match());
    Button exit = button("Exit app"); exit.setOnClickListener(v -> { prefs.edit().putBoolean("running",false).putBoolean("mapTracking",false).putBoolean("miniHiddenByUser",true).putBoolean("routeWindowVisible",false).putString("botState","BOT STOPPED").putString("returnFlow","").putBoolean("returnTargetFound",false).putBoolean("returnNavigateFound",false).putLong("returnNextAt",0).apply(); stopService(new Intent(this,CaptureService.class)); finishAndRemoveTask(); }); page.addView(exit, match());
    if (state == null && getIntent().getBooleanExtra("start_bot",false)) { startRequestedFromMini=true; getIntent().removeExtra("start_bot"); scroll.post(() -> startBot()); }

  }

  private void migrateMinimapStickScales() {
    if(prefs.getInt("minimapStickScaleVersion",0)>=4)return;
    // Set the requested projection scale on upgrade, including installations
    // that already stored an older/custom short-distance value.
    prefs.edit().putString("minimapStickMoveX","0.80").putString("minimapStickMoveY","0.80").putInt("minimapStickScaleVersion",4).apply();
  }
  private void selectMacroMap(String name) {
    prefs.edit().putString("macroMap", name).apply();
    if (map != null) map.setMap(name);
    updateMacroMapButtons();
  }
  private void updateMacroMapButtons() {
    String selected = prefs.getString("macroMap", "Sw-Moonlit");
    String[] names = {"Sw-Moonlit", "Sw-Glade", "Sw-Wicker"};
    for (int i = 0; i < names.length; i++) {
      if (macroMapButtons[i] != null) {
        boolean active = names[i].equals(selected);
        macroMapButtons[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(active ? Color.LTGRAY : Color.DKGRAY));
        macroMapButtons[i].setTextColor(active ? Color.BLACK : Color.WHITE);
      }
    }
  }
  private void migrateReturnSearchLocations() {
    SharedPreferences.Editor e=prefs.edit();boolean changed=false;
    if(!prefs.getBoolean("returnTargetAreaSet",false)&&prefs.contains("returnTargetAreaX")&&prefs.contains("returnTargetAreaY")){e.putBoolean("returnTargetAreaSet",true);changed=true;}
    if(!prefs.getBoolean("returnNavigateAreaSet",false)&&prefs.contains("returnNavigateAreaX")&&prefs.contains("returnNavigateAreaY")){e.putBoolean("returnNavigateAreaSet",true);changed=true;}
    if("70".equals(prefs.getString("miniX","70"))&&"3".equals(prefs.getString("miniY","3"))&&"28".equals(prefs.getString("miniW","28"))&&"35".equals(prefs.getString("miniH","35"))){e.putString("miniX","76").putString("miniY","0").putString("miniW","15.3").putString("miniH","21");changed=true;}
    if("76".equals(prefs.getString("miniX","76"))&&"0".equals(prefs.getString("miniY","0"))&&"18".equals(prefs.getString("miniW","18"))&&"21".equals(prefs.getString("miniH","21"))){e.putString("miniW","15.3");changed=true;}
    if("18".equals(prefs.getString("stickX","18"))&&"78".equals(prefs.getString("stickY","78"))){e.putString("stickX","28").putString("stickY","84");changed=true;}
    if(changed)e.apply();
  }
  private void ensureMacroMapOrigin() {
    if (prefs.getBoolean("macroOriginReady", false)) return;
    if (!prefs.getString("waypoints", "").isEmpty()) {
      prefs.edit().putFloat("macroOriginX", prefs.getFloat("playerX", .5f))
          .putFloat("macroOriginY", prefs.getFloat("playerY", .5f))
          .putBoolean("macroOriginReady", true).apply();
    }
  }

  private void configureFloatingWindow() {
    Window window = getWindow();
    window.setFormat(PixelFormat.TRANSLUCENT);
    window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
    window.setDimAmount(0f);
    window.setGravity(Gravity.TOP | Gravity.LEFT);
    int sw = getResources().getDisplayMetrics().widthPixels, sh = getResources().getDisplayMetrics().heightPixels;
    WindowManager.LayoutParams lp = window.getAttributes();
    lp.gravity = Gravity.TOP | Gravity.LEFT;
    lp.x = dp(14); lp.y = dp(54);
    lp.width = Math.min(sw - dp(24), dp(260));
    lp.height = Math.min(sh - dp(80), dp(360));
    window.setAttributes(lp);
  }

  private void minimizeMainWindow() {
    saveSettings();
    prefs.edit().putBoolean("mainMinimized", true).apply();
    Intent showTab = new Intent("com.diablombot.SHOW_MAIN_TAB").setPackage(getPackageName());
    sendBroadcast(showTab);
    getWindow().getDecorView().postDelayed(() -> moveTaskToBack(true), 150);
  }

  @Override public void onBackPressed() { minimizeMainWindow(); }

  private void addActionRows(LinearLayout page, boolean attack) {
    int count = attack ? 6 : 6;
    for (int i = 0; i < count; i++) {
      final int n = i;
      String key = (attack ? "a" : "o") + i;
      LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(8), dp(4), dp(8), dp(4)); card.setBackgroundColor(Color.rgb(30, 41, 51));
      String actionName = attack ? "Attack skill " + (i + 1) : (i == 0 ? "Potion" : i == 1 ? "Passive skill" : "Other action " + (i - 1));
      CheckBox enabled = new CheckBox(this); enabled.setText(actionName); enabled.setTextColor(Color.WHITE); enabled.setChecked(prefs.getBoolean(key + "on", false)); card.addView(enabled);
      if (attack) attackEnabled[i] = enabled; else otherEnabled[i] = enabled;
      Button pin = button("Set Tap Location"); pin.setOnClickListener(v -> pick(key)); card.addView(pin, match());
      LinearLayout fields = new LinearLayout(this);
      EditText delay = field(fields, "Initial delay sec", prefs.getString(key + "delay", "0"));
      EditText interval = attack ? null : field(fields, "Repeat sec", prefs.getString(key + "interval", "30"));
      EditText hold = attack ? field(fields, "Hold time sec", prefs.getString(key + "hold", "1")) : null;
      card.addView(fields);
      if (attack) attackDelay[i] = delay; else otherDelay[i] = interval;
      card.setTag(new Object[]{key, delay, interval, hold});
      LinearLayout.LayoutParams cp = match(); cp.bottomMargin = dp(6); page.addView(card, cp);
    }
  }

  private void pick(String target) { saveSettings(); prefs.edit().putString("picker",target).apply(); status.setText("Drag the marker anywhere on the phone screen; release to save the tap point"); }
  private boolean liveCaptureFresh(){return prefs!=null&&prefs.getBoolean("mapTracking",false)&&System.currentTimeMillis()-prefs.getLong("captureScanAt",0)<1500;}
  private void stopLiveCaptureWhenBotStopped(){if(prefs==null||prefs.getBoolean("running",false))return;prefs.edit().putBoolean("mapTracking",false).putBoolean("miniHiddenByUser",true).putBoolean("routeWindowVisible",false).putBoolean("returnNavigateFound",false).putBoolean("returnTargetFound",false).apply();stopService(new Intent(this,CaptureService.class));}
  private void startBot(){saveSettings();if(liveCaptureFresh()){beginBotRun();return;}requestScreenCapture(true);}
  private void requestScreenCapture(boolean startBot){captureDeniedThisSession=false;if(captureRequestPending){startBotAfterCapture|=startBot;return;}startBotAfterCapture=startBot;captureRequestPending=true;MediaProjectionManager manager=(MediaProjectionManager)getSystemService(Context.MEDIA_PROJECTION_SERVICE);startActivityForResult(fullDisplayCaptureIntent(manager),CAPTURE_REQUEST);}
  private void beginBotRun(){prefs.edit().putBoolean("mapTracking",true).putBoolean("running",true).putBoolean("miniHiddenByUser",false).putBoolean("routeWindowVisible",false).putBoolean("mainMinimized",false).putString("returnFlow","").putBoolean("returnTargetFound",false).putBoolean("returnNavigateFound",false).putString("waypointTrail","").putString("randomTrail","").putBoolean("macroOriginReady",false).putBoolean("playerValid",false).putLong("playerAt",0).putString("markerx","50").putString("markery","50").putBoolean("sampleMarker",true).putBoolean("markerSampled",false).putLong("sampleMarkerAt",System.currentTimeMillis()+500).putBoolean("sampleHealth",prefs.getBoolean("healthPointSet",false)).putBoolean("healthColorSampled",false).putLong("sampleHealthAt",System.currentTimeMillis()+700).apply();startRequestedFromMini=false;status.setText("Bot running · live map capture active");getWindow().getDecorView().postDelayed(()->hideMainAfterRouteWindow(1200),100);}
  private void hideMainAfterRouteWindow(long deadline){if(prefs==null||!prefs.getBoolean("running",false))return;if(prefs.getBoolean("routeWindowVisible",false)){prefs.edit().putBoolean("mainMinimized",false).apply();sendBroadcast(new Intent("com.diablombot.SHOW_MAIN_TAB").setPackage(getPackageName()));finish();}else if(System.currentTimeMillis()<deadline)getWindow().getDecorView().postDelayed(()->hideMainAfterRouteWindow(deadline),100);else finish();}
  private Intent fullDisplayCaptureIntent(MediaProjectionManager manager) {
    if (android.os.Build.VERSION.SDK_INT >= 34) {
      try {
        Class<?> configClass = Class.forName("android.media.projection.MediaProjectionConfig");
        Object config = configClass.getMethod("createConfigForDefaultDisplay").invoke(null);
        return (Intent)MediaProjectionManager.class
            .getMethod("createScreenCaptureIntent", configClass)
            .invoke(manager, config);
      } catch (Exception ignored) { }
    }
    return manager.createScreenCaptureIntent();
  }
  @Override protected void onResume() {
    super.onResume();
    if(prefs!=null)prefs.edit().putBoolean("mainMinimized",false).apply();
    refreshBotStatus();
    if(!loadFilePending)stopLiveCaptureWhenBotStopped();
  }
  private void refreshBotStatus() {
    if(status==null||prefs==null)return;
    status.setText(prefs.getBoolean("running",false)?prefs.getString("botState","BOT RUNNING"):"BOT STOPPED");
  }
  private void stopBotFromMain() {
    SharedPreferences.Editor e=prefs.edit().putBoolean("running",false).putBoolean("mapTracking",false).putBoolean("miniHiddenByUser",true).putBoolean("routeWindowVisible",false).putBoolean("returnNavigateFound",false).putBoolean("returnTargetFound",false).putString("botState","BOT STOPPED").putString("returnFlow","").putLong("returnNextAt",0).putInt("currentWaypoint",-1);
    for(int i=0;i<6;i++)e.putBoolean("a"+i+"active",false);
    e.apply();
    stopService(new Intent(this,CaptureService.class));
    status.setText("BOT STOPPED · live map tracking stopped");
  }
  @Override protected void onNewIntent(Intent intent) {
    super.onNewIntent(intent); setIntent(intent);
    if (intent.getBooleanExtra("start_bot",false)) { startRequestedFromMini=true; intent.removeExtra("start_bot"); getWindow().getDecorView().post(() -> startBot()); }
  }
  @Override protected void onActivityResult(int request, int result, Intent data) {
    super.onActivityResult(request, result, data);
    if ((request==742||request==743) && result==RESULT_OK && data!=null && data.getData()!=null) {
      Uri uri=data.getData(); try { getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored) {}
      prefs.edit().putString(request==742?"returnTargetUri":"returnNavigateUri",uri.toString()).apply();
      if(status!=null)status.setText(request==742?"Target point image selected":"Navigate marker image selected");
      return;
    }
    if (request == CAPTURE_REQUEST) {
      captureRequestPending=false;
      if (result == RESULT_OK && data != null) {
        boolean startBot=startBotAfterCapture;startBotAfterCapture=false;
        prefs.edit().putBoolean("mapTracking",true).putBoolean("running",startBot).apply();
        Intent service = new Intent(this, CaptureService.class).putExtra("result", result).putExtra("data", data);
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(service); else startService(service);
        if(startBot)beginBotRun();else status.setText("Live map tracking · bot stopped");
      } else { SharedPreferences.Editor e=prefs.edit().putBoolean("running",false).putBoolean("mapTracking",false).putBoolean("miniHiddenByUser",true).putBoolean("routeWindowVisible",false).putBoolean("mainMinimized",false);e.apply();startRequestedFromMini=false;startBotAfterCapture=false;captureDeniedThisSession=true;status.setText("Screen capture permission is needed to start the bot"); }
    }
  }
  private void setPlayerReturnAnchor() {
    // Open the minimap marker picker at the saved point, defaulting to its center.
    SharedPreferences.Editor edit=prefs.edit().putBoolean("returnUsePlayerAnchor",true).putFloat("returnPlayerAnchorX",prefs.getFloat("returnPlayerAnchorX",.5f)).putFloat("returnPlayerAnchorY",prefs.getFloat("returnPlayerAnchorY",.5f)).putBoolean("returnPlayerAnchorSet",false).putBoolean("returnPlayerScreenAnchorSet",false).putFloat("returnPlayerScreenX",50f).putFloat("returnPlayerScreenY",50f).putString("picker","playerMinimapAnchor");
    edit.apply();
    if(returnUsePlayerAnchor!=null)returnUsePlayerAnchor.setChecked(true);
    status.setText("Drag the yellow + to the player point on the minimap, then release to save it");
  }
  private void calibrateMinimapBox(){
    saveSettings();
    prefs.edit().putString("picker","minimapBox").apply();
    status.setText("Drag the green minimap box into place for this screen orientation, then release to save");
  }
  private File settingsFile(){File downloads=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);return new File(new File(downloads,"Diablo M Bot"),"DMB-Settings.txt");}
  private boolean canUseSettingsFile(){return Build.VERSION.SDK_INT<23||checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)==android.content.pm.PackageManager.PERMISSION_GRANTED;}
  private void saveSettingsFile(){
    if(Build.VERSION.SDK_INT>=23&&!canUseSettingsFile()){saveFilePending=true;requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.WRITE_EXTERNAL_STORAGE},STORAGE_REQUEST);status.setText("Allow storage access to save DMB-Settings.txt");return;}
    try{File file=settingsFile();File dir=file.getParentFile();if(dir!=null&&!dir.exists()&&!dir.mkdirs())throw new java.io.IOException("Could not create Downloads/Diablo M Bot");Properties out=new Properties();for(Map.Entry<String,?> item:prefs.getAll().entrySet()){String key=item.getKey();if(isTransientSetting(key))continue;Object value=item.getValue();String encoded;if(value instanceof Boolean)encoded="B:"+value;else if(value instanceof Integer)encoded="I:"+value;else if(value instanceof Long)encoded="L:"+value;else if(value instanceof Float)encoded="F:"+value;else if(value instanceof String)encoded="S:"+value;else continue;out.setProperty("setting."+key,encoded);}try(FileOutputStream stream=new FileOutputStream(file)){out.store(stream,"Diablo M Bot settings");}status.setText("Settings saved to Downloads/Diablo M Bot/DMB-Settings.txt");}catch(Exception error){status.setText("Could not save DMB-Settings.txt: "+error.getMessage());}
  }
  private void loadSettingsFileIfPresent(){
    try{File file=settingsFile();if(!file.isFile())return;Properties in=new Properties();try(FileInputStream stream=new FileInputStream(file)){in.load(stream);}SharedPreferences.Editor edit=prefs.edit().clear();for(String property:in.stringPropertyNames()){if(!property.startsWith("setting."))continue;String key=property.substring(8),encoded=in.getProperty(property);if(encoded==null||encoded.length()<2||encoded.charAt(1)!=':')continue;String value=encoded.substring(2);try{switch(encoded.charAt(0)){case 'B':edit.putBoolean(key,Boolean.parseBoolean(value));break;case 'I':edit.putInt(key,Integer.parseInt(value));break;case 'L':edit.putLong(key,Long.parseLong(value));break;case 'F':edit.putFloat(key,Float.parseFloat(value));break;case 'S':edit.putString(key,value);break;}}catch(Exception ignored){}}edit.putBoolean("running",false).putString("picker","").putString("returnFlow","").putBoolean("returnTargetFound",false).putBoolean("returnNavigateFound",false).putInt("currentWaypoint",-1).commit();}catch(Exception ignored){}
  }
  private boolean isTransientSetting(String key){return key.equals("running")||key.equals("picker")||key.equals("pickerUpdated")||key.equals("botState")||key.equals("captureScanAt")||key.equals("playerAt")||key.equals("playerValid")||key.equals("playerX")||key.equals("playerY")||key.equals("monster")||key.equals("monsterAt")||key.equals("returnTargetFound")||key.equals("returnTargetAt")||key.equals("returnTargetX")||key.equals("returnTargetY")||key.equals("returnNavigateFound")||key.equals("returnNavigateAt")||key.equals("returnNavigateX")||key.equals("returnNavigateY")||key.equals("returnFlow")||key.equals("returnPhaseAt")||key.equals("returnNextAt")||key.equals("returnReferenceScanAt")||key.equals("lastAction")||key.equals("lastActionAt")||key.equals("currentWaypoint")||key.equals("waypointTrail")||key.equals("randomTrail")||key.startsWith("macroNavigateTrail_")||key.equals("mapTracking")||key.equals("routeWindowVisible")||key.equals("miniHiddenByUser")||key.equals("mainMinimized")||key.equals("potionAutoEnabledMigrationV10")||key.matches("[ao][0-5]active");}
  @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){super.onRequestPermissionsResult(requestCode,permissions,grantResults);if(requestCode!=STORAGE_REQUEST)return;if(canUseSettingsFile()){if(loadFilePending){loadFilePending=false;loadSettingsFileIfPresent();recreate();return;}if(saveFilePending){saveFilePending=false;saveSettingsFile();}}else{loadFilePending=false;if(saveFilePending){saveFilePending=false;if(status!=null)status.setText("Storage access denied; settings remain saved in the app");}}}
  private void chooseReferenceImage(int request) { Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("image/*"); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION); startActivityForResult(i,request); }
  private void saveSettings() {
    String picked = prefs.getString("pickerUpdated", ""); String sx = "stick".equals(picked) ? prefs.getString("stickX", value(stickX)) : value(stickX), sy = "stick".equals(picked) ? prefs.getString("stickY", value(stickY)) : value(stickY);
    SharedPreferences.Editor e = prefs.edit().putString("stickX", sx).putString("stickY", sy).putString("pickerUpdated", "").putString("radius", value(stickRadius)).putString("minimapStickMoveX", value(minimapStickMoveX)).putString("minimapStickMoveY", value(minimapStickMoveY)).putString("miniX", value(miniX)).putString("miniY", value(miniY)).putString("miniW", value(miniW)).putString("miniH", value(miniH));
    e.putString("healthLeft", value(healthLeft)).putString("healthRight", value(healthRight)).putString("healthTop", value(healthTop)).putString("healthBottom", value(healthBottom));
    e.putString("arrival", value(arrival)).putString("waypointDelay", value(waypointDelay)).putString("waypointTapAmount",value(waypointTapAmount)).putString("waypointStallTimeout",value(waypointStallTimeout)).putString("waypointAttackSkillLimit",value(waypointAttackSkillLimit));
    e.putBoolean("randomMode",randomMode!=null&&randomMode.isChecked()).putString("randomRadius",value(randomRadius)).putString("randomDelay",value(randomDelay)).putString("randomDuration",value(randomDuration)).putString("randomRouteRadius",value(randomRouteRadius));
    boolean returnIsEnabled=returnEnabled!=null&&returnEnabled.isChecked();
    e.putBoolean("returnEnabled",returnIsEnabled).putBoolean("returnUsePlayerAnchor",returnUsePlayerAnchor!=null&&returnUsePlayerAnchor.isChecked()).putString("returnRadius",value(minimapReturnRadius)).putString("minimapReturnRadius",value(minimapReturnRadius)).putBoolean("autoMining",autoMining!=null&&autoMining.isChecked()).putBoolean("learnMap",learnMap!=null&&learnMap.isChecked());
    String[] miningKeys={"gemAreaX","gemAreaY","gemAreaW","gemAreaH","buttonAreaX","buttonAreaY","buttonAreaW","buttonAreaH"}; for(int i=0;i<miningKeys.length;i++)e.putString(miningKeys[i],value(miningArea[i]));
    e.putString("waypoints", map == null ? prefs.getString("waypoints", "") : map.getPoints());
    for (int i = 0; i < 6; i++) saveAction(e, true, i, attackEnabled[i], attackDelay[i]);
    for (int i = 0; i < 6; i++) saveAction(e, false, i, otherEnabled[i], otherDelay[i]);
    e.apply();
  }
  private void saveAction(SharedPreferences.Editor e, boolean attack, int i, CheckBox enabled, EditText interval) {
    String key = (attack ? "a" : "o") + i;
    e.putBoolean(key + "on", enabled.isChecked());
    LinearLayout card = (LinearLayout)enabled.getParent();
    Object[] values = (Object[])card.getTag();
    e.putString(key + "delay", value((EditText)values[1]));
    if (!attack) e.putString(key + "interval", value((EditText)values[2]));
    else e.putString(key + "hold", value((EditText)values[3]));
  }
  private void enableAttackSkillsIfNoneSelected(){if(prefs.getBoolean("attackSkillsUncheckedV32",false))return;SharedPreferences.Editor e=prefs.edit().putBoolean("attackSkillsUncheckedV32",true);for(int i=0;i<6;i++)e.putBoolean("a"+i+"on",false);e.apply();}
  private void migrateOldSkillPositions() {
    SharedPreferences.Editor e = prefs.edit();
    for (int i=0;i<6;i++) { String k="a"+i; int old=i; if(!prefs.contains(k+"x")&&prefs.contains("s"+old+"x"))e.putString(k+"x",prefs.getString("s"+old+"x","50")); if(!prefs.contains(k+"y")&&prefs.contains("s"+old+"y"))e.putString(k+"y",prefs.getString("s"+old+"y","50")); if(!prefs.contains(k+"on")&&prefs.contains("s"+old+"on"))e.putBoolean(k+"on",prefs.getBoolean("s"+old+"on",false)); if(!prefs.contains(k+"interval")&&prefs.contains("s"+old+"t"))e.putString(k+"interval",prefs.getString("s"+old+"t","4")); }
    for (int i=0;i<2;i++) { String k="o"+i; int old=i+6; if(!prefs.contains(k+"x")&&prefs.contains("s"+old+"x"))e.putString(k+"x",prefs.getString("s"+old+"x","50")); if(!prefs.contains(k+"y")&&prefs.contains("s"+old+"y"))e.putString(k+"y",prefs.getString("s"+old+"y","50")); if(!prefs.contains(k+"on")&&prefs.contains("s"+old+"on"))e.putBoolean(k+"on",prefs.getBoolean("s"+old+"on",false)); if(!prefs.contains(k+"interval")&&prefs.contains("s"+old+"t"))e.putString(k+"interval",prefs.getString("s"+old+"t","30")); }
    if(!prefs.getBoolean("potionAutoEnabledMigrationV10",false))e.putBoolean("o0on",true).putBoolean("potionAutoEnabledMigrationV10",true);
    e.apply();
  }
  private String get(String key, String fallback) { return prefs.getString(key, fallback); }
  private String value(EditText e) { return e == null ? "" : e.getText().toString().trim(); }
  private float parseNumber(String text,float fallback){try{return Float.parseFloat(text);}catch(Exception ignored){return fallback;}}
  private EditText field(LinearLayout row, String hint, String value) { EditText f = new EditText(this); f.setHint(hint); f.setText(value); f.setSingleLine(true); f.setInputType(8194); f.setTextColor(Color.WHITE); f.setHintTextColor(Color.GRAY); f.setTextSize(12); f.setPadding(dp(5), dp(5), dp(5), dp(5)); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1); lp.setMargins(dp(2), dp(2), dp(2), dp(2)); row.addView(f, lp); return f; }
  private TextView addText(LinearLayout parent, String text, int size, int color) { TextView v = new TextView(this); v.setText(text); v.setTextSize(size); v.setTextColor(color); v.setPadding(0, dp(7), 0, dp(7)); parent.addView(v); return v; }
  private Button button(String text) { Button b = new Button(this); b.setText(text); b.setTextSize(12); b.setAllCaps(false); return b; }
  private LinearLayout.LayoutParams match() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); }
  private int systemAccentColor(){TypedValue value=new TypedValue();return getTheme().resolveAttribute(android.R.attr.colorAccent,value,true)?value.data:Color.CYAN;}
  private int dp(float x) { return (int)(x * getResources().getDisplayMetrics().density + .5f); }

  private class WaypointView extends View {
    private final Paint p = new Paint(3); private String points = ""; private int mode = 0; private float playerX = -1, playerY = -1; private Bitmap mapImage;
    WaypointView(Context c) { super(c); setBackgroundColor(Color.rgb(20, 30, 37)); setMap(prefs.getString("macroMap", "Sw-Moonlit")); setOnClickListener(v -> addPoint(getXFromLastTap(), getYFromLastTap())); }
    void setMap(String name) {
      String file = "maps/sw-moonlit.jpg";
      if ("Sw-Glade".equals(name)) file = "maps/sw-glade.jpg";
      else if ("Sw-Wicker".equals(name)) file = "maps/sw-wicker.jpg";
      try (java.io.InputStream in = getAssets().open(file)) { mapImage = BitmapFactory.decodeStream(in); }
      catch (Exception ignored) { mapImage = null; }
      invalidate();
    }
    private float lastX, lastY, previewX=-1, previewY=-1;
    private float smoothPlayerX=Float.NaN,smoothPlayerY=Float.NaN,rawPlayerX=Float.NaN,rawPlayerY=Float.NaN,smoothVelocityX=0,smoothVelocityY=0;private long smoothPlayerAt=0,smoothNavigateSampleAt=0;private String smoothPlayerMap="";private boolean playerSmoothing=false;
    private String calibrationKey(String suffix) { return "macroPlayer" + suffix + "_" + prefs.getString("macroMap", "Sw-Moonlit"); }
    private float[] detectedNavigatePosition() {
      float left=miniPercent("miniX",76f)/100f, top=miniPercent("miniY",0f)/100f;
      float width=Math.max(.001f,miniPercent("miniW",15.3f)/100f), height=Math.max(.001f,miniPercent("miniH",21f)/100f);
      float x=(prefs.getFloat("returnNavigateX",-1)/100f-left)/width;
      float y=(prefs.getFloat("returnNavigateY",-1)/100f-top)/height;
      return new float[]{Math.max(0,Math.min(1,x)),Math.max(0,Math.min(1,y))};
    }
    private float miniPercent(String key,float fallback){int rotation=getWindowManager().getDefaultDisplay().getRotation();String oriented=key+"_rot"+rotation;if(prefs.contains(oriented))return prefs.getFloat(oriented,fallback);if(rotation==Surface.ROTATION_90||rotation==Surface.ROTATION_270){if(key.equals("miniX"))return 76.5f;if(key.equals("miniY"))return 0f;if(key.equals("miniW"))return 15.7f;if(key.equals("miniH"))return 23f;}return parseNumber(get(key,String.valueOf(fallback)),fallback);}
    private boolean navigateFresh() {
      long now=System.currentTimeMillis();
      return prefs.getBoolean("returnNavigateFound",false) && now-prefs.getLong("returnReferenceScanAt",0)<1800 && now-prefs.getLong("returnNavigateAt",0)<1800;
    }
    private boolean playerPointVisible() {
      return true;
    }
    private float[] playerMapPosition() {
      float x=prefs.getFloat(calibrationKey("MapX"),.5f),y=prefs.getFloat(calibrationKey("MapY"),.5f);
      if (prefs.getBoolean(calibrationKey("Calibrated"),false) && prefs.getBoolean(calibrationKey("NavValid"),false) && prefs.getLong("returnNavigateAt",0)>0) {
        float[] nav=detectedNavigatePosition();
        float scaleX=prefs.getFloat(calibrationKey("ScaleX"),1f),scaleY=prefs.getFloat(calibrationKey("ScaleY"),1f);
        x-=(nav[0]-prefs.getFloat(calibrationKey("NavX"),.5f))*scaleX;
        y-=(nav[1]-prefs.getFloat(calibrationKey("NavY"),.5f))*scaleY;
      }
      return new float[]{Math.max(0,Math.min(1,x)),Math.max(0,Math.min(1,y))};
    }
    private float[] smoothPlayerMapPosition(float targetX,float targetY,long sampleAt) {
      long now=System.currentTimeMillis();String selected=prefs.getString("macroMap","Sw-Moonlit");
      if(!selected.equals(smoothPlayerMap)||Float.isNaN(smoothPlayerX)||Float.isNaN(smoothPlayerY)){smoothPlayerMap=selected;smoothPlayerX=rawPlayerX=targetX;smoothPlayerY=rawPlayerY=targetY;smoothVelocityX=smoothVelocityY=0;smoothPlayerAt=now;smoothNavigateSampleAt=sampleAt;}
      else{
        float frameDt=Math.max(.008f,Math.min(.10f,(now-smoothPlayerAt)/1000f));
        if(sampleAt>smoothNavigateSampleAt&&sampleAt>0){
          if(smoothNavigateSampleAt>0){
            float sampleDt=Math.max(.05f,Math.min(1f,(sampleAt-smoothNavigateSampleAt)/1000f));
            float derivativeAlpha=1f/(1f+1f/(6.28318f*1.5f*sampleDt));
            float velocityX=(targetX-rawPlayerX)/sampleDt,velocityY=(targetY-rawPlayerY)/sampleDt;
            smoothVelocityX+=derivativeAlpha*(velocityX-smoothVelocityX);smoothVelocityY+=derivativeAlpha*(velocityY-smoothVelocityY);
          }
          rawPlayerX=targetX;rawPlayerY=targetY;smoothNavigateSampleAt=sampleAt;
        }
        float cutoffX=.55f+2.8f*Math.abs(smoothVelocityX),cutoffY=.55f+2.8f*Math.abs(smoothVelocityY);
        float alphaX=1f/(1f+1f/(6.28318f*cutoffX*frameDt)),alphaY=1f/(1f+1f/(6.28318f*cutoffY*frameDt));
        smoothPlayerX+=alphaX*(targetX-smoothPlayerX);smoothPlayerY+=alphaY*(targetY-smoothPlayerY);smoothPlayerAt=now;
      }
      playerSmoothing=Math.hypot(targetX-smoothPlayerX,targetY-smoothPlayerY)>.0008;postInvalidateDelayed(playerSmoothing?16:32);
      return new float[]{smoothPlayerX,smoothPlayerY};
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
      if (e.getAction() == MotionEvent.ACTION_DOWN) { if((mode==3||mode==4)&&getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true); lastX=e.getX(); lastY=e.getY(); previewX=lastX; previewY=lastY; return true; }
      if (e.getAction() == MotionEvent.ACTION_MOVE) { if(mode==3){if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);previewX=e.getX();previewY=e.getY();invalidate();} return true; }
      if (e.getAction() == MotionEvent.ACTION_UP) {
        lastX=e.getX(); lastY=e.getY();
        if (mode == 3) {
          if (prefs.getBoolean("running",false)) { mode=0; status.setText("Stop the bot before calibrating the map point"); }
          else {
            float[] nav=detectedNavigatePosition();
            boolean navValid=navigateFresh();
            SharedPreferences.Editor edit=prefs.edit().putFloat(calibrationKey("MapX"),Math.max(0,Math.min(1,lastX/Math.max(1,getWidth())))).putFloat(calibrationKey("MapY"),Math.max(0,Math.min(1,lastY/Math.max(1,getHeight())))).putFloat(calibrationKey("NavX"),nav[0]).putFloat(calibrationKey("NavY"),nav[1]).putFloat(calibrationKey("BoxX"),miniPercent("miniX",76f)/100f).putFloat(calibrationKey("BoxY"),miniPercent("miniY",0f)/100f).putFloat(calibrationKey("BoxW"),miniPercent("miniW",15.3f)/100f).putFloat(calibrationKey("BoxH"),miniPercent("miniH",21f)/100f).putBoolean(calibrationKey("NavValid"),navValid).putBoolean(calibrationKey("Calibrated"),true);
            edit.apply(); mode=0; previewX=previewY=-1; status.setText(navValid?"Player point calibrated for this leveling map":"Navigate was not detected; keep the bot running and calibrate again");
          }
          if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
          invalidate(); performClick(); return true;
        }
        if (mode == 4) {
          float[] nav=detectedNavigatePosition();float mapX=Math.max(0,Math.min(1,lastX/Math.max(1,getWidth()))),mapY=Math.max(0,Math.min(1,lastY/Math.max(1,getHeight())));
          boolean ready=navigateFresh()&&prefs.getBoolean(calibrationKey("Calibrated"),false)&&prefs.getBoolean(calibrationKey("NavValid"),false);
          if(prefs.getBoolean("running",false)){status.setText("Stop the bot before calibrating projection scale");}
          else if(!ready){status.setText("Calibrate the player point first and wait for Navigate detection");}
          else{
            float baseX=prefs.getFloat(calibrationKey("MapX"),.5f),baseY=prefs.getFloat(calibrationKey("MapY"),.5f),baseNavX=prefs.getFloat(calibrationKey("NavX"),.5f),baseNavY=prefs.getFloat(calibrationKey("NavY"),.5f);
            float deltaNavX=nav[0]-baseNavX,deltaNavY=nav[1]-baseNavY;SharedPreferences.Editor edit=prefs.edit();boolean updatedX=false,updatedY=false;
            if(Math.abs(deltaNavX)>=.02f&&Math.abs(baseX-mapX)>=.005f){float value=(baseX-mapX)/deltaNavX;if(Math.abs(value)>=.01f&&Math.abs(value)<=10f){edit.putFloat(calibrationKey("ScaleX"),value);updatedX=true;}}
            if(Math.abs(deltaNavY)>=.02f&&Math.abs(baseY-mapY)>=.005f){float value=(baseY-mapY)/deltaNavY;if(Math.abs(value)>=.01f&&Math.abs(value)<=10f){edit.putFloat(calibrationKey("ScaleY"),value);updatedY=true;}}
            if(updatedX||updatedY){edit.apply();status.setText("Projection scale calibrated"+(updatedX&&updatedY?" (X and Y)":updatedX?" (X; move vertically to calibrate Y)":" (Y; move horizontally to calibrate X)"));invalidate();}
            else status.setText("Move farther from the reference point, then tap your known player location on the map");
          }
          mode=0;previewX=previewY=-1;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);invalidate();performClick();return true;
        }
        if (mode == 2) addPoint(lastX/Math.max(1,getWidth()), lastY/Math.max(1,getHeight()));
        performClick(); return true;
      }
      return true;
    }
    @Override public boolean performClick() { super.performClick(); return true; }
    private float getXFromLastTap() { return lastX/getWidth(); } private float getYFromLastTap() { return lastY/getHeight(); }
    private float mapX(float worldX,float width){float origin=prefs.getBoolean("macroOriginReady",false)?prefs.getFloat("macroOriginX",.5f):prefs.getFloat("playerX",.5f);return keepInsideMap((worldX-origin+.5f)*width,width);}
    private float mapY(float worldY,float height){float origin=prefs.getBoolean("macroOriginReady",false)?prefs.getFloat("macroOriginY",.5f):prefs.getFloat("playerY",.5f);return keepInsideMap((worldY-origin+.5f)*height,height);}
    private float keepInsideMap(float coordinate,float extent){float margin=Math.min(dp(11),Math.max(0,extent*.5f));return Math.max(margin,Math.min(Math.max(margin,extent-margin),coordinate));}
    void setMode(int m) { if(prefs.getBoolean("running",false)&&m!=3){mode=0;status.setText("Stop the bot before calibrating or editing the map");return;} mode=m; status.setText(m==3?"Drag the light-cyan player point to its known location":m==4?"Tap the known current player location on the map":"Tap map to add waypoint"); }
    String getPoints() { return points; }
    void setPoints(String v) { points=v == null ? "" : v; invalidate(); }
    private void addPoint(float x, float y) { if(mode==0||prefs.getBoolean("running",false)){mode=0;return;} ensureMacroMapOrigin(); float originX=prefs.getFloat("macroOriginX",prefs.getFloat("playerX",.5f)),originY=prefs.getFloat("macroOriginY",prefs.getFloat("playerY",.5f)); x+=originX-.5f; y+=originY-.5f; String point=String.format(java.util.Locale.US,"%.4f,%.4f",x,y); points=points.isEmpty()?point:points+";"+point; mode=0; invalidate(); saveSettings(); status.setText("Waypoint added"); }
    private void drawRandomTrail(Canvas c,float w,float h){if(!prefs.getBoolean("randomMode",false))return;String raw=prefs.getString("randomTrail","");String[] trail=raw.isEmpty()?new String[0]:raw.split(";");float lx=-1,ly=-1;p.setColor(Color.MAGENTA);p.setStrokeWidth(dp(3));p.setStyle(Paint.Style.STROKE);for(String point:trail){String[] xy=point.split(",");if(xy.length!=2)continue;try{float x=mapX(Float.parseFloat(xy[0]),w),y=mapY(Float.parseFloat(xy[1]),h);if(lx>=0)c.drawLine(lx,ly,x,y,p);lx=x;ly=y;}catch(Exception ignored){}}if(lx>=0){p.setStyle(Paint.Style.FILL);c.drawCircle(lx,ly,dp(5),p);}p.setStyle(Paint.Style.FILL);}
    private void drawWaypointTrail(Canvas c,float w,float h){if(prefs.getBoolean("randomMode",false))return;String raw=prefs.getString("waypointTrail","");if(raw.isEmpty())return;float lx=-1,ly=-1;p.setColor(Color.rgb(60,225,255));p.setStrokeWidth(dp(3));p.setStyle(Paint.Style.STROKE);for(String point:raw.split(";")){String[] xy=point.split(",");if(xy.length!=2)continue;try{float x=mapX(Float.parseFloat(xy[0]),w),y=mapY(Float.parseFloat(xy[1]),h);if(lx>=0)c.drawLine(lx,ly,x,y,p);lx=x;ly=y;}catch(Exception ignored){}}if(lx>=0){p.setStyle(Paint.Style.FILL);c.drawCircle(lx,ly,dp(5),p);}p.setStyle(Paint.Style.FILL);}
    @Override protected void onDraw(Canvas c) {
      super.onDraw(c);
      float w=getWidth(),h=getHeight();
      if (mapImage != null) {
        p.setAlpha(255); p.setColor(Color.WHITE); p.setStyle(Paint.Style.FILL);
        c.drawBitmap(mapImage, null, new android.graphics.RectF(0, 0, w, h), p);
        p.setColor(Color.argb(42, 0, 0, 0)); c.drawRect(0, 0, w, h, p);
      } else { p.setColor(Color.rgb(20, 30, 37)); c.drawRect(0, 0, w, h, p); }
      p.setColor(Color.rgb(44,62,72)); p.setStrokeWidth(1);
      for(int x=1;x<10;x++){c.drawLine(w*x/10f,0,w*x/10f,h,p);c.drawLine(0,h*x/10f,w,h*x/10f,p);}
      drawRandomTrail(c,w,h); drawWaypointTrail(c,w,h);
      float[] targetPlayer=playerMapPosition();float[] player=smoothPlayerMapPosition(targetPlayer[0],targetPlayer[1],prefs.getLong("returnNavigateAt",0));
      float playerCanvasX=mode==3&&previewX>=0?previewX:player[0]*w,playerCanvasY=mode==3&&previewY>=0?previewY:player[1]*h;
      String[] pts=points.isEmpty()?new String[0]:points.split(";");
      boolean running=prefs.getBoolean("running",false);int active=prefs.getInt("currentWaypoint",-1);
      float prevX=-1,prevY=-1;int i=0;
      for(String point:pts){String[]xy=point.split(",");if(xy.length!=2)continue;try{
        float x=mapX(Float.parseFloat(xy[0]),w),y=mapY(Float.parseFloat(xy[1]),h);
        if(prevX>=0){p.setColor(running?Color.rgb(55,235,190):Color.rgb(73,198,166));p.setStrokeWidth(running?dp(3):dp(2));c.drawLine(prevX,prevY,x,y,p);}
        if(running&&i==active){p.setStyle(Paint.Style.STROKE);p.setColor(Color.YELLOW);p.setStrokeWidth(dp(3));c.drawCircle(x,y,dp(15),p);p.setStyle(Paint.Style.FILL);}
        p.setColor(i==0?Color.rgb(105,168,255):Color.rgb(245,168,75));if(running&&i==active)p.setColor(Color.YELLOW);c.drawCircle(x,y,dp(8),p);p.setColor(Color.BLACK);p.setTextSize(dp(10));c.drawText(String.valueOf(i+1),x-dp(3),y+dp(3),p);prevX=x;prevY=y;i++;
      }catch(Exception ignored){}}
      if(playerPointVisible()){
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(Color.WHITE);c.drawCircle(playerCanvasX,playerCanvasY,dp(10),p);
        p.setStyle(Paint.Style.FILL);p.setColor(Color.CYAN);c.drawCircle(playerCanvasX,playerCanvasY,dp(6),p);
        p.setColor(Color.WHITE);p.setTextSize(dp(10));p.setTextAlign(Paint.Align.CENTER);c.drawText("PLAYER",playerCanvasX,playerCanvasY+dp(22),p);p.setTextAlign(Paint.Align.LEFT);
      }
      if(running){p.setColor(Color.WHITE);p.setTextSize(dp(12));String state=prefs.getString("botState","ROUTE ACTIVE");c.drawText(state,getPaddingLeft()+dp(4),dp(18),p);StringBuilder skills=new StringBuilder();for(int n=0;n<6;n++)if(prefs.getBoolean("a"+n+"active",false)){if(skills.length()>0)skills.append("  ");skills.append("SKILL ").append(n+1);}long actionAt=prefs.getLong("lastActionAt",0);String last=prefs.getString("lastAction","");if(!last.isEmpty()&&System.currentTimeMillis()-actionAt<1200){if(skills.length()>0)skills.append("  ");skills.append(last);}if(skills.length()>0){p.setColor(Color.rgb(255,235,100));c.drawText("USING: "+skills.toString(),getPaddingLeft()+dp(4),dp(36),p);}}
    }
  }
}
