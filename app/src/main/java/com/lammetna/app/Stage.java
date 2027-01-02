package com.lammetna.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/* the card every secret, verdict and prize is shown on: plum frame, gold crown, a medallion and a ribbon.
   A secret card lies face down until it is held. */
final class Stage extends View {
  static final int PLUM = 0xff6d2a45, GOLD = 0xffe8b64c, CREAM = 0xfffbeed6, INK = 0xff4a2236;
  static final int RED = 0xff9c2740, AMBER = 0xffc4840f, GREEN = 0xff39763a, BLUE = 0xff2c5c97, VIOLET = 0xff6d388b;
  private static final int HOLD = 550, FLIP = 360;

  private final MainActivity ui;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
  private final RectF to = new RectF();
  /* what the face shows: a picture from assets, or else a drawn player, or neither */
  String art, title = "", sub = "";
  int look = -1, colour = PLUM;
  /* face down and waiting for a finger */
  boolean covered;
  Runnable onOpen;
  private long holding, opened;
  private int press;

  Stage(MainActivity ui) { super(ui); this.ui = ui; }

  /* the art of a mafia role, by the start of its name */
  static String roleArt(String role) {
    return role.startsWith("مافيا") ? "r_mafia" : role.startsWith("دكتور") ? "r_doctor" : role.startsWith("محقق") ? "r_detective" : role.startsWith("مواطن") ? "r_citizen" : null;
  }
  static int roleColour(String role) {
    return role.startsWith("مافيا") ? RED : role.startsWith("دكتور") ? GREEN : role.startsWith("محقق") ? BLUE : role.startsWith("مواطن") ? AMBER : PLUM;
  }

  /* starts the entrance of a new face: a flip and a burst of gold */
  void flash() { opened = System.currentTimeMillis(); invalidate(); }

  @Override protected void onMeasure(int w, int h) {
    int width = MeasureSpec.getSize(w);
    int tall = Math.round(cardWidth(width) * 1.36f);
    setMeasuredDimension(width, tall);
  }
  /* never so tall that the button under it leaves the screen */
  private float cardWidth(float width) {
    float screen = getResources().getDisplayMetrics().heightPixels;
    return screen > 0 ? Math.min(width, screen * .66f / 1.36f) : width;
  }

