package local.pocket.orange;

import android.app.Activity;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.os.Bundle;
import android.widget.*;
import android.content.pm.*;
import java.util.*;

public class Status extends Activity {
    private static final int BG=0xff181725, PANEL=0xff2b293e, TEXT=0xfff5f7fb,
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
    private Dashboard dashboard;
    private int presses;
    private boolean showingSetup,service,ime,gboard;

    private String last;
    private long pressedAt;

    private LinearLayout action(LinearLayout root,String name,String value,Runnable click){
        LinearLayout r=row(root);
        r.setPadding(dp(14),dp(11),dp(14),dp(11));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(PANEL);bg.setCornerRadius(dp(10));r.setBackground(bg);
        ((LinearLayout.LayoutParams)r.getLayoutParams()).bottomMargin=dp(6);
        label(r,name,16,TEXT,true).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        TextView detail=label(r,value,15,ACCENT,true);
        detail.setMaxWidth(dp(206));detail.setGravity(Gravity.END);
        detail.setPadding(dp(6),0,0,0);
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
        label(body,"Remap the orange button on the KONKR Pocket Block.",15,TEXT,false)
            .setPadding(0,dp(16),0,dp(16));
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
    private void panel(android.app.Dialog dialog,LinearLayout root){
        ScrollView scroll=new ScrollView(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16),dp(12),dp(16),dp(10));
        scroll.addView(root);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(scroll);
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(BG);bg.setCornerRadius(dp(18));
        dialog.getWindow().setBackgroundDrawable(bg);
        dialog.show();
        dialog.getWindow().setLayout(Math.min(dp(485),getResources().getDisplayMetrics().widthPixels-dp(24)),-2);
    }
    private void buttons(){
        android.app.Dialog dialog=new android.app.Dialog(this);
        LinearLayout body=new LinearLayout(this);
        action(body,"‹   Buttons","Done",dialog::dismiss);
        label(body,"Tap / hold  ·  Hold for 0.6 seconds, then release.",14,SUB,false)
            .setPadding(dp(5),0,0,dp(8));
        for(int i=0;i<4;i++){
            final int id=i;
            action(body,Orange.NAMES[i],i==0&&!Orange.smart(this)?"Smart Mode off":Orange.summary(this,id),
                ()->{dialog.dismiss();editButton(id);});
        }
        dialog.setOnDismissListener(d->{resetTest();refresh();});
        panel(dialog,body);
    }
    private void editButton(int id){
        android.app.Dialog dialog=new android.app.Dialog(this);
        LinearLayout body=new LinearLayout(this);
        int[] choice={Orange.action(this,id,false),Orange.action(this,id,true)};
        java.util.function.IntConsumer save=kind->{
            Orange.prefs(this).edit().putInt("map"+id,kind)
                .putInt("tap"+id,choice[0]).putInt("hold"+id,choice[1]).apply();
            dialog.dismiss();
        };
        action(body,"‹   "+Orange.NAMES[id],"Cancel",dialog::dismiss);
        label(body,id==0?"Only active in Smart Mode. Selected apps keep the output key.":
            id==2?"For Back, keep Original. Before remapping, clear Short Press 2 in AYANEO Custom Keys to avoid two actions.":
            id==3?"Experimental · AYANEO may still open its panel alongside your action. Reset to restore the menu alone.":
            "Choose tap and hold actions or assign one key for the full press.",14,SUB,false)
            .setPadding(dp(5),0,0,dp(7));
        for(int j=0;j<2;j++){
            final int index=j;
            String title=j==0?"Tap":"Hold";
            LinearLayout r=action(body,title,Orange.ACTIONS[choice[j]],()->{});
            r.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle(title)
                .setSingleChoiceItems(Orange.ACTIONS,choice[index],(d,i)->{
                    choice[index]=i;
                    ((TextView)r.getChildAt(1)).setText(Orange.ACTIONS[i]);
                    d.dismiss();
                }).show());
        }
        action(body,"Use tap and hold","Save",()->save.accept(Orange.ACTION_PAIR));
        if(id!=0)action(body,"Use a held key instead","Choose",()->new android.app.AlertDialog.Builder(this)
            .setTitle("Held key").setItems(Orange.LABELS,(d,i)->save.accept(Orange.CODES[i])).show());
        action(body,id==0?"Restore Home only":"Restore original action","Reset",()->save.accept(Orange.ORIGINAL));
        dialog.setOnDismissListener(d->{if(!isFinishing()&&!isDestroyed())buttons();});
        panel(dialog,body);
    }
    private void pickApps(){
        PackageManager pm=getPackageManager();
        Intent launcher=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        Map<String,String> names=new HashMap<>();
        for(ResolveInfo app:pm.queryIntentActivities(launcher,0))
            names.put(app.activityInfo.packageName,app.loadLabel(pm).toString());
        Set<String> selected=new HashSet<>(Orange.apps(this));
        // Keep saved selections visible even if an app is currently unavailable.
        for(String id:selected)names.putIfAbsent(id,id);
        List<String> ids=new ArrayList<>(names.keySet());
        ids.sort(Comparator.comparing((String id)->!selected.contains(id))
            .thenComparing(names::get,String.CASE_INSENSITIVE_ORDER).thenComparing(id->id));
        String[] labels=new String[ids.size()];
        boolean[] checked=new boolean[ids.size()];
        for(int i=0;i<ids.size();i++){
            String id=ids.get(i),name=names.get(id);
            labels[i]=Collections.frequency(names.values(),name)>1?name+" ("+id+")":name;
            checked[i]=selected.contains(id);
        }
        LinearLayout title=new LinearLayout(this);
        title.setOrientation(LinearLayout.VERTICAL);
        title.setPadding(dp(22),dp(10),dp(22),dp(6));
        Switch smart=new Switch(this);
        smart.setText("Smart Mode");smart.setTextSize(19);smart.setTextColor(TEXT);
        smart.setTypeface(Typeface.DEFAULT_BOLD);smart.setMinHeight(dp(44));
        smart.setChecked(Orange.smart(this));
        title.addView(smart);
        TextView summary=label(title,"",14,SUB,false);
        String other=Orange.summary(this,0);
        Runnable explain=()->summary.setText(!smart.isChecked()?"Hotkey in all apps. Select apps to turn on Smart Mode.":
            selected.isEmpty()?other+" everywhere. Select apps for the hotkey.":
            "Hotkey in "+selected.size()+(selected.size()==1?" app":" apps")+" · "+other+" elsewhere");
        smart.setOnCheckedChangeListener((v,on)->explain.run());
        explain.run();
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this)
            .setCustomTitle(title)
            .setMultiChoiceItems(labels,checked,(d,i,check)->{
                if(check)selected.add(ids.get(i));else selected.remove(ids.get(i));
                smart.setChecked(true);
                explain.run();
            })
            .setNeutralButton("Clear",null)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",(d,i)->{
                Orange.prefs(this).edit().putBoolean("smart",smart.isChecked())
                    .putStringSet("apps",selected).apply();
                resetTest();refresh();
            }).show();
        dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener(v->{
            selected.clear();
            dialog.getListView().clearChoices();
            dialog.getListView().invalidateViews();
            smart.setChecked(true);
            explain.run();
        });
        dialog.getWindow().setLayout(Math.min(dp(470),getResources().getDisplayMetrics().widthPixels-dp(24)),-1);
    }
    private void choose(){
        new android.app.AlertDialog.Builder(this).setTitle("Output key")
            .setSingleChoiceItems(Orange.LABELS,Orange.selection(this),(dialog,which)->{
                Orange.prefs(this).edit().putInt("output",Orange.CODES[which]).apply();
                dialog.dismiss();resetTest();refresh();
            }).setNegativeButton("Cancel",null).show();
    }
    private void resetTest(){last=null;presses=0;pressedAt=0;}
    private boolean enabled(){return Orange.prefs(this).getBoolean("enabled",true);}
    private boolean ready(){return service&&ime&&gboard;}
    private void refresh(){
        dashboard.refresh(enabled(),ready(),Orange.LABELS[Orange.selection(this)],last,pressedAt!=0);
    }
    private void toggle(){
        Orange.prefs(this).edit().putBoolean("enabled",!enabled()).apply();
        resetTest();refresh();
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        int i=Orange.selection(this);
        if(!showingSetup&&dashboard!=null&&e.getKeyCode()==Orange.CODES[i]&&enabled()){
            if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0){
                pressedAt=e.getEventTime();
            }else if(e.getAction()==KeyEvent.ACTION_UP&&pressedAt>0){
                last=Orange.LABELS[i]+"   •   "+(e.getEventTime()-pressedAt)+" ms   •   #"+(++presses);
                pressedAt=0;
            }
            refresh();
            return true;
        }
        return super.dispatchKeyEvent(e);
    }
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        dashboard=new Dashboard(this,this::about,this::buttons,this::toggle,this::choose,this::pickApps,this::setup);
        readSettings();
        if(state!=null?state.getBoolean("setup"):!ready())setup();
        else home();
    }
    @Override protected void onSaveInstanceState(Bundle state){
        state.putBoolean("setup",showingSetup);
        super.onSaveInstanceState(state);
    }
    @Override protected void onResume(){
        super.onResume();
        readSettings();pressedAt=0;
        if(showingSetup)setup();else refresh();
    }
    @Override public void onBackPressed(){
        if(showingSetup)home();else super.onBackPressed();
    }
    private void home(){
        showingSetup=false;
        setContentView(dashboard);
        refresh();
    }
    private void readSettings(){
        String list=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        service=false;
        if(list!=null)for(String id:list.split(":"))
            if(new ComponentName(this,Orange.class).equals(ComponentName.unflattenFromString(id)))service=true;
        ime=Orange.enabledIme(this);
        gboard=Orange.GBOARD.equals(Orange.keyboard(this));
    }
    private void setup(){
        showingSetup=true;
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(10),dp(20),dp(14));scroll.addView(root);
        action(root,"‹   Android setup",ready()?"Ready":"Back",this::home);
        label(root,"Turn on Use Pocket Orange. Leave Pocket Orange shortcut off to avoid a floating button.",14,TEXT,true)
            .setPadding(dp(4),dp(2),dp(4),dp(8));
        check(root,"Accessibility",service,"Enabled","Enable",new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        check(root,"Pocket Orange keyboard",ime,"Enabled","Enable",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        check(root,"Default keyboard",gboard,"Gboard","Choose Gboard",new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        check(root,"AYANEO Custom Keys",true,"Open settings","",new Intent().setClassName("com.ayaneo.home","com.ayaneo.settings.ui.global.SettingMainActivity"));
        label(root,"Enable the Pocket Orange keyboard and keep Gboard selected for typing. In AYANEO, go to Controller → Custom Keys and remove Short Press = to prevent duplicate actions.",14,SUB,false).setPadding(dp(4),dp(4),dp(4),dp(8));
        label(root,"To bind a combo, hold orange first, then press the second button. Use Hotkey apps to choose where the key works. Open Buttons to set tap and hold actions.",14,SUB,false)
            .setPadding(dp(4),dp(2),0,0);
        setContentView(scroll);
    }
}
