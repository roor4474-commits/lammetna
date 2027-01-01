package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;

/* the opening picture: a crowned controller over the name, with palms and a skyline behind */
final class Logo extends View {
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path k = new Path();
  Logo(Ui ui) { super(ui); this.ui = ui; setContentDescription("جمعتنا"); }
  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    setMeasuredDimension(width, Math.round(width * .92f));
  }
  private void fill(int colour) { p.setStyle(Paint.Style.FILL); p.setColor(colour); }
  @Override protected void onDraw(Canvas c) {
    p.setTypeface(Pic.bold(ui));
    float u = getWidth() / 100f;
    int ink = ui.color(Ui.TEXT), sand = (ui.color(Ui.MUTED) & 0x00ffffff) | 0x30000000;
    /* skyline and palms */
    fill(sand);
    c.drawRect(62 * u, 78 * u, 98 * u, 92 * u, p);
    c.drawArc(70 * u, 66 * u, 90 * u, 90 * u, 180, 180, true, p);
    c.drawRect(94 * u, 62 * u, 97 * u, 80 * u, p);
    for (float x : new float[]{10 * u, 22 * u}) {
      p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.4f * u); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(sand);
      c.drawLine(x, 92 * u, x + u, 70 * u, p);
      for (int a = 0; a < 5; a++) c.drawArc(x - 9 * u + a * 2 * u, 66 * u - (a % 2) * 2 * u, x + 3 * u + a * 2.5f * u, 80 * u, 190, 100, false, p);
    }
    /* controller */
    fill(0xff26262e);
    c.drawRoundRect(28 * u, 18 * u, 72 * u, 40 * u, 11 * u, 11 * u, p);
    c.drawCircle(32 * u, 38 * u, 8 * u, p);
    c.drawCircle(68 * u, 38 * u, 8 * u, p);
    fill(0xffffffff);
    c.drawRoundRect(34 * u, 27 * u, 44 * u, 30 * u, u, u, p);
    c.drawRoundRect(37.5f * u, 23.5f * u, 40.5f * u, 33.5f * u, u, u, p);
    for (float[] d : new float[][]{{61, 24}, {61, 33}, {56.5f, 28.5f}, {65.5f, 28.5f}}) c.drawCircle(d[0] * u, d[1] * u, 2 * u, p);
    /* crown */
    k.rewind();
    k.moveTo(40 * u, 16 * u); k.lineTo(38 * u, 4 * u); k.lineTo(45 * u, 9 * u); k.lineTo(50 * u, u); k.lineTo(55 * u, 9 * u); k.lineTo(62 * u, 4 * u); k.lineTo(60 * u, 16 * u); k.close();
    fill(0xfff2b01e);
    c.drawPath(k, p);
    p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Pic.bold(ui));
    p.setTextSize(23 * u);
    fill(Theme.dark(ui.theme()) ? ui.color(Ui.HEADTEXT) : ui.color(Ui.HEAD));
    c.drawText("جمعتنا", 50 * u, 70 * u, p);
    fill(0xfff2b01e);
    c.drawRoundRect(32 * u, 78 * u, 58 * u, 79.6f * u, u, u, p);
  }
}
