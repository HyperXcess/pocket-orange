package local.pocket.orange;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.FrameLayout;
import android.view.accessibility.AccessibilityNodeInfo;

/** Positions in the 960 x 680 landscape design, below the system status bar. */
final class Dashboard extends FrameLayout {
    private static final int WHITE=0xfffcfaff, MUTED=0xffcec6dc, ORANGE=0xffffaf72,
        GREEN=0xff76e5c2, LILAC=0xffc4aafe;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Typeface medium=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    private final Typeface bold=Typeface.create("sans-serif",Typeface.BOLD);
    private final Drawable logo,handheld;
    private final Tile buttons,about,remap,output,apps,setup;
    private float scale,left,top;
    private boolean on,ready,held,homeHere;
    private String key,feedback;
    private final View test;
    private final RadialGradient glow=new RadialGradient(263,463,114,0xbfff8b1f,0x00ff811b,Shader.TileMode.CLAMP);

    Dashboard(Context c,Runnable info,Runnable edit,Runnable toggle,Runnable choose,Runnable picker,Runnable settings){
        super(c);
        setWillNotDraw(false);
        setBackgroundColor(0xff181725);
        logo=c.getApplicationInfo().loadIcon(c.getPackageManager());
        handheld=c.getDrawable(R.drawable.handheld);
        buttons=new Tile("Buttons",0,0,0,edit);
        about=new Tile("About",0,0,0,info);
        remap=new Tile("Remapping",R.drawable.tile_swap,ORANGE,0xff52362f,toggle);
        output=new Tile("Output key",R.drawable.tile_keyboard,LILAC,0xff423361,choose);
        apps=new Tile("Hotkey apps",R.drawable.tile_apps,0xff89ccff,0xff243e58,picker);
        setup=new Tile("Android setup",R.drawable.tile_setup,GREEN,0xff1e4646,settings);
        test=new View(c);
        test.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        test.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        addView(test);
        Tile[] order={buttons,about,remap,output,apps,setup};
        for(int i=0;i<order.length;i++){
            order[i].setNextFocusUpId(order[(i+5)%6].getId());
            order[i].setNextFocusDownId(order[(i+1)%6].getId());
        }
        output.setFocusedByDefault(true);
    }

