package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/* original hand-drawn style player characters */
final class Face extends View {
  static final int COUNT = 12;
  /* prizes of the journey, and the computer's own look */
  static final int NINJA = 12, ASTRONAUT = 13, KING = 14, ROBOT = 15;
  private static final String[] BG = {"#f6c7bd", "#fbdc9d", "#bfe3d3", "#d9cdf0", "#bcdcf5", "#f4c6dd"};
  private static final String[] SKIN = {"#f2c9a0", "#d9a577", "#b98158", "#f7d9b9"};
  private static final String[] HAIR = {"#2f2220", "#5a3a28", "#1c1c24", "#a0622d"};
  private static final String[] SHIRT = {"#2f7fd1", "#d8574d", "#2e9a5b", "#7c5cc4", "#e08a1e", "#1f9aa0"};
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
  private static void eyes(Canvas c, Paint p, float x, float y, float r, boolean blink, String colour) {
    fill(p, colour);
    for (int k = -1; k <= 1; k += 2)
      if (blink) c.drawRect(x + k * r * .2f - r * .08f, y - r * .02f, x + k * r * .2f + r * .08f, y + r * .02f, p);
      else c.drawCircle(x + k * r * .2f, y, r * .08f, p);
  }
  private static void special(Canvas c, Paint p, float x, float y, float r, int i, int mood, boolean blink) {
    fill(p, i == NINJA ? "#ffd1d1" : i == ASTRONAUT ? "#2b2d5c" : i == KING ? "#ffe9a8" : "#cfe6f2");
    c.drawCircle(x, y, r, p);
    if (i == ROBOT) {
      fill(p, "#7d8ca3"); c.drawRect(x - r * .04f, y - r * .72f, x + r * .04f, y - r * .4f, p);
      fill(p, "#f0565b"); c.drawCircle(x, y - r * .74f, r * .09f, p);
      fill(p, "#9fb0c7"); c.drawRoundRect(x - r * .56f, y - r * .42f, x + r * .56f, y + r * .56f, r * .2f, r * .2f, p);
      fill(p, "#1f2a3d"); c.drawRoundRect(x - r * .42f, y - r * .24f, x + r * .42f, y + r * .18f, r * .14f, r * .14f, p);
      eyes(c, p, x, y - r * .03f, r, blink, "#63f5d0");
      fill(p, "#1f2a3d"); c.drawRect(x - r * .24f, y + r * .32f, x + r * .24f, y + r * .42f, p);
      return;
    }
    if (i == ASTRONAUT) { fill(p, "#ffffff"); c.drawCircle(x, y + r * .06f, r * .74f, p); fill(p, "#5aa9e6"); c.drawCircle(x, y + r * .06f, r * .6f, p); }
    if (i == NINJA) { fill(p, "#23202e"); c.drawCircle(x, y + r * .06f, r * .66f, p); }
    fill(p, "#e9bd93");
    if (i == NINJA) c.drawRoundRect(x - r * .46f, y - r * .18f, x + r * .46f, y + r * .2f, r * .16f, r * .16f, p);
    else c.drawCircle(x, y + r * .1f, r * .5f, p);
    if (i == KING) { fill(p, "#4a3120"); c.drawArc(x - r * .5f, y + r * .02f, x + r * .5f, y + r * .66f, 0, 180, true, p); }
    eyes(c, p, x, y + r * .02f, r, blink, "#2b1d1d");
    if (i == KING) {
      Path k = new Path();
      k.moveTo(x - r * .5f, y - r * .32f); k.lineTo(x - r * .55f, y - r * .82f); k.lineTo(x - r * .24f, y - r * .56f); k.lineTo(x, y - r * .92f);
      k.lineTo(x + r * .24f, y - r * .56f); k.lineTo(x + r * .55f, y - r * .82f); k.lineTo(x + r * .5f, y - r * .32f); k.close();
      fill(p, "#e0a800"); c.drawPath(k, p);
    }
    if (i == NINJA) { fill(p, "#f0565b"); c.drawRect(x - r * .62f, y - r * .42f, x + r * .62f, y - r * .24f, p); }
    else { fill(p, "#7a2f35"); c.drawArc(x - r * .16f, y + r * .18f, x + r * .16f, y + r * .42f, 20, 140, false, p); }
  }
  static void draw(Canvas c, Paint p, float x, float y, float r, int i) { draw(c, p, x, y, r, i, 0, false); }
  static void draw(Canvas c, Paint p, float x, float y, float r, int i, int mood, boolean blink) {
    if (i >= COUNT) { special(c, p, x, y, r, i, mood, blink); return; }
    int kind = i % COUNT;
    String hair = HAIR[i % 4];
    fill(p, BG[i % 6]);
    c.drawCircle(x, y, r, p);
    if (kind == 3 || kind == 9) { fill(p, kind == 3 ? "#7d5a9b" : "#3f7f8f"); c.drawCircle(x, y + r * .02f, r * .74f, p); }  // hijab
    else if (kind == 1 || kind == 7) { fill(p, hair); c.drawCircle(x, y + r * .1f, r * .7f, p); }                                // long hair
    fill(p, SHIRT[i % 6]);
    c.drawArc(x - r, y - r, x + r, y + r, 40, 100, false, p);
    fill(p, SKIN[i % 4]);
    c.drawCircle(x, y + r * .08f, r * .55f, p);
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
