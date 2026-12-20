package local.pocket.orange;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import io.github.muntashirakon.adb.android.AdbMdns;

/** Visible only during explicit setup, in Android Settings, on this device.
 * No screen contents or system text fields are read. */
final class PairSetup {
    static Orange service;
    private static PairSetup current;
    private final Orange host;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final WindowManager wm;
    private final AdbMdns discovery;
    private boolean inSettings,working,failed;
    private int localPort;
    private PairPad pad;
    private final Runnable timeout=this::finish;
    private PairSetup(Orange s){
        host=s;
        wm=host.getSystemService(WindowManager.class);
        discovery=new AdbMdns(host,AdbMdns.SERVICE_TYPE_TLS_PAIRING,(addr,port)->main.post(()->{
            if(current!=this||working||failed)return;
            if(port!=localPort)hide();
            localPort=port;
            if(port<=1023)hide();else show();
        }));
    }
    static void start(Activity a){
        if(service==null){
            Toast.makeText(a,"Enable Pocket Orange in Accessibility first",Toast.LENGTH_LONG).show();
            return;
        }
        cancel();
        current=new PairSetup(service);
        current.discovery.start();
        current.main.postDelayed(current::stop,180000);
        try{a.startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));}
        catch(ActivityNotFoundException missing){a.startActivity(new Intent(Settings.ACTION_SETTINGS));}
    }
    static void window(String pkg){
        PairSetup s=current;
        if(s==null||pkg.equals(s.host.getPackageName()))return;
        s.inSettings="com.android.settings".equals(pkg);
        if(!s.inSettings)s.hide();else s.show();
    }
    static void cancel(){if(current!=null)current.stop();}
    private int dp(int n){return Math.round(n*host.getResources().getDisplayMetrics().density);}
    private void hide(){
        if(pad!=null){pad.clearCode();wm.removeViewImmediate(pad);pad=null;}
    }
    private void stop(){
        if(current!=this)return;
        current=null;
        main.removeCallbacksAndMessages(null);
        discovery.stop();hide();
    }
    private void show(){
        if(!inSettings||pad!=null||working||(!failed&&localPort<=1023)||
            host.getSystemService(KeyguardManager.class).isKeyguardLocked())return;
        pad=new PairPad(host,this::submit,this::stop,failed?this::retry:null);
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(dp(172),
            Math.min(dp(failed?240:345),host.getResources().getDisplayMetrics().heightPixels-dp(16)),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_SECURE,
            PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.CENTER_VERTICAL|Gravity.RIGHT;
        // Keep every key beyond Android's right-edge Back gesture.
        lp.x=Math.max(dp(26),wm.getCurrentWindowMetrics().getWindowInsets()
            .getInsetsIgnoringVisibility(WindowInsets.Type.systemGestures()).right+dp(4));
        pad.addOnLayoutChangeListener((v,l,t,r,b,oldL,oldT,oldR,oldB)->
            v.setSystemGestureExclusionRects(java.util.Collections.singletonList(
                new Rect(0,0,r-l,b-t))));
        lp.setTitle("Pocket Orange pairing");
        try{wm.addView(pad,lp);}catch(WindowManager.BadTokenException e){pad=null;stop();}
    }
    private void retry(){
        if(current!=this||!failed||!inSettings)return;
        stop();
        if(EditorSession.granted(host)){
            EditorSession.setEnabled(host,true);
            Toast.makeText(host,"Ready. Turn off Wireless debugging.",Toast.LENGTH_LONG).show();
            return;
        }
        // Fresh discovery and callback identity. Never reuse a failed code or port.
        current=new PairSetup(host);
        current.inSettings=true;
        current.discovery.start();
        current.main.postDelayed(current::stop,180000);
        Toast.makeText(host,"Choose Pair device with pairing code again.",Toast.LENGTH_LONG).show();
    }
    private void submit(String code){
        if(current!=this||working||failed||!inSettings||localPort<=1023||pad==null||
            host.getSystemService(KeyguardManager.class).isKeyguardLocked())return;
        main.removeCallbacksAndMessages(null);
        working=true;
        discovery.stop();
        Intent request=new Intent(host,PairReceiver.class).setAction("local.pocket.orange.PAIR")
            .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            .putExtra("port",localPort).putExtra("code",code)
            .putExtra("reply",new ResultReceiver(main){
                @Override protected void onReceiveResult(int resultCode,Bundle data){finish();}
            });
        hide();
        host.sendBroadcast(request);
        main.postDelayed(timeout,19000);
        Toast.makeText(host,"Pairing Pocket Orange…",Toast.LENGTH_SHORT).show();
    }
    private void finish(){
        if(current!=this||!working)return;
        working=false;
        main.removeCallbacks(timeout);
        if(EditorSession.granted(host)){
            stop();
            EditorSession.setEnabled(host,true);
            Toast.makeText(host,"Ready. Turn off Wireless debugging.",Toast.LENGTH_LONG).show();
        }else{
            failed=true;
            localPort=0;
            main.postDelayed(this::stop,180000);
            show();
        }
    }
}