    void refresh(boolean enabled,boolean configured,String selection,String message,boolean down){
        on=enabled;ready=configured;key=selection;feedback=message;held=down;
        Context c=getContext();
        homeHere=Orange.useHome(c,c.getPackageName());
        int count=Orange.apps(c).size();
        remap.update(!on?"Off":Orange.smart(c)?count==0?"Home only":"Smart Mode":"System-wide");
        apps.update(!Orange.smart(c)?"All apps":count==0?"None":count+(count==1?" app":" apps"));
        output.update(key);
        setup.update(ready?"Ready":"Finish setup");
        test.setContentDescription("Button test. "+hint());
        invalidate();
    }
    private String hint(){
        if(!on)return "Remapping is off";
        if(homeHere)return Orange.summary(getContext(),0);
        if(!ready)return "Complete Android setup";
        if(held)return key+" held";
        return feedback==null?"Press the orange button":feedback;
    }
    private void place(View child,int x,int y,int width,int height){
        int l=Math.round(left+x*scale), t=Math.round(top+y*scale);
        int w=Math.round(width*scale),h=Math.round(height*scale);
        child.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),
                      MeasureSpec.makeMeasureSpec(h,MeasureSpec.EXACTLY));
        child.layout(l,t,l+w,t+h);
    }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        scale=Math.min(getWidth()/960f,getHeight()/680f);
        left=(getWidth()-960*scale)/2;top=(getHeight()-680*scale)/2;
        place(buttons,620,6,152,70);
        place(about,780,6,152,70);
        place(test,36,90,454,516);
        place(remap,502,82,430,132);
        place(output,502,216,430,132);
        place(apps,502,350,430,132);
        place(setup,502,484,430,130);
    }
    private Paint paint(int color){
        p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);
        return p;
    }
    private Paint line(int color,float width){
        paint(color);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(width);return p;
    }
    private void text(Canvas c,String s,float x,float y,float size,int color,boolean heavy){
        paint(color);p.setTypeface(heavy?bold:medium);p.setTextSize(size);
        c.drawText(s,x,y,p);
    }
    private void dot(Canvas c,float x,float y,float radius,int color){
        c.drawCircle(x,y,radius,paint(color));
    }
    private void box(Canvas c,float x,float y,float w,float h,float radius,int color){
        c.drawRoundRect(x,y,x+w,y+h,radius,radius,paint(color));
    }
    private void badge(Canvas c,String letter,String name,int x){
        dot(c,x,644,14,0xffd3cdde);
        text(c,letter,x-6,650,17,0xff211e31,true);
        text(c,name,x+22,651,19,MUTED,false);
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        c.save();c.translate(left,top);c.scale(scale,scale);
        logo.setBounds(36,14,92,70);logo.draw(c);
        text(c,"Pocket Orange",106,55,37,WHITE,true);
        handheld.setBounds(36,90,490,606);handheld.draw(c);
        text(c,"Button test",128,153,32,WHITE,true);
        String note=hint();
        p.setTypeface(medium);p.setTextSize(23);
        text(c,note,69,194,23*Math.min(1f,396f/Math.max(1f,p.measureText(note))),0xffe4dcff,false);
        String state=!on?"Off":homeHere?"Action":!ready?"Setup":held?"Held":feedback==null?"Idle":"Released";
        int tint=held||!ready?ORANGE:feedback==null?LILAC:GREEN;
        int w=state.length()>6?136:104;
        box(c,460-w,124,w,36,18,0xff2c254a);
        dot(c,478-w,142,5,tint);
        text(c,state,491-w,149,19,WHITE,false);
        if(held){
            paint(WHITE).setShader(glow);c.drawOval(135,395,391,533,p);
            box(c,214,449,98,34,10,0xffffbe55);
            c.drawRoundRect(214,449,312,483,10,10,line(0xfffff3c8,3));
            c.drawRoundRect(205,440,321,492,17,17,line(0x99ffd286,3));
        }
        c.drawLine(42,644,66,644,line(MUTED,6));c.drawLine(54,632,54,656,p);
        text(c,"Navigate",79,651,19,MUTED,false);
        badge(c,"A","Select",754);badge(c,"B","Back",862);
        c.restore();
    }

    private final class Tile extends View {
        final String label;
        final Drawable icon;
        final int accent,background;
        String value="";
        final LinearGradient panel=new LinearGradient(0,0,414,116,0xff2b293e,0xff212133,Shader.TileMode.CLAMP);
        Tile(String title,int resource,int color,int fill,Runnable click){
            super(Dashboard.this.getContext());
            label=title;accent=color;background=fill;
            icon=resource==0?null:getContext().getDrawable(resource).mutate();
            if(icon!=null)icon.setTint(color);
            setContentDescription(title);
            setId(View.generateViewId());setFocusable(true);
            setOnClickListener(v->click.run());
            Dashboard.this.addView(this);
        }
        void update(String s){value=s;setContentDescription(label+", "+s);invalidate();}
        @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo n){
            super.onInitializeAccessibilityNodeInfo(n);
            n.setClassName(this==remap?"android.widget.Switch":"android.widget.Button");
            if(this==remap){n.setCheckable(true);n.setChecked(on);}
        }
        @Override protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
        @Override protected void onDraw(Canvas c){
            c.save();
            boolean small=icon==null;
            c.scale(getWidth()/(small?152f:430f),getHeight()/(small?70f:132f));
            if(isFocused()||isPressed()){
                float r=small?31:34;
                c.drawRoundRect(2,2,small?150:428,small?68:130,r,r,line(0xffff9e55,3));
            }
            c.translate(8,8);
            if(small){
                box(c,0,0,136,54,27,0xff302d44);
                if(this==buttons){
                    text(c,"Buttons",30,34,21,WHITE,false);
                    c.restore();return;
                }
                c.drawCircle(29,27,11,line(0xffd2c5f9,2.5f));
                c.drawLine(29,26,29,33,p);dot(c,29,21,1.6f,0xffd2c5f9);
                text(c,"About",52,34,21,WHITE,false);
            }else{
                paint(WHITE).setShader(panel);
                c.drawRoundRect(0,0,414,116,28,28,p);
                c.drawRoundRect(0,0,414,116,28,28,line(0xff403e54,1.5f));
                c.translate(0,-22);
                box(c,24,42,76,76,23,background);
                icon.setBounds(38,56,86,104);icon.draw(c);
                text(c,label,120,74,26,WHITE,true);
                text(c,value,120,106,22,this==setup&&!ready?ORANGE:accent,false);
                if(this==remap){
                    box(c,321,60,68,40,20,on?0xffff8b3b:0xff615e73);
                    dot(c,on?369:341,80,15,0xfffff9ef);
                }else{
                    c.drawLine(368,72,376,80,line(MUTED,3.5f));c.drawLine(376,80,368,88,p);
                }
            }
            c.restore();
        }
    }
}
