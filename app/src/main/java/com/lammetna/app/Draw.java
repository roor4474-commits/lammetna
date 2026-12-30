package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;

/* shared pieces of the modern board look */
final class Draw {
  static int mix(int colour, int with, float t) {
    int out = 0xff000000;
    for (int k = 0; k < 24; k += 8) out |= (int) (((colour >> k) & 255) * (1 - t) + ((with >> k) & 255) * t) << k;
    return out;
  }
  /* a glossy pawn standing on (x, y); lift raises it above its shadow, squash flattens it on landing */
  static void pawn(Canvas c, Paint p, float x, float y, float s, int colour, float lift, float squash) {
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    p.setColor(0x44000000);
    float shadow = s * .3f * Math.max(.5f, 1 - lift / s);
    c.drawRoundRect(x - shadow, y + s * .2f, x + shadow, y + s * .42f, shadow, s * .11f, p);
    float base = y + s * .28f - lift, wide = s * .3f * (1 + squash), tall = 1 - squash;
    p.setColor(0xffffffff);
    c.drawRoundRect(x - wide - s * .05f, base - s * .2f * tall, x + wide + s * .05f, base + s * .1f, s * .15f, s * .15f, p);
    c.drawCircle(x, base - s * .42f * tall, s * .25f, p);
    p.setShader(new RadialGradient(x - s * .1f, base - s * .52f * tall, s * .55f, mix(colour, 0xffffff, .55f), mix(colour, 0, .18f), Shader.TileMode.CLAMP));
    c.drawRoundRect(x - wide, base - s * .16f * tall, x + wide, base + s * .06f, s * .11f, s * .11f, p);
    c.drawCircle(x, base - s * .42f * tall, s * .2f, p);
    p.setShader(null);
    p.setColor(0xccffffff);
    c.drawCircle(x - s * .07f, base - s * .5f * tall, s * .055f, p);
  }
  static float ease(float t) { return t * t * (3 - 2 * t); }
  static float clamp(float t) { return t < 0 ? 0 : t > 1 ? 1 : t; }
}
