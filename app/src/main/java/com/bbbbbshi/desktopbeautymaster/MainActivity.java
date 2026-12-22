package com.bbbbbshi.desktopbeautymaster;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_WALLPAPER = 41;
    private SharedPreferences prefs;
    private LinearLayout root, appGrid;
    private int background = 0xFF121622, foreground = Color.WHITE, accent = 0xFF6A9CFF;
    private int columns = 4, iconDp = 54;
    private String theme = "科技蓝";
    private TextView clock;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private Button button(String value) {
        Button b = new Button(this); b.setText(value); b.setTextColor(Color.WHITE); b.setAllCaps(false);
        b.setBackground(rounded(accent, 16)); return b;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("desktop_theme", MODE_PRIVATE);
        columns = prefs.getInt("columns", 4); iconDp = prefs.getInt("iconDp", 54);
        theme = prefs.getString("theme", "科技蓝"); applyTheme(theme); buildHome();
    }

    private void buildHome() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(12)); root.setBackgroundColor(background);
        root.addView(text("桌面美化大师", 25, foreground, true));
        TextView desc = text("把手机桌面，变成喜欢的样子", 13, 0xFFB6C0D4, false);
        root.addView(desc);
        clock = text("", 42, foreground, true); clock.setPadding(0, dp(24), 0, dp(2)); root.addView(clock);
        root.addView(text("自定义桌面 · 无需 Root", 13, 0xFFB6C0D4, false));

        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button wallpaper = button("更换壁纸"); wallpaper.setOnClickListener(v -> chooseWallpaper());
        Button settings = button("桌面设置"); settings.setOnClickListener(v -> showSettings());
        actions.addView(wallpaper, new LinearLayout.LayoutParams(0, dp(50), 1));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, dp(50), 1); sp.leftMargin = dp(8);
        actions.addView(settings, sp);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2); ap.topMargin = dp(18); root.addView(actions, ap);

        Button home = button("选择默认桌面");
        home.setOnClickListener(v -> {
            try { startActivity(new Intent(android.provider.Settings.ACTION_HOME_SETTINGS)); }
            catch (Exception e) { Toast.makeText(this, "请在系统设置中搜索默认桌面", Toast.LENGTH_LONG).show(); }
        });
        root.addView(home, new LinearLayout.LayoutParams(-1, dp(48)));
        Button system = button("打开系统设置");
        system.setOnClickListener(v -> {
            try { startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); }
            catch (Exception e) { Toast.makeText(this, "无法打开设置", Toast.LENGTH_SHORT).show(); }
        });
        root.addView(system, new LinearLayout.LayoutParams(-1, dp(48)));
        TextView heading = text("我的应用", 18, foreground, true); heading.setPadding(0, dp(22), 0, dp(10)); root.addView(heading);
        ScrollView scroll = new ScrollView(this); appGrid = new LinearLayout(this); appGrid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appGrid); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView footer = text("点击图标打开应用 · 长按查看应用信息", 11, 0xFF8994A9, false);
        footer.setGravity(Gravity.CENTER); footer.setPadding(0, dp(10), 0, dp(4)); root.addView(footer);
        setContentView(root); refreshApps(); updateClock();
    }

    private void updateClock() {
        clock.setText(new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(new java.util.Date()));
        clock.postDelayed(() -> { if (!isFinishing() && clock != null) updateClock(); }, 30000);
    }

    private void refreshApps() {
        appGrid.removeAllViews();
        Intent query = new Intent(Intent.ACTION_MAIN, null); query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<android.content.pm.ResolveInfo> apps = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(apps, Comparator.comparing(a -> a.loadLabel(getPackageManager()).toString(), String.CASE_INSENSITIVE_ORDER));
        int cellWidth = getResources().getDisplayMetrics().widthPixels / columns;
        GridLayout row = null;
        for (int i = 0; i < apps.size(); i++) {
            if (i % columns == 0) { row = new GridLayout(this); row.setColumnCount(columns); appGrid.addView(row, new LinearLayout.LayoutParams(-1, -2)); }
            android.content.pm.ResolveInfo info = apps.get(i);
            LinearLayout cell = new LinearLayout(this); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(4), dp(12), dp(4), dp(12));
            ImageView icon = new ImageView(this); icon.setImageDrawable(info.loadIcon(getPackageManager()));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER); cell.addView(icon, new LinearLayout.LayoutParams(dp(iconDp), dp(iconDp)));
            TextView label = text(info.loadLabel(getPackageManager()).toString(), 11, foreground, false);
            label.setGravity(Gravity.CENTER); label.setMaxLines(1); label.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(5); cell.addView(label, lp);
            final String pkg = info.activityInfo.packageName, cls = info.activityInfo.name;
            cell.setOnClickListener(v -> {
                Intent launch = new Intent(Intent.ACTION_MAIN); launch.addCategory(Intent.CATEGORY_LAUNCHER); launch.setClassName(pkg, cls);
                try { startActivity(launch); } catch (Exception e) { Toast.makeText(this, "无法打开应用", Toast.LENGTH_SHORT).show(); }
            });
            cell.setOnLongClickListener(v -> {
                startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg))); return true;
            });
            GridLayout.LayoutParams gl = new GridLayout.LayoutParams(); gl.width = Math.max(1, cellWidth - dp(8)); row.addView(cell, gl);
        }
    }

    private void chooseWallpaper() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT); pick.setType("image/*"); pick.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(pick, PICK_WALLPAPER);
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_WALLPAPER && resultCode == RESULT_OK && data != null) {
            try (InputStream in = getContentResolver().openInputStream(data.getData())) {
                WallpaperManager.getInstance(this).setStream(in);
                Toast.makeText(this, "壁纸已设置", Toast.LENGTH_SHORT).show();
            } catch (Exception e) { Toast.makeText(this, "设置失败，请换一张图片试试", Toast.LENGTH_LONG).show(); }
        }
    }

    private void showSettings() {
        ScrollView sc = new ScrollView(this);
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(24), dp(20), dp(24)); panel.setBackgroundColor(background);
        panel.addView(text("桌面设置", 24, foreground, true));
        TextView themeTitle = text("选择主题", 16, foreground, true); themeTitle.setPadding(0, dp(22), 0, dp(8)); panel.addView(themeTitle);
        for (String t : new String[]{"科技蓝", "极简白", "动漫粉", "暗夜黑", "玻璃感"}) {
            Button b = button((theme.equals(t) ? "✓ " : "") + t);
            b.setOnClickListener(v -> { theme = t; prefs.edit().putString("theme", theme).apply(); applyTheme(theme); buildHome(); Toast.makeText(this, "主题已保存", Toast.LENGTH_SHORT).show(); });
            panel.addView(b, new LinearLayout.LayoutParams(-1, dp(48)));
        }
        TextView gridTitle = text("桌面列数：" + columns, 16, foreground, true); gridTitle.setPadding(0, dp(20), 0, dp(4)); panel.addView(gridTitle);
        SeekBar grid = new SeekBar(this); grid.setMax(4); grid.setProgress(columns - 3);
        grid.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { gridTitle.setText("桌面列数：" + (p + 3)); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { columns = s.getProgress() + 3; prefs.edit().putInt("columns", columns).apply(); }
        }); panel.addView(grid);
        TextView iconTitle = text("图标大小：" + iconDp + " dp", 16, foreground, true); iconTitle.setPadding(0, dp(16), 0, dp(4)); panel.addView(iconTitle);
        SeekBar icons = new SeekBar(this); icons.setMax(36); icons.setProgress(iconDp - 40);
        icons.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { iconTitle.setText("图标大小：" + (p + 40) + " dp"); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) { iconDp = icons.getProgress() + 40; prefs.edit().putInt("iconDp", iconDp).apply(); }
        }); panel.addView(icons);
        Button save = button("保存并返回桌面");
        save.setOnClickListener(v -> { prefs.edit().putInt("columns", columns).putInt("iconDp", iconDp).apply(); buildHome(); });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(52)); bp.topMargin = dp(24); panel.addView(save, bp);
        sc.addView(panel); setContentView(sc);
    }

    private void applyTheme(String t) {
        switch (t) {
            case "极简白": background = 0xFFF4F5F7; foreground = 0xFF20242B; accent = 0xFF566579; break;
            case "动漫粉": background = 0xFFFFEFF5; foreground = 0xFF522B40; accent = 0xFFE88DB5; break;
            case "暗夜黑": background = 0xFF090A0D; foreground = Color.WHITE; accent = 0xFF6657D9; break;
            case "玻璃感": background = 0xFF182A3A; foreground = Color.WHITE; accent = 0xFF4D9CA5; break;
            default: background = 0xFF121622; foreground = Color.WHITE; accent = 0xFF6A9CFF;
        }
    }
}
