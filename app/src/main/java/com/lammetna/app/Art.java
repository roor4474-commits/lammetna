package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

/* the game icons, drawn by hand so they look the same on every phone */
final class Art {
  private static final String[][] TINT = {
    {"mafia", "#3b2a6b"}, {"artist", "#c2557a"}, {"spy", "#1f7a5c"}, {"out", "#d98324"}, {"act", "#b02a50"}, {"echo", "#2167a8"},
    {"snake", "#3f8f4a"}, {"dots", "#0f8f9c"}, {"four", "#c83c3c"}, {"thirty", "#b08a14"}, {"guess", "#2e8b57"}, {"duel", "#5b4bb5"},
    {"timer", "#2a7f8f"}, {"truth", "#d9532c"}, {"likely", "#8a4bb0"}, {"mhaibes", "#a87508"}, {"ludo", "#4f6bd6"}};
  private Art() { }

  static int tint(String id) {
    for (String[] t : TINT) if (t[0].equals(id)) return 0xff000000 | Integer.parseInt(t[1].substring(1), 16);
    return 0xffa8506b;
  }
  static boolean has(String id) {
    for (String[] t : TINT) if (t[0].equals(id)) return true;
    return false;
  }

  /* a rounded tile of side s with its top left corner at x, y */
  static void tile(Canvas c, Paint p, String id, float x, float y, float s) {
    int colour = tint(id);
    p.setStyle(Paint.Style.FILL);
    p.setColor(0x22000000);
    c.drawRoundRect(x, y + s * .05f, x + s, y + s * 1.05f, s * .28f, s * .28f, p);
    p.setColor(colour);
    p.setShader(new LinearGradient(x, y, x + s, y + s, Draw.mix(colour, 0xffffff, .28f), Draw.mix(colour, 0, .12f), Shader.TileMode.CLAMP));
    c.drawRoundRect(x, y, x + s, y + s, s * .28f, s * .28f, p);
    p.setShader(null);
    c.save();
    c.translate(x, y);
    glyph(c, p, id, s / 100f, colour);
    c.restore();
  }

