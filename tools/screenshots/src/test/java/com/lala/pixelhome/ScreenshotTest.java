package com.lala.pixelhome;

import static org.robolectric.Shadows.shadowOf;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import org.robolectric.RuntimeEnvironment;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.LooperMode;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

/**
 * Renders the real HomeView with Robolectric's native graphics and saves PNGs for the README.
 * Fake apps are registered so the app pages and search have something to show.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "pt-rBR-w400dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
public class ScreenshotTest {

    static final String[][] APPS = {
            {"WhatsApp", "#25D366"}, {"YouTube", "#FF3B30"}, {"Instagram", "#C13584"},
            {"Spotify", "#1DB954"}, {"Netflix", "#E50914"}, {"Google Maps", "#4285F4"},
            {"Telegram", "#2AA3DF"}, {"TikTok", "#111111"}, {"Gmail", "#EA4335"},
            {"Chrome", "#FBBC05"}, {"Calculadora", "#8E8E93"}, {"Minecraft", "#5B8731"},
            {"Roblox", "#393B3D"}, {"Stardew Valley", "#E7A33E"}, {"Pinterest", "#E60023"},
            {"Duolingo", "#58CC02"}, {"Nubank", "#820AD1"}, {"Uber", "#000000"},
    };

    static final int W = 800, H = 1720;
    File out;
    MainActivity activity;
    HomeView home;

    @Before
    public void setUp() throws Exception {
        Locale.setDefault(new Locale("pt", "BR"));
        out = new File(System.getProperty("screenshots.out", "docs"));
        out.mkdirs();
        Context ctx = RuntimeEnvironment.getApplication();

        Intent launcher = new Intent(Intent.ACTION_MAIN);
        launcher.addCategory(Intent.CATEGORY_LAUNCHER);
        for (String[] a : APPS) {
            String pkg = "com.example." + a[0].toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
            ResolveInfo ri = new ResolveInfo();
            ri.nonLocalizedLabel = a[0];
            ri.activityInfo = new ActivityInfo();
            ri.activityInfo.packageName = pkg;
            ri.activityInfo.name = pkg + ".Main";
            ri.activityInfo.applicationInfo = new ApplicationInfo();
            ri.activityInfo.applicationInfo.packageName = pkg;
            shadowOf(ctx.getPackageManager()).addResolveInfoForIntent(launcher, ri);
        }

        SharedPreferences p = ctx.getSharedPreferences("home", Context.MODE_PRIVATE);
        String games = "com.example.minecraft/com.example.minecraft.Main\n"
                + "com.example.roblox/com.example.roblox.Main\n"
                + "com.example.stardewvalley/com.example.stardewvalley.Main";
        p.edit()
                .putString("name", "lala")
                .putInt("theme", 0)
                .putBoolean("wallpaper", false)
                .putInt("24h", 1)
                .putString("favs", "ess:0\ness:1\ness:2\ness:3\ness:5\n"
                        + "com.example.whatsapp/com.example.whatsapp.Main\ngrp:jogos\ness:7")
                .putString("grp:jogos:name", "Jogos")
                .putString("grp:jogos:apps", games)
                .putString("hidden", "com.example.tiktok/com.example.tiktok.Main\n"
                        + "com.example.netflix/com.example.netflix.Main\n"
                        + "com.example.uber/com.example.uber.Main")
                .commit();

        activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        home = (HomeView) ((ViewGroup) activity.findViewById(android.R.id.content)).getChildAt(0);
        home.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY));
        home.layout(0, 0, W, H);
        home.setBattery(76, false);

        // wait for the background app loading to finish
        for (int i = 0; i < 100 && ((List<?>) get("apps")).size() < APPS.length; i++) {
            Thread.sleep(30);
            shadowOf(Looper.getMainLooper()).idle();
        }
        // real devices use the app's own icon; here we paint simple stand-ins
        for (Object o : (List<?>) get("apps")) {
            HomeView.AppEntry e = (HomeView.AppEntry) o;
            e.icon = fakeIcon(e.label);
            e.iconLoading = true;
        }
        call("rebuildPages");
    }

    Bitmap fakeIcon(String label) {
        int color = Color.GRAY;
        for (String[] a : APPS) if (a[0].equals(label)) color = Color.parseColor(a[1]);
        Bitmap b = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        c.drawRoundRect(1, 1, 23, 23, 6, 6, p);
        p.setColor(Color.WHITE);
        p.setTextSize(15);
        p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText(label.substring(0, 1), 12, 17.5f, p);
        return b;
    }

    // ------------------------------------------------------------ reflection

    Object get(String f) throws Exception {
        Field fl = HomeView.class.getDeclaredField(f);
        fl.setAccessible(true);
        return fl.get(home);
    }

    void set(String f, Object v) throws Exception {
        Field fl = HomeView.class.getDeclaredField(f);
        fl.setAccessible(true);
        fl.set(home, v);
    }

    void call(String m, Object... args) throws Exception {
        for (Method mt : HomeView.class.getDeclaredMethods()) {
            if (mt.getName().equals(m) && mt.getParameterCount() == args.length) {
                mt.setAccessible(true);
                mt.invoke(home, args);
                return;
            }
        }
        throw new NoSuchMethodException(m);
    }

    void theme(int i) throws Exception {
        set("themeIndex", i);
        set("theme", HomeView.THEMES[i]);
    }

    // --------------------------------------------------------------- render

    Bitmap render(boolean wallpaper) throws Exception {
        shadowOf(Looper.getMainLooper()).idle();
        Bitmap b = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        if (wallpaper) drawWallpaper(c);
        home.draw(c);
        Dialog d = (Dialog) get("popup");
        if (d != null && d.isShowing()) {
            c.drawColor(0x4D000000);
            View decor = d.getWindow().getDecorView();
            decor.measure(View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.AT_MOST));
            decor.layout(0, 0, decor.getMeasuredWidth(), decor.getMeasuredHeight());
            int top = (d.getWindow().getAttributes().gravity & android.view.Gravity.TOP)
                    == android.view.Gravity.TOP ? 0 : (H - decor.getMeasuredHeight()) / 2;
            c.save();
            c.translate(0, top);
            decor.draw(c);
            c.restore();
        }
        return b;
    }

    /** A pixel-art night sky standing in for the user's own wallpaper. */
    void drawWallpaper(Canvas c) {
        int[] sky = {0xFF2B1F4F, 0xFF3D2A6B, 0xFF5B3A86, 0xFF84509A, 0xFFB5689E, 0xFFE38E9C, 0xFFF6B99A};
        float band = H * 0.62f / sky.length;
        Paint p = new Paint();
        for (int i = 0; i < sky.length; i++) {
            p.setColor(sky[i]);
            c.drawRect(0, i * band, W, (i + 1) * band + 1, p);
        }
        p.setColor(0xFFF6B99A);
        c.drawRect(0, sky.length * band, W, H, p);
        p.setColor(0xFFFFF4D6);
        for (int i = 0; i < 40; i++) {
            int x = (i * 197) % W, y = (int) ((i * 89) % (H * 0.45f));
            int s = (i % 3 == 0) ? 6 : 4;
            c.drawRect(x, y, x + s, y + s, p);
        }
        // moon
        p.setColor(0xFFFFF1C9);
        int mx = W - 220, my = 260, r = 70, step = 10;
        for (int y = -r; y <= r; y += step) {
            for (int x = -r; x <= r; x += step) {
                if (x * x + y * y <= r * r) c.drawRect(mx + x, my + y, mx + x + step, my + y + step, p);
            }
        }
        // hills
        int[] hills = {0xFF7A5C8F, 0xFF5E4775, 0xFF3F3358};
        for (int h = 0; h < hills.length; h++) {
            p.setColor(hills[h]);
            float base = H * (0.58f + h * 0.12f);
            for (int x = 0; x < W; x += 10) {
                float y = base + (float) (Math.sin((x + h * 170) / (120.0 + h * 40)) * 50);
                y = Math.round(y / 10f) * 10;
                c.drawRect(x, y, x + 10, H, p);
            }
        }
    }

    void save(Bitmap b, String name) throws Exception {
        try (FileOutputStream fo = new FileOutputStream(new File(out, name))) {
            b.compress(Bitmap.CompressFormat.PNG, 100, fo);
        }
    }

    // ---------------------------------------------------------------- shots

    @Test
    public void screenshots() throws Exception {
        save(render(false), "home.png");

        set("menuOpen", true);
        save(render(false), "start-menu.png");
        set("menuOpen", false);

        home.openSearch();
        Dialog d = (Dialog) get("popup");
        EditText et = findEdit(d.getWindow().getDecorView());
        et.setText("wats");
        save(render(false), "search.png");
        et.setText("spotfy");
        save(render(false), "search-typo.png");
        d.dismiss();

        call("openHidden");
        save(render(false), "hidden.png");
        ((Dialog) get("popup")).dismiss();

        // long-press menu of an app in the app list
        home.openGroup("jogos");
        save(render(false), "group.png");
        ((Dialog) get("popup")).dismiss();

        set("useWallpaper", true);
        call("setMinimized", false, true);
        save(render(true), "wallpaper.png");
        call("setMinimized", true, true);
        save(render(true), "desktop.png");
        call("setMinimized", false, false);
        set("useWallpaper", false);

        // themes side by side
        int[] ids = {1, 2, 3, 4};
        Bitmap all = Bitmap.createBitmap(W * ids.length / 2 + (ids.length - 1) * 16, H / 2, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(all);
        for (int i = 0; i < ids.length; i++) {
            theme(ids[i]);
            Bitmap b = render(false);
            int x = i * (W / 2 + 16);
            c.drawBitmap(b, null, new Rect(x, 0, x + W / 2, H / 2), new Paint(Paint.FILTER_BITMAP_FLAG));
        }
        save(all, "themes.png");
        theme(0);
    }

    EditText findEdit(View v) {
        if (v instanceof EditText) return (EditText) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                EditText e = findEdit(g.getChildAt(i));
                if (e != null) return e;
            }
        }
        return null;
    }
}
