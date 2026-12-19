package local.pocket.orange;
import android.accessibilityservice.AccessibilityService;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
public class Orange extends AccessibilityService {
 private final Handler handler=new Handler(Looper.getMainLooper());
 private boolean retro,held,active;
 private long start;
 private final Runnable connect=new Runnable(){
  public void run(){
   if(!held||active)return;
   active=Keys.ctrl(start,true);
   if(!active)handler.postDelayed(this,10);
  }
 };
 private final Runnable timeout=()->release();
 @Override public void onServiceConnected(){switchKeyboard(false);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){
  if(e.getPackageName()==null)return;
  String pkg=e.getPackageName().toString();
  if(pkg.equals(getPackageName())||pkg.equals("com.google.android.inputmethod.latin"))return;
  retro=pkg.equals("com.retroarch.aarch64");
  if(!retro&&held)release();
 }
 @Override public void onInterrupt(){release();}
 @Override public void onDestroy(){release();super.onDestroy();}
 private void release(){
  handler.removeCallbacks(connect);
  handler.removeCallbacks(timeout);
  held=false;
  if(active)Keys.ctrl(start,false);
  active=false;
  switchKeyboard(false);
 }
 @Override public boolean onKeyEvent(KeyEvent e){
  if(!retro||e.getScanCode()!=753||e.getDevice()==null||!"odm:gpio_keys".equals(e.getDevice().getName()))return false;
  if(e.getAction()==0 && e.getRepeatCount()==0&&!held){
   start=e.getDownTime();
   held=true;
   switchKeyboard(true);
   handler.post(connect);
   handler.postDelayed(timeout,60000);
  }else if(e.getAction()==1)release();
  return true;
 }
 private void switchKeyboard(boolean enter) {
  final String pocket="local.pocket.orange/.Keys";
  final String gboard="com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME";
  String setting=android.provider.Settings.Secure.DEFAULT_INPUT_METHOD;
  if(checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")!=0)return;
  String selected=android.provider.Settings.Secure.getString(getContentResolver(),setting);
  if((enter?gboard:pocket).equals(selected)){
   android.provider.Settings.Secure.putString(getContentResolver(),setting,enter?pocket:gboard);
  }
 }
}