  @Override public boolean onTouchEvent(MotionEvent e) {
    if (!covered) return false;
    int a = e.getActionMasked();
    if (a == MotionEvent.ACTION_DOWN) {
      holding = System.currentTimeMillis();
      final int mine = ++press;
      if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
      ui.sound.tick();
      postDelayed(() -> { if (mine == press && covered) open(); }, HOLD);
      invalidate();
    } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
      press++;
      holding = 0;
      invalidate();
    }
    return true;
  }
  private void open() {
    covered = false;
    holding = 0;
    /* the same sound and shake for every role, so nothing leaks to the table */
    ui.sound.drum();
    ui.buzz(120);
    flash();
    if (onOpen != null) onOpen.run();
  }

  @Override protected void onDraw(Canvas c) {
    long now = System.currentTimeMillis();
    float width = getWidth(), card = cardWidth(width), u = card / 100f, left = (width - card) / 2;
    float since = opened == 0 ? 2000 : now - opened;
    c.save();
    c.translate(left, 0);
    if (since < FLIP) c.scale(Math.max(.04f, Draw.ease(since / FLIP)), 1, 50 * u, 68 * u);
    if (covered) back(c, u, now); else face(c, u);
    c.restore();
    if (since < 1100) burst(c, left + 50 * u, 52 * u, u, since / 1100f);
    if (since < 1100 || holding > 0 || covered) postInvalidateDelayed(holding > 0 || since < 1100 ? 16 : 90);
  }

  private void back(Canvas c, float u, long now) {
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    p.setColor(GOLD);
    round(c, 0, 0, 100, 136, 9, u);
    p.setColor(PLUM);
    round(c, 1.4f, 1.4f, 98.6f, 134.6f, 8, u);
    /* a lattice of eight-pointed stars */
    p.setColor(0x2ee8b64c);
    for (int row = 0; row < 8; row++)
      for (int col = 0; col < 6; col++) star8(c, (10 + col * 16) * u, (12 + row * 16) * u, 5.4f * u);
    frame(c, 5, 131, u);
    float beat = 1 + .02f * (float) Math.sin(now / 260.0), held = holding == 0 ? 0 : Draw.clamp((now - holding) / (float) HOLD);
    p.setColor(0x33ffdf8a);
    c.drawCircle(50 * u, 58 * u, (36 + 5 * held) * u * beat, p);
    picture(c, "r_back", 50 * u, 58 * u, 66 * u * beat * (1 - .06f * held));
    if (held > 0) {
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(2.4f * u);
      p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xffffe08a);
      c.drawArc(13 * u, 21 * u, 87 * u, 95 * u, -90, 360 * held, false, p);
      p.setStyle(Paint.Style.FILL);
    }
    ribbon(c, "دوس وظل ضاغط", RED, 100, u);
    p.setColor(CREAM);
    text(c, "لا تخلي أحد يشوف 🤫", 50, 124, 5.4f, u);
  }

  private void face(Canvas c, float u) {
    p.setShader(null);
    p.setStyle(Paint.Style.FILL);
    p.setColor(GOLD);
    round(c, 0, 0, 100, 136, 9, u);
    p.setColor(PLUM);
    round(c, 1.4f, 1.4f, 98.6f, 134.6f, 8, u);
    p.setColor(CREAM);
    round(c, 5, 9, 95, 131, 6, u);
    /* light spreading from behind the medallion */
    p.setColor((colour & 0x00ffffff) | 0x14000000);
    for (int k = 0; k < 14; k++) {
      double a = Math.PI * 2 * k / 14, b = a + .2;
      Path ray = new Path();
      ray.moveTo(50 * u, 55 * u);
      ray.lineTo((50 + 43 * (float) Math.cos(a)) * u, (55 + 45 * (float) Math.sin(a)) * u);
      ray.lineTo((50 + 43 * (float) Math.cos(b)) * u, (55 + 45 * (float) Math.sin(b)) * u);
      ray.close();
      c.drawPath(ray, p);
    }
    frame(c, 7, 129, u);
    crown(c, 50 * u, 11.5f * u, u);
    p.setColor(GOLD);
    for (int side = -1; side <= 1; side += 2) {
      star8(c, (50 + side * 37) * u, 17 * u, 2.6f * u);
      star8(c, (50 + side * 30) * u, 11 * u, 1.5f * u);
    }
    Bitmap b = art == null ? null : Pic.get(ui, art);
    if (b != null) {
      /* fitted in a box that ends under the ribbon */
      float w = 74, h = w * b.getHeight() / b.getWidth();
      if (h > 78) { h = 78; w = h * b.getWidth() / b.getHeight(); }
      to.set((50 - w / 2) * u, (91 - h) * u, (50 + w / 2) * u, 91 * u);
      c.drawBitmap(b, null, to, p);
    } else {
      p.setColor(GOLD);
      c.drawCircle(50 * u, 54 * u, 32 * u, p);
      p.setColor(colour);
      c.drawCircle(50 * u, 54 * u, 29.5f * u, p);
      p.setColor(0x22ffffff);
      c.drawCircle(50 * u, 54 * u, 23 * u, p);
      if (look >= 0) Face.draw(c, p, 50 * u, 54 * u, 23 * u, look);
      else { p.setColor(Color.WHITE); text(c, "؟", 50, 65, 32, u); }
      p.setShader(null);
      p.setStyle(Paint.Style.FILL);
    }
    ribbon(c, title, colour, 88, u);
    p.setColor(INK);
    lines(c, sub, u);
  }

  /* the sentences under the ribbon, wrapped and shrunk until they fit */
  private void lines(Canvas c, String all, float u) {
    if (all.isEmpty()) return;
    float size = 6.4f;
    java.util.List<String> out = new java.util.ArrayList<>();
    while (true) {
      out.clear();
      p.setTypeface(Pic.bold(ui));
      p.setTextSize(size * u);
      for (String part : all.split("\n")) {
        StringBuilder line = new StringBuilder();
        for (String word : part.split(" ")) {
          if (line.length() > 0 && p.measureText(line + " " + word) > 80 * u) { out.add(line.toString()); line.setLength(0); }
          line.append(line.length() > 0 ? " " : "").append(word);
        }
        out.add(line.toString());
      }
      if (out.size() * size * 1.4f <= 20 || size <= 3.6f) break;
      size -= .4f;
    }
    float y = 117 - (out.size() - 1) * size * .7f + size * .35f;
    for (String s : out) { text(c, "\u200F" + s, 50, y, size, u); y += size * 1.4f; }
  }

  private void ribbon(Canvas c, String s, int fill, float top, float u) {
    p.setStyle(Paint.Style.FILL);
    for (int side = -1; side <= 1; side += 2) {
      Path tail = new Path();
      tail.moveTo((50 + side * 36) * u, (top + 5) * u);
      tail.lineTo((50 + side * 48) * u, (top + 5) * u);
      tail.lineTo((50 + side * 43) * u, (top + 12) * u);
      tail.lineTo((50 + side * 48) * u, (top + 19) * u);
      tail.lineTo((50 + side * 36) * u, (top + 19) * u);
      tail.close();
      p.setColor(Draw.mix(fill, 0xff000000, .3f));
      c.drawPath(tail, p);
    }
    p.setColor(0x33000000);
    round(c, 10, top + 2.4f, 90, top + 18.4f, 4, u);
    p.setColor(GOLD);
    round(c, 9, top, 91, top + 16.5f, 4.5f, u);
    p.setColor(fill);
    round(c, 10.2f, top + 1.2f, 89.8f, top + 15.3f, 3.6f, u);
    p.setColor(0x22ffffff);
    round(c, 12, top + 2.2f, 88, top + 7, 2.4f, u);
    p.setColor(Color.WHITE);
    float size = 9;
    p.setTypeface(Pic.bold(ui));
    p.setTextSize(size * u);
    while (p.measureText(s) > 74 * u && size > 3.6f) p.setTextSize((size -= .4f) * u);
    text(c, "\u200F" + s, 50, top + 8.4f + size * .34f, size, u);
  }
  private void frame(Canvas c, float top, float bottom, float u) {
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(.6f * u);
    p.setColor(GOLD);
    c.drawRoundRect(7 * u, (top + 2) * u, 93 * u, (bottom) * u, 4 * u, 4 * u, p);
    p.setStyle(Paint.Style.FILL);
  }
  private void crown(Canvas c, float x, float y, float u) {
    Path k = new Path();
    k.moveTo(x - 7 * u, y + 4 * u);
    k.lineTo(x - 8.5f * u, y - 5 * u);
    k.lineTo(x - 3.5f * u, y - u);
    k.lineTo(x, y - 7 * u);
    k.lineTo(x + 3.5f * u, y - u);
    k.lineTo(x + 8.5f * u, y - 5 * u);
    k.lineTo(x + 7 * u, y + 4 * u);
    k.close();
    p.setColor(GOLD);
    c.drawPath(k, p);
    p.setColor(RED);
    c.drawCircle(x, y + 1.2f * u, 1.3f * u, p);
  }
  private void star8(Canvas c, float x, float y, float r) {
    c.drawRect(x - r * .72f, y - r * .72f, x + r * .72f, y + r * .72f, p);
    c.save();
    c.rotate(45, x, y);
    c.drawRect(x - r * .72f, y - r * .72f, x + r * .72f, y + r * .72f, p);
    c.restore();
  }
  private void burst(Canvas c, float x, float y, float u, float t) {
    int[] colours = {0xffffd35a, 0xffffffff, 0xfff08a5d, 0xffe8b64c};
    float out = 1 - (1 - t) * (1 - t);
    for (int k = 0; k < 28; k++) {
      double a = k * 2.399963;
      float d = (18 + (k % 5) * 9) * u + out * 30 * u, r = (1.6f - (k % 3) * .35f) * u * (1 - t);
      p.setColor(colours[k % 4]);
      star8(c, x + (float) Math.cos(a) * d, y + (float) Math.sin(a) * d + t * t * 14 * u, r);
    }
  }
  private void picture(Canvas c, String name, float x, float y, float size) {
    Bitmap b = Pic.get(ui, name);
    if (b == null) return;
    float h = size * b.getHeight() / b.getWidth();
    to.set(x - size / 2, y - h / 2, x + size / 2, y + h / 2);
    c.drawBitmap(b, null, to, p);
  }
  private void round(Canvas c, float l, float t, float r, float b, float radius, float u) {
    c.drawRoundRect(l * u, t * u, r * u, b * u, radius * u, radius * u, p);
  }
  private void text(Canvas c, String s, float x, float y, float size, float u) {
    p.setTypeface(Pic.bold(ui));
    p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(size * u);
    c.drawText(s, x * u, y * u, p);
  }
}
