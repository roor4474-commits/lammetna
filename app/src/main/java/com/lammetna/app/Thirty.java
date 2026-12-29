package com.lammetna.app;

import android.widget.Button;
import android.widget.TextView;
import java.util.*;

/* تحدي 30: two contestants and a human judge who holds the phone */
final class Thirty {
  private final MainActivity ui;
  private List<String> ps;
  private int[] score;
  private boolean mixed;

  Thirty(MainActivity ui) { this.ui = ui; }

  private void quit() { ui.ask("تنهي تحدي 30؟ النتيجة تروح.", ui::home); }

  void start(List<String> two) {
    ps = two;
    score = new int[2];
    mixed = false;
    intro("🧑‍⚖️ الموبايل عند الحكم", "الحكم هو اللي يقرا السؤال ويقرر الإجابة صح لو غلط.\nالمتسابقين: " + ps.get(0) + " ضد " + ps.get(1), () -> round1(0));
  }
  private void header(String title) {
    ui.screen(title, this::quit);
    TextView t = ui.card(ps.get(0) + "  " + score[0] + "   —   " + score[1] + "  " + ps.get(1));
    t.setGravity(17);
    t.setTextSize(21);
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

  /* a topic never repeats until the whole pool was used */
  private Lists.Topic topic(String kind) {
    List<Lists.Topic> all = Lists.complete();
    if (mixed) all.addAll(Lists.open());
    List<String> titles = new ArrayList<>();
    for (Lists.Topic t : all) titles.add(t.title);
    String picked = draw(kind, titles.toArray(new String[0]));
    return all.get(titles.indexOf(picked));
  }
  private void answersHeader(Lists.Topic t) {
    ui.text("📋 الأجوبة (للحكم فقط) · " + t.items.length + (t.complete ? " جواب" : " مثال"));
    if (!t.note.isEmpty()) ui.muted(t.note);
  }

  /* ---------- 1: what do you know ---------- */
  private void round1(int q) {
    if (q >= 3) { intro("الجولة 2: المزاد 💰", "كل واحد يگول شكد يگدر يعدد، ويتزايدون لحد ما واحد يگول للثاني «اشتغل».\nوقدامه 30 ثانية يعددهن.", () -> round2(0)); return; }
    if (q == 0) {
      intro("الجولة 1: ماذا تعرف 🧠", "بالدور، كل واحد يعطي شغلة. ثلاث سترايكات يخسر السؤال.\nولكل واحد باص واحد بكل سؤال. ثلاث أسئلة.\n\nالحكم يضغط على الجواب اللي ينگال.", () -> ask1(0));
      ui.wide("يلا، ويا أسئلة مفتوحة (أشياء منزلية، حيوانات...)", false, () -> { mixed = true; ask1(0); });
      return;
    }
    ask1(q);
  }
  private void ask1(int q) { list(q, q % 2, topic("t1"), new int[2], new boolean[]{true, true}, new ArrayList<>()); }
  /* said holds the accepted answers, "" for one that was not on the list */
  private void list(int q, int turn, Lists.Topic topic, int[] strikes, boolean[] pass, List<String> said) {
    header("ماذا تعرف " + (q + 1) + " من 3");
    ui.big("عدّد: " + topic.title);
    ui.text("الدور على " + ps.get(turn) + "   ·   انعدّت " + said.size());
    for (int i = 0; i < 2; i++) ui.muted(ps.get(i) + ": " + marks(strikes[i]) + (pass[i] ? "   باص متوفر" : "   الباص خلص"));
    ui.wide("❌ سترايك", true, () -> {
      strikes[turn]++;
      ui.sound.bad(); ui.buzz(150);
      if (strikes[turn] >= 3) {
        point(1 - turn, 1);
        intro(ps.get(1 - turn) + " أخذ السؤال 👏", ps.get(turn) + " صارله ثلاث سترايكات.", () -> round1(q + 1));
      } else list(q, 1 - turn, topic, strikes, pass, said);
    });
    if (pass[turn]) ui.wide("⏭️ باص", false, () -> { pass[turn] = false; list(q, 1 - turn, topic, strikes, pass, said); });
    ui.wide("✅ صح (مو بالقائمة)", false, () -> { said.add(""); ui.sound.tick(); list(q, 1 - turn, topic, strikes, pass, said); });
    if (!said.isEmpty()) ui.wide("↩️ رجّع آخر جواب", false, () -> { said.remove(said.size() - 1); list(q, 1 - turn, topic, strikes, pass, said); });
    else ui.wide("🔄 غيّر السؤال", false, () -> list(q, turn, topic("t1"), strikes, pass, said));
    answersHeader(topic);
    List<String> left = new ArrayList<>(Arrays.asList(topic.items));
    left.removeAll(said);
    ui.grid(left, 3, null, i -> { said.add(left.get(i)); ui.sound.tick(); list(q, 1 - turn, topic, strikes, pass, said); });
  }
  private static String marks(int n) { return n == 0 ? "○○○" : n == 1 ? "❌○○" : n == 2 ? "❌❌○" : "❌❌❌"; }

  /* ---------- 2: auction ---------- */
  private void round2(int q) {
    if (q >= 3) { intro("الجولة 3: الجرس 🔔", "10 أسئلة سريعة. أسرع واحد يجاوب صح ياخذ النقطة.", () -> quiz(false, 0)); return; }
    bid(q, topic("t2"), 0, -1);
  }
  private void bid(int q, Lists.Topic topic, int amount, int leader) {
    header("المزاد " + (q + 1) + " من 3");
    ui.big(topic.title);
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
    header("جاهز؟");
    ui.big(ps.get(who));
    ui.text("لازم يعدد " + need + " من: " + topic.title + "\nخلال 30 ثانية");
    ui.wide("⏱️ ابدأ الوقت", true, () -> counting(q, topic, need, who));
  }
  private void counting(int q, Lists.Topic topic, int need, int who) {
    header("عدّد: " + topic.title);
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
    String[] parts = draw(hard ? "t4" : "t3", hard ? Bank.HARD : Bank.BELL).split("\\|");
    header(title);
    ui.big(parts[0]);
    ui.card("الجواب (للحكم فقط): " + parts[1]);
    ui.text("منو جاوب صح أول؟");
    ui.grid(Arrays.asList("🔔 " + ps.get(0), "🔔 " + ps.get(1)), 2, null, i -> { point(i, 1); after.run(); });
    ui.wide("محد عرف", false, after);
  }

  /* ---------- 5: comeback ---------- */
  private void riddle(int q) {
    if (q >= 3) { end(); return; }
    clues(q, draw("t5", Bank.GUESS).split("\\|"), 1);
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
    ui.finish("بطل تحدي 30: " + ps.get(w) + " 🏆", ps.get(0) + ": " + score[0] + "\n" + ps.get(1) + ": " + score[1], Collections.singletonList(ps.get(w)), () -> start(ps));
  }
}
