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
    private final View[] targets=new View[8];
    private final String[] names={"Orange","1   Mode","2   Side","Gray bar"};
    private final int[][] outlines={{414,340,546,400,16},{230,151,261,243,10},
        {230,265,261,357,10},{429,124,531,158,15}};
    private final int[][] labels={{748,353},{47,167},{47,281},{748,111}};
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
        remap=new Tile(-2,activity::toggle);
        about=new Tile(-1,activity::about);
        for(int i=0;i<4;i++){
            int row=i;
            rows[i]=new Tile(i,()->host.openTile(selected,row));
        }
        Tile[] header={remap,rows[3],about};
        for(int i=0;i<3;i++){
            Tile tile=rows[i],top=header[i];
            top.setNextFocusDownId(tile.getId());
            tile.setNextFocusUpId(top.getId());
            tile.setNextFocusLeftId(rows[(i+2)%3].getId());
            tile.setNextFocusRightId(rows[(i+1)%3].getId());
        }
        dimmer=new View(host);
        dimmer.setBackgroundColor(0xa5100e1d);
        dimmer.setOnClickListener(v->closeSheet());
        dimmer.setVisibility(GONE);
        rows[0].setFocusedByDefault(true);
        for(int i=0;i<targets.length;i++){
            int index=i%4;
            View v=targets[i]=new View(activity);
            v.setContentDescription(names[index]);
            v.setOnClickListener(w->select(index));
            v.setFocusable(false);
            if(i>=4)v.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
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
        remap.setFocusable(false);about.setFocusable(false);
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
        remap.setFocusable(true);about.setFocusable(true);
        dimmer.setVisibility(GONE);
        for(Tile t:rows)t.setFocusable(true);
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
        rows[3].update("Setup",ready?"Ready":"Finish setup",R.drawable.tile_setup,ready?3:2);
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
        place(remap,381,6,248,70);place(rows[3],629,6,166,70);place(about,795,6,150,70);
        for(int i=0;i<3;i++)place(rows[i],14+310*i,506,310,116);
        place(targets[0],398,325,164,97);
        place(targets[1],217,146,65,103);
        place(targets[2],217,259,65,103);
        place(targets[3],413,99,134,83);
        for(int i=0;i<4;i++)place(targets[4+i],labels[i][0]-12,labels[i][1]-12,188,84);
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
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        c.save();c.translate(left,top);c.scale(scale,scale);
        logo.setBounds(25,14,81,70);logo.draw(c);
        text(c,"Pocket Orange",95,55,36,WHITE,true);
        handheld.setBounds(22,83,938,497);handheld.draw(c);
        for(int i=0;i<4;i++){
            int[] a=outlines[i];int radius=a[4];
            int x=labels[i][0],y=labels[i][1];
            boolean active=i==selected;
            int color=active?0xffffaa59:0xffb9acda;
            if(i==0){
                Path lead=new Path();
                lead.moveTo(530,400);lead.lineTo(539,406);lead.lineTo(706,406);
                lead.lineTo(729,y+30);lead.lineTo(x,y+30);
                c.drawPath(lead,line(color,3));
            }else if(i==3){
                Path lead=new Path();
                lead.moveTo(a[2],y+30);lead.lineTo(612,y+30);lead.lineTo(632,161);
                lead.lineTo(707,161);lead.lineTo(727,y+30);lead.lineTo(x,y+30);
                c.drawPath(lead,line(color,3));
            }
            else c.drawLine(x+164,y+30,a[0],y+30,line(color,3));
            box(c,x,y,164,60,25,active?0xff5c372d:0xff28223f);
            c.drawRoundRect(x,y,x+164,y+60,25,25,line(active?color:0xff746598,active?3:1.5f));
            p.setTextAlign(Paint.Align.CENTER);
            text(c,names[i],x+82,y+9+30,25,active?ORANGE:WHITE,true);
            p.setTextAlign(Paint.Align.LEFT);
            if(active)c.drawRoundRect(a[0],a[1],a[2],a[3],radius,radius,line(0xff372143,10));
            if(i==pressed)c.drawRoundRect(a[0]-5,a[1]-5,a[2]+5,a[3]+5,radius,radius,paint(0x88ffb860));
            c.drawRoundRect(a[0],a[1],a[2],a[3],radius,radius,line(i==pressed?WHITE:color,active||i==pressed?4:2));
        }
        dot(c,60,415,5,host.service?GREEN:MUTED);
        text(c,"Button test",75,423,21,WHITE,true);
        fit(c,result==null?(host.service?"Press or tap to edit":"Tap to edit"):result,54,454,19,185,MUTED,false);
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
            int w=index==-2?248:index==-1?150:index==3?166:310,h=index<0||index==3?70:116;
            c.scale(getWidth()/(float)w,getHeight()/(float)h);
            if(isFocused()||isPressed())c.drawRoundRect(2,2,w-2,h-2,32,32,line(0xffff9e55,3));
            c.translate(8,8);
            if(index<0||index==3){
                box(c,0,0,w-16,54,27,0xff302d44);
                if(this==remap){
                    text(c,label,22,35,21,WHITE,false);
                    box(c,161,10,60,34,17,on?0xffff8b3b:0xff615e73);
                    dot(c,on?203:178,27,13,0xfffff9ef);
                }else if(index==3){
                    icon.setBounds(17,11,49,43);icon.draw(c);
                    text(c,label,59,35,21,WHITE,false);
                }else{
                    c.drawCircle(35,27,11,line(0xffd2c5f9,2.5f));
                    c.drawLine(35,26,35,33,p);dot(c,35,21,1.6f,0xffd2c5f9);
                    text(c,label,61,35,21,WHITE,false);
                }
            }else{
                paint(WHITE).setShader(panel);
                c.drawRoundRect(0,0,294,100,24,24,p);
                c.drawRoundRect(0,0,294,100,24,24,line(0xff403e54,1.5f));
                box(c,13,22,56,56,17,fills[tone]);
                icon.setBounds(23,32,59,68);icon.draw(c);
                fit(c,label,82,42,23,199,WHITE,true);
                fit(c,value,82,73,20,199,colors[tone],false);

            }
            c.restore();
        }
    }
}
