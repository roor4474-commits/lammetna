package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.TextView;
import java.util.*;

/* the two sides face to face: avatar, name and score, and in "what do you know" the strikes and the pass.
   The view text holds the same facts for screen readers. */
final class ScoreBar extends TextView {
  private static final int[] SIDE = {0xff1f63b8, 0xffc9362f};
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
    setMeasuredDimension(width, Math.round(width * (strikes != null ? .76f : .60f)));
  }
  @Override protected void onDraw(Canvas c) {
    float w = getWidth(), h = getHeight(), u = w / 100f;
    for (int i = 0; i < 2; i++) {
      /* the first contestant sits on the right, like the buttons below */
      float mid = (i == 0 ? 76 : 24) * u;
      boolean on = turn == i;
      p.setStyle(Paint.Style.FILL);
      p.setColor(SIDE[i]);
      p.setAlpha(turn < 0 || on ? 255 : 120);
      c.drawRoundRect(mid - 21 * u, 24 * u, mid + 21 * u, h - 2 * u, 5 * u, 5 * u, p);
      p.setAlpha(255);
      if (on) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f * u);
        p.setColor(0xffffd54f);
        c.drawRoundRect(mid - 21 * u, 24 * u, mid + 21 * u, h - 2 * u, 5 * u, 5 * u, p);
        p.setStyle(Paint.Style.FILL);
      }
      p.setColor(0xffffffff);
      c.drawCircle(mid, 18 * u, 16.5f * u, p);
      Face.draw(c, p, mid, 18 * u, 15 * u, looks[i]);
      p.setStyle(Paint.Style.FILL);
      p.setTextAlign(Paint.Align.CENTER);
      p.setColor(0xffffffff);
      float size = 6.5f * u;
      p.setTextSize(size);
      while (p.measureText(names.get(i)) > 38 * u && size > 3.5f * u) p.setTextSize(size -= u * .5f);
      c.drawText(names.get(i), mid, 42 * u, p);
      p.setTextSize(13 * u);
      c.drawText(String.valueOf(score[i]), mid, 55.5f * u, p);
      if (strikes != null) {
        for (int k = 0; k < 3; k++) {
          float x = mid + (1 - k) * 11.5f * u, y = 63 * u;
          boolean used = k < strikes[i];
          p.setColor(used ? 0xffffffff : 0x50000000);
          c.drawCircle(x, y, 4.3f * u, p);
          if (used) {
            p.setColor(0xffd93636);
            p.setStrokeWidth(1.6f * u);
            c.drawLine(x - 2 * u, y - 2 * u, x + 2 * u, y + 2 * u, p);
            c.drawLine(x - 2 * u, y + 2 * u, x + 2 * u, y - 2 * u, p);
          }
        }
        p.setColor(pass[i] ? 0xffffd54f : 0x50000000);
        c.drawRoundRect(mid - 14 * u, 69 * u, mid + 14 * u, 73.5f * u, 2.2f * u, 2.2f * u, p);
        p.setColor(pass[i] ? 0xff3a2a10 : 0xaaffffff);
        p.setTextSize(3.6f * u);
        c.drawText(pass[i] ? "باص" : "خلص الباص", mid, 72.6f * u, p);
      }
    }
    p.setStyle(Paint.Style.FILL);
    p.setTextAlign(Paint.Align.CENTER);
    p.setFakeBoldText(true);
    p.setTextSize(11 * u);
    p.setColor(0xfff2a81d);
    c.drawText("VS", 50 * u, 30 * u, p);
    p.setFakeBoldText(false);
    if (bid > 0 && turn >= 0) {
      p.setColor(ui.color(Ui.TEXT));
      p.setTextSize(4.5f * u);
      c.drawText("المزايدة", 50 * u, 42 * u, p);
      p.setTextSize(10 * u);
      c.drawText(String.valueOf(bid), 50 * u, 53 * u, p);
    }
  }
}
