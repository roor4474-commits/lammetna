package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.Button;

/* a game on the home screen: its drawing, name and player count. The button text stays for screen readers. */
final class Card extends Button {
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final String id, name, sub;
  /* the small form is used for the recently played row */
  private final boolean small;

  Card(Ui ui, String id, String name, String sub, boolean small) {
    super(ui);
    this.ui = ui; this.id = id; this.name = name; this.sub = sub; this.small = small;
  }
  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    setMeasuredDimension(width, Math.round(width * (small ? 1.05f : .88f)));
  }
  @Override protected void onDraw(Canvas c) {
    float w = getWidth(), u = w / 100f;
    float side = (small ? 56 : 40) * u;
    Art.tile(c, p, id, (w - side) / 2, (small ? 9 : 8) * u, side);
    p.setTextAlign(Paint.Align.CENTER);
    p.setColor(ui.color(Ui.TEXT));
    text(c, name, (small ? 86 : 65) * u, (small ? 13 : 10) * u, u);
    if (small) return;
    p.setColor(ui.color(Ui.MUTED));
    text(c, sub, 78 * u, 7 * u, u);
  }
  private void text(Canvas c, String s, float y, float size, float u) {
    p.setTextSize(size);
    while (p.measureText(s) > 92 * u && size > 4 * u) p.setTextSize(size -= u * .5f);
    c.drawText(s, getWidth() / 2f, y, p);
  }
}
