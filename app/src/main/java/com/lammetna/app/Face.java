package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

/* original hand-drawn style player characters */
final class Face extends View {
  static final int COUNT = 12;
  private static final String[] BG = {"#f6c7bd", "#fbdc9d", "#bfe3d3", "#d9cdf0", "#bcdcf5", "#f4c6dd"};
  private static final String[] SKIN = {"#f2c9a0", "#d9a577", "#b98158", "#f7d9b9"};
  private static final String[] HAIR = {"#2f2220", "#5a3a28", "#1c1c24", "#a0622d"};
  private final int index;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private int mood;
  Face(Context c, int index) { super(c); this.index = index; }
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
    int kind = i % COUNT;
    String hair = HAIR[i % 4];
    fill(p, BG[i % 6]);
    c.drawCircle(x, y, r, p);
    if (kind == 3 || kind == 9) { fill(p, kind == 3 ? "#7d5a9b" : "#3f7f8f"); c.drawCircle(x, y + r * .02f, r * .74f, p); }  // hijab
    else if (kind == 1 || kind == 7) { fill(p, hair); c.drawCircle(x, y + r * .1f, r * .7f, p); }                                // long hair
    fill(p, SKIN[i % 4]);
    c.drawCircle(x, y + r * .1f, r * .55f, p);
    if (kind == 0 || kind == 6) {          // shmagh with agal
      fill(p, "#ffffff"); c.drawArc(x - r * .66f, y - r * .68f, x + r * .66f, y + r * .52f, 180, 180, true, p);
      c.drawRect(x - r * .66f, y - r * .1f, x - r * .45f, y + r * .55f, p); c.drawRect(x + r * .45f, y - r * .1f, x + r * .66f, y + r * .55f, p);
      fill(p, "#26201f"); c.drawRect(x - r * .5f, y - r * .48f, x + r * .5f, y - r * .34f, p);
    } else if (kind == 2 || kind == 8) {   // cap
      fill(p, kind == 2 ? "#d9534f" : "#3b6fb6"); c.drawArc(x - r * .57f, y - r * .62f, x + r * .57f, y + r * .3f, 180, 180, true, p);
      c.drawRect(x, y - r * .2f, x + r * .78f, y - r * .08f, p);
    } else if (kind == 4 || kind == 10) {  // curls
      fill(p, hair); for (int k = -2; k <= 2; k++) c.drawCircle(x + k * r * .22f, y - r * .38f + Math.abs(k) * r * .07f, r * .18f, p);
    } else if (kind != 3 && kind != 9) {   // short hair
      fill(p, hair); c.drawArc(x - r * .56f, y - r * .48f, x + r * .56f, y + r * .4f, 190, 160, true, p);
    }
    fill(p, "#2b1d1d");
    if (blink || mood == 1) {
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(r * .045f);
      for (int k = -1; k <= 1; k += 2) c.drawArc(x + k * r * .2f - r * .09f, y, x + k * r * .2f + r * .09f, y + r * .13f, 180, 180, false, p);
      p.setStyle(Paint.Style.FILL);
    } else {
      c.drawCircle(x - r * .2f, y + r * .05f, r * .065f, p);
      c.drawCircle(x + r * .2f, y + r * .05f, r * .065f, p);
    }
    if (mood == -1) { fill(p, "#5aa9e6"); c.drawCircle(x - r * .24f, y + r * .2f, r * .055f, p); fill(p, "#2b1d1d"); }
    if (kind == 5 || kind == 11) {         // glasses
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(r * .05f);
      c.drawCircle(x - r * .2f, y + r * .05f, r * .15f, p); c.drawCircle(x + r * .2f, y + r * .05f, r * .15f, p);
      c.drawLine(x - r * .05f, y + r * .05f, x + r * .05f, y + r * .05f, p);
    }
    fill(p, "#e8786b");
    c.drawCircle(x - r * .34f, y + r * .24f, r * .08f, p);
    c.drawCircle(x + r * .34f, y + r * .24f, r * .08f, p);
    if (kind == 6 || kind == 11) { fill(p, hair); c.drawArc(x - r * .26f, y + r * .2f, x + r * .26f, y + r * .42f, 180, 180, true, p); }
    fill(p, "#7a2f35");
    if (mood == -1) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(r * .05f); c.drawArc(x - r * .17f, y + r * .36f, x + r * .17f, y + r * .58f, 200, 140, false, p); p.setStyle(Paint.Style.FILL); }
    else if (mood == 1) c.drawArc(x - r * .22f, y + r * .12f, x + r * .22f, y + r * .52f, 10, 160, false, p);
    else c.drawArc(x - r * .17f, y + r * .2f, x + r * .17f, y + r * .48f, 20, 140, false, p);
  }
}
