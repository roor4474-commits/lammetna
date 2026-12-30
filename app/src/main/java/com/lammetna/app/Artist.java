package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import java.util.*;

/* the fake artist: one shared painting, one stroke each, and one painter who has no idea what it is */
final class Artist {
  static final String[][] WORDS = {
    {"حيوانات", "بزونة،فيل،زرافة،سمكة،جمل،ديج،سلحفاة،أرنب،عنكبوت،فراشة،تمساح،بطريق،نحلة،قنفذ،حوت"},
    {"أكلات", "دولمة،كباب،بيتزا،رقية،موز،سمك مسكوف،همبركر،دوندرمة،صمونة،كليچة،بيض مقلي،عنب،كيكة"},
    {"أشياء بالبيت", "استكان،قوري،مروحة،ثلاجة،تلفزيون،مبردة،ساعة حايط،كنتور،مخدة،مكنسة،لالة،مفتاح،شمسية"},
    {"أماكن", "مدرسة،مستشفى،جامع،گهوة،مطار،ملعب،حديقة حيوانات،سوگ،بحر،مزرعة،برج،جسر،خيمة"},
    {"مواصلات", "ستوتة،تكسي،طيارة،بلم،قطار،دراجة،صاروخ،سيارة إسعاف،باص،منطاد"},
    {"طبيعة", "نخلة،شلال،بركان،قوس قزح،جبل،گمر،غيمة ومطر،وردة،صحراء،جزيرة"}};
  private static final class Stroke {
    final int colour;
    final List<float[]> pts = new ArrayList<>();
    Stroke(int colour) { this.colour = colour; }
  }
  private final MainActivity ui;
  private final Games games;
  private List<String> ps;
  private final List<Stroke> strokes = new ArrayList<>();
  private Stroke pending;
  private String faker, word, category;
  private int step;
  private final Map<String, String> votes = new HashMap<>();

  Artist(MainActivity ui, Games games) { this.ui = ui; this.games = games; }

  void start(List<String> players) {
    ps = Logic.shuffled(players);
    strokes.clear(); votes.clear(); pending = null; step = 0;
    List<Store.Word> pool = new ArrayList<>();
    for (String[] c : WORDS) for (String w : c[1].split("،")) pool.add(new Store.Word("art", w, c[0]));
    Store.Word picked = ui.store.pick(pool, 1).get(0);
    word = picked.text; category = picked.tags;
    faker = Logic.any(ps);
    games.reveal(ps, 0, p -> {
      if (p.equals(faker)) ui.flipCard("🕶️", "إنت الرسام المزيف", "التصنيف: " + category + "\nقلّدهم ولا تنكشف", "#3d3a55");
      else ui.flipCard("🎨", word, "التصنيف: " + category, "#a8506b");
    }, this::turn);
  }
  private int colourOf(String player) { return Color.parseColor(Snake.COL[ps.indexOf(player) % Snake.COL.length]); }

