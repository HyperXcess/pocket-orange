package local.pocket.orange;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.FrameLayout;
import android.view.accessibility.AccessibilityNodeInfo;

/** Design coordinates are 960 x 680 below the status bar. */
final class Dashboard extends FrameLayout {
    private static final int WHITE=0xfffcfaff,MUTED=0xffcec6dc,ORANGE=0xffffaf72,
        GREEN=0xff76e5c2,LILAC=0xffc4aafe,BLUE=0xff94cfff;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Typeface medium=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    private final Typeface bold=Typeface.DEFAULT_BOLD;
    private final Drawable logo,handheld;
    private final Status host;
    private final Tile remap,about;
    private final Tile[] rows=new Tile[4];
    private final View[] targets=new View[6];
    private final String[] names={"Orange","1  ·  Mode","2  ·  Side","Gray bar"};
    private final int[][] outlines={{234,382,340,438,15},{98,255,124,326,8},
        {98,338,124,409,8},{248,225,326,259,15}};
    private float scale,left,top;
    private boolean on;
    private View sheet,prior;
    private int selected;
    private int pressed=-1,count;
    private String result;
    private final int[] colors={LILAC,BLUE,ORANGE,GREEN};
    private final int[] fills={0xff423361,0xff243e58,0xff52362f,0xff1e4646};

