package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/* the five rounds of تحدي 30 as a trail, the current one lit */
final class Rounds extends View {
  static final String[] ICON = {"brain", "hammer", "bell", "fire", "puzzle"};
  static final String[] NAME = {"ماذا تعرف", "المزاد", "الجرس", "المستحيل", "التعويض"};
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final int now;
  Rounds(Ui ui, int now) { super(ui); this.ui = ui; this.now = now; }
  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    setMeasuredDimension(width, Math.round(width * .19f));
  }
  @Override protected void onDraw(Canvas c) {
    float u = getWidth() / 100f;
    p.setTypeface(Pic.bold(ui));
    p.setTextAlign(Paint.Align.CENTER);
    p.setStyle(Paint.Style.FILL);
    p.setColor(ui.color(Ui.CARD));
    c.drawRoundRect(8 * u, 5.4f * u, 92 * u, 6.8f * u, u, u, p);
    for (int i = 0; i < 5; i++) {
      float x = (90 - i * 20) * u, y = 6.2f * u, r = (i == now ? 6 : 4.8f) * u;
      p.setColor(i == now ? 0xffffc83d : i < now ? ui.color(Ui.ACCENT) : ui.color(Ui.CARD));
      c.drawCircle(x, y, r, p);
      Pic.draw(ui, c, i < now ? "check" : ICON[i], x, y, r * 1.35f);
      p.setColor(ui.color(i == now ? Ui.TEXT : Ui.MUTED));
      p.setTextSize((i == now ? 3.6f : 3.1f) * u);
      c.drawText(NAME[i], x, 17 * u, p);
    }
  }
}
