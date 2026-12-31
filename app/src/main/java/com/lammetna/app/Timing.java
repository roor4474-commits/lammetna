package com.lammetna.app;

import java.util.*;

/* the inner clock: an impostor who doesn't know the target, or guessing how long the judge's timer ran */
final class Timing {
  private static final int LOW = 5, HIGH = 20, LIMIT = 60, WIN = 10;
  private final MainActivity ui;
  private final Games games;
  private List<String> ps, order;
  /* impostor mode */
  private int target;
  private String faker;
  private final Map<String, Double> times = new LinkedHashMap<>();
  /* guessing mode */
  private int[] score, guess;
  private long began;
  private double ran;

  Timing(MainActivity ui, Games games) { this.ui = ui; this.games = games; }

  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }
  private static String secs(double t) { return String.format(Locale.US, "%.1f", t); }
  private static double since(long start) { return (System.nanoTime() - start) / 1e9; }

  void start(List<String> players) {
    ps = new ArrayList<>(players);
    ui.screen("⌛ لعبة التوقيت", this::quit);
    ui.text("اختاروا القسم");
    ui.wide("🕶️ إمبوستر الوقت", true, () -> {
      if (ps.size() < 3) { ui.toast("هذا القسم يريد 3 لاعبين أو أكثر."); return; }
      impostor();
    });
    ui.muted("الكل يعرف الوقت إلا واحد. وقّفوا التايمر بدون ما تعبرونه.");
    ui.wide("👂 خمّن الوقت (ويا حكم)", false, () -> { score = new int[ps.size()]; judge(); });
    ui.muted("الحكم يشغل ويطفي، وإنتو تسمعون وتخمنون كم ثانية.");
  }

  /* ---------- impostor ---------- */
  private void impostor() {
    target = LOW + Logic.R.nextInt(HIGH - LOW + 1);
    faker = Logic.any(ps);
    order = Logic.shuffled(ps);
    times.clear();
    games.reveal(ps, 0, p -> {
      if (p.equals(faker)) ui.flipCard("🕶️", "إنت الإمبوستر", "الوقت بين " + LOW + " و" + HIGH + " ثانية\nلا تعبره ولا تنكشف", "#3d3a55");
      else ui.flipCard("⌛", target + " ثانية", "وقّف قبلها أو عليها، ولا تگول الرقم", "#2f8a72");
    }, () -> turn(0));
  }
  private void turn(int i) {
    if (i >= order.size()) { table(); return; }
    String p = order.get(i);
    ui.screen("⌛ دور " + p, this::quit);
    ui.face(p, 130);
    ui.big(p);
    ui.text("اضغط ابدأ وعد بقلبك، ووقّف قبل ما تعبر الوقت.\nالتايمر مخفي.");
    ui.wide("▶️ ابدأ", true, () -> {
      final long start = System.nanoTime();
      ui.sound.timerStart();
      ui.screen(null, this::quit);
      ui.big("⌛");
      ui.big(p + " يعد...");
      ui.wide("⏹️ وقّف", true, () -> {
        times.put(p, since(start));
        ui.sound.timerStop();
        ui.buzz(80);
        turn(i + 1);
      });
    });
  }
  private void table() {
    ui.screen("🗳️ منو الإمبوستر؟", this::quit);
    ui.text("هاي أوقاتكم. تناقشوا واتفقوا على واحد:");
    StringBuilder s = new StringBuilder();
    for (Map.Entry<String, Double> e : times.entrySet()) s.append(s.length() > 0 ? "\n" : "").append(e.getKey()).append(": ").append(secs(e.getValue())).append(" ثانية");
    ui.card(s.toString());
    ui.grid(ps, 2, null, i -> ui.ask("متأكدين من " + ps.get(i) + "؟", () -> verdict(ps.get(i))));
  }
  private void verdict(String accused) {
    boolean over = times.get(faker) > target, caught = accused.equals(faker), fakerWins = !over && !caught;
    List<String> winners = new ArrayList<>();
    if (fakerWins) winners.add(faker);
    else {
      for (String p : ps) if (!p.equals(faker) && times.get(p) <= target) winners.add(p);
      if (winners.isEmpty()) { winners.addAll(ps); winners.remove(faker); }
    }
    String why = over ? "الإمبوستر عبر الوقت." : caught ? "انكشف الإمبوستر." : "الإمبوستر ما عبر وما انكشف.";
    StringBuilder body = new StringBuilder(why + "\nالوقت المطلوب: " + target + " ثانية");
    for (Map.Entry<String, Double> e : times.entrySet())
      body.append('\n').append(e.getKey()).append(": ").append(secs(e.getValue())).append(e.getValue() > target ? " ❌ عبر" : " ✅");
    if (fakerWins) ui.store.addStat("liar", winners);
    ui.unmask(this::quit, "منو الإمبوستر؟", "هو الإمبوستر 🕶️", ps, Collections.singletonList(faker),
        () -> ui.finish(fakerWins ? "فاز الإمبوستر 🕶️" : "خسر الإمبوستر 🎉", body.toString(), winners, () -> start(ps)));
  }

  /* ---------- guessing with a judge ---------- */
  private String scores() {
    Map<String, Integer> m = new LinkedHashMap<>();
    for (int i = 0; i < ps.size(); i++) m.put(ps.get(i), score[i]);
    return Games.table(m);
  }
  private void judge() {
    ui.screen("👂 خمّن الوقت", this::quit);
    ui.text("الموبايل عند الحكم. هو يشغل ويطفي، وإنتو اسمعوا الصوت وعدّوا بقلوبكم.\nالمضبوط (لأقرب ثانية) نقطتين، وإذا محد ضبطها فالأقرب نقطة.");
    ui.card(scores());
    ui.wide("▶️ شغّل التايمر", true, this::running);
    ui.wide("🔊 جرّب صوت التشغيل", false, () -> ui.sound.timerStart());
    ui.wide("🔊 جرّب صوت الإطفاء", false, () -> ui.sound.timerStop());
    int top = 0;
    for (int x : score) top = Math.max(top, x);
    if (top > 0) ui.wide("إنهاء اللعبة", false, this::end);
  }
  private void running() {
    began = System.nanoTime();
    ui.sound.timerStart();
    ui.screen(null, this::quit);
    ui.big("⌛");
    ui.big("التايمر يشتغل...");
    /* nothing on screen counts, so nobody can peek */
    ui.wide("⏹️ طفّي", true, () -> {
      ran = Math.min(LIMIT, since(began));
      ui.sound.timerStop();
      guess = new int[ps.size()];
      ask(0);
    });
  }
  private void ask(int i) {
    if (i >= ps.size()) { result(); return; }
    ui.screen("✍️ تخمين " + ps.get(i), this::quit);
    ui.text("الحكم يسأل " + ps.get(i) + ": كم ثانية؟ ويضغط الرقم.");
    List<String> numbers = new ArrayList<>();
    for (int n = 1; n <= LIMIT; n++) numbers.add(String.valueOf(n));
    ui.grid(numbers, 5, null, k -> { guess[i] = k + 1; ask(i + 1); });
    if (i > 0) ui.wide("رجوع", false, () -> ask(i - 1));
  }
  private void result() {
    int real = (int) Math.max(1, Math.round(ran)), best = Integer.MAX_VALUE;
    for (int g : guess) best = Math.min(best, Math.abs(g - real));
    StringBuilder lines = new StringBuilder();
    for (int i = 0; i < ps.size(); i++) {
      int won = Math.abs(guess[i] - real) == best ? (best == 0 ? 2 : 1) : 0;
      score[i] += won;
      lines.append(i > 0 ? "\n" : "").append(ps.get(i)).append(": ").append(guess[i]).append(won > 0 ? "  ⭐ +" + won : "");
    }
    ui.sound.win();
    ui.screen("⌛ الوقت الحقيقي", this::quit);
    ui.pop(ui.big(secs(ran) + " ثانية"));
    ui.card(lines.toString());
    ui.card(scores());
    int top = 0, leaders = 0;
    for (int x : score) top = Math.max(top, x);
    for (int x : score) if (x == top) leaders++;
    if (top >= WIN && leaders == 1) ui.wide("منو الفايز؟ 🏆", true, this::end);
    else ui.wide("الجولة الجاية", true, this::judge);
  }
  private void end() {
    int top = 0;
    for (int x : score) top = Math.max(top, x);
    List<String> winners = new ArrayList<>();
    for (int i = 0; i < ps.size(); i++) if (score[i] == top) winners.add(ps.get(i));
    final String body = scores();
    ui.champion(this::quit, ps, winners, () -> ui.finish("فاز " + String.join("، ", winners) + " 🏆", body, winners, () -> start(ps)));
  }
}
