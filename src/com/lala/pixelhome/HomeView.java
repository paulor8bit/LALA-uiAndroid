package com.lala.pixelhome;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.AlarmClock;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.InputFilter;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.Toast;

import java.text.Collator;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The whole home screen is drawn by this single view so every edge stays
 * crisp and "pixel" looking. Layout, drawing and hit testing live here.
 */
public class HomeView extends View {

    // ------------------------------------------------------------------ themes

    static final class Theme {
        final String name;
        final int bg1, bg2, win, line, shadow, title1, title2, accent, iconA, iconB, petBg, light, heart, bar;

        Theme(String name, int bg1, int bg2, int win, int line, int shadow, int title1, int title2,
              int accent, int iconA, int iconB, int petBg, int light, int heart, int bar) {
            this.name = name;
            this.bg1 = bg1;
            this.bg2 = bg2;
            this.win = win;
            this.line = line;
            this.shadow = shadow;
            this.title1 = title1;
            this.title2 = title2;
            this.accent = accent;
            this.iconA = iconA;
            this.iconB = iconB;
            this.petBg = petBg;
            this.light = light;
            this.heart = heart;
            this.bar = bar;
        }
    }

    static final Theme[] THEMES = {
            new Theme("Cozy Camp", 0xFFD5E2B8, 0xFFDDE8C4, 0xFFF5F0E4, 0xFF5E4B3C, 0xFFA89B7E,
                    0xFFCBD89E, 0xFFF2A688, 0xFFF4C870, 0xFFC9D79A, 0xFFF2A07E, 0xFFB8C9E6,
                    0xFFFFFFFF, 0xFFE04848, 0xFFC5D2D8),
            new Theme("Sakura Soda", 0xFFF6D6E0, 0xFFF9E2E9, 0xFFFFF8F3, 0xFF6B4552, 0xFFCBA2AE,
                    0xFFF6B7C8, 0xFFAED3EE, 0xFFFFD98E, 0xFFF8C5D3, 0xFFBFE0F2, 0xFFFDE6B0,
                    0xFFFFFFFF, 0xFFE8557A, 0xFFE9CBD6),
            new Theme("Mint Choco", 0xFFC9E9DA, 0xFFD3EEE2, 0xFFFBF6EC, 0xFF4A3426, 0xFF98BBA9,
                    0xFFA8DCC4, 0xFFD4A684, 0xFFF6D38A, 0xFFB9E4D0, 0xFFE6C6A8, 0xFFF4D9C2,
                    0xFFFFFFFF, 0xFFD9534F, 0xFFBFD9CC),
            new Theme("Midnight", 0xFF2B2D4F, 0xFF313459, 0xFFEAE5F6, 0xFF2A2340, 0xFF14142A,
                    0xFF9EA6E8, 0xFFE89EC6, 0xFFF7D774, 0xFFB5BCF0, 0xFFF2B5D4, 0xFF6C78B8,
                    0xFFFFFFFF, 0xFFFF6B8B, 0xFF9C9FCB),
            new Theme("Lemon Tea", 0xFFF3E6B3, 0xFFF7ECC2, 0xFFFFFBEF, 0xFF5B4630, 0xFFC4AE78,
                    0xFFF0D77A, 0xFF9FC7A0, 0xFFFFB870, 0xFFF4E19A, 0xFFB7DDB4, 0xFFF7C9A8,
                    0xFFFFFFFF, 0xFFE0593E, 0xFFE3D6A8),
    };

    // -------------------------------------------------------------- pixel art

    static final String[] HEART = {
            ".xx.xx.",
            "xxxxxxx",
            "xxxxxxx",
            ".xxxxx.",
            "..xxx..",
            "...x...",
    };

    static final String[] FLOWER = {
            "..xxx..",
            ".x.x.x.",
            "xx.x.xx",
            "xxxxxxx",
            "xx.x.xx",
            ".x.x.x.",
            "..xxx..",
    };

    static final String[] CAT_TOP = {
            "................",
            ".o.........o....",
            ".oo.......oo....",
            ".opo.....opo....",
            ".owwooooowwo....",
            ".owwwwwwwwwo....",
            ".owewwwwwewo....",
            ".owwwwpwwwwo....",
            ".opwwwwwwwpo....",
            "..owwwwwwwo.....",
    };
    static final String[] CAT_TOP_BLINK = {
            "................",
            ".o.........o....",
            ".oo.......oo....",
            ".opo.....opo....",
            ".owwooooowwo....",
            ".owwwwwwwwwo....",
            ".owowwwwwowo....",
            ".owwwwpwwwwo....",
            ".opwwwwwwwpo....",
            "..owwwwwwwo.....",
    };
    static final String[] CAT_BOTTOM_A = {
            ".owwwwwwwwwo..o.",
            ".owwwwwwwwwo.owo",
            ".owwwwwwwwwoowo.",
            ".owowwwwwowwwo..",
            ".owowwwwwowoo...",
            "..ooooooooo.....",
    };
    static final String[] CAT_BOTTOM_B = {
            ".owwwwwwwwwo....",
            ".owwwwwwwwwo....",
            ".owwwwwwwwwo....",
            ".owowwwwwowooooo",
            ".owowwwwwowwwwwo",
            "..oooooooooooo..",
    };

