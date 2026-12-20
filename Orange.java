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
        KeyEvent.KEYCODE_F9,KeyEvent.KEYCODE_F10,KeyEvent.KEYCODE_F11,KeyEvent.KEYCODE_F12,
        KeyEvent.KEYCODE_C,KeyEvent.KEYCODE_BUTTON_C,KeyEvent.KEYCODE_BUTTON_THUMBL};
    static final String[] LABELS={"Ctrl (left)","Ctrl (right)","Shift (right)",
        "F1","F2","F3","F4","F5","F6","F7","F8","F9","F10","F11","F12","C (keyboard)","C (gamepad)","L3 (gamepad)"};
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
    private boolean pending,held,active;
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
    @Override public void onServiceConnected(){PairSetup.service=this;EditorSession.recover(this);restore();}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event.getPackageName()==null)return;
        String pkg=event.getPackageName().toString();
        PairSetup.window(pkg);
        if(pkg.equals("com.google.android.inputmethod.latin"))return;
        if(pkg.equals(getPackageName())&&!Status.class.getName().contentEquals(
                String.valueOf(event.getClassName())))return;
        if(!pkg.equals(foreground)&&pending)release();
        foreground=pkg;
        if(pkg.equals("com.ayaneo.home")&&panelHost!=null&&"android.view.ViewGroup".contentEquals(String.valueOf(event.getClassName())))maybeDismiss();
    }
    @Override public void onInterrupt(){release();for(Press b:buttons)b.clear();}
    @Override public void onDestroy(){if(PairSetup.service==this){PairSetup.cancel();PairSetup.service=null;}release();super.onDestroy();}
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
        pending=held=active=false;owner=null;
    }
    private boolean available(){
        return prefs(this).getBoolean("enabled",true)&&
            !getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    static final String[] NAMES={"Orange outside hotkey apps","1  ·  Mode","2  ·  Side","Gray bar  ·  AYANEO"};
    static final String[] ACTIONS={"Home","Recent Apps","Back","Notifications","Quick Settings","Disabled"};
    static final int[] GLOBALS={GLOBAL_ACTION_HOME,GLOBAL_ACTION_RECENTS,GLOBAL_ACTION_BACK,
        GLOBAL_ACTION_NOTIFICATIONS,GLOBAL_ACTION_QUICK_SETTINGS,0};
    static final int ORIGINAL=-1, ACTION_PAIR=0;
    static int mapping(Context c,int id){
        // Orange reaches this route only outside hotkey apps in Smart Mode.
        // An explicit Home only choice stores ORIGINAL and must win on upgrade.
        return prefs(c).getInt("map"+id,id==0?ACTION_PAIR:ORIGINAL);
    }
    static int action(Context c,int id,boolean hold){
        return prefs(c).getInt((hold?"hold":"tap")+id,id==2?2:hold?1:0);
    }
    static String summary(Context c,int id){
        int m=mapping(c,id);
        if(m==ORIGINAL)return id==0?"Home":"Original";
        if(m==ACTION_PAIR){
            int a=action(c,id,false),b=action(c,id,true);
            return ACTIONS[a]+(a==b?"":" / "+ACTIONS[b]);
        }
        for(int i=0;i<CODES.length;i++)if(CODES[i]==m)return LABELS[i];
        return "Unknown";
    }
    // Decide on key-down. A release can never be routed to a second app.
    private final class Press {
        final int id;
        long down=-1;
        String origin;
        int kind;
        Press(int id){this.id=id;}
        void clear(){down=-1;origin=null;}
        boolean handle(KeyEvent e){
            if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0){
                clear();
                if(!available())return false;
                kind=id==0&&!useHome(Orange.this,foreground)?CODES[selection(Orange.this)]:mapping(Orange.this,id);
                if(id!=0&&kind==ORIGINAL)return false;
                down=e.getEventTime();
                origin=foreground;
                if(kind==ORIGINAL)performGlobalAction(GLOBAL_ACTION_HOME);
                else if(kind>0)beginKey(this,e,kind);
                return true;
            }
            if(down<0)return false;
            if(e.getAction()==KeyEvent.ACTION_UP){
                long duration=e.getEventTime()-down;
                boolean sameApp=origin.equals(foreground);
                clear();
                if(kind>0&&owner==this)endKey(e);
                if(kind==ACTION_PAIR&&!e.isCanceled()&&sameApp&&duration>=0&&duration<60000
                        &&available()&&mapping(Orange.this,id)==kind){
                    int command=GLOBALS[action(Orange.this,id,duration>=600)];
                    if(command!=0){
                        if(pending)release();
                        performGlobalAction(command);
                    }
                }
            }
            return true;
        }
    }
    private final Press[] buttons={new Press(0),new Press(1),new Press(2),new Press(3)};
    private Press owner;
    // Keep press ownership through release, including focus changes.
    static Dashboard preview;
    // AYANEO also receives gray. Dismiss only its observed overlay while
    // our editor is still resumed and the gray press is recent.
    private Dashboard panelHost;
    private long grayTime;
    private final Runnable forgetPanel=()->panelHost=null;
    private void maybeDismiss(){
        Dashboard screen=panelHost;
        Runnable dismiss=()->{
            if(screen!=null&&screen==panelHost&&screen.isShown()&&!screen.editing()
                &&screen.isAttachedToWindow()&&screen.editorActive()&&"com.ayaneo.home".equals(foreground)
                &&SystemClock.uptimeMillis()-grayTime<800&&!getSystemService(KeyguardManager.class).isKeyguardLocked()){
                panelHost=null;
                performGlobalAction(GLOBAL_ACTION_BACK);
            }
        };
        dismiss.run();
        if(panelHost!=null)h.postDelayed(dismiss,16);
    }
    private final boolean[] editing=new boolean[4];
    private boolean route(int id,KeyEvent e){
        boolean first=e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0;
        if(first)editing[id]=preview!=null&&preview.editing();
        if(editing[id]){
            if(id==3&&preview!=null&&preview.editing()&&e.getRepeatCount()==0){
                panelHost=preview;
                grayTime=SystemClock.uptimeMillis();
                h.removeCallbacks(forgetPanel);
                h.postDelayed(forgetPanel,800);
            }
            if(e.getAction()==KeyEvent.ACTION_UP)editing[id]=false;
            if(preview!=null&&preview.editing())preview.observe(id,e);
            return true;
        }
        return buttons[id].handle(e);
    }
    @Override public boolean onKeyEvent(KeyEvent e){
        int scan=e.getScanCode();
        if(scan!=316&&scan!=752&&scan!=753&&scan!=754)return false;
        InputDevice source=e.getDevice();
        if(source==null)return false;
        if(scan==316)return "AYANEO Controller".equals(source.getName())&&route(1,e);
        if(!"odm:gpio_keys".equals(source.getName()))return false;
        return route(scan==753?0:scan==752?2:3,e);
    }
    private void endKey(KeyEvent e){
        if(!pending)return;
        held=false;
        if(e.isCanceled())release();
        else if(active){
            h.removeCallbacks(finish);
            h.postDelayed(finish,Math.max(0,55-(SystemClock.uptimeMillis()-delivered)));
        }
    }
    private void beginKey(Press button,KeyEvent e,int output){
        // One keyboard connection. Do not interrupt a held modifier with another output.
        if(pending&&held&&owner!=button)return;
        if(pending)release();
        if(!GBOARD.equals(keyboard(this))||!enabledIme(this))return;
        start=e.getDownTime();
        code=output;
        device=!Keys.gamepad(code)&&foreground.startsWith("com.retroarch")?-1:Keys.controller();
        if(!switchIme(POCKET))return;
        owner=button;
        held=pending=true;
        h.postDelayed(finish,900);
        h.post(connect);
    }
}