  /* ---------- painting ---------- */
  private void turn() {
    if (step >= ps.size() * 2) { gallery(); return; }
    final String who = ps.get(step % ps.size());
    pending = null;
    ui.screen("🎨 الجولة " + (step / ps.size() + 1) + " من 2", games::quit);
    LinearLayout head = ui.row();
    head.addView(new Face(ui, ui.store.face(who)), new LinearLayout.LayoutParams(ui.dp(54), ui.dp(54)));
    head.addView(ui.label("  دور " + who + " · خط واحد", 19, colourOf(who)));
    ui.page.addView(head, new LinearLayout.LayoutParams(-1, -2));
    final Button[] buttons = new Button[2];
    View board = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      boolean drawing;
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) { paint(c, p, 0, 0, getWidth(), strokes, pending, Integer.MAX_VALUE); }
      @Override public boolean onTouchEvent(MotionEvent e) {
        float x = Math.max(.05f, Math.min(.95f, e.getX() / getWidth())), y = Math.max(.05f, Math.min(.95f, e.getY() / getHeight()));
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
          if (pending != null) return true;
          if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
          pending = new Stroke(colourOf(who));
          drawing = true;
        }
        if (drawing && pending != null) pending.pts.add(new float[]{x, y});
        if (drawing && (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL)) {
          drawing = false;
          ui.sound.tick();
          for (Button b : buttons) if (b != null) { b.setEnabled(true); b.setAlpha(1f); }
        }
        invalidate();
        return true;
      }
    };
    board.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(board, new LinearLayout.LayoutParams(-1, -2));
    buttons[0] = ui.wide("✅ ثبّت خطي", true, () -> {
      if (pending == null) return;
      strokes.add(pending);
      pending = null;
      step++;
      turn();
    });
    buttons[1] = ui.wide("↩️ أعيد الخط", false, () -> {
      pending = null;
      board.invalidate();
      for (Button b : buttons) { b.setEnabled(false); b.setAlpha(.4f); }
    });
    for (Button b : buttons) { b.setEnabled(false); b.setAlpha(.4f); }
  }
  /* wooden frame, paper and brush strokes; upTo limits the points shown for the replay */
  private static void paint(Canvas c, Paint p, float left, float top, float size, List<Stroke> done, Stroke now, int upTo) {
    float u = size / 100f;
    p.setStyle(Paint.Style.FILL);
    p.setColor(0xff6b4226);
    c.drawRoundRect(left, top, left + size, top + size, 3 * u, 3 * u, p);
    p.setColor(0xffd9a441);
    c.drawRect(left + 1.6f * u, top + 1.6f * u, left + size - 1.6f * u, top + size - 1.6f * u, p);
    p.setColor(0xfffffcf4);
    c.drawRect(left + 3 * u, top + 3 * u, left + size - 3 * u, top + size - 3 * u, p);
    int count = 0;
    List<Stroke> all = new ArrayList<>(done);
    if (now != null) all.add(now);
    p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeJoin(Paint.Join.ROUND);
    for (Stroke s : all) {
      if (s.pts.isEmpty() || count >= upTo) continue;
      int n = Math.min(s.pts.size(), upTo - count);
      count += s.pts.size();
      float x0 = left + s.pts.get(0)[0] * size, y0 = top + s.pts.get(0)[1] * size;
      Path path = new Path();
      path.moveTo(x0, y0);
      for (int i = 1; i < n; i++) {
        float ax = left + s.pts.get(i - 1)[0] * size, ay = top + s.pts.get(i - 1)[1] * size;
        float bx = left + s.pts.get(i)[0] * size, by = top + s.pts.get(i)[1] * size;
        path.quadTo(ax, ay, (ax + bx) / 2, (ay + by) / 2);
      }
      path.lineTo(left + s.pts.get(n - 1)[0] * size, top + s.pts.get(n - 1)[1] * size);
      p.setStyle(Paint.Style.STROKE);
      p.setColor((s.colour & 0x00ffffff) | 0x44000000);
      p.setStrokeWidth(2.8f * u);
      c.drawPath(path, p);
      p.setColor(s.colour);
      p.setStrokeWidth(1.6f * u);
      c.drawPath(path, p);
      p.setStyle(Paint.Style.FILL);
      c.drawCircle(x0, y0, 1.3f * u, p);
    }
  }
  private View picture(boolean replay) {
    return new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      long start = System.currentTimeMillis();
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) {
        int total = 0;
        for (Stroke s : strokes) total += s.pts.size();
        int shown = replay ? (int) ((System.currentTimeMillis() - start) * total / 5000) : total;
        paint(c, p, 0, 0, getWidth(), strokes, null, shown);
        if (replay && shown < total) postInvalidateDelayed(30);
      }
      @Override public boolean onTouchEvent(MotionEvent e) {
        if (replay && e.getAction() == MotionEvent.ACTION_DOWN) { start = System.currentTimeMillis(); invalidate(); }
        return replay;
      }
    };
  }
  private void show(boolean replay) {
    View v = picture(replay);
    v.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(v, new LinearLayout.LayoutParams(-1, -2));
    StringBuilder s = new StringBuilder();
    for (String p : ps) s.append(s.length() > 0 ? "   " : "").append("● ").append(p);
    ui.muted(s.toString());
  }

  /* ---------- judging ---------- */
  private void gallery() {
    ui.screen("🖼️ اللوحة خلصت", games::quit);
    show(false);
    ui.text("تباوعوا عليها زين... منو خطه مشكوك بيه؟");
    ui.wide("🗳️ التصويت بالسر", true, () -> vote(0));
  }
  private void vote(int i) {
    if (i >= ps.size()) { verdict(); return; }
    String me = ps.get(i);
    games.handoff(me, () -> {
      List<String> others = new ArrayList<>(ps);
      others.remove(me);
      ui.screen("منو الرسام المزيف؟", games::quit);
      show(false);
      ui.grid(others, 2, null, k -> { votes.put(me, others.get(k)); vote(i + 1); });
    });
  }
  private void verdict() {
    Map<String, Integer> tally = new HashMap<>();
    for (String v : votes.values()) tally.merge(v, 1, Integer::sum);
    int top = Collections.max(tally.values());
    boolean caught = tally.getOrDefault(faker, 0) == top && Collections.frequency(tally.values(), top) == 1;
    ui.screen("🔦 لحظة الحقيقة", games::quit);
    ui.text("الرسام المزيف هو...");
    ui.flipCard("🕶️", faker, caught ? "انكشف!" : "ما گدرتوا تكشفوه 😏", caught ? "#2f8a72" : "#8e2f3f");
    ui.wide("كمّلوا", true, () -> { if (caught) lastChance(); else end(true, "ما انكشف المزيف."); });
  }
  private void lastChance() {
    List<String> others = new ArrayList<>();
    for (String[] c : WORDS) if (c[0].equals(category)) for (String w : c[1].split("،")) if (!w.equals(word)) others.add(w);
    List<String> options = new ArrayList<>(Logic.shuffled(others).subList(0, 7));
    options.add(word);
    List<String> mixed = Logic.shuffled(options);
    ui.screen("🎯 فرصة المزيف الأخيرة", games::quit);
    ui.text(faker + "، شنو چانوا يرسمون؟");
    show(false);
    ui.grid(mixed, 2, null, k -> {
      boolean right = mixed.get(k).equals(word);
      end(right, right ? "انكشف، بس عرف الرسمة." : "انكشف وخمّن «" + mixed.get(k) + "» غلط.");
    });
  }
  private void end(boolean fakerWins, String why) {
    List<String> winners = new ArrayList<>(ps);
    if (fakerWins) { winners.clear(); winners.add(faker); ui.store.addStat("liar", winners); } else winners.remove(faker);
    final List<String> again = new ArrayList<>(ps);
    ui.finish(fakerWins ? "فاز المزيف 🕶️" : "فازوا الرسامين 🎨", why + "\nالرسمة: " + word + "\nالمزيف: " + faker, winners, () -> start(again));
    ui.text("🖼️ لوحتكم (اضغطها تنرسم من جديد)");
    show(true);
    ui.wide("📤 شارك اللوحة", false, () -> Share.painting(ui, word, (c, p) -> paint(c, p, 40, 190, 1000, strokes, null, Integer.MAX_VALUE)));
  }
}
