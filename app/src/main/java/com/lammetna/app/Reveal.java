package com.lammetna.app;

import android.view.View;
import android.widget.Button;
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
    /* step -1 is the card before the button is pressed */
    final int[] step = {-1};
    Stage stage = ui.stage();
    stage.title = "منو يا ترى؟";
    stage.sub = "دوسوا اكشف 👇";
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
          int at = path[step[0]];
          String item = items.get(at);
          stage.art = Stage.roleArt(item);
          stage.look = looks == null ? -1 : looks[at];
          stage.title = stage.art == null ? item : item.substring(0, item.indexOf(' '));
          stage.colour = stage.art == null ? Stage.PLUM : Stage.roleColour(item);
          stage.sub = "";
          boolean landed = step[0] == STEPS - 1;
          if (landed) {
            if (stage.art == null) stage.colour = good ? Stage.GREEN : Stage.RED;
            stage.sub = caption;
            stage.flash();
          } else stage.invalidate();
          if (step[0] < STEPS - 1) {
            ui.sound.tick();
            if (step[0] == STEPS - 7) ui.sound.drum();
            float t = step[0] / (float) (STEPS - 2);
            stage.postDelayed(this, 70 + Math.round(430 * t * t * t));
            return;
          }
          go[0].setVisibility(View.GONE);
          if (good) ui.sound.win(); else { ui.sound.bad(); ui.shake(); }
          ui.buzz(350);
          ui.confetti();
          ui.wide("كمّل", true, then);
        }
      }.run();
    });
  }
}
