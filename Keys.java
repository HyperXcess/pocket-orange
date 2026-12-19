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
 static boolean ctrl(long time,boolean down){
  InputConnection ic=instance==null||!instance.getCurrentInputStarted()?null:instance.getCurrentInputConnection();
  return ic!=null && ic.sendKeyEvent(new KeyEvent(time,android.os.SystemClock.uptimeMillis(),down?0:1,113,0,0,-1,29,0,InputDevice.SOURCE_KEYBOARD));
 }
}
