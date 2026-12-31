package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;

/* the moment of truth: a spotlight jumps between the suspects, slows down and stops on the answer */
final class Reveal {
  private static final int STEPS = 22;
  private Reveal() { }

  /* looks may be null when the items are not people; good picks the colour and the sound of the landing */
  static void show(MainActivity ui, Runnable back, String heading, List<String> items, int[] looks, int target,
                   String caption, boolean good, Runnable then) {
    ui.screen(null, back);
    ui.big(heading);
    /* the order is random so nobody can guess where it will stop */
    final int[] path = new int[STEPS];
    path[STEPS - 1] = target;
    for (int k = STEPS - 2; k >= 0; k--) {
      int i = Logic.R.nextInt(items.size());
      if (items.size() > 1 && i == path[k + 1]) i = (i + 1) % items.size();
      path[k] = i;
    }
    /* step -1 is the covered stage before the button is pressed */
    final int[] step = {-1};
    View stage = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) {
        float w = getWidth(), u = w / 100f;
        boolean done = step[0] == STEPS - 1;
        p.setTextAlign(Paint.Align.CENTER);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xff1d1833);
        c.drawRoundRect(0, 0, w, w, 8 * u, 8 * u, p);
        p.setColor(done ? (good ? 0xff2f9e66 : 0xffc0392b) : 0x22ffffff);
        c.drawCircle(50 * u, 46 * u, 36 * u, p);
        p.setColor(0x22ffffff);
        c.drawCircle(50 * u, 46 * u, 28 * u, p);
        p.setColor(Color.WHITE);
        if (step[0] < 0) {
          p.setTextSize(34 * u);
          c.drawText("؟", 50 * u, 58 * u, p);
          return;
        }
        String name = items.get(path[step[0]]);
        if (looks != null) {
          Face.draw(c, p, 50 * u, 43 * u, 19 * u, looks[path[step[0]]]);
          p.setStyle(Paint.Style.FILL);
          p.setTextAlign(Paint.Align.CENTER);
          p.setColor(Color.WHITE);
        }
        float size = 10 * u;
        p.setTextSize(size);
        while (p.measureText(name) > 90 * u && size > 5 * u) p.setTextSize(size -= u);
        c.drawText(name, 50 * u, looks != null ? 90 * u : 50 * u, p);
      }
    };
    ui.page.addView(stage, new LinearLayout.LayoutParams(-1, -2));
    TextView out = ui.big("");
    Button[] go = new Button[1];
    go[0] = ui.wide("🥁 اكشف", true, () -> {
      if (step[0] >= 0) return;
      go[0].setEnabled(false);
      go[0].setAlpha(.4f);
      ui.sound.drum();
      new Runnable() {
        @Override public void run() {
          if (!stage.isAttachedToWindow()) return;
          step[0]++;
          stage.invalidate();
          if (step[0] < STEPS - 1) {
            ui.sound.tick();
            if (step[0] == STEPS - 7) ui.sound.drum();
            float t = step[0] / (float) (STEPS - 2);
            stage.postDelayed(this, 70 + Math.round(430 * t * t * t));
            return;
          }
          go[0].setVisibility(View.GONE);
          out.setText(caption);
          ui.pop(out);
          if (good) ui.sound.win(); else { ui.sound.bad(); ui.shake(); }
          ui.buzz(350);
          ui.confetti();
          ui.wide("كمّل", true, then);
        }
      }.run();
    });
  }
}
