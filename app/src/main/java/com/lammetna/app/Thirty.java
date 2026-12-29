package com.lammetna.app;

import android.widget.TextView;
import java.util.*;

/* تحدي 30: two contestants and a human judge who holds the phone */
final class Thirty {
  private final MainActivity ui;
  private List<String> ps;
  private int[] score;

  Thirty(MainActivity ui) { this.ui = ui; }

  private void quit() { ui.ask("تنهي تحدي 30؟ النتيجة تروح.", ui::home); }

  void start(List<String> two) {
    ps = two;
    score = new int[2];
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

  /* ---------- 1: what do you know ---------- */
  private void round1(int q) {
    if (q >= 3) { intro("الجولة 2: المزاد 💰", "كل واحد يگول شكد يگدر يعدد، ويتزايدون لحد ما واحد يگول للثاني «اشتغل».\nوقدامه 30 ثانية يعددهن.", () -> round2(0)); return; }
    if (q == 0) { intro("الجولة 1: ماذا تعرف 🧠", "بالدور، كل واحد يعطي شغلة. ثلاث سترايكات يخسر السؤال.\nولكل واحد باص واحد بكل سؤال. ثلاث أسئلة.", () -> list(0, 0, draw("t1", Bank.LISTS), new int[2], new boolean[]{true, true}, 0)); return; }
    list(q, q % 2, draw("t1", Bank.LISTS), new int[2], new boolean[]{true, true}, 0);
  }
  private void list(int q, int turn, String topic, int[] strikes, boolean[] pass, int count) {
    header("ماذا تعرف " + (q + 1) + " من 3");
    ui.muted("السؤال");
    ui.big("عدّد: " + topic);
    ui.text("الدور على " + ps.get(turn) + "   ·   انعدّت " + count);
    for (int i = 0; i < 2; i++) ui.muted(ps.get(i) + ": " + marks(strikes[i]) + (pass[i] ? "   باص متوفر" : "   الباص خلص"));
    ui.wide("✅ صح", true, () -> { ui.sound.tick(); list(q, 1 - turn, topic, strikes, pass, count + 1); });
    ui.wide("❌ سترايك", false, () -> {
      strikes[turn]++;
      ui.sound.bad(); ui.buzz(150);
      if (strikes[turn] >= 3) {
        point(1 - turn, 1);
        intro(ps.get(1 - turn) + " أخذ السؤال 👏", ps.get(turn) + " صارله ثلاث سترايكات.", () -> round1(q + 1));
      } else list(q, 1 - turn, topic, strikes, pass, count);
    });
    if (pass[turn]) ui.wide("⏭️ باص", false, () -> { pass[turn] = false; list(q, 1 - turn, topic, strikes, pass, count); });
    if (count == 0) ui.wide("🔄 غيّر السؤال", false, () -> list(q, turn, draw("t1", Bank.LISTS), strikes, pass, 0));
  }
  private static String marks(int n) { return n == 0 ? "○○○" : n == 1 ? "❌○○" : n == 2 ? "❌❌○" : "❌❌❌"; }

  /* ---------- 2: auction ---------- */
  private void round2(int q) {
    if (q >= 3) { intro("الجولة 3: الجرس 🔔", "10 أسئلة سريعة. أسرع واحد يجاوب صح ياخذ النقطة.", () -> quiz(false, 0)); return; }
    bid(q, draw("t2", Bank.LISTS), 0, -1);
  }
  private void bid(int q, String topic, int amount, int leader) {
    header("المزاد " + (q + 1) + " من 3");
    ui.big(topic);
    ui.text(leader < 0 ? "منو يبدي المزايدة؟" : ps.get(leader) + " يگول: أعدد " + amount);
    ui.grid(Arrays.asList(ps.get(0) + "  +1", ps.get(1) + "  +1"), 2, null, i -> bid(q, topic, amount + 1, i));
    if (leader >= 0) {
      if (amount > 1) ui.wide("−1 تصحيح", false, () -> bid(q, topic, amount - 1, leader));
      ui.wide("🗣️ " + ps.get(1 - leader) + " گال: اشتغل!", true, () -> ready(q, topic, amount, leader));
    }
    if (leader < 0) ui.wide("🔄 غيّر السؤال", false, () -> bid(q, draw("t2", Bank.LISTS), 0, -1));
  }
  private void ready(int q, String topic, int need, int who) {
    header("جاهز؟");
    ui.big(ps.get(who));
    ui.text("لازم يعدد " + need + " من: " + topic + "\nخلال 30 ثانية");
    ui.wide("⏱️ ابدأ الوقت", true, () -> counting(q, topic, need, who));
  }
  private void counting(int q, String topic, int need, int who) {
    header("عدّد: " + topic);
    TextView clock = ui.big("");
    TextView left = ui.big("0 من " + need);
    final int[] n = {0};
    final boolean[] over = {false};
    ui.wide("✅ واحد صح", true, () -> {
      if (over[0]) return;
      n[0]++;
      left.setText(n[0] + " من " + need);
      ui.sound.tick();
      if (n[0] >= need) { over[0] = true; point(who, 1); intro("سوّاها " + ps.get(who) + " 🔥", "عدد " + need + " قبل ما يخلص الوقت.", () -> round2(q + 1)); }
    });
    ui.wide("↩️ شيل واحد", false, () -> { if (n[0] > 0) { n[0]--; left.setText(n[0] + " من " + need); } });
    ui.countdown(30, clock, () -> {
      over[0] = true;
      point(1 - who, 1);
      intro("خلص الوقت ⏰", ps.get(who) + " عدد " + n[0] + " من " + need + "، فالنقطة إلى " + ps.get(1 - who), () -> round2(q + 1));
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
