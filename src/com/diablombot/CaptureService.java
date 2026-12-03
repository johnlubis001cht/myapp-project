package com.diablombot;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.view.WindowManager;
import android.view.Surface;
import android.util.DisplayMetrics;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import java.nio.ByteBuffer;

public class CaptureService extends Service {
  private static final String CHANNEL="diablo_macro_capture";
  private SharedPreferences prefs;
  private MediaProjection projection;
  private VirtualDisplay display;
  private ImageReader reader;
  private HandlerThread thread;
  private Handler handler;
  private DisplayManager displayManager;
  private DisplayManager.DisplayListener displayListener;
  private int captureDensityDpi,captureWidth,captureHeight;
  private long lastScan=0, lastReturnScan=0, lastMiningImageScanAt=0;
  private Bitmap targetTemplate, target2Template, navigateTemplate, mineTemplate;
  private String targetTemplateUri="", target2TemplateUri="", navigateTemplateUri="", mineTemplateUri="";
  private final java.util.Map<String,Bitmap> miningTemplates=new java.util.HashMap<>();
  private float lastNavigateFactor=-1f;
  private long lastNavigateGlobalSearchAt=0;
  private int monsterPositiveScans=0, monsterNegativeScans=0;

  @Override public void onCreate(){super.onCreate();prefs=getSharedPreferences("macro",MODE_PRIVATE);createChannel();startForeground(5142,notification());thread=new HandlerThread("macro-screen-reader");thread.start();handler=new Handler(thread.getLooper());displayManager=(DisplayManager)getSystemService(DISPLAY_SERVICE);displayListener=new DisplayManager.DisplayListener(){@Override public void onDisplayAdded(int id){}@Override public void onDisplayRemoved(int id){}@Override public void onDisplayChanged(int id){if(id==android.view.Display.DEFAULT_DISPLAY)resizeCaptureDisplay();}};displayManager.registerDisplayListener(displayListener,handler);}
  @Override public int onStartCommand(Intent intent,int flags,int id){
    if(intent==null)return START_NOT_STICKY;
    int result=intent.getIntExtra("result",0); Intent token=intent.getParcelableExtra("data");
    MediaProjectionManager manager=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
    try { projection=manager.getMediaProjection(result,token); } catch(Exception e){stopSelf();return START_NOT_STICKY;}
    if(projection==null){stopSelf();return START_NOT_STICKY;}
    DisplayMetrics metrics=realDisplayMetrics();int w=metrics.widthPixels,h=metrics.heightPixels;captureWidth=w;captureHeight=h;captureDensityDpi=metrics.densityDpi;
    reader=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3);
    reader.setOnImageAvailableListener(r -> scan(r),handler);
    display=projection.createVirtualDisplay("DiabloMBotCapture",w,h,captureDensityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,handler);
    projection.registerCallback(new MediaProjection.Callback(){@Override public void onStop(){stopSelf();}},handler);
    return START_NOT_STICKY;
  }
  private DisplayMetrics realDisplayMetrics(){DisplayMetrics metrics=new DisplayMetrics();((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(metrics);return metrics;}
  private void resizeCaptureDisplay(){
    if(display==null||reader==null)return;
    DisplayMetrics metrics=realDisplayMetrics();int w=metrics.widthPixels,h=metrics.heightPixels,dpi=metrics.densityDpi;
    if(captureWidth==w&&captureHeight==h&&captureDensityDpi==dpi)return;
    ImageReader old=reader;ImageReader replacement=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3);
    replacement.setOnImageAvailableListener(r->scan(r),handler);
    try{display.resize(w,h,dpi);display.setSurface(replacement.getSurface());reader=replacement;captureWidth=w;captureHeight=h;captureDensityDpi=dpi;old.setOnImageAvailableListener(null,null);old.close();lastScan=0;lastReturnScan=0;}
    catch(Exception e){replacement.close();}
  }
  private void scan(ImageReader source){
    Image image=null;
    try{
      image=source.acquireLatestImage();if(image==null)return;
      long now=System.currentTimeMillis();if(now-lastScan<100)return;lastScan=now;
      if(!prefs.getBoolean("running",false)&&!prefs.getBoolean("mapTracking",false)){stopSelf();return;}
      Image.Plane plane=image.getPlanes()[0];ByteBuffer b=plane.getBuffer();int row=plane.getRowStride(),pixel=plane.getPixelStride(),w=image.getWidth(),h=image.getHeight();
      if(now-lastReturnScan>=100){lastReturnScan=now;scanReturnReference(b,row,pixel,w,h,now);}
      boolean smh=prefs.getBoolean("sampleHealth",false)&&now>=prefs.getLong("sampleHealthAt",0),smp=prefs.getBoolean("sampleMarker",false)&&now>=prefs.getLong("sampleMarkerAt",0);
      if(smh||smp){String prefix=smh?"health":"marker";float x=pct(prefix+"x",smh?50:50)*w/100f,y=pct(prefix+"y",smh?8:50)*h/100f;int[] c=read(b,row,pixel,w,h,(int)x,(int)y);if(c!=null){SharedPreferences.Editor e=prefs.edit().putString((smh?"health":"marker")+"R",String.valueOf(c[0])).putString((smh?"health":"marker")+"G",String.valueOf(c[1])).putString((smh?"health":"marker")+"B",String.valueOf(c[2]));if(smh)e.putBoolean("sampleHealth",false).putBoolean("healthColorSampled",true);if(smp)e.putBoolean("sampleMarker",false).putBoolean("markerSampled",true);e.apply();}}
      float left=miniPct("miniX",76)*w/100f,top=miniPct("miniY",0)*h/100f,rw=miniPct("miniW",15.3f)*w/100f,rh=miniPct("miniH",21)*h/100f;
      int r=(int)pct("markerR",40),g=(int)pct("markerG",210),bl=(int)pct("markerB",255),tol=(int)pct("markerTol",55);
      int x0=clamp((int)left,0,w-1),y0=clamp((int)top,0,h-1),x1=clamp((int)(left+rw),1,w),y1=clamp((int)(top+rh),1,h);
      long previousAt=prefs.getLong("playerAt",0);boolean havePrevious=previousAt>0&&now-previousAt<5000;
      float anchorX=havePrevious?x0+prefs.getFloat("playerX",.5f)*(x1-x0):pct("markerx",50)*w/100f;
      float anchorY=havePrevious?y0+prefs.getFloat("playerY",.5f)*(y1-y0):pct("markery",50)*h/100f;
      anchorX=Math.max(x0,Math.min(x1-1,anchorX));anchorY=Math.max(y0,Math.min(y1-1,anchorY));
      int bestX=-1,bestY=-1;double best=Double.MAX_VALUE;
      for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++){if(matches(b,row,pixel,w,h,x,y,r,g,bl,tol)){double dx=x-anchorX,dy=y-anchorY,d=dx*dx+dy*dy;if(d<best){best=d;bestX=x;bestY=y;}}}
      if(bestX>=0){long sumX=0,sumY=0,count=0;for(int y=Math.max(y0,bestY-8);y<=Math.min(y1-1,bestY+8);y++)for(int x=Math.max(x0,bestX-8);x<=Math.min(x1-1,bestX+8);x++)if(matches(b,row,pixel,w,h,x,y,r,g,bl,tol)){sumX+=x;sumY+=y;count++;}if(count>0){bestX=(int)(sumX/count);bestY=(int)(sumY/count);}}
      SharedPreferences.Editor e=prefs.edit();
      if(bestX>=0 && rw>0 && rh>0){float playerX=(bestX-x0)/(float)(x1-x0),playerY=(bestY-y0)/(float)(y1-y0);e.putBoolean("playerValid",true).putFloat("playerX",playerX).putFloat("playerY",playerY).putLong("playerAt",now);if(!prefs.getBoolean("macroOriginReady",false))e.putFloat("macroOriginX",playerX).putFloat("macroOriginY",playerY).putBoolean("macroOriginReady",true);if(prefs.getBoolean("running",false)&&!prefs.getBoolean("randomMode",false)){String currentPoint=String.format(java.util.Locale.US,"%.4f,%.4f",playerX,playerY);String trail=prefs.getString("waypointTrail","");String[] saved=trail.isEmpty()?new String[0]:trail.split(";");boolean append=saved.length==0;if(!append){String[] last=saved[saved.length-1].split(",");try{append=Math.hypot(playerX-Float.parseFloat(last[0]),playerY-Float.parseFloat(last[1]))>=.0035;}catch(Exception ignored){append=true;}}if(append){StringBuilder path=new StringBuilder();int first=Math.max(0,saved.length-1998);for(int n=first;n<saved.length;n++){if(path.length()>0)path.append(';');path.append(saved[n]);}if(path.length()>0)path.append(';');path.append(currentPoint);e.putString("waypointTrail",path.toString());}}if(prefs.getBoolean("running",false)&&prefs.getBoolean("randomMode",false)){String currentPoint=String.format(java.util.Locale.US,"%.4f,%.4f",playerX,playerY);String trail=prefs.getString("randomTrail","");String[] saved=trail.isEmpty()?new String[0]:trail.split(";");boolean append=saved.length==0;if(!append){String[] last=saved[saved.length-1].split(",");try{append=Math.hypot(playerX-Float.parseFloat(last[0]),playerY-Float.parseFloat(last[1]))>=.0035;}catch(Exception ignored){append=true;}}if(append){StringBuilder path=new StringBuilder();int first=Math.max(0,saved.length-1998);for(int n=first;n<saved.length;n++){if(path.length()>0)path.append(';');path.append(saved[n]);}if(path.length()>0)path.append(';');path.append(currentPoint);e.putString("randomTrail",path.toString());}}}
      else e.putBoolean("playerValid",previousAt>0&&now-previousAt<1800);
      boolean candidate=detectMonsterHealthBar(b,row,pixel,w,h);
      if(candidate){monsterPositiveScans=Math.min(4,monsterPositiveScans+1);monsterNegativeScans=0;}
      else{monsterPositiveScans=0;monsterNegativeScans=Math.min(8,monsterNegativeScans+1);}
      // Require two positive scans to enter combat, but clear the combat signal
      // on the first negative scan so attacks stop as soon as the bar disappears.
      boolean found=monsterPositiveScans>=2;
      e.putBoolean("monster",found).putLong("captureScanAt",now);if(found)e.putLong("monsterAt",now);e.apply();
    }catch(Exception ignored){}finally{if(image!=null)image.close();}
  }
  private void scanReturnReference(ByteBuffer buffer,int row,int pixel,int width,int height,long now){
    final int scale=2,sw=Math.max(1,width/scale),sh=Math.max(1,height/scale);
    int[] screenColors=new int[sw*sh];
    for(int y=0;y<sh;y++)for(int x=0;x<sw;x++){
      int sumR=0,sumG=0,sumB=0,count=0;
      for(int dy=0;dy<scale;dy++)for(int dx=0;dx<scale;dx++){
        int offset=(y*scale+dy)*row+(x*scale+dx)*pixel;
        if(offset+2>=buffer.limit())continue;
        sumR+=buffer.get(offset)&255;sumG+=buffer.get(offset+1)&255;sumB+=buffer.get(offset+2)&255;count++;
      }
      if(count>0)screenColors[y*sw+x]=((sumR/count)<<16)|((sumG/count)<<8)|(sumB/count);
    }
    // Search Target and Navigate inside the same green minimap box used for
    // player detection, with a reverse-landscape profile matching revlan.jpg.
    float searchLeft=miniPct("miniX",76),searchTop=miniPct("miniY",0);
    float searchWidth=miniPct("miniW",15.3f),searchHeight=miniPct("miniH",21);
    int x0=clamp(Math.round(searchLeft*sw/100f),0,sw-1);
    int y0=clamp(Math.round(searchTop*sh/100f),0,sh-1);
    int x1=clamp(Math.round((searchLeft+searchWidth)*sw/100f),x0+1,sw);
    int y1=clamp(Math.round((searchTop+searchHeight)*sh/100f),y0+1,sh);
    SharedPreferences.Editor result=prefs.edit().putLong("returnReferenceScanAt",now);
    matchMinimapReference("target","returnTargetUri","asset://target.jpg",screenColors,sw,sh,x0,y0,x1,y1,width,height,scale,now,result);
    // Search the additional user supplied return point after target.jpg so it
    // becomes the active target when both point markers are visible.
    matchMinimapReference("target2","returnTarget2Uri","asset://target2.jpg",screenColors,sw,sh,x0,y0,x1,y1,width,height,scale,now,result);
    long target2At=prefs.getLong("returnTarget2At",0);
    if(prefs.getBoolean("returnTarget2Found",false)&&now-target2At<500){
      result.putBoolean("returnTargetFound",true).putFloat("returnTargetX",prefs.getFloat("returnTarget2X",50f)).putFloat("returnTargetY",prefs.getFloat("returnTarget2Y",50f)).putLong("returnTargetAt",target2At);
    }
    matchMinimapReference("navigate","returnNavigateUri","asset://navigate.jpg",screenColors,sw,sh,x0,y0,x1,y1,width,height,scale,now,result);
    if(prefs.getBoolean("autoMining",false)){
      matchMinimapReference("mine","minesUri","asset://mines.jpg",screenColors,sw,sh,x0,y0,x1,y1,width,height,scale,now,result,false);
      if(now-lastMiningImageScanAt>=350){lastMiningImageScanAt=now;
        matchScreenAsset("gem","gems.jpg","gemArea",screenColors,sw,sh,width,height,now,result);
        matchScreenAsset("pickaxe","pickaxe.jpg","buttonArea",screenColors,sw,sh,width,height,now,result);
        matchScreenAsset("hand","hand.jpg","buttonArea",screenColors,sw,sh,width,height,now,result);
      }
    }else result.putBoolean("gemFound",false).putBoolean("pickaxeFound",false).putBoolean("handFound",false).putBoolean("mineFound",false);
    result.apply();
    ensureNavigateMapAnchor(now);
  }
  private void matchScreenAsset(String key,String asset,String area,int[] screen,int sw,int sh,int width,int height,long now,SharedPreferences.Editor result){
    try{
      String pref=area;float left=miniPct(pref+"X",key.equals("gem")?26.6f:65.5f),top=miniPct(pref+"Y",key.equals("gem")?8.5f:26.6f),rw=miniPct(pref+"W",key.equals("gem")?49f:16.7f),rh=miniPct(pref+"H",key.equals("gem")?58.5f:30f);
      int x0=clamp(Math.round(left*sw/100f),0,sw-1),y0=clamp(Math.round(top*sh/100f),0,sh-1),x1=clamp(Math.round((left+rw)*sw/100f),x0+1,sw),y1=clamp(Math.round((top+rh)*sh/100f),y0+1,sh);
      Bitmap t=miningTemplates.get(asset);if(t==null){java.io.InputStream in=getAssets().open(asset);try{t=BitmapFactory.decodeStream(in);}finally{in.close();}if(t==null)return;float f=Math.min(1f,100f/Math.max(t.getWidth(),t.getHeight()));t=Bitmap.createScaledBitmap(t,Math.max(1,(int)(t.getWidth()*f)),Math.max(1,(int)(t.getHeight()*f)),true);miningTemplates.put(asset,t);}
      double best=1e9,second=1e9;int bx=-1,by=-1,bw=0,bh=0;int[] bp=null;
      for(float f:new float[]{.30f,.40f,.52f,.66f,.82f,1f}){int tw=Math.max(5,Math.round(t.getWidth()*f)),th=Math.max(5,Math.round(t.getHeight()*f));if(tw>x1-x0||th>y1-y0)continue;Bitmap v=Bitmap.createScaledBitmap(t,tw,th,true);int[] a=new int[tw*th];v.getPixels(a,0,tw,0,0,tw,th);if(v!=t)v.recycle();int step=Math.max(1,Math.max(tw,th)/8);for(int y=y0;y<=y1-th;y+=6)for(int x=x0;x<=x1-tw;x+=6){int diff=0,n=0;for(int yy=0;yy<th;yy+=step)for(int xx=0;xx<tw;xx+=step){int q=screen[(y+yy)*sw+x+xx],z=a[yy*tw+xx];diff+=Math.abs(((q>>16)&255)-((z>>16)&255))+Math.abs(((q>>8)&255)-((z>>8)&255))+Math.abs((q&255)-(z&255));n+=3;}double score=diff/(double)Math.max(1,n);if(score<best){second=best;best=score;bx=x;by=y;bw=tw;bh=th;bp=a;}else if(Math.hypot(x-bx,y-by)>Math.max(tw,th)&&score<second)second=score;}}
      boolean found=bp!=null&&best<38&&second-best>1.0;result.putBoolean(key+"Found",found).putLong(key+"At",now);if(found)result.putFloat(key+"X",(bx+bw*.5f)*2f*100f/width).putFloat(key+"Y",(by+bh*.5f)*2f*100f/height);
    }catch(Exception ignored){result.putBoolean(key+"Found",false);}
  }
  private void ensureNavigateMapAnchor(long now){
    if(!prefs.getBoolean("mapTracking",false)||!prefs.getBoolean("returnNavigateFound",false)||now-prefs.getLong("returnNavigateAt",0)>=1800)return;
    String map=prefs.getString("macroMap","Sw-Moonlit"),cal="macroPlayer";
    float left=miniPct("miniX",76)/100f,top=miniPct("miniY",0)/100f,width=Math.max(.001f,miniPct("miniW",15.3f)/100f),height=Math.max(.001f,miniPct("miniH",21)/100f);
    String suffix="_"+map;
    boolean sameProjection=prefs.contains(cal+"BoxW"+suffix)&&Math.abs(prefs.getFloat(cal+"BoxX"+suffix,-1)-left)<.0005f&&Math.abs(prefs.getFloat(cal+"BoxY"+suffix,-1)-top)<.0005f&&Math.abs(prefs.getFloat(cal+"BoxW"+suffix,-1)-width)<.0005f&&Math.abs(prefs.getFloat(cal+"BoxH"+suffix,-1)-height)<.0005f;
    if(prefs.getBoolean(cal+"NavValid"+suffix,false)&&sameProjection)return;
    float navX=Math.max(0,Math.min(1,(prefs.getFloat("returnNavigateX",50)/100f-left)/width)),navY=Math.max(0,Math.min(1,(prefs.getFloat("returnNavigateY",50)/100f-top)/height));
    SharedPreferences.Editor edit=prefs.edit().putFloat(cal+"NavX"+suffix,navX).putFloat(cal+"NavY"+suffix,navY).putFloat(cal+"BoxX"+suffix,left).putFloat(cal+"BoxY"+suffix,top).putFloat(cal+"BoxW"+suffix,width).putFloat(cal+"BoxH"+suffix,height).putBoolean(cal+"NavValid"+suffix,true);
    if(!prefs.getBoolean(cal+"Calibrated"+suffix,false))edit.putFloat(cal+"MapX"+suffix,.5f).putFloat(cal+"MapY"+suffix,.5f).putBoolean(cal+"Calibrated"+suffix,true);
    edit.apply();
  }
  private void matchMinimapReference(String key,String uriKey,String fallback,int[] screen,int sw,int sh,int x0,int y0,int x1,int y1,int width,int height,int scale,long now,SharedPreferences.Editor result){matchMinimapReference(key,uriKey,fallback,screen,sw,sh,x0,y0,x1,y1,width,height,scale,now,result,true);}
  private void matchMinimapReference(String key,String uriKey,String fallback,int[] screen,int sw,int sh,int x0,int y0,int x1,int y1,int width,int height,int scale,long now,SharedPreferences.Editor result,boolean allowTracking){
    String uri=prefs.getString(uriKey,fallback);String prefix=key.equals("target")?"returnTarget":key.equals("target2")?"returnTarget2":key.equals("mine")?"mine":"returnNavigate";
    // Keep the last confirmed marker through brief template-matching misses. The map
    // can animate or be obscured for a frame; clearing Found on every miss made the
    // navigation controller stop before it could correct its course.
    long previousAt=prefs.getLong(prefix+"At",0);
    long markerHoldMs=1800;
    boolean cachedFresh=prefs.getBoolean(prefix+"Found",false)&&now-previousAt<markerHoldMs;
    boolean tracking=allowTracking&&key.equals("navigate")&&cachedFresh&&now-previousAt<900&&now-lastNavigateGlobalSearchAt<650;
    if(key.equals("navigate")&&!tracking)lastNavigateGlobalSearchAt=now;
    int sx0=x0,sy0=y0,sx1=x1,sy1=y1;
    if(tracking){float oldX=prefs.getFloat(prefix+"X",50f)*width/100f/scale,oldY=prefs.getFloat(prefix+"Y",50f)*height/100f/scale;int rx=Math.max(12,Math.round((x1-x0)*.18f)),ry=Math.max(12,Math.round((y1-y0)*.18f));sx0=Math.max(x0,Math.round(oldX)-rx);sx1=Math.min(x1,Math.round(oldX)+rx);sy0=Math.max(y0,Math.round(oldY)-ry);sy1=Math.min(y1,Math.round(oldY)+ry);}
    if(!cachedFresh)result.putBoolean(prefix+"Found",false);
    if(uri.isEmpty())return;
    Bitmap template=loadTemplate(key,uri);if(template==null)return;
    float[] factors=tracking&&lastNavigateFactor>0?new float[]{Math.max(.04f,lastNavigateFactor*.90f),lastNavigateFactor,Math.min(.70f,lastNavigateFactor*1.10f)}:new float[]{.05f,.065f,.08f,.10f,.13f,.17f,.22f,.28f,.36f,.46f};
    int candidateStep=tracking?1:4;
    int bestX=-1,bestY=-1,bestW=0,bestH=0;int[] bestSample=null;double best=1e9;
    for(float factor:factors){
      int tw=Math.max(3,Math.round(template.getWidth()*factor)),th=Math.max(3,Math.round(template.getHeight()*factor));
      if(tw>sx1-sx0||th>sy1-sy0)continue;
      Bitmap variant=Bitmap.createScaledBitmap(template,tw,th,true);int[] sample=new int[tw*th];variant.getPixels(sample,0,tw,0,0,tw,th);if(variant!=template)variant.recycle();
      int sampleStep=Math.max(1,(Math.max(tw,th)+15)/16);
      for(int y=sy0;y<=sy1-th;y+=candidateStep)for(int x=sx0;x<=sx1-tw;x+=candidateStep){
        int diff=0,n=0;for(int yy=0;yy<th;yy+=sampleStep)for(int xx=0;xx<tw;xx+=sampleStep){int a=screen[(y+yy)*sw+x+xx],b=sample[yy*tw+xx];diff+=Math.abs(((a>>16)&255)-((b>>16)&255))+Math.abs(((a>>8)&255)-((b>>8)&255))+Math.abs((a&255)-(b&255));n+=3;}
        double score=diff/(double)Math.max(1,n);if(score<best){best=score;bestX=x;bestY=y;bestW=tw;bestH=th;bestSample=sample;}
      }
    }
    if(bestSample==null){if(tracking)matchMinimapReference(key,uriKey,fallback,screen,sw,sh,x0,y0,x1,y1,width,height,scale,now,result,false);return;}
    if(bestSample!=null){
      // Refine the coarse match at full pixel resolution in a small neighborhood.
      int coarseX=bestX,coarseY=bestY;int sampleStep=Math.max(1,(Math.max(bestW,bestH)+23)/24);
      for(int y=Math.max(sy0,coarseY-4);y<=Math.min(sy1-bestH,coarseY+4);y++)for(int x=Math.max(sx0,coarseX-4);x<=Math.min(sx1-bestW,coarseX+4);x++){
        int diff=0,n=0;for(int yy=0;yy<bestH;yy+=sampleStep)for(int xx=0;xx<bestW;xx+=sampleStep){int a=screen[(y+yy)*sw+x+xx],b=bestSample[yy*bestW+xx];diff+=Math.abs(((a>>16)&255)-((b>>16)&255))+Math.abs(((a>>8)&255)-((b>>8)&255))+Math.abs((a&255)-(b&255));n+=3;}
        double score=diff/(double)Math.max(1,n);if(score<best){best=score;bestX=x;bestY=y;}
      }
      // Reject look-alike map textures: a real marker should be both a close match
      // and a clear winner over other locations at the same detected scale.
      int compareStep=Math.max(1,(Math.max(bestW,bestH)+15)/16);
      int separation=Math.max(6,Math.round(Math.max(bestW,bestH)*.75f));
      double second=1e9;
      for(int y=sy0;y<=sy1-bestH;y+=candidateStep)for(int x=sx0;x<=sx1-bestW;x+=candidateStep){
        float cx=x+bestW*.5f,cy=y+bestH*.5f;
        if(Math.hypot(cx-(bestX+bestW*.5f),cy-(bestY+bestH*.5f))<separation)continue;
        int diff=0,n=0;
        for(int yy=0;yy<bestH;yy+=compareStep)for(int xx=0;xx<bestW;xx+=compareStep){
          int a=screen[(y+yy)*sw+x+xx],b=bestSample[yy*bestW+xx];
          diff+=Math.abs(((a>>16)&255)-((b>>16)&255))+Math.abs(((a>>8)&255)-((b>>8)&255))+Math.abs((a&255)-(b&255));n+=3;
        }
        double score=diff/(double)Math.max(1,n);if(score<second)second=score;
      }
      boolean confident=best<34&&second-best>=2.5;
      float screenX=(bestX+bestW*.5f)*scale*100f/width,screenY=(bestY+bestH*.5f)*scale*100f/height;
      if(!confident&&tracking){matchMinimapReference(key,uriKey,fallback,screen,sw,sh,x0,y0,x1,y1,width,height,scale,now,result,false);return;}
      if(confident){if(key.equals("navigate"))lastNavigateFactor=bestW/(float)Math.max(1,template.getWidth());result.putBoolean(prefix+"Found",true).putFloat(prefix+"X",screenX).putFloat(prefix+"Y",screenY).putLong(prefix+"At",now);}
    }
  }
  private Bitmap loadTemplate(String key,String uri){
    try{if(key.equals("target")&&uri.equals(targetTemplateUri))return targetTemplate;if(key.equals("target2")&&uri.equals(target2TemplateUri))return target2Template;if(key.equals("mine")&&uri.equals(mineTemplateUri))return mineTemplate;if(key.equals("navigate")&&uri.equals(navigateTemplateUri))return navigateTemplate;BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=1;java.io.InputStream in=uri.startsWith("asset://")?getAssets().open(uri.substring("asset://".length())):getContentResolver().openInputStream(Uri.parse(uri));Bitmap decoded;try{decoded=BitmapFactory.decodeStream(in,null,opts);}finally{if(in!=null)in.close();}if(decoded==null)return null;float factor=Math.min(1f,320f/Math.max(decoded.getWidth(),decoded.getHeight()));int w=Math.max(1,(int)(decoded.getWidth()*factor/2f)),h=Math.max(1,(int)(decoded.getHeight()*factor/2f));Bitmap small=Bitmap.createScaledBitmap(decoded,w,h,true);if(decoded!=small)decoded.recycle();if(key.equals("target")){targetTemplateUri=uri;targetTemplate=small;}else if(key.equals("target2")){target2TemplateUri=uri;target2Template=small;}else if(key.equals("mine")){mineTemplateUri=uri;mineTemplate=small;}else{navigateTemplateUri=uri;navigateTemplate=small;}return small;}catch(Exception e){return null;}
  }
  private boolean detectMonsterHealthBar(ByteBuffer b,int row,int pixel,int w,int h){
    // Use the v10.94 search region and compact horizontal-bar shape, but match
    // the dark crimson health-bar color in mhb.jpg rather than generic red UI.
    int x0=clamp((int)(w*.16f),0,w-1),x1=clamp((int)(w*.84f),x0+1,w);
    int y0=clamp((int)(h*.06f),0,h-1),y1=clamp((int)(h*.48f),y0+1,h);
    int minRun=Math.max(24,(int)(w*.018f)),maxRun=(int)(w*.30f);
    int[] runs=new int[y1-y0];
    for(int yy=y0;yy<y1;yy++){
      int run=0,best=0;
      for(int xx=x0;xx<x1;xx++){
        int o=yy*row+xx*pixel;
        if(o+2>=b.limit())break;
        int r=b.get(o)&255,g=b.get(o+1)&255,bl=b.get(o+2)&255;
        boolean healthBarRed=r>=115&&r<=190&&g<=38&&bl<=30&&r-g>=90&&r-bl>=90;
        if(healthBarRed){run++;best=Math.max(best,run);}else run=0;
      }
      if(best>=minRun&&best<=maxRun)runs[yy-y0]=best;
    }
    for(int i=0;i<runs.length;i++)if(runs[i]>=minRun){
      int neighboring=Math.max(i>0?runs[i-1]:0,i+1<runs.length?runs[i+1]:0);
      if(neighboring>=Math.max(16,(int)(minRun*.70f)))return true;
    }
    return false;
  }
  private boolean matches(ByteBuffer b,int row,int pixel,int w,int h,int x,int y,int r,int g,int bl,int tol){if(x<0||y<0||x>=w||y>=h)return false;int o=y*row+x*pixel;if(o+2>=b.limit())return false;return Math.abs((b.get(o)&255)-r)<=tol&&Math.abs((b.get(o+1)&255)-g)<=tol&&Math.abs((b.get(o+2)&255)-bl)<=tol;}
  private int[] read(ByteBuffer b,int row,int pixel,int w,int h,int x,int y){if(x<0||y<0||x>=w||y>=h)return null;int o=y*row+x*pixel;if(o+2>=b.limit())return null;return new int[]{b.get(o)&255,b.get(o+1)&255,b.get(o+2)&255};}
  private int displayRotation(){try{return ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRotation();}catch(Exception ignored){return Surface.ROTATION_0;}}
  private boolean isReverseLandscape(){int rotation=displayRotation();return rotation==Surface.ROTATION_90||rotation==Surface.ROTATION_270;}
  private float miniPct(String key,float fallback){int rotation=displayRotation();String orientedKey=key+"_rot"+rotation;if(prefs.contains(orientedKey))return prefs.getFloat(orientedKey,fallback);if(isReverseLandscape()){if(key.equals("miniX"))return 76.5f;if(key.equals("miniY"))return 0f;if(key.equals("miniW"))return 15.7f;if(key.equals("miniH"))return 23f;}return pct(key,fallback);}
  private float pct(String key,float fallback){try{return Float.parseFloat(prefs.getString(key,String.valueOf(fallback)));}catch(Exception e){return fallback;}}
  private int clamp(int x,int a,int z){return Math.max(a,Math.min(z,x));}
  private void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"Macro screen capture",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}}
  private Notification notification(){if(Build.VERSION.SDK_INT>=26)return new Notification.Builder(this,CHANNEL).setContentTitle("Diablo M Bot is active").setContentText("Screen capture is active").setSmallIcon(android.R.drawable.ic_media_play).setOngoing(true).build();return new Notification.Builder(this).setContentTitle("Diablo M Bot is active").setSmallIcon(android.R.drawable.ic_media_play).build();}
  @Override public void onDestroy(){prefs.edit().putBoolean("running",false).putBoolean("mapTracking",false).apply();if(displayManager!=null&&displayListener!=null){try{displayManager.unregisterDisplayListener(displayListener);}catch(Exception ignored){}displayListener=null;}if(display!=null){try{display.setSurface(null);display.release();}catch(Exception ignored){}display=null;}if(reader!=null){try{reader.close();}catch(Exception ignored){}reader=null;}if(projection!=null)projection.stop();if(thread!=null)thread.quitSafely();if(targetTemplate!=null)targetTemplate.recycle();if(target2Template!=null)target2Template.recycle();if(navigateTemplate!=null)navigateTemplate.recycle();super.onDestroy();}
  @Override public IBinder onBind(Intent i){return null;}
}
