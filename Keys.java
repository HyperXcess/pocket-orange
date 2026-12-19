package local.pocket.orange;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.Button;
public class Keys extends InputMethodService{
 static Keys instance;
 public void onCreate(){super.onCreate();instance=this;}
 public void onDestroy(){instance=null;super.onDestroy();}
 public View onCreateInputView(){
  Button b=new Button(this);b.setText("Switch keyboard");
  b.setOnClickListener(v->getSystemService(InputMethodManager.class).showInputMethodPicker());return b;
 }
 static int controller(){
  for(int id:InputDevice.getDeviceIds()){
   InputDevice device=InputDevice.getDevice(id);
   if(device!=null&&"AYANEO Controller".equals(device.getName())&&device.supportsSource(InputDevice.SOURCE_GAMEPAD))return id;
  }
  return -1;
 }
 static boolean gamepad(int code){
  return code==KeyEvent.KEYCODE_BUTTON_C||code==KeyEvent.KEYCODE_BUTTON_THUMBL;
 }
 static int scan(int code){
  if(code==KeyEvent.KEYCODE_C)return 46;
  if(code==KeyEvent.KEYCODE_BUTTON_C)return 306;
  if(code==KeyEvent.KEYCODE_BUTTON_THUMBL)return 317;
  if(code==113)return 29;
  if(code==114)return 97;
  if(code==60)return 54;
  return code-KeyEvent.KEYCODE_F1+(code>=KeyEvent.KEYCODE_F11?77:59);
 }
 static boolean send(long time,int code,int device,boolean down){
  InputConnection ic=instance==null||!instance.getCurrentInputStarted()?null:instance.getCurrentInputConnection();
  return ic!=null && ic.sendKeyEvent(new KeyEvent(time,android.os.SystemClock.uptimeMillis(),down?0:1,code,0,0,device,scan(code),0,gamepad(code)?InputDevice.SOURCE_GAMEPAD:InputDevice.SOURCE_KEYBOARD));
 }
}