    static final String[][] ICONS = {
            { // phone
                    "............",
                    "..xx........",
                    ".xxxx.......",
                    ".xxxx.......",
                    ".xxx........",
                    "..xxx.......",
                    "...xxx......",
                    "....xxx.xx..",
                    ".....xxxxxx.",
                    ".......xxxx.",
                    "........xx..",
                    "............"},
            { // messages
                    "............",
                    ".xxxxxxxxxx.",
                    ".x........x.",
                    ".x........x.",
                    ".x..x.x.x.x.",
                    ".x........x.",
                    ".x........x.",
                    ".xxxxxxxxxx.",
                    "...xx.......",
                    "...x........",
                    "............",
                    "............"},
            { // contacts
                    "............",
                    ".xxxxxxxxxx.",
                    ".x........x.",
                    ".x.xx.....x.",
                    ".x.xx.xxx.x.",
                    ".x........x.",
                    ".xxxx.xxx.x.",
                    ".xxxx.....x.",
                    ".x........x.",
                    ".xxxxxxxxxx.",
                    "............",
                    "............"},
            { // camera
                    "............",
                    "....xxx.....",
                    ".xxxxxxxxxx.",
                    ".x........x.",
                    ".x..xxxx..x.",
                    ".x.x....x.x.",
                    ".x.x....x.x.",
                    ".x..xxxx..x.",
                    ".x........x.",
                    ".xxxxxxxxxx.",
                    "............",
                    "............"},
            { // gallery
                    "............",
                    ".xxxxxxxxxx.",
                    ".x........x.",
                    ".x.xx.....x.",
                    ".x.xx.....x.",
                    ".x.....x..x.",
                    ".x....xxx.x.",
                    ".x.x.xxxxxx.",
                    ".xxxxxxxxxx.",
                    ".xxxxxxxxxx.",
                    "............",
                    "............"},
            { // music
                    "............",
                    "....xxxxxx..",
                    "....xxxxxx..",
                    "....x....x..",
                    "....x....x..",
                    "....x....x..",
                    "....x....x..",
                    "..xxx..xxx..",
                    ".xxxx.xxxx..",
                    ".xxxx.xxxx..",
                    "..xx...xx...",
                    "............"},
            { // browser
                    "............",
                    "....xxxx....",
                    "..xx.xx.xx..",
                    ".x..x..x..x.",
                    ".xxxxxxxxxx.",
                    ".x..x..x..x.",
                    ".x..x..x..x.",
                    ".xxxxxxxxxx.",
                    ".x..x..x..x.",
                    "..xx.xx.xx..",
                    "....xxxx....",
                    "............"},
            { // settings
                    "............",
                    ".....xx.....",
                    "..x.xxxx.x..",
                    "..xxxxxxxx..",
                    "...xx..xx...",
                    ".xxx....xxx.",
                    ".xxx....xxx.",
                    "...xx..xx...",
                    "..xxxxxxxx..",
                    "..x.xxxx.x..",
                    ".....xx.....",
                    "............"},
            { // store
                    "............",
                    "....xxxx....",
                    "...x....x...",
                    "...x....x...",
                    ".xxxxxxxxxx.",
                    ".x........x.",
                    ".x.x....x.x.",
                    ".x..xxxx..x.",
                    ".x........x.",
                    ".x........x.",
                    ".xxxxxxxxxx.",
                    "............"},
    };

    // ------------------------------------------------------------------- model

    static final class AppEntry {
        String label;
        ComponentName component; // null for built-in shortcuts
        int essential = -1;
        ResolveInfo info;
        Bitmap icon;
        boolean iconLoading;
    }

    // ------------------------------------------------------------- hit targets

    static final int T_NONE = -1;
    static final int T_START = 1;
    static final int T_BACK = 2;
    static final int T_NEXT = 3;
    static final int T_CLOCK = 4;
    static final int T_DATE = 5;
    static final int T_PET = 6;
    static final int T_MIN = 7;
    static final int T_CLOSE = 8;
    static final int T_NAME = 9;
    static final int T_BATTERY = 10;
    static final int T_MENU_TITLE = 11;
    static final int T_OUTSIDE_MENU = 12;
    static final int T_TILE = 100;
    static final int T_MENU_ITEM = 1000;

    static final int MI_SETTINGS = 0;
    static final int MI_THEME = 1;
    static final int MI_NAME = 2;
    static final int MI_CLOCK = 3;
    static final int MI_ALLAPPS = 4;
    static final int MI_HOME = 5;
    static final int MI_CREDITS = 6;
    static final int MENU_COUNT = 7;

    // ------------------------------------------------------------------- state

    private final SharedPreferences prefs;
    private final boolean pt;
    private final Typeface font;
    private final Paint fill = new Paint();
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bmpPaint = new Paint(); // no filtering -> chunky pixels
    private final float d, sp;
    private final int u;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final GestureDetector gestures;

    private Theme theme;
    private int themeIndex;
    private String userName;
    private int use24h; // -1 system, 0 = 12h, 1 = 24h
    private boolean clockCollapsed;

    private final List<AppEntry> essentials = new ArrayList<>();
    private List<AppEntry> apps = new ArrayList<>();
    private final List<List<AppEntry>> pages = new ArrayList<>();
    private int page;
    private float pageShift; // animated x-offset of the tile grid
    private ValueAnimator pageAnim;

    private int battery = -1;
    private boolean charging;
    private boolean running;
    private boolean menuOpen;
    private int pressed = T_NONE;
    private long heartUntil;
    private int tick;

