package com.bbbbbshi.desktopbeautymaster;

import android.app.*;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

public class HomeActivity extends Activity {
    private LinearLayout page;
    private SharedPreferences prefs;
    private int cols, rows=4;
    private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("desktop_theme",MODE_PRIVATE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        render();
    }
    @Override protected void onResume(){super.onResume(); if(page!=null) render();}
    private List<ResolveInfo> apps(){
        Intent q=new Intent(Intent.ACTION_MAIN); q.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> a=getPackageManager().queryIntentActivities(q,0);
        a.sort((x,y)->x.loadLabel(getPackageManager()).toString().compareToIgnoreCase(y.loadLabel(getPackageManager()).toString())); return a;
    }
    private String key(ResolveInfo a){return a.activityInfo.packageName+"/"+a.activityInfo.name;}
    private void render(){
        cols=Math.max(3,Math.min(7,prefs.getInt("columns",4)));
        page=new LinearLayout(this); page.setOrientation(1); page.setPadding(dp(12),dp(20),dp(12),dp(8));
        TextClock clock=new TextClock(this); clock.setFormat12Hour("hh:mm"); clock.setFormat24Hour("HH:mm");
        clock.setTextSize(48); clock.setTextColor(Color.WHITE); clock.setShadowLayer(dp(4),0,dp(1),Color.BLACK); page.addView(clock);
        TextClock date=new TextClock(this); date.setFormat12Hour("MM月dd日 EEEE"); date.setFormat24Hour("MM月dd日 EEEE");
        date.setTextSize(16); date.setTextColor(Color.WHITE); date.setShadowLayer(dp(3),0,dp(1),Color.BLACK); page.addView(date);
        Map<String,ResolveInfo> all=new HashMap<>(); for(ResolveInfo a:apps()) all.put(key(a),a);
        Set<String> fav=prefs.getStringSet("home_favorites",Collections.emptySet());
        List<String> ordered=new ArrayList<>(fav); Collections.sort(ordered);
        Set<String> used=new HashSet<>(); LinearLayout grid=new LinearLayout(this); grid.setOrientation(1);
        page.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        for(int r=0;r<rows;r++){
            LinearLayout line=new LinearLayout(this); grid.addView(line,new LinearLayout.LayoutParams(-1,0,1));
            for(int c=0;c<cols;c++){
                int slot=r*cols+c; FrameLayout cell=new FrameLayout(this); line.addView(cell,new LinearLayout.LayoutParams(0,-1,1));
                String k=prefs.getString("slot_"+slot,"");
                if(!fav.contains(k)||!all.containsKey(k)||used.contains(k)) k="";
                if(k.isEmpty()) for(String candidate:ordered) {
                    if(!used.contains(candidate)&&all.containsKey(candidate)&&!hasSlot(candidate)){k=candidate;break;}
                }
                if(!k.isEmpty()){
                    used.add(k); ResolveInfo a=all.get(k); cell.addView(icon(a),new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));
                    cell.setOnClickListener(v->launch(a)); cell.setOnLongClickListener(v->{menu(a,slot);return true;});
                } else cell.setOnLongClickListener(v->{pick(slot);return true;});
            }
        }
        LinearLayout dock=new LinearLayout(this); page.addView(dock,new LinearLayout.LayoutParams(-1,dp(56)));
        Button add=new Button(this); add.setText("添加图标"); add.setOnClickListener(v->pick(-1)); dock.addView(add,new LinearLayout.LayoutParams(0,-1,1));
        Button settings=new Button(this); settings.setText("美化设置"); settings.setOnClickListener(v->startActivity(new Intent(this,MainActivity.class))); dock.addView(settings,new LinearLayout.LayoutParams(0,-1,1));
        page.setOnLongClickListener(v->{pick(-1);return true;}); setContentView(page);
    }
    private boolean hasSlot(String k){for(int i=0;i<rows*cols;i++) if(k.equals(prefs.getString("slot_"+i,""))) return true; return false;}
    private LinearLayout icon(ResolveInfo a){
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setGravity(Gravity.CENTER);
        ImageView im=new ImageView(this); im.setImageDrawable(a.loadIcon(getPackageManager()));
        int size=Math.min(prefs.getInt("iconDp",54),(int)(getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density/cols)-4);
        size=Math.max(24,size); box.addView(im,new LinearLayout.LayoutParams(dp(size),dp(size)));
        TextView t=new TextView(this); t.setText(a.loadLabel(getPackageManager())); t.setTextSize(11); t.setTextColor(Color.WHITE); t.setGravity(Gravity.CENTER); t.setSingleLine(true); t.setEllipsize(android.text.TextUtils.TruncateAt.END); t.setShadowLayer(dp(3),0,dp(1),Color.BLACK); box.addView(t,new LinearLayout.LayoutParams(-1,-2)); return box;
    }
    private void launch(ResolveInfo a){try{Intent i=new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER); i.setComponent(new ComponentName(a.activityInfo.packageName,a.activityInfo.name)); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i);}catch(Exception e){Toast.makeText(this,"无法打开应用",0).show();}}
    private void pick(int slot){
        List<ResolveInfo> a=apps(); String[] names=new String[a.size()]; for(int i=0;i<a.size();i++) names[i]=a.get(i).loadLabel(getPackageManager()).toString();
        new AlertDialog.Builder(this).setTitle("添加应用到桌面").setItems(names,(d,i)->{
            String k=key(a.get(i)); Set<String> f=new HashSet<>(prefs.getStringSet("home_favorites",Collections.emptySet()));
            if(f.contains(k)){Toast.makeText(this,"该图标已在桌面",0).show();return;}
            int target=slot;
            if(target<0){for(int n=0;n<rows*cols;n++) if(prefs.getString("slot_"+n,"").isEmpty()){target=n;break;}}
            if(target<0){Toast.makeText(this,"桌面已满，请先移除图标",0).show();return;}
            f.add(k); prefs.edit().putStringSet("home_favorites",f).putString("slot_"+target,k).apply(); render();
        }).setNegativeButton("取消",null).show();
    }
    private void menu(ResolveInfo a,int slot){
        new AlertDialog.Builder(this).setTitle(a.loadLabel(getPackageManager())).setItems(new String[]{"移动图标","从桌面移除"},(d,i)->{
            if(i==1){Set<String> f=new HashSet<>(prefs.getStringSet("home_favorites",Collections.emptySet())); f.remove(key(a)); prefs.edit().putStringSet("home_favorites",f).remove("slot_"+slot).apply(); render();}
            else move(a,slot);
        }).show();
    }
    private void move(ResolveInfo a,int from){
        String[] cells=new String[rows*cols]; for(int i=0;i<cells.length;i++) cells[i]="第 "+(i/cols+1)+" 行，第 "+(i%cols+1)+" 列";
        new AlertDialog.Builder(this).setTitle("选择目标位置").setItems(cells,(d,to)->{
            if(to==from)return; String other=prefs.getString("slot_"+to,"");
            prefs.edit().putString("slot_"+from,other).putString("slot_"+to,key(a)).apply(); render();
        }).show();
    }
}
