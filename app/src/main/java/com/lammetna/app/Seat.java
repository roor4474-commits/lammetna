package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.Button;

/* a player to pick: the face with the name under it, used wherever a game asks "who?" */
final class Seat extends Button {
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final String name;
  private final int look;
  private final boolean on;

  Seat(Ui ui, String name, int look, boolean on) {
    super(ui);
    this.ui = ui; this.name = name; this.look = look; this.on = on;
  }
  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    setMeasuredDimension(width, Math.min(ui.dp(132), Math.round(width * .92f)));
  }
  @Override protected void onDraw(Canvas c) {
    p.setTypeface(Pic.bold(ui));
    float w = getWidth(), h = getHeight(), r = Math.min(w, h) * .27f;
    Face.draw(c, p, w / 2, h * .39f, r, look);
    p.setStyle(Paint.Style.FILL);
    p.setTextAlign(Paint.Align.CENTER);
    p.setColor(on ? 0xffffffff : ui.color(Ui.TEXT));
    float size = h * .15f;
    p.setTextSize(size);
    while (p.measureText(name) > w * .9f && size > h * .08f) p.setTextSize(size -= h * .01f);
    c.drawText(name, w / 2, h * .88f, p);
  }
}
