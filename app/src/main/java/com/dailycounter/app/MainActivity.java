package com.dailycounter.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.util.*;

public class MainActivity extends Activity {
    static final int WHITE=Color.WHITE, MUTED=0xff999999, LAV=0xffb6a8d9, BLUE=0xff8db5e8, RED=0xffe88f95, PANEL=0xff141414;
    YearMonth month=YearMonth.now(); LocalDate selected=LocalDate.now();
    Store store; LinearLayout root; int tab=0; boolean wide=false;
    @Override public void onCreate(Bundle b){super.onCreate(b);store=new Store(this);if(b!=null){tab=b.getInt("tab",0);wide=b.getBoolean("wide",false);selected=LocalDate.parse(b.getString("day",LocalDate.now().toString()));month=YearMonth.from(selected);}getWindow().setStatusBarColor(Color.BLACK);getWindow().setNavigationBarColor(Color.BLACK);}
    @Override public void onResume(){super.onResume();if(store!=null){CounterWidget.refresh(this);show();}}
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("tab",tab);b.putBoolean("wide",wide);b.putString("day",selected.toString());}
    @Override public void onDestroy(){if(store!=null)store.close();super.onDestroy();}
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    TextView text(String s,float size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(false);t.setPadding(dp(2),dp(5),dp(2),dp(5));return t;}
    void weight(LinearLayout r,View v){r.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
    void action(LinearLayout r,String s,int color,Runnable a){TextView t=text(s,18,color);t.setMinHeight(dp(48));weight(r,t);t.setOnClickListener(v->a.run());}
    void bg(View v,int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(7));v.setBackground(d);}
    void heading(String s){TextView t=text(s,20,WHITE);t.setGravity(Gravity.START);root.addView(t);}
    void space(){View v=new View(this);root.addView(v,new LinearLayout.LayoutParams(-1,dp(12)));}
    void show(){
        LinearLayout shell=column();shell.setBackgroundColor(Color.BLACK);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root=column();root.setPadding(dp(6),dp(12),dp(6),dp(12));scroll.addView(root);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        root.addView(text("Daily Counter",24,WHITE));
        LinearLayout nav=row();action(nav,"‹",LAV,()->move(-1));TextView label=text(tab==2?selected.getYear()+"년 "+selected.getMonthValue()+"월 "+selected.getDayOfMonth()+"일":month.getYear()+"년 "+month.getMonthValue()+"월",20,WHITE);nav.addView(label,new LinearLayout.LayoutParams(0,-2,3));action(nav,"›",LAV,()->move(1));root.addView(nav);
        if(tab==2)records();else monthly();
        LinearLayout bottom=row();String[] names={"캘린더","통계","기록"};for(int i=0;i<3;i++){final int j=i;LinearLayout item=column();item.setGravity(Gravity.CENTER);item.setPadding(0,dp(5),0,dp(5));int color=tab==i?LAV:MUTED;item.addView(new NavIcon(i,color),new LinearLayout.LayoutParams(dp(23),dp(23)));item.addView(text(names[i],14,color));weight(bottom,item);item.setContentDescription(names[i]);item.setOnClickListener(v->{tab=j;show();});}shell.addView(bottom);setContentView(shell);
    }
    void move(int n){if(tab==2){selected=selected.plusDays(n);month=YearMonth.from(selected);}else{month=month.plusMonths(n);selected=month.atDay(1);}show();}
    void metric(LinearLayout r,String label,String value){LinearLayout c=column();bg(c,PANEL);c.addView(text(label,14,MUTED));c.addView(text(value,23,WHITE));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),dp(2),dp(2),dp(2));r.addView(c,p);}
    void monthly(){int[] a=new int[month.lengthOfMonth()];int total=0,active=0,max=0,min=Integer.MAX_VALUE;for(int i=0;i<a.length;i++){int n=store.count(month.atDay(i+1));a[i]=n;total+=n;if(n>0){active++;min=Math.min(min,n);}max=Math.max(max,n);}String avg=String.format(Locale.KOREA,"%.1f",active==0?0.0:(double)total/active);
        if(tab==0){LinearLayout today=row();action(today,"오늘 "+store.count(LocalDate.now())+"회",WHITE,()->{store.add();CounterWidget.refresh(this);show();});action(today,"−1",MUTED,()->{store.undo();CounterWidget.refresh(this);show();});root.addView(today);String[] names={"일","월","화","수","목","금","토"};LinearLayout r=row();for(int j=0;j<7;j++)weight(r,text(names[j],15,dayColor(j)));root.addView(r);int off=month.atDay(1).getDayOfWeek().getValue()%7;for(int w=0;w<(off+a.length+6)/7;w++){r=row();r.setGravity(Gravity.TOP);for(int j=0;j<7;j++){int d=w*7+j-off+1;LinearLayout c=column();LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,dp(63),1);cell.setMargins(dp(1),dp(2),dp(1),dp(2));r.addView(c,cell);if(d<1||d>a.length)continue;LocalDate date=month.atDay(d);bg(c,date.equals(selected)?0xff34303f:PANEL);c.addView(text(""+d,15,dayColor(j)));c.addView(text(a[d-1]==0?"–":""+a[d-1],17,a[d-1]==0?0xff555555:WHITE));c.setOnClickListener(v->{selected=date;show();});}root.addView(r);}space();r=row();metric(r,"월 누적",total+"회");metric(r,"일 최대",max+"회");metric(r,"일평균",avg+"회");root.addView(r);TextView detail=text(selected+" · "+store.count(selected)+"회  ›",19,WHITE);detail.setOnClickListener(v->{tab=2;show();});root.addView(detail);
        }else{LinearLayout r=row();metric(r,"월 누적",total+"회");metric(r,"일평균",avg+"회");root.addView(r);r=row();metric(r,"일 최대",max+"회");metric(r,"일 최저",(active==0?0:min)+"회");root.addView(r);space();heading("일별 카운트 추이");chart(a,false,false);}
    }
    int dayColor(int j){return j==0?RED:j==6?BLUE:LAV;}
    void records(){ArrayList<String> times=store.times(selected);Collections.sort(times);int[] hours=new int[24];ArrayList<ArrayList<String>> groups=new ArrayList<>();for(int i=0;i<24;i++)groups.add(new ArrayList<>());for(String t:times){int h=Integer.parseInt(t.substring(0,2));hours[h]++;groups.get(h).add(t);}
        LinearLayout c=column();bg(c,PANEL);c.addView(text("당일 총 횟수",15,MUTED));c.addView(text(times.size()+" 회",36,WHITE));root.addView(c);space();heading("시간대별 횟수");LinearLayout modes=row();action(modes,"화면 맞춤",wide?MUTED:LAV,()->{wide=false;show();});action(modes,"1시간 단위",wide?LAV:MUTED,()->{wide=true;show();});root.addView(modes);chart(hours,true,wide);space();heading("상세 기록");TextView hint=text("+m : 이전 클릭 후 경과 분",12,MUTED);hint.setGravity(Gravity.END);root.addView(hint);
        LinearLayout r=null;int col=0;LocalTime previous=null;for(int h=0;h<24;h++){if(groups.get(h).isEmpty())continue;if(col%3==0){r=row();r.setGravity(Gravity.TOP);root.addView(r);}LinearLayout card=column();bg(card,PANEL);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),dp(3),dp(2),dp(3));r.addView(card,p);LinearLayout head=column();bg(head,0xff25212f);head.addView(text(h+":00",20,LAV));head.addView(text(hours[h]+"회",14,WHITE));card.addView(head);
            for(String t:groups.get(h)){LocalTime now=LocalTime.parse(t);String delta=previous==null?"—":"+"+Duration.between(previous,now).toMinutes()+"m";previous=now;LinearLayout line=row();line.setPadding(dp(2),dp(3),dp(2),dp(3));TextView stamp=text(t.substring(0,5),18,WHITE);stamp.setTypeface(Typeface.DEFAULT,Typeface.BOLD);stamp.setSingleLine(true);stamp.setAutoSizeTextTypeUniformWithConfiguration(12,18,1,android.util.TypedValue.COMPLEX_UNIT_SP);stamp.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);stamp.setPadding(dp(1),0,dp(1),0);line.addView(stamp,new LinearLayout.LayoutParams(0,dp(30),1));TextView elapsed=text(delta,12,MUTED);elapsed.setSingleLine(true);elapsed.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);elapsed.setPadding(dp(1),0,dp(1),0);line.addView(elapsed,new LinearLayout.LayoutParams(-2,-2));card.addView(line);}col++;}
        if(r!=null)while(col%3!=0){LinearLayout.LayoutParams blank=new LinearLayout.LayoutParams(0,0,1);blank.setMargins(dp(2),dp(3),dp(2),dp(3));r.addView(new View(this),blank);col++;}if(times.isEmpty())root.addView(text("기록이 없습니다.",16,MUTED));
    }
    void chart(int[] values,boolean hourly,boolean expanded){
        Chart v=new Chart(values,hourly,expanded);
        if(expanded){HorizontalScrollView sc=new HorizontalScrollView(this);sc.setFillViewport(true);sc.setHorizontalScrollBarEnabled(true);sc.addView(v,new FrameLayout.LayoutParams(dp(24*56+72),dp(260)));root.addView(sc,new LinearLayout.LayoutParams(-1,dp(260)));}
        else root.addView(v,new LinearLayout.LayoutParams(-1,dp(260)));
    }
    class NavIcon extends View {
        final int kind,color; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        NavIcon(int kind,int color){super(MainActivity.this);this.kind=kind;this.color=color;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/24f,getHeight()/24f);p.setColor(color);p.setStrokeWidth(1.7f);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
            if(kind==0){c.drawRoundRect(3,5,21,21,2,2,p);c.drawLine(3,10,21,10,p);c.drawLine(8,3,8,7,p);c.drawLine(16,3,16,7,p);c.drawLine(8,14,10,14,p);c.drawLine(14,14,16,14,p);c.drawLine(8,17,10,17,p);}
            else if(kind==1){c.drawLine(4,21,21,21,p);c.drawLine(4,3,4,21,p);p.setStyle(Paint.Style.FILL);c.drawRect(7,12,10,19,p);c.drawRect(12,5,15,19,p);c.drawRect(17,9,20,19,p);}
            else{for(int y=5;y<=19;y+=7){c.drawCircle(4,y,.8f,p);c.drawLine(8,y,21,y,p);}}c.restore();}
    }
    class Chart extends View {
        final int[] values; final boolean hourly,expanded; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Chart(int[] a,boolean h,boolean e){super(MainActivity.this);values=a;hourly=h;expanded=e;setLayerType(View.LAYER_TYPE_SOFTWARE,null);setContentDescription(h?"시간대별 클릭 횟수 그래프":"일별 클릭 횟수 그래프");}
        float sp(float n){return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,n,getResources().getDisplayMetrics());}
        void label(Canvas c,String s,float x,float y,float size,int color,Paint.Align align){p.setColor(color);p.setTextAlign(align);p.setTextSize(size);c.drawText(s,x,y,p);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);if(values.length==0)return;
            int peak=0;for(int n:values)peak=Math.max(peak,n);
            long max=Math.max(10L,((peak+4L)/5)*5);
            float axisSize=sp(11),plotLabelSize=sp(12);
            p.setTextSize(axisSize);
            float left=dp(5)+p.measureText(String.valueOf(max))+dp(8),right=getWidth()-dp(5),top=sp(17)+dp(7),bottom=getHeight()-sp(24)-dp(8);
            float step=(right-left)/values.length,plotHeight=bottom-top;if(step<=0||plotHeight<=0)return;
            // Draw five-count grid lines unless the physical screen cannot separate them.
            long gridStride=Math.max(1L,(long)Math.ceil((max/5.0)*dp(2)/plotHeight));
            long labelStride=Math.max(gridStride,(long)Math.ceil((max/5.0)*(axisSize+dp(5))/plotHeight));
            long gridStep=gridStride*5;
            p.setStrokeWidth(dp(1));
            for(long n=0;n<=max;n+=gridStep){float y=bottom-(float)(n/(double)max)*plotHeight;p.setColor(0xff484848);p.setPathEffect(new DashPathEffect(new float[]{dp(3),dp(4)},0));c.drawLine(left,y,right,y,p);p.setPathEffect(null);}
            for(long n=0;n<max;n+=labelStride*5){float y=bottom-(float)(n/(double)max)*plotHeight;if(n==0||max-n>=labelStride*5)label(c,""+n,left-dp(4),y+axisSize*.34f,axisSize,MUTED,Paint.Align.RIGHT);}
            label(c,""+max,left-dp(4),top+axisSize*.34f,axisSize,MUTED,Paint.Align.RIGHT);
            p.setColor(0xff484848);p.setPathEffect(new DashPathEffect(new float[]{dp(3),dp(4)},0));c.drawLine(left,top,right,top,p);p.setPathEffect(null);
            p.setTextSize(axisSize);float tickWidth=p.measureText("00")+dp(4);
            int tickStride=expanded?1:Math.max(1,(int)Math.ceil(tickWidth/step));
            if(!expanded)tickStride=Math.max(tickStride,hourly?3:5);
            for(int i=0;i<values.length;i++){
                int n=values[i];float x=left+(i+.5f)*step,y=bottom-(float)(n/(double)max)*plotHeight;
                if(n>0){p.setColor(LAV);c.drawRoundRect(x-step*.34f,y,x+step*.34f,bottom,dp(1),dp(1),p);String value=""+n;p.setTextSize(plotLabelSize);float width=p.measureText(value);float size=Math.min(plotLabelSize,plotLabelSize*(step-dp(1))/Math.max(1,width));if(size>=sp(8))label(c,value,x,y-dp(3),size,WHITE,Paint.Align.CENTER);}
                boolean last=i==values.length-1;boolean tick=(i%tickStride==0&&(last||((values.length-1-i)*step>=tickWidth)))||last;
                if(tick)label(c,hourly?String.format(Locale.ROOT,"%02d",i):""+(i+1),x,bottom+axisSize+dp(4),axisSize,MUTED,Paint.Align.CENTER);
            }
            label(c,hourly?"시간 (시)":"날짜 (일)",(left+right)/2,getHeight()-dp(3),sp(10),MUTED,Paint.Align.CENTER);
        }
    }
}
