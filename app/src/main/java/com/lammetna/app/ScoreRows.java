package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.TextView;

/* a score table as rows of avatar, name and points; the view text keeps the same facts */
final class ScoreRows extends TextView {
  private final Ui ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final String[] names, points;
  private ScoreRows(Ui ui, String text, String[] names, String[] points) {
    super(ui);
    this.ui = ui; this.names = names; this.points = points;
    setText(text);
  }
  /* null unless every line is "player: number" */
  static ScoreRows of(Ui ui, String text) {
    String[] lines = text.trim().split("\n"), names = new String[lines.length], points = new String[lines.length];
    for (int i = 0; i < lines.length; i++) {
      int at = lines[i].lastIndexOf(": ");
      if (at < 0) return null;
      names[i] = lines[i].substring(0, at);
      points[i] = lines[i].substring(at + 2);
      if (!points[i].matches("-?\\d+") || !(ui.store.players.contains(names[i]) || Ui.BOT.equals(names[i]))) return null;
    }
    return new ScoreRows(ui, text, names, points);
  }
  @Override protected void onMeasure(int w, int h) {
    setMeasuredDimension(MeasureSpec.getSize(w), ui.dp(52) * names.length);
  }
  @Override protected void onDraw(Canvas c) {
    p.setTypeface(Pic.bold(ui));
    float w = getWidth(), row = ui.dp(52), r = row * .38f;
    for (int i = 0; i < names.length; i++) {
      float mid = row * i + row / 2;
      p.setStyle(Paint.Style.FILL);
      p.setColor(ui.color(Ui.CARD));
      c.drawRoundRect(0, row * i + ui.dp(3), w, row * (i + 1) - ui.dp(3), row * .4f, row * .4f, p);
      Face.draw(c, p, w - r - ui.dp(8), mid, r, ui.faceOf(names[i]));
      p.setStyle(Paint.Style.FILL);
      p.setColor(ui.color(Ui.TEXT));
      p.setTextSize(ui.dp(18));
      p.setTextAlign(Paint.Align.RIGHT);
      c.drawText(names[i], w - 2 * r - ui.dp(20), mid + ui.dp(6), p);
      p.setTextAlign(Paint.Align.LEFT);
      p.setTextSize(ui.dp(22));
      c.drawText(points[i], ui.dp(22), mid + ui.dp(8), p);
    }
  }
}