    Dashboard(Status activity){
        super(activity);
        host=activity;
        setWillNotDraw(false);
        setBackgroundColor(0xff181725);
        logo=activity.getApplicationInfo().loadIcon(activity.getPackageManager());
        handheld=activity.getDrawable(R.drawable.handheld);
        remap=new Tile(-2,activity::toggle);
        about=new Tile(-1,activity::about);
        for(int i=0;i<4;i++){
            int row=i;
            rows[i]=new Tile(i,()->host.openTile(selected,row));
        }
        Tile[] order={remap,about,rows[0],rows[1],rows[2],rows[3]};
        for(int i=0;i<order.length;i++){
            order[i].setNextFocusUpId(order[(i+5)%6].getId());
            order[i].setNextFocusDownId(order[(i+1)%6].getId());
        }
        rows[0].setFocusedByDefault(true);
        for(int i=0;i<targets.length;i++){
            int index=i;
            View v=targets[i]=new View(activity);
            v.setContentDescription(i<4?names[i]:i==4?"Previous button":"Next button");
            v.setOnClickListener(w->select(index<4?index:selected+(index==4?-1:1)));
            v.setFocusable(false);
            addView(v);
        }
    }
    int selection(){return selected;}
    void select(int index){
        closeSheet();
        selected=(index+4)%4;
        count=0;result=null;
        for(int i=0;i<4;i++)targets[i].setSelected(i==selected);
        host.refresh();
    }
    void showSheet(View v){
        if(sheet==null)prior=findFocus();else removeView(sheet);
        remap.setFocusable(false);about.setFocusable(false);
        sheet=v;
        for(Tile t:rows)t.setVisibility(GONE);
        addView(v);
        if(!isInTouchMode())v.post(()->{
            if(sheet==v){
                View first=v;
                while(first instanceof ViewGroup&&((ViewGroup)first).getChildCount()>0&&!first.hasOnClickListeners())
                    first=((ViewGroup)first).getChildAt(0);
                first.requestFocus();
            }
        });
    }
    boolean closeSheet(){
        if(sheet==null)return false;
        removeView(sheet);sheet=null;
        remap.setFocusable(true);about.setFocusable(true);
        for(Tile t:rows)t.setVisibility(VISIBLE);
        if(prior!=null&&!isInTouchMode())prior.requestFocus();
        prior=null;return true;
    }
    void refresh(boolean enabled,boolean ready,String key,String apps){
        on=enabled;
        remap.update("Remapping",on?"On":"Off",0,0);
        about.update("About","",0,0);
        if(selected==0){
            rows[0].update("Output key",key,R.drawable.tile_keyboard,0);
            rows[1].update("Hotkey apps",apps,R.drawable.tile_apps,1);
            rows[2].update("Outside those apps",Orange.smart(host)?Orange.summary(host,0):"Smart Mode off",R.drawable.tile_home,2);
        }else{
            int m=Orange.mapping(host,selected);
            boolean orig=m==Orange.ORIGINAL;
            rows[0].update("Assignment",orig?"Original":m>0?"Held key":"Tap and hold",R.drawable.tile_swap,0);
            if(m>0){
                rows[1].update("Output key",Orange.summary(host,selected),R.drawable.tile_keyboard,2);
                rows[2].update("On release","Release key",R.drawable.tile_clock,1);
            }else{
                rows[1].update("Tap",orig?"Device default":Orange.ACTIONS[Orange.action(host,selected,false)],R.drawable.tile_tap,2);
                rows[2].update("Hold",orig?"Device default":Orange.ACTIONS[Orange.action(host,selected,true)],R.drawable.tile_clock,1);
            }
        }
        rows[3].update("Android setup",ready?"Ready":"Finish setup",R.drawable.tile_setup,ready?3:2);
        invalidate();
    }
    void observe(int id,KeyEvent e){
        if(e.getRepeatCount()!=0)return;
        if(e.getAction()==KeyEvent.ACTION_DOWN){
            pressed=id;
            result=names[id]+" held";
        }else if(e.getAction()==KeyEvent.ACTION_UP){
            pressed=-1;
            result=names[id]+"   •   "+(e.getEventTime()-e.getDownTime())+" ms   •   #"+(++count);
        }
        invalidate();
    }
    void clearPress(){pressed=-1;result=null;invalidate();}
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
        place(remap,479,7,254,70);place(about,736,7,196,70);
        for(int i=0;i<4;i++)place(rows[i],502,82+133*i,430,133);
        place(targets[0],226,368,122,94);
        place(targets[1],49,248,91,84);
        place(targets[2],49,332,91,84);
        place(targets[3],230,207,114,76);
        place(targets[4],56,510,207,78);place(targets[5],263,510,207,78);
        if(sheet!=null)place(sheet,510,90,414,516);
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
    private void fit(Canvas c,String s,int x,int y,int size,int width,int color,boolean heavy){
        p.setTypeface(heavy?bold:medium);p.setTextSize(size);
        float actual=size*Math.min(1f,width/Math.max(1f,p.measureText(s)));
        text(c,s,x,y,actual,color,heavy);
    }
    private void arrow(Canvas c,int x,int y,int direction){
        c.drawLine(x,y-8,x+7*direction,y,line(MUTED,3));
        c.drawLine(x+7*direction,y,x,y+8,p);
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        c.save();c.translate(left,top);c.scale(scale,scale);
        logo.setBounds(36,14,92,70);logo.draw(c);
        text(c,"Pocket Orange",106,55,37,WHITE,true);
        handheld.setBounds(36,90,490,606);handheld.draw(c);
        text(c,"Button test",120,143,30,WHITE,true);
        box(c,352,113,110,38,19,0xff282342);
        dot(c,375,132,5,pressed>=0?ORANGE:host.service?GREEN:MUTED);
        text(c,pressed>=0?"Held":host.service?"Live":"Off",390,139,19,WHITE,false);
        fit(c,result==null?"Select a button on the handheld":result,62,183,22,405,0xffe4dcff,false);
        for(int i=0;i<4;i++){
            int[] a=outlines[i];int radius=a[4];
            if(i==1||i==2)text(c,""+i,68,a[1]+44,26,i==selected?ORANGE:WHITE,true);
            if(i==selected)c.drawRoundRect(a[0],a[1],a[2],a[3],radius,radius,line(0xff372143,10));
            if(i==pressed)c.drawRoundRect(a[0]-5,a[1]-5,a[2]+5,a[3]+5,radius,radius,paint(0x88ffb860));
            c.drawRoundRect(a[0],a[1],a[2],a[3],radius,radius,line(i==pressed?WHITE:i==selected?0xffffac55:0xbbdfd1ff,i==selected||i==pressed?4:1.6f));
        }
        box(c,58,513,410,72,22,0xdd211c36);
        arrow(c,82,549,-1);arrow(c,444,549,1);
        p.setTextAlign(Paint.Align.CENTER);text(c,names[selected],263,558,28,ORANGE,true);p.setTextAlign(Paint.Align.LEFT);
        c.drawLine(42,644,66,644,line(MUTED,6));c.drawLine(54,632,54,656,p);
        text(c,"Navigate",79,651,19,MUTED,false);
        for(int i=0;i<2;i++){
            box(c,221+44*i,630,38,28,8,0xff39344f);
            text(c,i==0?"L1":"R1",230+44*i,650,16,WHITE,true);
        }
        text(c,"Switch button",315,651,19,MUTED,false);
        badge(c,"A","Select",754);badge(c,"B","Back",862);
        c.restore();
    }
    private final class Tile extends View {
        final int index;
        String label,value;
        int resource,tone;
        Drawable icon;
        final LinearGradient panel=new LinearGradient(0,0,414,116,0xff2b293e,0xff212133,Shader.TileMode.CLAMP);
        Tile(int index,Runnable click){
            super(host);this.index=index;
            setId(View.generateViewId());setFocusable(true);
            setOnClickListener(v->click.run());Dashboard.this.addView(this);
        }
        void update(String name,String detail,int res,int tint){
            label=name;value=detail;tone=tint;
            if(res!=resource){resource=res;icon=getContext().getDrawable(res).mutate();}
            if(icon!=null)icon.setTint(colors[tone]);
            setContentDescription(name+" "+detail);invalidate();
        }
        @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo n){
            super.onInitializeAccessibilityNodeInfo(n);
            n.setClassName(this==remap?"android.widget.Switch":"android.widget.Button");
            if(this==remap){n.setCheckable(true);n.setChecked(on);}
        }
        @Override protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
        @Override protected void onDraw(Canvas c){
            c.save();
            int w=index==-2?254:index==-1?196:430,h=index<0?70:133;
            c.scale(getWidth()/(float)w,getHeight()/(float)h);
            if(isFocused()||isPressed())c.drawRoundRect(2,2,w-2,h-2,32,32,line(0xffff9e55,3));
            c.translate(8,8);
            if(index<0){
                box(c,0,0,w-16,54,27,0xff302d44);
                if(this==remap){
                    text(c,label,22,35,21,WHITE,false);
                    box(c,161,10,60,34,17,on?0xffff8b3b:0xff615e73);
                    dot(c,on?203:178,27,13,0xfffff9ef);
                }else{
                    c.drawCircle(35,27,11,line(0xffd2c5f9,2.5f));
                    c.drawLine(35,26,35,33,p);dot(c,35,21,1.6f,0xffd2c5f9);
                    text(c,label,61,35,21,WHITE,false);
                }
            }else{
                paint(WHITE).setShader(panel);
                c.drawRoundRect(0,0,414,117,26,26,p);
                c.drawRoundRect(0,0,414,117,26,26,line(0xff403e54,1.5f));
                box(c,21,24,69,69,21,fills[tone]);
                icon.setBounds(34,37,77,80);icon.draw(c);
                fit(c,label,111,51,25,252,WHITE,true);
                fit(c,value,111,84,21,252,colors[tone],false);
                arrow(c,377,59,1);
            }
            c.restore();
        }
    }
}
