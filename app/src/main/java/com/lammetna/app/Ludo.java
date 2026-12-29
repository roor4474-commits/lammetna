package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import java.util.*;

/* ludo on a native Canvas, 2 to 4 players */
final class Ludo {
  private static final String[] COL = {"#e8786b", "#3fa796", "#e9a23b", "#8a79bd"};
  private static final String[] DOT = {"🔴", "🟢", "🟡", "🟣"};
  /* 52 shared cells as {column,row} on a 15x15 board, clockwise from the first start */
  static final int[][] TRACK = {
    {1,6},{2,6},{3,6},{4,6},{5,6},{6,5},{6,4},{6,3},{6,2},{6,1},{6,0},{7,0},{8,0},
    {8,1},{8,2},{8,3},{8,4},{8,5},{9,6},{10,6},{11,6},{12,6},{13,6},{14,6},{14,7},{14,8},
    {13,8},{12,8},{11,8},{10,8},{9,8},{8,9},{8,10},{8,11},{8,12},{8,13},{8,14},{7,14},{6,14},
    {6,13},{6,12},{6,11},{6,10},{6,9},{5,8},{4,8},{3,8},{2,8},{1,8},{0,8},{0,7},{0,6}};
  private static final int[][] YARD = {{0,0},{9,0},{9,9},{0,9}};
  private static final int[][] LANE_START = {{1,7},{7,1},{13,7},{7,13}};
  private static final int[][] LANE_STEP = {{1,0},{0,1},{-1,0},{0,-1}};

  private final MainActivity ui;
  private List<String> ps;
  private int[] colors;
  private int[][] pos;
  private int turn, die, sixes;
  private String msg;

  Ludo(MainActivity ui) { this.ui = ui; }

