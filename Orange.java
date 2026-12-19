package local.pocket.orange;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodManager;

public class Orange extends AccessibilityService {
    static final String POCKET="local.pocket.orange/.Keys";
    static final String GBOARD="com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME";
    static final String IME=Settings.Secure.DEFAULT_INPUT_METHOD;
    static final int DEFAULT=KeyEvent.KEYCODE_CTRL_LEFT;
    static final int[] CODES={DEFAULT,KeyEvent.KEYCODE_CTRL_RIGHT,KeyEvent.KEYCODE_SHIFT_RIGHT,
        KeyEvent.KEYCODE_F1,KeyEvent.KEYCODE_F2,KeyEvent.KEYCODE_F3,KeyEvent.KEYCODE_F4,
        KeyEvent.KEYCODE_F5,KeyEvent.KEYCODE_F6,KeyEvent.KEYCODE_F7,KeyEvent.KEYCODE_F8,
        KeyEvent.KEYCODE_F9,KeyEvent.KEYCODE_F10,KeyEvent.KEYCODE_F11,KeyEvent.KEYCODE_F12};
    static final String[] LABELS={"Ctrl (left)","Ctrl (right)","Shift (right)",
        "F1","F2","F3","F4","F5","F6","F7","F8","F9","F10","F11","F12"};
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("button",MODE_PRIVATE);}
    static boolean smart(Context c){return prefs(c).getBoolean("smart",false);}
    static java.util.Set<String> apps(Context c){
        return prefs(c).getStringSet("apps",java.util.Collections.emptySet());
    }
    static boolean useHome(Context c,String pkg){return smart(c)&&!apps(c).contains(pkg);}
    static int selection(Context c){
        int code=prefs(c).getInt("output",DEFAULT);
        for(int i=0;i<CODES.length;i++)if(CODES[i]==code)return i;
        return 0;
    }
    static String keyboard(Context c){return Settings.Secure.getString(c.getContentResolver(),IME);}
    static boolean enabledIme(Context c){
        return c.getSystemService(InputMethodManager.class).getEnabledInputMethodList()
            .stream().anyMatch(i->POCKET.equals(i.getId()));
    }
    private final Handler h=new Handler(Looper.getMainLooper());
    private boolean pending,held,active,homeDown;
    private long start,delivered;
    private int code,device;
    private String foreground="";
    private final Runnable finish=this::release;
    private final Runnable connect=new Runnable(){
        public void run(){
            if(!pending||active)return;
            if(getSystemService(KeyguardManager.class).isKeyguardLocked()){release();return;}
            if(POCKET.equals(keyboard(Orange.this))&&Keys.send(start,code,device,true)){
                active=true;
                delivered=SystemClock.uptimeMillis();
                h.removeCallbacks(finish);
                h.postDelayed(finish,held?60000:55);
            }else h.postDelayed(this,12);
        }
    };
    @Override public void onServiceConnected(){restore();}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event.getPackageName()==null)return;
        String pkg=event.getPackageName().toString();
        if(pkg.equals("com.google.android.inputmethod.latin"))return;
        if(pkg.equals(getPackageName())&&!Status.class.getName().contentEquals(
                String.valueOf(event.getClassName())))return;
        if(!pkg.equals(foreground)&&pending)release();
        foreground=pkg;
    }
    @Override public void onInterrupt(){release();}
    @Override public void onDestroy(){release();super.onDestroy();}
    private boolean switchIme(String id){
        try{return getSoftKeyboardController().switchToInputMethod(id);}
        catch(IllegalStateException | SecurityException unavailable){return false;}
    }
    private void restore(){
        if(POCKET.equals(keyboard(this)))
            switchIme(GBOARD);
    }
    private void release(){
        h.removeCallbacks(connect);
        h.removeCallbacks(finish);
        if(active)Keys.send(start,code,device,false);
        if(pending)restore();
        pending=held=active=false;
    }
    @Override public boolean onKeyEvent(KeyEvent e){
        if(e.getScanCode()!=753||e.getDevice()==null||!"odm:gpio_keys".equals(e.getDevice().getName()))
            return false;
        if(e.getAction()==KeyEvent.ACTION_UP){
            if(homeDown){homeDown=false;return true;}
            if(!pending)return false;
            held=false;
            // Finish a quick tap even when Android is still starting the IME.
            if(e.isCanceled())release();
            else if(active){
                h.removeCallbacks(finish);
                h.postDelayed(finish,Math.max(0,55-(SystemClock.uptimeMillis()-delivered)));
            }
            return true;
        }
        if(e.getAction()!=KeyEvent.ACTION_DOWN||e.getRepeatCount()!=0)return pending||homeDown;
        homeDown=false;
        if(!prefs(this).getBoolean("enabled",true)||
                getSystemService(KeyguardManager.class).isKeyguardLocked())return false;
        if(pending)release();
        // Decide once per physical press, even if Home immediately changes windows.
        if(useHome(this,foreground)){
            homeDown=true;
            performGlobalAction(GLOBAL_ACTION_HOME);
            return true;
        }
        if(!GBOARD.equals(keyboard(this))||!enabledIme(this))return false;
        start=e.getDownTime();
        code=CODES[selection(this)];
        // RetroArch routes keys from a registered gamepad away from the keyboard.
        // ARMSX requires both parts of a shortcut to share a device ID.
        device=foreground.startsWith("com.retroarch")?-1:Keys.controller();
        if(!switchIme(POCKET))return false;
        held=pending=true;
        h.postDelayed(finish,900);
        h.post(connect);
        return true;
    }
}
