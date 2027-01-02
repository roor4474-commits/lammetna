package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.Button;

/* every drawn button of تحدي 30. The view text stays the plain label, for screen readers. */
final class Tile extends Button {
  /* ACTION: icon beside label. ANSWER: numbered chip. PICK: big icon over label, can be ticked. */
  static final int ACTION = 0, ANSWER = 1, PICK = 2, CELL = 3;
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final int kind, colour, number;
  private final String icon, label;
  private boolean on;

  Tile(Ui ui, int kind, String icon, String label, int colour, int number) {
    super(ui);
    this.ui = ui; this.kind = kind; this.icon = icon; this.label = label; this.colour = colour; this.number = number;
    setBackgroundColor(0);
  }
  Tile on(boolean value) { on = value; invalidate(); return this; }
  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    setMeasuredDimension(width, kind == PICK ? Math.min(ui.dp(140), Math.round(width * .78f)) : kind == ANSWER ? ui.dp(60) : kind == CELL ? ui.dp(66) : ui.dp(72));
  }
  private void words(Canvas c, float x, float y, float max, float size) {
    p.setTextSize(size);
    while (p.measureText(label) > max && size > ui.dp(9)) p.setTextSize(size -= 1);
    c.drawText(label, x, y, p);
  }
  @Override protected void onDraw(Canvas c) {
    float w = getWidth(), h = getHeight(), lip = ui.dp(5);
    p.setTypeface(Pic.bold(ui));
    p.setTextAlign(Paint.Align.CENTER);
    int face = on ? ui.color(Ui.ACCENT) : colour;
    boolean pale = face == ui.color(Ui.CARD);
    Glossy.paint(c, p, face, 0, 0, w, h, ui.dp(kind == CELL ? 12 : 18), lip);
    p.setStyle(Paint.Style.FILL);
    p.setColor(pale ? ui.color(Ui.TEXT) : 0xffffffff);
    if (kind == CELL) {
      words(c, w / 2, (h - lip) / 2 + ui.dp(6), w - ui.dp(8), ui.dp(18));
    } else if (kind == ANSWER) {
      float r = ui.dp(13), x = w - r - ui.dp(8), y = (h - lip) / 2;
      p.setColor(on ? 0xffffffff : ui.color(Ui.HEAD));
      c.drawCircle(x, y, r, p);
      p.setColor(on ? ui.color(Ui.ACCENT) : 0xffffffff);
      p.setTextSize(ui.dp(13));
      c.drawText(on ? "✓" : String.valueOf(number), x, y + ui.dp(5), p);
      p.setColor(pale ? ui.color(Ui.TEXT) : 0xffffffff);
      words(c, (w - 2 * r - ui.dp(12)) / 2, y + ui.dp(6), w - 2 * r - ui.dp(22), ui.dp(16));
    } else if (kind == PICK) {
      float size = h * .52f;
      Pic.draw(ui, c, icon, w / 2, h * .36f, size);
      words(c, w / 2, h * .82f, w * .9f, ui.dp(17));
      if (on) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(ui.dp(4));
        p.setColor(0xffffd54f);
        c.drawRoundRect(ui.dp(2), ui.dp(2), w - ui.dp(2), h - lip - ui.dp(2), ui.dp(16), ui.dp(16), p);
        p.setStyle(Paint.Style.FILL);
        Pic.draw(ui, c, "check", ui.dp(22), ui.dp(22), ui.dp(30));
      }
    } else {
      float size = ui.dp(34), mid = (h - lip) / 2, max = w - (icon == null ? ui.dp(16) : size + ui.dp(30));
      float text = ui.dp(19);
      p.setTextSize(text);
      while (p.measureText(label) > max && text > ui.dp(10)) p.setTextSize(text -= 1);
      float all = p.measureText(label) + (icon == null ? 0 : size + ui.dp(8));
      float left = (w - all) / 2;
      if (icon != null) Pic.draw(ui, c, icon, left + all - size / 2, mid, size);
      c.drawText("\u200F" + label, left + p.measureText(label) / 2, mid + ui.dp(7), p);
    }
  }
}
