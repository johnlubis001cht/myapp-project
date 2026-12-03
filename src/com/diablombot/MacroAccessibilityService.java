package com.diablombot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.res.Configuration;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.Display;
import android.view.Surface;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.accessibility.AccessibilityEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MacroAccessibilityService extends AccessibilityService {
  private static final long MINIMAP_EXPLORE_DURATION_MS=5000L;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private SharedPreferences prefs;
  private final long[] nextAttack = new long[6];
  private final long[] nextOther = new long[6];
  private final boolean[] attackInitialized = new boolean[6];
  private final boolean[] otherInitialized = new boolean[6];
  private int attackSequenceIndex=0, otherSequenceIndex=0;
  private int attackRoundSkillMask=0,completedAttackSkillRounds=0;
  private boolean combatRandomMovePending=false,repeatedMoveRecoveryPending=false;
  private int lastIssuedJoystickHeading=-1,sameJoystickMoveCount=0;
  private boolean wasRunning = false, busy = false;
  private int routeIndex = 0;
  private int skillCountWaypointIndex=-1, attacksAtWaypoint=0;
  private int waypointTapCount=0, waypointTapIndex=-1;
  private boolean waypointMovePending=false, waypointWaiting=false;
  private int routeDirection = 1;
  private long waypointPauseUntil = 0;
  private long nextRandomMoveAt = 0;
  private float randomMapX=.5f, randomMapY=.5f, randomStartX=.5f, randomStartY=.5f;
  private long randomReturnAt=0;
  private boolean randomReturning=false, minimapReturning=false, minimapTargetReached=false;
  private boolean minimapReturnEnemyPause=false;
  private long minimapEnemyClearSince=0,minimapTrackingWaitSince=0;
  private int minimapArrivalConfirmations=0;
  private long lastMinimapArrivalScanAt=0,lastMinimapMoveScanAt=0,minimapMoveStartScanAt=0;
  private boolean minimapMovePending=false;
  private long minimapMoveFeedbackDelay=430;
  private float minimapSteeringRotation=0f,minimapMoveStartTargetDistance=0f,minimapMoveStartTargetX=50f,minimapMoveStartTargetY=50f,minimapRecoveryBaseTargetDistance=Float.NaN;
  private boolean randomMovePending=false;
  private float randomMoveStartX=.5f,randomMoveStartY=.5f,lastRandomDirectionX=0,lastRandomDirectionY=0;
  private float randomMoveStartNavigateX=Float.NaN,randomMoveStartNavigateY=Float.NaN;
  private boolean randomMoveStartNavigateValid=false;
  private long randomMoveIssuedAt=0;
  private int randomStallCount=0, wrongXDirectionCount=0, wrongYDirectionCount=0;
  // Session-local movement feedback learns directions that fail at
  // the same minimap location. The minimap frame itself is not assumed to be
  // the playable boundary.
  private static final int EDGE_GRID_SIZE=12;
  private final byte[][][] blockedMoveCount=new byte[EDGE_GRID_SIZE][EDGE_GRID_SIZE][8];
  // Successful exits by minimap cell, used to avoid repeatedly roaming the same loops.
  private final byte[][][] visitedMoveCount=new byte[EDGE_GRID_SIZE][EDGE_GRID_SIZE][8];
  private final float[] learnedMoveHeadingX=new float[8],learnedMoveHeadingY=new float[8];
  private final boolean[] learnedMoveHeading=new boolean[8];
  private int pendingRandomDirection=-1;
  private String loadedLearningMap="";
  private long learningNextSpotAt=0,lastCombatNudgeAt=0;
  private boolean edgeAvoidingMove=false;
  private long navigateStationarySince=0;
  private float navigateStationaryX=Float.NaN,navigateStationaryY=Float.NaN;
  private int returnMoveIndex=-1;
  private final ArrayList<RandomStep> targetRecoveryMoves=new ArrayList<>();
  private long targetLastSeenThisRunAt=0,returnStatusUnchangedSince=0;
  private String trackedReturnStatus="";
  private boolean lostTargetReturning=false,targetRecoveryExhausted=false,pendingTargetRecoveryStep=false,routeStallRecovery=false;
  private final List<RandomStep> randomMoves=new ArrayList<>();
  private final Random movementRandom = new Random();
  private final int[] randomDirectionBag = new int[8];
  private int randomDirectionBagIndex=8,lastRandomDirectionIndex=-1;
  private long randomExploreUntil=0;
  private boolean randomExploreWaitingAtBoundary=false;
  private int randomExploreDirection=-1,lastRandomExploreDirection=-1,randomExploreDirectionBagIndex=8;
  private final int[] randomExploreDirectionBag=new int[8];
  private float joystickAxisX=1f,joystickAxisY=1f,lastJoystickMoveX=0f,lastJoystickMoveY=0f;
  private long waypointProgressAt = 0;
  private float bestWaypointDistance = Float.MAX_VALUE;
  private int progressWaypoint = -1;
  private Picker picker;
  private String lastPicker = "";
  private View miniWindow, miniTab, mainTab, minimapOutline;
  private WindowManager miniWm;
  private BroadcastReceiver mainTabReceiver;
  private MiniMapView miniMapView;
  private boolean miniMinimized=false;
  private int miniWindowX=-1, miniWindowY=-1;
  private TextView miniState, miniActions, miniTargetStatus;
  private Button miniStartButton;
  private final Runnable tick = new Runnable() { @Override public void run() { step(); } };

  @Override public void onServiceConnected() {
    prefs = getSharedPreferences("macro", MODE_PRIVATE);
    mainTabReceiver = new BroadcastReceiver() { @Override public void onReceive(Context context, Intent intent) { updateMainTab(); } };
    IntentFilter filter = new IntentFilter("com.diablombot.SHOW_MAIN_TAB");
    if (android.os.Build.VERSION.SDK_INT >= 33) registerReceiver(mainTabReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
    else registerReceiver(mainTabReceiver, filter);
    handler.post(tick);
  }
  @Override public void onConfigurationChanged(Configuration newConfig) {
    super.onConfigurationChanged(newConfig);
    // Rotation changes the view bounds only; macroOriginX/Y and waypoints stay persisted.
    refreshMinimapOverlay();
    if(miniMapView!=null) miniMapView.postInvalidate();
    if(miniWindow!=null&&miniWm!=null){
      WindowManager.LayoutParams lp=(WindowManager.LayoutParams)miniWindow.getLayoutParams();
      int sw=getResources().getDisplayMetrics().widthPixels,sh=getResources().getDisplayMetrics().heightPixels;
      lp.x=(int)clamp(lp.x,0,Math.max(0,sw-miniWindow.getWidth()));
      lp.y=(int)clamp(lp.y,0,Math.max(0,sh-miniWindow.getHeight()));
      try{miniWm.updateViewLayout(miniWindow,lp);}catch(Exception ignored){}
    }
  }
  @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
  @Override public void onInterrupt() { stopMacro(); }
  @Override protected boolean onKeyEvent(KeyEvent event) {
    if (event.getKeyCode()==KeyEvent.KEYCODE_VOLUME_DOWN && event.getAction()==KeyEvent.ACTION_DOWN && prefs!=null && prefs.getBoolean("running",false)) {
      stopBotKeepMini(); return true;
    }
    return super.onKeyEvent(event);
  }

  private void step() {
    if (prefs == null) return;
    updateMainTab();
    boolean running = prefs.getBoolean("running", false);
    if (!running) { if(prefs.getBoolean("mapTracking",false))updateMinimapOutline();else removeMinimapOutline(); updatePicker(); if(wasRunning){clearSkillIndicators();prefs.edit().putString("botState","BOT STOPPED").putString("returnFlow","").putLong("returnNextAt",0).putInt("currentWaypoint",-1).apply();} wasRunning=false; if(prefs.getBoolean("miniHiddenByUser",false))removeMiniWindow();else updateMiniWindow(); handler.postDelayed(tick, 350); return; }
    if (!wasRunning) { resetTimers(); routeIndex=0; routeDirection=1; waypointTapCount=0; waypointTapIndex=0; waypointMovePending=false; waypointWaiting=false; waypointPauseUntil=0; nextRandomMoveAt=0; randomStartX=randomMapX=prefs.getBoolean("randomMode",false)?prefs.getFloat("playerX",.5f):(prefs.getBoolean("macroOriginReady",false)?prefs.getFloat("macroOriginX",.5f):prefs.getFloat("playerX",.5f)); randomStartY=randomMapY=prefs.getBoolean("randomMode",false)?prefs.getFloat("playerY",.5f):(prefs.getBoolean("macroOriginReady",false)?prefs.getFloat("macroOriginY",.5f):prefs.getFloat("playerY",.5f)); randomReturnAt=0; randomExploreUntil=0;randomExploreWaitingAtBoundary=false;randomExploreDirection=-1;lastRandomExploreDirection=-1;randomExploreDirectionBagIndex=8;randomReturning=false; minimapReturning=false; minimapTargetReached=false; lostTargetReturning=false; targetRecoveryExhausted=false; pendingTargetRecoveryStep=false; routeStallRecovery=false; trackedReturnStatus=""; returnStatusUnchangedSince=0; targetLastSeenThisRunAt=0; targetRecoveryMoves.clear(); minimapArrivalConfirmations=0; minimapReturnEnemyPause=false; minimapEnemyClearSince=0; minimapTrackingWaitSince=0; lastMinimapArrivalScanAt=0; lastMinimapMoveScanAt=0; minimapMoveStartScanAt=0; minimapMovePending=false; minimapSteeringRotation=prefs.getFloat("minimapSteeringRotation_rot"+displayRotation(),0f); randomMovePending=false; randomStallCount=0; attackRoundSkillMask=0;completedAttackSkillRounds=0;combatRandomMovePending=false;repeatedMoveRecoveryPending=false;lastIssuedJoystickHeading=-1;sameJoystickMoveCount=0; navigateStationarySince=0; navigateStationaryX=navigateStationaryY=Float.NaN; lastRandomDirectionX=lastRandomDirectionY=0; returnMoveIndex=-1; randomMoves.clear(); randomDirectionBagIndex=8; lastRandomDirectionIndex=-1; joystickAxisX=joystickAxisY=1f; waypointProgressAt=0; bestWaypointDistance=Float.MAX_VALUE; progressWaypoint=-1; wasRunning=true; miniMinimized=false; removeMiniTab(); if(prefs.getBoolean("randomMode",false))resetRandomTrailAtPlayer(randomStartX,randomStartY); prefs.edit().putBoolean("miniHiddenByUser",false).putBoolean("minimapTargetReached",false).putInt("currentWaypoint",routeIndex).putString("botState","ROUTE ACTIVE").apply(); }
    updateMiniWindow();
    updateMinimapOutline();
    updatePicker();
    if (busy) return;
    int w=getResources().getDisplayMetrics().widthPixels, h=getResources().getDisplayMetrics().heightPixels;
    GestureDescription.Builder builder=new GestureDescription.Builder();
    boolean hasStroke=false;
    List<Point> route=parsePoints(prefs.getString("waypoints", ""));
    boolean markerFound=prefs.getBoolean("playerValid", false);
    long markerAge=System.currentTimeMillis()-prefs.getLong("playerAt", 0);
    boolean playerValid=markerFound && markerAge<1800;
    long now=System.currentTimeMillis();
    boolean randomMovement=prefs.getBoolean("randomMode",false);
    if(prefs.getBoolean("learnMap",true)){String selectedMap=prefs.getString("macroMap","Sw-Moonlit");if(!selectedMap.equals(loadedLearningMap))loadMapLearning(selectedMap);}
    String returnFlow=prefs.getBoolean("returnEnabled",false)?"":prefs.getString("returnFlow","");
    boolean returnInProgress=!returnFlow.isEmpty();
    if(!returnInProgress){
      boolean combatForOtherActions=prefs.getBoolean("monster",false)&&now-prefs.getLong("captureScanAt",0)<650;
      final int dueOtherAction=nextSequenceAction(false,now,combatForOtherActions);
      if(dueOtherAction>=0){
        String key="o"+dueOtherAction;GestureDescription.Builder actionBuilder=new GestureDescription.Builder();addTap(actionBuilder,key,dueOtherAction,false,w,h);
        String label=dueOtherAction==0?"POTION":dueOtherAction==1?"PASSIVE":"OTHER "+(dueOtherAction-1);
        prefs.edit().putString("lastAction",label).putLong("lastActionAt",now).apply();busy=true;
        boolean accepted=dispatchGesture(actionBuilder.build(),new GestureResultCallback(){
          @Override public void onCompleted(GestureDescription d){otherSequenceIndex=(dueOtherAction+1)%6;nextOther[dueOtherAction]=System.currentTimeMillis()+interval("o"+dueOtherAction,30);busy=false;handler.post(tick);}
          @Override public void onCancelled(GestureDescription d){nextOther[dueOtherAction]=System.currentTimeMillis()+1000;otherInitialized[dueOtherAction]=true;busy=false;handler.postDelayed(tick,250);}
        },handler);
        if(!accepted){nextOther[dueOtherAction]=now+1000;otherInitialized[dueOtherAction]=true;busy=false;handler.postDelayed(tick,250);}
        return;
      }
    }
    String returnAction="";
    if(returnInProgress){
      float rx=pct("returnMapx","50")*w/100f,ry=pct("returnMapy","50")*h/100f;
      if(returnFlow.equals("TAP_MAP")){returnAction="MAP";addScreenTap(builder,rx,ry);hasStroke=true;prefs.edit().putString("botState","OPENING GAME MAP").apply();}
      else if(returnFlow.equals("WAIT_TARGET_SEARCH")&&now>=prefs.getLong("returnPhaseAt",now+60000)){prefs.edit().putString("returnFlow","SEARCH_TARGET").putString("botState","SEARCHING FOR MAP POINT").apply();returnFlow="SEARCH_TARGET";}
      else if(returnFlow.equals("SEARCH_TARGET")&&prefs.getBoolean("returnTargetFound",false)&&now-prefs.getLong("returnTargetAt",0)<2500){float tx=prefs.getFloat("returnTargetX",50)*w/100f,ty=prefs.getFloat("returnTargetY",50)*h/100f;addScreenTap(builder,tx,ty);hasStroke=true;returnAction="TARGET";}
      else if(returnFlow.equals("WAIT_NAV_SEARCH")&&now>=prefs.getLong("returnPhaseAt",now+60000)){prefs.edit().putString("returnFlow","SEARCH_NAVIGATE").putString("botState","SEARCHING FOR NAVIGATE BUTTON").apply();returnFlow="SEARCH_NAVIGATE";}
      else if(returnFlow.equals("SEARCH_NAVIGATE")&&prefs.getBoolean("returnNavigateFound",false)&&now-prefs.getLong("returnNavigateAt",0)<2500){float nx=prefs.getFloat("returnNavigateX",50)*w/100f,ny=prefs.getFloat("returnNavigateY",50)*h/100f;addScreenTap(builder,nx,ny);hasStroke=true;returnAction="NAVIGATE";}
      else if(returnFlow.equals("WAIT_TRAVEL")&&now>=prefs.getLong("returnPhaseAt",Long.MAX_VALUE)){
        long intervalMs=(long)(Math.max(1f,parse(prefs.getString("returnMinutes","30"),30))*60000f);
        SharedPreferences.Editor reset=prefs.edit().putString("returnFlow","").putString("waypointTrail","").putString("randomTrail","").putBoolean("macroOriginReady",false).putLong("returnNextAt",now+intervalMs).putString("botState","RETURN COMPLETE · MOVEMENT RESUMED");
        if(playerValid)reset.putFloat("macroOriginX",prefs.getFloat("playerX",.5f)).putFloat("macroOriginY",prefs.getFloat("playerY",.5f)).putBoolean("macroOriginReady",true);
        reset.apply();returnFlow="";returnInProgress=false;randomMoves.clear();resetRandomTrailAtPlayer();randomReturning=false;returnMoveIndex=-1;randomReturnAt=now+(long)(Math.max(1f,parse(prefs.getString("randomDuration","300"),300))*1000f);nextRandomMoveAt=now;
      }
    }
    long combatScanAt=prefs.getLong("captureScanAt",0);
    boolean combatScanFresh=combatScanAt>0&&now-combatScanAt<350;
    boolean enemy=prefs.getBoolean("monster",false)&&now-combatScanAt<300;
    if(!enemy&&now-prefs.getLong("monsterAt",0)>1200){attackRoundSkillMask=0;completedAttackSkillRounds=0;}
    if(enemy&&prefs.getBoolean("learnMap",true)&&playerValid&&now-prefs.getLong("playerAt",0)<1800)recordMonsterLocation(prefs.getFloat("playerX",.5f),prefs.getFloat("playerY",.5f));
    boolean minimapReturnEnabled=prefs.getBoolean("returnEnabled",false);
    boolean targetFresh=prefs.getBoolean("returnTargetFound",false)&&now-prefs.getLong("returnTargetAt",0)<1800;
    if(targetFresh){targetLastSeenThisRunAt=now;targetRecoveryExhausted=false;}
    // During an active return, keep steering from the last confirmed target coordinate
    // when template matching temporarily loses the marker (for example, while it is
    // obscured or near the minimap edge). CaptureService preserves the last coordinates.
    boolean targetCachedForReturn=minimapReturning&&prefs.getLong("returnTargetAt",0)>0;
    boolean targetAvailable=targetFresh||targetCachedForReturn;
    boolean navigateFresh=prefs.getBoolean("returnNavigateFound",false)&&now-prefs.getLong("returnNavigateAt",0)<1800;
    float miniLeft=miniPct("miniX","76"),miniTop=miniPct("miniY","0"),miniWidth=Math.max(1f,miniPct("miniW","15.3")),miniHeight=Math.max(1f,miniPct("miniH","21"));
    float targetScreenX=prefs.getFloat("returnTargetX",50),targetScreenY=prefs.getFloat("returnTargetY",50);
    boolean playerPositionFresh=playerValid&&now-prefs.getLong("playerAt",0)<1800;
    boolean playerAnchorSet=prefs.getBoolean("returnPlayerAnchorSet",false);
    boolean usePlayerAnchor=(randomMovement&&minimapReturnEnabled)||(prefs.getBoolean("returnUsePlayerAnchor",true)&&playerAnchorSet);
    // The saved X is the player's fixed minimap center. Target displacement is
    // measured from it, so the Navigate image is not needed for return steering.
    float currentMapX=usePlayerAnchor?clamp(prefs.getFloat("returnPlayerAnchorX",.5f),0f,1f):navigateFresh?clamp((prefs.getFloat("returnNavigateX",50)-miniLeft)/miniWidth,0f,1f):playerPositionFresh?clamp(prefs.getFloat("playerX",.5f),0f,1f):clamp((prefs.getFloat("returnNavigateX",50)-miniLeft)/miniWidth,0f,1f);
    float currentMapY=usePlayerAnchor?clamp(prefs.getFloat("returnPlayerAnchorY",.5f),0f,1f):navigateFresh?clamp((prefs.getFloat("returnNavigateY",50)-miniTop)/miniHeight,0f,1f):playerPositionFresh?clamp(prefs.getFloat("playerY",.5f),0f,1f):clamp((prefs.getFloat("returnNavigateY",50)-miniTop)/miniHeight,0f,1f);
    float targetMapX=clamp((targetScreenX-miniLeft)/miniWidth,0,1),targetMapY=clamp((targetScreenY-miniTop)/miniHeight,0,1);
    float miniPixelWidth=miniWidth*w/100f,miniPixelHeight=miniHeight*h/100f;
    // The saved screen X is the game-screen origin; its corresponding minimap
    // player point is fixed at the center of the configured minimap box.
    float playerScreenOriginX=w*.5f;
    float playerScreenOriginY=h*.5f;
    float currentScreenX=miniLeft+currentMapX*miniWidth;
    float currentScreenY=miniTop+currentMapY*miniHeight;
    float miniShortSide=Math.max(1f,Math.min(miniPixelWidth,miniPixelHeight));
    float targetDistance=(float)Math.hypot((targetScreenX-currentScreenX)*w/100f,(targetScreenY-currentScreenY)*h/100f);
    // Match v7.9: return when outside the configured share of minimap size.
    float roamRadiusPercent=clamp(parse(prefs.getString("returnRadius",prefs.getString("minimapReturnRadius","25")),25f),1f,100f);
    float roamRadius=Math.max(1f,miniShortSide*roamRadiusPercent/100f);
    // Leave a small detection-error buffer so joystick strokes never reach the configured edge.
    float radiusLimit=Math.max(1f,roamRadius-Math.max(dp(4),miniShortSide*.05f));
    float arrivalRadius=Math.max(1f,Math.min(roamRadius*.75f,Math.max(dp(8),miniShortSide*.16f)));
    float mineArrivalRadius=Math.max(dp(6),Math.min(roamRadius*.20f,miniShortSide*.06f));
    String miningPhase=prefs.getString("miningPhase","IDLE");
    boolean mineFresh=prefs.getBoolean("mineFound",false)&&now-prefs.getLong("mineAt",0)<1800;
    float mineScreenX=prefs.getFloat("mineX",targetScreenX),mineScreenY=prefs.getFloat("mineY",targetScreenY);
    float mineMapX=clamp((mineScreenX-miniLeft)/miniWidth,0f,1f),mineMapY=clamp((mineScreenY-miniTop)/miniHeight,0f,1f);
    float mineFromTarget=(float)Math.hypot((mineScreenX-targetScreenX)*w/100f,(mineScreenY-targetScreenY)*h/100f);
    float mineDistance=(float)Math.hypot((mineMapX-currentMapX)*miniPixelWidth,(mineMapY-currentMapY)*miniPixelHeight);
    boolean miningAllowed=prefs.getBoolean("autoMining",false)&&minimapReturnEnabled&&randomMovement;
    boolean ignoredMine=prefs.getLong("miningIgnoreUntil",0)>now&&Math.hypot((mineScreenX-prefs.getFloat("miningIgnoredMineX",-100f))/miniWidth,(mineScreenY-prefs.getFloat("miningIgnoredMineY",-100f))/miniHeight)<.08f;
    if(!miningAllowed){miningPhase="IDLE";prefs.edit().putString("miningPhase","IDLE").apply();}
    // A mine within the configured target radius may interrupt a return route
    // only while the player is still inside that radius. Outside it, returning
    // to the target keeps priority.
    boolean mineInsideRoute=mineFresh&&mineFromTarget<=roamRadius;
    boolean mineCanInterruptReturn=mineInsideRoute&&targetDistance<=roamRadius;
    if(miningAllowed&&miningPhase.equals("IDLE")&&mineCanInterruptReturn&&!enemy&&!ignoredMine){
      if(minimapReturning){minimapReturning=false;minimapArrivalConfirmations=0;minimapRecoveryBaseTargetDistance=Float.NaN;randomMovePending=false;minimapMovePending=false;}
      miningPhase="SEEK";
      prefs.edit().putBoolean("minimapTargetReached",false).putString("miningPhase","SEEK").putString("botState","MINE FOUND · MOVING TO ORE").apply();
    }
    boolean mineInteraction= miningPhase.equals("DIG")||miningPhase.equals("DIG_TAPPED")||miningPhase.equals("WAIT_GEM");
    long miningPhaseAt=prefs.getLong("miningPhaseAt",now);
    if(mineInteraction&&now-miningPhaseAt>=5000){
      miningPhase="IDLE";
      prefs.edit().putLong("miningIgnoreUntil",now+20000).putLong("miningCompletedAt",now).putString("miningPhase","IDLE").putString("botState","MINE COMPLETE · RESUMING BOT").apply();
    }
    if(miningPhase.equals("SEEK")&&mineInsideRoute&&targetDistance<=roamRadius&&minimapReturning){minimapReturning=false;minimapArrivalConfirmations=0;minimapRecoveryBaseTargetDistance=Float.NaN;randomMovePending=false;minimapMovePending=false;}
    boolean miningSeeking=miningAllowed&&miningPhase.equals("SEEK")&&!enemy&&mineFresh&&mineInsideRoute;
    boolean minimapReturnConfigured=randomMovement&&minimapReturnEnabled;
    boolean returnScanFresh=now-prefs.getLong("returnReferenceScanAt",0)<1800;
    // The Navigate template can be unreliable in a live map. The normal minimap
    // player-marker detector provides the same current position for steering.
    boolean returnPositionFresh=usePlayerAnchor||navigateFresh||playerPositionFresh;
    boolean minimapTrackingReady=targetAvailable&&returnPositionFresh&&returnScanFresh;
    if(miningPhase.equals("SEEK")&&minimapTrackingReady&&mineFresh&&mineDistance<=mineArrivalRadius){miningPhase="DIG";prefs.edit().putFloat("miningIgnoredMineX",mineScreenX).putFloat("miningIgnoredMineY",mineScreenY).putLong("miningIgnoreUntil",now+20000).putString("miningPhase","DIG").putLong("miningPhaseAt",now).putString("botState","MINE REACHED · WAITING FOR PICKAXE").apply();}
    boolean miningAtOre=miningAllowed&&(miningPhase.equals("DIG")||miningPhase.equals("DIG_TAPPED")||miningPhase.equals("WAIT_GEM"));
    boolean miningAction=miningAtOre&&!returnInProgress&&!minimapReturning&&!enemy;
        if(miningAction&&miningPhase.equals("DIG")){
      if(prefs.getBoolean("pickaxeFound",false)&&now-prefs.getLong("pickaxeAt",0)<700){addScreenTap(builder,prefs.getFloat("pickaxeX",50)*w/100f,prefs.getFloat("pickaxeY",50)*h/100f);hasStroke=true;returnAction="MINE_DIG";prefs.edit().putString("miningPhase","DIG_TAPPED").putString("botState","MINE REACHED · USING PICKAXE").apply();}
      else prefs.edit().putString("botState","MINE REACHED · WAITING FOR PICKAXE").apply();
    }else if(miningAction&&miningPhase.equals("WAIT_GEM")){
      if(prefs.getBoolean("gemFound",false)&&now-prefs.getLong("gemAt",0)<700&&prefs.getBoolean("handFound",false)&&now-prefs.getLong("handAt",0)<700&&now>=prefs.getLong("miningNextHandAt",0)){
        addScreenTap(builder,prefs.getFloat("handX",50)*w/100f,prefs.getFloat("handY",50)*h/100f);hasStroke=true;returnAction="MINE_HAND";prefs.edit().putLong("miningNextHandAt",now+900).putString("botState","MINE REACHED · COLLECTING GEM").apply();
      }else if(prefs.getBoolean("gemFound",false))prefs.edit().putString("botState","GEM FOUND · WAITING FOR HAND BUTTON").apply();
      else prefs.edit().putString("botState","MINE REACHED · CHECKING FOR GEM").apply();
    }

    boolean navigateStalledFor3s=false;
    // Use the detected navigate marker as the movement signal. Ignore small
    // template-matching jitter; only a sustained position within 1.2% of the
    // minimap counts as standing still.
    if(minimapReturnConfigured&&!minimapReturning&&navigateFresh&&now-prefs.getLong("returnNavigateAt",0)<900){
      float navX=clamp((prefs.getFloat("returnNavigateX",50)-miniLeft)/miniWidth,0f,1f);
      float navY=clamp((prefs.getFloat("returnNavigateY",50)-miniTop)/miniHeight,0f,1f);
      if(navigateStationarySince==0||Float.isNaN(navigateStationaryX)||Float.isNaN(navigateStationaryY)){
        navigateStationarySince=now;navigateStationaryX=navX;navigateStationaryY=navY;
      }else if(Math.hypot((navX-navigateStationaryX)*miniPixelWidth,(navY-navigateStationaryY)*miniPixelHeight)>miniShortSide*.012f){
        navigateStationarySince=now;navigateStationaryX=navX;navigateStationaryY=navY;
      }else navigateStalledFor3s=now-navigateStationarySince>=3000;
      if(navigateStalledFor3s&&!randomMovePending)nextRandomMoveAt=Math.min(nextRandomMoveAt,now);
    }else{navigateStationarySince=0;navigateStationaryX=navigateStationaryY=Float.NaN;}
    if(minimapReturnConfigured&&!minimapTrackingReady&&!targetCachedForReturn){if(minimapTrackingWaitSince==0)minimapTrackingWaitSince=now;}else minimapTrackingWaitSince=0;
    float randomStartDistance=(float)Math.hypot((currentMapX-randomStartX)*miniPixelWidth,(currentMapY-randomStartY)*miniPixelHeight);
    float randomStartRadius=Math.max(1f,miniShortSide*clamp(parse(prefs.getString("randomRouteRadius","25"),25f),1f,100f)/100f);
    if(randomMovement&&!minimapReturnEnabled&&!randomReturning&&playerPositionFresh&&randomStartDistance>randomStartRadius){
      randomReturning=true;returnMoveIndex=randomMoves.size()-1;randomStallCount=0;nextRandomMoveAt=now;
      prefs.edit().putString("botState","RANDOM RADIUS EXCEEDED · RETURNING TO START").apply();
    }
    if(minimapReturnConfigured){
      boolean timedExplore=randomMovement&&targetAvailable;
      if(timedExplore&&!minimapReturning&&randomExploreUntil==0){
        if(targetDistance<=arrivalRadius){
          randomExploreDirection=nextRandomExploreDirection();randomExploreUntil=now+MINIMAP_EXPLORE_DURATION_MS;randomExploreWaitingAtBoundary=false;
          prefs.edit().putString("botState","AT TARGET · EXPLORING "+randomDirectionName(randomExploreDirection)).apply();
        }else{
          minimapReturning=true;minimapTargetReached=false;minimapArrivalConfirmations=0;randomExploreWaitingAtBoundary=false;
          prefs.edit().putBoolean("minimapTargetReached",false).putString("botState","RETURNING TO TARGET BEFORE EXPLORING").apply();
        }
      }
      if(timedExplore&&!minimapReturning&&randomExploreUntil>0&&now>=randomExploreUntil){
        minimapReturning=true;randomExploreWaitingAtBoundary=false;minimapTargetReached=false;minimapArrivalConfirmations=0;randomStallCount=0;minimapRecoveryBaseTargetDistance=Float.NaN;
        prefs.edit().putBoolean("minimapTargetReached",false).putString("botState","5 SECOND EXPLORE COMPLETE · RETURNING TO TARGET").apply();
      }
      if(minimapTrackingReady&&minimapReturning&&targetDistance<=arrivalRadius)minimapTargetReached=true;
      if(minimapTrackingReady&&!minimapReturning&&targetDistance>=radiusLimit){
        if(timedExplore&&randomExploreUntil>now){
          // Keep moving within the selected directional sector until its timer expires.
          randomExploreWaitingAtBoundary=false;
          prefs.edit().putString("botState","RADIUS EDGE · SURVEYING "+randomDirectionName(randomExploreDirection)).apply();
        }else{minimapReturning=true;randomExploreWaitingAtBoundary=false;minimapTargetReached=false;minimapArrivalConfirmations=0;randomStallCount=0;minimapRecoveryBaseTargetDistance=Float.NaN;prefs.edit().putBoolean("minimapTargetReached",false).apply();}
      }
      if(minimapReturning&&enemy){minimapReturnEnemyPause=true;minimapEnemyClearSince=0;}
      else if(minimapReturning&&minimapReturnEnemyPause){
        // Once the latched enemy flag is clear, allow return to resume even if
        // capture scans are slow. Requiring a sub-350ms scan here can keep the
        // bot paused forever when minimap matching takes longer than that.
        if(minimapEnemyClearSince==0)minimapEnemyClearSince=now;
        if(now-minimapEnemyClearSince>=1000){minimapReturnEnemyPause=false;minimapEnemyClearSince=0;nextRandomMoveAt=Math.min(nextRandomMoveAt,now);}
      }
      else{minimapReturnEnemyPause=false;minimapEnemyClearSince=0;}
    }else{minimapReturning=false;minimapTargetReached=false;minimapArrivalConfirmations=0;minimapRecoveryBaseTargetDistance=Float.NaN;minimapReturnEnemyPause=false;minimapEnemyClearSince=0;}
    String routeWindowStatus=prefs.getString("botState","");
    boolean statusStillReturning=routeWindowStatus.equals("RETURNING TOWARD MINIMAP TARGET");
    if(routeStallRecovery&&(!minimapReturnConfigured||!minimapReturning||!statusStillReturning)){
      // The Route window status is the recovery boundary. Stop replay as soon as
      // the normal minimap return state changes, then let its current state resume.
      routeStallRecovery=false;lostTargetReturning=false;returnMoveIndex=-1;
      randomMovePending=false;minimapMovePending=false;pendingTargetRecoveryStep=false;
      trackedReturnStatus="";returnStatusUnchangedSince=0;targetRecoveryMoves.clear();
    }
    if(!routeStallRecovery&&minimapReturnConfigured&&minimapReturning&&statusStillReturning){
      if(!routeWindowStatus.equals(trackedReturnStatus)){trackedReturnStatus=routeWindowStatus;returnStatusUnchangedSince=now;}
      boolean unchangedTooLong=returnStatusUnchangedSince>0&&now-returnStatusUnchangedSince>=3000;
      if(unchangedTooLong&&!randomMovePending&&!targetRecoveryMoves.isEmpty()){
        if(pendingTargetRecoveryStep)discardPendingTargetRecoveryMove();
        routeStallRecovery=true;lostTargetReturning=true;targetRecoveryExhausted=false;
        returnMoveIndex=targetRecoveryMoves.size()-1;randomStallCount=0;
        minimapMovePending=false;pendingTargetRecoveryStep=false;nextRandomMoveAt=now;
        repeatedMoveRecoveryPending=false;sameJoystickMoveCount=0;
        prefs.edit().putBoolean("minimapTargetReached",false).apply();
      }
    }else if(!routeStallRecovery){trackedReturnStatus="";returnStatusUnchangedSince=0;}
    if(lostTargetReturning&&!routeStallRecovery&&targetFresh){
      lostTargetReturning=false;returnMoveIndex=-1;randomMovePending=false;minimapMovePending=false;pendingTargetRecoveryStep=false;targetRecoveryMoves.clear();
      minimapReturning=targetDistance>roamRadius;minimapArrivalConfirmations=0;randomStallCount=0;
      prefs.edit().putBoolean("minimapTargetReached",false).putString("botState",minimapReturning?"TARGET DETECTED · RESUMING RETURN":"TARGET DETECTED · RESUMING RANDOM MOVE").apply();
    }
    boolean targetLostAfterLastSeen=!routeStallRecovery&&minimapReturnConfigured&&!targetFresh&&targetLastSeenThisRunAt>0&&now-targetLastSeenThisRunAt>=2800;
    if(targetLostAfterLastSeen&&!lostTargetReturning&&!targetRecoveryExhausted){
      if(!targetRecoveryMoves.isEmpty()){
        lostTargetReturning=true;randomReturning=false;minimapReturning=false;minimapTargetReached=false;minimapArrivalConfirmations=0;
        randomMovePending=false;minimapMovePending=false;pendingTargetRecoveryStep=false;returnMoveIndex=targetRecoveryMoves.size()-1;nextRandomMoveAt=now;
        prefs.edit().putBoolean("minimapTargetReached",false).putString("botState","TARGET LOST · RETRACING RECORDED ROUTE").apply();
      }else{
        targetRecoveryExhausted=true;prefs.edit().putString("botState","TARGET LOST · NO RECORDED ROUTE TO RETRACE").apply();
      }
    }
    if(!returnInProgress&&!randomMovement&&!route.isEmpty()&&waypointWaiting){
      if(now>=waypointPauseUntil){
        waypointWaiting=false;
        if(advanceWaypoint(route,prefs.getBoolean("loop",true),false,now)){
          waypointTapCount=0;waypointTapIndex=routeIndex;
        }else{handler.postDelayed(tick,180);return;}
      }else{
        long secondsLeft=Math.max(1,(waypointPauseUntil-now+999)/1000);
        prefs.edit().putInt("currentWaypoint",routeIndex).putString("botState","WAIT AT WAYPOINT "+(routeIndex+1)+" · "+secondsLeft+"s").apply();
      }
    }
    boolean newReturnFeedbackScan=prefs.getLong("returnReferenceScanAt",0)>minimapMoveStartScanAt;
    // A slow/missed capture must not leave the return controller permanently
    // pending. Let one short, radius-guarded retry use the latest fresh scan.
    boolean returnFeedbackTimedOut=minimapReturning&&minimapMovePending&&randomMovePending
        &&now-randomMoveIssuedAt>=minimapMoveFeedbackDelay+1300;
    if(randomMovement&&randomMovePending&&now-randomMoveIssuedAt>=(minimapMovePending?minimapMoveFeedbackDelay:900)&&(!minimapReturning||!minimapMovePending||newReturnFeedbackScan||returnFeedbackTimedOut)){
      boolean navigateMoveFeedback=!minimapReturning&&minimapReturnConfigured&&randomMoveStartNavigateValid&&navigateFresh;
      boolean hasMovePosition=minimapReturning?minimapTrackingReady:(randomMoveStartNavigateValid?navigateMoveFeedback:(playerValid&&now-prefs.getLong("playerAt",0)<1500));
      boolean observedPositionFresh=minimapReturning?returnPositionFresh:(navigateMoveFeedback||playerPositionFresh);
      if(hasMovePosition){
        float movedX=(minimapReturning?currentMapX:prefs.getFloat("playerX",.5f))-randomMoveStartX;
        float movedY=(minimapReturning?currentMapY:prefs.getFloat("playerY",.5f))-randomMoveStartY;
        // On a player-centered minimap, the target marker shifts opposite to
        // player movement. Use it for return feedback; the color detector can
        // lock onto map art and report unrelated movement.
        if(minimapReturning){
          movedX=-(targetScreenX-minimapMoveStartTargetX)/Math.max(1f,miniWidth);
          movedY=-(targetScreenY-minimapMoveStartTargetY)/Math.max(1f,miniHeight);
        }else if(navigateMoveFeedback){
          float navigateX=clamp((prefs.getFloat("returnNavigateX",50)-miniLeft)/miniWidth,0f,1f);
          float navigateY=clamp((prefs.getFloat("returnNavigateY",50)-miniTop)/miniHeight,0f,1f);
          movedX=-(navigateX-randomMoveStartNavigateX);
          movedY=-(navigateY-randomMoveStartNavigateY);
        }
        float moved=(float)Math.hypot(movedX,movedY);
        if(!minimapReturning)learnEdgeFromMove(movedX,movedY,moved>=.006f);
        if(moved<.006f){
          discardPendingTargetRecoveryMove();
          randomStallCount=Math.min(7,randomStallCount+1);
          if(minimapReturning&&Float.isNaN(minimapRecoveryBaseTargetDistance))minimapRecoveryBaseTargetDistance=minimapMoveStartTargetDistance;
          if(minimapMovePending){if(!minimapReturning){minimapSteeringRotation+=.72f;while(minimapSteeringRotation>(float)Math.PI)minimapSteeringRotation-=2f*(float)Math.PI;}minimapMovePending=false;}
        }else{
          pendingTargetRecoveryStep=false;
          if(minimapMovePending&&minimapReturning){
            float progressTolerance=Math.max(3f,miniShortSide*.025f);
            if(targetDistance>=minimapMoveStartTargetDistance-progressTolerance){
              randomStallCount=Math.min(7,randomStallCount+1);
              if(Float.isNaN(minimapRecoveryBaseTargetDistance))minimapRecoveryBaseTargetDistance=minimapMoveStartTargetDistance;
            }else{randomStallCount=0;minimapRecoveryBaseTargetDistance=Float.NaN;}
          }else{randomStallCount=0;if(minimapReturning)minimapRecoveryBaseTargetDistance=Float.NaN;}
          if(minimapMovePending){
            if(observedPositionFresh){
              // Learn the game-space heading produced by this joystick stroke. The minimap
              // axes and joystick axes are rotated relative to each other in Diablo Immortal.
              float observedX=movedX*miniPixelWidth,observedY=movedY*miniPixelHeight;
              float commandedX=lastJoystickMoveX*joystickAxisX,commandedY=lastJoystickMoveY*joystickAxisY;
              if(Math.hypot(observedX,observedY)>4f&&Math.hypot(commandedX,commandedY)>4f){
                float estimatedRotation=(float)Math.atan2(commandedY,commandedX)-(float)Math.atan2(observedY,observedX);
                while(estimatedRotation>(float)Math.PI)estimatedRotation-=2f*(float)Math.PI;
                while(estimatedRotation<-(float)Math.PI)estimatedRotation+=2f*(float)Math.PI;
                float correction=estimatedRotation-minimapSteeringRotation;
                while(correction>(float)Math.PI)correction-=2f*(float)Math.PI;
                while(correction<-(float)Math.PI)correction+=2f*(float)Math.PI;
                // Marker coordinates can jitter by a few pixels on animated maps.
                // Learn heading gradually so one noisy step cannot swing the return path.
                minimapSteeringRotation+=correction*.85f;
                while(minimapSteeringRotation>(float)Math.PI)minimapSteeringRotation-=2f*(float)Math.PI;
                while(minimapSteeringRotation<-(float)Math.PI)minimapSteeringRotation+=2f*(float)Math.PI;
                prefs.edit().putFloat("minimapSteeringRotation_rot"+displayRotation(),minimapSteeringRotation).apply();
              }
            }
            minimapMovePending=false;
          }else{
            if(Math.abs(lastJoystickMoveX)>.30f&&Math.abs(movedX)>.003f){if(lastJoystickMoveX*movedX*joystickAxisX<0)wrongXDirectionCount++;else wrongXDirectionCount=0;if(wrongXDirectionCount>=2){joystickAxisX=-joystickAxisX;wrongXDirectionCount=0;}}
            if(Math.abs(lastJoystickMoveY)>.30f&&Math.abs(movedY)>.003f){if(lastJoystickMoveY*movedY*joystickAxisY<0)wrongYDirectionCount++;else wrongYDirectionCount=0;if(wrongYDirectionCount>=2){joystickAxisY=-joystickAxisY;wrongYDirectionCount=0;}}
          }
        }
      }
      if(!hasMovePosition){
        discardPendingTargetRecoveryMove();
        if(!minimapReturning){
          // Do not retry the same explore heading forever when player/Navigate
          // tracking is unavailable. Count an unconfirmed stroke as a stall so
          // the normal recovery path selects a different safe direction.
          randomStallCount=Math.min(7,randomStallCount+1);
          prefs.edit().putString("botState",randomStallCount>=2
              ?"MOVEMENT NOT CONFIRMED · TRYING ANOTHER DIRECTION"
              :"WAITING FOR MOVEMENT FEEDBACK · RETRYING").apply();
        }
      }
      if(returnFeedbackTimedOut&&!newReturnFeedbackScan){
        // Clear the scan gate once, then pause before retrying. If tracking is
        // stale, minimapTrackingReady still blocks the actual joystick command.
        lastMinimapMoveScanAt=0;
        nextRandomMoveAt=now+350;
        prefs.edit().putString("botState","MINIMAP SCAN DELAYED · RETRYING SAFE RETURN").apply();
      }
      randomMovePending=false;
      randomMoveStartNavigateValid=false;
      if(randomStallCount>=2&&!routeStallRecovery){if(randomReturning){randomReturning=false;randomMoves.clear();resetRandomTrailAtPlayer();randomReturnAt=now+(long)(Math.max(1f,parse(prefs.getString("randomDuration","300"),300))*1000f);returnMoveIndex=-1;randomStallCount=0;}else{randomStallCount=Math.min(randomStallCount,6);randomDirectionBagIndex=8;}prefs.edit().putString("botState","RANDOM MOVE · RECOVERING FROM BLOCK · TRY "+randomStallCount).apply();}
    }
    if(randomMovement && !returnInProgress){
      long roamDuration=(long)(Math.max(1f,parse(prefs.getString("randomDuration","300"),300))*1000f);
      long pause=(long)(Math.max(0f,parse(prefs.getString("randomDelay","2"),2))*1000f);
      if(randomMovement&&minimapReturnConfigured&&!minimapReturning&&randomExploreDirection>=0)pause=0;
      if(randomReturnAt==0)randomReturnAt=now+roamDuration;
      if(minimapReturnEnabled){randomReturning=false;randomReturnAt=now+roamDuration;}else if(!randomReturning&&now>=randomReturnAt){randomReturning=true;returnMoveIndex=randomMoves.size()-1;nextRandomMoveAt=Math.max(nextRandomMoveAt,now);}
      float sx=pct("stickX","28")*w/100f,sy=pct("stickY","84")*h/100f;
      if(lostTargetReturning){
        if(targetFresh&&!routeStallRecovery){ /* target reacquisition is handled before movement selection */ }
        else if(returnMoveIndex<0){
          lostTargetReturning=false;targetRecoveryExhausted=!routeStallRecovery;targetRecoveryMoves.clear();
          if(routeStallRecovery){routeStallRecovery=false;trackedReturnStatus="";returnStatusUnchangedSince=0;prefs.edit().putString("botState","ROUTE RECOVERY COMPLETE · RESUMING MINIMAP RETURN").apply();}
          else prefs.edit().putString("botState","ROUTE RETRACED · TARGET STILL MISSING · MOVEMENT PAUSED").apply();
        }else if(now>=nextRandomMoveAt){
          RandomStep step=targetRecoveryMoves.get(returnMoveIndex--);
          float replayX=-step.dx,replayY=-step.dy,replayRadius=step.joystickRadius;
          if(routeStallRecovery){
            float requestedMiniStep=replayRadius*miniShortSide/Math.max(1f,Math.min(w,h));
            float targetDx=(targetMapX-currentMapX)*miniPixelWidth,targetDy=(targetMapY-currentMapY)*miniPixelHeight;
            float safeMiniStep=maxMoveInsideReturnRadius(targetDx,targetDy,replayX,replayY,radiusLimit);
            if(safeMiniStep<=0f){nextRandomMoveAt=now;handler.postDelayed(tick,80);return;}
            replayRadius*=Math.min(1f,safeMiniStep*.60f/Math.max(1f,requestedMiniStep));
          }
          addJoystickMove(builder,sx,sy,replayX,replayY,replayRadius,step.duration,w,h);
          hasStroke=true;randomMovePending=true;minimapMovePending=false;randomMoveIssuedAt=now;
          randomMoveStartX=minimapReturning?currentMapX:prefs.getFloat("playerX",.5f);randomMoveStartY=minimapReturning?currentMapY:prefs.getFloat("playerY",.5f);
          nextRandomMoveAt=now+step.duration+300;
          if(!routeStallRecovery)prefs.edit().putString("botState","TARGET LOST · RETRACING ROUTE · "+(returnMoveIndex+1)+" MOVES LEFT").apply();
        }else if(!routeStallRecovery)prefs.edit().putString("botState","TARGET LOST · WAITING BEFORE ROUTE STEP").apply();
      }
      else if(miningAtOre&&!returnInProgress&&!minimapReturning){ /* hold position until the ore interaction is finished */ }
      else if(((combatRandomMovePending&&!minimapReturning)||(repeatedMoveRecoveryPending&&!enemy&&!minimapReturnEnemyPause))&&randomMovement&&minimapReturnConfigured){
        boolean repeatedHeadingRecovery=repeatedMoveRecoveryPending;
        if(!targetAvailable||!returnPositionFresh||!minimapTrackingReady){nextRandomMoveAt=Math.max(nextRandomMoveAt,now+250);prefs.edit().putString("botState","WAITING FOR MINIMAP TARGET · COMBAT MOVE PAUSED").apply();}
        else if(targetDistance>=radiusLimit){minimapReturning=true;minimapArrivalConfirmations=0;minimapRecoveryBaseTargetDistance=Float.NaN;repeatedMoveRecoveryPending=false;prefs.edit().putBoolean("minimapTargetReached",false).putString("botState",repeatedHeadingRecovery?"REPEATED DIRECTION · RETURNING TO TARGET":"COMBAT MOVE AT RADIUS · RETURNING TO TARGET").apply();}
        else if(now>=nextRandomMoveAt){
          float playerX=prefs.getFloat("playerX",.5f),playerY=prefs.getFloat("playerY",.5f);
          float desiredRadius=Math.min(pct("randomRadius","8")*Math.min(w,h)/100f,roamRadius*(repeatedHeadingRecovery?.10f:.20f)*Math.min(w,h)/Math.max(1f,miniShortSide));
          desiredRadius=Math.max(dp(8),desiredRadius);
          float desiredMiniStep=desiredRadius*miniShortSide/Math.max(1f,Math.min(w,h));
          float radialX=(targetScreenX-currentScreenX)*w/100f,radialY=(targetScreenY-currentScreenY)*h/100f;
          float[] safeMove=chooseRadiusSafeRandomMove((targetMapX-currentMapX)*miniPixelWidth,(targetMapY-currentMapY)*miniPixelHeight,radiusLimit,desiredMiniStep,playerX,playerY);
          if(safeMove==null){nextRandomMoveAt=now+350;prefs.edit().putString("botState","WAITING FOR SAFE IN-RADIUS COMBAT MOVE").apply();}
          else{
            float moveX=safeMove[0],moveY=safeMove[1],scale=safeMove[2];int directionIndex=(int)safeMove[3];
            float joystickRadius=desiredRadius*scale;long duration=Math.max(160,Math.round(520*scale));
            boolean afterSkillRounds=combatRandomMovePending&&!repeatedHeadingRecovery;
            combatRandomMovePending=false;repeatedMoveRecoveryPending=false;
            minimapMoveStartTargetX=targetScreenX;minimapMoveStartTargetY=targetScreenY;minimapMoveStartTargetDistance=targetDistance;
            addJoystickMove(builder,sx,sy,moveX,moveY,joystickRadius,duration,w,h);hasStroke=true;randomMovePending=true;minimapMovePending=false;randomMoveIssuedAt=now;randomMoveStartX=playerX;randomMoveStartY=playerY;pendingRandomDirection=headingIndex(moveX*joystickAxisX,moveY*joystickAxisY);nextRandomMoveAt=now+duration+350;lastCombatNudgeAt=now;
            if(repeatedHeadingRecovery){minimapReturning=true;minimapArrivalConfirmations=0;minimapRecoveryBaseTargetDistance=Float.NaN;prefs.edit().putBoolean("minimapTargetReached",false).putString("botState","REPEATED DIRECTION · SAFE SIDESTEP · RETURNING TO TARGET").apply();}
            else prefs.edit().putString("botState",(afterSkillRounds?"COMBAT · RANDOM MOVE AFTER 3 SKILL ROUNDS · ":"COMBAT · RANDOM MOVE AFTER 3 REPEATED MOVES · ")+randomDirectionName(directionIndex)).apply();
          }
        }
      }
      else if(minimapReturnConfigured&&minimapReturning&&minimapReturnEnemyPause){
        nextRandomMoveAt=Math.max(nextRandomMoveAt,now+250);
        String pauseState=enemy?"ATTACKING MONSTER · RETURN PAUSED":!combatScanFresh?"WAITING FOR FRESH COMBAT SCAN · RETURN PAUSED":"MONSTER CLEAR · WAITING 1 SECOND BEFORE RETURN";
        prefs.edit().putString("botState",pauseState).apply();
      } else if(minimapReturnConfigured&&minimapReturning&&!minimapTrackingReady){
        nextRandomMoveAt=Math.max(nextRandomMoveAt,now+250);
        String waitReason=!targetAvailable?"WAITING FOR MINIMAP TARGET":!returnPositionFresh?"WAITING FOR PLAYER POSITION":"WAITING FOR MINIMAP SCAN";
        prefs.edit().putString("botState",waitReason+" · RANDOM MOVE PAUSED").apply();
      } else if(minimapReturnConfigured&&!minimapReturning&&(randomStallCount>=2||repeatedMoveRecoveryPending)&&(!targetAvailable||!minimapTrackingReady)){
        nextRandomMoveAt=Math.max(nextRandomMoveAt,now+250);
        prefs.edit().putString("botState",!targetAvailable?"WAITING FOR MINIMAP TARGET · UNSTUCK MOVE PAUSED":"WAITING FOR PLAYER POSITION · UNSTUCK MOVE PAUSED").apply();
      } else if(miningSeeking&&!minimapReturning&&minimapTrackingReady&&now>=nextRandomMoveAt){
        float dx=(mineMapX-currentMapX)*miniPixelWidth,dy=(mineMapY-currentMapY)*miniPixelHeight;
        float sxScale=clamp(parse(prefs.getString("minimapStickMoveX","0.80"),.80f),0f,10f),syScale=clamp(parse(prefs.getString("minimapStickMoveY","0.80"),.80f),0f,10f);
        float wx=dx*sxScale,wy=dy*syScale,cs=(float)Math.cos(minimapSteeringRotation),sn=(float)Math.sin(minimapSteeringRotation);
        float ox=(wx*cs-wy*sn)/joystickAxisX,oy=(wx*sn+wy*cs)/joystickAxisY;
        float len=(float)Math.hypot(ox*joystickAxisX,oy*joystickAxisY),travel=Math.min(Math.max(dp(12),pct("radius","8")*Math.min(w,h)/100f),len);
        if(len>0){ox*=travel/len;oy*=travel/len;long duration=Math.round(clamp(120f+travel*1.4f,140f,650f));addJoystickOffset(builder,sx,sy,ox,oy,Math.max(dp(14),travel),duration,w,h);hasStroke=true;randomMovePending=true;minimapMovePending=false;randomMoveIssuedAt=now;randomMoveStartX=prefs.getFloat("playerX",.5f);randomMoveStartY=prefs.getFloat("playerY",.5f);nextRandomMoveAt=now+duration+Math.max(0,(long)(parse(prefs.getString("randomDelay","2"),2)*1000f));prefs.edit().putString("botState","MINING · MOVING TO ORE").apply();}
      } else if(minimapReturnConfigured&&minimapReturning&&minimapTrackingReady){
        long scanAt=prefs.getLong("returnReferenceScanAt",0);
        if(targetDistance<=arrivalRadius){
          if(scanAt>lastMinimapArrivalScanAt&&now-scanAt<700){lastMinimapArrivalScanAt=scanAt;minimapArrivalConfirmations++;}
          if(minimapArrivalConfirmations>=2){
            // Each joystick stroke ends on its own, so arrival confirmation happens
            // with the stick released. Clear the old macro route and re-center its
            // origin on the Navigate marker for the next route/random trail.
            minimapReturning=false;minimapTargetReached=true;minimapArrivalConfirmations=0;lastMinimapArrivalScanAt=0;minimapRecoveryBaseTargetDistance=Float.NaN;randomReturning=false;randomMoves.clear();targetRecoveryMoves.clear();targetRecoveryExhausted=false;waypointProgressAt=0;bestWaypointDistance=Float.MAX_VALUE;
            resetRandomTrailAtPlayer(currentMapX,currentMapY);randomReturnAt=now+roamDuration;nextRandomMoveAt=now;
            if(randomMovement&&minimapReturnConfigured){randomExploreDirection=nextRandomExploreDirection();randomExploreUntil=now+MINIMAP_EXPLORE_DURATION_MS;randomExploreWaitingAtBoundary=false;}
            prefs.edit().putString("waypoints","").putString("waypointTrail","").putInt("currentWaypoint",-1).putBoolean("waypointStartValid",false).putBoolean("waypointStartPending",false).putBoolean("minimapTargetReached",true).putString("botState","TARGET REACHED · ROUTE CLEARED · RANDOM MOVE RESUMED").apply();
          }
          else prefs.edit().putString("botState","CONFIRMING MINIMAP TARGET · "+minimapArrivalConfirmations+"/2").apply();
        } else {
          minimapArrivalConfirmations=0;
          if(now>=nextRandomMoveAt&&scanAt>lastMinimapMoveScanAt){
            // Convert the target/player separation from minimap pixels to a
            // full-screen projected vector, then apply the calibrated joystick
            // pixels-per-projected-screen-pixel factors from the settings.
            // Use the centers of the drawn minimap markers directly: the yellow
            // player + is the minimap center, and the blue + is the detected target.
            float mapDeltaX=(targetMapX-currentMapX)*miniPixelWidth;
            float mapDeltaY=(targetMapY-currentMapY)*miniPixelHeight;
            // Project that center-to-center minimap vector onto the game screen,
            // anchored at the saved player X coordinate, then convert to joystick pixels.
            float projectedTargetX=playerScreenOriginX+mapDeltaX*w/Math.max(1f,miniPixelWidth);
            float projectedTargetY=playerScreenOriginY+mapDeltaY*h/Math.max(1f,miniPixelHeight);
            float projectedX=projectedTargetX-playerScreenOriginX;
            float projectedY=projectedTargetY-playerScreenOriginY;
            float scaleX=clamp(parse(prefs.getString("minimapStickMoveX","0.80"),.80f),0f,10f);
            float scaleY=clamp(parse(prefs.getString("minimapStickMoveY","0.80"),.80f),0f,10f);
            float wantedX=projectedX*scaleX,wantedY=projectedY*scaleY;
            float cos=(float)Math.cos(minimapSteeringRotation),sin=(float)Math.sin(minimapSteeringRotation);
            float offsetX=(wantedX*cos-wantedY*sin)/joystickAxisX;
            float offsetY=(wantedX*sin+wantedY*cos)/joystickAxisY;
            float configuredTravel=Math.max(1f,pct("radius","8"))*Math.min(w,h)/100f;
            float projectedDistance=(float)Math.hypot(projectedX,projectedY);
            float requestedJoystickDistance=(float)Math.hypot(offsetX*joystickAxisX,offsetY*joystickAxisY);
            boolean boundedObstacleStep=randomStallCount>=2&&!Float.isNaN(minimapRecoveryBaseTargetDistance);
            float recoveryAllowance=Math.max(dp(8),Math.min(roamRadius*.45f,miniShortSide*.20f));
            boolean recoveryStep=boundedObstacleStep&&targetDistance<=Math.min(radiusLimit,minimapRecoveryBaseTargetDistance+recoveryAllowance);
            float recoverySide=(movementRandom.nextBoolean()?1f:-1f);
            if(recoveryStep){
              // Pick a fresh random sidestep, but cap its projected travel against
              // the configured target-centered Return radius before dispatching it.
              float requestedMapStep=requestedJoystickDistance*miniShortSide/Math.max(1f,Math.min(w,h));
              float playerX=prefs.getFloat("playerX",currentMapX),playerY=prefs.getFloat("playerY",currentMapY);
              float[] safeRandom=chooseRadiusSafeRandomMove(mapDeltaX,mapDeltaY,radiusLimit,Math.max(1f,requestedMapStep),playerX,playerY);
              if(safeRandom!=null){
                requestedJoystickDistance=Math.min(configuredTravel,requestedJoystickDistance*safeRandom[2]);
                offsetX=safeRandom[0]*requestedJoystickDistance;offsetY=safeRandom[1]*requestedJoystickDistance;
                float moveAngle=(float)Math.atan2(safeRandom[1]*joystickAxisY,safeRandom[0]*joystickAxisX)-minimapSteeringRotation;
                float cross=mapDeltaX*(float)Math.sin(moveAngle)-mapDeltaY*(float)Math.cos(moveAngle);
                recoverySide=cross<0?1f:-1f;
              }else{
                float inwardTravel=Math.min(requestedJoystickDistance,Math.max(dp(8),configuredTravel*.15f));
                float inwardScale=inwardTravel/Math.max(1f,requestedJoystickDistance);
                offsetX*=inwardScale;offsetY*=inwardScale;requestedJoystickDistance=inwardTravel;
              }
              prefs.edit().putString("botState",recoverySide>0?"OBSTACLE RECOVERY · SIDE-STEP LEFT":"OBSTACLE RECOVERY · SIDE-STEP RIGHT").apply();
            }else if(boundedObstacleStep){
              // The allowed detour budget is spent; resume direct target steering
              // instead of widening the recovery loop away from the target.
              randomStallCount=1;
            }
            long duration;
            if(projectedDistance<Math.min(w,h)*.025f)duration=220;
            else if(requestedJoystickDistance<configuredTravel*.7f)duration=300;
            else duration=Math.round(clamp(420f+160f*(requestedJoystickDistance/configuredTravel-.7f),420f,900f));
            // Keep obstacle recovery short. Recheck the minimap immediately
            // after each lateral step before issuing another.
            if(recoveryStep)duration=520;
            addJoystickOffset(builder,sx,sy,offsetX,offsetY,recoveryStep?Math.min(configuredTravel*.75f,requestedJoystickDistance):configuredTravel,duration,w,h);
            hasStroke=true;randomMovePending=true;minimapMovePending=true;minimapMoveFeedbackDelay=duration;minimapMoveStartTargetDistance=targetDistance;minimapMoveStartTargetX=targetScreenX;minimapMoveStartTargetY=targetScreenY;randomMoveIssuedAt=now;randomMoveStartX=usePlayerAnchor?prefs.getFloat("playerX",currentMapX):currentMapX;randomMoveStartY=usePlayerAnchor?prefs.getFloat("playerY",currentMapY):currentMapY;minimapMoveStartScanAt=scanAt;lastMinimapMoveScanAt=scanAt;nextRandomMoveAt=now+duration;
            if(!recoveryStep)prefs.edit().putString("botState","RETURNING TOWARD MINIMAP TARGET").apply();
          }
          else prefs.edit().putString("botState","RETURNING TO MINIMAP TARGET · TRACKING NEXT CORRECTION").apply();
        }
      } else if(enemy){
        boolean nudgeForCombatStall=randomMovement&&minimapReturnConfigured&&!minimapReturning&&navigateStalledFor3s&&now-lastCombatNudgeAt>=2200&&now>=nextRandomMoveAt;
        if(nudgeForCombatStall){
          float playerX=prefs.getFloat("playerX",.5f),playerY=prefs.getFloat("playerY",.5f);
          int direction=movementRandom.nextInt(8);float angle=direction*(float)(Math.PI/4),dx=(float)Math.cos(angle),dy=(float)Math.sin(angle);
          float radius=Math.max(dp(14),Math.min(pct("randomRadius","8")*Math.min(w,h)/100f,Math.max(dp(18),Math.min(roamRadius*.20f,miniShortSide*.06f)*Math.min(w,h)/Math.max(1f,miniShortSide))));
          float estimatedMiniStep=radius*miniShortSide/Math.max(1f,Math.min(w,h))*1.5f+dp(5);
          lastCombatNudgeAt=now;
          if(targetDistance+estimatedMiniStep>=radiusLimit){minimapReturning=true;minimapArrivalConfirmations=0;minimapRecoveryBaseTargetDistance=Float.NaN;randomMovePending=false;minimapMovePending=false;prefs.edit().putBoolean("minimapTargetReached",false).putString("botState","COMBAT STALL AT RADIUS · RETURNING TO TARGET").apply();}
          else{addJoystickMove(builder,sx,sy,dx,dy,radius,520,w,h);hasStroke=true;randomMovePending=true;randomMoveIssuedAt=now;randomMoveStartX=playerX;randomMoveStartY=playerY;pendingRandomDirection=headingIndex(dx*joystickAxisX,dy*joystickAxisY);nextRandomMoveAt=now+1100;prefs.edit().putString("botState","COMBAT STALLED · SIDESTEP TO REPOSITION").apply();}
        }else prefs.edit().putString("botState","MONSTER FOUND · ATTACKING").apply();
      }
      else if(randomMovement&&prefs.getBoolean("learnMap",true)&&playerPositionFresh&&(!minimapReturnConfigured||targetDistance<=roamRadius)&&hasRevisitMonsterLocation(prefs.getFloat("playerX",.5f),prefs.getFloat("playerY",.5f),targetMapX,targetMapY,miniPixelWidth,miniPixelHeight,minimapReturnConfigured?radiusLimit:0f,Math.max(dp(24),miniShortSide*.22f))&&now>=learningNextSpotAt){
        float playerX=prefs.getFloat("playerX",.5f),playerY=prefs.getFloat("playerY",.5f);
        float[] spot=nearestMonsterLocation(playerX,playerY,targetMapX,targetMapY,miniPixelWidth,miniPixelHeight,minimapReturnConfigured?radiusLimit:0f,Math.max(dp(24),miniShortSide*.22f));
        if(spot==null){learningNextSpotAt=now+800;}
        else{
          float spotDx=spot[0]-playerX,spotDy=spot[1]-playerY;
          float spotDistance=(float)Math.hypot(spotDx*miniPixelWidth,spotDy*miniPixelHeight);
          if(spotDistance<=Math.max(dp(6),miniShortSide*.04f)){learningNextSpotAt=now+60000;prefs.edit().putFloat("learningIgnoredX",spot[0]).putFloat("learningIgnoredY",spot[1]).putLong("learningIgnoreUntil",learningNextSpotAt).putLong("learningNextSpotAt",learningNextSpotAt).apply();}
          else if(now>=nextRandomMoveAt){
            float wx=spotDx*miniPixelWidth,wy=spotDy*miniPixelHeight,cs=(float)Math.cos(minimapSteeringRotation),sn=(float)Math.sin(minimapSteeringRotation);
            float ox=(wx*cs-wy*sn)/joystickAxisX,oy=(wx*sn+wy*cs)/joystickAxisY;
            float len=(float)Math.hypot(ox*joystickAxisX,oy*joystickAxisY),travel=Math.min(Math.max(dp(12),pct("radius","8")*Math.min(w,h)/100f),len);
            float estimatedMiniStep=travel*miniShortSide/Math.max(1f,Math.min(w,h))*1.5f+dp(5);
            if(minimapReturnConfigured&&targetDistance+estimatedMiniStep>=radiusLimit){minimapReturning=true;minimapArrivalConfirmations=0;minimapRecoveryBaseTargetDistance=Float.NaN;randomMovePending=false;minimapMovePending=false;prefs.edit().putBoolean("minimapTargetReached",false).putString("botState","LEARNED ROUTE AT RADIUS · RETURNING TO TARGET").apply();}
            else if(len>0){ox*=travel/len;oy*=travel/len;long duration=Math.round(clamp(140f+travel*1.25f,180f,650f));addJoystickOffset(builder,sx,sy,ox,oy,Math.max(dp(14),travel),duration,w,h);hasStroke=true;randomMovePending=true;randomMoveIssuedAt=now;randomMoveStartX=playerX;randomMoveStartY=playerY;nextRandomMoveAt=now+duration+Math.max(0,(long)(parse(prefs.getString("randomDelay","2"),2)*1000f));prefs.edit().putString("botState","REVISITING MONSTER LOCATION").apply();}
          }
        }
      }
      else if(randomReturning){
        if(returnMoveIndex<0){
          float startDistance=(float)Math.hypot((randomStartX-currentMapX)*miniPixelWidth,(randomStartY-currentMapY)*miniPixelHeight);
          float startArrivalRadius=Math.max(1f,Math.min(miniShortSide*.08f,randomStartRadius*.75f));
          if(startDistance<=startArrivalRadius){
            randomReturning=false;randomMoves.clear();randomStallCount=0;randomStartX=randomMapX=currentMapX;randomStartY=randomMapY=currentMapY;
            resetRandomTrailAtPlayer(currentMapX,currentMapY);randomReturnAt=now+roamDuration;nextRandomMoveAt=now+pause;
            prefs.edit().putString("waypoints","").putString("waypointTrail","").putInt("currentWaypoint",-1).putBoolean("waypointStartValid",false).putBoolean("waypointStartPending",false).putString("botState","START REACHED · ROUTE RESET · RANDOM MOVE RESUMED").apply();
          }else if(now>=nextRandomMoveAt){
            float wantedX=(randomStartX-currentMapX)*miniPixelWidth,wantedY=(randomStartY-currentMapY)*miniPixelHeight;
            float cos=(float)Math.cos(minimapSteeringRotation),sin=(float)Math.sin(minimapSteeringRotation);
            float offsetX=(wantedX*cos-wantedY*sin)/joystickAxisX,offsetY=(wantedX*sin+wantedY*cos)/joystickAxisY;
            float travel=Math.max(1f,pct("radius","8"))*Math.min(w,h)/100f;
            addJoystickMove(builder,sx,sy,offsetX,offsetY,travel,520,w,h);hasStroke=true;randomMovePending=true;minimapMovePending=true;randomMoveIssuedAt=now;randomMoveStartX=currentMapX;randomMoveStartY=currentMapY;nextRandomMoveAt=now+900+pause;
            prefs.edit().putString("botState","RETURNING TO START · FINAL ALIGNMENT").apply();
          }else prefs.edit().putString("botState","RETURNING TO START · FINAL ALIGNMENT WAITING").apply();
        }
        else if(now>=nextRandomMoveAt){RandomStep move=randomMoves.get(returnMoveIndex--);addJoystickMove(builder,sx,sy,-move.dx,-move.dy,move.joystickRadius,move.duration,w,h);hasStroke=true;randomMovePending=true;minimapMovePending=true;randomMoveIssuedAt=now;randomMoveStartX=currentMapX;randomMoveStartY=currentMapY;lastRandomDirectionX=-move.dx;lastRandomDirectionY=-move.dy;recordRandomMove(-move.dx,-move.dy,move.mapStep);nextRandomMoveAt=now+move.duration+pause;prefs.edit().putString("botState","RETURNING TO START · "+(returnMoveIndex+1)+" MOVES").apply();}
        else prefs.edit().putString("botState","RETURNING TO START · WAITING").apply();
      } else if(minimapReturnConfigured&&!targetFresh&&targetRecoveryExhausted){nextRandomMoveAt=Math.max(nextRandomMoveAt,now+500);prefs.edit().putString("botState","TARGET LOST · WAITING FOR TARGET ON MINIMAP").apply();}
      else if(minimapReturnConfigured&&!targetAvailable){nextRandomMoveAt=Math.max(nextRandomMoveAt,now+250);prefs.edit().putString("botState","WAITING FOR MINIMAP TARGET · RANDOM MOVE PAUSED").apply();}
      else if(now>=nextRandomMoveAt){float playerX=prefs.getFloat("playerX",.5f),playerY=prefs.getFloat("playerY",.5f);boolean forcedUnstuck=minimapReturnConfigured&&(randomStallCount>=2||repeatedMoveRecoveryPending);int directionIndex;if(forcedUnstuck){directionIndex=movementRandom.nextInt(8);edgeAvoidingMove=false;clearBlockedNeighborhood(gridCell(playerX),gridCell(playerY));}else if(minimapReturnConfigured&&randomExploreDirection>=0)directionIndex=randomExploreDirection;else directionIndex=nextRandomDirectionIndex(playerX,playerY);pendingRandomDirection=directionIndex;double angle=directionIndex*(Math.PI/4)+(minimapReturnConfigured&&!forcedUnstuck?0:(movementRandom.nextDouble()-.5)*.20);float moveX=(float)Math.cos(angle),moveY=(float)Math.sin(angle);if(minimapReturnConfigured&&!forcedUnstuck){angle=directionIndex*(Math.PI/4)+minimapSteeringRotation;moveX=(float)Math.cos(angle)/Math.max(.1f,joystickAxisX);moveY=(float)Math.sin(angle)/Math.max(.1f,joystickAxisY);}if(playerX<.12f)moveX=Math.max(moveX,.8f);else if(playerX>.88f)moveX=Math.min(moveX,-.8f);if(playerY<.12f)moveY=Math.max(moveY,.8f);else if(playerY>.88f)moveY=Math.min(moveY,-.8f);float norm=(float)Math.hypot(moveX,moveY);moveX/=norm;moveY/=norm;pendingRandomDirection=headingIndex(moveX*joystickAxisX,moveY*joystickAxisY);float recoveryRadius=randomStallCount>=2?Math.min(24f,12f+randomStallCount*2f):randomStallCount>0?12f:1f;float mapStep=clamp(Math.max(pct("randomRadius","8"),recoveryRadius),1,25)/100f;float joystickRadius=mapStep*Math.min(w,h);long duration=randomStallCount>=2?Math.min(1500,900+randomStallCount*100):randomStallCount>0?900:850;
        if(minimapReturnConfigured){float screenPerMiniPixel=Math.min(w,h)/miniShortSide;joystickRadius=Math.min(joystickRadius,roamRadius*.40f*screenPerMiniPixel);mapStep=joystickRadius/Math.max(1f,Math.min(w,h));}
        float estimatedMiniStep=joystickRadius*miniShortSide/Math.max(1f,Math.min(w,h));
        boolean boundedRadiusMove=false;
        if(minimapReturnConfigured&&targetAvailable){
          // Test the projected move against the configured target radius. If the
          // chosen heading could cross it, choose a random feasible heading and
          // shorten the stroke to leave margin for minimap measurement error.
          float towardX=(targetMapX-currentMapX)*miniPixelWidth,towardY=(targetMapY-currentMapY)*miniPixelHeight;
          float safeDistance=maxMoveInsideReturnRadius(towardX,towardY,moveX,moveY,radiusLimit);
          if(forcedUnstuck&&minimapTrackingReady){
            // Choose a short random heading that has been clipped to the target-centered radius.
            float[] recoveryMove=chooseRadiusSafeRandomMove(towardX,towardY,radiusLimit,estimatedMiniStep,prefs.getFloat("playerX",playerX),prefs.getFloat("playerY",playerY));
            if(recoveryMove!=null){
              moveX=recoveryMove[0];moveY=recoveryMove[1];directionIndex=(int)recoveryMove[3];
              float recoveryScale=recoveryMove[2];joystickRadius*=recoveryScale;mapStep*=recoveryScale;
              duration=Math.max(220,Math.round(duration*recoveryScale));
              estimatedMiniStep=joystickRadius*miniShortSide/Math.max(1f,Math.min(w,h));
              safeDistance=maxMoveInsideReturnRadius(towardX,towardY,moveX,moveY,radiusLimit);
              boundedRadiusMove=true;
            }
          }
          if(safeDistance+0.5f<estimatedMiniStep){
            boundedRadiusMove=true;
            float[] safeX=new float[8],safeY=new float[8],safeTravel=new float[8];int[] safeDirection=new int[8];int safeCount=0;
            int first=movementRandom.nextInt(8);
            for(int n=0;n<8;n++){
              int candidate=(first+n)%8;double candidateAngle=candidate*(Math.PI/4);
              if(minimapReturnConfigured&&randomExploreDirection>=0&&!forcedUnstuck){
                float mapAngle=(float)candidateAngle-minimapSteeringRotation;
                int mapHeading=headingIndex((float)Math.cos(mapAngle),(float)Math.sin(mapAngle));
                int difference=Math.abs(mapHeading-randomExploreDirection);difference=Math.min(difference,8-difference);
                if(difference>1)continue;
              }
              float cx=(float)Math.cos(candidateAngle),cy=(float)Math.sin(candidateAngle);
              if(playerX<.12f)cx=Math.max(cx,.8f);else if(playerX>.88f)cx=Math.min(cx,-.8f);
              if(playerY<.12f)cy=Math.max(cy,.8f);else if(playerY>.88f)cy=Math.min(cy,-.8f);
              float candidateNorm=(float)Math.hypot(cx,cy);cx/=candidateNorm;cy/=candidateNorm;
              float candidateSafe=maxMoveInsideReturnRadius(towardX,towardY,cx,cy,radiusLimit);
              float minimumUsefulSafeTravel=Math.max(1f,Math.min(estimatedMiniStep*.55f,dp(16)*miniShortSide/Math.max(1f,Math.min(w,h))));
              if(candidateSafe>=minimumUsefulSafeTravel/.70f){
                safeX[safeCount]=cx;safeY[safeCount]=cy;safeTravel[safeCount]=candidateSafe;safeDirection[safeCount]=candidate;safeCount++;
              }
            }
            if(safeCount>0){
              int chosen=movementRandom.nextInt(safeCount);moveX=safeX[chosen];moveY=safeY[chosen];directionIndex=safeDirection[chosen];
              float clippedTravel=Math.min(estimatedMiniStep*.70f,safeTravel[chosen]*.70f);
              float clipRatio=clamp(clippedTravel/Math.max(1f,estimatedMiniStep),0f,1f);
              joystickRadius*=clipRatio;mapStep*=clipRatio;
              // Scale joystick displacement to the safe distance, but keep enough
              // hold time for the game to register the smaller edge-recovery input.
              duration=Math.min(duration,900L);
            }else{
              float tx=towardX,ty=towardY,tn=(float)Math.hypot(tx,ty);if(tn>0){moveX=(tx*cosineRotation()-ty*sineRotation())/joystickAxisX;moveY=(tx*sineRotation()+ty*cosineRotation())/joystickAxisY;norm=(float)Math.hypot(moveX,moveY);if(norm>0){moveX/=norm;moveY/=norm;}}
              float inwardSafe=maxMoveInsideReturnRadius(towardX,towardY,moveX,moveY,radiusLimit);
              float clippedTravel=Math.min(estimatedMiniStep*.70f,inwardSafe*.70f);float clipRatio=clamp(clippedTravel/Math.max(1f,estimatedMiniStep),0f,1f);
              joystickRadius*=clipRatio;mapStep*=clipRatio;duration=Math.min(duration,900L);
            }
            pendingRandomDirection=headingIndex(moveX*joystickAxisX,moveY*joystickAxisY);
            if(navigateStalledFor3s){navigateStationarySince=now;navigateStationaryX=clamp((prefs.getFloat("returnNavigateX",50)-miniLeft)/miniWidth,0f,1f);navigateStationaryY=clamp((prefs.getFloat("returnNavigateY",50)-miniTop)/miniHeight,0f,1f);}
          }
        }
        if(forcedUnstuck)repeatedMoveRecoveryPending=false;
        addJoystickMove(builder,sx,sy,moveX,moveY,joystickRadius,duration,w,h);hasStroke=true;RandomStep move=new RandomStep(moveX,moveY,joystickRadius,mapStep,duration);randomMoves.add(move);recordRandomMove(moveX,moveY,mapStep);lastRandomDirectionX=moveX;lastRandomDirectionY=moveY;randomMovePending=true;randomMoveIssuedAt=now;randomMoveStartX=prefs.getFloat("playerX",.5f);randomMoveStartY=prefs.getFloat("playerY",.5f);nextRandomMoveAt=now+move.duration+pause;prefs.edit().putString("botState",forcedUnstuck?"MINIMAP STUCK · FORCING NEW DIRECTION":edgeAvoidingMove?"LEARNED BLOCK · TURNING AWAY":navigateStalledFor3s?(boundedRadiusMove?"MINIMAP STATIONARY · TARGET NUDGE":"MINIMAP STATIONARY · RANDOM MOVE"):boundedRadiusMove?"RANDOM MOVE · RADIUS EDGE · SAFE RANDOM STEP":(randomStallCount>0?"RANDOM MOVE · RECOVERY · ":"RANDOM MOVE · ")+randomDirectionName(directionIndex)).apply();}
      else prefs.edit().putString("botState","RANDOM MOVE · WAITING").apply();
    } else if(!returnInProgress && route.isEmpty()) prefs.edit().putString("botState","NO WAYPOINTS SET").apply();
    else if(!returnInProgress && !playerValid) prefs.edit().putString("botState",markerFound?"PLAYER MARKER STALE":"PLAYER MARKER NOT FOUND").apply();
    if (!returnInProgress && !enemy && !randomMovement && !route.isEmpty() && playerValid) {
      if(routeIndex>=route.size())routeIndex=0;
      if(waypointTapIndex!=routeIndex){waypointTapIndex=routeIndex;waypointTapCount=0;}
      if(skillCountWaypointIndex!=routeIndex){skillCountWaypointIndex=routeIndex;attacksAtWaypoint=0;}
      if(waypointWaiting){ /* wait while configured combat and item actions continue below */ }
      else {
        float px=prefs.getFloat("playerX",.5f),py=prefs.getFloat("playerY",.5f);
        float originX=prefs.getFloat("macroOriginX",px),originY=prefs.getFloat("macroOriginY",py);
        Point target=route.get(routeIndex);
        float dx=target.x-originX,dy=target.y-originY;
        float distance=(float)Math.hypot(target.x-px,target.y-py);
        if(Math.hypot(dx,dy)<.002f){
          waypointTapCount=0;
          if(advanceWaypoint(route,prefs.getBoolean("loop",true),false,now))waypointTapIndex=routeIndex;
          else {handler.post(tick);return;}
        } else {
          addWaypointMove(builder,dx,dy,distance,w,h);
          waypointMovePending=true;
          hasStroke=true;
          prefs.edit().putInt("currentWaypoint",routeIndex).putString("botState","JOYSTICK TO WAYPOINT "+(routeIndex+1)+" · PUSH "+(waypointTapCount+1)+"/"+Math.max(1,(int)parse(prefs.getString("waypointTapAmount","10"),10))).apply();
        }
      }
    }
    for(int i=0;i<6;i++) {
      String key="a"+i;
      if((!enemy && now-prefs.getLong("monsterAt",0)>1200) || !prefs.getBoolean(key+"on",false)) attackInitialized[i]=false;
      if(prefs.getBoolean(key+"active",false))prefs.edit().putBoolean(key+"active",false).apply();
    }
    final int scheduledAttack = !returnInProgress && enemy ? nextSequenceAction(true,now,true) : -1;
    if(scheduledAttack>=0) {
      String key="a"+scheduledAttack;
      long holdMs=Math.min(350L,(long)(Math.max(.05f,Math.min(30f,parse(prefs.getString(key+"hold","1"),1)))*1000f));
      addHold(builder,key,scheduledAttack,w,h,holdMs);
      hasStroke=true;
      prefs.edit().putBoolean(key+"active",true).putString("lastAction","SKILL "+(scheduledAttack+1)).putLong("lastActionAt",now).apply();
    }
    if (!hasStroke) { handler.postDelayed(tick, 180); return; }
    busy=true;
    final String completedReturnAction=returnAction;
    final boolean returnWasActive=returnInProgress;
    boolean accepted=dispatchGesture(builder.build(),new GestureResultCallback(){
      @Override public void onCompleted(GestureDescription d){
        if(completedReturnAction.equals("MINE_DIG")){prefs.edit().putString("miningPhase","WAIT_GEM").putLong("miningGemLastSeenAt",System.currentTimeMillis()).putString("botState","PICKAXE USED · CHECKING FOR GEM").apply();}
        if(completedReturnAction.equals("MAP")){long delay=(long)(Math.max(0f,Math.min(120f,parse(prefs.getString("returnSearchDelay","2"),2)))*1000f);prefs.edit().putString("returnFlow","WAIT_TARGET_SEARCH").putString("botState","GAME MAP OPEN · WAITING TO SEARCH").putLong("returnPhaseAt",System.currentTimeMillis()+delay).apply();}
        if(completedReturnAction.equals("TARGET")){long delay=(long)(Math.max(.2f,Math.min(30f,parse(prefs.getString("returnSearchDelay","2"),2)))*1000f);prefs.edit().putBoolean("returnTargetFound",false).putString("returnFlow","WAIT_NAV_SEARCH").putString("botState","MAP POINT SELECTED · WAITING FOR NAVIGATE").putLong("returnPhaseAt",System.currentTimeMillis()+delay).apply();}
        if(completedReturnAction.equals("NAVIGATE")){long wait=(long)(Math.max(1f,Math.min(3600f,parse(prefs.getString("returnTravelWait","60"),60)))*1000f);prefs.edit().putBoolean("returnNavigateFound",false).putString("returnFlow","WAIT_TRAVEL").putString("botState","NAVIGATE TAPPED · WAITING FOR RETURN").putLong("returnPhaseAt",System.currentTimeMillis()+wait).apply();}
        if(scheduledAttack>=0){
          attackSequenceIndex=(scheduledAttack+1)%6;String attackKey="a"+scheduledAttack;nextAttack[scheduledAttack]=System.currentTimeMillis()+Math.max(700L,(long)delay(attackKey));attackInitialized[scheduledAttack]=true;
          int enabledAttackMask=enabledAttackSkillMask();
          if(enabledAttackMask==0){attackRoundSkillMask=0;completedAttackSkillRounds=0;}
          else{
            attackRoundSkillMask|=(1<<scheduledAttack);
            if((attackRoundSkillMask&enabledAttackMask)==enabledAttackMask){
              attackRoundSkillMask=0;completedAttackSkillRounds++;
              if(completedAttackSkillRounds>=3){completedAttackSkillRounds=0;if(randomMovement&&minimapReturnConfigured)combatRandomMovePending=true;}
            }
          }
          if(!randomMovement&&!returnWasActive&&!route.isEmpty()&&prefs.getBoolean("running",false)){
            if(skillCountWaypointIndex!=routeIndex){skillCountWaypointIndex=routeIndex;attacksAtWaypoint=0;}
            attacksAtWaypoint++;
            int limit=Math.max(0,Math.min(10000,(int)parse(prefs.getString("waypointAttackSkillLimit","0"),0)));
            if(limit>0&&attacksAtWaypoint>=limit){attacksAtWaypoint=0;List<Point> skillRoute=parsePoints(prefs.getString("waypoints",""));if(advanceWaypoint(skillRoute,prefs.getBoolean("loop",true),true,System.currentTimeMillis())){waypointTapCount=0;waypointTapIndex=routeIndex;skillCountWaypointIndex=routeIndex;}}
          }
        }
        if(waypointMovePending){
          waypointMovePending=false;
          if(prefs.getBoolean("running",false)&&waypointTapIndex==routeIndex){
            waypointTapCount++;
            int required=Math.max(1,Math.min(10000,(int)parse(prefs.getString("waypointTapAmount","10"),10)));
            if(waypointTapCount>=required){
              long completedAt=System.currentTimeMillis();
              long waitMs=(long)(Math.max(0,parse(prefs.getString("waypointDelay","0"),0))*1000f);
              if(waitMs>0){
                waypointWaiting=true;waypointPauseUntil=completedAt+waitMs;
                prefs.edit().putInt("currentWaypoint",routeIndex).putString("botState","WAIT AT WAYPOINT "+(routeIndex+1)).apply();
              }else{
                List<Point> activeRoute=parsePoints(prefs.getString("waypoints",""));
                if(advanceWaypoint(activeRoute,prefs.getBoolean("loop",true),false,completedAt)){
                  waypointTapCount=0;waypointTapIndex=routeIndex;
                }
              }
            } else prefs.edit().putString("botState","JOYSTICK TO WAYPOINT "+(routeIndex+1)+" · PUSH "+waypointTapCount+"/"+required).apply();
          }
        }
        busy=false;handler.post(tick);
      }
      @Override public void onCancelled(GestureDescription d){discardPendingTargetRecoveryMove();if(completedReturnAction.equals("MINE_DIG"))prefs.edit().putString("miningPhase","DIG").apply();waypointMovePending=false;busy=false;prefs.edit().putString("botState",completedReturnAction.isEmpty()?"TOUCH INPUT CANCELLED":"RETURN TAP CANCELLED · RETRYING").apply();handler.postDelayed(tick,completedReturnAction.isEmpty()?180:900);}
    },handler);
    if(!accepted){discardPendingTargetRecoveryMove();if(completedReturnAction.equals("MINE_DIG"))prefs.edit().putString("miningPhase","DIG").apply();waypointMovePending=false;busy=false;prefs.edit().putString("botState","TOUCH INPUT REJECTED").apply();handler.postDelayed(tick,250);}
  }

  // Shuffle all eight minimap arrow headings before reusing one. This prevents
  // consecutive exploration cycles from repeatedly choosing the same direction.
  private int nextRandomExploreDirection(){
    if(randomExploreDirectionBagIndex>=randomExploreDirectionBag.length){
      for(int i=0;i<randomExploreDirectionBag.length;i++)randomExploreDirectionBag[i]=i;
      for(int i=randomExploreDirectionBag.length-1;i>0;i--){int j=movementRandom.nextInt(i+1),v=randomExploreDirectionBag[i];randomExploreDirectionBag[i]=randomExploreDirectionBag[j];randomExploreDirectionBag[j]=v;}
      if(randomExploreDirectionBag[0]==lastRandomExploreDirection){int swap=1+movementRandom.nextInt(randomExploreDirectionBag.length-1),v=randomExploreDirectionBag[0];randomExploreDirectionBag[0]=randomExploreDirectionBag[swap];randomExploreDirectionBag[swap]=v;}
      randomExploreDirectionBagIndex=0;
    }
    int direction=randomExploreDirectionBag[randomExploreDirectionBagIndex++];lastRandomExploreDirection=direction;return direction;
  }

  private int nextRandomDirectionIndex(float playerX,float playerY){
    if(randomDirectionBagIndex>=randomDirectionBag.length){
      for(int i=0;i<randomDirectionBag.length;i++)randomDirectionBag[i]=i;
      for(int i=randomDirectionBag.length-1;i>0;i--){int j=movementRandom.nextInt(i+1),value=randomDirectionBag[i];randomDirectionBag[i]=randomDirectionBag[j];randomDirectionBag[j]=value;}
      randomDirectionBagIndex=0;
    }
    int cellX=gridCell(playerX),cellY=gridCell(playerY),direction=-1;
    int position=randomDirectionBagIndex++;
    edgeAvoidingMove=false;
    // Keep the shuffled order, but skip headings blocked by recent movement
    // feedback at this location or the adjacent minimap cells.
    int leastVisited=Integer.MAX_VALUE;int[] candidates=new int[8];int candidateCount=0;
    for(int n=0;n<randomDirectionBag.length;n++){
      int at=(position+n)%randomDirectionBag.length;
      int candidate=randomDirectionBag[at],heading=predictedHeading(candidate);
      if(!directionBlockedNear(cellX,cellY,heading)){
        int visits=visitedMoveCount[cellY][cellX][heading];
        if(visits<leastVisited){leastVisited=visits;candidateCount=0;}
        if(visits==leastVisited)candidates[candidateCount++]=candidate;
      }else edgeAvoidingMove=true;
    }
    if(candidateCount>0){
      direction=candidates[movementRandom.nextInt(candidateCount)];
      int found=position;
      for(int n=0;n<randomDirectionBag.length;n++)if(randomDirectionBag[(position+n)%randomDirectionBag.length]==direction){found=(position+n)%randomDirectionBag.length;break;}
      int swap=randomDirectionBag[position];randomDirectionBag[position]=direction;randomDirectionBag[found]=swap;
    }
    if(direction<0){
      // Saved obstacle marks can become stale when the minimap shifts or the
      // player reaches a new position. If every direction is marked blocked,
      // reopen the least-blocked heading and force a fresh movement probe.
      int bestScore=Integer.MAX_VALUE;int[] choices=new int[8];int choiceCount=0;
      for(int i=0;i<8;i++){int heading=predictedHeading(i),score=blockedScoreNear(cellX,cellY,heading);if(score<bestScore){bestScore=score;choiceCount=0;}if(score==bestScore)choices[choiceCount++]=i;}
      direction=choices[movementRandom.nextInt(Math.max(1,choiceCount))];
      updateBlockedNeighborhood(cellX,cellY,predictedHeading(direction),false);
      if(prefs.getBoolean("learnMap",true))saveMapLearning();
    }
    lastRandomDirectionIndex=direction;
    return direction;
  }
  private String learningKey(String suffix){String map=prefs==null?"Sw-Moonlit":prefs.getString("macroMap","Sw-Moonlit");return "learned_"+map.replaceAll("[^A-Za-z0-9]","_")+"_"+suffix;}
  private void loadMapLearning(String map){
    loadedLearningMap=map;
    String raw=prefs.getString(learningKey("edges"),"");int at=0;
    for(int y=0;y<EDGE_GRID_SIZE;y++)for(int x=0;x<EDGE_GRID_SIZE;x++)for(int d=0;d<8;d++)blockedMoveCount[y][x][d]=(byte)(at<raw.length()?Math.max(0,Math.min(3,raw.charAt(at++)-'0')):0);
    String visited=prefs.getString(learningKey("visited"),"");at=0;
    for(int y=0;y<EDGE_GRID_SIZE;y++)for(int x=0;x<EDGE_GRID_SIZE;x++)for(int d=0;d<8;d++)visitedMoveCount[y][x][d]=(byte)(at<visited.length()?Math.max(0,Math.min(9,visited.charAt(at++)-'0')):0);
    String headings=prefs.getString(learningKey("headings"),"");String[]values=headings.split(",");for(int d=0;d<8;d++){learnedMoveHeading[d]=false;if(values.length>2*d+1)try{learnedMoveHeadingX[d]=Float.parseFloat(values[2*d]);learnedMoveHeadingY[d]=Float.parseFloat(values[2*d+1]);learnedMoveHeading[d]=Math.hypot(learnedMoveHeadingX[d],learnedMoveHeadingY[d])>.1;}catch(Exception ignored){}}
    learningNextSpotAt=prefs.getLong("learningNextSpotAt",0);
  }
  private void saveMapLearning(){StringBuilder raw=new StringBuilder(EDGE_GRID_SIZE*EDGE_GRID_SIZE*8),visited=new StringBuilder(EDGE_GRID_SIZE*EDGE_GRID_SIZE*8),headings=new StringBuilder();for(int y=0;y<EDGE_GRID_SIZE;y++)for(int x=0;x<EDGE_GRID_SIZE;x++)for(int d=0;d<8;d++){raw.append((char)('0'+Math.max(0,Math.min(3,blockedMoveCount[y][x][d]))));visited.append((char)('0'+Math.max(0,Math.min(9,visitedMoveCount[y][x][d]))));}for(int d=0;d<8;d++){if(d>0)headings.append(',');headings.append(learnedMoveHeading[d]?Float.toString(learnedMoveHeadingX[d]):"0").append(',').append(learnedMoveHeading[d]?Float.toString(learnedMoveHeadingY[d]):"0");}prefs.edit().putString(learningKey("edges"),raw.toString()).putString(learningKey("visited"),visited.toString()).putString(learningKey("headings"),headings.toString()).apply();}
  private void recordMonsterLocation(float x,float y){
    String key=learningKey("monsters"),raw=prefs.getString(key,"");String[] spots=raw.isEmpty()?new String[0]:raw.split(";");
    for(String item:spots){String[]xy=item.split(",");if(xy.length!=2)continue;try{if(Math.hypot(x-Float.parseFloat(xy[0]),y-Float.parseFloat(xy[1]))<.035)return;}catch(Exception ignored){}}
    float px=clamp(x,0f,1f),py=clamp(y,0f,1f);
    // Record the discovery as a checkpoint on the traversed player route.
    String trailKey=prefs.getBoolean("randomMode",false)?"randomTrail":"waypointTrail";
    String trail=prefs.getString(trailKey,"");String[] route=trail.isEmpty()?new String[0]:trail.split(";");boolean append=route.length==0;
    if(!append){String[]last=route[route.length-1].split(",");try{append=last.length!=2||Math.hypot(px-Float.parseFloat(last[0]),py-Float.parseFloat(last[1]))>=.0035;}catch(Exception ignored){append=true;}}
    String point=String.format(java.util.Locale.US,"%.4f,%.4f",px,py);SharedPreferences.Editor edit=prefs.edit();
    if(append){StringBuilder path=new StringBuilder();int firstRoute=Math.max(0,route.length-1998);for(int i=firstRoute;i<route.length;i++){if(path.length()>0)path.append(';');path.append(route[i]);}if(path.length()>0)path.append(';');path.append(point);edit.putString(trailKey,path.toString());}
    StringBuilder out=new StringBuilder();int first=Math.max(0,spots.length-119);for(int i=first;i<spots.length;i++){if(out.length()>0)out.append(';');out.append(spots[i]);}if(out.length()>0)out.append(';');out.append(point);edit.putString(key,out.toString()).apply();
  }
  private boolean hasRevisitMonsterLocation(float x,float y,float targetX,float targetY,float pixelW,float pixelH,float maxRadius,float nearbyRadius){return nearestMonsterLocation(x,y,targetX,targetY,pixelW,pixelH,maxRadius,nearbyRadius)!=null;}
  private float[] nearestMonsterLocation(float x,float y,float targetX,float targetY,float pixelW,float pixelH,float maxRadius,float nearbyRadius){
    String raw=prefs.getString(learningKey("monsters"),"");if(raw.isEmpty())return null;
    float ignoredX=prefs.getFloat("learningIgnoredX",-10),ignoredY=prefs.getFloat("learningIgnoredY",-10);boolean ignore=prefs.getLong("learningIgnoreUntil",0)>System.currentTimeMillis();
    float[]best=null;double distance=Double.MAX_VALUE;
    for(String item:raw.split(";")){String[]xy=item.split(",");if(xy.length!=2)continue;try{float sx=Float.parseFloat(xy[0]),sy=Float.parseFloat(xy[1]);if(ignore&&Math.hypot(sx-ignoredX,sy-ignoredY)<.035)continue;if(maxRadius>0&&Math.hypot((sx-targetX)*pixelW,(sy-targetY)*pixelH)>maxRadius)continue;if(Math.hypot((sx-x)*pixelW,(sy-y)*pixelH)>nearbyRadius)continue;double d=Math.hypot((sx-x)*pixelW,(sy-y)*pixelH);if(d<distance){distance=d;best=new float[]{sx,sy};}}catch(Exception ignored){}}
    return best;
  }
  private int gridCell(float p){return Math.max(0,Math.min(EDGE_GRID_SIZE-1,(int)(clamp(p,0f,1f)*EDGE_GRID_SIZE)));}
  private int headingIndex(float x,float y){
    if(Math.hypot(x,y)<.0001)return 0;
    int d=Math.round((float)Math.atan2(y,x)/(float)(Math.PI/4));return (d%8+8)%8;
  }
  private int learnedHeadingForInput(int inputHeading){return learnedMoveHeading[inputHeading]?headingIndex(learnedMoveHeadingX[inputHeading],learnedMoveHeadingY[inputHeading]):inputHeading;}
  private int predictedHeading(int command){
    float angle=command*(float)(Math.PI/4);
    int inputHeading=headingIndex((float)Math.cos(angle)*joystickAxisX,(float)Math.sin(angle)*joystickAxisY);
    return learnedHeadingForInput(inputHeading);
  }
  private void clearBlockedNeighborhood(int cx,int cy){for(int y=Math.max(0,cy-1);y<=Math.min(EDGE_GRID_SIZE-1,cy+1);y++)for(int x=Math.max(0,cx-1);x<=Math.min(EDGE_GRID_SIZE-1,cx+1);x++)for(int d=0;d<8;d++)blockedMoveCount[y][x][d]=0;if(prefs.getBoolean("learnMap",true))saveMapLearning();}
  private int blockedScoreNear(int cx,int cy,int heading){int score=0;for(int y=Math.max(0,cy-1);y<=Math.min(EDGE_GRID_SIZE-1,cy+1);y++)for(int x=Math.max(0,cx-1);x<=Math.min(EDGE_GRID_SIZE-1,cx+1);x++)score+=blockedMoveCount[y][x][heading];return score;}
  private boolean directionBlockedNear(int cx,int cy,int heading){
    for(int y=Math.max(0,cy-1);y<=Math.min(EDGE_GRID_SIZE-1,cy+1);y++)
      for(int x=Math.max(0,cx-1);x<=Math.min(EDGE_GRID_SIZE-1,cx+1);x++)
        if(blockedMoveCount[y][x][heading]>0)return true;
    return false;
  }
  private void updateBlockedNeighborhood(int cx,int cy,int heading,boolean blocked){
    for(int y=Math.max(0,cy-1);y<=Math.min(EDGE_GRID_SIZE-1,cy+1);y++)
      for(int x=Math.max(0,cx-1);x<=Math.min(EDGE_GRID_SIZE-1,cx+1);x++){
        if(blocked){if(blockedMoveCount[y][x][heading]<3)blockedMoveCount[y][x][heading]++;}
        else if(blockedMoveCount[y][x][heading]>0)blockedMoveCount[y][x][heading]--;
      }
  }
  private int closestCommandForHeading(float x,float y){
    if(Math.hypot(x,y)<.0001)return movementRandom.nextInt(8);
    int best=0;float bestDot=-Float.MAX_VALUE;
    for(int i=0;i<8;i++){
      int heading=predictedHeading(i);
      float hx=(float)Math.cos(heading*Math.PI/4),hy=(float)Math.sin(heading*Math.PI/4);
      float dot=hx*x+hy*y;if(dot>bestDot){bestDot=dot;best=i;}
    }
    return best;
  }
  private void learnEdgeFromMove(float movedX,float movedY,boolean progressed){
    if(pendingRandomDirection<0||pendingRandomDirection>=8)return;
    int cx=gridCell(randomMoveStartX),cy=gridCell(randomMoveStartY);
    if(progressed){
      int actualHeading=headingIndex(movedX,movedY);
      updateBlockedNeighborhood(cx,cy,actualHeading,false);
      int commandHeading=learnedHeadingForInput(pendingRandomDirection);
      if(visitedMoveCount[cy][cx][commandHeading]<9)visitedMoveCount[cy][cx][commandHeading]++;
      float length=(float)Math.hypot(movedX,movedY);
      if(length>.0001f){float hx=movedX/length,hy=movedY/length;int index=pendingRandomDirection;
        if(learnedMoveHeading[index]){hx=learnedMoveHeadingX[index]*.35f+hx*.65f;hy=learnedMoveHeadingY[index]*.35f+hy*.65f;float n=(float)Math.hypot(hx,hy);hx/=n;hy/=n;}
        learnedMoveHeadingX[index]=hx;learnedMoveHeadingY[index]=hy;learnedMoveHeading[index]=true;
      }
    }else{
      int heading=learnedHeadingForInput(pendingRandomDirection);
      // A confirmed no-progress stroke is enough to avoid that approach on
      // the next roam step. Neighbor cells account for movement between scans.
      updateBlockedNeighborhood(cx,cy,heading,true);
    }
    pendingRandomDirection=-1;
    if(prefs.getBoolean("learnMap",true))saveMapLearning();
  }
  private String randomDirectionName(int index){return new String[]{"E","SE","S","SW","W","NW","N","NE"}[index];}

  private void trackRepeatedJoystickHeading(float adjustedX,float adjustedY){
    if(!prefs.getBoolean("randomMode",false)||!prefs.getBoolean("returnEnabled",false)||lostTargetReturning){lastIssuedJoystickHeading=-1;sameJoystickMoveCount=0;return;}
    int heading=headingIndex(adjustedX,adjustedY);
    if(heading==lastIssuedJoystickHeading)sameJoystickMoveCount++;else{lastIssuedJoystickHeading=heading;sameJoystickMoveCount=1;}
    if(sameJoystickMoveCount>=3){repeatedMoveRecoveryPending=true;sameJoystickMoveCount=0;}
  }
  private void addJoystickMove(GestureDescription.Builder builder,float stickX,float stickY,float dx,float dy,float radius,long duration,int w,int h){
    captureRandomMoveNavigateOrigin();
    lastJoystickMoveX=dx;lastJoystickMoveY=dy;
    float adjustedX=dx*joystickAxisX,adjustedY=dy*joystickAxisY;
    float magnitude=(float)Math.hypot(adjustedX,adjustedY);
    if(magnitude<.0001f)return;
    recordTargetRecoveryMove(dx,dy,radius,duration);
    trackRepeatedJoystickHeading(adjustedX,adjustedY);
    float endX=clamp(stickX+adjustedX/magnitude*radius,2,w-2);
    float endY=clamp(stickY+adjustedY/magnitude*radius,2,h-2);
    Path drag=new Path();drag.moveTo(stickX,stickY);drag.lineTo(endX,endY);
    builder.addStroke(new GestureDescription.StrokeDescription(drag,0,Math.max(100,duration)));
  }

  private void addJoystickRecoveryArc(GestureDescription.Builder builder,float stickX,float stickY,float offsetX,float offsetY,float maxRadius,long duration,int w,int h,float side,float lateralRadius){
    lastJoystickMoveX=offsetX;lastJoystickMoveY=offsetY;
    float dx=offsetX*joystickAxisX,dy=offsetY*joystickAxisY,magnitude=(float)Math.hypot(dx,dy);
    if(magnitude<.5f)return;
    if(magnitude>maxRadius){float ratio=maxRadius/magnitude;dx*=ratio;dy*=ratio;magnitude=maxRadius;}
    float ux=dx/magnitude,uy=dy/magnitude;
    float endX=clamp(stickX+dx,2,w-2),endY=clamp(stickY+dy,2,h-2);
    float forward=Math.min(magnitude*.48f,maxRadius*.48f);
    float lateral=Math.min(lateralRadius,maxRadius*.30f);
    float controlX=clamp(stickX+ux*forward-uy*lateral*side,2,w-2);
    float controlY=clamp(stickY+uy*forward+ux*lateral*side,2,h-2);
    Path drag=new Path();drag.moveTo(stickX,stickY);drag.quadTo(controlX,controlY,endX,endY);
    builder.addStroke(new GestureDescription.StrokeDescription(drag,0,Math.max(100,duration)));
  }

  private void addJoystickOffset(GestureDescription.Builder builder,float stickX,float stickY,float offsetX,float offsetY,float maxRadius,long duration,int w,int h){
    captureRandomMoveNavigateOrigin();
    float adjustedX=offsetX*joystickAxisX,adjustedY=offsetY*joystickAxisY;
    float magnitude=(float)Math.hypot(adjustedX,adjustedY);
    if(magnitude<.5f)return;
    lastJoystickMoveX=offsetX;lastJoystickMoveY=offsetY;
    recordTargetRecoveryMove(offsetX,offsetY,Math.min(magnitude,maxRadius),duration);
    trackRepeatedJoystickHeading(adjustedX,adjustedY);
    if(magnitude>maxRadius){float ratio=maxRadius/magnitude;adjustedX*=ratio;adjustedY*=ratio;}
    float endX=clamp(stickX+adjustedX,2,w-2),endY=clamp(stickY+adjustedY,2,h-2);
    Path drag=new Path();drag.moveTo(stickX,stickY);drag.lineTo(endX,endY);
    builder.addStroke(new GestureDescription.StrokeDescription(drag,0,Math.max(100,duration)));
  }

  private void captureRandomMoveNavigateOrigin(){
    randomMoveStartNavigateValid=false;
    if(!prefs.getBoolean("randomMode",false)||!prefs.getBoolean("returnEnabled",false))return;
    long now=System.currentTimeMillis();
    if(!prefs.getBoolean("returnNavigateFound",false)||now-prefs.getLong("returnNavigateAt",0)>=1800)return;
    float left=miniPct("miniX","76"),top=miniPct("miniY","0");
    float width=Math.max(1f,miniPct("miniW","15.3")),height=Math.max(1f,miniPct("miniH","21"));
    randomMoveStartNavigateX=clamp((prefs.getFloat("returnNavigateX",50)-left)/width,0f,1f);
    randomMoveStartNavigateY=clamp((prefs.getFloat("returnNavigateY",50)-top)/height,0f,1f);
    randomMoveStartNavigateValid=true;
    if(prefs.getBoolean("minimapTargetReached",false))prefs.edit().putBoolean("minimapTargetReached",false).apply();
  }

  private void recordTargetRecoveryMove(float dx,float dy,float radius,long duration){
    if(!prefs.getBoolean("randomMode",false)||!prefs.getBoolean("returnEnabled",false)||lostTargetReturning)return;
    targetRecoveryMoves.add(new RandomStep(dx,dy,Math.max(dp(8),radius),0f,Math.max(180,duration)));
    if(targetRecoveryMoves.size()>80)targetRecoveryMoves.remove(0);
    pendingTargetRecoveryStep=true;
  }
  private void discardPendingTargetRecoveryMove(){
    if(!pendingTargetRecoveryStep)return;
    if(!targetRecoveryMoves.isEmpty())targetRecoveryMoves.remove(targetRecoveryMoves.size()-1);
    pendingTargetRecoveryStep=false;
  }
  private void addWaypointMove(GestureDescription.Builder builder,float dx,float dy,float distance,int w,int h){
    // Convert the player-to-waypoint X/Y difference from minimap coordinates to pixels.
    // Scale each axis by its calibrated minimap size so portrait and landscape maps point
    // toward the same visual direction. Recalculate on every capture before moving again.
    float mapLeft=miniPct("miniX","70")*w/100f,mapTop=miniPct("miniY","3")*h/100f;
    float mapWidth=Math.max(1f,miniPct("miniW","15.3")*w/100f),mapHeight=Math.max(1f,miniPct("miniH","21")*h/100f);
    float playerMapX=prefs.getFloat("playerX",.5f),playerMapY=prefs.getFloat("playerY",.5f);
    float targetMapX=playerMapX+dx,targetMapY=playerMapY+dy;
    float playerPixelX=mapLeft+playerMapX*mapWidth,playerPixelY=mapTop+playerMapY*mapHeight;
    float targetPixelX=mapLeft+targetMapX*mapWidth,targetPixelY=mapTop+targetMapY*mapHeight;
    float deltaX=targetPixelX-playerPixelX,deltaY=targetPixelY-playerPixelY;
    float pixelDistance=(float)Math.hypot(deltaX,deltaY);
    if(pixelDistance<.5f)return;
    float stickX=pct("stickX","28")*w/100f,stickY=pct("stickY","84")*h/100f;
    float stickRadius=Math.max(1f,pct("radius","8")*Math.min(w,h)/100f);
    long duration=distance<.08f?220:distance<.20f?340:460;
    addJoystickMove(builder,stickX,stickY,deltaX,deltaY,stickRadius,duration,w,h);
  }
  private void resetRandomTrailAtPlayer(){resetRandomTrailAtPlayer(prefs.getFloat("playerX",.5f),prefs.getFloat("playerY",.5f));}
  private void resetRandomTrailAtPlayer(float playerX,float playerY){randomStartX=randomMapX=playerX;randomStartY=randomMapY=playerY;prefs.edit().putFloat("macroOriginX",randomStartX).putFloat("macroOriginY",randomStartY).putBoolean("macroOriginReady",true).putString("randomTrail",String.format(java.util.Locale.US,"%.4f,%.4f",randomStartX,randomStartY)).apply();}
  private float mapViewX(float worldX,float width){float margin=Math.min(dp(11),Math.max(0,width*.5f));float origin=prefs.getBoolean("macroOriginReady",false)?prefs.getFloat("macroOriginX",.5f):prefs.getFloat("playerX",.5f);return clamp((worldX-origin+.5f)*width,margin,Math.max(margin,width-margin));}
  private float mapViewY(float worldY,float height){float margin=Math.min(dp(11),Math.max(0,height*.5f));float origin=prefs.getBoolean("macroOriginReady",false)?prefs.getFloat("macroOriginY",.5f):prefs.getFloat("playerY",.5f);return clamp((worldY-origin+.5f)*height,margin,Math.max(margin,height-margin));}
  private void recordRandomMove(float dx,float dy,float step){randomMapX=clamp(randomMapX+dx*step,.02f,.98f);randomMapY=clamp(randomMapY+dy*step,.02f,.98f);}
  private void drawRandomTrail(Canvas c,Paint p,float w,float h,float width){if(!prefs.getBoolean("randomMode",false))return;String raw=prefs.getString("randomTrail","");String[] points=raw.isEmpty()?new String[0]:raw.split(";");float lastX=-1,lastY=-1;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setColor(Color.MAGENTA);for(String point:points){String[] xy=point.split(",");if(xy.length!=2)continue;try{float x=mapViewX(Float.parseFloat(xy[0]),w),y=mapViewY(Float.parseFloat(xy[1]),h);if(lastX>=0)c.drawLine(lastX,lastY,x,y,p);lastX=x;lastY=y;}catch(Exception ignored){}}if(lastX>=0){p.setStyle(Paint.Style.FILL);c.drawCircle(lastX,lastY,width*1.8f,p);}p.setStyle(Paint.Style.FILL);}
  private static class RandomStep{final float dx,dy,joystickRadius,mapStep;final long duration;RandomStep(float dx,float dy,float joystickRadius,float mapStep,long duration){this.dx=dx;this.dy=dy;this.joystickRadius=joystickRadius;this.mapStep=mapStep;this.duration=duration;}}
  private boolean advanceWaypoint(List<Point> route,boolean loopRoute,boolean skipped,long now){
    if(route.isEmpty())return false;
    int previous=routeIndex;
    int next=previous+1;
    if(next>=route.size()){
      if(!loopRoute){
        prefs.edit().putBoolean("running",false).putString("botState",skipped?"ROUTE COMPLETE · WAYPOINT SKIPPED":"ROUTE COMPLETE").apply();
        return false;
      }
      next=0;
    }
    routeIndex=next;routeDirection=1;waypointPauseUntil=0;skillCountWaypointIndex=routeIndex;attacksAtWaypoint=0;progressWaypoint=routeIndex;bestWaypointDistance=Float.MAX_VALUE;waypointProgressAt=now;
    String state=skipped?"SKIPPING WAYPOINT "+(previous+1)+" · NEXT "+(routeIndex+1):routeIndex==0?"LOOPING TO WAYPOINT 1":"MOVING TO WAYPOINT "+(routeIndex+1);
    prefs.edit().putInt("currentWaypoint",routeIndex).putString("botState",state).apply();
    return true;
  }

  private void addScreenTap(GestureDescription.Builder b,float x,float y){Path tap=new Path();tap.moveTo(x,y);tap.lineTo(x+.1f,y+.1f);b.addStroke(new GestureDescription.StrokeDescription(tap,0,90));}
  private void addHold(GestureDescription.Builder b,String key,int i,int w,int h,long holdMs) {
    String legacyX="s"+i+"x",legacyY="s"+i+"y";
    float x=pct(key+"x",prefs.getString(legacyX,new String[]{"74","79","85","91","94","91"}[i]));
    float y=pct(key+"y",prefs.getString(legacyY,new String[]{"88","77","72","77","85","92"}[i]));
    // Picker values are percentages of the full physical display. Keep action
    // gesture coordinates in that same coordinate space, including edge buttons.
    int[] screen=realScreenSize();w=screen[0];h=screen[1];
    float px=clamp(x*(w-1)/100f,0,w-1),py=clamp(y*(h-1)/100f,0,h-1);
    Path hold=new Path();hold.moveTo(px,py);hold.lineTo(px+.1f,py+.1f);
    b.addStroke(new GestureDescription.StrokeDescription(hold,0,holdMs));
  }
  private void addTap(GestureDescription.Builder b,String key,int i,boolean attack,int w,int h) {
    String xKey=key+"x",yKey=key+"y";
    String legacyX=attack?"s"+i+"x":"s"+(i+6)+"x", legacyY=attack?"s"+i+"y":"s"+(i+6)+"y";
    float x=pct(xKey,prefs.getString(legacyX, attack?new String[]{"74","79","85","91","94","91"}[i]:new String[]{"85","78","72","94","88","82"}[i]));
    float y=pct(yKey,prefs.getString(legacyY, attack?new String[]{"88","77","72","77","85","92"}[i]:new String[]{"94","94","80","88","82","89"}[i]));
    // Match the full-screen percentage coordinate system used by the picker.
    int[] screen=realScreenSize();w=screen[0];h=screen[1];
    float px=clamp(x*(w-1)/100f,0,w-1), py=clamp(y*(h-1)/100f,0,h-1);
    Path tap=new Path(); tap.moveTo(px,py); tap.lineTo(px+.1f,py+.1f);
    b.addStroke(new GestureDescription.StrokeDescription(tap,0,70));
  }
  private void updatePicker() {
    String wanted=prefs.getString("picker", "");
    if(wanted.equals(lastPicker)) return;
    removePicker(); lastPicker=wanted;
    if(wanted.isEmpty()) return;
    picker=new Picker(wanted); WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);
    int size=dp(wanted.equals("playerMinimapAnchor")?32:96);
    int[] screen=realScreenSize();int w=screen[0],h=screen[1];
    float miniLeft=miniPct("miniX","76"),miniTop=miniPct("miniY","0"),miniWidth=miniPct("miniW","15.3"),miniHeight=miniPct("miniH","21");
    WindowManager.LayoutParams lp;
    if(wanted.equals("minimapBox")){lp=new WindowManager.LayoutParams(Math.max(1,Math.round(miniWidth*w/100f)),Math.max(1,Math.round(miniHeight*h/100f)),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT);lp.x=Math.round(miniLeft*w/100f);lp.y=Math.round(miniTop*h/100f);}
    else{lp=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT);String xKey=pickerKey(wanted,true),yKey=pickerKey(wanted,false);float pickerX=wanted.equals("playerScreenAnchor")?prefs.getFloat("returnPlayerScreenX",50f):wanted.equals("playerMinimapAnchor")?miniLeft+prefs.getFloat("returnPlayerAnchorX",.5f)*miniWidth:pct(xKey,"50"),pickerY=wanted.equals("playerScreenAnchor")?prefs.getFloat("returnPlayerScreenY",50f):wanted.equals("playerMinimapAnchor")?miniTop+prefs.getFloat("returnPlayerAnchorY",.5f)*miniHeight:pct(yKey,"50");lp.x=(int)clamp((int)(pickerX*w/100f)-size/2,-size/2,Math.max(-size/2,w-size/2));lp.y=(int)clamp((int)(pickerY*h/100f)-size/2,-size/2,Math.max(-size/2,h-size/2));}
    lp.gravity=Gravity.TOP|Gravity.LEFT;
    try { wm.addView(picker,lp); } catch(Exception error){ picker=null; lastPicker=""; prefs.edit().putString("botState","ENABLE ACCESSIBILITY SERVICE TO SHOW PLAYER +").apply(); }
  }
  private int[] realScreenSize(){DisplayMetrics metrics=new DisplayMetrics();Display display=((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay();display.getRealMetrics(metrics);return new int[]{metrics.widthPixels,metrics.heightPixels};}
  private String pickerKey(String target,boolean x){if(target.equals("stick"))return x?"stickX":"stickY";return target+(x?"x":"y");}
  private void removePicker(){ if(picker!=null){try{((WindowManager)getSystemService(WINDOW_SERVICE)).removeView(picker);}catch(Exception ignored){} picker=null;} }
  private void updateMainTab(){if(prefs==null)return;if(prefs.getBoolean("mainMinimized",false))ensureMainTab();else removeMainTab();}
  private void ensureMainTab(){if(mainTab!=null)return;TextView tab=new TextView(this);tab.setText("Main");tab.setContentDescription("Open main settings window");tab.setTextColor(Color.WHITE);tab.setTextSize(12);tab.setGravity(Gravity.CENTER);tab.setBackgroundColor(Color.rgb(32,74,124));tab.setOnClickListener(v->{prefs.edit().putBoolean("mainMinimized",false).apply();removeMainTab();Intent i=new Intent(this,MainActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);});mainTab=tab;miniWm=(WindowManager)getSystemService(WINDOW_SERVICE);WindowManager.LayoutParams lp=new WindowManager.LayoutParams(dp(54),dp(76),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;int sh=getResources().getDisplayMetrics().heightPixels;lp.x=0;lp.y=Math.max(0,sh/2-dp(38));try{miniWm.addView(mainTab,lp);}catch(Exception ignored){mainTab=null;}}
  private void removeMainTab(){if(mainTab!=null){try{miniWm.removeView(mainTab);}catch(Exception ignored){}mainTab=null;}}
  private void updateMinimapOutline(){
    if(!prefs.getBoolean("running",false)&&!prefs.getBoolean("mapTracking",false)){removeMinimapOutline();return;}
    if(minimapOutline==null){
      minimapOutline=new View(this){
        private final Paint outline=new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas canvas){
          super.onDraw(canvas);
          float sw=getWidth(),sh=getHeight();
          if(!prefs.getBoolean("running",false)&&!prefs.getBoolean("mapTracking",false))return;
          float left=miniPct("miniX","76")*sw/100f,top=miniPct("miniY","0")*sh/100f;
          float right=left+miniPct("miniW","15.3")*sw/100f,bottom=top+miniPct("miniH","21")*sh/100f;
          outline.setStyle(Paint.Style.STROKE);outline.setStrokeWidth(dp(3));outline.setColor(Color.rgb(150,255,110));
          canvas.drawRect(left,top,right,bottom,outline);
          long now=System.currentTimeMillis();
          boolean targetFresh=(prefs.getBoolean("returnTargetFound",false)&&now-prefs.getLong("returnTargetAt",0)<1800)||(minimapReturning&&prefs.getLong("returnTargetAt",0)>0);
          boolean navigateFresh=prefs.getBoolean("returnNavigateFound",false)&&now-prefs.getLong("returnNavigateAt",0)<1800;
          float tx=prefs.getFloat("returnTargetX",-1)*sw/100f,ty=prefs.getFloat("returnTargetY",-1)*sh/100f;
          float nx=prefs.getFloat("returnNavigateX",-1)*sw/100f,ny=prefs.getFloat("returnNavigateY",-1)*sh/100f;
          outline.setStyle(Paint.Style.STROKE);outline.setStrokeCap(Paint.Cap.ROUND);outline.setStrokeJoin(Paint.Join.ROUND);
          boolean playerMinimapAnchorSet=prefs.getBoolean("returnPlayerAnchorSet",false);
          float playerMinimapX=left+clamp(prefs.getFloat("returnPlayerAnchorX",.5f),0f,1f)*(right-left),playerMinimapY=top+clamp(prefs.getFloat("returnPlayerAnchorY",.5f),0f,1f)*(bottom-top);
          // Keep the calibration picker independent: only hide the persistent
          // projected markers and connecting line while the bot is running.
          if(!prefs.getBoolean("running",false)){
            if(targetFresh&&playerMinimapAnchorSet){outline.setColor(Color.rgb(190,70,255));outline.setStrokeWidth(dp(2));canvas.drawLine(playerMinimapX,playerMinimapY,tx,ty,outline);}
            if(targetFresh)drawMinimapMarker(canvas,tx,ty,Color.rgb(70,160,255),outline);
            if(playerMinimapAnchorSet)drawMinimapMarker(canvas,playerMinimapX,playerMinimapY,Color.YELLOW,outline);
          }
        }
      };
      minimapOutline.setWillNotDraw(false);WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);int[] displaySize=realScreenSize();WindowManager.LayoutParams lp=new WindowManager.LayoutParams(displaySize[0],displaySize[1],WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;try{wm.addView(minimapOutline,lp);}catch(Exception ignored){minimapOutline=null;return;}
    } else minimapOutline.invalidate();
  }
  private void drawMinimapMarker(Canvas canvas,float x,float y,int color,Paint paint){
    float arm=dp(8);paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.SQUARE);paint.setStrokeWidth(dp(4));paint.setColor(Color.BLACK);
    canvas.drawLine(x-arm,y,x+arm,y,paint);canvas.drawLine(x,y-arm,x,y+arm,paint);
    paint.setStrokeWidth(dp(2));paint.setColor(color);canvas.drawLine(x-arm,y,x+arm,y,paint);canvas.drawLine(x,y-arm,x,y+arm,paint);
  }
  private void drawPlayerAnchorX(Canvas canvas,float x,float y,Paint paint){
    float arm=dp(9);paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.SQUARE);paint.setStrokeWidth(dp(4));paint.setColor(Color.BLACK);
    canvas.drawLine(x-arm,y-arm,x+arm,y+arm,paint);canvas.drawLine(x-arm,y+arm,x+arm,y-arm,paint);
    paint.setStrokeWidth(dp(2));paint.setColor(Color.YELLOW);canvas.drawLine(x-arm,y-arm,x+arm,y+arm,paint);canvas.drawLine(x-arm,y+arm,x+arm,y-arm,paint);
  }
  private void refreshMinimapOverlay(){
    if(minimapOutline==null)return;
    WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);
    try{WindowManager.LayoutParams lp=(WindowManager.LayoutParams)minimapOutline.getLayoutParams();int[] displaySize=realScreenSize();lp.width=displaySize[0];lp.height=displaySize[1];lp.gravity=Gravity.TOP|Gravity.LEFT;wm.updateViewLayout(minimapOutline,lp);minimapOutline.invalidate();}
    catch(Exception e){removeMinimapOutline();updateMinimapOutline();}
  }
  private void removeMinimapOutline(){if(minimapOutline!=null){try{((WindowManager)getSystemService(WINDOW_SERVICE)).removeView(minimapOutline);}catch(Exception ignored){}minimapOutline=null;}}
  private void updateMiniWindow(){
    if(prefs.getBoolean("miniHiddenByUser",false)){removeMiniWindow();removeMiniTab();prefs.edit().putBoolean("routeWindowVisible",false).apply();return;}
    if(miniMinimized){removeMiniWindow();ensureMiniTab();prefs.edit().putBoolean("routeWindowVisible",false).apply();return;}
    removeMiniTab();
    if(miniWindow==null){
      miniMapView=new MiniMapView(); LinearLayout panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(8),dp(6),dp(8),dp(8)); panel.setBackgroundColor(Color.rgb(18,26,34));
      LinearLayout header=new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); TextView title=new TextView(this); title.setText("ROUTE"); title.setContentDescription("Drag to move mini map"); title.setTextColor(Color.WHITE); title.setTextSize(13); title.setGravity(Gravity.CENTER_VERTICAL); header.addView(title,new LinearLayout.LayoutParams(0,dp(42),1));
      final float[] dragStart={0,0}; final int[] windowStart={0,0}; title.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN){WindowManager.LayoutParams q=(WindowManager.LayoutParams)miniWindow.getLayoutParams();dragStart[0]=e.getRawX();dragStart[1]=e.getRawY();windowStart[0]=q.x;windowStart[1]=q.y;return true;}if(e.getAction()==MotionEvent.ACTION_MOVE){WindowManager.LayoutParams q=(WindowManager.LayoutParams)miniWindow.getLayoutParams();int sw=getResources().getDisplayMetrics().widthPixels,sh=getResources().getDisplayMetrics().heightPixels;q.x=(int)clamp(windowStart[0]+e.getRawX()-dragStart[0],0,Math.max(0,sw-miniWindow.getWidth()));q.y=(int)clamp(windowStart[1]+e.getRawY()-dragStart[1],0,Math.max(0,sh-miniWindow.getHeight()));miniWindowX=q.x;miniWindowY=q.y;try{miniWm.updateViewLayout(miniWindow,q);}catch(Exception ignored){}return true;}return e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL;});
      Button minimize=new Button(this); minimize.setText("_"); minimize.setTextSize(9); minimize.setAllCaps(false); minimize.setOnClickListener(v->{WindowManager.LayoutParams q=(WindowManager.LayoutParams)miniWindow.getLayoutParams();miniWindowX=q.x;miniWindowY=q.y;miniMinimized=true;removeMiniWindow();ensureMiniTab();}); header.addView(minimize,new LinearLayout.LayoutParams(dp(42),dp(42)));
      Button close=new Button(this); close.setText("X"); close.setTextSize(9); close.setAllCaps(false); close.setOnClickListener(v->closeMiniAndReturnMain()); header.addView(close,new LinearLayout.LayoutParams(dp(42),dp(42))); panel.addView(header);
      LinearLayout actionsRow=new LinearLayout(this); Button open=new Button(this); open.setText("MAIN"); open.setTextSize(9); open.setAllCaps(false); open.setOnClickListener(v->closeMiniAndReturnMain()); actionsRow.addView(open,new LinearLayout.LayoutParams(0,dp(40),1));
      Button start=new Button(this); start.setText("START"); start.setTextSize(9); start.setAllCaps(false); start.setOnClickListener(v->{if(!prefs.getBoolean("running",false))launchMainToStartBot();}); miniStartButton=start; actionsRow.addView(start,new LinearLayout.LayoutParams(0,dp(40),1));
      Button stop=new Button(this); stop.setText("STOP"); stop.setTextSize(9); stop.setAllCaps(false); stop.setOnClickListener(v->{stopBotKeepRoute();}); actionsRow.addView(stop,new LinearLayout.LayoutParams(0,dp(40),1)); panel.addView(actionsRow);
      miniMapView.setBackgroundColor(Color.rgb(20,30,37)); panel.addView(miniMapView,new LinearLayout.LayoutParams(-1,dp(190)));
      miniState=new TextView(this); miniState.setTextColor(Color.WHITE); miniState.setTextSize(12); panel.addView(miniState);
      miniActions=new TextView(this); miniActions.setTextColor(Color.rgb(255,235,100)); miniActions.setTextSize(12); panel.addView(miniActions);
      miniTargetStatus=new TextView(this); miniTargetStatus.setTextColor(Color.rgb(110,255,170)); miniTargetStatus.setTextSize(12); miniTargetStatus.setTypeface(null,android.graphics.Typeface.BOLD); miniTargetStatus.setVisibility(View.GONE); panel.addView(miniTargetStatus);
      miniWindow=panel; miniWm=(WindowManager)getSystemService(WINDOW_SERVICE);
      WindowManager.LayoutParams lp=new WindowManager.LayoutParams(dp(260),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
      lp.gravity=Gravity.TOP|Gravity.LEFT;lp.x=miniWindowX<0?dp(12):miniWindowX;lp.y=miniWindowY<0?dp(70):miniWindowY;miniWindowX=lp.x;miniWindowY=lp.y;try{miniWm.addView(miniWindow,lp);}catch(Exception e){miniWindow=null;miniMapView=null;miniState=null;miniActions=null;miniTargetStatus=null;return;}
    }
    prefs.edit().putBoolean("routeWindowVisible",miniWindow!=null).apply();
    miniState.setText(prefs.getString("botState","BOT RUNNING"));
    boolean targetReached=prefs.getBoolean("minimapTargetReached",false);miniTargetStatus.setText(targetReached?"MINIMAP TARGET REACHED":"");miniTargetStatus.setVisibility(targetReached?View.VISIBLE:View.GONE);
    if(miniStartButton!=null)miniStartButton.setEnabled(!prefs.getBoolean("running",false));
    StringBuilder actions=new StringBuilder();for(int i=0;i<6;i++)if(prefs.getBoolean("a"+i+"active",false)){if(actions.length()>0)actions.append("  ");actions.append("SKILL ").append(i+1);}
    String last=prefs.getString("lastAction","");if(!last.isEmpty()&&System.currentTimeMillis()-prefs.getLong("lastActionAt",0)<1200){if(actions.length()>0)actions.append("  ");actions.append(last);}
    miniActions.setText(actions.length()==0?"Skills: idle":"USING: "+actions);miniMapView.invalidate();
  }
  private void launchMainToStartBot(){prefs.edit().putBoolean("miniHiddenByUser",true).apply();miniMinimized=false;removeMiniWindow();removeMiniTab();Intent i=new Intent(this,MainActivity.class).putExtra("start_bot",true);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);}
  private void closeMiniAndReturnMain(){stopBotKeepMini();prefs.edit().putBoolean("miniHiddenByUser",true).putBoolean("routeWindowVisible",false).putBoolean("mainMinimized",false).apply();miniMinimized=false;removeMiniWindow();removeMiniTab();removeMainTab();Intent i=new Intent(this,MainActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);}
  private void ensureMiniTab(){if(miniTab!=null)return;TextView tab=new TextView(this);tab.setText("Bot");tab.setTextColor(Color.WHITE);tab.setTextSize(12);tab.setGravity(Gravity.CENTER);tab.setBackgroundColor(Color.rgb(25,130,115));tab.setOnClickListener(v->{miniMinimized=false;removeMiniTab();updateMiniWindow();});miniTab=tab;miniWm=(WindowManager)getSystemService(WINDOW_SERVICE);WindowManager.LayoutParams lp=new WindowManager.LayoutParams(dp(48),dp(96),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;int sw=getResources().getDisplayMetrics().widthPixels,sh=getResources().getDisplayMetrics().heightPixels;lp.x=Math.max(0,sw-dp(48));lp.y=Math.max(0,sh/2-dp(48));try{miniWm.addView(miniTab,lp);}catch(Exception ignored){miniTab=null;}}
  private void removeMiniTab(){if(miniTab!=null){try{miniWm.removeView(miniTab);}catch(Exception ignored){}miniTab=null;}}
  private void removeMiniWindow(){if(miniWindow!=null){try{miniWm.removeView(miniWindow);}catch(Exception ignored){}miniWindow=null;miniMapView=null;miniState=null;miniActions=null;miniTargetStatus=null;miniStartButton=null;}if(prefs!=null)prefs.edit().putBoolean("routeWindowVisible",false).apply();}
  private class MiniMapView extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private Bitmap mapBitmap;
    private String loadedMap="";
    private float smoothPlayerX=Float.NaN,smoothPlayerY=Float.NaN,rawPlayerX=Float.NaN,rawPlayerY=Float.NaN,smoothVelocityX=0,smoothVelocityY=0;private long smoothPlayerAt=0,smoothNavigateSampleAt=0;private String smoothPlayerMap="";private boolean playerSmoothing=false;
    MiniMapView(){super(MacroAccessibilityService.this);setMap(prefs.getString("macroMap","Sw-Moonlit"));}
    private void setMap(String name){
      if(name.equals(loadedMap))return;
      loadedMap=name;
      String file="maps/sw-moonlit.jpg";
      if("Sw-Glade".equals(name))file="maps/sw-glade.jpg";
      else if("Sw-Wicker".equals(name))file="maps/sw-wicker.jpg";
      try(java.io.InputStream in=getAssets().open(file)){mapBitmap=BitmapFactory.decodeStream(in);}
      catch(Exception ignored){mapBitmap=null;}
    }
    private String calibrationKey(String suffix){return "macroPlayer"+suffix+"_"+prefs.getString("macroMap","Sw-Moonlit");}
    private boolean navigateFresh(){long now=System.currentTimeMillis();return prefs.getBoolean("returnNavigateFound",false)&&now-prefs.getLong("returnReferenceScanAt",0)<1800&&now-prefs.getLong("returnNavigateAt",0)<1800;}
    private boolean playerPointVisible(){return true;}
    private float[] playerMapPosition(){
      float x=prefs.getFloat(calibrationKey("MapX"),.5f),y=prefs.getFloat(calibrationKey("MapY"),.5f);
      if(playerPointVisible()){
        float left=miniPct("miniX","76"),top=miniPct("miniY","0"),width=Math.max(0.1f,miniPct("miniW","15.3")),height=Math.max(0.1f,miniPct("miniH","21"));
        float navX=clamp((prefs.getFloat("returnNavigateX",50)-left)/width,0f,1f),navY=clamp((prefs.getFloat("returnNavigateY",50)-top)/height,0f,1f);
        float scaleX=prefs.getFloat(calibrationKey("ScaleX"),1f),scaleY=prefs.getFloat(calibrationKey("ScaleY"),1f);x-=(navX-prefs.getFloat(calibrationKey("NavX"),.5f))*scaleX;y-=(navY-prefs.getFloat(calibrationKey("NavY"),.5f))*scaleY;
      }
      return new float[]{clamp(x,0f,1f),clamp(y,0f,1f)};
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
    private void drawWaypointTrail(Canvas c,float w,float h,float stroke){
      if(prefs.getBoolean("randomMode",false))return;
      String raw=prefs.getString("waypointTrail","");if(raw.isEmpty())return;
      float lastX=-1,lastY=-1;paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(stroke);paint.setColor(Color.rgb(60,225,255));
      for(String point:raw.split(";")){String[]xy=point.split(",");if(xy.length!=2)continue;try{float x=mapViewX(Float.parseFloat(xy[0]),w),y=mapViewY(Float.parseFloat(xy[1]),h);if(lastX>=0)c.drawLine(lastX,lastY,x,y,paint);lastX=x;lastY=y;}catch(Exception ignored){}}
      if(lastX>=0){paint.setStyle(Paint.Style.FILL);c.drawCircle(lastX,lastY,stroke*1.8f,paint);}paint.setStyle(Paint.Style.FILL);
    }
    private void drawMonsterLocations(Canvas c,float w,float h){if(!prefs.getBoolean("learnMap",true))return;String raw=prefs.getString(learningKey("monsters"),"");if(raw.isEmpty())return;paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(Color.rgb(255,145,35));for(String item:raw.split(";")){String[]xy=item.split(",");if(xy.length!=2)continue;try{float x=mapViewX(Float.parseFloat(xy[0]),w),y=mapViewY(Float.parseFloat(xy[1]),h);c.drawCircle(x,y,dp(7),paint);paint.setStyle(Paint.Style.FILL);c.drawCircle(x,y,dp(2),paint);paint.setStyle(Paint.Style.STROKE);}catch(Exception ignored){}}paint.setStyle(Paint.Style.FILL);}
    @Override protected void onDraw(Canvas c){
      super.onDraw(c);float w=getWidth(),h=getHeight();
      String selected=prefs.getString("macroMap","Sw-Moonlit");if(!selected.equals(loadedMap))setMap(selected);
      if(mapBitmap!=null){paint.setStyle(Paint.Style.FILL);paint.setAlpha(255);paint.setColor(Color.WHITE);c.drawBitmap(mapBitmap,null,new android.graphics.RectF(0,0,w,h),paint);paint.setColor(Color.argb(42,0,0,0));c.drawRect(0,0,w,h,paint);}
      else{paint.setStyle(Paint.Style.FILL);paint.setColor(Color.rgb(20,30,37));c.drawRect(0,0,w,h,paint);}
      paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1));paint.setColor(Color.rgb(44,62,72));for(int n=1;n<10;n++){c.drawLine(w*n/10f,0,w*n/10f,h,paint);c.drawLine(0,h*n/10f,w,h*n/10f,paint);}paint.setStyle(Paint.Style.FILL);
      drawRandomTrail(c,paint,w,h,dp(3));drawWaypointTrail(c,w,h,dp(3));drawMonsterLocations(c,w,h);
      String raw=prefs.getString("waypoints","");String[]pts=raw.isEmpty()?new String[0]:raw.split(";");int index=0,active=prefs.getInt("currentWaypoint",-1);float lastX=-1,lastY=-1;
      for(String point:pts){String[]xy=point.split(",");if(xy.length!=2)continue;try{float x=mapViewX(Float.parseFloat(xy[0]),w),y=mapViewY(Float.parseFloat(xy[1]),h);if(lastX>=0){paint.setStyle(Paint.Style.STROKE);paint.setColor(prefs.getBoolean("running",false)?Color.rgb(55,235,190):Color.rgb(73,198,166));paint.setStrokeWidth(prefs.getBoolean("running",false)?dp(3):dp(2));c.drawLine(lastX,lastY,x,y,paint);}paint.setStyle(Paint.Style.FILL);paint.setColor(index==active&&prefs.getBoolean("running",false)?Color.YELLOW:index==0?Color.rgb(105,168,255):Color.rgb(245,168,75));c.drawCircle(x,y,dp(8),paint);paint.setColor(Color.BLACK);paint.setTextSize(dp(10));c.drawText(String.valueOf(index+1),x-dp(3),y+dp(3),paint);lastX=x;lastY=y;index++;}catch(Exception ignored){}}
      float[]targetPlayer=playerMapPosition();float[]player=smoothPlayerMapPosition(targetPlayer[0],targetPlayer[1],prefs.getLong("returnNavigateAt",0));float playerX=player[0]*w,playerY=player[1]*h;
      if(playerPointVisible()){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(Color.WHITE);c.drawCircle(playerX,playerY,dp(10),paint);paint.setStyle(Paint.Style.FILL);paint.setColor(Color.CYAN);c.drawCircle(playerX,playerY,dp(6),paint);paint.setColor(Color.WHITE);paint.setTextSize(dp(10));paint.setTextAlign(Paint.Align.CENTER);c.drawText("PLAYER",playerX,playerY+dp(22),paint);paint.setTextAlign(Paint.Align.LEFT);}
    }
  }
  private int systemAccentColor(){TypedValue value=new TypedValue();return getTheme().resolveAttribute(android.R.attr.colorAccent,value,true)?value.data:Color.CYAN;}
  private void clearSkillIndicators(){SharedPreferences.Editor e=prefs.edit();for(int i=0;i<6;i++)e.putBoolean("a"+i+"active",false);e.apply();}
  private void resetTimers(){for(int i=0;i<6;i++)attackInitialized[i]=false;for(int i=0;i<6;i++)otherInitialized[i]=false;attackSequenceIndex=0;otherSequenceIndex=0;}
  private void stopBotKeepRoute(){if(prefs!=null)prefs.edit().putBoolean("running",false).putBoolean("mapTracking",false).putBoolean("returnNavigateFound",false).putString("botState","BOT STOPPED").putString("returnFlow","").putBoolean("returnTargetFound",false).putBoolean("miniHiddenByUser",false).putBoolean("routeWindowVisible",true).putLong("returnNextAt",0).putInt("currentWaypoint",-1).apply();stopService(new Intent(this,CaptureService.class));removeMinimapOutline();wasRunning=false;busy=false;handler.removeCallbacks(tick);clearSkillIndicators();removePicker();if(miniWindow!=null&&miniState!=null){miniState.setText("BOT STOPPED");miniActions.setText("Skills: idle");if(miniMapView!=null)miniMapView.invalidate();}handler.postDelayed(tick,350);}
  private void stopBotKeepMini(){if(prefs!=null)prefs.edit().putBoolean("running",false).putBoolean("mapTracking",false).putBoolean("returnNavigateFound",false).putString("botState","BOT STOPPED").putString("returnFlow","").putBoolean("returnTargetFound",false).putBoolean("miniHiddenByUser",true).putBoolean("routeWindowVisible",false).putLong("returnNextAt",0).putInt("currentWaypoint",-1).apply();stopService(new Intent(this,CaptureService.class));removeMinimapOutline();wasRunning=false;busy=false;handler.removeCallbacks(tick);clearSkillIndicators();removePicker();if(miniWindow!=null){miniState.setText("BOT STOPPED");miniActions.setText("Skills: idle");miniMapView.invalidate();}if(miniTab instanceof TextView)((TextView)miniTab).setText("Bot");handler.postDelayed(tick,350);}
  private void stopMacro(){removeMinimapOutline();if(prefs!=null)prefs.edit().putBoolean("running",false).putBoolean("mapTracking",false).putBoolean("miniHiddenByUser",true).putBoolean("routeWindowVisible",false).putBoolean("returnNavigateFound",false).putString("botState","BOT STOPPED").putString("returnFlow","").putBoolean("returnTargetFound",false).putLong("returnNextAt",0).apply();stopService(new Intent(this,CaptureService.class));wasRunning=false;busy=false;handler.removeCallbacks(tick);removePicker();removeMiniWindow();removeMiniTab();removeMainTab();}
  private int nextSequenceAction(boolean attack,long now,boolean enemy){
    int count=6;
    int start=attack?attackSequenceIndex:otherSequenceIndex;
    for(int step=0;step<count;step++){
      int i=(start+step)%count;
      String key=(attack?"a":"o")+i;
      // Keep potion automation available, but do not fire passive/combat actions
      // while no monster is currently detected.
      if(!attack&&i>0&&!enemy)continue;
      if(!prefs.getBoolean(key+"on",false))continue;
      boolean[] initialized=attack?attackInitialized:otherInitialized;
      long[] due=attack?nextAttack:nextOther;
      if(!initialized[i]){due[i]=now+(long)delay(key);initialized[i]=true;}
      if(now>=due[i])return i;
    }
    return -1;
  }
  private float delay(String key){return Math.max(0,parse(prefs.getString(key+"delay","0"),0))*1000f;}
  private long interval(String key,float fallback){return (long)(Math.max(.25f,parse(prefs.getString(key+"interval",String.valueOf(fallback)),fallback))*1000);}
  private float pct(String key,String fallback){return parse(prefs.getString(key,fallback),parse(fallback,50));}
  private float parse(String s,float fallback){try{return Float.parseFloat(s);}catch(Exception e){return fallback;}}
  private float clamp(float x,float a,float b){return Math.max(a,Math.min(b,x));}
  private List<Point> parsePoints(String raw){List<Point> out=new ArrayList<>();for(String s:raw.split(";")){String[]xy=s.trim().split(",");if(xy.length!=2)continue;try{out.add(new Point(Float.parseFloat(xy[0]),Float.parseFloat(xy[1])));}catch(Exception ignored){}}return out;}
  @Override public void onDestroy(){handler.removeCallbacks(tick);if(mainTabReceiver!=null){try{unregisterReceiver(mainTabReceiver);}catch(Exception ignored){}mainTabReceiver=null;}removePicker();removeMinimapOutline();removeMiniWindow();removeMiniTab();removeMainTab();super.onDestroy();}
  private static class Point{final float x,y;Point(float x,float y){this.x=x;this.y=y;}}
  private int enabledAttackSkillMask(){int mask=0;for(int i=0;i<6;i++)if(prefs.getBoolean("a"+i+"on",false))mask|=1<<i;return mask;}
  private float[] chooseRadiusSafeRandomMove(float targetDx,float targetDy,float radius,float requestedStep,float playerX,float playerY){
    // Choose a randomized lateral heading around the target direction. This breaks
    // repeated forward pushes into an obstacle while keeping the detour bounded.
    float targetAngle=(float)Math.atan2(targetDy,targetDx);
    float[] xs=new float[8],ys=new float[8],ratios=new float[8];int[]dirs=new int[8];int count=0;
    int first=movementRandom.nextInt(8);
    for(int n=0;n<8;n++){
      int dir=(first+n)%8;
      float side=(dir%2==0?1f:-1f);
      float spread=(float)Math.toRadians(62+movementRandom.nextInt(59));
      float mapAngle=targetAngle+side*spread;
      float commandAngle=mapAngle+minimapSteeringRotation;
      float dx=(float)Math.cos(commandAngle)/Math.max(.1f,joystickAxisX);
      float dy=(float)Math.sin(commandAngle)/Math.max(.1f,joystickAxisY);
      float length=(float)Math.hypot(dx*joystickAxisX,dy*joystickAxisY);dx/=length;dy/=length;
      // Bias away from the screen edge without changing the radius calculation.
      if(playerX<.12f&&dx*joystickAxisX<0)continue;
      if(playerX>.88f&&dx*joystickAxisX>0)continue;
      if(playerY<.12f&&dy*joystickAxisY<0)continue;
      if(playerY>.88f&&dy*joystickAxisY>0)continue;
      float safe=maxMoveInsideReturnRadius(targetDx,targetDy,dx,dy,radius);
      float ratio=Math.min(.65f,safe*.60f/Math.max(1f,requestedStep));
      if(ratio>=.20f){xs[count]=dx;ys[count]=dy;ratios[count]=ratio;dirs[count]=dir;count++;}
    }
    if(count==0)return null;int pick=movementRandom.nextInt(count);return new float[]{xs[pick],ys[pick],ratios[pick],dirs[pick]};
  }
  private float cosineRotation(){return (float)Math.cos(minimapSteeringRotation);}
  private float sineRotation(){return (float)Math.sin(minimapSteeringRotation);}
  private float maxMoveInsideReturnRadius(float targetDx,float targetDy,float moveX,float moveY,float radius){
    float commandX=moveX*joystickAxisX,commandY=moveY*joystickAxisY;
    float angle=(float)Math.atan2(commandY,commandX)-minimapSteeringRotation;
    float ux=(float)Math.cos(angle),uy=(float)Math.sin(angle);
    float dot=targetDx*ux+targetDy*uy;
    float discriminant=dot*dot-(targetDx*targetDx+targetDy*targetDy-radius*radius);
    return discriminant<0?0f:Math.max(0f,dot+(float)Math.sqrt(discriminant));
  }
  private int displayRotation(){try{return ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRotation();}catch(Exception ignored){return Surface.ROTATION_0;}}
  private boolean isReverseLandscape(){int rotation=displayRotation();return rotation==Surface.ROTATION_90||rotation==Surface.ROTATION_270;}
  private float miniPct(String key,String fallback){int rotation=displayRotation();String orientedKey=key+"_rot"+rotation;if(prefs.contains(orientedKey))return prefs.getFloat(orientedKey,parse(fallback,50));if(isReverseLandscape()){if(key.equals("miniX"))return 76.5f;if(key.equals("miniY"))return 0f;if(key.equals("miniW"))return 15.7f;if(key.equals("miniH"))return 23f;}return pct(key,fallback);}
  private int dp(float value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
  private class Picker extends View {
    float downX,downY; int originX,originY; final String target; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    Picker(String target){super(MacroAccessibilityService.this);this.target=target;setOnTouchListener((v,e)->{
      WindowManager.LayoutParams lp=(WindowManager.LayoutParams)getLayoutParams(); WindowManager wm=(WindowManager)getSystemService(WINDOW_SERVICE);
      if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();originX=lp.x;originY=lp.y;return true;}
      if(e.getAction()==MotionEvent.ACTION_MOVE){int[] screen=realScreenSize();int w=screen[0],h=screen[1];if(target.equals("minimapBox")){lp.x=Math.round(clamp(originX+e.getRawX()-downX,0,Math.max(0,w-getWidth())));lp.y=Math.round(clamp(originY+e.getRawY()-downY,0,Math.max(0,h-getHeight())));}else{float cx=clamp(originX+e.getRawX()-downX+getWidth()/2f,0,Math.max(0,w-1)),cy=clamp(originY+e.getRawY()-downY+getHeight()/2f,0,Math.max(0,h-1));lp.x=Math.round(cx-getWidth()/2f);lp.y=Math.round(cy-getHeight()/2f);}try{wm.updateViewLayout(this,lp);}catch(Exception ignored){}return true;}
      if(e.getAction()==MotionEvent.ACTION_UP){int[] screen=realScreenSize();int w=screen[0],h=screen[1];if(target.equals("minimapBox")){WindowManager.LayoutParams box=(WindowManager.LayoutParams)getLayoutParams();int rotation=displayRotation();float left=clamp(box.x*100f/Math.max(1,w),0,100),top=clamp(box.y*100f/Math.max(1,h),0,100),width=getWidth()*100f/Math.max(1,w),height=getHeight()*100f/Math.max(1,h);prefs.edit().putFloat("miniX_rot"+rotation,left).putFloat("miniY_rot"+rotation,top).putFloat("miniW_rot"+rotation,width).putFloat("miniH_rot"+rotation,height).putInt("miniBoxCalibratedRotation",rotation).putString("miniBoxOrientation",rotation==Surface.ROTATION_90?"landscape_left":rotation==Surface.ROTATION_270?"landscape_right":rotation==Surface.ROTATION_180?"portrait_upside_down":"portrait").putString("picker","").apply();lastPicker="";removePicker();return true;}int[] location=new int[2];getLocationOnScreen(location);float centerX=location[0]+getWidth()/2f,centerY=location[1]+getHeight()/2f;float x=clamp(centerX*100f/Math.max(1,w-1),0,100),y=clamp(centerY*100f/Math.max(1,h-1),0,100);if(target.equals("playerScreenAnchor")){prefs.edit().putFloat("returnPlayerScreenX",x).putFloat("returnPlayerScreenY",y).putBoolean("returnPlayerScreenAnchorSet",true).putString("picker","").apply();lastPicker="";removePicker();return true;}if(target.equals("playerMinimapAnchor")){float miniX=miniPct("miniX","76"),miniY=miniPct("miniY","0"),miniW=Math.max(1f,miniPct("miniW","15.3")),miniH=Math.max(1f,miniPct("miniH","21"));prefs.edit().putFloat("returnPlayerAnchorX",clamp((x-miniX)/miniW,0f,1f)).putFloat("returnPlayerAnchorY",clamp((y-miniY)/miniH,0f,1f)).putBoolean("returnPlayerAnchorSet",true).putBoolean("returnUsePlayerAnchor",true).putString("picker","").apply();lastPicker="";removePicker();return true;}SharedPreferences.Editor edit=prefs.edit().putString(pickerKey(target,true),String.valueOf(x)).putString(pickerKey(target,false),String.valueOf(y)).putString("pickerUpdated",target).putString("picker","");if(target.equals("health"))edit.putBoolean("healthPointSet",true).putBoolean("healthColorSampled",false).putBoolean("sampleHealth",true).putLong("sampleHealthAt",System.currentTimeMillis()+250);if(target.equals("returnTargetArea"))edit.putBoolean("returnTargetAreaSet",true);if(target.equals("returnNavigateArea"))edit.putBoolean("returnNavigateAreaSet",true);edit.apply();lastPicker="";removePicker();return true;}return true;});}
    @Override protected void onDraw(Canvas canvas){
      super.onDraw(canvas);float cx=getWidth()/2f,cy=getHeight()/2f;
      if(target.equals("minimapBox")){paint.setStyle(Paint.Style.FILL);paint.setColor(Color.argb(28,150,255,110));canvas.drawRect(0,0,getWidth(),getHeight(),paint);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(3));paint.setColor(Color.rgb(150,255,110));canvas.drawRect(dp(2),dp(2),getWidth()-dp(2),getHeight()-dp(2),paint);paint.setStyle(Paint.Style.FILL);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(dp(12));paint.setColor(Color.WHITE);canvas.drawText("DRAG MINIMAP BOX",cx,cy,paint);return;}
      if(target.equals("playerMinimapAnchor")){
        float arm=dp(8);paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.SQUARE);paint.setStrokeWidth(dp(4));paint.setColor(Color.BLACK);canvas.drawLine(cx-arm,cy,cx+arm,cy,paint);canvas.drawLine(cx,cy-arm,cx,cy+arm,paint);paint.setStrokeWidth(dp(2));paint.setColor(Color.YELLOW);canvas.drawLine(cx-arm,cy,cx+arm,cy,paint);canvas.drawLine(cx,cy-arm,cx,cy+arm,paint);return;
      }
      paint.setStyle(Paint.Style.FILL);
      if(target.equals("health")){paint.setColor(Color.BLACK);canvas.drawCircle(cx,cy,dp(13),paint);paint.setColor(Color.WHITE);canvas.drawCircle(cx,cy,dp(9),paint);paint.setColor(Color.rgb(255,45,45));canvas.drawCircle(cx,cy,dp(6),paint);}
      else{float arm=target.equals("playerScreenAnchor")?dp(30):dp(22);paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.SQUARE);paint.setStrokeWidth(dp(target.equals("playerScreenAnchor")?14:11));paint.setColor(Color.BLACK);canvas.drawLine(cx-arm,cy-arm,cx+arm,cy+arm,paint);canvas.drawLine(cx-arm,cy+arm,cx+arm,cy-arm,paint);paint.setStrokeWidth(dp(target.equals("playerScreenAnchor")?8:6));paint.setColor(target.equals("playerScreenAnchor")?Color.YELLOW:Color.rgb(255,45,45));canvas.drawLine(cx-arm,cy-arm,cx+arm,cy+arm,paint);canvas.drawLine(cx-arm,cy+arm,cx+arm,cy-arm,paint);paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);canvas.drawCircle(cx,cy,dp(3),paint);}
      paint.setColor(Color.BLACK);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(dp(10));String label=target.equals("playerScreenAnchor")?"PLAYER X":target.toUpperCase(java.util.Locale.US);canvas.drawText(label,cx,cy+dp(31),paint);paint.setColor(Color.WHITE);canvas.drawText(label,cx,cy+dp(30),paint);
    }
  }
}
