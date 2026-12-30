package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

final class DieView extends View {
  int value;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private static final int[][][] PIPS = {{{1,1}}, {{0,0},{2,2}}, {{0,0},{1,1},{2,2}}, {{0,0},{2,0},{0,2},{2,2}}, {{0,0},{2,0},{1,1},{0,2},{2,2}}, {{0,0},{2,0},{0,1},{2,1},{0,2},{2,2}}};
  DieView(Context c, int value) { super(c); this.value = value; }
  @Override protected void onDraw(Canvas c) {
    float s = getHeight() * .9f, x = (getWidth() - s) / 2, y = (getHeight() - s) / 2;
    p.setColor(Color.parseColor("#4a3142"));
    c.drawRoundRect(x, y, x + s, y + s, s * .2f, s * .2f, p);
    p.setColor(Color.parseColor("#fffdf8"));
    c.drawRoundRect(x + s * .05f, y + s * .05f, x + s * .95f, y + s * .95f, s * .17f, s * .17f, p);
    p.setColor(Color.parseColor(value == 6 ? "#e5484d" : "#4a3142"));
    for (int[] d : PIPS[Math.max(1, Math.min(6, value)) - 1]) c.drawCircle(x + s * (.25f + d[0] * .25f), y + s * (.25f + d[1] * .25f), s * .08f, p);
  }
}
