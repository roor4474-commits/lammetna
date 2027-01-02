package com.lammetna.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/* the 3D pictures and the Arabic font shipped in assets (see assets/CREDITS.txt) */
final class Pic {
  private static final Map<String, Bitmap> cache = new HashMap<>();
  private static final Paint smooth = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
  private static final RectF to = new RectF();
  private static Typeface bold, regular;

  static Bitmap get(Context c, String name) {
    Bitmap b = cache.get(name);
    if (b == null) {
      try (InputStream in = c.getAssets().open("e/" + name + (name.startsWith("r_") ? ".webp" : ".png"))) {
        b = BitmapFactory.decodeStream(in);
        cache.put(name, b);
      } catch (Exception ignored) { }
    }
    return b;
  }
  /* centred on x, y */
  static void draw(Context c, Canvas canvas, String name, float x, float y, float size) {
    Bitmap b = get(c, name);
    if (b == null) return;
    to.set(x - size / 2, y - size / 2, x + size / 2, y + size / 2);
    canvas.drawBitmap(b, null, to, smooth);
  }
  private static Typeface weight(Context c, int w) {
    try { return new Typeface.Builder(c.getAssets(), "cairo.ttf").setFontVariationSettings("'wght' " + w).build(); }
    catch (Exception e) { return Typeface.DEFAULT_BOLD; }
  }
  static Typeface bold(Context c) { if (bold == null) bold = weight(c, 800); return bold; }
  static Typeface regular(Context c) { if (regular == null) regular = weight(c, 600); return regular; }
}
