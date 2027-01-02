package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.*;

/* echo code, two against two: one of a team gives a one word clue, the partner finds the hidden words */
final class Echo {
  private static final int TARGETS = 3, CELLS = 16, SECONDS = 60, GOAL = 10;
  private static final int BLUE = 0, RED = 1, GOLD = 0xffe8a317;
  private static final String[] TEAM = {"الفريق الأزرق", "الفريق الأحمر"};
  private static final String[] SHORT = {"الأزرق", "الأحمر"};
  private static final int[] COLOUR = {0xff1f66b5, 0xffcf3b36};

  private final MainActivity ui;
  private final Games games;
  private final List<String> ps;
  private final int[] score = new int[2];
  private int turn;
  private List<String> secret, board;
  private String clue;
  private boolean changed;

  Echo(MainActivity ui, Games games, List<String> ps) { this.ui = ui; this.games = games; this.ps = new ArrayList<>(ps); }

  /* players 0 and 1 are blue, 2 and 3 red; partners swap jobs every time their team comes back */
  private int team() { return turn % 2; }
  private String giver() { return ps.get(team() * 2 + turn / 2 % 2); }
  private String guesser() { return ps.get(team() * 2 + 1 - turn / 2 % 2); }

  private LinearLayout.LayoutParams space(int top) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = ui.dp(top);
    return p;
  }

  /* ---------- the first screen ---------- */
  void intro() {
    ui.fresh();
    ui.screen("شفرة الصدى", games::quit);
    ui.page.addView(hero(), space(0));
    ui.card("واحد من الفريق ينطي تلميح بكلمة وحدة،\nوشريكه يطلع 3 كلمات من 16 خلال دقيقة.\nأول فريق يوصل " + GOAL + " يفوز.");
    TextView h = ui.label("👥 الفرق", 20, ui.color(Ui.TEXT));
    h.setTypeface(Pic.bold(ui));
    h.setGravity(android.view.Gravity.CENTER);
    ui.page.addView(h, space(8));
    ui.page.addView(teams(), space(4));
    ui.wide("▶ ابدأ اللعبة", true, this::pass);
    ui.wide("🔀 بدّل الفرق", false, () -> { Collections.swap(ps, 1, 2 + Logic.R.nextInt(2)); intro(); });
  }

  /* a question bubble over five heads, then the two ribbons */
  private View hero() {
    return new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, Math.round(s * .6f)); }
      @Override protected void onDraw(Canvas c) {
        float w = getWidth(), u = w / 100f;
        int dark = 0xff1f4d3a;
        p.setStyle(Paint.Style.FILL);
        p.setColor(dark);
        c.drawCircle(50 * u, 11 * u, 11 * u, p);
        c.drawCircle(43 * u, 20 * u, 3 * u, p);
        p.setColor(0xfffffdf6);
        c.drawCircle(50 * u, 11 * u, 9.5f * u, p);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Pic.bold(ui));
        p.setColor(dark);
        p.setTextSize(15 * u);
        c.drawText("؟", 50 * u, 16 * u, p);
        for (int i = 0; i < 5; i++) {
          float x = (26 + i * 12) * u, y = (i % 2 == 0 ? 28 : 25) * u;
          c.drawCircle(x, y, 4 * u, p);
          c.drawRoundRect(x - 6 * u, y + 4.5f * u, x + 6 * u, y + 15 * u, 6 * u, 6 * u, p);
        }
        Glossy.paint(c, p, dark, 10 * u, 34 * u, 90 * u, 50 * u, 3 * u, 1.5f * u);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xffffffff);
        p.setTextSize(10 * u);
        c.drawText("شفرة الصدى", 50 * u, 45 * u, p);
        Glossy.paint(c, p, 0xfff2b92e, 17 * u, 49 * u, 83 * u, 58 * u, 1.8f * u, u);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xff3a2a10);
        p.setTextSize(4.6f * u);
        c.drawText("خمّن الكلمة من التلميح", 50 * u, 54.7f * u, p);
      }
    };
  }

  /* the two sides face to face; the view also serves the result screen */
  private View teams() {
    return new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, Math.round(s * .5f)); }
      @Override protected void onDraw(Canvas c) {
        float w = getWidth(), u = w / 100f;
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Pic.bold(ui));
        for (int t = 0; t < 2; t++) {
          float l = (t == BLUE ? 0 : 57) * u, mid = l + 21.5f * u;
          Glossy.paint(c, p, COLOUR[t], l, 0, l + 43 * u, 50 * u, 6 * u, 1.8f * u);
          for (int k = 0; k < 2; k++)
            Face.draw(c, p, mid + (k == 0 ? 9.5f : -9.5f) * u, 12 * u, 9 * u, ui.faceOf(ps.get(t * 2 + k)));
          p.setStyle(Paint.Style.FILL);
          p.setColor(0xffffffff);
          p.setTextSize(4.6f * u);
          c.drawText(TEAM[t], mid, 27 * u, p);
          float size = 3.8f * u;
          String names = "\u200F" + ps.get(t * 2) + " و " + ps.get(t * 2 + 1);
          p.setTextSize(size);
          while (p.measureText(names) > 39 * u && size > 2.4f * u) p.setTextSize(size -= u * .3f);
          c.drawText(names, mid, 33.5f * u, p);
          p.setTextSize(11 * u);
          c.drawText(String.valueOf(score[t]), mid, 45.5f * u, p);
        }
        p.setColor(0xffe8a317);
        p.setTextSize(11 * u);
        c.drawText("VS", 50 * u, 29 * u, p);
      }
    };
  }

  /* ---------- a turn ---------- */
  private void pass() {
    changed = false;
    deal();
    games.handoff(giver(), this::give);
  }
  private void deal() {
    List<Store.Word> pool = ui.store.words();
    pool.removeIf(w -> !w.tags.contains("link"));
    secret = new ArrayList<>();
    for (Store.Word w : ui.store.pick(pool, TARGETS)) secret.add(w.text);
    Set<String> rest = new LinkedHashSet<>();
    for (Store.Word w : pool) if (!secret.contains(w.text)) rest.add(w.text);
    List<String> b = new ArrayList<>(Logic.shuffled(rest).subList(0, CELLS - TARGETS));
    b.addAll(secret);
    board = Logic.shuffled(b);
  }

  /* one score on each side, and between them whatever the screen needs */
  private TextView hud(boolean clock) {
    LinearLayout r = ui.row();
    TextView middle = null;
    /* in a right-to-left row the first view is the rightmost one */
    for (int i = 0; i < 3; i++) {
      if (i == 1) {
        middle = ui.label(clock ? "" : "VS", 26, clock ? 0xffffffff : 0xffe8a317);
        middle.setTypeface(Pic.bold(ui));
        middle.setGravity(android.view.Gravity.CENTER);
        if (clock) {
          android.graphics.drawable.GradientDrawable g = ui.shape(ui.color(Ui.SLATE));
          g.setCornerRadius(ui.dp(60));
          g.setStroke(ui.dp(6), 0xfff2b92e);
          middle.setBackground(g);
        }
        r.addView(middle, new LinearLayout.LayoutParams(ui.dp(100), ui.dp(100)));
        continue;
      }
      int t = i == 0 ? RED : BLUE;
      TextView plate = ui.label(SHORT[t] + "\n" + score[t], 20, 0xffffffff);
      plate.setTypeface(Pic.bold(ui));
      plate.setGravity(android.view.Gravity.CENTER);
      plate.setBackground(new Glossy(COLOUR[t], ui.dp(18), ui.dp(5)));
      plate.setPadding(0, ui.dp(8), 0, ui.dp(12));
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(ui.dp(6));
      p.setMarginEnd(ui.dp(6));
      r.addView(plate, p);
    }
    ui.page.addView(r, space(4));
    return middle;
  }

  private void clueCard(String title, String sub) {
    TextView t = ui.label("💡 " + title + "\n" + sub, 24, 0xff3a2a10);
    t.setTypeface(Pic.bold(ui));
    t.setGravity(android.view.Gravity.CENTER);
    t.setBackground(new Glossy(0xffffe3ad, ui.dp(18), ui.dp(4)));
    t.setPadding(ui.dp(14), ui.dp(10), ui.dp(14), ui.dp(14));
    ui.page.addView(t, space(12));
  }

  private Tile tile(int kind, String text, int colour, Runnable r) {
    Tile t = new Tile(ui, kind, null, text.replaceFirst("^[^\\p{L}]+", ""), colour, 0);
    ui.dress(t, text, false, r);
    t.setBackgroundColor(0);
    t.setElevation(0);
    return t;
  }
  /* the sixteen words, four in a line */
  private List<Tile> grid(List<Integer> gold, java.util.function.IntConsumer tap) {
    List<Tile> made = new ArrayList<>();
    LinearLayout r = null;
    for (int i = 0; i < board.size(); i++) {
      if (i % 4 == 0) { r = ui.row(); ui.page.addView(r, space(i == 0 ? 12 : 8)); }
      final int k = i;
      Tile t = tile(Tile.CELL, board.get(i), gold.contains(i) ? GOLD : ui.color(Ui.CARD), () -> tap.accept(k));
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(ui.dp(3));
      p.setMarginEnd(ui.dp(3));
      r.addView(t, p);
      made.add(t);
    }
    return made;
  }

  private void give() {
    ui.screen("التلميح السري", games::quit);
    hud(false);
    clueCard("كلماتك بالذهبي", "اربطهن بكلمة وحدة");
    List<Integer> gold = new ArrayList<>();
    for (String s : secret) gold.add(board.indexOf(s));
    grid(gold, i -> { });
    EditText in = ui.input("اكتب التلميح (كلمة وحدة)", 1);
    ui.wide("✅ ثبّت التلميح", true, () -> {
      String err = Logic.badClue(in.getText().toString(), secret);
      if (!err.isEmpty()) { ui.toast(err.replace("الكلمتين", "الكلمات")); return; }
      clue = in.getText().toString().trim();
      ((android.view.inputmethod.InputMethodManager) ui.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(in.getWindowToken(), 0);
      games.handoff(guesser(), this::guess);
    });
    /* new words only before a clue was ever shown, or the change button would reroll the board */
    if (!changed) ui.wide("🔄 غيّر الكلمات", false, () -> { deal(); give(); });
  }

  private void guess() {
    ui.screen("شفرة الصدى", games::quit);
    TextView clock = hud(true);
    clueCard(clue, "(كلمة واحدة)");
    final List<Integer> sel = new ArrayList<>();
    final List<Tile> tiles = new ArrayList<>();
    final boolean[] done = {false};
    tiles.addAll(grid(Collections.emptyList(), i -> {
      if (done[0]) return;
      if (!sel.remove(Integer.valueOf(i))) {
        if (sel.size() >= TARGETS) { ui.toast("ثلاث كلمات بس. شيل وحدة أول."); return; }
        sel.add(i);
      }
      ui.sound.tick();
      tiles.get(i).on(sel.contains(i));
    }));
    Runnable finish = () -> { if (done[0]) return; done[0] = true; result(sel); };
    LinearLayout r = ui.row();
    r.setBaselineAligned(false);
    List<Tile> controls = new ArrayList<>();
    controls.add(tile(Tile.ACTION, "✅ موافق", ui.color(Ui.ACCENT), () -> {
      if (sel.isEmpty()) ui.toast("اختار كلمة على الأقل."); else finish.run();
    }));
    controls.add(tile(Tile.ACTION, "⏭️ تخطي", ui.color(Ui.ALT), () -> ui.ask("تتخطون الدور بلا نقاط؟", () -> { sel.clear(); finish.run(); })));
    if (!changed) controls.add(tile(Tile.ACTION, "🔄 غيّر التلميح", ui.color(Ui.SLATE), () -> {
      changed = true;
      done[0] = true;
      games.handoff(giver(), this::give);
    }));
    for (Tile t : controls) {
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(ui.dp(4));
      p.setMarginEnd(ui.dp(4));
      r.addView(t, p);
    }
    ui.page.addView(r, space(14));
    /* when the time is over whatever is chosen counts */
    ui.countdown(SECONDS, clock, () -> { ui.dismiss(); finish.run(); });
  }

  private void result(List<Integer> sel) {
    ui.stopClock();
    int t = team(), hit = 0;
    for (int i : sel) if (secret.contains(board.get(i))) hit++;
    score[t] += hit;
    turn++;
    /* both teams get the same number of turns before anyone wins */
    boolean over = turn % 2 == 0 && Math.max(score[0], score[1]) >= GOAL && score[0] != score[1];
    if (hit > 0) ui.sound.win(); else ui.sound.bad();
    ui.fresh();
    ui.screen("شفرة الصدى", games::quit);
    final int found = hit;
    View cup = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, Math.round(s * .58f)); }
      @Override protected void onDraw(Canvas c) {
        float w = getWidth(), u = w / 100f;
        Pic.draw(ui, c, found == TARGETS ? "trophy" : found > 0 ? "party" : "watch", 50 * u, 18 * u, 36 * u);
        if (found == TARGETS) for (int i = 0; i < 6; i++)
          Pic.draw(ui, c, "star", (i < 3 ? 14 + i * 6 : 68 + (i - 3) * 6) * u, (8 + i % 3 * 10) * u, 6 * u);
        Glossy.paint(c, p, COLOUR[t], 14 * u, 36 * u, 86 * u, 49 * u, 4 * u, 1.5f * u);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Pic.bold(ui));
        p.setColor(0xffffffff);
        p.setTextSize(7 * u);
        c.drawText(TEAM[t], 50 * u, 45 * u, p);
        p.setColor(ui.color(Ui.TEXT));
        p.setTextSize(6 * u);
        c.drawText("\u200F" + (found == TARGETS ? "طلّع الكلمات كلها!" : "جاب " + found + " من " + TARGETS), 50 * u, 56 * u, p);
      }
    };
    ui.page.addView(cup, space(0));
    clueCard("التلميح كان:", clue);
    TextView h = ui.label("الكلمات الصحيحة:", 16, ui.color(Ui.TEXT));
    h.setTypeface(Pic.bold(ui));
    h.setGravity(android.view.Gravity.CENTER);
    ui.page.addView(h, space(12));
    LinearLayout r = ui.row();
    for (String s : secret) {
      boolean got = sel.contains(board.indexOf(s));
      TextView chip = ui.label((got ? "✓ " : "") + s, 17, got ? 0xffffffff : ui.color(Ui.TEXT));
      chip.setTypeface(Pic.bold(ui));
      chip.setGravity(android.view.Gravity.CENTER);
      chip.setBackground(new Glossy(got ? ui.color(Ui.ACCENT) : ui.color(Ui.CARD), ui.dp(16), ui.dp(4)));
      chip.setPadding(ui.dp(4), ui.dp(12), ui.dp(4), ui.dp(16));
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(ui.dp(4));
      p.setMarginEnd(ui.dp(4));
      r.addView(chip, p);
    }
    ui.page.addView(r, space(6));
    hud(false);
    if (over) ui.wide("🏆 شوفوا الفايز", true, this::end);
    else ui.wide("جولة جديدة", true, this::pass);
    ui.wide("الرئيسية", false, ui::home);
  }

  private void end() {
    int w = score[0] > score[1] ? BLUE : RED;
    List<String> winners = Arrays.asList(ps.get(w * 2), ps.get(w * 2 + 1));
    ui.store.addWins(winners);
    ui.champion(games::quit, ps, winners, () -> ui.finish("خلصت اللعبة: فاز " + TEAM[w] + " 🏆",
        TEAM[0] + ": " + score[0] + "\n" + TEAM[1] + ": " + score[1], winners, () -> new Echo(ui, games, ps).intro()));
  }
}
