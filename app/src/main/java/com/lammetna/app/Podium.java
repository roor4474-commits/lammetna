package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.List;

/* the crowning: up to three winners rise on a podium */
final class Podium extends View {
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final List<String> names;
  private final int[] faces;
  private final long start = System.currentTimeMillis();
  Podium(Context c, List<String> names, int[] faces) { super(c); this.names = names; this.faces = faces; }
  @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s * 7 / 10); }
  @Override protected void onDraw(Canvas c) {
    float w = getWidth(), h = getHeight(), u = w / 100f, rise = Math.min(1, (System.currentTimeMillis() - start) / 900f);
    int n = Math.min(3, names.size());
    float[] x = {50, 19, 81}, tall = {26, 18, 13};
    int[] colour = {0xfff2c94c, 0xffc3ccd6, 0xffd29a6a};
    p.setTextAlign(Paint.Align.CENTER);
    if (n == 1) { champion(c, u * rise, u); postInvalidateDelayed(60); return; }
    for (int i = 0; i < n; i++) {
      float cx = x[i] * u, top = h - tall[i] * u * rise, r = (i == 0 ? 13 : 10.5f) * u;
      p.setStyle(Paint.Style.FILL);
      p.setColor(colour[i]);
      c.drawRoundRect(cx - 14 * u, top, cx + 14 * u, h + 3 * u, 2 * u, 2 * u, p);
      p.setColor(0xff4a3142);
      p.setTextSize(9 * u);
      c.drawText(i == 0 ? "١" : i == 1 ? "٢" : "٣", cx, top + 10 * u, p);
      float fy = top - r - 9 * u;
      Face.draw(c, p, cx, fy, r, faces[i], 1, false);
      p.setStyle(Paint.Style.FILL);
      p.setColor(0xfffffdf8);
      c.drawRoundRect(cx - 14 * u, top - 8 * u, cx + 14 * u, top - .8f * u, 3 * u, 3 * u, p);
      p.setColor(0xff4a3142);
      p.setTextSize(5 * u);
      c.drawText(names.get(i), cx, top - 2.8f * u, p);
      if (i == 0) crown(c, cx, fy - r * .78f - (float) Math.sin(System.currentTimeMillis() / 250.0) * u, u);
    }
    postInvalidateDelayed(60);
  }
  private void champion(Canvas c, float grow, float u) {
    float cx = 50 * u;
    p.setStyle(Paint.Style.FILL);
    p.setColor(0x44ffd35a);
    c.drawCircle(cx, 30 * u, (27 + (float) Math.sin(System.currentTimeMillis() / 320.0)) * u * grow / u, p);
    Pic.draw(getContext(), c, "r_cup", cx, 29 * u, 58 * u * Math.min(1, grow / u));
    float fx = 78 * u, fy = 42 * u;
    p.setColor(Stage.GOLD);
    c.drawCircle(fx, fy, 12.5f * u, p);
    Face.draw(c, p, fx, fy, 11 * u, faces[0], 1, false);
    crown(c, fx, fy - 11 * u, u * .8f);
    p.setStyle(Paint.Style.FILL);
    p.setColor(Stage.GOLD);
    c.drawRoundRect(14 * u, 55 * u, 86 * u, 69.5f * u, 4 * u, 4 * u, p);
    p.setColor(Stage.PLUM);
    c.drawRoundRect(15.2f * u, 56.2f * u, 84.8f * u, 68.3f * u, 3 * u, 3 * u, p);
    p.setColor(0xffffffff);
    p.setTypeface(Pic.bold(getContext()));
    p.setTextSize(6.4f * u);
    c.drawText("\u200Fبطل اللمة: " + names.get(0), cx, 64.5f * u, p);
  }
  private void crown(Canvas c, float x, float y, float u) {
    Path k = new Path();
    k.moveTo(x - 8 * u, y);
    k.lineTo(x - 9 * u, y - 9 * u);
    k.lineTo(x - 4 * u, y - 4 * u);
    k.lineTo(x, y - 11 * u);
    k.lineTo(x + 4 * u, y - 4 * u);
    k.lineTo(x + 9 * u, y - 9 * u);
    k.lineTo(x + 8 * u, y);
    k.close();
    p.setColor(0xffe0a800);
    c.drawPath(k, p);
    p.setColor(0xffe5484d);
    c.drawCircle(x, y - 2.5f * u, 1.4f * u, p);
  }
}
