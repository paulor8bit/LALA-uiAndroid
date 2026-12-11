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

    static final String[] FOLDER = {
            "............",
            "............",
            ".xxxx.......",
            ".x..xxxxxxx.",
            ".x........x.",
            ".xxxxxxxxxx.",
            ".x........x.",
            ".x........x.",
            ".x........x.",
            ".xxxxxxxxxx.",
            "............",
            "............",
    };

    static final String[] EYE = {
            "..xxxxx..",
            ".x.....x.",
            "x..xxx..x",
            "x..xxx..x",
            ".x.....x.",
            "..xxxxx..",
    };

    static final String[] LENS = {
            ".xxx...",
            "x...x..",
            "x...x..",
            "x...x..",
            ".xxxx..",
            "....xx.",
            ".....xx",
    };

    static final String[] PLUS = {
            "............",
            "............",
            ".....xx.....",
            ".....xx.....",
            ".....xx.....",
            "..xxxxxxxx..",
            "..xxxxxxxx..",
            ".....xx.....",
            ".....xx.....",
            ".....xx.....",
            "............",
            "............",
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
        String key;          // "ess:N" or a flattened component name
        int favIndex = -1;   // position in the custom menu, -1 if not a favorite
        boolean addTile;     // the "+" slot at the end of the custom menu
        String groupId;      // non-null for a group (folder) tile
        String inGroup;      // the group this entry is shown inside, if any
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
    static final int T_MMIN = 13;
    static final int T_MCLOSE = 14;
    static final int T_TASK_CLOCK = 15;
    static final int T_TASK_MENU = 16;
    static final int T_TILE = 100;
    static final int T_MENU_ITEM = 1000;

    static final int MI_SEARCH = 0;
    static final int MI_SETTINGS = 1;
    static final int MI_THEME = 2;
    static final int MI_BACKGROUND = 3;
    static final int MI_WALLPAPER = 4;
    static final int MI_DESKTOP = 5;
    static final int MI_CUSTOMIZE = 6;
    static final int MI_NEWGROUP = 7;
    static final int MI_HIDDEN = 8;
    static final int MI_NAME = 9;
    static final int MI_CLOCK = 10;
    static final int MI_HOME = 11;
    static final int MI_CREDITS = 12;
    static final int MENU_COUNT = 13;

    static final int MAX_FAVS = 100000;  // the main menu takes as many apps as you like
    static final int MAX_GROUP = 100000;
    static final int T_MSEARCH = 17;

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
    private boolean clockMin, menuMin, useWallpaper;
    private final List<String> favKeys = new ArrayList<>();
    private final java.util.Set<String> hidden = new java.util.LinkedHashSet<>();
    private int favPageCount = 1;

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
    private final RectF rMMin = new RectF(), rMClose = new RectF(), rMSearch = new RectF();
    private final RectF rTaskClock = new RectF(), rTaskMenu = new RectF();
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
        clockMin = prefs.getBoolean("clockMin", false);
        menuMin = prefs.getBoolean("menuMin", false);
        useWallpaper = prefs.getBoolean("wallpaper", true);
        loadFavs();
        for (String k : prefs.getString("hidden", "").split("\n")) if (!k.isEmpty()) hidden.add(k);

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
                    if (a != null && !a.addTile) {
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        showTileOptions(a);
                    }
                }
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (menuOpen || e1 == null) return false;
                if (menuMin && Math.abs(e2.getX() - e1.getX()) > Math.abs(e2.getY() - e1.getY())) return false;
                float dx = e2.getX() - e1.getX();
                float dy = e2.getY() - e1.getY();
                if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 40 * d) {
                    pressed = T_NONE;
                    goPage(page + (dx < 0 ? 1 : -1));
                    return true;
                }
                if (-dy > 80 * d && Math.abs(dy) > Math.abs(dx) * 1.5f) {
                    pressed = T_NONE;
                    openSearch();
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
        if (popup != null) {
            dismissPopup();
        } else if (menuOpen) {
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
                    a.key = a.component.flattenToString();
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

    // ---------------------------------------------------------- custom menu

    private void loadFavs() {
        favKeys.clear();
        String s = prefs.getString("favs", null);
        if (s == null) {
            for (int i = 0; i < ICONS.length; i++) favKeys.add("ess:" + i);
        } else if (!s.isEmpty()) {
            for (String k : s.split("\n")) if (!k.isEmpty()) favKeys.add(k);
        }
    }

    private void saveFavs() {
        prefs.edit().putString("favs", TextUtils.join("\n", favKeys)).apply();
        rebuildPages();
        invalidate();
    }

    private static String keyOf(AppEntry a) {
        if (a.groupId != null) return "grp:" + a.groupId;
        return a.essential >= 0 ? "ess:" + a.essential : a.component.flattenToString();
    }

    /** Builds the entry shown in the custom menu for a stored key, or null if the app is gone. */
    private AppEntry resolveFav(String key, int index) {
        AppEntry src = null;
        if (key.startsWith("grp:")) {
            String gid = key.substring(4);
            if (!prefs.contains("grp:" + gid + ":name")) return null;
            AppEntry g = new AppEntry();
            g.groupId = gid;
            g.key = key;
            g.favIndex = index;
            g.label = groupName(gid);
            return g;
        }
        if (key.startsWith("ess:")) {
            try {
                int n = Integer.parseInt(key.substring(4));
                if (n >= 0 && n < essentials.size()) src = essentials.get(n);
            } catch (NumberFormatException ignored) {
            }
        } else {
            for (AppEntry a : apps) {
                if (key.equals(a.key)) {
                    src = a;
                    break;
                }
            }
        }
        if (src == null) return null;
        AppEntry f = new AppEntry();
        f.essential = src.essential;
        f.component = src.component;
        f.info = src.info;
        f.icon = src.icon;
        f.key = key;
        f.favIndex = index;
        String custom = prefs.getString("label:" + key, null);
        f.label = custom != null ? custom : src.label;
        return f;
    }

    private List<String> allChoiceKeys(List<String> labels) {
        List<String> keys = new ArrayList<>();
        for (AppEntry a : essentials) {
            keys.add("ess:" + a.essential);
            labels.add("✿ " + a.label);
        }
        for (AppEntry a : apps) {
            keys.add(a.key);
            labels.add(a.label);
        }
        return keys;
    }

    /** Lets the user pick any app; replaces slot {@code index} or appends when index < 0. */
    private void pickApp(final int index) {
        final List<String> labels = new ArrayList<>();
        final List<String> keys = allChoiceKeys(labels);
        new AlertDialog.Builder(getContext())
                .setTitle(index < 0 ? tr("Add to menu", "Adicionar ao menu") : tr("Swap app", "Trocar app"))
                .setItems(labels.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String k = keys.get(which);
                        if (index < 0 || index >= favKeys.size()) {
                            if (favKeys.size() < MAX_FAVS) favKeys.add(k);
                        } else {
                            prefs.edit().remove("label:" + favKeys.get(index)).apply();
                            favKeys.set(index, k);
                        }
                        saveFavs();
                    }
                })
                .setNegativeButton(tr("Cancel", "Cancelar"), null)
                .show();
    }

    private void showTileOptions(final AppEntry a) {
        final List<String> opts = new ArrayList<>();
        final List<Integer> ids = new ArrayList<>();
        if (a.groupId != null) {
            opts.add(tr("Open", "Abrir")); ids.add(11);
            opts.add(tr("Choose apps…", "Escolher apps…")); ids.add(12);
            opts.add(tr("Rename…", "Renomear…")); ids.add(13);
        } else if (a.inGroup != null) {
            opts.add(tr("Remove from group", "Remover do grupo")); ids.add(10);
        } else if (a.favIndex >= 0) {
            opts.add(tr("Swap app…", "Trocar app…")); ids.add(1);
            opts.add(tr("Rename…", "Renomear…")); ids.add(2);
            opts.add(tr("Move to a group…", "Mover para um grupo…")); ids.add(8);
        } else {
            boolean already = favKeys.contains(keyOf(a));
            if (!already) { opts.add(tr("Add to menu ♥", "Adicionar ao menu ♥")); ids.add(6); }
            opts.add(tr("Add to a group…", "Adicionar a um grupo…")); ids.add(9);
            if (a.component != null) { opts.add(tr("Hide app", "Ocultar app")); ids.add(15); }
        }
        if (a.favIndex >= 0) {
            if (a.favIndex > 0) { opts.add(tr("◀ Move left", "◀ Mover p/ esquerda")); ids.add(3); }
            if (a.favIndex < favKeys.size() - 1) { opts.add(tr("Move right ▶", "Mover p/ direita ▶")); ids.add(4); }
            if (a.groupId != null) { opts.add(tr("Delete group", "Apagar grupo")); ids.add(14); }
            else { opts.add(tr("Remove from menu", "Remover do menu")); ids.add(5); }
        }
        if (a.component != null) { opts.add(tr("App info", "Informações do app")); ids.add(7); }
        if (opts.isEmpty()) return;
        new AlertDialog.Builder(getContext())
                .setTitle(a.label)
                .setItems(opts.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int id = ids.get(which);
                        int i = a.favIndex;
                        switch (id) {
                            case 1:
                                pickApp(i);
                                break;
                            case 2:
                                renameFav(a);
                                break;
                            case 3:
                                Collections.swap(favKeys, i, i - 1);
                                saveFavs();
                                break;
                            case 4:
                                Collections.swap(favKeys, i, i + 1);
                                saveFavs();
                                break;
                            case 5:
                                prefs.edit().remove("label:" + favKeys.get(i)).apply();
                                favKeys.remove(i);
                                saveFavs();
                                break;
                            case 6:
                                if (favKeys.size() >= MAX_FAVS) {
                                    toast(tr("menu is full", "o menu está cheio"));
                                } else {
                                    favKeys.add(keyOf(a));
                                    saveFavs();
                                    toast(tr("added to menu ♥", "adicionado ao menu ♥"));
                                }
                                break;
                            case 7:
                                launch(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.parse("package:" + a.component.getPackageName())));
                                break;
                            case 8:
                                addToGroup(a.key, true);
                                break;
                            case 9:
                                addToGroup(keyOf(a), false);
                                break;
                            case 10: {
                                List<String> ks = groupKeys(a.inGroup);
                                ks.remove(a.key);
                                setGroupKeys(a.inGroup, ks);
                                break;
                            }
                            case 11:
                                openGroup(a.groupId);
                                break;
                            case 12:
                                editGroupApps(a.groupId);
                                break;
                            case 13:
                                renameGroup(a.groupId);
                                break;
                            case 15:
                                hideApp(keyOf(a));
                                break;
                            case 14:
                                deleteGroup(a.groupId, null);
                                break;
                            default:
                                break;
                        }
                    }
                })
                .show();
    }

    private void renameFav(final AppEntry a) {
        final EditText et = new EditText(getContext());
        et.setSingleLine(true);
        et.setText(a.label);
        et.setSelection(a.label.length());
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
        new AlertDialog.Builder(getContext())
                .setTitle(tr("Rename", "Renomear"))
                .setView(et)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String s = et.getText().toString().trim();
                        if (s.isEmpty()) prefs.edit().remove("label:" + a.key).apply();
                        else prefs.edit().putString("label:" + a.key, s).apply();
                        rebuildPages();
                        invalidate();
                    }
                })
                .setNegativeButton(tr("Cancel", "Cancelar"), null)
                .show();
    }

    private void showCustomizeHelp() {
        new AlertDialog.Builder(getContext())
                .setTitle(tr("Customize menu", "Personalizar menu"))
                .setMessage(tr(
                        "• Tap the + tile to add any app\n• Long-press an app in the menu to swap, rename, move or remove it\n• Long-press an app in the app pages to add it to the menu",
                        "• Toque no quadrado + para adicionar qualquer app\n• Segure um app do menu para trocar, renomear, mover ou remover\n• Segure um app nas páginas de apps para adicioná-lo ao menu"))
                .setPositiveButton(tr("Add app", "Adicionar app"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (favKeys.size() >= MAX_FAVS) toast(tr("menu is full", "o menu está cheio"));
                        else pickApp(-1);
                    }
                })
                .setNeutralButton(tr("Reset", "Restaurar padrão"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        SharedPreferences.Editor ed = prefs.edit();
                        for (String k : favKeys) ed.remove("label:" + k);
                        ed.remove("favs").apply();
                        loadFavs();
                        rebuildPages();
                        goPage(0);
                        invalidate();
                    }
                })
                .setNegativeButton("OK", null)
                .show();
    }

    private void rebuildPages() {
        pages.clear();
        int per = Math.max(1, cols * rows);
        List<AppEntry> cur = new ArrayList<>();
        List<AppEntry> favs = new ArrayList<>();
        for (int i = 0; i < favKeys.size(); i++) {
            AppEntry f = resolveFav(favKeys.get(i), i);
            if (f != null) favs.add(f);
        }
        if (favKeys.size() < MAX_FAVS) {
            AppEntry add = new AppEntry();
            add.addTile = true;
            add.label = tr("add", "adicionar");
            favs.add(add);
        }
        for (AppEntry a : favs) {
            if (cur.size() == per) {
                pages.add(cur);
                cur = new ArrayList<>();
            }
            cur.add(a);
        }
        if (!cur.isEmpty()) pages.add(cur);
        favPageCount = pages.size();
        cur = new ArrayList<>();
        for (AppEntry a : apps) {
            if (hidden.contains(a.key)) continue;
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
        return favPageCount;
    }

    private AppEntry tileAt(int idx) {
        if (page < 0 || page >= pages.size()) return null;
        List<AppEntry> p = pages.get(page);
        return idx >= 0 && idx < p.size() ? p.get(idx) : null;
    }

    private final java.util.HashMap<String, Bitmap> iconCache = new java.util.HashMap<>();

    private void loadIcon(final AppEntry a) {
        Bitmap cached = a.key == null ? null : iconCache.get(a.key);
        if (cached != null) {
            a.icon = cached;
            return;
        }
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
                        if (fb != null && a.key != null) iconCache.put(a.key, fb);
                        invalidate();
                        if (popupView != null) popupView.invalidate();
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
        if (a.groupId != null) {
            openGroup(a.groupId);
            return;
        }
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
            if (a != null && a.addTile) pickApp(-1);
            else if (a != null) launchApp(a);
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
            case T_CLOSE:
            case T_TASK_CLOCK:
                setMinimized(!clockMin, menuMin);
                break;
            case T_MSEARCH:
                openSearch();
                break;
            case T_MMIN:
            case T_MCLOSE:
            case T_TASK_MENU:
                setMinimized(clockMin, !menuMin);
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
            case MI_SEARCH:
                openSearch();
                break;
            case MI_NEWGROUP:
                closeMenu();
                createGroup(new GroupCallback() {
                    @Override
                    public void onGroup(String gid) {
                        if (menuMin) setMinimized(clockMin, false);
                        goPage(Math.max(0, favPageCount - 1));
                        editGroupApps(gid);
                    }
                });
                break;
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
            case MI_BACKGROUND:
                useWallpaper = !useWallpaper;
                prefs.edit().putBoolean("wallpaper", useWallpaper).apply();
                invalidate();
                break;
            case MI_WALLPAPER:
                closeMenu();
                if (!useWallpaper) {
                    useWallpaper = true;
                    prefs.edit().putBoolean("wallpaper", true).apply();
                }
                launch(Intent.createChooser(new Intent(Intent.ACTION_SET_WALLPAPER),
                        tr("Choose wallpaper", "Escolher papel de parede")));
                break;
            case MI_DESKTOP:
                closeMenu();
                if (clockMin && menuMin) setMinimized(false, false);
                else setMinimized(true, true);
                break;
            case MI_CUSTOMIZE:
                closeMenu();
                goPage(0);
                if (menuMin) setMinimized(clockMin, false);
                showCustomizeHelp();
                break;
            case MI_HOME:
                closeMenu();
                launch(new Intent(Settings.ACTION_HOME_SETTINGS));
                break;
            case MI_HIDDEN:
                openHidden();
                break;
            case MI_CREDITS:
                closeMenu();
                new AlertDialog.Builder(getContext())
                        .setTitle("LALA Home ♥")
                        .setMessage(tr(
                                "A cozy pixel launcher.\n\nFont: VT323 by Peter Hull (SIL Open Font License).\nPixel art & code: made with love.\n\nTips:\n• swipe left/right to change pages\n• long-press an app to customize the menu or hide it\n• _ or x minimizes a window to the taskbar\n• swipe up (or tap the magnifier) to search apps\n• swipe down to open notifications\n• tap the cat ♥",
                                "Um launcher pixel aconchegante.\n\nFonte: VT323 de Peter Hull (SIL Open Font License).\nPixel art e código: feitos com carinho.\n\nDicas:\n• deslize para os lados para trocar de página\n• segure um app para personalizar o menu ou ocultá-lo\n• _ ou x minimiza a janela para a barra de baixo\n• deslize para cima (ou toque na lupa) para pesquisar apps\n• deslize para baixo para abrir as notificações\n• toque no gatinho ♥"))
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

    private void setMinimized(boolean clock, boolean menu) {
        clockMin = clock;
        menuMin = menu;
        prefs.edit().putBoolean("clockMin", clockMin).putBoolean("menuMin", menuMin).apply();
        relayout();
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

        float clockH = Math.min(160 * d, H * 0.22f);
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

        // taskbar buttons for minimised windows
        float taskRight = menuMin ? W - bp : rBack.left - 6 * d;
        int nTasks = (clockMin ? 1 : 0) + (menuMin ? 1 : 0);
        float tw = nTasks == 0 ? 0 : Math.min(104 * d, (taskRight - rStart.right - 6 * d * (nTasks + 1)) / nTasks);
        float tx = rStart.right + 6 * d;
        rTaskClock.setEmpty();
        rTaskMenu.setEmpty();
        if (clockMin) {
            rTaskClock.set(tx, rStart.top, tx + tw, rStart.bottom);
            tx += tw + 6 * d;
        }
        if (menuMin) rTaskMenu.set(tx, rStart.top, tx + tw, rStart.bottom);

        float menuTop = clockMin ? y : rClock.bottom + 12 * d;
        rMenu.set(pad, menuTop, W - pad, rBar.top - 12 * d);
        rMenuTitle.set(rMenu.left + u, rMenu.top + u, rMenu.right - u, rMenu.top + titleH);
        rMClose.set(rMenuTitle.right - 6 * d - bs, rMenuTitle.centerY() - bs / 2,
                rMenuTitle.right - 6 * d, rMenuTitle.centerY() + bs / 2);
        rMMin.set(rMClose.left - 6 * d - bs, rMClose.top, rMClose.left - 6 * d, rMClose.bottom);
        rMSearch.set(rMMin.left - 6 * d - bs, rMMin.top, rMMin.left - 6 * d, rMMin.bottom);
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
        float itemH = Math.min(40 * d, (rBar.top - rTop.bottom - titleH - 30 * d) / MENU_COUNT);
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
        if (clockMin && rTaskClock.contains(x, y)) return T_TASK_CLOCK;
        if (menuMin && rTaskMenu.contains(x, y)) return T_TASK_MENU;
        if (!menuMin && rBack.contains(x, y)) return T_BACK;
        if (!menuMin && rNext.contains(x, y)) return T_NEXT;
        if (!clockMin) {
            if (grow(rMin, 6 * d).contains(x, y)) return T_MIN;
            if (grow(rClose, 6 * d).contains(x, y)) return T_CLOSE;
            if (rPet.contains(x, y)) return T_PET;
            if (rTime.contains(x, y)) return T_CLOCK;
            if (rDate.contains(x, y)) return T_DATE;
        }
        if (!menuMin) {
            if (grow(rMMin, 3 * d).contains(x, y)) return T_MMIN;
            if (grow(rMSearch, 3 * d).contains(x, y)) return T_MSEARCH;
            if (grow(rMClose, 6 * d).contains(x, y)) return T_MCLOSE;
            if (rMenuTitle.contains(x, y)) return T_MENU_TITLE;
        }
        if (rName.contains(x, y)) return T_NAME;
        if (rBattery.contains(x, y)) return T_BATTERY;
        if (!menuMin && rGrid.contains(x, y) && page < pages.size()) {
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
        if (!clockMin) drawClock(c);
        if (!menuMin) drawMenu(c);
        drawBottomBar(c);
        if (menuOpen) drawStartMenu(c);
    }

    private void drawBackground(Canvas c) {
        if (useWallpaper) return; // the system wallpaper shows through the transparent window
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

    /** The "_" (minimise) and "x" buttons of a window title bar; both minimise to the taskbar. */
    private void winButtons(Canvas c, RectF rMin, RectF rClose, boolean pMin, boolean pClose) {
        box(c, rMin, theme.win, pMin, false);
        box(c, rClose, theme.win, pClose, false);
        float a = rMin.width() * 0.28f;
        rect(c, rMin.centerX() - a, rMin.bottom - 4 * u - u, rMin.centerX() + a, rMin.bottom - 4 * u, theme.line);
        float s = rClose.width() * 0.25f;
        for (float k = -s; k <= s; k += u) {
            rect(c, rClose.centerX() + k, rClose.centerY() + k, rClose.centerX() + k + u, rClose.centerY() + k + u, theme.line);
            rect(c, rClose.centerX() + k, rClose.centerY() - k, rClose.centerX() + k + u, rClose.centerY() - k + u, theme.line);
        }
    }

    private void taskButton(Canvas c, RectF r, String name, boolean heartIcon, boolean down) {
        box(c, r, down ? theme.accent : theme.win, down, false);
        float px = Math.max(1, Math.round(2 * d));
        float ix = r.left + 8 * d;
        if (heartIcon) art(c, HEART, ix, r.centerY() - 3 * px, px, theme.heart);
        else art(c, FLOWER, ix, r.centerY() - 3.5f * px, px, theme.line);
        float ts = 20 * sp;
        text.setTextSize(ts);
        float avail = r.right - 6 * d - (ix + 7 * px + 6 * d);
        CharSequence s = TextUtils.ellipsize(name, text, avail, TextUtils.TruncateAt.END);
        label(c, s.toString(), ix + 7 * px + 6 * d, baseline(r, ts), ts, theme.line, Paint.Align.LEFT);
    }

    private void drawClock(Canvas c) {
        box(c, rClock, theme.win, false, true);
        drawWindowTitle(c, rClockTitle, "clock.exe", theme.title1, true);

        winButtons(c, rMin, rClose, pressed == T_MIN, pressed == T_CLOSE);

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
        winButtons(c, rMMin, rMClose, pressed == T_MMIN, pressed == T_MCLOSE);
        box(c, rMSearch, theme.win, pressed == T_MSEARCH, false);
        float lp = Math.max(1, (float) Math.floor(rMSearch.width() / 11f));
        art(c, LENS, rMSearch.centerX() - 3.5f * lp, rMSearch.centerY() - 3.5f * lp, lp, theme.line);
        if (pages.size() > 1) {
            float ts = 18 * sp;
            label(c, (page + 1) + "/" + pages.size(), rMSearch.left - 8 * d,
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
        if (!a.addTile) label(c, String.valueOf(idx + 1), r.left + 7 * d, r.top + 6 * d + ns * 0.7f, ns, theme.line, Paint.Align.LEFT);

        float tileW = r.width();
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
        drawIcon(c, ib, a, iconBg);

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

        if (clockMin) taskButton(c, rTaskClock, timeString(), true, pressed == T_TASK_CLOCK);
        if (menuMin) taskButton(c, rTaskMenu, "menu", false, pressed == T_TASK_MENU);
        if (menuMin) return;

        box(c, rBack, theme.win, pressed == T_BACK, false);
        box(c, rNext, theme.win, pressed == T_NEXT, false);
        float bs = 20 * sp;
        label(c, "back", rBack.centerX(), baseline(rBack, bs), bs, theme.line, Paint.Align.CENTER);
        label(c, "next", rNext.centerX(), baseline(rNext, bs), bs, theme.line, Paint.Align.CENTER);

        // page dots (the clock's taskbar button takes their place when minimised)
        int n = pages.size();
        if (n <= 0 || clockMin) return;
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
        items[MI_SEARCH] = tr("Search…", "Pesquisar…");
        items[MI_NEWGROUP] = tr("New group…", "Novo grupo…");
        items[MI_SETTINGS] = tr("Settings…", "Ajustes…");
        items[MI_THEME] = tr("Theme: ", "Tema: ") + theme.name;
        items[MI_NAME] = tr("Name: ", "Nome: ") + userName;
        items[MI_CLOCK] = tr("Clock: ", "Relógio: ") + (is24h() ? "24h" : "12h");
        items[MI_BACKGROUND] = tr("Background: ", "Fundo: ")
                + (useWallpaper ? tr("wallpaper", "papel de parede") : tr("pattern", "xadrez"));
        items[MI_WALLPAPER] = tr("Change wallpaper…", "Trocar papel de parede…");
        items[MI_DESKTOP] = (clockMin && menuMin) ? tr("Restore windows", "Restaurar janelas")
                : tr("Show desktop", "Mostrar área de trabalho");
        items[MI_CUSTOMIZE] = tr("Customize menu…", "Personalizar menu…");
        items[MI_HOME] = tr("Home app…", "App de início…");
        items[MI_CREDITS] = tr("Credits", "Créditos");
        items[MI_HIDDEN] = tr("Hidden apps", "Apps ocultos") + " (" + hidden.size() + ")…";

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

    // ================================================================ groups

    private String groupName(String gid) {
        return prefs.getString("grp:" + gid + ":name", tr("group", "grupo"));
    }

    private List<String> groupKeys(String gid) {
        List<String> out = new ArrayList<>();
        String s = prefs.getString("grp:" + gid + ":apps", "");
        for (String k : s.split("\n")) if (!k.isEmpty()) out.add(k);
        return out;
    }

    private void setGroupKeys(String gid, List<String> keys) {
        prefs.edit().putString("grp:" + gid + ":apps", TextUtils.join("\n", keys)).apply();
        rebuildPages();
        invalidate();
        if (popupView != null) {
            popupView.requestLayout();
            popupView.invalidate();
        }
    }

    private List<AppEntry> groupEntries(String gid) {
        List<AppEntry> out = new ArrayList<>();
        for (String k : groupKeys(gid)) {
            if (k.startsWith("grp:")) continue;
            AppEntry e = resolveFav(k, -1);
            if (e != null) {
                e.inGroup = gid;
                out.add(e);
            }
        }
        return out;
    }

    interface GroupCallback {
        void onGroup(String gid);
    }

    /** Asks for a name and creates a new group tile at the end of the menu. */
    private void createGroup(final GroupCallback cb) {
        if (favKeys.size() >= MAX_FAVS) {
            toast(tr("menu is full", "o menu está cheio"));
            return;
        }
        final EditText et = new EditText(getContext());
        et.setSingleLine(true);
        et.setHint(tr("e.g. Games", "ex.: Jogos"));
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        new AlertDialog.Builder(getContext())
                .setTitle(tr("New group", "Novo grupo"))
                .setView(et)
                .setPositiveButton(tr("Create", "Criar"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String name = et.getText().toString().trim();
                        if (name.isEmpty()) name = tr("group", "grupo");
                        String gid = Long.toString(System.currentTimeMillis(), 36);
                        prefs.edit().putString("grp:" + gid + ":name", name)
                                .putString("grp:" + gid + ":apps", "").apply();
                        favKeys.add("grp:" + gid);
                        saveFavs();
                        if (cb != null) cb.onGroup(gid);
                    }
                })
                .setNegativeButton(tr("Cancel", "Cancelar"), null)
                .show();
    }

    /** Lets the user tick which apps belong to a group. */
    private void editGroupApps(final String gid) {
        final List<String> labels = new ArrayList<>();
        final List<String> keys = allChoiceKeys(labels);
        final List<String> current = groupKeys(gid);
        final boolean[] checked = new boolean[keys.size()];
        for (int i = 0; i < keys.size(); i++) checked[i] = current.contains(keys.get(i));
        new AlertDialog.Builder(getContext())
                .setTitle(groupName(gid))
                .setMultiChoiceItems(labels.toArray(new CharSequence[0]), checked,
                        new DialogInterface.OnMultiChoiceClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                                checked[which] = isChecked;
                            }
                        })
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        List<String> out = new ArrayList<>();
                        // keep the existing order, then append the newly ticked ones
                        for (String k : current) {
                            int i = keys.indexOf(k);
                            if (i < 0 || checked[i]) out.add(k);
                        }
                        for (int i = 0; i < keys.size(); i++) {
                            if (checked[i] && !out.contains(keys.get(i))) out.add(keys.get(i));
                        }
                        if (out.size() > MAX_GROUP) {
                            toast(tr("a group holds up to " + MAX_GROUP + " apps",
                                    "um grupo cabe até " + MAX_GROUP + " apps"));
                            out = out.subList(0, MAX_GROUP);
                        }
                        setGroupKeys(gid, new ArrayList<>(out));
                    }
                })
                .setNegativeButton(tr("Cancel", "Cancelar"), null)
                .show();
    }

    private void addToGroup(final String key, final boolean moveFromMenu) {
        final List<String> gids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (String k : favKeys) {
            if (k.startsWith("grp:")) {
                gids.add(k.substring(4));
                names.add("▣ " + groupName(k.substring(4)));
            }
        }
        names.add(tr("+ New group…", "+ Novo grupo…"));
        final GroupCallback put = new GroupCallback() {
            @Override
            public void onGroup(String gid) {
                List<String> ks = groupKeys(gid);
                if (ks.contains(key)) return;
                if (ks.size() >= MAX_GROUP) {
                    toast(tr("group is full", "o grupo está cheio"));
                    return;
                }
                ks.add(key);
                if (moveFromMenu) {
                    favKeys.remove(key);
                    prefs.edit().putString("favs", TextUtils.join("\n", favKeys)).apply();
                }
                setGroupKeys(gid, ks);
                toast(tr("added to ", "adicionado a ") + groupName(gid) + " ♥");
            }
        };
        new AlertDialog.Builder(getContext())
                .setTitle(tr("Choose a group", "Escolha um grupo"))
                .setItems(names.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which < gids.size()) put.onGroup(gids.get(which));
                        else createGroup(put);
                    }
                })
                .show();
    }

    private void renameGroup(final String gid) {
        final EditText et = new EditText(getContext());
        et.setSingleLine(true);
        String cur = groupName(gid);
        et.setText(cur);
        et.setSelection(cur.length());
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        new AlertDialog.Builder(getContext())
                .setTitle(tr("Rename group", "Renomear grupo"))
                .setView(et)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String s = et.getText().toString().trim();
                        if (!s.isEmpty()) prefs.edit().putString("grp:" + gid + ":name", s).apply();
                        rebuildPages();
                        invalidate();
                        if (popupView != null) popupView.invalidate();
                        if (popupTitle != null) {
                            popupTitle.name = groupName(gid);
                            popupTitle.invalidate();
                        }
                    }
                })
                .setNegativeButton(tr("Cancel", "Cancelar"), null)
                .show();
    }

    private void deleteGroup(final String gid, final Runnable after) {
        new AlertDialog.Builder(getContext())
                .setTitle(tr("Delete group?", "Apagar grupo?"))
                .setMessage(tr("The apps stay installed.", "Os apps continuam instalados."))
                .setPositiveButton(tr("Delete", "Apagar"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        favKeys.remove("grp:" + gid);
                        prefs.edit().remove("grp:" + gid + ":name").remove("grp:" + gid + ":apps").apply();
                        saveFavs();
                        if (after != null) after.run();
                    }
                })
                .setNegativeButton(tr("Cancel", "Cancelar"), null)
                .show();
    }

    // ================================================================ search

    static String norm(String s) {
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
        n = n.replaceAll("\\p{M}+", "");
        return n.toLowerCase(Locale.ROOT).trim();
    }

    /** Optimal-string-alignment distance (Levenshtein + swapped neighbours). */
    static int editDistance(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) dp[i][0] = i;
        for (int j = 0; j <= m; j++) dp[0][j] = j;
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                int v = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) {
                    v = Math.min(v, dp[i - 2][j - 2] + 1);
                }
                dp[i][j] = v;
            }
        }
        return dp[n][m];
    }

    /**
     * How well {@code label} matches the (normalised) query. Higher is better;
     * below 0 means no match. Scores under 400 are "close" (typo-tolerant) matches.
     */
    static int matchScore(String q, String label) {
        String l = norm(label);
        if (q.isEmpty() || l.isEmpty()) return -1;
        if (l.equals(q)) return 1000;
        if (l.startsWith(q)) return 900 - Math.min(50, l.length() - q.length());
        String[] words = l.split("[\\s\\-_.:&/]+");
        StringBuilder initials = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            initials.append(w.charAt(0));
            if (w.startsWith(q)) return 800;
        }
        int idx = l.indexOf(q);
        if (idx >= 0) return 700 - Math.min(50, idx);
        String compact = l.replaceAll("[^\\p{L}\\p{N}]", "");
        if (compact.contains(q.replaceAll("[^\\p{L}\\p{N}]", ""))) return 680;
        if (q.length() >= 2 && initials.toString().startsWith(q)) return 650;
        // all letters in order ("ytb" -> "youtube")
        if (q.length() >= 3) {
            int pos = 0, gaps = 0, last = -1;
            for (int i = 0; i < q.length() && pos >= 0; i++) {
                int f = compact.indexOf(q.charAt(i), pos);
                if (f < 0) pos = -1;
                else {
                    if (last >= 0 && f != last + 1) gaps++;
                    last = f;
                    pos = f + 1;
                }
            }
            if (pos >= 0) return Math.max(410, 600 - gaps * 25);
        }
        // typo tolerance: compare with every word, the whole name, and their prefixes
        int allowed = q.length() <= 2 ? 0 : q.length() <= 4 ? 1 : q.length() <= 7 ? 2 : 3;
        if (allowed == 0) return -1;
        int best = Integer.MAX_VALUE;
        List<String> cands = new ArrayList<>();
        Collections.addAll(cands, words);
        cands.add(compact);
        for (String c : cands) {
            if (c.isEmpty()) continue;
            best = Math.min(best, editDistance(q, c));
            if (c.length() > q.length()) {
                best = Math.min(best, editDistance(q, c.substring(0, q.length())));
                best = Math.min(best, editDistance(q, c.substring(0, Math.min(c.length(), q.length() + 1))));
            }
        }
        if (best <= allowed) return 380 - best * 60;
        return -1;
    }

    /** Popular nicknames people type for apps. */
    static final java.util.Map<String, String> ALIASES = new java.util.HashMap<>();

    static {
        String[] pairs = {"zap", "whatsapp", "zapzap", "whatsapp", "wpp", "whatsapp", "wa", "whatsapp",
                "yt", "youtube", "insta", "instagram", "ig", "instagram", "face", "facebook", "fb", "facebook",
                "tt", "tiktok", "tw", "twitter", "x", "twitter", "gmaps", "maps", "mapa", "maps",
                "config", "settings", "ajustes", "settings", "camera", "camera", "foto", "fotos",
                "fotos", "galeria", "calc", "calculadora", "nubank", "nubank", "insta", "instagram"};
        for (int i = 0; i + 1 < pairs.length; i += 2) ALIASES.put(pairs[i], pairs[i + 1]);
    }

    static final class Hit {
        AppEntry entry;
        int score;
    }

    private List<Hit> search(String query) {
        String q = norm(query);
        List<Hit> hits = new ArrayList<>();
        if (q.isEmpty()) return hits;
        List<AppEntry> pool = new ArrayList<>();
        for (AppEntry e : essentials) pool.add(e);
        for (String k : favKeys) {
            if (k.startsWith("grp:")) {
                AppEntry g = resolveFav(k, -1);
                if (g != null) pool.add(g);
            }
        }
        for (AppEntry a : apps) if (!hidden.contains(a.key)) pool.add(a);
        String alias = ALIASES.get(q);
        for (AppEntry e : pool) {
            int s = matchScore(q, e.label);
            if (alias != null && norm(e.label).replace(" ", "").contains(alias)) s = Math.max(s, 950);
            if (e.component != null) {
                // also try the package name, e.g. "whatsapp" for "com.whatsapp"
                String pkg = e.component.getPackageName();
                int ps = matchScore(q, pkg.substring(pkg.lastIndexOf('.') + 1));
                s = Math.max(s, ps > 0 ? ps - 120 : ps);
            }
            if (s > 0) {
                Hit h = new Hit();
                h.entry = e;
                h.score = s;
                hits.add(h);
            }
        }
        final Collator col = Collator.getInstance();
        col.setStrength(Collator.PRIMARY);
        Collections.sort(hits, new Comparator<Hit>() {
            @Override
            public int compare(Hit a, Hit b) {
                if (a.score != b.score) return b.score - a.score;
                return col.compare(a.entry.label, b.entry.label);
            }
        });
        return hits;
    }

    private void openStoreSearch(String q) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=" + Uri.encode(q)));
        try {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
        } catch (ActivityNotFoundException e) {
            launch(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/search?q=" + Uri.encode(q) + "&c=apps")));
        }
    }

    // ======================================================== pixel dialogs

    private View popupView;
    private TitleView popupTitle;
    private android.app.Dialog popup;

    /** Background drawable that paints the same chunky bevelled box as the home screen. */
    final class BoxDrawable extends Drawable {
        final int color;
        final boolean sunken, shadow;

        BoxDrawable(int color, boolean sunken, boolean shadow) {
            this.color = color;
            this.sunken = sunken;
            this.shadow = shadow;
        }

        @Override
        public void draw(Canvas c) {
            RectF r = new RectF(getBounds());
            if (shadow) {
                r.right -= 2 * u;
                r.bottom -= 2 * u;
            }
            box(c, r, color, sunken, shadow);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter cf) {
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /** A window title bar with an "x" button. */
    final class TitleView extends View {
        String name;
        final int color;
        final String[] icon;
        final int iconColor;
        final RectF rx = new RectF();
        boolean down;
        Runnable onClose;

        TitleView(String name, int color, String[] icon, int iconColor) {
            super(HomeView.this.getContext());
            this.name = name;
            this.color = color;
            this.icon = icon;
            this.iconColor = iconColor;
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            setMeasuredDimension(MeasureSpec.getSize(ws), Math.round(30 * d));
        }

        @Override
        protected void onDraw(Canvas c) {
            RectF t = new RectF(0, 0, getWidth(), getHeight());
            rect(c, t.left, t.top, t.right, t.bottom, color);
            rect(c, t.left, t.top, t.right, t.top + u, blend(color, theme.light, 0.5f));
            rect(c, t.left, t.bottom - u, t.right, t.bottom, theme.line);
            float px = Math.max(1, Math.round(2 * d));
            float ix = 9 * d;
            int rowsArt = icon.length;
            art(c, icon, ix, t.centerY() - rowsArt * px / 2f, px, iconColor);
            float ts = 22 * sp;
            label(c, name, ix + icon[0].length() * px + 8 * d, baseline(t, ts), ts, theme.line, Paint.Align.LEFT);
            float bs = getHeight() - 10 * d;
            rx.set(getWidth() - 6 * d - bs, t.centerY() - bs / 2, getWidth() - 6 * d, t.centerY() + bs / 2);
            box(c, rx, theme.win, down, false);
            xGlyph(c, rx);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            boolean in = grow(rx, 8 * d).contains(e.getX(), e.getY());
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down = in;
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                    if (down && in && onClose != null) onClose.run();
                    down = false;
                    invalidate();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    down = false;
                    invalidate();
                    return true;
                default:
                    return true;
            }
        }
    }

    private void xGlyph(Canvas c, RectF r) {
        float s = r.width() * 0.25f;
        for (float k = -s; k <= s; k += u) {
            rect(c, r.centerX() + k, r.centerY() + k, r.centerX() + k + u, r.centerY() + k + u, theme.line);
            rect(c, r.centerX() + k, r.centerY() - k, r.centerX() + k + u, r.centerY() - k + u, theme.line);
        }
    }

    private android.widget.LinearLayout windowFrame(TitleView title) {
        android.widget.LinearLayout frame = new android.widget.LinearLayout(getContext());
        frame.setOrientation(android.widget.LinearLayout.VERTICAL);
        frame.setBackground(new BoxDrawable(theme.win, false, true));
        frame.setPadding(u, u, u + 2 * u, Math.round(10 * d) + 2 * u);
        frame.addView(title);
        return frame;
    }

    private android.app.Dialog showPixelDialog(View frame, boolean top) {
        final android.app.Dialog dlg = new android.app.Dialog(getContext());
        dlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        android.widget.FrameLayout wrap = new android.widget.FrameLayout(getContext());
        int m = Math.round(10 * d);
        wrap.setPadding(m, top ? Math.round(36 * d) : m, m, m);
        wrap.addView(frame);
        dlg.setContentView(wrap);
        android.view.Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            w.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(top ? android.view.Gravity.TOP : android.view.Gravity.CENTER);
            w.setDimAmount(0.3f);
        }
        dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                if (popup == dlg) {
                    popup = null;
                    popupView = null;
                    popupTitle = null;
                }
            }
        });
        popup = dlg;
        dlg.show();
        return dlg;
    }

    private void dismissPopup() {
        if (popup != null) popup.dismiss();
    }

    /** Draws an app's icon (pixel art, group folder or pixelated real icon) in box {@code ib}. */
    private void drawIcon(Canvas c, RectF ib, AppEntry a, int iconBg) {
        float cell = Math.max(1, (float) Math.floor(ib.width() / 16f));
        if (a.addTile) {
            box(c, ib, theme.win, true, false);
            art(c, PLUS, ib.left + 2 * cell, ib.top + 2 * cell, cell, blend(theme.line, theme.win, 0.35f));
        } else if (a.groupId != null) {
            box(c, ib, theme.accent, false, false);
            art(c, FOLDER, ib.left + 2 * cell, ib.top + 2 * cell, cell, theme.line);
        } else if (a.essential >= 0) {
            box(c, ib, iconBg, false, false);
            art(c, ICONS[a.essential], ib.left + 2 * cell, ib.top + 2 * cell, cell, theme.line);
        } else if (a.icon == null) {
            loadIcon(a);
            box(c, ib, iconBg, false, false);
        } else {
            c.drawBitmap(a.icon, null, new Rect(Math.round(ib.left), Math.round(ib.top),
                    Math.round(ib.right), Math.round(ib.bottom)), bmpPaint);
        }
    }

    // ----------------------------------------------------------- search.exe

    void openSearch() {
        closeMenu();
        dismissPopup();
        TitleView title = new TitleView("search.exe", theme.title1, LENS, theme.line);
        android.widget.LinearLayout frame = windowFrame(title);

        final EditText et = new EditText(getContext());
        et.setTypeface(font);
        et.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 24);
        et.setTextColor(theme.line);
        et.setHintTextColor(blend(theme.line, theme.win, 0.55f));
        et.setHint(tr("type an app name…", "digite o nome do app…"));
        et.setSingleLine(true);
        et.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        et.setBackground(new BoxDrawable(theme.light, true, false));
        int p = Math.round(10 * d);
        et.setPadding(p, Math.round(6 * d), p, Math.round(6 * d));
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(p, p, p, Math.round(4 * d));
        frame.addView(et, lp);

        final ResultsView results = new ResultsView();
        android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(p, Math.round(4 * d), p, 0);
        frame.addView(results, rlp);

        et.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                results.setQuery(s.toString());
            }
        });
        et.setOnEditorActionListener(new android.widget.TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(android.widget.TextView v, int actionId, android.view.KeyEvent event) {
                results.activate(0);
                return true;
            }
        });

        final android.app.Dialog dlg = showPixelDialog(frame, true);
        popupView = results;
        popupTitle = title;
        title.onClose = new Runnable() {
            @Override
            public void run() {
                dlg.dismiss();
            }
        };
        android.view.Window w = dlg.getWindow();
        if (w != null) {
            w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                    | android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        }
        et.requestFocus();
    }

    final class ResultsView extends View {
        static final int MAX_ROWS = 6;
        final List<Hit> hits = new ArrayList<>();
        String query = "";
        int pressedRow = -1;
        final GestureDetector gd;

        ResultsView() {
            super(HomeView.this.getContext());
            gd = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    pressedRow = rowAt(e.getY());
                    invalidate();
                    return true;
                }

                @Override
                public boolean onSingleTapUp(MotionEvent e) {
                    int r = rowAt(e.getY());
                    pressedRow = -1;
                    invalidate();
                    activate(r);
                    return true;
                }

                @Override
                public void onLongPress(MotionEvent e) {
                    int r = rowAt(e.getY());
                    pressedRow = -1;
                    invalidate();
                    if (r >= 0 && r < shownHits()) {
                        AppEntry a = hits.get(r).entry;
                        if (a.groupId == null) showTileOptions(a);
                    }
                }
            });
        }

        float rowH() {
            return 44 * d;
        }

        int shownHits() {
            return Math.min(MAX_ROWS, hits.size());
        }

        int rowCount() {
            if (query.trim().isEmpty()) return 1;           // hint row
            return Math.max(1, shownHits()) + 1;            // results (or "nothing") + store row
        }

        int rowAt(float y) {
            int r = (int) (y / rowH());
            return r >= 0 && r < rowCount() ? r : -1;
        }

        void setQuery(String q) {
            query = q;
            hits.clear();
            hits.addAll(search(q));
            requestLayout();
            invalidate();
        }

        void activate(int r) {
            if (r < 0 || query.trim().isEmpty()) return;
            int n = shownHits();
            if (r < n) {
                AppEntry a = hits.get(r).entry;
                dismissPopup();
                if (a.groupId != null) openGroup(a.groupId);
                else launchApp(a);
            } else if (r == rowCount() - 1) {
                dismissPopup();
                openStoreSearch(query.trim());
            }
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            setMeasuredDimension(MeasureSpec.getSize(ws), Math.round(rowCount() * rowH()));
        }

        @Override
        protected void onDraw(Canvas c) {
            float rh = rowH();
            float ts = 22 * sp;
            int faded = blend(theme.line, theme.win, 0.5f);
            if (query.trim().isEmpty()) {
                RectF r = new RectF(0, 0, getWidth(), rh);
                label(c, tr("tip: typos are ok ♥", "dica: pode errar a letra ♥"), 8 * d, baseline(r, ts), ts,
                        faded, Paint.Align.LEFT);
                return;
            }
            int n = shownHits();
            for (int i = 0; i < rowCount(); i++) {
                RectF r = new RectF(0, i * rh, getWidth(), (i + 1) * rh);
                if (i == pressedRow || (i == 0 && n > 0 && pressedRow < 0)) {
                    // first result is highlighted: it is what "Go" on the keyboard opens
                    rect(c, r.left, r.top, r.right, r.bottom, theme.line);
                    rect(c, r.left + u, r.top + u, r.right - u, r.bottom - u,
                            i == pressedRow ? theme.accent : blend(theme.accent, theme.win, 0.55f));
                }
                float is = 32 * d;
                RectF ib = new RectF(r.left + 6 * d, r.centerY() - is / 2, r.left + 6 * d + is, r.centerY() + is / 2);
                float tx = ib.right + 10 * d;
                float by = baseline(r, ts);
                if (i < n) {
                    Hit h = hits.get(i);
                    drawIcon(c, ib, h.entry, i % 2 == 0 ? theme.iconA : theme.iconB);
                    String tag = h.score < 400 ? tr("similar", "parecido") : null;
                    float tagW = 0;
                    if (tag != null) {
                        text.setTextSize(18 * sp);
                        tagW = text.measureText(tag) + 10 * d;
                        label(c, tag, r.right - 8 * d, baseline(r, 18 * sp), 18 * sp, faded, Paint.Align.RIGHT);
                    }
                    text.setTextSize(ts);
                    CharSequence s = TextUtils.ellipsize(h.entry.label, text, r.right - tx - tagW - 8 * d,
                            TextUtils.TruncateAt.END);
                    label(c, s.toString(), tx, by, ts, theme.line, Paint.Align.LEFT);
                } else if (i == 0 && n == 0) {
                    label(c, tr("nothing found :(", "nada encontrado :("), tx, by, ts, faded, Paint.Align.LEFT);
                } else {
                    AppEntry store = essentials.get(8);
                    drawIcon(c, ib, store, theme.iconB);
                    text.setTextSize(ts);
                    String s = tr("Search \"", "Procurar \"") + query.trim() + tr("\" in Store", "\" na Loja");
                    CharSequence e = TextUtils.ellipsize(s, text, r.right - tx - 8 * d, TextUtils.TruncateAt.MIDDLE);
                    label(c, e.toString(), tx, by, ts, theme.line, Paint.Align.LEFT);
                }
                if (i < rowCount() - 1) {
                    rect(c, r.left + 4 * d, r.bottom - u / 2f, r.right - 4 * d, r.bottom + u / 2f,
                            blend(theme.win, theme.line, 0.12f));
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            gd.onTouchEvent(e);
            int a = e.getActionMasked();
            if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) && pressedRow >= 0) {
                pressedRow = -1;
                invalidate();
            }
            return true;
        }
    }

    // -------------------------------------------------------- group window

    void openGroup(final String gid) {
        closeMenu();
        dismissPopup();
        final TitleView title = new TitleView(groupName(gid), theme.title2, FOLDER, theme.line);
        android.widget.LinearLayout frame = windowFrame(title);
        GroupView gv = new GroupView(gid);
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        int p = Math.round(10 * d);
        lp.setMargins(p, p, p, 0);
        frame.addView(scroller(gv), lp);
        final android.app.Dialog dlg = showPixelDialog(frame, false);
        popupView = gv;
        popupTitle = title;
        title.onClose = new Runnable() {
            @Override
            public void run() {
                dlg.dismiss();
            }
        };
    }

    final class GroupView extends View {
        final String gid;
        List<AppEntry> items = new ArrayList<>();
        final RectF bAdd = new RectF(), bRename = new RectF(), bDelete = new RectF();
        int pressedT = -1; // tile index, or 1000/1001/1002 for the buttons
        final GestureDetector gd;
        float tw, th, g;

        GroupView(String gid) {
            super(HomeView.this.getContext());
            this.gid = gid;
            gd = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    pressedT = hit(e.getX(), e.getY());
                    invalidate();
                    return true;
                }

                @Override
                public boolean onSingleTapUp(MotionEvent e) {
                    int t = hit(e.getX(), e.getY());
                    pressedT = -1;
                    invalidate();
                    if (t >= 0 && t < items.size()) {
                        dismissPopup();
                        launchApp(items.get(t));
                    } else if (t == 1000) {
                        editGroupApps(GroupView.this.gid);
                    } else if (t == 1001) {
                        renameGroup(GroupView.this.gid);
                    } else if (t == 1002) {
                        deleteGroup(GroupView.this.gid, new Runnable() {
                            @Override
                            public void run() {
                                dismissPopup();
                            }
                        });
                    }
                    return true;
                }

                @Override
                public void onLongPress(MotionEvent e) {
                    int t = hit(e.getX(), e.getY());
                    pressedT = -1;
                    invalidate();
                    if (t >= 0 && t < items.size()) {
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        showTileOptions(items.get(t));
                    }
                }
            });
        }

        void compute(int w) {
            items = groupEntries(gid);
            g = 8 * d;
            tw = (w - 2 * g) / 3f;
            th = Math.max(tw * 0.92f, 84 * d);
        }

        int gridRows() {
            return Math.max(1, (items.size() + 2) / 3);
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            int w = MeasureSpec.getSize(ws);
            compute(w);
            float gridH = items.isEmpty() ? 60 * d : gridRows() * th + (gridRows() - 1) * g;
            float h = gridH + 12 * d + 40 * d + 2 * u;
            setMeasuredDimension(w, Math.round(h));
        }

        void tile(int i, RectF out) {
            int c = i % 3, r = i / 3;
            out.set(c * (tw + g), r * (th + g), c * (tw + g) + tw, r * (th + g) + th);
        }

        int hit(float x, float y) {
            for (int i = 0; i < items.size(); i++) {
                tile(i, tmp);
                if (tmp.contains(x, y)) return i;
            }
            if (bAdd.contains(x, y)) return 1000;
            if (bRename.contains(x, y)) return 1001;
            if (bDelete.contains(x, y)) return 1002;
            return -1;
        }

        @Override
        protected void onDraw(Canvas c) {
            int w = getWidth();
            float ts = 20 * sp;
            if (items.isEmpty()) {
                RectF r = new RectF(0, 0, w, 60 * d);
                label(c, tr("empty group — tap + apps", "grupo vazio — toque em + apps"), w / 2f,
                        baseline(r, ts), ts, blend(theme.line, theme.win, 0.5f), Paint.Align.CENTER);
            }
            for (int i = 0; i < items.size(); i++) {
                RectF r = new RectF();
                tile(i, r);
                drawTile(c, r, items.get(i), i, pressedT == i);
            }
            float by = getHeight() - 40 * d - 2 * u;
            float bw = (w - 2 * g) / 3f;
            bAdd.set(0, by, bw, by + 40 * d);
            bRename.set(bw + g, by, 2 * bw + g, by + 40 * d);
            bDelete.set(2 * bw + 2 * g, by, w, by + 40 * d);
            box(c, bAdd, theme.title1, pressedT == 1000, false);
            box(c, bRename, theme.win, pressedT == 1001, false);
            box(c, bDelete, theme.win, pressedT == 1002, false);
            label(c, tr("+ apps", "+ apps"), bAdd.centerX(), baseline(bAdd, ts), ts, theme.line, Paint.Align.CENTER);
            label(c, tr("rename", "renomear"), bRename.centerX(), baseline(bRename, ts), ts, theme.line, Paint.Align.CENTER);
            label(c, tr("delete", "apagar"), bDelete.centerX(), baseline(bDelete, ts), ts, theme.heart, Paint.Align.CENTER);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            gd.onTouchEvent(e);
            int a = e.getActionMasked();
            if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) && pressedT != -1) {
                pressedT = -1;
                invalidate();
            }
            return true;
        }
    }

    // ========================================================== hidden apps

    private void saveHidden() {
        prefs.edit().putString("hidden", TextUtils.join("\n", hidden)).apply();
        rebuildPages();
        invalidate();
    }

    private void hideApp(String key) {
        hidden.add(key);
        saveHidden();
        toast(tr("app hidden — see Start → Hidden apps", "app oculto — veja em Start → Apps ocultos"));
    }

    private void unhideApp(String key) {
        hidden.remove(key);
        saveHidden();
    }

    private List<AppEntry> hiddenEntries() {
        List<AppEntry> out = new ArrayList<>();
        for (AppEntry a : apps) if (hidden.contains(a.key)) out.add(a);
        return out;
    }

    /** Wraps a tall view so long lists scroll inside the pixel window. */
    private View scroller(View content) {
        android.widget.ScrollView sv = new android.widget.ScrollView(getContext()) {
            @Override
            protected void onMeasure(int ws, int hs) {
                int max = Math.round(H * 0.72f);
                if (max <= 0) max = Math.round(560 * d);
                super.onMeasure(ws, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
            }
        };
        sv.setVerticalScrollBarEnabled(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.addView(content);
        return sv;
    }

    void openHidden() {
        closeMenu();
        dismissPopup();
        final TitleView title = new TitleView(tr("hidden apps", "apps ocultos"), theme.title1, EYE, theme.line);
        android.widget.LinearLayout frame = windowFrame(title);
        HiddenView hv = new HiddenView();
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        int p = Math.round(10 * d);
        lp.setMargins(p, p, p, 0);
        frame.addView(scroller(hv), lp);
        final android.app.Dialog dlg = showPixelDialog(frame, false);
        popupView = hv;
        popupTitle = title;
        title.onClose = new Runnable() {
            @Override
            public void run() {
                dlg.dismiss();
            }
        };
    }

    /** List of hidden apps, each with "open" and "show" buttons. */
    final class HiddenView extends View {
        List<AppEntry> items = new ArrayList<>();
        int pressedRow = -1, pressedBtn = -1; // btn 0 = open, 1 = show
        final GestureDetector gd;

        HiddenView() {
            super(HomeView.this.getContext());
            gd = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    pressedRow = row(e.getY());
                    pressedBtn = btn(e.getX());
                    invalidate();
                    return true;
                }

                @Override
                public boolean onSingleTapUp(MotionEvent e) {
                    int r = row(e.getY()), b = btn(e.getX());
                    pressedRow = pressedBtn = -1;
                    invalidate();
                    if (r < 0 || r >= items.size()) return true;
                    AppEntry a = items.get(r);
                    if (b == 1) {
                        unhideApp(a.key);
                        toast(tr("app is visible again ♥", "o app voltou a aparecer ♥"));
                        refresh();
                    } else {
                        dismissPopup();
                        launchApp(a);
                    }
                    return true;
                }
            });
            refresh();
        }

        void refresh() {
            items = hiddenEntries();
            requestLayout();
            invalidate();
        }

        float rowH() {
            return 52 * d;
        }

        float btnW() {
            return 74 * d;
        }

        int row(float y) {
            int r = (int) (y / rowH());
            return r >= 0 && r < items.size() ? r : -1;
        }

        int btn(float x) {
            float right = getWidth();
            if (x >= right - btnW()) return 1;
            if (x >= right - 2 * btnW() - 6 * d) return 0;
            return -1; // the rest of the row also opens the app
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            int rows = Math.max(1, items.size());
            setMeasuredDimension(MeasureSpec.getSize(ws), Math.round(rows * rowH() + 4 * d));
        }

        @Override
        protected void onDraw(Canvas c) {
            float ts = 22 * sp, bs = 19 * sp;
            int faded = blend(theme.line, theme.win, 0.5f);
            if (items.isEmpty()) {
                RectF r = new RectF(0, 0, getWidth(), rowH());
                label(c, tr("no hidden apps — long-press an app", "nenhum app oculto — segure um app"),
                        getWidth() / 2f, baseline(r, bs), bs, faded, Paint.Align.CENTER);
                return;
            }
            for (int i = 0; i < items.size(); i++) {
                AppEntry a = items.get(i);
                RectF r = new RectF(0, i * rowH(), getWidth(), (i + 1) * rowH());
                float is = 34 * d;
                RectF ib = new RectF(r.left + 4 * d, r.centerY() - is / 2, r.left + 4 * d + is, r.centerY() + is / 2);
                drawIcon(c, ib, a, i % 2 == 0 ? theme.iconA : theme.iconB);
                RectF bShow = new RectF(r.right - btnW(), r.top + 8 * d, r.right - 2 * u, r.bottom - 8 * d);
                RectF bOpen = new RectF(bShow.left - 6 * d - btnW(), bShow.top, bShow.left - 6 * d, bShow.bottom);
                box(c, bOpen, theme.title1, pressedRow == i && pressedBtn == 0, false);
                box(c, bShow, theme.win, pressedRow == i && pressedBtn == 1, false);
                label(c, tr("open", "abrir"), bOpen.centerX(), baseline(bOpen, bs), bs, theme.line, Paint.Align.CENTER);
                label(c, tr("show", "mostrar"), bShow.centerX(), baseline(bShow, bs), bs, theme.line, Paint.Align.CENTER);
                float tx = ib.right + 10 * d;
                text.setTextSize(ts);
                CharSequence l = TextUtils.ellipsize(a.label, text, bOpen.left - 8 * d - tx, TextUtils.TruncateAt.END);
                int col = pressedRow == i && pressedBtn < 0 ? faded : theme.line;
                label(c, l.toString(), tx, baseline(r, ts), ts, col, Paint.Align.LEFT);
                if (i < items.size() - 1) {
                    rect(c, r.left, r.bottom - u / 2f, r.right, r.bottom + u / 2f, blend(theme.win, theme.line, 0.12f));
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            gd.onTouchEvent(e);
            int a = e.getActionMasked();
            if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) && pressedRow >= 0) {
                pressedRow = pressedBtn = -1;
                invalidate();
            }
            return true;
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
