package com.lammetna.app;

import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/* draws the result as a picture and opens the share sheet */
final class Share {
  private static void line(Canvas c, Paint p, String s, float y, float size, String colour) {
    p.setColor(Color.parseColor(colour));
    p.setTextSize(size);
    while (p.measureText(s) > 980 && size > 24) p.setTextSize(size -= 2);
    c.drawText(s, 540, y, p);
  }
  static void result(Ui ui, String title, String body, List<String> winners) {
    try {
      Bitmap b = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888);
      Canvas c = new Canvas(b);
      Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      c.drawColor(Color.parseColor("#fbf3e6"));
      p.setColor(Color.parseColor("#f9d3c8")); c.drawCircle(80, 100, 260, p);
      p.setColor(Color.parseColor("#cfe8dc")); c.drawCircle(1020, 1280, 320, p);
      p.setTextAlign(Paint.Align.CENTER);
      line(c, p, "جمعتنا 🎉", 170, 90, "#a8506b");
      line(c, p, title, 320, 70, "#4a3142");
      int shown = Math.min(4, winners.size());
      for (int i = 0; i < shown; i++) {
        float x = 540 + (i - (shown - 1) / 2f) * 240;
        Face.draw(c, p, x, 500, 100, ui.store.face(winners.get(i)));
        p.setStyle(Paint.Style.FILL);
        line2(c, p, winners.get(i), x, 660);
      }
      float y = 760;
      for (String s : body.split("\n")) {
        if (s.trim().isEmpty()) continue;
        line(c, p, s, y, 46, "#4a3142");
        y += 66;
        if (y > 1300) break;
      }
      send(ui, b);
    } catch (Exception e) { ui.toast("ما گدرت أسوي الصورة."); }
  }
  interface Art { void draw(Canvas c, Paint p); }
  static void painting(Ui ui, String word, Art art) {
    try {
      Bitmap b = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888);
      Canvas c = new Canvas(b);
      Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      c.drawColor(Color.parseColor("#3b2a33"));
      p.setTextAlign(Paint.Align.CENTER);
      line(c, p, "متحف جمعتنا 🖼️", 120, 76, "#f2c94c");
      art.draw(c, p);
      p.setStyle(Paint.Style.FILL);
      line(c, p, "لوحة: " + word, 1280, 60, "#fbf3e6");
      send(ui, b);
    } catch (Exception e) { ui.toast("ما گدرت أسوي الصورة."); }
  }
  private static void send(Ui ui, Bitmap b) throws java.io.IOException {
      File f = new File(ui.getCacheDir(), "result.png");
      try (FileOutputStream out = new FileOutputStream(f)) { b.compress(Bitmap.CompressFormat.PNG, 100, out); }
      Uri uri = Uri.parse("content://com.lammetna.app.share/result.png");
      Intent send = new Intent(Intent.ACTION_SEND);
      send.setType("image/png");
      send.putExtra(Intent.EXTRA_STREAM, uri);
      send.setClipData(ClipData.newRawUri("result", uri));
      send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      ui.startActivity(Intent.createChooser(send, "شارك الصورة"));
  }
  private static void line2(Canvas c, Paint p, String s, float x, float y) {
    p.setColor(Color.parseColor("#4a3142"));
    p.setTextSize(44);
    c.drawText(s, x, y, p);
  }
}
