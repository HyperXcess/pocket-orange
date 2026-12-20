package local.pocket.orange;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;

/** Keeps input only while this setup panel is visible. */
final class PairPad extends LinearLayout {
    interface Submit { void send(String code); }
    private static final int ORANGE=0xffff994e, INK=0xff191728;
    private final char[] digits=new char[6];
    private int count;
    private TextView display,pair;
    private final Runnable mask=()->render(false);

    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable bg(int color){
        GradientDrawable b=new GradientDrawable();
        b.setColor(color);b.setCornerRadius(dp(10));return b;
    }
    private TextView text(String label,int size){
        TextView v=new TextView(getContext());
        v.setTextColor(0xffffffff);v.setTextSize(size);v.setGravity(Gravity.CENTER);
        v.setText(label);return v;
    }
    private TextView button(String label,int size,int base,Runnable action){
        TextView key=text(label,size);
        StateListDrawable states=new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},bg(base==ORANGE?0xffffcc90:0xffff8326));
        states.addState(new int[]{android.R.attr.state_activated},bg(0xffff8326));
        states.addState(new int[]{},bg(base));
        key.setBackground(states);
        key.setTextColor(new android.content.res.ColorStateList(
            new int[][]{{android.R.attr.state_pressed},{android.R.attr.state_activated},{}},
            new int[]{INK,INK,base==ORANGE?INK:0xffffffff}));
        Runnable release=()->key.setActivated(false);
        key.setOnClickListener(v->{
            key.removeCallbacks(release);key.setActivated(true);key.postDelayed(release,150);
            action.run();
        });
        return key;
    }
    PairPad(Context context,Submit submit,Runnable cancel,Runnable retry){
        super(context);
        setOrientation(VERTICAL);setGravity(Gravity.CENTER);
        setBackground(bg(INK));setPadding(dp(5),dp(5),dp(5),dp(5));
        TextView title=text("Pocket Orange",14);title.setTextColor(ORANGE);
        title.setTypeface(Typeface.DEFAULT_BOLD);addView(title,-1,dp(24));
        if(retry!=null){
            addView(text("Pairing failed",16),-1,dp(36));
            addView(text("Tap Retry, then ask Android for a new pairing code.",14),new LayoutParams(-1,0,1));
            addView(button("Retry",16,ORANGE,retry),-1,dp(50));
            addView(button("Cancel",15,INK,cancel),-1,dp(48));
            return;
        }
        display=text("",16);display.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(display,-1,dp(34));
        for(int r=0;r<4;r++){
            LinearLayout row=new LinearLayout(context);
            addView(row,new LayoutParams(-1,0,1));
            for(int col=0;col<3;col++){
                int n=r==3?0:r*3+col+1;
                TextView key;
                if(r==3 && col==0){
                    key=button("×",22,0xff503b48,cancel);key.setContentDescription("Cancel pairing");
                }else if(r==3 && col==2){
                    key=button("⌫",20,0xff503b48,()->{
                        if(count>0)digits[--count]=0;
                        removeCallbacks(mask);render(false);
                    });
                    key.setContentDescription("Delete last digit");
                }else{
                    key=button(String.valueOf(n),21,0xff39344e,()->{
                        if(count==digits.length)return;
                        digits[count++]=(char)('0'+n);
                        removeCallbacks(mask);render(true);postDelayed(mask,650);
                    });
                }
                LayoutParams lp=new LayoutParams(0,-1,1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));
                row.addView(key,lp);
            }
        }
        pair=button("Pair",17,ORANGE,()->{
            if(count==digits.length){
                String code=new String(digits);
                clearCode();submit.send(code);
            }
        });
        pair.setTypeface(Typeface.DEFAULT_BOLD);
        LayoutParams footer=new LayoutParams(-1,dp(48));footer.setMargins(dp(2),dp(3),dp(2),dp(2));
        addView(pair,footer);render(false);
    }
    private void render(boolean reveal){
        if(display==null)return;
        StringBuilder line=new StringBuilder();
        for(int i=0;i<digits.length;i++){
            if(i>0)line.append(' ');
            line.append(i>=count?'–':reveal&&i==count-1?digits[i]:'●');
        }
        display.setText(count==0?"Enter code":line.toString());
        pair.setEnabled(count==digits.length);pair.setAlpha(pair.isEnabled()?1f:0.4f);
    }
    void clearCode(){
        removeCallbacks(mask);Arrays.fill(digits,(char)0);count=0;render(false);
    }
    @Override protected void onDetachedFromWindow(){clearCode();super.onDetachedFromWindow();}
}
