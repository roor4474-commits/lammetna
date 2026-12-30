package com.lammetna.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import java.util.function.IntConsumer;

/* a die that tumbles, bounces and settles, with its own rattle */
final class DieView extends View {
  int value;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private long started;
  private boolean rolling;
  private static final int FRAMES = 12, TICK = 62;
  private static final int[][][] PIPS = {{{1,1}}, {{0,0},{2,2}}, {{0,0},{1,1},{2,2}}, {{0,0},{2,0},{0,2},{2,2}}, {{0,0},{2,0},{1,1},{0,2},{2,2}}, {{0,0},{2,0},{0,1},{2,1},{0,2},{2,2}}};
  private Runnable onTap;
  DieView(Context c, int value) { super(c); this.value = value; }
  void onTap(Runnable r) { onTap = r; }

  void roll(int result, Sound sound, IntConsumer done) {
    rolling = true;
    started = System.currentTimeMillis();
    sound.dice();
    final int[] frame = {0};
    new Runnable() {
      @Override public void run() {
        if (!isAttachedToWindow()) return;
        if (++frame[0] < FRAMES) { value = 1 + Logic.R.nextInt(6); invalidate(); postDelayed(this, TICK); return; }
        value = result;
        rolling = false;
        invalidate();
        postDelayed(() -> { if (isAttachedToWindow()) done.accept(result); }, 180);
      }
    }.run();
  }
  @Override public boolean onTouchEvent(MotionEvent e) {
    if (e.getAction() == MotionEvent.ACTION_UP && onTap != null) onTap.run();
    return true;
  }
  @Override protected void onDraw(Canvas c) {
    float h = getHeight(), s = h * .56f, cx = getWidth() / 2f;
    float t = rolling ? Math.min(1, (System.currentTimeMillis() - started) / (float) (FRAMES * TICK)) : 1;
    float lift = rolling ? Math.abs((float) Math.sin(t * Math.PI * 3)) * (1 - t) * h * .3f : 0;
    float angle = rolling ? (1 - t) * (1 - t) * 900 : 0;
    float cy = h * .62f - lift;
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    p.setColor(0x33000000);
    float shadow = s * (.55f - lift / h * .5f);
    c.drawRoundRect(cx - shadow, h * .9f, cx + shadow, h * .98f, h * .04f, h * .04f, p);
    c.save();
    c.rotate(angle, cx, cy);
    float x = cx - s / 2, y = cy - s / 2;
    p.setColor(0xffb9a9c4);
    c.drawRoundRect(x + s * .08f, y + s * .1f, x + s * 1.08f, y + s * 1.1f, s * .24f, s * .24f, p);
    p.setShader(new LinearGradient(x, y, x + s, y + s, 0xffffffff, 0xffe9e1ee, Shader.TileMode.CLAMP));
    c.drawRoundRect(x, y, x + s, y + s, s * .24f, s * .24f, p);
    p.setShader(null);
    p.setColor(value == 6 ? 0xffe5484d : value == 1 ? 0xffa8506b : 0xff3b2a44);
    float r = s * (value == 1 ? .14f : .085f);
    for (int[] d : PIPS[Math.max(1, Math.min(6, value)) - 1]) c.drawCircle(x + s * (.25f + d[0] * .25f), y + s * (.25f + d[1] * .25f), r, p);
    c.restore();
    if (rolling) postInvalidateOnAnimation();
  }
}
