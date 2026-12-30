package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;

/* snakes and ladders with drawn ladders, wavy snakes, a rolling die and hopping tokens */
final class Snake {
  static final String[] COL = {"#e5484d","#3b82f6","#22a559","#f2b705","#a855f7","#f97316","#14b8a6","#ec4899","#8b5e3c","#64748b","#84cc16","#1e3a8a"};
  private static final String[] TILE = {"#fde8c4", "#d3ece2", "#fbdcd5", "#e4ddf3"};
  private static final String[] SKIN = {"#3f9e5a", "#c8553d", "#7a5bb5", "#2f8f9d", "#b5872b", "#4d7c3a"};
  private final MainActivity ui;
  private List<String> ps;
  private int[] pos;
  private int turn, die = 1;
  private boolean busy;

  Snake(MainActivity ui) { this.ui = ui; }
  void start(List<String> players) { ps = players; pos = new int[players.size()]; turn = 0; busy = false; draw("ارمي الزار حتى تبدي."); }
  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }

  static float[] cell(int n, float s) {
    int k = n - 1, r = k / 10, c = r % 2 == 1 ? 9 - k % 10 : k % 10;
    return new float[]{(c + .5f) * s, (9 - r + .5f) * s};
  }
  private void draw(String msg) {
    ui.screen("🐍 السلم والحية", this::quit);
    LinearLayout who = ui.row();
    who.addView(new Face(ui, ui.store.face(ps.get(turn))), new LinearLayout.LayoutParams(ui.dp(46), ui.dp(46)));
    TextView name = ui.label("  دور " + ps.get(turn), 19, Color.parseColor(COL[turn]));
    who.addView(name);
    ui.page.addView(who, new LinearLayout.LayoutParams(-1, -2));
    TextView info = ui.muted(msg);
    View board = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) { paint(c, p, getWidth() / 10f); }
    };
    board.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(board, new LinearLayout.LayoutParams(-1, -2));
    DieView dv = new DieView(ui, die);
    ui.page.addView(dv, new LinearLayout.LayoutParams(-1, ui.dp(70)));
    Button[] roll = new Button[1];
    roll[0] = ui.wide("🎲 ارمي الزار", true, () -> {
      if (busy) return;
      busy = true;
      roll(board, dv, info);
    });
    for (int i = 0; i < ps.size(); i++) ui.muted("● " + ps.get(i) + ": " + (pos[i] == 0 ? "برة" : String.valueOf(pos[i]))).setTextColor(Color.parseColor(COL[i]));
  }
  private void roll(View board, DieView dv, TextView info) {
    final int result = 1 + Logic.R.nextInt(6);
    final int[] frame = {0};
    ui.buzz(30);
    new Runnable() {
      @Override public void run() {
        if (!board.isAttachedToWindow()) return;
        if (++frame[0] < 9) { dv.value = 1 + Logic.R.nextInt(6); dv.invalidate(); ui.sound.click(); board.postDelayed(this, 70); return; }
        die = dv.value = result;
        dv.invalidate();
        walk(board, info, result);
      }
    }.run();
  }
  private void walk(View board, TextView info, int steps) {
    final int me = turn;
    if (pos[me] + steps > 100) { finishTurn(ps.get(me) + " طلعله " + steps + " ويحتاج رقم أصغر.", steps); return; }
    final int[] left = {steps};
    info.setText(ps.get(me) + " طلعله " + steps);
    new Runnable() {
      @Override public void run() {
        if (!board.isAttachedToWindow()) return;
        if (left[0]-- > 0) { pos[me]++; ui.sound.tick(); board.invalidate(); board.postDelayed(this, 190); return; }
        int to = Logic.jump(pos[me]);
        String m = ps.get(me) + " طلعله " + steps + ".";
        if (to != pos[me]) {
          boolean up = to > pos[me];
          m += up ? " صعد بالدرج 🪜" : " بلعته الحية 🐍";
          if (up) ui.sound.win(); else ui.sound.bad();
          ui.buzz(200);
          pos[me] = to;
        }
        finishTurn(m, steps);
      }
    }.run();
  }
  private void finishTurn(String msg, int steps) {
    if (pos[turn] == 100) {
      String name = ps.get(turn);
      ui.finish("فاز " + name + " 🏆", "وصل للمية أول واحد", Collections.singletonList(name), () -> start(ps));
      return;
    }
    if (steps != 6) turn = (turn + 1) % ps.size(); else msg += " وعنده رمية ثانية.";
    busy = false;
    draw(msg);
  }

  private void paint(Canvas c, Paint p, float s) {
    p.setStyle(Paint.Style.FILL);
    for (int n = 1; n <= 100; n++) {
      float[] q = cell(n, s);
      p.setColor(Color.parseColor(n == 100 ? "#f2c94c" : TILE[(n + (n - 1) / 10) % 4]));
      c.drawRect(q[0] - s / 2 + 1, q[1] - s / 2 + 1, q[0] + s / 2 - 1, q[1] + s / 2 - 1, p);
      p.setColor(Color.parseColor("#6b5560"));
      p.setTextSize(s * .28f);
      c.drawText(n == 100 ? "🏁100" : String.valueOf(n), q[0] - s * .43f, q[1] - s * .2f, p);
    }
    int snake = 0;
    for (int[] j : Logic.JUMPS) {
      float[] a = cell(j[0], s), b = cell(j[1], s);
      if (j[1] > j[0]) ladder(c, p, a, b, s); else snake(c, p, a, b, s, snake++);
    }
    for (int i = 0; i < pos.length; i++) {
      float[] q = pos[i] == 0 ? new float[]{s * .4f, s * 9.5f} : cell(pos[i], s);
      float x = q[0] - s * .24f + (i % 4) * s * .16f, y = q[1] + s * .12f + (i / 4) * s * .12f - (i == turn ? s * .06f : 0);
      if (pos[i] == 0) continue;
      p.setStyle(Paint.Style.FILL);
      p.setColor(Color.WHITE);
      c.drawCircle(x, y, s * (i == turn ? .25f : .2f), p);
      p.setColor(Color.parseColor(COL[i]));
      c.drawCircle(x, y, s * (i == turn ? .2f : .16f), p);
    }
  }
  private void ladder(Canvas c, Paint p, float[] a, float[] b, float s) {
    float dx = b[0] - a[0], dy = b[1] - a[1], len = (float) Math.hypot(dx, dy);
    float nx = -dy / len * s * .22f, ny = dx / len * s * .22f;
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(s * .09f);
    p.setColor(Color.parseColor("#8b5a2b"));
    c.drawLine(a[0] + nx, a[1] + ny, b[0] + nx, b[1] + ny, p);
    c.drawLine(a[0] - nx, a[1] - ny, b[0] - nx, b[1] - ny, p);
    p.setStrokeWidth(s * .07f);
    p.setColor(Color.parseColor("#c08a4a"));
    for (float d = s * .25f; d < len; d += s * .36f) {
      float x = a[0] + dx * d / len, y = a[1] + dy * d / len;
      c.drawLine(x + nx, y + ny, x - nx, y - ny, p);
    }
    p.setStyle(Paint.Style.FILL);
  }
  /* head at a (the higher square), tail at b */
  private void snake(Canvas c, Paint p, float[] a, float[] b, float s, int which) {
    float dx = b[0] - a[0], dy = b[1] - a[1], len = (float) Math.hypot(dx, dy);
    float nx = -dy / len, ny = dx / len;
    int body = Color.parseColor(SKIN[which % SKIN.length]);
    p.setStyle(Paint.Style.FILL);
    int parts = 60;
    for (int i = parts; i >= 0; i--) {
      float t = i / (float) parts, wave = (float) Math.sin(t * Math.PI * 3) * s * .32f * (which % 2 == 0 ? 1 : -1);
      float x = a[0] + dx * t + nx * wave, y = a[1] + dy * t + ny * wave;
      p.setColor(i % 6 < 2 ? Color.parseColor("#f6e27a") : body);
      c.drawCircle(x, y, s * (.19f - .14f * t), p);
    }
    p.setColor(body);
    c.drawCircle(a[0], a[1], s * .27f, p);
    p.setColor(Color.WHITE);
    c.drawCircle(a[0] - s * .1f, a[1] - s * .07f, s * .08f, p);
    c.drawCircle(a[0] + s * .1f, a[1] - s * .07f, s * .08f, p);
    p.setColor(Color.BLACK);
    c.drawCircle(a[0] - s * .1f, a[1] - s * .06f, s * .04f, p);
    c.drawCircle(a[0] + s * .1f, a[1] - s * .06f, s * .04f, p);
    p.setColor(Color.parseColor("#e5484d"));
    p.setStrokeWidth(s * .05f);
    c.drawLine(a[0], a[1] + s * .2f, a[0], a[1] + s * .38f, p);
    c.drawLine(a[0], a[1] + s * .38f, a[0] - s * .09f, a[1] + s * .46f, p);
    c.drawLine(a[0], a[1] + s * .38f, a[0] + s * .09f, a[1] + s * .46f, p);
  }
}
