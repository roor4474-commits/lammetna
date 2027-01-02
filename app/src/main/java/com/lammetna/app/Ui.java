package com.lammetna.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/* native screen toolkit: every screen is built from real Android views */
abstract class Ui extends Activity {
  static final String[][] THEMES = Theme.ALL;
  static final int BG = 2, CARD = 3, TEXT = 4, MUTED = 5, ACCENT = 6, ON = 7, HEAD = 8, HEADTEXT = 9, DANGER = 10, ALT = 11, WARN = 12, SLATE = 13;

  static final String BOT = "الكمبيوتر 🤖";
  /* strength of the computer opponent */
  int level = 1;
  Store store;
  Sound sound;
  Voice voice;
  String scene = "home";
  private FrameLayout frame;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private Runnable clock, back;
  private boolean paused;
  private ScrollView scroll;
  private Fx backdrop;
  private String lastTitle;
  private int[] palette;
  LinearLayout page;
  AlertDialog dialog;
  void dismiss() { if (dialog != null) dialog.dismiss(); dialog = null; }

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    Face.context = this;
    store = new Store(this);
    sound = new Sound(store);
    voice = new Voice(this);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    /* phones stay upright; a tablet turns whichever way it is held */
    if (getResources().getConfiguration().smallestScreenWidthDp < 600)
      setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
  }
  @Override protected void onResume() { super.onResume(); sound.music(true); sound.resumeAmbient(); }
  @Override protected void onPause() { super.onPause(); voice.stop(); sound.music(false); sound.pauseAmbient(); }
  @Override public void onBackPressed() { if (back != null) back.run(); else super.onBackPressed(); }

  /* "auto" is cream by day and dark by night */
  String theme() {
    String t = store.theme();
    if (!t.equals("auto")) return t;
    /* شفرة الصدى keeps its cream look at night unless a theme was chosen */
    if ("echo".equals(scene)) return "green";
    int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
    return hour >= 6 && hour < 18 ? "green" : "night";
  }
  /* parsed once per screen: color() is called from drawing code */
  int color(int i) {
    if (palette == null) {
      String now = theme();
      String[] row = THEMES[0];
      for (String[] t : THEMES) if (t[0].equals(now)) row = t;
      palette = new int[row.length];
      for (int k = BG; k < row.length; k++) palette[k] = Color.parseColor(row[k]);
    }
    return palette[i];
  }
  int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

  /* the next screen starts at its top, even under the same title */
  void fresh() { lastTitle = null; }
  void screen(String title, Runnable onBack) {
    stopClock();
    back = onBack;
    palette = null;
    /* redrawing the same screen keeps its scroll position and doesn't animate */
    boolean same = title != null && title.equals(lastTitle);
    lastTitle = title;
    if (frame == null) {
      frame = new FrameLayout(this);
      backdrop = new Fx(this);
      scroll = new ScrollView(this);
      scroll.setFillViewport(true);
      scroll.setVerticalScrollBarEnabled(false);
      frame.addView(backdrop, new FrameLayout.LayoutParams(-1, -1));
      frame.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
      setContentView(frame);
    }
    /* drop confetti and overlays left from the previous screen */
    while (frame.getChildCount() > 2) frame.removeViewAt(2);
    backdrop.set(scene, color(BG), theme());
    page = new Column(this, dp(600));
    page.setOrientation(LinearLayout.VERTICAL);
    page.setPadding(dp(16), dp(14), dp(16), dp(28));
    page.setClipToPadding(false);
    scroll.removeAllViews();
    scroll.setBackgroundColor(0);
    scroll.addView(page, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_HORIZONTAL));
    if (!same) {
      scroll.scrollTo(0, 0);
      page.setAlpha(0);
      page.setTranslationY(dp(12));
      page.animate().alpha(1).translationY(0).setDuration(160).start();
    }
    getWindow().setStatusBarColor(title == null ? color(BG) : color(HEAD));
    getWindow().setNavigationBarColor(color(BG));
    boolean dark = Theme.dark(theme());
    getWindow().getDecorView().setSystemUiVisibility(dark || title != null ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    if (title != null) header(title, onBack);
  }
  void bottomBar(String[] items, Runnable[] go) {
    LinearLayout bar = new Column(this, dp(600));
    bar.setGravity(Gravity.CENTER_VERTICAL);
    GradientDrawable g = new GradientDrawable();
    g.setColor(color(HEAD));
    float r = dp(24);
    g.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
    bar.setBackground(g);
    bar.setElevation(dp(8));
    bar.setPadding(dp(4), dp(6), dp(4), dp(6));
    for (int i = 0; i < items.length; i++) {
      Button b = button(items[i], false, go[i]);
      b.setText(items[i].replaceFirst(" ", "\n"));
      b.setTextSize(11);
      b.setPadding(0, 0, 0, 0);
      b.setBackground(round(0, 14));
      b.setTextColor(color(ON));
      b.setElevation(0);
      bar.addView(b, new LinearLayout.LayoutParams(0, dp(66), 1));
    }
    frame.addView(bar, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
  }
  /* the colour of the game being played */
  int tone() { return Art.has(scene) ? Art.tint(scene) : color(ACCENT); }
  GradientDrawable gradient(int colour, int radius) {
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{Draw.mix(colour, 0xffffff, .22f), Draw.mix(colour, 0, .14f)});
    g.setCornerRadius(dp(radius));
    return g;
  }
  /* the shared header: a dark bar with the title in the middle, back on the left, the game on the right */
  private void header(String title, Runnable onBack) {
    LinearLayout head = row();
    GradientDrawable g = new GradientDrawable();
    g.setColor(color(HEAD));
    float r = dp(28);
    g.setCornerRadii(new float[]{0, 0, 0, 0, r, r, r, r});
    head.setBackground(g);
    head.setElevation(dp(5));
    head.setPadding(dp(10), dp(8), dp(10), dp(10));
    /* in a right-to-left row the first view is the rightmost one */
    final String id = Art.has(scene) ? scene : null;
    View mark = new View(this) {
      final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
      @Override protected void onDraw(android.graphics.Canvas c) {
        if (id != null) Art.tile(c, p, id, getWidth() * .08f, getWidth() * .08f, getWidth() * .84f);
      }
    };
    head.addView(mark, new LinearLayout.LayoutParams(dp(48), dp(48)));
    /* the emoji some titles start with is replaced by the drawing */
    TextView t = label(title.replaceFirst("^[^\\p{L}\\p{N}]+", ""), 22, color(title.equals("جمعتنا") ? HEADTEXT : ON));
    if (title.equals("جمعتنا")) { t.setText("👑 جمعتنا"); t.setTextSize(27); }
    t.setTypeface(Pic.bold(this));
    t.setMinHeight(dp(48));
    t.setGravity(Gravity.CENTER);
    head.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
    if (onBack != null) {
      /* drawn, so neither the font nor right-to-left mirroring can turn it around */
      Button b = dress(new Button(this) {
        final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        @Override protected void onDraw(android.graphics.Canvas c) {
          float w = getWidth(), h = getHeight();
          p.setColor(Color.WHITE);
          p.setStrokeWidth(dp(4));
          p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
          c.drawLine(w * .40f, h * .5f, w * .58f, h * .32f, p);
          c.drawLine(w * .40f, h * .5f, w * .58f, h * .68f, p);
        }
      }, "‹", false, onBack);
      b.setBackground(round(0x22ffffff, 16));
      b.setTextColor(Color.WHITE);
      b.setElevation(0);
      b.setMinHeight(dp(48));
      head.addView(b, new LinearLayout.LayoutParams(dp(48), dp(48)));
    } else head.addView(new View(this), new LinearLayout.LayoutParams(dp(48), dp(48)));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.leftMargin = p.rightMargin = dp(-16);
    p.topMargin = dp(-14);
    p.bottomMargin = dp(4);
    page.addView(head, p);
  }
  private GradientDrawable round(int fill, int radius) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(fill);
    g.setCornerRadius(dp(radius));
    return g;
  }
  /* a question in its own box, so it never gets lost among the buttons */
  TextView question(String s) {
    TextView t = label(s, 22, Color.WHITE);
    t.setTypeface(Pic.bold(this));
    t.setGravity(Gravity.CENTER);
    t.setLineSpacing(0, 1.2f);
    GradientDrawable g = round(color(SLATE), 22);
    g.setStroke(dp(3), color(HEADTEXT));
    t.setBackground(g);
    t.setElevation(dp(4));
    t.setPadding(dp(18), dp(20), dp(18), dp(20));
    LinearLayout.LayoutParams p = gap();
    p.topMargin = dp(12);
    page.addView(t, p);
    return t;
  }
  /* the shared timer: a dark dial with a gold ring; countdown() writes into it */
  TextView timer() {
    TextView t = label("", 28, Color.WHITE);
    t.setTypeface(Pic.bold(this));
    t.setGravity(Gravity.CENTER);
    GradientDrawable g = round(color(SLATE), 60);
    g.setStroke(dp(7), 0xfff2b92e);
    t.setBackground(g);
    t.setElevation(dp(4));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(112), dp(112));
    p.gravity = Gravity.CENTER_HORIZONTAL;
    p.topMargin = dp(10);
    page.addView(t, p);
    return t;
  }
  /* the shared judge controls: green for right, red for wrong, side by side */
  void judge(String yes, Runnable onYes, String no, Runnable onNo) {
    LinearLayout r = row();
    r.setBaselineAligned(false);
    for (int i = 0; i < 2; i++) {
      String s = i == 0 ? yes : no;
      if (s == null) continue;
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(dp(4));
      p.setMarginEnd(dp(4));
      Button b = button(s, i == 0, i == 0 ? onYes : onNo);
      b.setMinHeight(dp(68));
      r.addView(b, p);
    }
    page.addView(r, gap());
  }
  GradientDrawable shape(int fill) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(fill);
    g.setCornerRadius(dp(22));
    g.setStroke(dp(1), (color(MUTED) & 0x00ffffff) | 0x22000000);
    return g;
  }
  LinearLayout row() {
    LinearLayout r = new LinearLayout(this);
    r.setOrientation(LinearLayout.HORIZONTAL);
    r.setGravity(Gravity.CENTER_VERTICAL);
    return r;
  }
  TextView label(String s, int size, int colour) {
    TextView t = new TextView(this);
    t.setText(s);
    /* a Latin name at the start must not flip the sentence */
    t.setTextDirection(View.TEXT_DIRECTION_RTL);
    t.setTextSize(size);
    t.setTextColor(colour);
    t.setTypeface(Pic.regular(this));
    return t;
  }
  private TextView centered(String s, int size, int colour) {
    TextView t = label(s, size, colour);
    t.setGravity(Gravity.CENTER);
    t.setPadding(0, dp(6), 0, dp(6));
    page.addView(t);
    return t;
  }
  TextView text(String s) { return centered(s, 16, color(TEXT)); }
  TextView muted(String s) { return centered(s, 14, color(MUTED)); }
  TextView big(String s) { TextView t = centered(s, 30, color(TEXT)); t.setTypeface(Pic.bold(this)); return t; }
  TextView card(String s) {
    ScoreRows rows = ScoreRows.of(this, s);
    if (rows != null) { page.addView(rows, gap()); return rows; }
    TextView t = label(s, 16, color(TEXT));
    t.setBackground(shape(color(CARD)));
    t.setPadding(dp(16), dp(14), dp(16), dp(14));
    t.setLineSpacing(0, 1.25f);
    t.setElevation(dp(2));
    page.addView(t, gap());
    return t;
  }
  private LinearLayout.LayoutParams gap() {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = dp(10);
    return p;
  }
  Button button(String s, boolean selected, Runnable r) { return dress(new Button(this), s, selected, r); }
  Button dress(Button b, String s, boolean selected, Runnable r) {
    b.setText(s);
    b.setAllCaps(false);
    b.setTextSize(16);
    b.setSoundEffectsEnabled(false);
    b.setStateListAnimator(null);
    b.setMinHeight(dp(56));
    b.setElevation(dp(2));
    b.setPadding(dp(6), dp(8), dp(6), dp(8));
    int role = role(s, selected);
    b.setBackground(new Glossy(color(role), dp(20), dp(4)));
    b.setTextColor(role == CARD ? color(TEXT) : Color.WHITE);
    b.setTypeface(Pic.bold(this));
    b.setIncludeFontPadding(false);
    /* gives way a little under the finger */
    b.setOnTouchListener((v, e) -> {
      int a = e.getActionMasked();
      if (a == MotionEvent.ACTION_DOWN) v.animate().scaleX(.96f).scaleY(.96f).setDuration(70).start();
      else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) v.animate().scaleX(1).scaleY(1).setDuration(140).start();
      return false;
    });
    b.setOnClickListener(v -> { sound.click(); r.run(); });
    return b;
  }
  /* what a button does decides its colour */
  private static int role(String s, boolean selected) {
    if (s.startsWith("❌")) return DANGER;
    if (s.startsWith("✅")) return ACCENT;
    if (s.startsWith("⏭") || s.startsWith("🔄") || s.startsWith("جولة ثانية")) return ALT;
    if (s.startsWith("🎡")) return WARN;
    if (s.equals("الرئيسية") || s.startsWith("↩")) return SLATE;
    return selected ? ACCENT : CARD;
  }
  Button wide(String s, boolean primary, Runnable r) {
    Button b = button(s, primary, r);
    page.addView(b, gap());
    return b;
  }
  /* buttons in equal columns; selected may be null */
  List<Button> grid(List<String> items, int columns, List<Integer> selected, IntConsumer onClick) {
    LinearLayout r = null;
    List<Button> made = new ArrayList<>();
    for (int i = 0; i < items.size(); i++) {
      if (i % columns == 0) { r = row(); r.setBaselineAligned(false); page.addView(r, gap()); }
      final int k = i;
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(dp(4));
      p.setMarginEnd(dp(4));
      boolean on = selected != null && selected.contains(i);
      String item = items.get(i), who = item.replaceFirst("^[✋🔔] ", "");
      Button b = store.players.contains(who) || who.equals(BOT)
          ? dress(new Seat(this, who, faceOf(who), on), item, on, () -> onClick.accept(k))
          : button(item, on, () -> onClick.accept(k));
      r.addView(b, p);
      made.add(b);
    }
    for (int i = items.size(); r != null && i % columns != 0; i++) r.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    return made;
  }
  EditText input(String hint, int lines) {
    EditText e = new EditText(this);
    e.setHint(hint);
    e.setTextColor(color(TEXT));
    e.setHintTextColor(color(MUTED));
    e.setBackground(shape(color(CARD)));
    e.setPadding(dp(14), dp(12), dp(14), dp(12));
    if (lines == 1) e.setSingleLine(true); else e.setMinLines(lines);
    page.addView(e, gap());
    return e;
  }
  void toast(String s) { new AlertDialog.Builder(this).setMessage(s).setPositiveButton("تمام", null).show(); }
  void ask(String s, Runnable yes) {
    new AlertDialog.Builder(this).setMessage(s).setPositiveButton("إي", (d, w) -> yes.run()).setNegativeButton("لا", null).show();
  }
  /* each game has its own backdrop and music */
  void scene(String s) { scene = s; sound.scene(s); }
  void confetti() { frame.addView(new Confetti(this), new FrameLayout.LayoutParams(-1, -1)); }
  void overlay(String kind, String icon, String title) { frame.addView(new Overlay(this, kind, icon, title), new FrameLayout.LayoutParams(-1, -1)); }
  void shake() {
    final View v = page;
    final int[] k = {0};
    buzz(250);
    new Runnable() {
      @Override public void run() {
        v.setTranslationX(k[0] < 9 ? (k[0] % 2 == 0 ? 1 : -1) * dp(12 - k[0]) : 0);
        if (++k[0] <= 9) v.postDelayed(this, 45);
      }
    }.run();
  }
  void announce(String key) { if (store.flag("voice")) voice.play(key); }
  /* a playing card that flips over to show a secret */
  void flipCard(String emoji, String title, String sub, String colour) {
    LinearLayout card = new LinearLayout(this);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setGravity(Gravity.CENTER);
    card.setPadding(dp(18), dp(28), dp(18), dp(28));
    GradientDrawable g = new GradientDrawable();
    g.setColor(Color.parseColor(colour));
    g.setCornerRadius(dp(26));
    g.setStroke(dp(6), Color.parseColor("#fffdf8"));
    card.setBackground(g);
    for (String[] part : new String[][]{{emoji, "76"}, {title, "30"}, {sub, "17"}}) {
      if (part[0].isEmpty()) continue;
      TextView t = label(part[0], Integer.parseInt(part[1]), Color.WHITE);
      t.setGravity(Gravity.CENTER);
      if (part[1].equals("30")) t.setTypeface(Pic.bold(this));
      card.addView(t, new LinearLayout.LayoutParams(-1, -2));
    }
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = dp(16);
    page.addView(card, p);
    card.setCameraDistance(dp(8000));
    /* the same drum roll and shake for every role, so nothing leaks to the table */
    card.setVisibility(View.INVISIBLE);
    TextView wait = muted("🥁 ...");
    sound.drum();
    card.postDelayed(() -> {
      wait.setText("");
      card.setVisibility(View.VISIBLE);
      card.setRotationY(90);
      card.animate().rotationY(0).setDuration(320).start();
      shake();
    }, 500);
  }
  void face(String player, int size) { face(player, size, 0); }
  int faceOf(String player) { return player.equals(BOT) ? Face.ROBOT : store.face(player); }
  void face(String player, int size, int mood) {
    Face f = new Face(this, faceOf(player)).mood(mood);
    page.addView(f, new LinearLayout.LayoutParams(-1, dp(size)));
    pop(f);
  }

  void buzz(int ms) {
    if (!store.flag("buzz")) return;
    try {
      Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
      if (v != null) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
    } catch (RuntimeException ignored) { }
  }
  /* little bounce for reveals and wins */
  void pop(View v) {
    v.setScaleX(.8f);
    v.setScaleY(.8f);
    v.animate().scaleX(1f).scaleY(1f).setDuration(220).start();
  }
  /* shared end screen: records the winners for the night leaderboard */
  abstract void finish(String title, String body, List<String> winners, Runnable again);

  void stopClock() { if (clock != null) handler.removeCallbacks(clock); clock = null; paused = false; }
  void togglePause() { paused = !paused; }
  void later(int ms, Runnable r) { handler.postDelayed(r, ms); }
  void countdown(int seconds, TextView view, Runnable done) {
    stopClock();
    final int[] left = {seconds};
    view.setText(time(seconds));
    clock = new Runnable() {
      @Override public void run() {
        if (!paused) {
          left[0]--;
          view.setText(time(left[0]));
          if (left[0] <= 10) view.setTextColor(Color.parseColor("#e0533d"));
          if (left[0] > 0 && left[0] <= 10) { sound.tick(); if (left[0] <= 5) handler.postDelayed(sound::tick, 500); }
          if (left[0] <= 0) { clock = null; sound.end(); announce("time"); if (done != null) done.run(); return; }
        }
        handler.postDelayed(this, 1000);
      }
    };
    handler.postDelayed(clock, 1000);
  }
  private static String time(int s) { return (s / 60) + ":" + (s % 60 < 10 ? "0" : "") + (s % 60); }
}
