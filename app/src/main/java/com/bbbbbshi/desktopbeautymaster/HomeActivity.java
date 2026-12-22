package com.bbbbbshi.desktopbeautymaster;

import android.app.Activity;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

public class HomeActivity extends Activity {
    private LinearLayout page;
    private int dp(float x) { return (int)(x*getResources().getDisplayMetrics().density+0.5f); }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        getWindow().getDecorView().setSystemUiVisibility(0);
        render();
    }
    @Override protected void onResume() { super.onResume(); if(page!=null) render(); }
    private void render() {
        page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16),dp(20),dp(16),dp(12)); page.setBackgroundColor(Color.TRANSPARENT);
        TextClock clock=new TextClock(this); clock.setFormat12Hour("hh:mm"); clock.setFormat24Hour("HH:mm");
        clock.setTextSize(48); clock.setTextColor(Color.WHITE); clock.setShadowLayer(dp(4),0,dp(1),Color.BLACK);
        page.addView(clock);
        TextClock date=new TextClock(this); date.setFormat12Hour("MM月dd日 EEEE"); date.setFormat24Hour("MM月dd日 EEEE");
        date.setTextSize(16); date.setTextColor(Color.WHITE); date.setShadowLayer(dp(3),0,dp(1),Color.BLACK); page.addView(date);
        View space=new View(this); page.addView(space,new LinearLayout.LayoutParams(-1,0,1));
        ScrollView scroll=new ScrollView(this); LinearLayout grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL); scroll.addView(grid);
        page.addView(scroll,new LinearLayout.LayoutParams(-1,0,2));
        android.content.SharedPreferences prefs=getSharedPreferences("desktop_theme",MODE_PRIVATE);
        int cols=Math.max(3,Math.min(7,prefs.getInt("columns",4)));
        int size=Math.max(40,Math.min(76,prefs.getInt("iconDp",54)));
        Intent query=new Intent(Intent.ACTION_MAIN); query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps=getPackageManager().queryIntentActivities(query,0);
        apps.sort((a,b)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
        LinearLayout row=null;
        for(int i=0;i<apps.size();i++) {
            if(i%cols==0) { row=new LinearLayout(this); grid.addView(row); }
            ResolveInfo app=apps.get(i);
            LinearLayout cell=new LinearLayout(this); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(2),dp(8),dp(2),dp(8));
            ImageView icon=new ImageView(this); icon.setImageDrawable(app.loadIcon(getPackageManager()));
            int actual=Math.min(size,(getResources().getDisplayMetrics().widthPixels/cols)*160/getResources().getDisplayMetrics().densityDpi-4);
            actual=Math.max(24,actual);
            cell.addView(icon,new LinearLayout.LayoutParams(dp(actual),dp(actual)));
            TextView label=new TextView(this); label.setText(app.loadLabel(getPackageManager())); label.setTextSize(11);
            label.setTextColor(Color.WHITE); label.setGravity(Gravity.CENTER); label.setSingleLine(true); label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            label.setShadowLayer(dp(3),0,dp(1),Color.BLACK); cell.addView(label,new LinearLayout.LayoutParams(-1,-2));
            row.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
            cell.setOnClickListener(v->{ try { Intent launch=new Intent(Intent.ACTION_MAIN); launch.addCategory(Intent.CATEGORY_LAUNCHER); launch.setComponent(new ComponentName(app.activityInfo.packageName,app.activityInfo.name)); launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch); } catch(Exception e){ Toast.makeText(this,"无法打开应用",Toast.LENGTH_SHORT).show(); } });
        }
        Button settings=new Button(this); settings.setText("美化设置"); settings.setOnClickListener(v->startActivity(new Intent(this,MainActivity.class)));
        page.addView(settings,new LinearLayout.LayoutParams(-1,dp(48))); setContentView(page);
    }
}