  void start(List<String> players) {
    ps = players;
    colors = players.size() == 2 ? new int[]{0, 2} : players.size() == 3 ? new int[]{0, 1, 2} : new int[]{0, 1, 2, 3};
    pos = new int[players.size()][4];
    for (int[] p : pos) Arrays.fill(p, -1);
    turn = 0; die = 0; sixes = 0; msg = "تحتاج 6 حتى تطلع حجرة.";
    draw();
  }
  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }

  /* centre of a token in board cells */
  private float[] at(int player, int token) {
    int c = colors[player], p = pos[player][token];
    if (p < 0) return new float[]{YARD[c][0] + 2f + (token % 2) * 2, YARD[c][1] + 2f + (token / 2) * 2};
    if (p <= 50) { int[] q = TRACK[Logic.cellOf(c, p)]; return new float[]{q[0] + .5f, q[1] + .5f}; }
    int n = Math.min(p - 51, 5);
    return new float[]{LANE_START[c][0] + LANE_STEP[c][0] * n + .5f, LANE_START[c][1] + LANE_STEP[c][1] * n + .5f};
  }
  private List<Integer> movable() {
    List<Integer> l = new ArrayList<>();
    if (die > 0) for (int t = 0; t < 4; t++) if (Logic.canMove(pos[turn][t], die)) l.add(t);
    return l;
  }
  private void draw() {
    ui.screen("🎲 لودو", this::quit);
    android.widget.TextView who = ui.text(DOT[colors[turn]] + " دور " + ps.get(turn) + (die > 0 ? "   ·   الزار " + die : ""));
    who.setTextSize(19);
    ui.muted(msg);
    View board = new View(ui) {
      final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) { paintBoard(c, paint, getWidth() / 15f); }
      @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP) tap(e.getX() / getWidth() * 15, e.getY() / getHeight() * 15);
        return true;
      }
    };
    board.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(board, new LinearLayout.LayoutParams(-1, -2));
    if (die == 0) ui.wide("🎲 ارمي الزار", true, this::roll);
    else {
      List<String> names = new ArrayList<>();
      List<Integer> m = movable();
      for (int t : m) names.add("حجرة " + (t + 1));
      ui.muted("اضغط الحجرة على اللوحة أو من هنا");
      ui.grid(names, 2, null, i -> move(m.get(i)));
    }
    for (int i = 0; i < ps.size(); i++) {
      int done = 0;
      for (int t : pos[i]) if (t == Logic.LUDO_HOME) done++;
      ui.muted(DOT[colors[i]] + " " + ps.get(i) + ": وصلت " + done + " من 4");
    }
  }
  private void cell(Canvas c, Paint p, int x, int y, float s, int colour) {
    p.setColor(colour);
    c.drawRect(x * s + 1, y * s + 1, (x + 1) * s - 1, (y + 1) * s - 1, p);
  }
  private void paintBoard(Canvas c, Paint p, float s) {
    p.setStyle(Paint.Style.FILL);
    int paper = Color.parseColor("#fffdf8"), line = Color.parseColor("#e8ddcc");
    p.setColor(line);
    c.drawRect(0, 0, 15 * s, 15 * s, p);
    for (int k = 0; k < 4; k++) {
      int x = YARD[k][0], y = YARD[k][1];
      p.setColor(Color.parseColor(COL[k]));
      c.drawRect(x * s, y * s, (x + 6) * s, (y + 6) * s, p);
      p.setColor(paper);
      c.drawRect((x + .8f) * s, (y + .8f) * s, (x + 5.2f) * s, (y + 5.2f) * s, p);
    }
    for (int i = 0; i < 52; i++) {
      int colour = paper;
      for (int k = 0; k < 4; k++) if (i == k * 13) colour = Color.parseColor(COL[k]);
      cell(c, p, TRACK[i][0], TRACK[i][1], s, colour);
      if (Logic.safe(i) && i % 13 != 0) {
        p.setColor(Color.parseColor("#b9a98f"));
        c.drawCircle((TRACK[i][0] + .5f) * s, (TRACK[i][1] + .5f) * s, s * .18f, p);
      }
    }
    for (int k = 0; k < 4; k++)
      for (int n = 0; n < 5; n++) cell(c, p, LANE_START[k][0] + LANE_STEP[k][0] * n, LANE_START[k][1] + LANE_STEP[k][1] * n, s, Color.parseColor(COL[k]));
    cell(c, p, 7, 7, s, Color.parseColor("#4a3142"));
    List<Integer> can = movable();
    for (int i = 0; i < ps.size(); i++)
      for (int t = 0; t < 4; t++) {
        float[] q = at(i, t);
        /* small offset so tokens sharing a cell stay visible */
        float off = pos[i][t] < 0 ? 0 : (t - 1.5f) * .12f;
        float x = (q[0] + off) * s, y = (q[1] + off) * s, r = s * .38f;
        p.setColor(Color.parseColor(i == turn && can.contains(t) ? "#4a3142" : "#ffffff"));
        c.drawCircle(x, y, r * 1.3f, p);
        p.setColor(Color.parseColor(COL[colors[i]]));
        c.drawCircle(x, y, r, p);
        p.setColor(Color.WHITE);
        p.setTextSize(s * .48f);
        c.drawText(String.valueOf(t + 1), x - s * .14f, y + s * .17f, p);
      }
  }
  private void tap(float x, float y) {
    int best = -1;
    float dist = 1.5f;
    for (int t : movable()) {
      float[] q = at(turn, t);
      float d = Math.abs(q[0] - x) + Math.abs(q[1] - y);
      if (d < dist) { dist = d; best = t; }
    }
    if (best >= 0) move(best);
  }
  private void roll() {
    die = 1 + Logic.R.nextInt(6);
    ui.buzz(30);
    sixes = die == 6 ? sixes + 1 : 0;
    String name = ps.get(turn);
    if (sixes == 3) { msg = name + " طلعله 6 ثلاث مرات ورا بعض، راح دوره."; next(); return; }
    List<Integer> m = movable();
    if (m.isEmpty()) { msg = name + " طلعله " + die + " وما عنده حركة."; next(); return; }
    /* nothing to choose when every movable token stands on the same spot */
    boolean same = true;
    for (int t : m) if (pos[turn][t] != pos[turn][m.get(0)]) same = false;
    if (same) { move(m.get(0)); return; }
    msg = "اختار الحجرة.";
    draw();
  }
  private void next() { turn = (turn + 1) % ps.size(); die = 0; sixes = 0; draw(); }
  private void move(int token) {
    if (die == 0 || !Logic.canMove(pos[turn][token], die)) return;
    int hit = Logic.move(pos, colors, turn, token, die);
    String name = ps.get(turn);
    if (hit > 0) { msg = name + " أكل حجرة! 😈"; ui.sound.bad(); ui.buzz(200); }
    else if (pos[turn][token] == Logic.LUDO_HOME) { msg = name + " وصّل حجرة 🏁"; ui.sound.win(); }
    else { msg = name + " تحرك " + die + "."; ui.sound.tick(); }
    if (Logic.allHome(pos[turn])) { ui.finish("فاز " + name + " 🏆", "", Collections.singletonList(name), () -> start(ps)); return; }
    if (die == 6) { die = 0; msg += " وعنده رمية ثانية."; draw(); return; }
    next();
  }
}
