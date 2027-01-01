package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/* the raised game button: a darker lip below, a soft gradient face and a shine on top */
final class Glossy extends Drawable {
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final int colour;
  private final float radius, lip;
  Glossy(int colour, float radius, float lip) { this.colour = colour; this.radius = radius; this.lip = lip; }
  static void paint(Canvas c, Paint p, int colour, float l, float t, float r, float b, float radius, float lip) {
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    p.setColor(Draw.mix(colour, 0xff000000, .28f));
    c.drawRoundRect(l, t + lip, r, b, radius, radius, p);
    p.setColor(0xffffffff);
    p.setShader(new LinearGradient(0, t, 0, b - lip, Draw.mix(colour, 0xffffffff, .20f), colour, Shader.TileMode.CLAMP));
    c.drawRoundRect(l, t, r, b - lip, radius, radius, p);
    p.setShader(null);
    /* a shine suits a button; on a large panel it reads as a grey box */
    if (b - t > radius * 4.5f) return;
    p.setColor(0x2effffff);
    c.drawRoundRect(l + radius * .45f, t + lip * .45f, r - radius * .45f, t + (b - t) * .30f, radius * .6f, radius * .6f, p);
  }
  @Override public void draw(Canvas c) {
    Rect b = getBounds();
    paint(c, p, colour, b.left, b.top, b.right, b.bottom, radius, lip);
  }
  @Override public void setAlpha(int a) { p.setAlpha(a); }
  @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
  @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
