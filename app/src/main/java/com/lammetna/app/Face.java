package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

/* original hand-drawn style player characters */
final class Face extends View {
  static final int COUNT = 12;
  /* prizes of the journey, and the computer's own look */
  static final int NINJA = 12, ASTRONAUT = 13, KING = 14, ROBOT = 15, PRINCESS = 18;
  /* which of the pictures are men and which are women */
  static final int[] BOYS = {0, 2, 4, 6, 8, 10, 11}, GIRLS = {1, 3, 5, 7, 9, 16, 17};
  private static final String[] BG = {"#f6c7bd", "#fbdc9d", "#bfe3d3", "#d9cdf0", "#bcdcf5", "#f4c6dd"};
  private final int index;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private int mood;
  /* where the character pictures are loaded from */
  static Context context;
  Face(Context c, int index) { super(c); this.index = index; context = c; }
  /* 1 happy, -1 sad */
  Face mood(int m) { mood = m; return this; }
  @Override protected void onDraw(Canvas c) {
    long now = System.currentTimeMillis();
    float r = Math.min(getWidth(), getHeight()) / 2f * .93f;
    double beat = now / (mood == 1 ? 140.0 : 600.0) + index;
    float bob = (float) Math.sin(beat) * r * (mood == 1 ? .06f : .025f);
    draw(c, p, getWidth() / 2f, getHeight() / 2f + bob, r, index, mood, (now + index * 517) % 3200 < 160);
    postInvalidateDelayed(90);
  }

  private static void fill(Paint p, String colour) { p.setStyle(Paint.Style.FILL); p.setColor(Color.parseColor(colour)); }
  static void draw(Canvas c, Paint p, float x, float y, float r, int i) { draw(c, p, x, y, r, i, 0, false); }
  static void draw(Canvas c, Paint p, float x, float y, float r, int i, int mood, boolean blink) {
    fill(p, i == NINJA ? "#ffd1d1" : i == ASTRONAUT ? "#2b2d5c" : i == KING || i == PRINCESS ? "#ffe9a8" : i == ROBOT ? "#cfe6f2" : BG[i % 6]);
    c.drawCircle(x, y, r, p);
    if (context != null) Pic.draw(context, c, "p" + i, x, y + r * .06f, r * 1.72f);
  }
}
