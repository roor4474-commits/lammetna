package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;

/* ludo on one living board: tokens hop square by square, captured ones fly home */
final class Ludo {
  private static final String[] COL = {"#f0565b", "#1fb58f", "#f5a524", "#7c6cf0"};
  private static final String[] DOT = {"🔴", "🟢", "🟡", "🟣"};
  private static final int HOP = 250, FLIGHT = 700;
  /* 52 shared cells as {column,row} on a 15x15 board, clockwise from the first start */
  static final int[][] TRACK = {
    {1,6},{2,6},{3,6},{4,6},{5,6},{6,5},{6,4},{6,3},{6,2},{6,1},{6,0},{7,0},{8,0},
    {8,1},{8,2},{8,3},{8,4},{8,5},{9,6},{10,6},{11,6},{12,6},{13,6},{14,6},{14,7},{14,8},
    {13,8},{12,8},{11,8},{10,8},{9,8},{8,9},{8,10},{8,11},{8,12},{8,13},{8,14},{7,14},{6,14},
    {6,13},{6,12},{6,11},{6,10},{6,9},{5,8},{4,8},{3,8},{2,8},{1,8},{0,8},{0,7},{0,6}};
  private static final int[][] YARD = {{0,0},{9,0},{9,9},{0,9}};
  private static final int[][] LANE_START = {{1,7},{7,1},{13,7},{7,13}};
  private static final int[][] LANE_STEP = {{1,0},{0,1},{-1,0},{0,-1}};

  /* a token travelling between two board points */
  private static final class Flight {
    final int player, token; final float[] a, b; final long start = System.currentTimeMillis(); final int ms; final float height;
    Flight(int player, int token, float[] a, float[] b, int ms, float height) { this.player = player; this.token = token; this.a = a; this.b = b; this.ms = ms; this.height = height; }
  }
  private final MainActivity ui;
  private List<String> ps;
  private int[] colors;
  private int[][] pos;
  private int turn, die, sixes;
  private boolean busy;
  private final List<Flight> flights = new ArrayList<>();
  private View board;
  private DieView dieView;
  private LinearLayout head;
  private TextView info, score;
  private Button button;

  Ludo(MainActivity ui) { this.ui = ui; }

