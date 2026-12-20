package local.pocket.orange;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Main-thread only. An opt-in editing session owns at most the AYANEO entry. */
final class EditorSession {
    static final String PERMISSION="android.permission.WRITE_SECURE_SETTINGS";
    private static final ComponentName AYA=new ComponentName("com.ayaneo.home",
        "com.ayaneo.gamewindow.service.WindowKeyEventService");
    private static final String SERVICES=Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES;
    private static final String ENABLED="quietEditor", INDEX="pausedAyaIndex";
    private static boolean inEditor;

    static boolean granted(Context c){
        return c.checkSelfPermission(PERMISSION)==PackageManager.PERMISSION_GRANTED;
    }
    static boolean enabled(Context c){return Orange.prefs(c).getBoolean(ENABLED,false);}
    static boolean pending(Context c){return Orange.prefs(c).contains(INDEX);}
    static void setEnabled(Context c,boolean enable){
        Orange.prefs(c).edit().putBoolean(ENABLED,enable&&granted(c)).apply();
    }
    private static List<String> entries(String s){
        if(TextUtils.isEmpty(s))return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(s.split(":")));
    }
    private static int find(List<String> list,ComponentName component){
        for(int i=0;i<list.size();i++)
            if(component.equals(ComponentName.unflattenFromString(list.get(i))))return i;
        return -1;
    }
    private static String read(Context c){
        return Settings.Secure.getString(c.getContentResolver(),SERVICES);
    }
    private static boolean replace(Context c,String before,List<String> after){
        if(!TextUtils.equals(before,read(c)))return false;
        try{
            return Settings.Secure.putString(c.getContentResolver(),SERVICES,TextUtils.join(":",after));
        }catch(SecurityException denied){return false;}
    }
    static void enter(Context c){
        inEditor=true;
        if(!enabled(c)||!granted(c)||pending(c))return;
        String original=read(c);
        List<String> list=entries(original);
        int pos=find(list,AYA);
        if(pos<0||find(list,new ComponentName(c,Orange.class))<0)return;
        list.remove(pos);
        // Record the obligation before touching Android, including across process death.
        if(!Orange.prefs(c).edit().putInt(INDEX,pos).commit())return;
        if(!replace(c,original,list))Orange.prefs(c).edit().remove(INDEX).commit();
    }
    static void leave(Context c){
        inEditor=false;
        recover(c);
    }
    static void recover(Context c){
        SharedPreferences prefs=Orange.prefs(c);
        int index=prefs.getInt(INDEX,-1);
        if(inEditor||index<0)return;
        String current=read(c);
        List<String> list=entries(current);
        if(find(list,AYA)<0){
            if(!granted(c)||find(list,new ComponentName(c,Orange.class))<0)return;
            list.add(Math.min(index,list.size()),AYA.flattenToString());
            if(!replace(c,current,list))return;
        }
        if(find(entries(read(c)),AYA)>=0)prefs.edit().remove(INDEX).commit();
    }
}
