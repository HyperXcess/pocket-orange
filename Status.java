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
                catch(ActivityNotFoundException | SecurityException e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            });
        }
    }
    private TextView result;
    private int presses;
    private boolean expanded;

    private String last="Press the orange button";
    private long pressedAt;

    private LinearLayout action(LinearLayout root,String name,String value,Runnable click){
        LinearLayout r=row(root);
        r.setPadding(dp(14),dp(11),dp(14),dp(11));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(PANEL);bg.setCornerRadius(dp(10));r.setBackground(bg);
        ((LinearLayout.LayoutParams)r.getLayoutParams()).bottomMargin=dp(6);
        label(r,name,16,TEXT,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        label(r,value,15,ACCENT,true);
        r.setFocusable(true);
        r.setOnFocusChangeListener((v,f)->bg.setStroke(dp(2),f?ACCENT:PANEL));
        r.setOnClickListener(v->click.run());
        return r;
    }
    private String version(){
        try { return "v"+getPackageManager().getPackageInfo(getPackageName(),0).versionName; }
        catch(android.content.pm.PackageManager.NameNotFoundException e){ return ""; }
    }
    private void about(){
        android.app.Dialog dialog=new android.app.Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setTitle("About Pocket Orange");
        ScrollView scroll=new ScrollView(this);
        LinearLayout body=new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20),dp(18),dp(20),dp(12));
        scroll.addView(body);
        LinearLayout header=row(body);
        ImageView icon=new ImageView(this);
        icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        header.addView(icon,dp(54),dp(54));
        LinearLayout title=new LinearLayout(this);
        title.setOrientation(LinearLayout.VERTICAL);
        title.setPadding(dp(12),0,0,0);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        label(title,"Pocket Orange",21,TEXT,true);
        label(title,"Created by HyperXcess",15,ACCENT,true);
        label(header,version(),13,SUB,false);
        label(body,"Turn the orange button on your KONKR Pocket Block into a key you can bind in games and emulators.",15,TEXT,false)
            .setPadding(0,dp(14),0,dp(8));
        label(body,"Works offline. Pocket Orange saves your settings and keeps no keystroke history.",13,SUB,false)
            .setPadding(0,0,0,dp(16));
        action(body,"View on GitHub","↗",()->{
            String url="https://github.com/HyperXcess/pocket-orange";
            try { startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url))); }
            catch(ActivityNotFoundException e){ Toast.makeText(this,url,Toast.LENGTH_LONG).show(); }
        });
        action(body,"Close","",dialog::dismiss);
        dialog.setContentView(scroll);
        GradientDrawable surface=new GradientDrawable();
        surface.setColor(BG);surface.setCornerRadius(dp(18));
        dialog.getWindow().setBackgroundDrawable(surface);
        dialog.show();
        dialog.getWindow().setLayout(Math.min(dp(440),getResources().getDisplayMetrics().widthPixels-dp(28)),-2);
    }
    private void choose(){
        new android.app.AlertDialog.Builder(this).setTitle("Output key")
            .setSingleChoiceItems(Orange.LABELS,Orange.selection(this),(dialog,which)->{
                Orange.prefs(this).edit().putInt("output",Orange.CODES[which]).apply();
                dialog.dismiss();resetTest();render();
            }).setNegativeButton("Cancel",null).show();
    }
    private void resetTest(){last="Press the orange button";presses=0;pressedAt=0;}
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        int i=Orange.selection(this);
        if(result!=null&&e.getKeyCode()==Orange.CODES[i]&&Orange.prefs(this).getBoolean("enabled",true)){
            if(e.getAction()==KeyEvent.ACTION_DOWN){
                pressedAt=e.getEventTime();
                last=Orange.LABELS[i]+"   •   Down";
            }else if(e.getAction()==KeyEvent.ACTION_UP&&pressedAt>0){
                last=Orange.LABELS[i]+"   •   Released   ·   "+(e.getEventTime()-pressedAt)+" ms   ·   #"+(++presses);
                pressedAt=0;
            }
            result.setText(last);result.setTextColor(OK);
            return true;
        }
        return super.dispatchKeyEvent(e);
    }
    @Override protected void onResume(){super.onResume();render();}
    private void render(){
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(10),dp(20),dp(14));scroll.addView(root);
        LinearLayout header=row(root);
        ImageView icon=new ImageView(this);
        icon.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        header.addView(icon,dp(48),dp(48));
        label(header,"  Pocket Orange",22,TEXT,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        TextView aboutButton=label(header,"About",15,ACCENT,true);
        aboutButton.setPadding(dp(16),dp(12),dp(16),dp(12));
        aboutButton.setFocusable(true);
        aboutButton.setBackgroundResource(android.R.drawable.list_selector_background);
        aboutButton.setOnClickListener(v->about());
        header.setPadding(0,0,0,dp(10));
        SharedPreferences prefs=Orange.prefs(this);
        boolean on=prefs.getBoolean("enabled",true);
        action(root,"System-wide remapping",on?"●   On":"○   Off",()->{
            prefs.edit().putBoolean("enabled",!on).apply();resetTest();render();
        });
        action(root,"Output key",Orange.LABELS[Orange.selection(this)]+"    ›",this::choose);
        label(root,"BUTTON TEST",11,SUB,true).setPadding(dp(4),dp(5),0,0);
        result=label(root,on?last:"Remapping is off",17,presses>0?OK:TEXT,true);
        result.setPadding(dp(4),dp(3),0,dp(11));
        String list=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        boolean service=false;
        if(list!=null)for(String id:list.split(":"))
            if(new ComponentName(this,Orange.class).equals(ComponentName.unflattenFromString(id)))service=true;
        boolean ime=Orange.enabledIme(this);
        boolean gboard=Orange.GBOARD.equals(Orange.keyboard(this));

        boolean ready=service&&ime&&gboard;
        if(!ready){expanded=true;}
        if(!ready)label(root,"Finish setup below",16,ACCENT,true).setPadding(0,0,0,dp(8));
        else action(root,"Android setup","Ready"+(expanded?"    −":"    +"),()->{
            expanded=!expanded;render();
        });
        if(expanded||!ready){
            check(root,"Accessibility",service,"Enabled","Enable",new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            check(root,"Pocket Orange keyboard",ime,"Enabled","Enable",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            check(root,"Default keyboard",gboard,"Gboard","Choose Gboard",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            check(root,"AYANEO Custom Keys",true,"Open settings","",new Intent().setClassName("com.ayaneo.home","com.ayaneo.settings.ui.global.SettingMainActivity"));
            label(root,"Enable both services above. Keep Gboard selected for typing. In AYANEO, go to Controller → Custom Keys and remove Short Press = to prevent duplicate actions.",14,SUB,false).setPadding(dp(4),dp(4),dp(4),dp(8));
        }
        label(root,"To bind a combo, hold orange first, then press the second button. Changing the key affects all apps.",14,SUB,false)
            .setPadding(dp(4),dp(2),0,0);
        setContentView(scroll);
    }
}
