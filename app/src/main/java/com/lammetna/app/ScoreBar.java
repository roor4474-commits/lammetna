package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.TextView;
import java.util.*;

/* the arena: the two sides face to face with avatar, name and score, and in "what do you know" the strikes and the pass.
   The view text holds the same facts for screen readers. */
final class ScoreBar extends TextView {
  static final int[] SIDE = {0xff2474d6, 0xffe0463c};
  private static final int GOLD = 0xffffc83d;
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final List<String> names;
  private final int[] score, looks = new int[2];
  private int turn = -1;
  private int[] strikes;
  private boolean[] pass;
  private int bid;

  ScoreBar(Ui ui, List<String> names, int[] score) {
    super(ui);
    this.ui = ui; this.names = names; this.score = score;
    for (int i = 0; i < 2; i++) looks[i] = ui.faceOf(names.get(i));
    describe();
  }
  /* what do you know: whose turn it is, and what each side has left */
  void round(int turn, int[] strikes, boolean[] pass) {
    this.turn = turn; this.strikes = strikes; this.pass = pass;
    describe();
  }
  /* auction: the side holding the bid */
  void bid(int leader, int amount) {
    turn = leader; bid = amount;
    describe();
  }
  private void describe() {
    String s = names.get(0) + "  " + score[0] + "   —   " + score[1] + "  " + names.get(1);
    if (strikes != null) s += "\nالدور على " + names.get(turn);
    setText(s);
    invalidate();
  }
  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    setMeasuredDimension(width, Math.round(width * (strikes != null ? .80f : .62f)));
  }
  @Override protected void onDraw(Canvas c) {
    float w = getWidth(), h = getHeight(), u = w / 100f;
    p.setTypeface(Pic.bold(ui));
    p.setTextAlign(Paint.Align.CENTER);
    /* the stage */
    Glossy.paint(c, p, 0xff1d3b4a, 0, 0, w, h, 6 * u, 1.6f * u);
    for (int i = 0; i < 2; i++) {
      /* the first contestant sits on the right, like the buttons below */
      float mid = (i == 0 ? 78 : 22) * u;
      boolean on = turn == i;
      if (on) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x33ffc83d);
        c.drawRoundRect(mid - 21.5f * u, 1.5f * u, mid + 21.5f * u, h - 2.5f * u, 6 * u, 6 * u, p);
        p.setColor(GOLD);
        c.drawRoundRect(mid - 20.3f * u, 22 * u, mid + 20.3f * u, h - 3 * u, 5.5f * u, 5.5f * u, p);
      }
      Glossy.paint(c, p, SIDE[i], mid - 19 * u, 23.3f * u, mid + 19 * u, h - 4.3f * u, 4.5f * u, 1.4f * u);
      p.setStyle(Paint.Style.FILL);
      p.setColor(on ? GOLD : 0xffffffff);
      c.drawCircle(mid, 18 * u, 15.6f * u, p);
      Face.draw(c, p, mid, 18 * u, 14 * u, looks[i]);
      p.setStyle(Paint.Style.FILL);
      p.setColor(0xffffffff);
      float size = 6 * u;
      p.setTextSize(size);
      while (p.measureText(names.get(i)) > 35 * u && size > 3.5f * u) p.setTextSize(size -= u * .5f);
      c.drawText(names.get(i), mid, 40 * u, p);
      /* the score on its own white badge */
      c.drawRoundRect(mid - 10 * u, 42.5f * u, mid + 10 * u, 57.5f * u, 4 * u, 4 * u, p);
      p.setColor(SIDE[i]);
      p.setTextSize(11.5f * u);
      c.drawText(String.valueOf(score[i]), mid, 54 * u, p);
      if (strikes != null) {
        for (int k = 0; k < 3; k++) {
          float x = mid + (1 - k) * 11.5f * u, y = 63.5f * u;
          p.setColor(0x45000000);
          c.drawRoundRect(x - 5 * u, y - 5 * u, x + 5 * u, y + 5 * u, 2.4f * u, 2.4f * u, p);
          if (k < strikes[i]) Pic.draw(ui, c, "cross", x, y, 9 * u);
          p.setColor(0xffffffff);
        }
        p.setColor(pass[i] ? GOLD : 0x45000000);
        c.drawRoundRect(mid - 13 * u, 70 * u, mid + 13 * u, 74.4f * u, 2.2f * u, 2.2f * u, p);
        p.setColor(pass[i] ? 0xff3a2a10 : 0x99ffffff);
        p.setTextSize(3.3f * u);
        c.drawText(pass[i] ? "عنده باص" : "خلص الباص", mid, 73.4f * u, p);
      }
    }
    /* the middle: trophy, VS and the running bid */
    Pic.draw(ui, c, bid > 0 ? "hammer" : "trophy", 50 * u, 16 * u, 17 * u);
    p.setColor(GOLD);
    p.setTextSize(10 * u);
    c.drawText("VS", 50 * u, 36 * u, p);
    if (bid > 0 && turn >= 0) {
      p.setColor(0xffffffff);
      c.drawCircle(50 * u, 49 * u, 8.5f * u, p);
      p.setColor(0xff1d3b4a);
      p.setTextSize(8.5f * u);
      c.drawText(String.valueOf(bid), 50 * u, 52 * u, p);
    }
    if (strikes != null) {
      p.setColor(0xffffffff);
      p.setTextSize(3.6f * u);
      c.drawText("الدور على", 50 * u, 49 * u, p);
      p.setColor(GOLD);
      float size = 5 * u;
      p.setTextSize(size);
      while (p.measureText(names.get(turn)) > 17 * u && size > 3 * u) p.setTextSize(size -= u * .4f);
      c.drawText(names.get(turn), 50 * u, 56 * u, p);
    }
  }
}
