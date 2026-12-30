package com.lammetna.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import java.util.function.Consumer;

/* the still part of a board, painted once and then just copied on every frame */
final class Layer {
  private Bitmap bitmap;
  private int size;
  void draw(Canvas c, int width, Consumer<Canvas> paint) {
    if (width <= 0) return;
    if (bitmap == null || size != width) {
      size = width;
      bitmap = Bitmap.createBitmap(width, width, Bitmap.Config.ARGB_8888);
      paint.accept(new Canvas(bitmap));
    }
    c.drawBitmap(bitmap, 0, 0, null);
  }
}
