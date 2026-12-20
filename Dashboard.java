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
    private final Tile[] rows=new Tile[4];
    private final View[] targets=new View[4];
    private final String[] names={"Orange button","Button 1 · Mode","Button 2 · Side","Gray bar"};
    private final int[][] outlines={{414,340,546,400,16},{230,151,261,243,10},
        {230,265,261,357,10},{429,124,531,158,15}};
    private final View dimmer;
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
        for(int i=0;i<4;i++){
            int row=i;
            rows[i]=new Tile(i,()->host.openTile(selected,row));
        }
        rows[3].setNextFocusDownId(rows[0].getId());
        for(int i=0;i<3;i++){
            Tile tile=rows[i];
            tile.setNextFocusUpId(rows[3].getId());
            tile.setNextFocusLeftId(rows[(i+2)%3].getId());
            tile.setNextFocusRightId(rows[(i+1)%3].getId());
        }
        dimmer=new View(host);
        dimmer.setBackgroundColor(0xa5100e1d);
        dimmer.setOnClickListener(v->closeSheet());
        dimmer.setVisibility(GONE);
        rows[0].setFocusedByDefault(true);
        for(int i=0;i<targets.length;i++){
            int index=i;
            View v=targets[i]=new View(activity);
            v.setContentDescription(names[index]);
            v.setOnClickListener(w->select(index));
            v.setFocusable(false);
            addView(v);
        }
        addView(dimmer);
    }
    boolean editing(){return host.editing();}
    boolean editorActive(){return host.active;}
    int selection(){return selected;}
    void select(int index){
        closeSheet();
        selected=(index+4)%4;
        result=null;
        for(int i=0;i<4;i++)targets[i].setSelected(i==selected);
        host.refresh();
    }
    void showSheet(View v){
        if(sheet==null)prior=findFocus();else removeView(sheet);
        sheet=v;
        dimmer.setVisibility(VISIBLE);
        for(Tile t:rows)t.setFocusable(false);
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
        dimmer.setVisibility(GONE);
        for(Tile t:rows)t.setFocusable(true);
        if(prior!=null&&!isInTouchMode())prior.requestFocus();
        prior=null;return true;
    }
    void refresh(boolean enabled,boolean ready,String key,String apps){
        on=enabled;
        if(selected==0){
            rows[0].update("Output key",key,R.drawable.tile_keyboard,0);
            rows[1].update("Hotkey apps",apps,R.drawable.tile_apps,1);
            rows[2].update("Other apps",Orange.smart(host)?Orange.summary(host,0):"Smart Mode off",R.drawable.tile_home,2);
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
        rows[3].update("Settings",ready?"Ready":"Finish setup",R.drawable.tile_swap,0);
        invalidate();
    }
    void observe(int id,KeyEvent e){
        if(e.getRepeatCount()!=0)return;
        if(e.getAction()==KeyEvent.ACTION_DOWN){
            host.showEditor();
            if(id!=selected)select(id);
            else closeSheet();
            if(id==2)host.guardBack();
            pressed=id;
            result="Held";
        }else if(e.getAction()==KeyEvent.ACTION_UP){
            if(id==2)host.guardBack();
            pressed=-1;
            result=(e.getEventTime()-e.getDownTime())+" ms   •   #"+(++count);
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
        place(rows[3],744,6,200,70);
        for(int i=0;i<3;i++)place(rows[i],14+310*i,547,310,124);
        place(targets[0],398,325,164,97);
        place(targets[1],166,146,120,103);
        place(targets[2],166,259,120,103);
        place(targets[3],413,99,134,83);
        place(dimmer,0,0,960,680);
        if(sheet!=null)place(sheet,210,57,540,566);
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
    private void fit(Canvas c,String s,int x,int y,int size,int width,int color,boolean heavy){
        p.setTypeface(heavy?bold:medium);p.setTextSize(size);
        float actual=size*Math.min(1f,width/Math.max(1f,p.measureText(s)));
        text(c,s,x,y,actual,color,heavy);
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        c.save();c.translate(left,top);c.scale(scale,scale);
        logo.setBounds(25,14,81,70);logo.draw(c);
        text(c,"Pocket Orange",95,55,36,WHITE,true);
        handheld.setBounds(22,83,938,497);handheld.draw(c);
        for(int i=0;i<4;i++){
            int[] a=outlines[i];int radius=a[4];
            boolean active=i==selected;
            int color=active?0xffffaa59:0xffe6d8ff;
            if(i==1||i==2)text(c,Integer.toString(i),188,a[1]+56,32,active?ORANGE:WHITE,true);
            if(active)c.drawRoundRect(a[0],a[1],a[2],a[3],radius,radius,line(0xff372143,10));
            if(i==pressed)c.drawRoundRect(a[0]-5,a[1]-5,a[2]+5,a[3]+5,radius,radius,paint(0x88ffb860));
            c.drawRoundRect(a[0],a[1],a[2],a[3],radius,radius,line(i==pressed?WHITE:color,active||i==pressed?4:2));
        }
        text(c,names[selected],26,536,27,WHITE,true);
        String hint=result!=null?result:!on?"Remapping off":!host.service?"Finish setup in Settings":"Tap a button or use L1 / R1";
        p.setTextAlign(Paint.Align.RIGHT);
        text(c,hint,932,535,20,MUTED,false);
        p.setTextAlign(Paint.Align.LEFT);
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
            n.setClassName("android.widget.Button");
        }
        @Override protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
        @Override protected void onDraw(Canvas c){
            c.save();
            int w=index==3?200:310,h=index==3?70:124;
            c.scale(getWidth()/(float)w,getHeight()/(float)h);
            if(isFocused()||isPressed())c.drawRoundRect(2,2,w-2,h-2,32,32,line(0xffff9e55,3));
            c.translate(8,8);
            if(index==3){
                box(c,0,0,w-16,54,22,0xff302d44);
                for(int i=0;i<2;i++){
                    c.drawLine(21,21+12*i,48,21+12*i,line(LILAC,2.5f));
                    dot(c,29+11*i,21+12*i,4.6f,LILAC);
                }
                text(c,label,64,35,22,WHITE,true);
            }else{
                paint(WHITE).setShader(panel);
                c.drawRoundRect(0,0,294,108,24,24,p);
                c.drawRoundRect(0,0,294,108,24,24,line(0xff403e54,1.5f));
                box(c,13,27,53,53,17,fills[tone]);
                icon.setBounds(22,36,57,71);icon.draw(c);
                fit(c,label,79,45,23,183,WHITE,true);
                fit(c,value,79,77,20,199,colors[tone],false);
                c.drawLine(267,36,273,42,line(MUTED,2.6f));c.drawLine(273,42,267,48,p);

            }
            c.restore();
        }
    }
}
