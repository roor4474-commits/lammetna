package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import java.util.*;

/* board games drawn on a native Canvas */
final class Boards {
  private static final String[] COLORS = {"#e5484d","#3b82f6","#22a559","#f2b705","#a855f7","#f97316","#14b8a6","#ec4899","#8b5e3c","#64748b","#84cc16","#1e3a8a"};
  private static final String[] DOT = {"🔴","🔵","🟢","🟡","🟣","🟠"};
  private final MainActivity ui;
  Boards(MainActivity ui) { this.ui = ui; }

  private static int col(int i) { return Color.parseColor(COLORS[i]); }
  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }
  private void end(String title, String body, Runnable again) {
    ui.screen("النتيجة", ui::home);
    ui.big(title);
    if (!body.isEmpty()) ui.card(body);
    ui.wide("جولة ثانية", true, again);
    ui.wide("الرئيسية", false, ui::home);
  }
  private interface Painter { void paint(Canvas c, Paint p, float w, float h); }
  private interface Tap { void at(float x, float y); }
  /* square-ish canvas; x and y of a tap are given as fractions of its size */
  private View canvas(float ratio, Painter painter, Tap tap) {
    View v = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int width = MeasureSpec.getSize(w); setMeasuredDimension(width, Math.round(width * ratio)); }
      @Override protected void onDraw(Canvas c) { painter.paint(c, p, getWidth(), getHeight()); }
      @Override public boolean onTouchEvent(MotionEvent e) {
        if (tap != null && e.getAction() == MotionEvent.ACTION_UP) tap.at(e.getX() / getWidth(), e.getY() / getHeight());
        return true;
      }
    };
    v.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(v, new LinearLayout.LayoutParams(-1, -2));
    return v;
  }

  /* ---------- snakes and ladders ---------- */
  void snake(List<String> ps) { snakeDraw(ps, new int[ps.size()], 0, ""); }
  private static float[] cell(int n, float s) {
    int k = n - 1, r = k / 10, c = r % 2 == 1 ? 9 - k % 10 : k % 10;
    return new float[]{(c + .5f) * s, (9 - r + .5f) * s};
  }
  private void snakeDraw(List<String> ps, int[] pos, int turn, String msg) {
    ui.screen("🐍 السلم والحية", this::quit);
    ui.text("الدور: " + ps.get(turn));
    ui.muted(msg);
    canvas(1f, (c, p, w, h) -> {
      float s = w / 10;
      for (int n = 1; n <= 100; n++) {
        float[] q = cell(n, s);
        p.setStyle(Paint.Style.FILL);
        p.setColor(n % 2 == 1 ? ui.color(Ui.CARD) : ui.color(Ui.BG));
        c.drawRect(q[0] - s / 2, q[1] - s / 2, q[0] + s / 2, q[1] + s / 2, p);
        p.setColor(ui.color(Ui.MUTED));
        p.setTextSize(s * .26f);
        c.drawText(String.valueOf(n), q[0] - s * .42f, q[1] - s * .18f, p);
      }
      for (int[] j : Logic.JUMPS) {
        float[] a = cell(j[0], s), b = cell(j[1], s);
        p.setColor(Color.parseColor(j[1] > j[0] ? "#b7791f" : "#2f9e62"));
        p.setAlpha(170);
        p.setStrokeWidth(s * (j[1] > j[0] ? .22f : .18f));
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(a[0], a[1], b[0], b[1], p);
        if (j[1] < j[0]) c.drawCircle(a[0], a[1], s * .2f, p);
        p.setAlpha(255);
      }
      for (int i = 0; i < pos.length; i++) {
        if (pos[i] == 0) continue;
        float[] q = cell(pos[i], s);
        p.setColor(col(i));
        c.drawCircle(q[0] - s * .3f + (i % 4) * s * .2f, q[1] - s * .1f + (i / 4) * s * .22f, s * .17f, p);
      }
    }, null);
    ui.wide("🎲 ارمي الزار", true, () -> {
      int die = 1 + Logic.R.nextInt(6), next = turn, to = pos[turn] + die;
      String name = ps.get(turn), m;
      if (to > 100) { m = name + " طلعله " + die + " ويحتاج رقم أصغر."; to = pos[turn]; }
      else {
        m = name + " طلعله " + die + ".";
        int j = Logic.jump(to);
        if (j != to) { m += j > to ? " صعد بالسلّم 🪜" : " لدغته الحية 🐍"; if (j > to) ui.sound.win(); else ui.sound.bad(); to = j; }
      }
      pos[turn] = to;
      if (to == 100) { ui.sound.win(); ui.finish("فاز " + name + " 🏆", "", Collections.singletonList(name), () -> snake(ps)); return; }
      if (die != 6) next = (turn + 1) % ps.size(); else m += " وعنده رمية ثانية.";
      snakeDraw(ps, pos, next, m);
    });
    for (int i = 0; i < ps.size(); i++) ui.muted("● " + ps.get(i) + ": " + (pos[i] == 0 ? "برة" : String.valueOf(pos[i]))).setTextColor(col(i));
  }

  /* ---------- dots and boxes ---------- */
  void dots(List<String> ps) {
    int n = ps.size() == 2 ? 4 : ps.size() <= 4 ? 5 : 6;
    int[][] box = new int[n][n];
    for (int[] r : box) Arrays.fill(r, -1);
    dotsDraw(ps, new boolean[n + 1][n], new boolean[n][n + 1], box, new int[ps.size()], 0);
  }
  private String score(List<String> ps, int[] sc) {
    StringBuilder s = new StringBuilder();
    for (int i = 0; i < ps.size(); i++) s.append(DOT[i]).append(' ').append(ps.get(i)).append(": ").append(sc[i]).append('\n');
    return s.toString().trim();
  }
  private void dotsDraw(List<String> ps, boolean[][] hl, boolean[][] vl, int[][] box, int[] sc, int turn) {
    int n = box.length;
    ui.screen("🔳 المربعات والنقاط", this::quit);
    ui.text(DOT[turn] + " دور " + ps.get(turn));
    canvas(1f, (c, p, w, h) -> {
      float m = w * .05f, g = (w - 2 * m) / n;
      p.setStyle(Paint.Style.FILL);
      for (int r = 0; r < n; r++) for (int k = 0; k < n; k++) if (box[r][k] >= 0) {
        p.setColor(col(box[r][k]));
        p.setAlpha(140);
        c.drawRect(m + k * g, m + r * g, m + (k + 1) * g, m + (r + 1) * g, p);
        p.setAlpha(255);
      }
      for (int r = 0; r <= n; r++) for (int k = 0; k <= n; k++) {
        if (k < n) line(c, p, hl[r][k], m + k * g, m + r * g, m + (k + 1) * g, m + r * g, w);
        if (r < n) line(c, p, vl[r][k], m + k * g, m + r * g, m + k * g, m + (r + 1) * g, w);
      }
      p.setColor(ui.color(Ui.TEXT));
      for (int r = 0; r <= n; r++) for (int k = 0; k <= n; k++) c.drawCircle(m + k * g, m + r * g, w * .015f, p);
    }, (fx, fy) -> {
      float gx = (fx - .05f) / .9f * n, gy = (fy - .05f) / .9f * n;
      /* nearest line: horizontal if the tap is closer to a row than to a column */
      boolean horizontal = Math.abs(gy - Math.round(gy)) < Math.abs(gx - Math.round(gx));
      int r = horizontal ? Math.round(gy) : (int) Math.floor(gy), k = horizontal ? (int) Math.floor(gx) : Math.round(gx);
      boolean[][] set = horizontal ? hl : vl;
      if (r < 0 || k < 0 || r >= set.length || k >= set[0].length || set[r][k]) return;
      set[r][k] = true;
      int made = Logic.claim(hl, vl, box, turn), next = turn;
      sc[turn] += made;
      if (made > 0) ui.sound.tick(); else { next = (turn + 1) % ps.size(); ui.sound.click(); }
      int total = 0, top = 0;
      for (int x : sc) { total += x; top = Math.max(top, x); }
      if (total == n * n) {
        List<String> win = new ArrayList<>();
        for (int i = 0; i < sc.length; i++) if (sc[i] == top) win.add(ps.get(i));
        ui.sound.win();
        ui.finish(win.size() > 1 ? "تعادل 🤝" : "فاز " + win.get(0) + " 🏆", score(ps, sc), win, () -> dots(ps));
        return;
      }
      dotsDraw(ps, hl, vl, box, sc, next);
    });
    ui.card(score(ps, sc));
  }
  private void line(Canvas c, Paint p, boolean on, float x1, float y1, float x2, float y2, float w) {
    p.setColor(on ? ui.color(Ui.ACCENT) : ui.color(Ui.MUTED));
    p.setAlpha(on ? 255 : 60);
    p.setStrokeWidth(w * (on ? .018f : .008f));
    c.drawLine(x1, y1, x2, y2, p);
    p.setAlpha(255);
  }

  /* ---------- four in a row ---------- */
  void four(List<String> ps) {
    int w = ps.size() == 2 ? 7 : 9, h = ps.size() == 2 ? 6 : 7;
    int[][] g = new int[h][w];
    for (int[] r : g) Arrays.fill(r, -1);
    fourDraw(ps, g, 0);
  }
  private void fourDraw(List<String> ps, int[][] g, int turn) {
    int rows = g.length, cols = g[0].length;
    ui.screen("🔴 أربعة على خط", this::quit);
    ui.text(DOT[turn] + " دور " + ps.get(turn));
    canvas((float) rows / cols, (c, p, w, h) -> {
      float s = w / cols;
      p.setStyle(Paint.Style.FILL);
      for (int r = 0; r < rows; r++) for (int k = 0; k < cols; k++) {
        p.setColor(g[r][k] < 0 ? ui.color(Ui.CARD) : col(g[r][k]));
        c.drawCircle((k + .5f) * s, (r + .5f) * s, s * .43f, p);
      }
    }, (fx, fy) -> {
      int k = Math.min(cols - 1, Math.max(0, (int) (fx * cols))), r = rows - 1;
      while (r >= 0 && g[r][k] >= 0) r--;
      if (r < 0) return;
      g[r][k] = turn;
      ui.sound.click();
      if (Logic.four(g, r, k)) { ui.sound.win(); ui.finish("فاز " + ps.get(turn) + " 🏆", "", Collections.singletonList(ps.get(turn)), () -> four(ps)); return; }
      for (int x = 0; x < cols; x++) if (g[0][x] < 0) { fourDraw(ps, g, (turn + 1) % ps.size()); return; }
      end("تعادل 🤝", "", () -> four(ps));
    });
    ui.muted("اضغط على العمود");
  }
}
