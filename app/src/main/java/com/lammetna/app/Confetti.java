package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

/* falls once over the winner screen and lets touches through */
final class Confetti extends View {
  private static final String[] C = {"#ef7f72", "#e9a23b", "#3fa796", "#9b8ac4", "#f2c94c", "#5aa9e6"};
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final long start = System.currentTimeMillis();
  Confetti(Context c) { super(c); }
  @Override protected void onDraw(Canvas c) {
    float t = (System.currentTimeMillis() - start) / 1000f;
    if (t > 4) return;
    int w = getWidth(), h = getHeight();
    for (int i = 0; i < 130; i++) {
      float x = (i * 73 % 101) / 101f * w + (float) Math.sin(t * 3 + i) * 30;
      float y = -(i * 37 % 97) / 97f * h * .7f + t * h * (.35f + (i % 5) * .07f);
      p.setColor(Color.parseColor(C[i % C.length]));
      float r = w * .012f;
      if (i % 2 == 0) c.drawCircle(x, y, r, p);
      else c.drawRect(x, y, x + r * 2.2f, y + r * (1 + (float) Math.abs(Math.sin(t * 8 + i))), p);
    }
    postInvalidateOnAnimation();
  }
}
