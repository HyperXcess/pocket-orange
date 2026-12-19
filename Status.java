package local.pocket.orange;

import android.app.Activity;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class Status extends Activity {
    private static final int BG=0xff101620, PANEL=0xff1e2939, TEXT=0xfff5f7fb,
            SUB=0xffb7c5da, ACCENT=0xffff994e, OK=0xff71e4bf;
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private LinearLayout row(LinearLayout parent) {
        LinearLayout l=new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(l,new LinearLayout.LayoutParams(-1,-2));
        return l;
    }
    private TextView label(LinearLayout parent,String s,int size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        parent.addView(t);
        return t;
    }
    private void check(LinearLayout parent,String name,boolean ok,String yes,String no,Intent intent) {
        LinearLayout r=row(parent);
        r.setPadding(dp(14),dp(11),dp(14),dp(11));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(PANEL); bg.setCornerRadius(dp(10));
        r.setBackground(bg);
        ((LinearLayout.LayoutParams)r.getLayoutParams()).bottomMargin=dp(5);
        label(r,name,15,TEXT,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        label(r,ok?yes:no,14,ok?OK:ACCENT,false);
        if(intent!=null) {
            label(r,"   ›",17,SUB,true);
            r.setFocusable(true);
            r.setOnFocusChangeListener((v,f)->bg.setStroke(dp(2),f?ACCENT:PANEL));
            r.setOnClickListener(v->{
                try { startActivity(intent); }
                catch(ActivityNotFoundException e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            });
        }
    }
    private final android.database.ContentObserver keyboardChanges =
        new android.database.ContentObserver(new android.os.Handler(android.os.Looper.getMainLooper())) {
            @Override public void onChange(boolean selfChange) {
                if (!isFinishing() && !isDestroyed()) render();
            }
        };

    @Override protected void onResume() {
        super.onResume();
        getContentResolver().registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD),false,keyboardChanges);
        render();
    }

    @Override protected void onPause() {
        getContentResolver().unregisterContentObserver(keyboardChanges);
        super.onPause();
    }

    private void render() {
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22),dp(12),dp(22),dp(14));
        scroll.addView(root);
        LinearLayout header=row(root);
        ImageView icon=new ImageView(this);
        icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        header.addView(icon,dp(52),dp(52));
        LinearLayout title=new LinearLayout(this);
        title.setOrientation(LinearLayout.VERTICAL);
        title.setPadding(dp(12),0,0,0);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        label(title,"Pocket Orange",23,TEXT,true);
        label(title,"RetroArch hotkey  /  KONKR Pocket Block",13,SUB,false);
        label(header,"v1.1.2",13,SUB,false);
        String services=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        boolean service=false;
        if(services!=null)for(String id:services.split(":"))
            if(new ComponentName(this,Orange.class).equals(ComponentName.unflattenFromString(id))) service=true;
        boolean ime=getSystemService(InputMethodManager.class).getEnabledInputMethodList().stream()
            .anyMatch(i->getPackageName().equals(i.getPackageName()));
        String keyboard=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean gboard=keyboard!=null&&keyboard.startsWith("com.google.android.inputmethod.latin/");
        boolean grant=checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")==0;
        boolean ready=service&&ime&&grant&&gboard;
        label(root,ready?"Android setup complete":"Check Android settings",16,ready?OK:ACCENT,true)
            .setPadding(0,dp(12),0,dp(8));
        check(root,"Accessibility",service,"Enabled","Enable",new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        check(root,"Pocket Orange keyboard",ime,"Enabled","Enable",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        check(root,"Default keyboard",gboard,"Gboard","Choose Gboard",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        check(root,"Secure settings access",grant,"Granted","ADB grant required",null);
        label(root,grant?"Set Hotkey Enable to Ctrl in RetroArch. Hold orange briefly, then press a shortcut button.":"See the GitHub setup guide for the one-time ADB command.",14,SUB,false)
            .setPadding(0,dp(6),0,0);
        setContentView(scroll);
    }
}