  private static void dot(Canvas c, Paint p, float u, float x, float y, float r, int colour) {
    p.setStyle(Paint.Style.FILL); p.setColor(colour); c.drawCircle(x * u, y * u, r * u, p);
  }
  private static void box(Canvas c, Paint p, float u, float l, float t, float r, float b, float round, int colour) {
    p.setStyle(Paint.Style.FILL); p.setColor(colour); c.drawRoundRect(l * u, t * u, r * u, b * u, round * u, round * u, p);
  }
  private static void line(Canvas c, Paint p, float u, float width, int colour, float... xy) {
    p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(width * u); p.setColor(colour);
    for (int i = 0; i + 3 < xy.length; i += 2) c.drawLine(xy[i] * u, xy[i + 1] * u, xy[i + 2] * u, xy[i + 3] * u, p);
    p.setStyle(Paint.Style.FILL);
  }
  private static void arc(Canvas c, Paint p, float u, float cx, float cy, float r, float from, float sweep, float width, int colour) {
    p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(width * u); p.setColor(colour);
    c.drawArc((cx - r) * u, (cy - r) * u, (cx + r) * u, (cy + r) * u, from, sweep, false, p);
    p.setStyle(Paint.Style.FILL);
  }
  private static void shape(Canvas c, Paint p, float u, int colour, float... xy) {
    Path path = new Path();
    path.moveTo(xy[0] * u, xy[1] * u);
    for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i] * u, xy[i + 1] * u);
    path.close();
    p.setStyle(Paint.Style.FILL); p.setColor(colour); c.drawPath(path, p);
  }

  /* white drawing on a 100x100 field; base is the tile colour, used for cut outs */
  static void glyph(Canvas c, Paint p, String id, float u, int base) {
    int w = 0xffffffff, gold = 0xffffd54f;
    switch (id) {
      case "mafia":  /* fedora and mask */
        shape(c, p, u, w, 30, 46, 36, 22, 50, 27, 64, 22, 70, 46);
        box(c, p, u, 18, 44, 82, 52, 4, w);
        box(c, p, u, 31, 39, 69, 45, 1, gold);
        box(c, p, u, 28, 60, 72, 76, 8, w);
        dot(c, p, u, 40, 68, 5, base); dot(c, p, u, 60, 68, 5, base);
        break;
      case "artist":  /* palette */
        dot(c, p, u, 50, 50, 32, w);
        dot(c, p, u, 64, 66, 9, base);
        dot(c, p, u, 37, 38, 6, 0xffe5484d); dot(c, p, u, 54, 31, 6, 0xfff2b705); dot(c, p, u, 68, 42, 6, 0xff3b82f6); dot(c, p, u, 33, 58, 6, 0xff22a559);
        break;
      case "spy":  /* magnifier */
        arc(c, p, u, 44, 43, 21, 0, 360, 9, w);
        line(c, p, u, 12, w, 60, 59, 76, 76);
        dot(c, p, u, 37, 36, 5, gold);
        break;
      case "out":  /* speech bubble with a question */
        box(c, p, u, 18, 20, 82, 68, 18, w);
        shape(c, p, u, w, 32, 64, 30, 84, 50, 66);
        arc(c, p, u, 50, 37, 9, 180, 230, 7, base);
        line(c, p, u, 7, base, 54, 45, 50, 49, 50, 52);
        dot(c, p, u, 50, 61, 4, base);
        break;
      case "act":  /* theatre mask */
        box(c, p, u, 25, 20, 75, 78, 25, w);
        arc(c, p, u, 39, 43, 6, 180, 180, 5, base); arc(c, p, u, 61, 43, 6, 180, 180, 5, base);
        arc(c, p, u, 50, 53, 14, 20, 140, 6, base);
        break;
      case "echo":
        dot(c, p, u, 30, 70, 9, w);
        arc(c, p, u, 30, 70, 22, 270, 90, 7, w); arc(c, p, u, 30, 70, 36, 270, 90, 7, w); arc(c, p, u, 30, 70, 50, 270, 90, 7, gold);
        break;
      case "snake":
        arc(c, p, u, 40, 40, 14, 90, 270, 11, w); arc(c, p, u, 40, 68, 14, 270, 180, 11, w);
        line(c, p, u, 11, w, 40, 82, 24, 82);
        line(c, p, u, 11, w, 54, 40, 64, 30);
        dot(c, p, u, 68, 27, 10, w); dot(c, p, u, 70, 24, 3, base);
        line(c, p, u, 3, gold, 76, 30, 85, 34);
        break;
      case "dots":
        box(c, p, u, 28, 28, 50, 50, 2, gold);
        line(c, p, u, 5, w, 28, 28, 72, 28, 72, 50, 28, 50, 28, 28);
        line(c, p, u, 5, w, 50, 28, 50, 72);
        for (int i = 0; i < 9; i++) dot(c, p, u, 28 + i % 3 * 22, 28 + i / 3 * 22, 6, w);
        break;
      case "four":
        for (int i = 0; i < 16; i++) {
          int col = i % 4, row = i / 4;
          dot(c, p, u, 23 + col * 18, 23 + row * 18, 7.5f, col + row == 3 ? gold : w);
        }
        break;
      case "thirty":  /* star */
        shape(c, p, u, w, 50, 14, 60, 39, 87, 41, 66, 58, 73, 84, 50, 70, 27, 84, 34, 58, 13, 41, 40, 39);
        dot(c, p, u, 50, 53, 9, gold);
        break;
      case "guess":  /* football */
        dot(c, p, u, 50, 50, 33, w);
        shape(c, p, u, base, 50, 38, 62, 47, 57, 61, 43, 61, 38, 47);
        line(c, p, u, 4, base, 50, 38, 50, 19); line(c, p, u, 4, base, 62, 47, 80, 41); line(c, p, u, 4, base, 57, 61, 68, 76);
        line(c, p, u, 4, base, 43, 61, 32, 76); line(c, p, u, 4, base, 38, 47, 20, 41);
        break;
      case "duel":  /* two cards */
        shape(c, p, u, gold, 17, 30, 45, 21, 59, 69, 31, 78);
        shape(c, p, u, w, 41, 22, 70, 27, 61, 80, 32, 75);
        dot(c, p, u, 52, 44, 8, base); box(c, p, u, 41, 56, 61, 68, 7, base);
        break;
      case "timer":
        arc(c, p, u, 50, 56, 28, 0, 360, 8, w);
        box(c, p, u, 43, 13, 57, 23, 3, w);
        line(c, p, u, 7, gold, 50, 56, 50, 38); line(c, p, u, 7, w, 50, 56, 64, 56);
        break;
      case "truth":  /* flame */
        shape(c, p, u, w, 52, 12, 66, 34, 76, 56, 70, 76, 50, 85, 30, 76, 24, 58, 34, 38, 40, 50, 46, 30);
        shape(c, p, u, gold, 50, 48, 62, 66, 58, 79, 50, 82, 41, 78, 38, 66);
        break;
      case "likely":  /* eyes */
        box(c, p, u, 17, 32, 47, 70, 15, w); box(c, p, u, 53, 32, 83, 70, 15, w);
        dot(c, p, u, 36, 54, 8, base); dot(c, p, u, 72, 54, 8, base);
        break;
      case "mhaibes":  /* ring */
        arc(c, p, u, 50, 61, 22, 0, 360, 10, w);
        shape(c, p, u, gold, 38, 30, 44, 18, 56, 18, 62, 30, 50, 43);
        break;
      case "ludo":  /* die */
        box(c, p, u, 22, 22, 78, 78, 14, w);
        for (float[] d : new float[][]{{35, 35}, {65, 35}, {50, 50}, {35, 65}, {65, 65}}) dot(c, p, u, d[0], d[1], 6, base);
        break;
      default:
        dot(c, p, u, 50, 50, 20, w);
    }
  }
}