  void start(List<String> players) {
    ps = players;
    colors = players.size() == 2 ? new int[]{0, 2} : players.size() == 3 ? new int[]{0, 1, 2} : new int[]{0, 1, 2, 3};
    pos = new int[players.size()][4];
    for (int[] p : pos) Arrays.fill(p, -1);
    turn = 0; die = 0; sixes = 0; busy = false; flights.clear();
    build();
    say("تحتاج 6 حتى تطلع حجرة.");
  }
  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }
  private boolean computer() { return ps.get(turn).equals(Ui.BOT); }

  private void build() {
    ui.screen("🎲 لودو", this::quit);
    head = ui.row();
    ui.page.addView(head, new LinearLayout.LayoutParams(-1, -2));
    info = ui.muted("");
    board = new View(ui) {
      final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
      final Layer still = new Layer();
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) {
        float s = getWidth() / 15f;
        still.draw(c, getWidth(), layer -> paintBoard(layer, paint, s));
        paintLive(c, paint, s);
        if (flights.isEmpty()) postInvalidateDelayed(50); else postInvalidateOnAnimation();
      }
      @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP && !computer()) tap(e.getX() / getWidth() * 15, e.getY() / getHeight() * 15);
        return true;
      }
    };
    board.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(board, new LinearLayout.LayoutParams(-1, -2));
    dieView = new DieView(ui, 6);
    dieView.onTap(this::human);
    ui.page.addView(dieView, new LinearLayout.LayoutParams(-1, ui.dp(92)));
    button = ui.wide("🎲 ارمي الزار", true, this::human);
    score = ui.muted("");
  }
  private void say(String msg) {
    info.setText(msg);
    head.removeAllViews();
    head.addView(new Face(ui, ui.faceOf(ps.get(turn))), new LinearLayout.LayoutParams(ui.dp(46), ui.dp(46)));
    head.addView(ui.label("  " + DOT[colors[turn]] + " دور " + ps.get(turn), 19, Color.parseColor(COL[colors[turn]])));
    StringBuilder s = new StringBuilder();
    for (int i = 0; i < ps.size(); i++) {
      int done = 0;
      for (int t : pos[i]) if (t == Logic.LUDO_HOME) done++;
      s.append(s.length() > 0 ? "   " : "").append(DOT[colors[i]]).append(' ').append(ps.get(i)).append(' ').append(done).append("/4");
    }
    score.setText(s.toString());
    button.setText(computer() ? "🤖 الكمبيوتر يلعب..." : die > 0 ? "اضغط الحجرة اللي تريد تحركها 👆" : "🎲 ارمي الزار");
    if (computer() && die == 0 && !busy) delay(800, this::roll);
  }
  private void delay(int ms, Runnable r) { final View here = board; here.postDelayed(() -> { if (here.isAttachedToWindow() && here == board) r.run(); }, ms); }
  private void human() { if (!computer()) roll(); }
  private void roll() {
    if (busy || die > 0) return;
    busy = true;
    ui.buzz(30);
    dieView.roll(1 + Logic.R.nextInt(6), ui.sound, this::rolled);
  }
  private List<Integer> movable() {
    List<Integer> l = new ArrayList<>();
    if (die > 0) for (int t = 0; t < 4; t++) if (Logic.canMove(pos[turn][t], die)) l.add(t);
    return l;
  }
  private void rolled(int result) {
    busy = false;
    die = result;
    sixes = die == 6 ? sixes + 1 : 0;
    String name = ps.get(turn);
    if (sixes == 3) { skip(name + " طلعله 6 ثلاث مرات ورا بعض، راح دوره."); return; }
    List<Integer> m = movable();
    if (m.isEmpty()) { skip(name + " طلعله " + die + " وما عنده حركة."); return; }
    boolean same = true;
    for (int t : m) if (pos[turn][t] != pos[turn][m.get(0)]) same = false;
    say(name + " طلعله " + die);
    if (computer()) { int pick = AI.ludo(pos, colors, turn, die, ui.level); delay(550, () -> move(pick)); }
    else if (same) delay(250, () -> move(m.get(0)));
  }
  /* leave the number on screen for a moment before passing the die */
  private void skip(String msg) {
    busy = true;
    info.setText(msg);
    delay(900, () -> { busy = false; next(msg); });
  }
  private void next(String msg) { turn = (turn + 1) % ps.size(); die = 0; sixes = 0; say(msg); }
  private void tap(float x, float y) {
    int best = -1;
    float dist = 1.7f;
    for (int t : movable()) {
      float[] q = at(turn, t, pos[turn][t]);
      float d = Math.abs(q[0] - x) + Math.abs(q[1] - y);
      if (d < dist) { dist = d; best = t; }
    }
    if (best >= 0) move(best);
  }
  private void move(int token) {
    if (busy || die == 0 || !Logic.canMove(pos[turn][token], die)) return;
    busy = true;
    final int me = turn, origin = pos[me][token], target = origin < 0 ? 0 : origin + die, steps = origin < 0 ? 1 : die;
    final int[] done = {0};
    new Runnable() {
      @Override public void run() {
        flights.clear();
        if (done[0] < steps) {
          int a = pos[me][token], b = origin < 0 ? 0 : a + 1;
          flights.add(new Flight(me, token, at(me, token, a), at(me, token, b), HOP, origin < 0 ? 1.6f : .7f));
          pos[me][token] = b;
          ui.sound.step(++done[0]);
          board.invalidate();
          delay(HOP, this);
          return;
        }
        pos[me][token] = origin;
        land(token, target);
      }
    }.run();
  }
  private void land(int token, int target) {
    int[][] before = new int[pos.length][];
    for (int i = 0; i < pos.length; i++) before[i] = pos[i].clone();
    int hit = Logic.move(pos, colors, turn, token, die);
    String name = ps.get(turn);
    boolean home = target == Logic.LUDO_HOME;
    String msg = hit > 0 ? name + " أكل حجرة! 😈" : home ? name + " وصّل حجرة 🏁" : name + " تحرك " + die + ".";
    if (hit > 0) {
      ui.sound.slide();
      ui.buzz(200);
      for (int i = 0; i < pos.length; i++)
        for (int t = 0; t < 4; t++)
          if (i != turn && before[i][t] >= 0 && pos[i][t] < 0) flights.add(new Flight(i, t, at(i, t, before[i][t]), at(i, t, -1), FLIGHT, 2.5f));
    } else if (home) ui.sound.win();
    info.setText(msg);
    delay(hit > 0 ? FLIGHT : 80, () -> {
      flights.clear();
      busy = false;
      if (Logic.allHome(pos[turn])) { ui.finish("فاز " + name + " 🏆", "وصّل حجاره الأربعة", Collections.singletonList(name), () -> start(ps)); return; }
      if (die == 6 || hit > 0 || home) { die = 0; say(msg + " وعنده رمية ثانية."); return; }
      next(msg);
    });
  }

  /* ---------- drawing ---------- */
  /* centre of a token in board cells */
  private float[] at(int player, int token, int p) {
    int c = colors[player];
    if (p == Logic.LUDO_HOME) {
      float[][] tri = {{6.55f, 7.5f}, {7.5f, 6.55f}, {8.45f, 7.5f}, {7.5f, 8.45f}};
      float spread = (token - 1.5f) * .22f;
      return new float[]{tri[c][0] + (c % 2 == 1 ? spread : 0), tri[c][1] + (c % 2 == 0 ? spread : 0)};
    }
    if (p < 0) return new float[]{YARD[c][0] + 2f + (token % 2) * 2, YARD[c][1] + 2f + (token / 2) * 2};
    if (p <= 50) { int[] q = TRACK[Logic.cellOf(c, p)]; return new float[]{q[0] + .5f, q[1] + .5f}; }
    int n = Math.min(p - 51, 5);
    return new float[]{LANE_START[c][0] + LANE_STEP[c][0] * n + .5f, LANE_START[c][1] + LANE_STEP[c][1] * n + .5f};
  }
  private void box(Canvas c, Paint p, float x, float y, float w, float h, float r, int colour) {
    p.setColor(colour);
    c.drawRoundRect(x, y, x + w, y + h, r, r, p);
  }
  private void star(Canvas c, Paint p, float x, float y, float r, int colour) {
    Path path = new Path();
    for (int i = 0; i < 10; i++) {
      double a = -Math.PI / 2 + i * Math.PI / 5;
      float d = i % 2 == 0 ? r : r * .48f, px = x + (float) Math.cos(a) * d, py = y + (float) Math.sin(a) * d;
      if (i == 0) path.moveTo(px, py); else path.lineTo(px, py);
    }
    path.close();
    p.setColor(colour);
    c.drawPath(path, p);
  }
  private void paintBoard(Canvas c, Paint p, float s) {
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    box(c, p, 0, 0, 15 * s, 15 * s, s * .6f, 0xff2f2a4a);
    box(c, p, s * .12f, s * .12f, 14.76f * s, 14.76f * s, s * .5f, 0xfff6f3fb);
    for (int k = 0; k < 4; k++) {
      float x = YARD[k][0] * s, y = YARD[k][1] * s;
      int colour = Color.parseColor(COL[k]);
      p.setShader(new LinearGradient(x, y, x + 6 * s, y + 6 * s, Draw.mix(colour, 0xffffff, .25f), Draw.mix(colour, 0, .12f), Shader.TileMode.CLAMP));
      box(c, p, x + s * .18f, y + s * .18f, 5.64f * s, 5.64f * s, s * .7f, colour);
      p.setShader(null);
      box(c, p, x + s * .95f, y + s * .95f, 4.1f * s, 4.1f * s, s * .9f, 0xffffffff);
      for (int t = 0; t < 4; t++) {
        p.setColor(Draw.mix(colour, 0xffffff, .72f));
        c.drawCircle(x + (2 + (t % 2) * 2) * s, y + (2 + (t / 2) * 2) * s, s * .72f, p);
      }
    }
    for (int i = 0; i < 52; i++) {
      int colour = 0xffffffff;
      for (int k = 0; k < 4; k++) if (i == k * 13) colour = Color.parseColor(COL[k]);
      float x = TRACK[i][0] * s, y = TRACK[i][1] * s;
      box(c, p, x + s * .06f, y + s * .1f, s * .9f, s * .9f, s * .22f, 0xffd9d3e6);
      box(c, p, x + s * .05f, y + s * .04f, s * .9f, s * .9f, s * .22f, colour);
      if (Logic.safe(i)) star(c, p, x + s * .5f, y + s * .5f, s * .34f, i % 13 == 0 ? 0xffffffff : 0xffc7bde0);
    }
    for (int k = 0; k < 4; k++)
      for (int n = 0; n < 5; n++) {
        float x = (LANE_START[k][0] + LANE_STEP[k][0] * n) * s, y = (LANE_START[k][1] + LANE_STEP[k][1] * n) * s;
        box(c, p, x + s * .05f, y + s * .05f, s * .9f, s * .9f, s * .22f, Draw.mix(Color.parseColor(COL[k]), 0xffffff, .15f));
      }
    /* centre: one triangle for each colour, in the order left, top, right, bottom */
    float a = 6 * s, b = 9 * s, m = 7.5f * s;
    float[][] tri = {{a, a, a, b}, {a, a, b, a}, {b, a, b, b}, {a, b, b, b}};
    for (int k = 0; k < 4; k++) {
      Path path = new Path();
      path.moveTo(tri[k][0], tri[k][1]);
      path.lineTo(tri[k][2], tri[k][3]);
      path.lineTo(m, m);
      path.close();
      p.setColor(Color.parseColor(COL[k]));
      c.drawPath(path, p);
    }
    p.setColor(0xffffffff);
    c.drawCircle(m, m, s * .7f, p);
    star(c, p, m, m, s * .55f, 0xffffc83d);

  }
  private void paintLive(Canvas c, Paint p, float s) {
    long now = System.currentTimeMillis();
    p.setShader(null);
    float hx = YARD[colors[turn]][0] * s, hy = YARD[colors[turn]][1] * s;
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(s * .2f);
    p.setColor(((int) (140 + 110 * Math.sin(now / 250.0)) << 24) | 0xffffff);
    c.drawRoundRect(hx + s * .45f, hy + s * .45f, hx + 5.55f * s, hy + 5.55f * s, s * .8f, s * .8f, p);
    p.setStyle(Paint.Style.FILL);
    List<Integer> can = busy ? new ArrayList<Integer>() : movable();
    for (int i = 0; i < ps.size(); i++)
      for (int t = 0; t < 4; t++) {
        if (flying(i, t)) continue;
        float[] q = at(i, t, pos[i][t]);
        float off = pos[i][t] < 0 || pos[i][t] == Logic.LUDO_HOME ? 0 : (t - 1.5f) * .11f;
        boolean glow = i == turn && can.contains(t);
        float lift = 0;
        if (glow) {
          float pulse = (float) Math.abs(Math.sin(now / 220.0));
          p.setColor((Color.parseColor(COL[colors[i]]) & 0x00ffffff) | 0x66000000);
          c.drawCircle((q[0] + off) * s, q[1] * s + s * .15f, s * (.5f + pulse * .18f), p);
          lift = pulse * s * .18f;
        }
        Draw.pawn(c, p, (q[0] + off) * s, q[1] * s - s * .08f, s * 1.15f, Color.parseColor(COL[colors[i]]), lift, 0);
      }
    for (Flight f : new ArrayList<>(flights)) {
      float t = Draw.clamp((now - f.start) / (float) f.ms), moveT = Draw.ease(Draw.clamp(t / .88f));
      float x = (f.a[0] + (f.b[0] - f.a[0]) * moveT) * s, y = (f.a[1] + (f.b[1] - f.a[1]) * moveT) * s;
      float lift = (float) Math.sin(Math.PI * Draw.clamp(t / .88f)) * s * f.height;
      Draw.pawn(c, p, x, y - s * .08f, s * 1.3f, Color.parseColor(COL[colors[f.player]]), lift, t > .88f ? (1 - t) * 1.6f : 0);
    }
  }
  private boolean flying(int player, int token) {
    for (Flight f : flights) if (f.player == player && f.token == token) return true;
    return false;
  }
}
