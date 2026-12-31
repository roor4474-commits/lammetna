package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.TextView;
import java.util.*;

/* the screen split between the two contestants: face, score, three strikes and the pass.
   The view text holds the same facts for screen readers. */
final class Versus extends TextView {
  private static final int[] SIDE = {0xff1f9d8b, 0xffe0604f};
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final List<String> names;
  private final int[] score, looks = new int[2];
  private int turn = -1;
  private int[] strikes;
  private boolean[] pass;
  private int bid;

  Versus(Ui ui, List<String> names, int[] score) {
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
    setMeasuredDimension(width, Math.round(width * (strikes != null ? .66f : .5f)));
  }
  @Override protected void onDraw(Canvas c) {
    float w = getWidth(), h = getHeight(), u = w / 100f;
    p.setTextAlign(Paint.Align.CENTER);
    /* the first contestant sits on the right, like the buttons below */
    for (int i = 0; i < 2; i++) {
      float left = i == 0 ? 51 * u : 0, right = left + 49 * u, mid = (left + right) / 2;
      boolean on = turn == i;
      p.setStyle(Paint.Style.FILL);
      p.setColor(SIDE[i]);
      p.setAlpha(turn < 0 || on ? 255 : 110);
      c.drawRoundRect(left, 0, right, h, 6 * u, 6 * u, p);
      p.setAlpha(255);
      if (on) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f * u);
        p.setColor(0xffffd54f);
        c.drawRoundRect(left + u, u, right - u, h - u, 5.5f * u, 5.5f * u, p);
        p.setStyle(Paint.Style.FILL);
      }
      Face.draw(c, p, mid + 11 * u, 13 * u, 9 * u, looks[i]);
      p.setStyle(Paint.Style.FILL);
      p.setTextAlign(Paint.Align.CENTER);
      p.setColor(0xffffffff);
      p.setTextSize(17 * u);
      c.drawText(String.valueOf(score[i]), mid - 9 * u, 19 * u, p);
      float size = 7 * u;
      p.setTextSize(size);
      while (p.measureText(names.get(i)) > 45 * u && size > 3.5f * u) p.setTextSize(size -= u * .5f);
      c.drawText(names.get(i), mid, 33 * u, p);
      if (strikes != null) {
        for (int k = 0; k < 3; k++) {
          float x = mid + (1 - k) * 13 * u, y = 44 * u;
          boolean used = k < strikes[i];
          p.setColor(used ? 0xffffffff : 0x40000000);
          c.drawCircle(x, y, 5 * u, p);
          if (used) {
            p.setColor(0xffd93636);
            p.setStrokeWidth(1.8f * u);
            c.drawLine(x - 2.4f * u, y - 2.4f * u, x + 2.4f * u, y + 2.4f * u, p);
            c.drawLine(x - 2.4f * u, y + 2.4f * u, x + 2.4f * u, y - 2.4f * u, p);
          }
        }
        p.setColor(pass[i] ? 0xffffd54f : 0x40000000);
        c.drawRoundRect(mid - 14 * u, 53 * u, mid + 14 * u, 62 * u, 4.5f * u, 4.5f * u, p);
        p.setColor(pass[i] ? 0xff4a3142 : 0x88ffffff);
        p.setTextSize(5 * u);
        c.drawText(pass[i] ? "باص" : "خلص الباص", mid, 59.3f * u, p);
      } else if (bid > 0 && on) {
        p.setColor(0xffffd54f);
        p.setTextSize(8 * u);
        c.drawText("يزايد: " + bid, mid, 45 * u, p);
      }
    }
  }
}