    // layout rects
    private int W, H;
    private final RectF rTop = new RectF(), rClock = new RectF(), rClockTitle = new RectF();
    private final RectF rMin = new RectF(), rClose = new RectF(), rPet = new RectF();
    private final RectF rTime = new RectF(), rDate = new RectF();
    private final RectF rMenu = new RectF(), rMenuTitle = new RectF(), rGrid = new RectF();
    private final RectF rBar = new RectF(), rStart = new RectF(), rBack = new RectF(), rNext = new RectF();
    private final RectF rDots = new RectF(), rBattery = new RectF(), rName = new RectF();
    private final RectF rPopup = new RectF();
    private final RectF[] rItems = new RectF[MENU_COUNT];
    private float tileW, tileH, gap;
    private int cols = 3, rows = 3;
    private final RectF tmp = new RectF();

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            tick++;
            invalidate();
            if (running) handler.postDelayed(this, 500);
        }
    };

    public HomeView(Context ctx) {
        super(ctx);
        prefs = ctx.getSharedPreferences("home", Context.MODE_PRIVATE);
        pt = Locale.getDefault().getLanguage().equals("pt");
        Typeface tf;
        try {
            tf = Typeface.createFromAsset(ctx.getAssets(), "vt323.ttf");
        } catch (Exception e) {
            tf = Typeface.MONOSPACE;
        }
        font = tf;
        text.setTypeface(font);
        bmpPaint.setFilterBitmap(false);
        bmpPaint.setAntiAlias(false);
        fill.setAntiAlias(false);
        d = getResources().getDisplayMetrics().density;
        sp = getResources().getDisplayMetrics().scaledDensity;
        u = Math.max(2, Math.round(d));
        for (int i = 0; i < MENU_COUNT; i++) rItems[i] = new RectF();

        themeIndex = prefs.getInt("theme", 0) % THEMES.length;
        theme = THEMES[themeIndex];
        userName = prefs.getString("name", "lala");
        use24h = prefs.getInt("24h", -1);
        clockCollapsed = prefs.getBoolean("clockCollapsed", false);

        gestures = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                pressed = hitTest(e.getX(), e.getY());
                invalidate();
                return true;
            }

            @Override
            public boolean onSingleTapUp(MotionEvent e) {
                int t = hitTest(e.getX(), e.getY());
                pressed = T_NONE;
                onTap(t);
                invalidate();
                return true;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                int t = hitTest(e.getX(), e.getY());
                pressed = T_NONE;
                invalidate();
                if (t >= T_TILE && t < T_MENU_ITEM && !menuOpen) {
                    AppEntry a = tileAt(t - T_TILE);
                    if (a != null && a.component != null) {
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + a.component.getPackageName()));
                        launch(i);
                    }
                }
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (menuOpen || e1 == null) return false;
                float dx = e2.getX() - e1.getX();
                float dy = e2.getY() - e1.getY();
                if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 40 * d) {
                    pressed = T_NONE;
                    goPage(page + (dx < 0 ? 1 : -1));
                    return true;
                }
                if (dy > 80 * d && Math.abs(dy) > Math.abs(dx) * 1.5f) {
                    pressed = T_NONE;
                    expandNotifications();
                    return true;
                }
                return false;
            }
        });

        buildEssentials();
        reloadApps();
    }

    // --------------------------------------------------------------- lifecycle

    void setRunning(boolean r) {
        running = r;
        handler.removeCallbacks(ticker);
        if (r) {
            if (use24h < 0) invalidate();
            handler.post(ticker);
        } else {
            closeMenu();
        }
    }

    void shutdown() {
        handler.removeCallbacksAndMessages(null);
        worker.shutdownNow();
    }

    void setBattery(int level, boolean chg) {
        battery = level;
        charging = chg;
        invalidate();
    }

    void onHomePressed() {
        if (menuOpen) {
            closeMenu();
        } else {
            goPage(0);
        }
    }

    void onBack() {
        if (menuOpen) closeMenu();
        else if (page != 0) goPage(0);
    }

    private void closeMenu() {
        if (menuOpen) {
            menuOpen = false;
            invalidate();
        }
    }

    // ------------------------------------------------------------------- apps

    private String tr(String en, String ptText) {
        return pt ? ptText : en;
    }

    private void buildEssentials() {
        String[] en = {"Phone", "Messages", "Contacts", "Camera", "Gallery", "Music", "Browser", "Settings", "Store"};
        String[] p = {"Telefone", "Mensagens", "Contatos", "Câmera", "Galeria", "Música", "Navegador", "Ajustes", "Loja"};
        for (int i = 0; i < en.length; i++) {
            AppEntry a = new AppEntry();
            a.label = pt ? p[i] : en[i];
            a.essential = i;
            essentials.add(a);
        }
    }

    void reloadApps() {
        final Context ctx = getContext();
        worker.execute(new Runnable() {
            @Override
            public void run() {
                PackageManager pm = ctx.getPackageManager();
                Intent i = new Intent(Intent.ACTION_MAIN);
                i.addCategory(Intent.CATEGORY_LAUNCHER);
                List<ResolveInfo> list = pm.queryIntentActivities(i, 0);
                final List<AppEntry> out = new ArrayList<>();
                for (ResolveInfo ri : list) {
                    if (ri.activityInfo == null) continue;
                    if (ctx.getPackageName().equals(ri.activityInfo.packageName)) continue;
                    AppEntry a = new AppEntry();
                    CharSequence l = ri.loadLabel(pm);
                    a.label = l == null ? ri.activityInfo.packageName : l.toString();
                    a.component = new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name);
                    a.info = ri;
                    out.add(a);
                }
                final Collator c = Collator.getInstance();
                c.setStrength(Collator.PRIMARY);
                Collections.sort(out, new Comparator<AppEntry>() {
                    @Override
                    public int compare(AppEntry x, AppEntry y) {
                        return c.compare(x.label, y.label);
                    }
                });
                post(new Runnable() {
                    @Override
                    public void run() {
                        apps = out;
                        rebuildPages();
                        invalidate();
                    }
                });
            }
        });
    }

    private void rebuildPages() {
        pages.clear();
        int per = Math.max(1, cols * rows);
        List<AppEntry> cur = new ArrayList<>();
        for (AppEntry a : essentials) {
            if (cur.size() == per) {
                pages.add(cur);
                cur = new ArrayList<>();
            }
            cur.add(a);
        }
        if (!cur.isEmpty()) pages.add(cur);
        cur = new ArrayList<>();
        for (AppEntry a : apps) {
            if (cur.size() == per) {
                pages.add(cur);
                cur = new ArrayList<>();
            }
            cur.add(a);
        }
        if (!cur.isEmpty()) pages.add(cur);
        if (page >= pages.size()) page = Math.max(0, pages.size() - 1);
    }

    private int firstAppPage() {
        int per = Math.max(1, cols * rows);
        return (essentials.size() + per - 1) / per;
    }

    private AppEntry tileAt(int idx) {
        if (page < 0 || page >= pages.size()) return null;
        List<AppEntry> p = pages.get(page);
        return idx >= 0 && idx < p.size() ? p.get(idx) : null;
    }

    private void loadIcon(final AppEntry a) {
        if (a.iconLoading || a.info == null) return;
        a.iconLoading = true;
        final PackageManager pm = getContext().getPackageManager();
        worker.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap b = null;
                try {
                    Drawable dr = a.info.loadIcon(pm);
                    int s = 24; // low resolution on purpose: drawn without filtering
                    b = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
                    Canvas c = new Canvas(b);
                    dr.setBounds(0, 0, s, s);
                    dr.draw(c);
                } catch (Exception ignored) {
                }
                final Bitmap fb = b;
                post(new Runnable() {
                    @Override
                    public void run() {
                        a.icon = fb;
                        invalidate();
                    }
                });
            }
        });
    }

    // ----------------------------------------------------------------- actions

    private void launch(Intent i) {
        try {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
        } catch (ActivityNotFoundException e) {
            toast(tr("app not found :(", "app não encontrado :("));
        } catch (SecurityException e) {
            toast(tr("not allowed :(", "sem permissão :("));
        }
    }

    private void toast(String s) {
        Toast.makeText(getContext(), s, Toast.LENGTH_SHORT).show();
    }

    private void launchEssential(int which) {
        Context ctx = getContext();
        Intent i;
        switch (which) {
            case 0:
                i = new Intent(Intent.ACTION_DIAL);
                break;
            case 1:
                i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING);
                break;
            case 2:
                i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CONTACTS);
                break;
            case 3:
                i = new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
                break;
            case 4:
                i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY);
                break;
            case 5:
                i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC);
                break;
            case 6:
                i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER);
                break;
            case 7:
                i = new Intent(Settings.ACTION_SETTINGS);
                break;
            default:
                i = ctx.getPackageManager().getLaunchIntentForPackage("com.android.vending");
                if (i == null) {
                    i = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MARKET);
                }
                break;
        }
        launch(i);
    }

    private void launchApp(AppEntry a) {
        if (a.essential >= 0) {
            launchEssential(a.essential);
            return;
        }
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        i.setComponent(a.component);
        i.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        launch(i);
    }

    private void expandNotifications() {
        try {
            Object sb = getContext().getSystemService("statusbar");
            Class<?> c = Class.forName("android.app.StatusBarManager");
            c.getMethod("expandNotificationsPanel").invoke(sb);
        } catch (Throwable ignored) {
        }
    }

    private void goPage(int p) {
        if (pages.isEmpty()) return;
        if (p < 0) p = pages.size() - 1;
        if (p >= pages.size()) p = 0;
        if (p == page) return;
        final float from = (p > page ? 1 : -1) * rGrid.width() * 0.35f;
        page = p;
        if (pageAnim != null) pageAnim.cancel();
        pageAnim = ValueAnimator.ofFloat(from, 0f);
        pageAnim.setDuration(180);
        pageAnim.setInterpolator(new DecelerateInterpolator());
        pageAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator va) {
                pageShift = (Float) va.getAnimatedValue();
                invalidate();
            }
        });
        pageAnim.start();
    }

    private void onTap(int t) {
        if (menuOpen) {
            if (t >= T_MENU_ITEM) {
                menuAction(t - T_MENU_ITEM);
            } else if (t == T_START || t == T_OUTSIDE_MENU) {
                closeMenu();
            }
            return;
        }
        if (t >= T_TILE && t < T_MENU_ITEM) {
            AppEntry a = tileAt(t - T_TILE);
            if (a != null) launchApp(a);
            return;
        }
        switch (t) {
            case T_START:
                menuOpen = true;
                break;
            case T_BACK:
                goPage(page - 1);
                break;
            case T_NEXT:
                goPage(page + 1);
                break;
            case T_CLOCK:
                launch(new Intent(AlarmClock.ACTION_SHOW_ALARMS));
                break;
            case T_DATE: {
                launch(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR));
                break;
            }
            case T_PET:
                heartUntil = System.currentTimeMillis() + 1500;
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                break;
            case T_MIN:
            case T_MENU_TITLE:
                if (t == T_MIN || clockCollapsed) {
                    clockCollapsed = !clockCollapsed;
                    prefs.edit().putBoolean("clockCollapsed", clockCollapsed).apply();
                    relayout();
                }
                break;
            case T_CLOSE:
                toast(tr("can't close me! ♥", "não dá pra me fechar! ♥"));
                heartUntil = System.currentTimeMillis() + 1500;
                break;
            case T_NAME:
                askName();
                break;
            case T_BATTERY:
                launch(new Intent(Intent.ACTION_POWER_USAGE_SUMMARY));
                break;
            default:
                break;
        }
    }

    private void menuAction(int item) {
        switch (item) {
            case MI_SETTINGS:
                closeMenu();
                launch(new Intent(Settings.ACTION_SETTINGS));
                break;
            case MI_THEME:
                themeIndex = (themeIndex + 1) % THEMES.length;
                theme = THEMES[themeIndex];
                prefs.edit().putInt("theme", themeIndex).apply();
                invalidate();
                break; // keep the menu open so you can keep cycling
            case MI_NAME:
                closeMenu();
                askName();
                break;
            case MI_CLOCK:
                use24h = is24h() ? 0 : 1;
                prefs.edit().putInt("24h", use24h).apply();
                invalidate();
                break;
            case MI_ALLAPPS:
                closeMenu();
                goPage(Math.min(firstAppPage(), pages.size() - 1));
                break;
            case MI_HOME:
                closeMenu();
                launch(new Intent(Settings.ACTION_HOME_SETTINGS));
                break;
            case MI_CREDITS:
                closeMenu();
                new AlertDialog.Builder(getContext())
                        .setTitle("LALA Home ♥")
                        .setMessage(tr(
                                "A cozy pixel launcher.\n\nFont: VT323 by Peter Hull (SIL Open Font License).\nPixel art & code: made with love.\n\nTips:\n• swipe left/right to change pages\n• long-press an app for app info\n• swipe down to open notifications\n• tap the cat ♥",
                                "Um launcher pixel aconchegante.\n\nFonte: VT323 de Peter Hull (SIL Open Font License).\nPixel art e código: feitos com carinho.\n\nDicas:\n• deslize para os lados para trocar de página\n• segure um app para ver as informações\n• deslize para baixo para abrir as notificações\n• toque no gatinho ♥"))
                        .setPositiveButton("OK", null)
                        .show();
                break;
            default:
                break;
        }
    }

    private void askName() {
        final EditText et = new EditText(getContext());
        et.setSingleLine(true);
        et.setText(userName);
        et.setSelection(userName.length());
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        new AlertDialog.Builder(getContext())
                .setTitle(tr("Your name", "Seu nome"))
                .setView(et)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String s = et.getText().toString().trim();
                        if (s.isEmpty()) s = "lala";
                        userName = s;
                        prefs.edit().putString("name", s).apply();
                        invalidate();
                    }
                })
                .setNegativeButton(tr("Cancel", "Cancelar"), null)
                .show();
    }

    private boolean is24h() {
        if (use24h < 0) return DateFormat.is24HourFormat(getContext());
        return use24h == 1;
    }

    // ------------------------------------------------------------------ layout

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        W = w;
        H = h;
        relayout();
    }

    private void relayout() {
        if (W == 0 || H == 0) return;
        float pad = 10 * d;
        float titleH = 30 * d;

        rTop.set(0, 0, W, 30 * d);
        float y = rTop.bottom + 10 * d;

        float clockH = clockCollapsed ? titleH + 2 * u : Math.min(160 * d, H * 0.22f);
        rClock.set(pad, y, W - pad, y + clockH);
        rClockTitle.set(rClock.left + u, rClock.top + u, rClock.right - u, rClock.top + titleH);
        float bs = titleH - 10 * d;
        rClose.set(rClockTitle.right - 6 * d - bs, rClockTitle.centerY() - bs / 2,
                rClockTitle.right - 6 * d, rClockTitle.centerY() + bs / 2);
        rMin.set(rClose.left - 6 * d - bs, rClose.top, rClose.left - 6 * d, rClose.bottom);

        float inTop = rClockTitle.bottom + u;
        float inH = rClock.bottom - u - inTop;
        float petS = Math.min(inH - 20 * d, 110 * d);
        rPet.set(rClock.right - 14 * d - petS, inTop + (inH - petS) / 2,
                rClock.right - 14 * d, inTop + (inH + petS) / 2);
        rTime.set(rClock.left + 14 * d, inTop, rPet.left - 8 * d, inTop + inH * 0.72f);
        rDate.set(rTime.left, rTime.bottom, rPet.left - 8 * d, rClock.bottom - u);

        float barH = 58 * d;
        rBar.set(0, H - barH, W, H);
        float bp = 9 * d;
        rStart.set(bp, rBar.top + bp, bp + 112 * d, rBar.bottom - bp);
        float nbw = 58 * d;
        rNext.set(W - bp - nbw, rStart.top, W - bp, rStart.bottom);
        rBack.set(rNext.left - 6 * d - nbw, rStart.top, rNext.left - 6 * d, rStart.bottom);
        rDots.set(rStart.right + 6 * d, rStart.top, rBack.left - 6 * d, rStart.bottom);

        rMenu.set(pad, rClock.bottom + 12 * d, W - pad, rBar.top - 12 * d);
        rMenuTitle.set(rMenu.left + u, rMenu.top + u, rMenu.right - u, rMenu.top + titleH);
        float gp = 10 * d;
        rGrid.set(rMenu.left + gp, rMenuTitle.bottom + gp, rMenu.right - gp, rMenu.bottom - gp);

        gap = 8 * d;
        cols = 3;
        tileW = (rGrid.width() - gap * (cols - 1)) / cols;
        float ideal = Math.max(tileW * 0.9f, 84 * d);
        rows = Math.max(1, (int) Math.floor((rGrid.height() + gap) / (ideal + gap)));
        tileH = (rGrid.height() - gap * (rows - 1)) / rows;

        // rName / rBattery for taps on the top bar
        rName.set(0, 0, W * 0.6f, rTop.bottom);
        rBattery.set(W * 0.6f, 0, W, rTop.bottom);

        // start menu popup
        float itemH = 40 * d;
        float pw = Math.min(W * 0.78f, 300 * d);
        float ph = titleH + MENU_COUNT * itemH + 12 * d;
        rPopup.set(rStart.left, rBar.top - ph + 14 * d, rStart.left + pw, rBar.top + 14 * d);
        float iy = rPopup.top + titleH + 6 * d;
        for (int i = 0; i < MENU_COUNT; i++) {
            rItems[i].set(rPopup.left + 6 * d, iy, rPopup.right - 6 * d, iy + itemH);
            iy += itemH;
        }

        int oldPage = page;
        rebuildPages();
        page = Math.min(oldPage, Math.max(0, pages.size() - 1));
        invalidate();
    }

    private void tileRect(int idx, RectF out) {
        int c = idx % cols;
        int r = idx / cols;
        float l = rGrid.left + c * (tileW + gap);
        float t = rGrid.top + r * (tileH + gap);
        out.set(l, t, l + tileW, t + tileH);
    }

    private int hitTest(float x, float y) {
        if (menuOpen) {
            for (int i = 0; i < MENU_COUNT; i++) {
                if (rItems[i].contains(x, y)) return T_MENU_ITEM + i;
            }
            if (rStart.contains(x, y)) return T_START;
            if (rPopup.contains(x, y)) return T_NONE;
            return T_OUTSIDE_MENU;
        }
        if (rStart.contains(x, y)) return T_START;
        if (rBack.contains(x, y)) return T_BACK;
        if (rNext.contains(x, y)) return T_NEXT;
        if (grow(rMin, 6 * d).contains(x, y)) return T_MIN;
        if (grow(rClose, 6 * d).contains(x, y)) return T_CLOSE;
        if (!clockCollapsed) {
            if (rPet.contains(x, y)) return T_PET;
            if (rTime.contains(x, y)) return T_CLOCK;
            if (rDate.contains(x, y)) return T_DATE;
        }
        if (rMenuTitle.contains(x, y)) return T_MENU_TITLE;
        if (rName.contains(x, y)) return T_NAME;
        if (rBattery.contains(x, y)) return T_BATTERY;
        if (rGrid.contains(x, y) && page < pages.size()) {
            List<AppEntry> p = pages.get(page);
            for (int i = 0; i < p.size(); i++) {
                tileRect(i, tmp);
                if (tmp.contains(x, y)) return T_TILE + i;
            }
        }
        return T_NONE;
    }

    private RectF grow(RectF r, float by) {
        tmp.set(r.left - by, r.top - by, r.right + by, r.bottom + by);
        return tmp;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        boolean handled = gestures.onTouchEvent(e);
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
            if (pressed != T_NONE) {
                pressed = T_NONE;
                invalidate();
            }
        } else if (a == MotionEvent.ACTION_MOVE && pressed != T_NONE) {
            if (hitTest(e.getX(), e.getY()) != pressed) {
                pressed = T_NONE;
                invalidate();
            }
        }
        return handled || true;
    }

    // ----------------------------------------------------------------- drawing

    private void rect(Canvas c, float l, float t, float r, float b, int color) {
        fill.setColor(color);
        c.drawRect(Math.round(l), Math.round(t), Math.round(r), Math.round(b), fill);
    }

    /** A chunky bevelled box: drop shadow, dark outline, light top/left, dark bottom/right. */
    private void box(Canvas c, RectF r, int color, boolean sunken, boolean shadow) {
        float l = Math.round(r.left), t = Math.round(r.top), rr = Math.round(r.right), b = Math.round(r.bottom);
        if (shadow && !sunken) rect(c, l + 2 * u, t + 2 * u, rr + 2 * u, b + 2 * u, alpha(theme.shadow, 170));
        rect(c, l, t, rr, b, theme.line);
        rect(c, l + u, t + u, rr - u, b - u, color);
        int hi = sunken ? darker(color, 0.78f) : blend(color, theme.light, 0.65f);
        int lo = sunken ? blend(color, theme.light, 0.65f) : darker(color, 0.82f);
        rect(c, l + u, t + u, rr - u, t + 2 * u, hi);
        rect(c, l + u, t + u, l + 2 * u, b - u, hi);
        rect(c, l + u, b - 2 * u, rr - u, b - u, lo);
        rect(c, rr - 2 * u, t + u, rr - u, b - u, lo);
    }

    private void art(Canvas c, String[] a, float x, float y, float px, int xColor) {
        for (int row = 0; row < a.length; row++) {
            String s = a[row];
            for (int col = 0; col < s.length(); col++) {
                char ch = s.charAt(col);
                int color;
                switch (ch) {
                    case 'x':
                        color = xColor;
                        break;
                    case 'o':
                    case 'e':
                        color = 0xFF4A3A30;
                        break;
                    case 'w':
                        color = 0xFFFBF1E1;
                        break;
                    case 'p':
                        color = 0xFFF2A0A8;
                        break;
                    default:
                        continue;
                }
                fill.setColor(color);
                float l = x + col * px, t = y + row * px;
                c.drawRect(Math.round(l), Math.round(t), Math.round(l + px), Math.round(t + px), fill);
            }
        }
    }

    private void label(Canvas c, String s, float x, float y, float size, int color, Paint.Align align) {
        text.setTextSize(size);
        text.setColor(color);
        text.setTextAlign(align);
        c.drawText(s, x, y, text);
    }

    private float baseline(RectF r, float size) {
        text.setTextSize(size);
        Paint.FontMetrics fm = text.getFontMetrics();
        return r.centerY() - (fm.ascent + fm.descent) / 2f;
    }

    @Override
    protected void onDraw(Canvas c) {
        if (W == 0) return;
        drawBackground(c);
        drawTopBar(c);
        drawClock(c);
        drawMenu(c);
        drawBottomBar(c);
        if (menuOpen) drawStartMenu(c);
    }

    private void drawBackground(Canvas c) {
        c.drawColor(theme.bg1);
        float cell = 18 * d;
        fill.setColor(theme.bg2);
        for (int yy = 0; yy * cell < H; yy++) {
            for (int xx = 0; xx * cell < W; xx++) {
                if (((xx + yy) & 1) == 0) {
                    c.drawRect(Math.round(xx * cell), Math.round(yy * cell),
                            Math.round((xx + 1) * cell), Math.round((yy + 1) * cell), fill);
                }
            }
        }
        // tiny sparkles
        float px = u;
        fill.setColor(alpha(theme.light, 150));
        for (int i = 0; i < 14; i++) {
            float sx = ((i * 137) % 97) / 97f * W;
            float sy = ((i * 61 + 23) % 89) / 89f * H;
            c.drawRect(sx, sy - px, sx + px, sy + 2 * px, fill);
            c.drawRect(sx - px, sy, sx + 2 * px, sy + px, fill);
        }
    }

    private void drawTopBar(Canvas c) {
        rect(c, rTop.left, rTop.top, rTop.right, rTop.bottom, theme.win);
        rect(c, rTop.left, rTop.bottom - u, rTop.right, rTop.bottom, theme.line);
        rect(c, rTop.left, rTop.bottom - 2 * u, rTop.right, rTop.bottom - u, darker(theme.win, 0.85f));
        float px = Math.max(1, Math.round(2 * d));
        float hx = 10 * d, hy = rTop.centerY() - 3 * px;
        art(c, HEART, hx, hy, px, theme.heart);
        float ts = 20 * sp;
        float by = baseline(rTop, ts);
        label(c, userName, hx + 7 * px + 7 * d, by, ts, theme.line, Paint.Align.LEFT);

        // battery
        String pct = battery < 0 ? "--%" : battery + "%";
        text.setTextSize(ts);
        float pw = text.measureText(pct);
        float right = W - 10 * d;
        label(c, pct, right, by, ts, theme.line, Paint.Align.RIGHT);
        float bw = 22 * d, bh = 11 * d;
        float bx = right - pw - 6 * d - bw, byy = rTop.centerY() - bh / 2;
        rect(c, bx, byy, bx + bw, byy + bh, theme.line);
        rect(c, bx + u, byy + u, bx + bw - u, byy + bh - u, theme.win);
        rect(c, bx + bw, byy + bh * 0.3f, bx + bw + u, byy + bh * 0.7f, theme.line);
        if (battery >= 0) {
            float fw = (bw - 4 * u) * battery / 100f;
            int fc = battery <= 15 ? theme.heart : theme.line;
            rect(c, bx + 2 * u, byy + 2 * u, bx + 2 * u + fw, byy + bh - 2 * u, fc);
        }
        if (charging) {
            float cx = bx - 10 * d, cy = rTop.centerY();
            float a = 4 * d;
            rect(c, cx - a, cy - u / 2f, cx + a, cy + u / 2f + u % 2, theme.line);
            rect(c, cx - u / 2f, cy - a, cx + u / 2f + u % 2, cy + a, theme.line);
        }
    }

    private void drawWindowTitle(Canvas c, RectF title, String name, int color, boolean heartIcon) {
        rect(c, title.left, title.top, title.right, title.bottom, color);
        rect(c, title.left, title.top, title.right, title.top + u, blend(color, theme.light, 0.5f));
        rect(c, title.left, title.bottom - u, title.right, title.bottom, theme.line);
        float px = Math.max(1, Math.round(2 * d));
        float ix = title.left + 9 * d;
        if (heartIcon) art(c, HEART, ix, title.centerY() - 3 * px, px, theme.heart);
        else art(c, FLOWER, ix, title.centerY() - 3.5f * px, px, theme.line);
        float ts = 22 * sp;
        label(c, name, ix + 7 * px + 8 * d, baseline(title, ts), ts, theme.line, Paint.Align.LEFT);
    }

    private void drawClock(Canvas c) {
        box(c, rClock, theme.win, false, true);
        drawWindowTitle(c, rClockTitle, "clock.exe", theme.title1, true);

        // _ and x buttons
        box(c, rMin, theme.win, pressed == T_MIN, false);
        box(c, rClose, theme.win, pressed == T_CLOSE, false);
        float a = rMin.width() * 0.28f;
        rect(c, rMin.centerX() - a, rMin.bottom - 4 * u - u, rMin.centerX() + a, rMin.bottom - 4 * u, theme.line);
        float s = rClose.width() * 0.25f;
        for (float k = -s; k <= s; k += u) {
            rect(c, rClose.centerX() + k, rClose.centerY() + k, rClose.centerX() + k + u, rClose.centerY() + k + u, theme.line);
            rect(c, rClose.centerX() + k, rClose.centerY() - k, rClose.centerX() + k + u, rClose.centerY() - k + u, theme.line);
        }
        if (clockCollapsed) {
            // show a tiny time in the title bar when minimised
            String t = timeString();
            float ts = 22 * sp;
            label(c, t, rMin.left - 10 * d, baseline(rClockTitle, ts), ts, theme.line, Paint.Align.RIGHT);
            return;
        }

        Date now = new Date();
        String time = timeString();
        // fit time text to its box
        float size = rTime.height() * 1.05f;
        text.setTextSize(size);
        float tw = text.measureText(time);
        if (tw > rTime.width()) size *= rTime.width() / tw;
        text.setTextSize(size);
        Paint.FontMetrics fm = text.getFontMetrics();
        float ty = rTime.bottom - fm.descent * 0.6f;
        label(c, time, rTime.left + u, ty + u, size, alpha(theme.shadow, 160), Paint.Align.LEFT);
        label(c, time, rTime.left, ty, size, pressed == T_CLOCK ? theme.shadow : theme.line, Paint.Align.LEFT);
        if (!is24h()) {
            String ampm = new SimpleDateFormat("a", Locale.getDefault()).format(now).toLowerCase(Locale.getDefault());
            float w = text.measureText(time);
            label(c, ampm, rTime.left + w + 4 * d, ty, 18 * sp, theme.line, Paint.Align.LEFT);
        }

        String date = new SimpleDateFormat("EEE · MMM dd", Locale.getDefault()).format(now);
        float ds = 22 * sp;
        label(c, date, rDate.left + 2 * d, rDate.top + (rDate.height()) * 0.55f, ds,
                pressed == T_DATE ? theme.shadow : blend(theme.line, theme.win, 0.25f), Paint.Align.LEFT);

        // pet window
        box(c, rPet, theme.petBg, true, false);
        float cell = Math.max(1, (float) Math.floor((rPet.width() - 6 * u) / 16f));
        float ax = rPet.centerX() - 8 * cell;
        float ay = rPet.centerY() - 8 * cell + cell;
        boolean blink = (tick % 9) == 0;
        boolean wag = (tick % 2) == 0;
        boolean happy = System.currentTimeMillis() < heartUntil;
        float bob = happy && wag ? -cell : 0;
        art(c, blink ? CAT_TOP_BLINK : CAT_TOP, ax, ay + bob, cell, 0);
        art(c, wag ? CAT_BOTTOM_A : CAT_BOTTOM_B, ax, ay + 10 * cell, cell, 0);
        if (happy) {
            float hp = Math.max(1, cell * 0.8f);
            art(c, HEART, rPet.right - 7 * hp - 3 * u, rPet.top + 3 * u + (tick % 2) * hp, hp, theme.heart);
        }
    }

    private String timeString() {
        return DateFormat.format(is24h() ? "HH:mm" : "h:mm", new Date()).toString();
    }

    private void drawMenu(Canvas c) {
        box(c, rMenu, theme.win, false, true);
        String title = page >= firstAppPage() ? tr("apps", "apps") : "menu";
        drawWindowTitle(c, rMenuTitle, title, theme.title2, false);
        if (pages.size() > 1) {
            float ts = 18 * sp;
            label(c, (page + 1) + "/" + pages.size(), rMenuTitle.right - 10 * d,
                    baseline(rMenuTitle, ts), ts, theme.line, Paint.Align.RIGHT);
        }
        if (page >= pages.size()) return;

        c.save();
        c.clipRect(rMenu.left + u, rMenuTitle.bottom, rMenu.right - u, rMenu.bottom - u);
        c.translate(pageShift, 0);
        List<AppEntry> p = pages.get(page);
        for (int i = 0; i < p.size(); i++) {
            tileRect(i, tmp);
            RectF r = new RectF(tmp);
            drawTile(c, r, p.get(i), i, pressed == T_TILE + i);
        }
        c.restore();
    }

    private void drawTile(Canvas c, RectF r, AppEntry a, int idx, boolean down) {
        if (down) r.offset(u, u);
        box(c, r, down ? darker(theme.win, 0.95f) : theme.win, down, !down);

        float ns = 18 * sp;
        label(c, String.valueOf(idx + 1), r.left + 7 * d, r.top + 6 * d + ns * 0.7f, ns, theme.line, Paint.Align.LEFT);

        float labelSize = Math.min(19 * sp, tileW / 6.2f);
        float iconS = Math.min(tileW * 0.40f, r.height() - labelSize - 26 * d);
        iconS = Math.max(iconS, 24 * d);
        // snap icon box to whole pixel cells
        float cellsArt = 16;
        float cell = Math.max(1, (float) Math.floor(iconS / cellsArt));
        iconS = cell * cellsArt;
        float contentH = iconS + 8 * d + labelSize;
        float top = r.top + (r.height() - contentH) / 2f + 2 * d;
        RectF ib = new RectF(r.centerX() - iconS / 2, top, r.centerX() + iconS / 2, top + iconS);

        int iconBg = (idx % 2 == 0) ? theme.iconA : theme.iconB;
        if (a.essential >= 0) {
            box(c, ib, iconBg, false, false);
            art(c, ICONS[a.essential], ib.left + 2 * cell, ib.top + 2 * cell, cell, theme.line);
        } else {
            if (a.icon == null) {
                loadIcon(a);
                box(c, ib, iconBg, false, false);
            } else {
                c.drawBitmap(a.icon, null, new Rect(Math.round(ib.left), Math.round(ib.top),
                        Math.round(ib.right), Math.round(ib.bottom)), bmpPaint);
            }
        }

        text.setTextSize(labelSize);
        CharSequence lbl = TextUtils.ellipsize(a.label, text, r.width() - 10 * d, TextUtils.TruncateAt.END);
        label(c, lbl.toString(), r.centerX(), ib.bottom + 8 * d + labelSize * 0.75f, labelSize,
                theme.line, Paint.Align.CENTER);
    }

    private void drawBottomBar(Canvas c) {
        rect(c, rBar.left, rBar.top, rBar.right, rBar.bottom, theme.bar);
        rect(c, rBar.left, rBar.top, rBar.right, rBar.top + u, theme.line);
        rect(c, rBar.left, rBar.top + u, rBar.right, rBar.top + 2 * u, blend(theme.bar, theme.light, 0.6f));

        boolean sDown = pressed == T_START || menuOpen;
        box(c, rStart, sDown ? theme.accent : theme.title1, sDown, false);
        float px = Math.max(1, Math.round(2 * d));
        float fx = rStart.left + 12 * d;
        art(c, FLOWER, fx, rStart.centerY() - 3.5f * px, px, theme.line);
        float ts = 24 * sp;
        label(c, "Start", fx + 7 * px + 8 * d, baseline(rStart, ts), ts, theme.line, Paint.Align.LEFT);

        box(c, rBack, theme.win, pressed == T_BACK, false);
        box(c, rNext, theme.win, pressed == T_NEXT, false);
        float bs = 20 * sp;
        label(c, "back", rBack.centerX(), baseline(rBack, bs), bs, theme.line, Paint.Align.CENTER);
        label(c, "next", rNext.centerX(), baseline(rNext, bs), bs, theme.line, Paint.Align.CENTER);

        // page dots
        int n = pages.size();
        if (n <= 0) return;
        float small = 6 * d, big = 16 * d, sgap = 7 * d;
        int shown = Math.min(n, 7);
        int first = Math.max(0, Math.min(page - shown / 2, n - shown));
        float total = (shown - 1) * (small + sgap) + big;
        if (total > rDots.width()) {
            float ts2 = 20 * sp;
            label(c, (page + 1) + "/" + n, rDots.centerX(), baseline(rDots, ts2), ts2, theme.line, Paint.Align.CENTER);
            return;
        }
        float x = rDots.centerX() - total / 2;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = first; i < first + shown; i++) {
            if (i == page) {
                p.setColor(theme.line);
                c.drawCircle(x + big / 2, rDots.centerY(), big / 2, p);
                p.setColor(theme.light);
                c.drawCircle(x + big / 2, rDots.centerY(), big / 2 - u, p);
                x += big + sgap;
            } else {
                p.setColor(theme.line);
                c.drawCircle(x + small / 2, rDots.centerY(), small / 2, p);
                x += small + sgap;
            }
        }
    }

    private void drawStartMenu(Canvas c) {
        rect(c, 0, 0, W, H, 0x22000000);
        box(c, rPopup, theme.win, false, true);
        RectF title = new RectF(rPopup.left + u, rPopup.top + u, rPopup.right - u, rPopup.top + 30 * d);
        drawWindowTitle(c, title, "start", theme.title1, false);

        String[] items = new String[MENU_COUNT];
        items[MI_SETTINGS] = tr("Settings…", "Ajustes…");
        items[MI_THEME] = tr("Theme: ", "Tema: ") + theme.name;
        items[MI_NAME] = tr("Name: ", "Nome: ") + userName;
        items[MI_CLOCK] = tr("Clock: ", "Relógio: ") + (is24h() ? "24h" : "12h");
        items[MI_ALLAPPS] = tr("All apps", "Todos os apps");
        items[MI_HOME] = tr("Home app…", "App de início…");
        items[MI_CREDITS] = tr("Credits", "Créditos");

        float ts = 22 * sp;
        for (int i = 0; i < MENU_COUNT; i++) {
            RectF r = rItems[i];
            boolean hl = pressed == T_MENU_ITEM + i;
            if (hl) {
                rect(c, r.left, r.top, r.right, r.bottom, theme.line);
                rect(c, r.left + u, r.top + u, r.right - u, r.bottom - u, theme.accent);
            }
            float by = baseline(r, ts);
            label(c, String.valueOf(i + 1), r.left + 10 * d, by, ts, theme.line, Paint.Align.LEFT);
            text.setTextSize(ts);
            CharSequence s = TextUtils.ellipsize(items[i], text, r.width() - 44 * d, TextUtils.TruncateAt.END);
            label(c, s.toString(), r.left + 34 * d, by, ts, theme.line, Paint.Align.LEFT);
            if (i < MENU_COUNT - 1) {
                rect(c, r.left + 6 * d, r.bottom - u / 2f, r.right - 6 * d, r.bottom + u / 2f,
                        blend(theme.win, theme.line, 0.12f));
            }
        }
    }

    // ------------------------------------------------------------- color utils

    private static int alpha(int c, int a) {
        return (c & 0x00FFFFFF) | (a << 24);
    }

    private static int darker(int c, float f) {
        return Color.argb(Color.alpha(c), (int) (Color.red(c) * f), (int) (Color.green(c) * f), (int) (Color.blue(c) * f));
    }

    private static int blend(int a, int b, float t) {
        return Color.argb(255,
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }
}
