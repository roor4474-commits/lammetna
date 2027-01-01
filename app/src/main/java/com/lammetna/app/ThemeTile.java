package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.widget.Button;

/* a theme shown as a little picture of its own colours */
final class ThemeTile extends Button {
  private final Ui ui;
  private final String[] t;
  private final boolean on;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  ThemeTile(Ui ui, String[] t, boolean on) { super(ui); this.ui = ui; this.t = t; this.on = on; }
  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    setMeasuredDimension(width, Math.round(width * 1.15f));
  }
  private void fill(String colour) { p.setStyle(Paint.Style.FILL); p.setColor(Color.parseColor(colour)); }
  @Override protected void onDraw(Canvas c) {
    p.setTypeface(Pic.bold(ui));
    float w = getWidth(), h = getHeight(), u = w / 100f;
    fill(t[Ui.BG]);
    c.drawRoundRect(0, 0, w, h, 14 * u, 14 * u, p);
    fill(t[Ui.HEAD]);
    c.drawRoundRect(8 * u, 8 * u, w - 8 * u, 30 * u, 9 * u, 9 * u, p);
    fill(t[Ui.HEADTEXT]);
    c.drawCircle(76 * u, 45 * u, 8 * u, p);
    fill(t[Ui.ACCENT]);
    c.drawArc(-20 * u, 48 * u, 70 * u, 110 * u, 180, 180, true, p);
    fill(t[Ui.ALT]);
    c.drawArc(35 * u, 58 * u, 125 * u, 106 * u, 180, 180, true, p);
    fill(t[Ui.CARD]);
    c.drawRoundRect(6 * u, h - 32 * u, w - 6 * u, h - 6 * u, 9 * u, 9 * u, p);
    fill(t[Ui.TEXT]);
    p.setTextAlign(Paint.Align.CENTER);
    float size = 13 * u;
    p.setTextSize(size);
    while (p.measureText(t[1]) > 82 * u && size > 7 * u) p.setTextSize(size -= u * .5f);
    c.drawText(t[1], w / 2, h - 14 * u, p);
    if (on) {
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(5 * u);
      p.setColor(ui.color(Ui.ACCENT));
      c.drawRoundRect(3 * u, 3 * u, w - 3 * u, h - 3 * u, 13 * u, 13 * u, p);
    }
  }
}
