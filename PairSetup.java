package local.pocket.orange;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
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
    private final StringBuilder digits=new StringBuilder();
    private final AdbMdns discovery;
    private boolean inSettings,working;
    private int localPort;
    private LinearLayout pad;
    private TextView progress;
    private PairSetup(Orange s){
        host=s;
        wm=host.getSystemService(WindowManager.class);
        discovery=new AdbMdns(host,AdbMdns.SERVICE_TYPE_TLS_PAIRING,(addr,port)->main.post(()->{
            if(current!=this||working)return;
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
        if(pad!=null){wm.removeViewImmediate(pad);pad=null;}
        digits.setLength(0);
    }
    private void stop(){
        if(current!=this)return;
        current=null;
        main.removeCallbacksAndMessages(null);
        discovery.stop();hide();
    }
    private TextView text(String label,int size){
        TextView v=new TextView(host);
        v.setTextColor(Color.WHITE);v.setTextSize(size);v.setGravity(Gravity.CENTER);
        v.setText(label);return v;
    }
    private GradientDrawable bg(int color){
        GradientDrawable b=new GradientDrawable();
        b.setColor(color);b.setCornerRadius(dp(10));return b;
    }
    private void show(){
        if(!inSettings||pad!=null||working||localPort<=1023||
            host.getSystemService(KeyguardManager.class).isKeyguardLocked())return;
        pad=new LinearLayout(host);pad.setOrientation(LinearLayout.VERTICAL);
        pad.setBackground(bg(0xff191728));pad.setPadding(dp(4),dp(6),dp(4),dp(5));
        TextView title=text("Pocket Orange",12);title.setTextColor(0xffffad68);
        pad.addView(title,-1,dp(21));
        progress=text("Enter code",13);
        pad.addView(progress,-1,dp(22));
        String[] keys={"1","2","3","4","5","6","7","8","9","0","⌫","×"};
        for(int r=0;r<6;r++){
            LinearLayout row=new LinearLayout(host);
            pad.addView(row,new LinearLayout.LayoutParams(-1,0,1));
            for(int col=0;col<2;col++){
                int n=r*2+col;
                TextView key=text(keys[n],20);
                key.setBackground(bg(n>=10?0xff664731:0xff39344e));
                key.setOnClickListener(v->press(n));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
                lp.setMargins(3,3,3,3);row.addView(key,lp);
            }
        }
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(dp(103),Math.min(dp(330),host.getResources().getDisplayMetrics().heightPixels-dp(40)),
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
    private void press(int n){
        if(working||!inSettings||current!=this)return;
        if(n==11){stop();return;}
        if(n==10){if(digits.length()>0)digits.deleteCharAt(digits.length()-1);}
        else digits.append((n+1)%10);
        progress.setText(digits.length()==0?"Enter code":"● ● ● ● ● ●".substring(0,2*digits.length()-1));
        if(digits.length()!=6)return;
        working=true;
        discovery.stop();
        Intent request=new Intent(host,PairReceiver.class).setAction("local.pocket.orange.PAIR")
            .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            .putExtra("port",localPort).putExtra("code",digits.toString())
            .putExtra("reply",new ResultReceiver(main){
                @Override protected void onReceiveResult(int resultCode,Bundle data){finish();}
            });
        hide();
        host.sendBroadcast(request);
        main.postDelayed(this::finish,15000);
        Toast.makeText(host,"Pairing Pocket Orange…",Toast.LENGTH_SHORT).show();
    }
    private void finish(){
        if(current!=this)return;
        stop();
        boolean ok=EditorSession.granted(host);
        if(ok)EditorSession.setEnabled(host,true);
        Toast.makeText(host,ok?"Ready. Turn off Wireless debugging.":"Pairing incomplete. Turn off Wireless debugging and try again.",Toast.LENGTH_LONG).show();
    }
}
