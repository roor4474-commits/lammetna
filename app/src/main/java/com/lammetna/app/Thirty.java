package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;

/* تحدي 30: two contestants and a human judge who holds the phone */
final class Thirty {
  private final MainActivity ui;
  private List<String> ps;
  private int[] score;
  /* chosen sections; questions take turns between them */
  private final List<String> packs = new ArrayList<>();
  private int asked;
  /* who gave each accepted answer of the current question, so undo hands the turn back to them */
  private final List<Integer> by = new ArrayList<>();

  Thirty(MainActivity ui) { this.ui = ui; }

  private void quit() { ui.ask("تنهي تحدي 30؟ النتيجة تروح.", ui::home); }

  void start(List<String> two) {
    ps = two;
    score = new int[2];
    versus();
  }
  private void versus() {
    ui.screen(null, this::quit);
    ui.announce("thirty");
    ui.buzz(200);
    final long begin = System.currentTimeMillis();
    View vs = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) {
        float w = getWidth(), t = Math.min(1f, (System.currentTimeMillis() - begin) / 700f), slide = (1 - t) * (1 - t) * w;
        p.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < 2; i++) {
          float x = w * (i == 0 ? .76f : .24f) + (i == 0 ? slide : -slide);
          Face.draw(c, p, x, w * .42f, w * .19f, ui.store.face(ps.get(i)));
          p.setStyle(Paint.Style.FILL);
          p.setColor(ui.color(Ui.TEXT));
          p.setTextSize(w * .07f);
          c.drawText(ps.get(i), x, w * .7f, p);
        }
        p.setColor(Color.parseColor("#e5484d"));
        p.setTextSize(w * (.14f + .2f * (1 - t)));
        c.drawText("VS", w / 2, w * .47f, p);
        p.setColor(ui.color(Ui.ACCENT));
        p.setTextSize(w * .11f);
        c.drawText("تحدي 30", w / 2, w * .14f, p);
        if (t < 1) postInvalidateDelayed(16);
      }
    };
    ui.page.addView(vs, new LinearLayout.LayoutParams(-1, -2));
    ui.text("الموبايل عند الحكم. هو اللي يقرا ويقرر الصح والغلط.");
    ui.wide("اختاروا الأقسام", true, this::choose);
  }
  private Versus header(String title) {
    ui.screen(title, this::quit);
    Versus v = new Versus(ui, ps, score);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = ui.dp(10);
    ui.page.addView(v, p);
    return v;
  }
  private void intro(String title, String body, Runnable go) {
    header("تحدي 30");
    ui.pop(ui.big(title));
    ui.text(body);
    ui.wide("يلا", true, go);
  }
  private void point(int who, int n) { score[who] += n; ui.sound.win(); ui.buzz(80); }

  /* entries are stored in the word history too, so nothing repeats until the pool is used up */
  private String draw(String kind, String[] pool) {
    List<Store.Word> l = new ArrayList<>();
    for (String s : pool) l.add(new Store.Word(kind, s, ""));
    return ui.store.pick(l, 1).get(0).text;
  }

  private String nextPack() { return packs.get(asked++ % packs.size()); }
  /* a topic never repeats until the whole pool was used */
  private Lists.Topic topic(String kind) {
    List<Lists.Topic> all = Packs.topics(nextPack());
    List<String> titles = new ArrayList<>();
    for (Lists.Topic t : all) titles.add(t.title);
    String picked = draw(kind, titles.toArray(new String[0]));
    return all.get(titles.indexOf(picked));
  }

  /* one section, several, or everything; the choice is remembered */
  private void choose() {
    ui.screen("اختاروا الأقسام", this::quit);
    int mask = ui.store.number("t30packs");
    ui.muted("قسم واحد أو أكثر. إذا اخترتوا أكثر من قسم، الأسئلة تتوزع بيناتهن.");
    List<String> names = new ArrayList<>();
    List<Integer> on = new ArrayList<>();
    for (int i = 0; i < Packs.ALL.length; i++) {
      boolean yes = (mask & 1 << i) != 0;
      names.add((yes ? "✓  " : "") + Packs.ALL[i][1]);
      if (yes) on.add(i);
    }
    ui.grid(names, 2, on, i -> { ui.store.number("t30packs", mask ^ 1 << i); choose(); });
    int all = (1 << Packs.ALL.length) - 1;
    ui.wide(mask == all ? "شيل الكل" : "اختار الكل", false, () -> { ui.store.number("t30packs", mask == all ? 0 : all); choose(); });
    if (on.isEmpty()) { ui.muted("اختاروا قسم واحد على الأقل."); return; }
    ui.wide("يلا نبدي (" + on.size() + ")", true, () -> {
      packs.clear();
      for (int i : on) packs.add(Packs.ALL[i][0]);
      Collections.shuffle(packs, Logic.R);
      asked = 0;
      round1(0);
    });
  }
  private void answersHeader(Lists.Topic t) {
    ui.text("📋 الأجوبة (للحكم فقط) · " + t.items.length + (t.complete ? " جواب" : " مثال"));
    if (!t.note.isEmpty()) ui.muted(t.note);
  }

  /* ---------- 1: what do you know ---------- */
  private void round1(int q) {
    if (q >= 3) { intro("الجولة 2: المزاد 💰", "كل واحد يگول شكد يگدر يعدد، ويتزايدون لحد ما واحد يگول للثاني «اشتغل».\nوقدامه 30 ثانية يعددهن.", () -> round2(0)); return; }
    if (q == 0) { intro("الجولة 1: ماذا تعرف 🧠", "بالدور، كل واحد يعطي شغلة. ثلاث سترايكات يخسر السؤال.\nولكل واحد باص واحد بكل سؤال. ثلاث أسئلة.\nإذا خلصتوا كل الأجوبة، كل واحد ياخذ نقطة.\n\nالحكم يضغط على الجواب اللي ينگال.", () -> ask1(0)); return; }
    ask1(q);
  }
  private void ask1(int q) { by.clear(); list(q, q % 2, topic("t1"), new int[2], new boolean[]{true, true}, new ArrayList<>()); }
  /* said holds the accepted answers, "" for one that was not on the list */
  private void list(int q, int turn, Lists.Topic topic, int[] strikes, boolean[] pass, List<String> said) {
    header("ماذا تعرف " + (q + 1) + " من 3").round(turn, strikes, pass);
    ui.question("عدّد: " + topic.title);
    ui.muted("انعدّت " + said.size());
    LinearLayout controls = ui.row();
    controls.addView(ui.button("❌ سترايك", true, () -> {
      strikes[turn]++;
      ui.sound.bad(); ui.buzz(150);
      if (strikes[turn] >= 3) {
        point(1 - turn, 1);
        intro(ps.get(1 - turn) + " أخذ السؤال 👏", ps.get(turn) + " صارله ثلاث سترايكات.", () -> round1(q + 1));
      } else list(q, 1 - turn, topic, strikes, pass, said);
    }), new LinearLayout.LayoutParams(0, -2, 1));
    if (pass[turn]) {
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
      lp.setMarginStart(ui.dp(8));
      controls.addView(ui.button("⏭️ باص", false, () -> { pass[turn] = false; list(q, 1 - turn, topic, strikes, pass, said); }), lp);
    }
    ui.page.addView(controls, new LinearLayout.LayoutParams(-1, -2));
    answersHeader(topic);
    List<String> left = new ArrayList<>(Arrays.asList(topic.items));
    left.removeAll(said);
    if (left.isEmpty()) ui.wide("🤝 خلصت الأجوبة: نقطة لكل واحد", true, () -> split(q));
    ui.grid(left, 3, null, i -> {
      said.add(left.get(i)); by.add(turn); ui.sound.tick();
      /* every answer of a full list is taken: nobody can lose the question any more */
      if (topic.complete && left.size() == 1) allSaid(q, 1 - turn, topic, strikes, pass, said);
      else list(q, 1 - turn, topic, strikes, pass, said);
    });
    ui.wide("✅ صح (مو بالقائمة)", false, () -> { said.add(""); by.add(turn); ui.sound.tick(); list(q, 1 - turn, topic, strikes, pass, said); });
    if (!said.isEmpty()) ui.wide("↩️ رجّع آخر جواب", false, () -> { said.remove(said.size() - 1); list(q, by.remove(by.size() - 1), topic, strikes, pass, said); });
    else ui.wide("🔄 غيّر السؤال", false, () -> list(q, turn, topic("t1"), strikes, pass, said));
  }
  private void allSaid(int q, int turn, Lists.Topic topic, int[] strikes, boolean[] pass, List<String> said) {
    header("ماذا تعرف " + (q + 1) + " من 3");
    ui.pop(ui.big("خلصتوا كل الأجوبة 👏"));
    ui.text("كل واحد ياخذ نقطة.");
    ui.wide("✅ تمام، نقطة لكل واحد", true, () -> split(q));
    ui.wide("↩️ رجّع آخر جواب", false, () -> { said.remove(said.size() - 1); list(q, by.remove(by.size() - 1), topic, strikes, pass, said); });
  }
  private void split(int q) {
    point(0, 1);
    point(1, 1);
    round1(q + 1);
  }

  /* ---------- 2: auction ---------- */
  private void round2(int q) {
    if (q >= 3) { intro("الجولة 3: الجرس 🔔", "10 أسئلة سريعة. أسرع واحد يجاوب صح ياخذ النقطة.", () -> quiz(false, 0)); return; }
    bid(q, topic("t2"), 0, -1);
  }
  private void bid(int q, Lists.Topic topic, int amount, int leader) {
    header("المزاد " + (q + 1) + " من 3").bid(leader, amount);
    ui.question(topic.title);
    ui.text(leader < 0 ? "منو يبدي المزايدة؟" : ps.get(leader) + " يگول: أعدد " + amount);
    ui.grid(Arrays.asList(ps.get(0) + "  +1", ps.get(1) + "  +1"), 2, null, i -> {
      if (topic.complete && amount >= topic.items.length) { ui.toast("الأجوبة كلها " + topic.items.length + " بس."); return; }
      bid(q, topic, amount + 1, i);
    });
    if (leader >= 0) {
      if (amount > 1) ui.wide("−1 تصحيح", false, () -> bid(q, topic, amount - 1, leader));
      ui.wide("🗣️ " + ps.get(1 - leader) + " گال: اشتغل!", true, () -> ready(q, topic, amount, leader));
    }
    if (leader < 0) ui.wide("🔄 غيّر السؤال", false, () -> bid(q, topic("t2"), 0, -1));
    answersHeader(topic);
    ui.card(String.join("، ", topic.items));
  }
  private void ready(int q, Lists.Topic topic, int need, int who) {
    header("جاهز؟").bid(who, need);
    ui.big(ps.get(who));
    ui.question("عدّد " + need + " من: " + topic.title);
    ui.muted("خلال 30 ثانية");
    ui.wide("⏱️ ابدأ الوقت", true, () -> counting(q, topic, need, who));
  }
  private void counting(int q, Lists.Topic topic, int need, int who) {
    header("المزاد").bid(who, need);
    ui.question("عدّد: " + topic.title);
    TextView clock = ui.big("");
    TextView count = ui.big("0 من " + need);
    Set<Integer> marked = new HashSet<>();
    final int[] extra = {0};
    final boolean[] over = {false};
    /* the screen is not rebuilt here, so the clock keeps running */
    Runnable update = () -> {
      int n = marked.size() + extra[0];
      count.setText(n + " من " + need);
      if (!over[0] && n >= need) { over[0] = true; point(who, 1); intro("سوّاها " + ps.get(who) + " 🔥", "عدد " + need + " قبل ما يخلص الوقت.", () -> round2(q + 1)); }
    };
    ui.wide("✅ صح (مو بالقائمة)", false, () -> { if (over[0]) return; extra[0]++; ui.sound.tick(); update.run(); });
    ui.wide("↩️ شيل واحد من برة القائمة", false, () -> { if (!over[0] && extra[0] > 0) { extra[0]--; update.run(); } });
    answersHeader(topic);
    List<Button> buttons = new ArrayList<>();
    buttons.addAll(ui.grid(Arrays.asList(topic.items), 3, null, i -> {
      if (over[0]) return;
      boolean on = !marked.remove(i);
      if (on) { marked.add(i); ui.sound.tick(); }
      buttons.get(i).setBackground(ui.shape(ui.color(on ? Ui.ACCENT : Ui.CARD)));
      buttons.get(i).setTextColor(ui.color(on ? Ui.ON : Ui.TEXT));
      update.run();
    }));
    ui.countdown(30, clock, () -> {
      over[0] = true;
      point(1 - who, 1);
      intro("خلص الوقت ⏰", ps.get(who) + " عدد " + (marked.size() + extra[0]) + " من " + need + "، فالنقطة إلى " + ps.get(1 - who), () -> round2(q + 1));
    });
  }

  /* ---------- 3 and 4: bell and impossible ---------- */
  private void quiz(boolean hard, int q) {
    int total = hard ? 5 : 10;
    if (q >= total) {
      if (!hard) intro("الجولة 4: المستحيل 🤯", "5 أسئلة أصعب، وأسرع جواب صح ياخذ النقطة.", () -> quiz(true, 0));
      else intro("الجولة 5: التعويض 🔁", "3 ألغاز، تنكشف المعلومات وحدة وحدة. كل لغز بنقطتين.", () -> riddle(0));
      return;
    }
    ask(hard, (hard ? "المستحيل " : "الجرس ") + (q + 1) + " من " + total, () -> quiz(hard, q + 1));
  }
  private void ask(boolean hard, String title, Runnable after) {
    String[] parts = draw(hard ? "t4" : "t3", Packs.bank(nextPack(), hard ? 1 : 0)).split("\\|");
    header(title);
    ui.question(parts[0]);
    ui.card("الجواب (للحكم فقط): " + parts[1]);
    ui.wide("🔔 وضع الجرس: حطوا الموبايل بالنص", true, () -> buzzer(parts, after));
    ui.muted("أو اختار بإيدك منو جاوب صح أول:");
    ui.grid(Arrays.asList("🔔 " + ps.get(0), "🔔 " + ps.get(1)), 2, null, i -> { point(i, 1); after.run(); });
    ui.wide("محد عرف", false, after);
  }

  /* the phone lies between the two; the first half touched wins the buzz */
  private void buzzer(String[] parts, Runnable after) {
    ui.screen(null, this::quit);
    ui.big(parts[0]);
    final boolean[] done = {false};
    View pad = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, Math.round(s * 1.45f)); }
      @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        p.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < 2; i++) {
          float top = i == 1 ? 0 : h / 2 + 8, bottom = i == 1 ? h / 2 - 8 : h, y = (top + bottom) / 2;
          p.setColor(Color.parseColor(i == 0 ? "#3fa796" : "#e8786b"));
          c.drawRoundRect(0, top, w, bottom, 40, 40, p);
          c.save();
          if (i == 1) c.rotate(180, w / 2, y);
          p.setColor(Color.WHITE);
          p.setTextSize(w * .1f);
          c.drawText("🔔 " + ps.get(i), w / 2, y + w * .035f, p);
          c.restore();
        }
      }
      @Override public boolean onTouchEvent(MotionEvent e) {
        if (!done[0] && e.getActionMasked() == MotionEvent.ACTION_DOWN) {
          done[0] = true;
          ui.sound.end();
          ui.buzz(250);
          judge(e.getY() > getHeight() / 2f ? 0 : 1, parts, after, true);
        }
        return true;
      }
    };
    ui.page.addView(pad, new LinearLayout.LayoutParams(-1, -2));
  }
  private void judge(int who, String[] parts, Runnable after, boolean secondChance) {
    header(secondChance ? "🔔 " + ps.get(who) + " دگ أول" : "الفرصة إلى " + ps.get(who));
    ui.question(parts[0]);
    ui.card("الجواب (للحكم فقط): " + parts[1]);
    ui.wide("✅ صح", true, () -> { point(who, 1); after.run(); });
    ui.wide(secondChance ? "❌ غلط، الفرصة للثاني" : "❌ غلط، محد ياخذها", false, () -> {
      ui.sound.bad();
      if (secondChance) judge(1 - who, parts, after, false); else after.run();
    });
  }

  /* ---------- 5: comeback ---------- */
  private void riddle(int q) {
    if (q >= 3) { end(); return; }
    clues(q, draw("t5", Packs.bank(nextPack(), 2)).split("\\|"), 1);
  }
  private void clues(int q, String[] parts, int shown) {
    header("التعويض " + (q + 1) + " من 3");
    ui.muted("الحكم يقرا المعلومات وما يقرا الجواب");
    for (int i = 1; i <= shown; i++) ui.card(i + ". " + parts[i]);
    if (shown < parts.length - 1) ui.wide("➕ معلومة ثانية", false, () -> clues(q, parts, shown + 1));
    ui.card("الجواب (للحكم): " + parts[0]);
    ui.grid(Arrays.asList(ps.get(0) + " عرفه", ps.get(1) + " عرفه"), 2, null, i -> { point(i, 2); riddle(q + 1); });
    ui.wide("محد عرف", false, () -> riddle(q + 1));
  }
  private void end() {
    if (score[0] == score[1]) {
      intro("تعادل! ⚔️", "سؤال حاسم. أول جواب صح يفوز.", () -> ask(false, "السؤال الحاسم", this::end));
      return;
    }
    int w = score[0] > score[1] ? 0 : 1;
    ui.champion(this::quit, ps, Collections.singletonList(ps.get(w)),
        () -> ui.finish("بطل تحدي 30: " + ps.get(w) + " 🏆", ps.get(0) + ": " + score[0] + "\n" + ps.get(1) + ": " + score[1], Collections.singletonList(ps.get(w)), () -> start(ps)));
  }
}
