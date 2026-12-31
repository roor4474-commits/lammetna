package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

/* one-shot cinematic layers: stage curtain, nightfall and fireworks */
final class Overlay extends View {
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final String kind, icon, title;
  private final long start = System.currentTimeMillis();
  Overlay(Context c, String kind, String icon, String title) { super(c); this.kind = kind; this.icon = icon; this.title = title; }
  private int length() { return kind.equals("curtain") ? 1000 : kind.equals("night") ? 1700 : 4500; }
  private long age() { return System.currentTimeMillis() - start; }

  @Override public boolean onTouchEvent(MotionEvent e) { return !kind.equals("fireworks") && age() < length() - 500; }
  @Override protected void onDraw(Canvas c) {
    long t = age();
    if (t >= length()) return;
    float w = getWidth(), h = getHeight(), u = w / 100f;
    p.setStyle(Paint.Style.FILL);
    p.setTextAlign(Paint.Align.CENTER);
    if (kind.equals("curtain")) curtain(c, t, w, h, u);
    else if (kind.equals("night")) night(c, t, w, h, u);
    else fireworks(c, t, w, h, u);
    postInvalidateOnAnimation();
  }
  private void curtain(Canvas c, long t, float w, float h, float u) {
    float open = Math.max(0, Math.min(1, (t - 350) / 600f));
    open = open * open * (3 - 2 * open);
    float half = w / 2 * (1 - open) + 6 * u * (1 - open);
    for (int side = 0; side < 2; side++)
      for (int i = 0; i < 6; i++) {
        float a = half * i / 6, b = half * (i + 1) / 6;
        p.setColor(i % 2 == 0 ? 0xffa3213f : 0xff801a31);
        if (side == 0) c.drawRect(a, 0, b + 1, h, p); else c.drawRect(w - b - 1, 0, w - a, h, p);
      }
    if (t < 480) {
      p.setColor(0xfff2c94c);
      c.drawCircle(w / 2, h * .42f, 17 * u, p);
      p.setColor(0xfffffdf8);
      c.drawCircle(w / 2, h * .42f, 15 * u, p);
      Art.tile(c, p, icon, w / 2 - 11 * u, h * .42f - 11 * u, 22 * u);
      p.setTextAlign(Paint.Align.CENTER);
      p.setTextSize(10 * u);
      p.setColor(0xfffff3d6);
      c.drawText(title, w / 2, h * .42f + 32 * u, p);
    }
  }
  private void night(Canvas c, long t, float w, float h, float u) {
    float x = t / 1700f, dark = x < .35f ? x / .35f : x < .7f ? 1 : (1 - x) / .3f;
    dark = Math.max(0, Math.min(1, dark));
    p.setColor(((int) (245 * dark) << 24) | 0x0b0820);
    c.drawRect(0, 0, w, h, p);
    float y = h * .15f + Math.min(1, x / .6f) * h * .22f;
    p.setColor(((int) (255 * dark) << 24) | 0xf6e7a8);
    c.drawCircle(w / 2, y, 14 * u, p);
    p.setColor(((int) (255 * dark) << 24) | 0x0b0820);
    c.drawCircle(w / 2 - 6 * u, y - 3 * u, 12 * u, p);
    p.setColor(((int) (255 * dark) << 24) | 0xffffff);
    for (int i = 0; i < 40; i++) c.drawCircle((i * 397 % 100) * u, (i * 211 % 100) / 100f * h, (.3f + i % 3 * .2f) * u, p);
    p.setTextSize(9 * u);
    c.drawText(title, w / 2, h * .55f, p);
  }
  private void fireworks(Canvas c, long t, float w, float h, float u) {
    int[] colours = {0xef7f72, 0xf2c94c, 0x3fa796, 0x9b8ac4, 0x5aa9e6, 0xf472b6};
    for (int k = 0; k < 9; k++) {
      float age = (t - k * 520) / 1100f;
      if (age < 0 || age > 1) continue;
      float x = (15 + k * 31 % 70) * u, y = h * (.1f + (k * 17 % 30) / 100f), r = (float) Math.sqrt(age) * 24 * u;
      p.setColor(((int) (255 * (1 - age)) << 24) | colours[k % 6]);
      for (int i = 0; i < 22; i++) {
        double a = i * Math.PI * 2 / 22;
        float d = i % 2 == 0 ? r : r * .62f;
        c.drawCircle(x + (float) Math.cos(a) * d, y + (float) Math.sin(a) * d + age * age * 9 * u, 1.1f * u * (1 - age * .6f), p);
      }
    }
  }
}
