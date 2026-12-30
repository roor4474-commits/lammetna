package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

/* animated backdrop, different for every game; positions come from the clock so redraws don't jump */
final class Fx extends View {
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final String scene;
  private final int base;
  Fx(Context c, String scene, int base) { super(c); this.scene = scene; this.base = base; }

  static String[] style(String scene) {
    switch (scene) {
      case "mafia": return new String[]{"#3b2a6b", "🌙", "✦", "🔪"};
      case "spy": return new String[]{"#1f7a5c", "🕵", "◎", "🔍"};
      case "out": return new String[]{"#d98324", "?", "؟", "🤷"};
      case "act": return new String[]{"#b02a50", "🎭", "★", "👏"};
      case "echo": return new String[]{"#2167a8", "◌", "📡", "○"};
      case "thirty": return new String[]{"#c9a227", "★", "⏱", "✦"};
      case "truth": return new String[]{"#d9532c", "🔥", "✦", "🔥"};
      case "likely": return new String[]{"#8a4bb0", "👀", "👆", "😂"};
      case "mhaibes": return new String[]{"#b8860b", "💍", "✨", "✊"};
      case "snake": return new String[]{"#3f8f4a", "🍃", "🌿", "🐍"};
      case "dots": return new String[]{"#0f8f9c", "▢", "•", "▣"};
      case "four": return new String[]{"#c83c3c", "●", "○", "●"};
      case "ludo": return new String[]{"#4f6bd6", "🎲", "★", "♟"};
      default: return new String[]{"#d8796a", "●", "✦", "○"};
    }
  }
  @Override protected void onDraw(Canvas c) {
    String[] s = style(scene);
    int colour = Color.parseColor(s[0]), w = getWidth(), h = getHeight();
    p.setShader(null);
    p.setColor(base);
    c.drawRect(0, 0, w, h, p);
    p.setShader(new LinearGradient(0, 0, 0, h * .55f, (colour & 0x00ffffff) | 0x70000000, colour & 0x00ffffff, Shader.TileMode.CLAMP));
    c.drawRect(0, 0, w, h * .55f, p);
    p.setShader(null);
    long now = System.currentTimeMillis();
    if (scene.equals("spy") || scene.equals("echo")) {
      /* radar / echo rings */
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(w * .008f);
      for (int i = 0; i < 4; i++) {
        float t = ((now % 3200) / 3200f + i / 4f) % 1f;
        p.setColor((colour & 0x00ffffff) | ((int) (90 * (1 - t)) << 24));
        c.drawCircle(w / 2f, h * .22f, w * .8f * t, p);
      }
      p.setStyle(Paint.Style.FILL);
    }
    for (int i = 0; i < 18; i++) {
      float speed = 9000 + (i * 977) % 7000;
      float t = ((now % (long) speed) / speed + (i * .137f)) % 1f;
      boolean rising = scene.equals("truth") || scene.equals("thirty") || scene.equals("act");
      float x = (i * 211 % 100) / 100f * w + (float) Math.sin(t * 6.28f + i) * w * .04f;
      float y = (rising ? 1 - t : t) * (h + 80) - 40;
      p.setTextSize(w * (.035f + (i % 4) * .012f));
      p.setColor((colour & 0x00ffffff) | 0x55000000);
      c.drawText(s[1 + i % 3], x, y, p);
    }
    postInvalidateDelayed(40);
  }
}
