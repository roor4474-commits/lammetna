package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;

/* snakes and ladders: one living board, tokens hop square by square, climb ladders and slide down snakes */
final class Snake {
  static final String[] COL = {"#e5484d","#3b82f6","#22a559","#f2b705","#a855f7","#f97316","#14b8a6","#ec4899","#8b5e3c","#64748b","#84cc16","#1e3a8a"};
  private static final String[] SKIN = {"#35a866", "#e0603f", "#8b63d6", "#1f9fb5", "#d69a1e", "#d4477d"};
  private static final int HOP = 270, LADDER = 950, SLIDE = 1200;
  private final MainActivity ui;
  private List<String> ps;
  private int[] pos;
  private int turn, die;
  private boolean busy;
  private View board;
  private DieView dieView;
  private TextView who, info, list;
  private LinearLayout head;
  private android.widget.Button button;
  /* the token currently moving: kind 0 hop, 1 ladder, 2 snake */
  private int moving = -1, kind, from, to;
  private long moveStart;

  Snake(MainActivity ui) { this.ui = ui; }
  void start(List<String> players) {
    ps = players; pos = new int[players.size()]; turn = 0; die = 6; busy = false; moving = -1;
    build();
    say("ارمي الزار حتى تبدي.");
  }
  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }

  private void build() {
    ui.screen("🐍 السلم والحية", this::quit);
    head = ui.row();
    ui.page.addView(head, new LinearLayout.LayoutParams(-1, -2));
    info = ui.muted("");
    board = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      final Layer still = new Layer();
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) {
        float s = getWidth() / 10f;
        still.draw(c, getWidth(), layer -> paintBoard(layer, p, s));
        paintLive(c, p, s);
        if (moving >= 0) postInvalidateOnAnimation(); else postInvalidateDelayed(50);
      }
    };
    board.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(board, new LinearLayout.LayoutParams(-1, -2));
    dieView = new DieView(ui, die);
    dieView.onTap(this::human);
    ui.page.addView(dieView, new LinearLayout.LayoutParams(-1, ui.dp(92)));
    button = ui.wide("🎲 ارمي الزار", true, this::human);
    list = ui.muted("");
  }
  private void say(String msg) {
    info.setText(msg);
    head.removeAllViews();
    head.addView(new Face(ui, ui.faceOf(ps.get(turn))), new LinearLayout.LayoutParams(ui.dp(46), ui.dp(46)));
    who = ui.label("  دور " + ps.get(turn), 19, Color.parseColor(COL[turn]));
    head.addView(who);
    StringBuilder s = new StringBuilder();
    for (int i = 0; i < ps.size(); i++) s.append(s.length() > 0 ? "   " : "").append("● ").append(ps.get(i)).append(' ').append(pos[i] == 0 ? "برة" : String.valueOf(pos[i]));
    list.setText(s.toString());
    boolean computer = ps.get(turn).equals(Ui.BOT);
    button.setText(computer ? "🤖 الكمبيوتر يلعب..." : "🎲 ارمي الزار");
    if (computer) board.postDelayed(() -> { if (board.isAttachedToWindow()) roll(); }, 800);
  }
  private void human() { if (!ps.get(turn).equals(Ui.BOT)) roll(); }
  private void roll() {
    if (busy) return;
    busy = true;
    ui.buzz(30);
    dieView.roll(1 + Logic.R.nextInt(6), ui.sound, this::walk);
  }
  private void walk(int steps) {
    die = steps;
    final int me = turn;
    if (pos[me] + steps > 100) { finishTurn(ps.get(me) + " طلعله " + steps + " ويحتاج رقم أصغر.", steps); return; }
    final int[] left = {steps};
    info.setText(ps.get(me) + " طلعله " + steps);
    new Runnable() {
      @Override public void run() {
        if (!board.isAttachedToWindow()) return;
        if (left[0]-- > 0) { move(me, 0, pos[me], pos[me] + 1); ui.sound.step(steps - left[0]); board.postDelayed(this, HOP); return; }
        moving = -1;
        int end = Logic.jump(pos[me]);
        String m = ps.get(me) + " طلعله " + steps + ".";
        if (end == pos[me]) { finishTurn(m, steps); return; }
        boolean up = end > pos[me];
        final String msg = m + (up ? " صعد بالدرج 🪜" : " بلعته الحية 🐍");
        info.setText(msg);
        if (up) ui.sound.climb(); else ui.sound.slide();
        ui.buzz(150);
        move(me, up ? 1 : 2, pos[me], end);
        board.postDelayed(() -> {
          if (!board.isAttachedToWindow()) return;
          moving = -1;
          finishTurn(msg, steps);
        }, up ? LADDER : SLIDE);
      }
    }.run();
  }
  private void move(int player, int how, int a, int b) {
    moving = player; kind = how; from = a; to = b;
    pos[player] = b;
    moveStart = System.currentTimeMillis();
    board.invalidate();
  }
  private void finishTurn(String msg, int steps) {
    board.invalidate();
    if (pos[turn] == 100) {
      String name = ps.get(turn);
      ui.finish("فاز " + name + " 🏆", "وصل للمية أول واحد", Collections.singletonList(name), () -> start(ps));
      return;
    }
    if (steps != 6) turn = (turn + 1) % ps.size(); else msg += " وعنده رمية ثانية.";
    busy = false;
    say(msg);
  }

  /* ---------- drawing ---------- */
  static float[] cell(int n, float s) {
    if (n <= 0) return new float[]{.35f * s, 9.62f * s};
    int k = n - 1, r = k / 10, c = r % 2 == 1 ? 9 - k % 10 : k % 10;
    return new float[]{(c + .5f) * s, (9 - r + .5f) * s};
  }
  private static int snakeIndex(int head) {
    int n = 0;
    for (int[] j : Logic.JUMPS) if (j[1] < j[0]) { if (j[0] == head) return n; n++; }
    return 0;
  }
  /* a point t of the way from the head to the tail of the snake that starts at this square */
  private static float[] body(int head, int tail, float t, float s) {
    float[] a = cell(head, s), b = cell(tail, s);
    float dx = b[0] - a[0], dy = b[1] - a[1], len = (float) Math.hypot(dx, dy);
    float wave = (float) Math.sin(t * Math.PI * 3) * s * .34f * (snakeIndex(head) % 2 == 0 ? 1 : -1);
    return new float[]{a[0] + dx * t - dy / len * wave, a[1] + dy * t + dx / len * wave};
  }
  private void paintBoard(Canvas c, Paint p, float s) {
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    p.setColor(0xff2f2a4a);
    c.drawRoundRect(0, 0, 10 * s, 10 * s, s * .35f, s * .35f, p);
    int[] tint = {0xfffff3e0, 0xffe3f4ee, 0xfffdeaea, 0xffeee8fb};
    for (int n = 1; n <= 100; n++) {
      float[] q = cell(n, s);
      p.setColor(n == 100 ? 0xffffd54f : tint[(n + (n - 1) / 10) % 4]);
      c.drawRoundRect(q[0] - s * .47f, q[1] - s * .47f, q[0] + s * .47f, q[1] + s * .47f, s * .16f, s * .16f, p);
      p.setColor(0xaa4a3b63);
      p.setTextSize(s * .25f);
      c.drawText(String.valueOf(n), q[0] - s * .38f, q[1] - s * .18f, p);
    }
    p.setColor(0xff4a3b63);
    p.setTextSize(s * .42f);
    c.drawText("🏆", cell(100, s)[0] - s * .2f, cell(100, s)[1] + s * .3f, p);
    for (int[] j : Logic.JUMPS) if (j[1] > j[0]) ladder(c, p, cell(j[0], s), cell(j[1], s), s);
    for (int[] j : Logic.JUMPS) if (j[1] < j[0]) snake(c, p, j[0], j[1], s);
  }
  private void paintLive(Canvas c, Paint p, float s) {
    for (int[] j : Logic.JUMPS) if (j[1] < j[0]) snakeHead(c, p, j[0], s);
    for (int i = 0; i < pos.length; i++) if (i != turn && i != moving) token(c, p, i, s);
    if (moving != turn) token(c, p, turn, s);
    if (moving >= 0) travelling(c, p, s);
  }
  private float[] spot(int player, int n, float s) {
    float[] q = cell(n, s);
    int sharing = 0, mine = 0;
    for (int i = 0; i < pos.length; i++) if (pos[i] == n) { if (i == player) mine = sharing; sharing++; }
    if (sharing > 1) q = new float[]{q[0] + (mine % 3 - 1) * s * .22f, q[1] + (mine / 3) * s * .14f - s * .04f};
    return q;
  }
  private void token(Canvas c, Paint p, int i, float s) {
    float[] q = spot(i, pos[i], s);
    boolean active = i == turn && !busy;
    float lift = active ? Math.abs((float) Math.sin(System.currentTimeMillis() / 230.0)) * s * .12f : 0;
    if (active) {
      p.setColor((Color.parseColor(COL[i]) & 0x00ffffff) | 0x55000000);
      c.drawCircle(q[0], q[1] + s * .2f, s * .4f, p);
    }
    Draw.pawn(c, p, q[0], q[1], s * (pos.length > 6 ? .85f : 1), Color.parseColor(COL[i]), lift, 0);
  }
  private void travelling(Canvas c, Paint p, float s) {
    int duration = kind == 0 ? HOP : kind == 1 ? LADDER : SLIDE;
    float t = Draw.clamp((System.currentTimeMillis() - moveStart) / (float) duration);
    float x, y, lift = 0, squash = 0;
    if (kind == 2) {
      float[] q = body(from, to, Draw.ease(t), s);
      x = q[0]; y = q[1];
    } else {
      float[] a = cell(from, s), b = cell(to, s);
      float e = Draw.ease(kind == 0 ? Draw.clamp(t / .85f) : t);
      x = a[0] + (b[0] - a[0]) * e; y = a[1] + (b[1] - a[1]) * e;
      if (kind == 0) { lift = (float) Math.sin(Math.PI * Draw.clamp(t / .85f)) * s * .55f; if (t > .85f) squash = (1 - t) * 1.4f; }
      else lift = Math.abs((float) Math.sin(t * Math.PI * 6)) * s * .14f;
    }
    Draw.pawn(c, p, x, y, s * 1.15f, Color.parseColor(COL[moving]), lift, squash);
  }
  private void ladder(Canvas c, Paint p, float[] a, float[] b, float s) {
    float dx = b[0] - a[0], dy = b[1] - a[1], len = (float) Math.hypot(dx, dy);
    float nx = -dy / len * s * .24f, ny = dx / len * s * .24f;
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeCap(Paint.Cap.ROUND);
    for (int pass = 0; pass < 2; pass++) {
      float o = pass == 0 ? s * .07f : 0;
      p.setStrokeWidth(s * .11f);
      p.setColor(pass == 0 ? 0x33000000 : 0xffb9762b);
      c.drawLine(a[0] + nx + o, a[1] + ny + o, b[0] + nx + o, b[1] + ny + o, p);
      c.drawLine(a[0] - nx + o, a[1] - ny + o, b[0] - nx + o, b[1] - ny + o, p);
      p.setStrokeWidth(s * .08f);
      p.setColor(pass == 0 ? 0x33000000 : 0xfff2b84b);
      for (float d = s * .25f; d < len - s * .1f; d += s * .34f) {
        float x = a[0] + dx * d / len + o, y = a[1] + dy * d / len + o;
        c.drawLine(x + nx, y + ny, x - nx, y - ny, p);
      }
    }
    p.setStrokeWidth(s * .035f);
    p.setColor(0x99fff2c9);
    c.drawLine(a[0] + nx, a[1] + ny, b[0] + nx, b[1] + ny, p);
    c.drawLine(a[0] - nx, a[1] - ny, b[0] - nx, b[1] - ny, p);
    p.setStyle(Paint.Style.FILL);
  }
  private void snake(Canvas c, Paint p, int head, int tail, float s) {
    int skin = Color.parseColor(SKIN[snakeIndex(head) % SKIN.length]), parts = 70;
    p.setStyle(Paint.Style.FILL);
    p.setColor(0x26000000);
    for (int i = 0; i <= parts; i += 2) {
      float t = i / (float) parts;
      float[] q = body(head, tail, t, s);
      c.drawCircle(q[0] + s * .08f, q[1] + s * .1f, s * (.2f - .15f * t), p);
    }
    int[] shades = {Draw.mix(skin, 0, .25f), skin, Draw.mix(skin, 0xffffff, .35f)};
    for (int layer = 0; layer < 3; layer++)
      for (int i = parts; i >= 0; i--) {
        float t = i / (float) parts, r = s * (.2f - .15f * t);
        float[] q = body(head, tail, t, s);
        p.setColor(shades[layer]);
        c.drawCircle(q[0] - layer * r * .12f, q[1] - layer * r * .18f, r * (1 - layer * .3f), p);
      }
    p.setColor(0xaaffe680);
    for (int i = 8; i < parts - 6; i += 7) {
      float t = i / (float) parts;
      float[] q = body(head, tail, t, s);
      c.drawCircle(q[0], q[1], s * (.07f - .05f * t), p);
    }
  }
  private void snakeHead(Canvas c, Paint p, int head, float s) {
    int skin = Color.parseColor(SKIN[snakeIndex(head) % SKIN.length]);
    p.setStyle(Paint.Style.FILL);
    float[] a = cell(head, s);
    float x = a[0], y = a[1];
    long now = System.currentTimeMillis() + head * 137L;
    if (now % 2600 < 420) {
      p.setColor(0xffe5484d);
      p.setStrokeWidth(s * .045f);
      c.drawLine(x, y + s * .2f, x, y + s * .42f, p);
      c.drawLine(x, y + s * .42f, x - s * .08f, y + s * .5f, p);
      c.drawLine(x, y + s * .42f, x + s * .08f, y + s * .5f, p);
    }
    p.setShader(new LinearGradient(x, y - s * .3f, x, y + s * .3f, Draw.mix(skin, 0xffffff, .35f), Draw.mix(skin, 0, .2f), Shader.TileMode.CLAMP));
    c.drawRoundRect(x - s * .27f, y - s * .25f, x + s * .27f, y + s * .27f, s * .24f, s * .24f, p);
    p.setShader(null);
    boolean blink = now % 3100 < 130;
    for (int k = -1; k <= 1; k += 2) {
      p.setColor(0xffffffff);
      c.drawCircle(x + k * s * .12f, y - s * .08f, s * .095f, p);
      p.setColor(0xff22182a);
      if (blink) c.drawRect(x + k * s * .12f - s * .08f, y - s * .09f, x + k * s * .12f + s * .08f, y - s * .06f, p);
      else c.drawCircle(x + k * s * .12f, y - s * .06f, s * .05f, p);
    }
  }
}
