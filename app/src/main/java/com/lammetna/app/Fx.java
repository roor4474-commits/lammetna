package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

/* a painted, animated world behind every game; positions come from the clock so redraws don't jump */
final class Fx extends View {
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private String scene = "home", theme = "pastel";
  private int base;
  private LinearGradient glow;
  private String glowKey = "";
  private final Path path = new Path();
  private float w, h, u;
  private long now;
  Fx(Context c) { super(c); }
  void set(String scene, int base, String theme) {
    if (scene.equals(this.scene) && base == this.base && theme.equals(this.theme)) return;
    this.scene = scene; this.base = base; this.theme = theme;
    invalidate();
  }

  static String[] style(String scene) {
    switch (scene) {
      case "mafia": return new String[]{"#3b2a6b", "✦", "·", "✦"};
      case "spy": return new String[]{"#1f7a5c", "◎", "🔍", "·"};
      case "out": return new String[]{"#d98324", "?", "؟", "🤷"};
      case "act": return new String[]{"#b02a50", "🎭", "★", "👏"};
      case "echo": return new String[]{"#2167a8", "◌", "📡", "○"};
      case "thirty": return new String[]{"#c9a227", "★", "✦", "✦"};
      case "timer": return new String[]{"#2a7f8f", "⌛", "★", "·"};
      case "duel": case "guess": return new String[]{"#2e8b57", "⚽", "★", "·"};
      case "truth": return new String[]{"#d9532c", "🔥", "✦", "·"};
      case "likely": return new String[]{"#8a4bb0", "👀", "👆", "😂"};
      case "mhaibes": return new String[]{"#b8860b", "💍", "✨", "·"};
      case "snake": return new String[]{"#3f8f4a", "🍃", "🌿", "🍃"};
      case "dots": return new String[]{"#0f8f9c", "▢", "•", "▣"};
      case "four": return new String[]{"#c83c3c", "●", "○", "●"};
      case "ludo": return new String[]{"#4f6bd6", "🎲", "★", "♟"};
      case "artist": return new String[]{"#c2557a", "🎨", "●", "🖌️"};
      default: return new String[]{"#d8796a", "●", "✦", "○"};
    }
  }
  private static int alpha(int colour, int a) { return (colour & 0x00ffffff) | (a << 24); }
  private void fill(int colour) { p.setStyle(Paint.Style.FILL); p.setColor(colour); }
  private void stroke(int colour, float width) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(width); p.setColor(colour); }
  private float wave(int period, float shift) { return (float) Math.sin((now % period) / (double) period * Math.PI * 2 + shift); }
  private void shape(Canvas c, int colour, float... xy) {
    path.rewind();
    path.moveTo(xy[0], xy[1]);
    for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i], xy[i + 1]);
    path.close();
    fill(colour);
    c.drawPath(path, p);
  }

  @Override protected void onDraw(Canvas c) {
    String[] s = style(scene);
    int colour = Color.parseColor(s[0]);
    w = getWidth(); h = getHeight(); u = w / 100f; now = System.currentTimeMillis();
    p.setShader(null);
    fill(base);
    c.drawRect(0, 0, w, h, p);
    if (!Theme.dark(theme)) {
      for (int i = 0; i < 3; i++) {
        fill(alpha(0xff4f8f3a, 38 - i * 8));
        c.drawCircle(-6 * u + i * 9 * u, h - (6 - i * 2) * u, (20 - i * 5) * u, p);
        c.drawCircle(w + 6 * u - i * 9 * u, h - (2 + i * 3) * u, (17 - i * 4) * u, p);
      }
    }
    String key = colour + " " + h;
    if (!key.equals(glowKey)) {
      glowKey = key;
      glow = new LinearGradient(0, 0, 0, h * .55f, alpha(colour, 0x48), alpha(colour, 0), Shader.TileMode.CLAMP);
    }
    p.setShader(glow);
    c.drawRect(0, 0, w, h * .55f, p);
    p.setShader(null);
    switch (scene) {
      case "mafia": city(c); break;
      case "spy": dossier(c, colour); break;
      case "thirty": studio(c, colour); break;
      case "snake": jungle(c); break;
      case "truth": flames(c); break;
      case "ludo": case "dots": case "four": checkers(c, colour); break;
      case "mhaibes": tea(c); break;
      case "act": curtainTop(c); break;
      case "echo": rings(c, colour); break;
      case "artist": splashes(c); break;
      default: break;
    }
    if (theme.equals("gahwa") && !scene.equals("mafia")) { shanasheel(c); if (!scene.equals("mhaibes")) tea(c); }
    if (theme.equals("ramadan")) lanterns(c);
    /* scenes with nothing moving are drawn once and cost nothing afterwards */
    boolean still = !theme.equals("gahwa") && !theme.equals("ramadan")
        && java.util.Arrays.asList("home", "ludo", "dots", "four", "act", "artist", "out", "likely", "snake").contains(scene);
    if (!still) postInvalidateDelayed(40);
  }
  /* moon, stars and a sleeping city with lights going on and off */
  private void city(Canvas c) {
    float mx = 80 * u, my = 24 * u;
    for (int i = 3; i > 0; i--) { fill(alpha(0xfff6e7a8, 22)); c.drawCircle(mx, my, (9 + i * 3 + wave(4000, i)) * u, p); }
    float[] moon = new float[52];
    for (int i = 0; i < 13; i++) {
      double o = -Math.PI / 2 + i * Math.PI / 12, in = Math.PI / 2 - i * Math.PI / 12;
      moon[i * 2] = mx + (float) Math.cos(o) * 9 * u; moon[i * 2 + 1] = my + (float) Math.sin(o) * 9 * u;
      moon[26 + i * 2] = mx + (float) Math.cos(in) * 3.5f * u; moon[27 + i * 2] = my + (float) Math.sin(in) * 9 * u;
    }
    shape(c, 0xeef6e7a8, moon);
    for (int i = 0; i < 26; i++) {
      fill(alpha(0xfff6e7a8, (int) (70 + 60 * wave(1500 + i * 90, i))));
      c.drawCircle((i * 397 % 100) * u, (i * 211 % 90) * u, .45f * u, p);
    }
    for (int i = 0; i < 8; i++) {
      float x = i * 13 * u - 2 * u, top = h - (18 + i * 53 % 31) * u;
      fill(0x99150f2c);
      c.drawRect(x, top, x + 12 * u, h, p);
      for (int k = 0; k < 10; k++) {
        float wx = x + 2 * u + (k % 2) * 5 * u, wy = top + 3 * u + (k / 2) * 6 * u;
        boolean lit = ((now / 2600 + i * 7 + k * 13) % 5) < 2;
        fill(lit ? 0xaaffd86b : 0x33ffffff);
        c.drawRect(wx, wy, wx + 3 * u, wy + 3.5f * u, p);
      }
    }
  }
  /* secret file: ruled paper, rotated stamps and a searching lens */
  private void dossier(Canvas c, int colour) {
    stroke(alpha(colour, 0x22), .3f * u);
    for (float y = 30 * u; y < h; y += 9 * u) c.drawLine(4 * u, y, w - 4 * u, y, p);
    String[] words = {"سري للغاية", "ممنوع الاطلاع", "ملف رقم ٧"};
    for (int i = 0; i < 3; i++) {
      float x = (i == 1 ? 8 : 52) * u, y = h * (.28f + i * .27f);
      c.save();
      c.rotate(i == 1 ? 14 : -12, x, y);
      stroke(0x55b3261e, .9f * u);
      c.drawRoundRect(x - 2 * u, y - 8 * u, x + 40 * u, y + 3 * u, 2 * u, 2 * u, p);
      fill(0x55b3261e); p.setTextSize(6 * u);
      c.drawText(words[i], x, y, p);
      c.restore();
    }
    float lx = (50 + 36 * wave(9000, 0)) * u, ly = h * .5f + wave(5300, 1) * h * .3f;
    stroke(alpha(colour, 0x77), 2 * u);
    c.drawCircle(lx, ly, 11 * u, p);
    c.drawLine(lx + 8 * u, ly + 8 * u, lx + 17 * u, ly + 17 * u, p);
  }
  /* quiz show: swinging spotlights and marquee bulbs */
  private void studio(Canvas c, int colour) {
    for (int i = 0; i < 2; i++) {
      float from = i == 0 ? 8 * u : w - 8 * u, to = w / 2 + wave(3800, i * 3) * 45 * u;
      shape(c, 0x2affe9a0, from, 0, to - 22 * u, h * .8f, to + 22 * u, h * .8f);
    }
    for (int i = 0; i < 21; i++) {
      boolean on = (now / 300 + i) % 3 == 0;
      fill(on ? 0xeeffd54a : alpha(colour, 0x55));
      c.drawCircle(i * 5 * u, 1.6f * u, 1.3f * u, p);
      c.drawCircle(i * 5 * u, h - 1.6f * u, 1.3f * u, p);
    }
    shape(c, 0x33c9a227, 10 * u, h, 25 * u, h - 14 * u, 75 * u, h - 14 * u, 90 * u, h);
  }
  private void jungle(Canvas c) {
    for (int i = 0; i < 9; i++) {
      float x = i * 12.5f * u, len = (12 + i * 37 % 22) * u, sway = wave(3000 + i * 200, i) * 3 * u;
      stroke(0x883f8f4a, .8f * u);
      c.drawLine(x, 0, x + sway, len, p);
      for (int k = 1; k <= 4; k++) { fill(0x885aa95f); c.drawCircle(x + sway * k / 4 + (k % 2 == 0 ? 2 : -2) * u, len * k / 4, 2.2f * u, p); }
    }
    for (int i = 0; i < 12; i++) { fill(0x553f8f4a); c.drawCircle(i * 9 * u, h + wave(4000, i) * u, (7 + i % 3 * 3) * u, p); }
  }
  private void flames(Canvas c) {
    for (int i = 0; i < 14; i++) {
      float x = i * 8 * u - 4 * u, top = h - (16 + 8 * wave(700 + i * 90, i)) * u;
      shape(c, 0x55e8542c, x, h, x + 6 * u, top, x + 12 * u, h);
      shape(c, 0x66ffb02e, x + 3 * u, h, x + 6 * u, top + 8 * u, x + 9 * u, h);
    }
  }
  private void checkers(Canvas c, int colour) {
    float cell = 12.5f * u;
    for (int r = 0; r < 2; r++)
      for (int i = 0; i < 8; i++) {
        fill(alpha(colour, (i + r) % 2 == 0 ? 0x44 : 0x18));
        c.drawRect(i * cell, h - (r + 1) * cell, (i + 1) * cell, h - r * cell, p);
      }
  }
  /* coffee-house table: tea glasses with rising steam */
  private void tea(Canvas c) {
    fill(0x558c5a2b);
    c.drawRect(0, h - 5 * u, w, h, p);
    for (int i = 0; i < 4; i++) {
      float x = (14 + i * 24) * u, b = h - 5 * u;
      fill(0x66ffffff); c.drawCircle(x, b, 5.6f * u, p);
      shape(c, 0x99b3471d, x - 3.4f * u, b - 1 * u, x - 2 * u, b - 6 * u, x + 2 * u, b - 6 * u, x + 3.4f * u, b - 1 * u);
      shape(c, 0x55ffffff, x - 2 * u, b - 6 * u, x - 3.4f * u, b - 12 * u, x + 3.4f * u, b - 12 * u, x + 2 * u, b - 6 * u);
      for (int k = 0; k < 5; k++) {
        float t = ((now % 2600) / 2600f + k / 5f + i * .3f) % 1f;
        fill(alpha(0xffffffff, (int) (90 * (1 - t))));
        c.drawCircle(x + (float) Math.sin(t * 9 + i) * 1.8f * u, b - 13 * u - t * 14 * u, (.8f + t * 1.4f) * u, p);
      }
    }
  }
  private void shanasheel(Canvas c) {
    for (int i = 0; i < 6; i++) {
      float x = i * 17 * u, y = 2 * u;
      fill(0x3a8c4a22);
      c.drawRect(x + u, y + 7 * u, x + 15 * u, y + 17 * u, p);
      c.drawCircle(x + 8 * u, y + 7 * u, 7 * u, p);
      stroke(0x668c4a22, .4f * u);
      for (int k = 0; k <= 4; k++) {
        c.drawLine(x + (1 + k * 3.5f) * u, y + 7 * u, x + (1 + k * 3.5f) * u, y + 17 * u, p);
        c.drawLine(x + u, y + (7 + k * 2.5f) * u, x + 15 * u, y + (7 + k * 2.5f) * u, p);
      }
    }
  }
  private void lanterns(Canvas c) {
    String[] colours = {"#f2b84b", "#e8786b", "#4fc3a1", "#b48cff", "#f2b84b"};
    for (int i = 0; i < 5; i++) {
      float x = (8 + i * 21) * u, len = (9 + i * 29 % 17) * u, sway = wave(3200 + i * 170, i) * 2.5f * u, cx = x + sway;
      stroke(0x88f2d58a, .35f * u);
      c.drawLine(x, 0, cx, len, p);
      int col = Color.parseColor(colours[i]);
      fill(alpha(col, 0x30)); c.drawCircle(cx, len + 6 * u, (8 + wave(1300, i)) * u, p);
      shape(c, alpha(col, 0xdd), cx - 2 * u, len, cx + 2 * u, len, cx + 4 * u, len + 4 * u, cx + 2.5f * u, len + 11 * u, cx - 2.5f * u, len + 11 * u, cx - 4 * u, len + 4 * u);
      fill(0xccfff3c0); c.drawCircle(cx, len + 6 * u, 1.7f * u, p);
    }
  }
  private void curtainTop(Canvas c) {
    for (int i = 0; i < 9; i++) { fill(i % 2 == 0 ? 0x88a3213f : 0x88801a31); c.drawCircle(i * 12.5f * u, -2 * u, 9 * u, p); }
  }
  private void rings(Canvas c, int colour) {
    for (int i = 0; i < 4; i++) {
      float t = ((now % 3200) / 3200f + i / 4f) % 1f;
      stroke(alpha(colour, (int) (90 * (1 - t))), .8f * u);
      c.drawCircle(w / 2, h * .22f, w * .8f * t, p);
    }
  }
  private void splashes(Canvas c) {
    int[] colours = {0xffe5484d, 0xff3b82f6, 0xfff2b705, 0xff22a559, 0xffa855f7};
    for (int i = 0; i < 7; i++) {
      float x = (i % 2 == 0 ? 4 + i : 96 - i) * u, y = h * (i + .5f) / 7;
      fill(alpha(colours[i % 5], 0x40));
      c.drawCircle(x, y, 8 * u, p);
      for (int k = 0; k < 7; k++) c.drawCircle(x + (float) Math.cos(k * 1.7 + i) * 11 * u, y + (float) Math.sin(k * 1.7 + i) * 11 * u, (1 + k % 3) * u, p);
    }
  }
}
