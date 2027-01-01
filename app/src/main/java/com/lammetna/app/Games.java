package com.lammetna.app;

import android.widget.EditText;
import android.widget.TextView;
import java.util.*;
import java.util.function.Consumer;

/* the five party games */
final class Games {
  private final MainActivity ui;
  Games(MainActivity ui) { this.ui = ui; }

  void quit() { ui.ask("تطلع من اللعبة؟ الجولة الحالية تروح.", ui::home); }
  private static String join(List<String> l) { return String.join("، ", l); }
  /* cover screen before anything secret */
  void handoff(String name, Runnable then) {
    ui.screen(null, this::quit);
    ui.big("📱");
    ui.text("سلّم الموبايل لـ");
    ui.face(name, 130);
    ui.big(name);
    ui.muted("الباقين غمّضوا 👀");
    ui.wide("آني " + name + "، اعرض", true, then);
    ui.wide("طلوع من اللعبة", false, this::quit);
  }
  void reveal(List<String> ps, int i, Consumer<String> card, Runnable done) {
    if (i >= ps.size()) { done.run(); return; }
    handoff(ps.get(i), () -> {
      ui.screen(null, this::quit);
      ui.muted(ps.get(i));
      card.accept(ps.get(i));
      ui.wide("حفظت، اخفيه", true, () -> reveal(ps, i + 1, card, done));
    });
  }
  private void result(String title, String body, Runnable again) {
    ui.screen("النتيجة", ui::home);
    ui.big(title);
    if (!body.isEmpty()) ui.card(body);
    ui.wide("جولة ثانية", true, again);
    ui.wide("الرئيسية", false, ui::home);
  }
  static String table(Map<String, Integer> sc) {
    List<String> names = new ArrayList<>(sc.keySet());
    names.sort((a, b) -> sc.get(b) - sc.get(a));
    StringBuilder s = new StringBuilder();
    for (String n : names) s.append(s.length() > 0 ? "\n" : "").append(n).append(": ").append(sc.get(n));
    return s.toString();
  }
  private static Map<String, Integer> zeros(List<String> names) {
    Map<String, Integer> m = new LinkedHashMap<>();
    for (String n : names) m.put(n, 0);
    return m;
  }
  private static void add(Map<String, Integer> m, String k, int v) { m.put(k, m.get(k) + v); }

  /* ---------- mafia ---------- */
  private static int usualMafia(int n) { return n >= 10 ? 3 : n >= 7 ? 2 : 1; }
  void mafia(List<String> ps) { mafiaSetup(ps, usualMafia(ps.size())); }
  private void mafiaSetup(List<String> ps, int m) {
    int max = Math.max(usualMafia(ps.size()), (ps.size() - 2) / 3);
    ui.screen("🕵️ توزيع الأدوار", this::quit);
    ui.text("عدد المافيا");
    ui.big(String.valueOf(m));
    ui.grid(Arrays.asList("−", "+"), 2, null, i -> mafiaSetup(ps, Math.min(max, Math.max(1, m + (i == 0 ? -1 : 1)))));
    ui.muted("دكتور 1 · محقق 1 · مواطنين " + (ps.size() - m - 2));
    ui.wide("وزّع", true, () -> new Mafia(ps, m).deal());
  }
  private static final String MAF = "مافيا 🔪", DOC = "دكتور 💉", DET = "محقق 🔎", CIT = "مواطن 🙂";
  private final class Mafia {
    final List<String> ps, alive, votes = new ArrayList<>();
    final Map<String, String> role = new HashMap<>();
    final int m;
    String saved, lastSave;
    int night;
    Mafia(List<String> ps, int m) {
      this.ps = ps; this.m = m; alive = new ArrayList<>(ps);
      List<String> deck = new ArrayList<>(Collections.nCopies(m, MAF));
      deck.add(DOC); deck.add(DET);
      while (deck.size() < ps.size()) deck.add(CIT);
      deck = Logic.shuffled(deck);
      for (int i = 0; i < ps.size(); i++) role.put(ps.get(i), deck.get(i));
    }
    List<String> mafiaAlive() { List<String> l = new ArrayList<>(); for (String p : alive) if (role.get(p).equals(MAF)) l.add(p); return l; }
    void deal() {
      reveal(ps, 0, p -> {
        String r = role.get(p), mates = "";
        if (r.equals(MAF) && m > 1) { List<String> others = mafiaAlive(); others.remove(p); mates = "جماعتك: " + join(others); }
        String[] face = r.equals(MAF) ? new String[]{"🔪", "مافيا", "#8e2f3f"} : r.equals(DOC) ? new String[]{"💉", "دكتور", "#2f8a72"} : r.equals(DET) ? new String[]{"🔎", "محقق", "#35629c"} : new String[]{"🙂", "مواطن", "#b07a2c"};
        ui.flipCard(face[0], face[1], mates, face[2]);
      }, this::nightStart);
    }
    void nightStart() {
      night++; votes.clear(); saved = null;
      ui.screen("🌙 الليل", Games.this::quit);
      ui.overlay("night", "🌙", "الليل نزل...");
      ui.sound.ambient("crickets");
      ui.announce("night");
      ui.big("🌙");
      ui.text("الليلة " + night + ". الموبايل يدور على الأحياء بالترتيب.");
      ui.wide("ابدأ", true, () -> act(0));
    }
    void act(int i) {
      if (i >= alive.size()) { dawn(); return; }
      String p = alive.get(i), r = role.get(p);
      handoff(p, () -> {
        List<String> targets = new ArrayList<>(alive);
        String q = "منو تشك بيه؟";
        String info = "";
        if (r.equals(MAF)) {
          targets.removeAll(mafiaAlive());
          q = "اختار الضحية";
          List<String> mates = mafiaAlive(); mates.remove(p);
          if (!mates.isEmpty()) info = "جماعتك: " + join(mates) + (votes.isEmpty() ? "" : "\nاختياراتهم: " + join(votes));
        }
        if (r.equals(DOC)) { targets.remove(lastSave); q = "منو تنقذ؟"; }
        if (r.equals(DET)) { targets.remove(p); q = "منو تفحص؟"; }
        ui.screen(null, Games.this::quit);
        ui.big(r);
        ui.text(q);
        ui.muted(info);
        ui.grid(targets, 2, null, k -> {
          String t = targets.get(k);
          if (r.equals(MAF)) votes.add(t);
          if (r.equals(DOC)) saved = t;
          if (r.equals(DET) && role.get(t).equals(MAF)) ui.store.addStat("detective", Collections.singletonList(p));
          ui.screen(null, Games.this::quit);
          ui.big(r.equals(DET) ? (role.get(t).equals(MAF) ? t + " من المافيا 🔪" : t + " مو مافيا ✅") : "تسجّل اختيارك");
          ui.wide("تم، اخفي", true, () -> act(i + 1));
        });
      });
    }
    void dawn() {
      Map<String, Integer> count = new HashMap<>();
      for (String v : votes) count.merge(v, 1, Integer::sum);
      int top = Collections.max(count.values());
      List<String> best = new ArrayList<>();
      for (String k : count.keySet()) if (count.get(k) == top) best.add(k);
      String victim = Logic.any(best);
      lastSave = saved;
      boolean dead = !victim.equals(saved);
      if (dead) { if (alive.size() == ps.size()) ui.store.addStat("firstdead", Collections.singletonList(victim)); alive.remove(victim); ui.sound.bad(); }
      else { ui.sound.win(); for (String p : ps) if (role.get(p).equals(DOC)) ui.store.addStat("doctor", Collections.singletonList(p)); }
      ui.sound.ambient(null);
      ui.screen("☀️ طلع الصبح", Games.this::quit);
      ui.announce(dead ? "killed" : "saved");
      if (dead) { ui.face(victim, 120, -1); ui.shake(); }
      ui.big(dead ? "انقتل " + victim : "محد مات الليلة 🎉");
      ui.wide("كمّلوا", true, () -> next(this::day));
    }
    void next(Runnable go) {
      String w = Logic.mafiaWinner(mafiaAlive().size(), alive.size());
      if (w == null) { go.run(); return; }
      StringBuilder s = new StringBuilder();
      for (String p : ps) s.append(p).append(": ").append(role.get(p)).append('\n');
      List<String> winners = new ArrayList<>();
      for (String p : ps) if (role.get(p).equals(MAF) == w.equals("المافيا")) winners.add(p);
      List<String> mafia = new ArrayList<>();
      for (String p : ps) if (role.get(p).equals(MAF)) mafia.add(p);
      ui.unmask(Games.this::quit, "منو چان المافيا؟", "من المافيا 🔪", ps, mafia,
          () -> ui.finish("فازوا " + w + " 🏆", s.toString().trim(), winners, () -> mafia(ps)));
    }
    void day() {
      ui.screen("🗣️ النقاش والتصويت", Games.this::quit);
      ui.announce("vote");
      TextView t = ui.big("");
      ui.wide("⏯️ إيقاف / تشغيل", false, ui::togglePause);
      ui.text("منو طردتوا بالتصويت؟");
      ui.grid(alive, 2, null, k -> {
        String who = alive.get(k);
        ui.ask("تطردون " + who + "؟", () -> {
          alive.remove(who);
          boolean guilty = role.get(who).equals(MAF);
          List<String> cards = Arrays.asList(MAF, CIT, DOC, DET);
          Reveal.show(ui, Games.this::quit, who + " چان...", cards, null, cards.indexOf(role.get(who)),
              guilty ? "مسكتوا مافيا! 🎉" : "طردتوا " + role.get(who) + " 😬", guilty, () -> next(this::nightStart));
        });
      });
      ui.wide("بلا طرد", false, this::nightStart);
      ui.countdown(60 + alive.size() * 15, t, null);
    }
  }

  /* ---------- spy ---------- */
  void spy(List<String> ps) { spySetup(ps, 1, 5); }
  private void spySetup(List<String> ps, int n, int minutes) {
    ui.screen("🥷 إعداد الجولة", this::quit);
    ui.text("الوقت بالدقايق");
    List<Integer> times = Arrays.asList(3, 5, 8, 10);
    ui.grid(Arrays.asList("3", "5", "8", "10"), 4, Collections.singletonList(times.indexOf(minutes)), i -> spySetup(ps, n, times.get(i)));
    if (ps.size() >= 7) {
      ui.text("عدد الجواسيس");
      ui.grid(Arrays.asList("1", "2"), 2, Collections.singletonList(n - 1), i -> spySetup(ps, i + 1, minutes));
    }
    ui.wide("وزّع", true, () -> spyRun(ps, n, minutes));
  }
  private void spyRun(List<String> ps, int n, int minutes) {
    List<Store.Word> pool = new ArrayList<>();
    for (String[] s : Data.SPY) pool.add(new Store.Word("spy", s[0], s[1]));
    Store.Word place = ui.store.pick(pool, 1).get(0);
    List<String> spies = new ArrayList<>(Logic.shuffled(ps).subList(0, n)), left = new ArrayList<>(spies);
    List<String> jobs = new ArrayList<>(Arrays.asList(place.tags.split("،")));
    jobs.addAll(Arrays.asList(place.tags.split("،")));
    jobs = Logic.shuffled(jobs);
    Map<String, String> job = new HashMap<>();
    for (int i = 0; i < ps.size(); i++) job.put(ps.get(i), jobs.get(i));
    String first = Logic.any(ps);
    reveal(ps, 0, p -> {
      if (spies.contains(p)) ui.flipCard("🥷", "إنت الجاسوس", "حاول تعرف المكان", "#3d3a55");
      else ui.flipCard("📍", place.text, "دورك: " + job.get(p), "#2f8a72");
    }, () -> {
      ui.screen("🥷 الأسئلة", this::quit);
      TextView t = ui.big("");
      ui.wide("⏯️ إيقاف / تشغيل", false, ui::togglePause);
      ui.text("يبلش بالسؤال: " + first);
      ui.wide("صوّتوا هسه", true, () -> spyVote(ps, spies, left, place.text));
      ui.wide("آني الجاسوس وأريد أخمن المكان", false, () -> {
        List<String> others = new ArrayList<>();
        for (String[] s : Data.SPY) if (!s[0].equals(place.text)) others.add(s[0]);
        List<String> opts = new ArrayList<>(Logic.shuffled(others).subList(0, 7));
        opts.add(place.text);
        List<String> mixed = Logic.shuffled(opts);
        ui.screen("خمّن المكان", this::quit);
        ui.grid(mixed, 2, null, i -> {
          boolean right = mixed.get(i).equals(place.text);
          spyEnd(ps, spies, place.text, right, right ? "الجاسوس عرف المكان." : "خمّن «" + mixed.get(i) + "» وطلع غلط.");
        });
      });
      ui.countdown(minutes * 60, t, () -> spyVote(ps, spies, left, place.text));
    });
  }
  private void spyVote(List<String> ps, List<String> spies, List<String> left, String place) {
    ui.screen("🗳️ التصويت", this::quit);
    ui.text("اتفقوا: منو الجاسوس؟");
    /* a spy who was already caught is off the list, so tapping him again can't hand the spies the game */
    List<String> suspects = new ArrayList<>(ps);
    for (String s : spies) if (!left.contains(s)) suspects.remove(s);
    ui.grid(suspects, 2, null, i -> {
      String who = suspects.get(i);
      ui.ask("متأكدين من " + who + "؟", () -> {
        if (!left.remove(who)) spyEnd(ps, spies, place, true, who + " بريء.");
        else if (left.isEmpty()) spyEnd(ps, spies, place, false, "كشفتوهم.");
        else { ui.toast("صح! " + who + " جاسوس. بعد باقي واحد."); spyVote(ps, spies, left, place); }
      });
    });
  }
  private void spyEnd(List<String> ps, List<String> spies, String place, boolean spyWon, String why) {
    if (spyWon) { ui.sound.bad(); ui.store.addStat("liar", spies); } else ui.sound.win();
    List<String> winners = new ArrayList<>(spyWon ? spies : ps);
    if (!spyWon) winners.removeAll(spies);
    ui.unmask(this::quit, "منو الجاسوس؟", "هو الجاسوس 🥷", ps, spies,
        () -> ui.finish(spyWon ? "فاز الجاسوس 🥷" : "انمسك الجاسوس 🎉", why + "\nالمكان: " + place + "\nالجاسوس: " + join(spies), winners, () -> spy(ps)));
  }

  /* ---------- bara al-salfa ---------- */
  private boolean hasWords(String cat) {
    for (Store.Word w : ui.store.words()) if (w.cat.equals(cat)) return true;
    return false;
  }
  void outsider(List<String> ps) { outSetup(ps, zeros(ps)); }
  private void outSetup(List<String> ps, Map<String, Integer> sc) {
    List<Store.Cat> cats = ui.store.cats();
    cats.removeIf(c -> c.id.equals("actions") || !hasWords(c.id));
    List<String> names = new ArrayList<>();
    for (Store.Cat c : cats) names.add(c.icon + " " + c.name);
    ui.screen("🤷 اختار التصنيف", this::quit);
    ui.wide("🎲 عشوائي", true, () -> outRun(ps, Logic.any(cats), sc));
    ui.grid(names, 2, null, i -> outRun(ps, cats.get(i), sc));
  }
  private void outRun(List<String> ps, Store.Cat cat, Map<String, Integer> sc) {
    List<Store.Word> pool = ui.store.words();
    pool.removeIf(w -> !w.cat.equals(cat.id));
    Store.Word word = ui.store.pick(pool, 1).get(0);
    String out = Logic.any(ps);
    List<String> order = Logic.shuffled(ps);
    reveal(ps, 0, p -> {
      if (p.equals(out)) ui.flipCard("🤷", "إنت برة السالفة", "التصنيف: " + cat.name, "#c0573e");
      else ui.flipCard(cat.icon, word.text, cat.name, "#35629c");
    }, () -> outAsk(ps, order, 0, () -> outVote(ps, 0, new HashMap<>(), out, word, pool, sc)));
  }
  private void outAsk(List<String> ps, List<String> order, int q, Runnable vote) {
    if (q >= order.size()) {
      ui.screen("💬 أسئلة حرة", this::quit);
      ui.text("أي واحد يسأل أي واحد. من تخلصون صوّتوا.");
      TextView t = ui.timer();
      ui.wide("التصويت بالسر", true, vote);
      ui.countdown(120, t, null);
      return;
    }
    ui.screen("❓ الأسئلة", this::quit);
    ui.muted((q + 1) + " من " + order.size());
    ui.big(order.get(q));
    ui.text("يسأل");
    ui.big(order.get((q + 1) % order.size()));
    ui.wide("التالي", true, () -> outAsk(ps, order, q + 1, vote));
  }
  private void outVote(List<String> ps, int i, Map<String, String> votes, String out, Store.Word word, List<Store.Word> pool, Map<String, Integer> sc) {
    if (i < ps.size()) {
      String p = ps.get(i);
      handoff(p, () -> {
        List<String> others = new ArrayList<>(ps);
        others.remove(p);
        ui.screen("منو برة السالفة؟", this::quit);
        ui.grid(others, 2, null, k -> { votes.put(p, others.get(k)); outVote(ps, i + 1, votes, out, word, pool, sc); });
      });
      return;
    }
    Map<String, Integer> tally = new HashMap<>();
    for (String v : votes.values()) tally.merge(v, 1, Integer::sum);
    int top = Collections.max(tally.values());
    boolean caught = tally.getOrDefault(out, 0) == top && Collections.frequency(tally.values(), top) == 1;
    List<String> others = new ArrayList<>();
    for (Store.Word w : pool) if (!w.id.equals(word.id)) others.add(w.text);
    others = Logic.shuffled(others);
    List<String> opts = new ArrayList<>(others.subList(0, Math.min(7, others.size())));
    opts.add(word.text);
    List<String> mixed = Logic.shuffled(opts);
    ui.unmask(this::quit, "منو برة السالفة؟", "برة السالفة 🤷", ps, Collections.singletonList(out), () -> {
      ui.screen("شنو السالفة؟", this::quit);
      ui.big(out);
      ui.text(caught ? "انكشفت! بس عندك فرصة تخمن السالفة." : "ما صوّتوا عليك 😎 خمّن السالفة.");
      ui.muted("الباقين لا تلمّحون 🤫");
      ui.grid(mixed, 2, null, k -> {
        boolean right = mixed.get(k).equals(word.text);
        if (right) add(sc, out, 1);
        if (!caught) add(sc, out, 2);
        for (String p : ps) if (out.equals(votes.get(p))) add(sc, p, 1);
        List<String> winners = new ArrayList<>();
        if (!caught) { winners.add(out); ui.store.addStat("liar", winners); }
        else for (String p : ps) if (out.equals(votes.get(p))) winners.add(p);
        ui.store.addWins(winners);
        ui.sound.win();
        result("برة السالفة: " + out, "السالفة: " + word.text + "\n" + (caught ? "انكشف" : "ما انكشف") + "، وتخمينه " + (right ? "صح ✅" : "غلط ❌") + "\n\n" + table(sc), () -> outSetup(ps, sc));
      });
    });
  }

  /* ---------- charades ---------- */
  void charades(List<String> ps) { actSetup(ps, 60, false, null); }
  private void actSetup(List<String> ps, int secs, boolean teams, String cat) {
    List<Store.Cat> cats = ui.store.cats();
    cats.removeIf(c -> !c.tags.contains("mime") || !hasWords(c.id));
    ui.screen("🎭 الإعداد", this::quit);
    ui.text("الوقت بالثواني");
    List<Integer> times = Arrays.asList(45, 60, 90);
    ui.grid(Arrays.asList("45", "60", "90"), 3, Collections.singletonList(times.indexOf(secs)), i -> actSetup(ps, times.get(i), teams, cat));
    if (ps.size() >= 4) ui.grid(Arrays.asList("فردي", "فريقين"), 2, Collections.singletonList(teams ? 1 : 0), i -> actSetup(ps, secs, i == 1, cat));
    ui.text("التصنيف");
    List<String> names = new ArrayList<>(Collections.singletonList("الكل"));
    int on = 0;
    for (int i = 0; i < cats.size(); i++) { names.add(cats.get(i).name); if (cats.get(i).id.equals(cat)) on = i + 1; }
    ui.grid(names, 3, Collections.singletonList(on), i -> actSetup(ps, secs, teams, i == 0 ? null : cats.get(i - 1).id));
    ui.wide("ابدأ", true, () -> new Charades(ps, secs, teams, cat).turnStart());
  }
  private final class Charades {
    final List<String> ps, order;
    final int secs;
    final boolean teams;
    final List<Store.Word> pool;
    final Map<String, Integer> sc;
    final String[] tn = {"الفريق الأول", "الفريق الثاني"};
    int turn, got, skips;
    Store.Word word;
    Charades(List<String> ps, int secs, boolean teams, String cat) {
      this.ps = ps; this.secs = secs; this.teams = teams;
      order = teams ? Logic.shuffled(ps) : ps;
      pool = ui.store.words();
      pool.removeIf(w -> !w.tags.contains("mime") || (cat != null && !w.cat.equals(cat)));
      sc = zeros(teams ? Arrays.asList(tn) : ps);
    }
    void turnStart() {
      String p = order.get(turn % order.size());
      ui.screen("🎭 الدور", Games.this::quit);
      ui.muted("الممثل");
      ui.big(p);
      if (teams) {
        for (int t = 0; t < 2; t++) {
          List<String> mine = new ArrayList<>();
          for (int i = t; i < order.size(); i += 2) mine.add(order.get(i));
          ui.text(tn[t] + ": " + join(mine));
        }
      }
      ui.card(table(sc));
      ui.wide("ابدأ دوري", true, () -> handoff(p, () -> { got = 0; skips = 3; word = ui.store.pick(pool, 1).get(0); play(p); }));
      ui.wide("إنهاء اللعبة", false, () -> {
        List<String> winners = new ArrayList<>();
        int top = Collections.max(sc.values());
        for (int i = 0; i < order.size() && top > 0; i++) if (sc.get(teams ? tn[i % 2] : order.get(i)) == top) winners.add(order.get(i));
        if (teams && !winners.isEmpty()) {
          List<String> names = Arrays.asList(tn);
          boolean draw = sc.get(tn[0]).equals(sc.get(tn[1]));
          Reveal.show(ui, Games.this::quit, "منو الفريق الفايز؟", names, null, sc.get(tn[0]) >= sc.get(tn[1]) ? 0 : 1,
              draw ? "تعادل 🤝" : "فاز " + tn[sc.get(tn[0]) > sc.get(tn[1]) ? 0 : 1] + " 🏆", true,
              () -> ui.finish("خلصت اللعبة 🏆", table(sc), winners, () -> charades(ps)));
          return;
        }
        ui.champion(Games.this::quit, ps, winners, () -> ui.finish("خلصت اللعبة 🏆", table(sc), winners, () -> charades(ps)));
      });
    }
    void play(String p) {
      ui.screen(null, Games.this::quit);
      TextView t = ui.big("");
      TextView w = ui.big(word.text);
      TextView info = ui.muted("");
      Runnable show = () -> { w.setText(word.text); info.setText("الصح: " + got + " · التبديل الباقي: " + skips); };
      show.run();
      Runnable scored = () -> { got++; ui.sound.tick(); word = ui.store.pick(pool, 1).get(0); show.run(); };
      ui.wide("✅ عرفوها", true, () -> {
        if (teams) { add(sc, tn[order.indexOf(p) % 2], 1); scored.run(); return; }
        List<String> others = new ArrayList<>(ps);
        others.remove(p);
        ui.dialog = new android.app.AlertDialog.Builder(ui).setTitle("منو حزرها؟").setItems(others.toArray(new String[0]), (d, k) -> {
          add(sc, p, 1); add(sc, others.get(k), 1); scored.run();
        }).show();
      });
      ui.wide("⏭️ بدّل", false, () -> { if (skips > 0) { skips--; word = ui.store.pick(pool, 1).get(0); show.run(); } });
      ui.wide("إنهاء الدور", false, this::finish);
      ui.countdown(secs, t, this::finish);
    }
    void finish() {
      turn++;
      ui.dismiss();
      ui.screen("انتهى الدور", Games.this::quit);
      ui.big(got + " ✅");
      ui.wide("التالي", true, this::turnStart);
    }
  }

  /* ---------- echo code ---------- */
  void echo(List<String> ps) { new Echo(ps).intro(); }
  private static final class Bid {
    final String player; final List<String> words;
    Bid(String p, List<String> w) { player = p; words = w; }
  }
  private final class Echo {
    final List<String> ps;
    final Map<String, Integer> sc;
    int round;
    String enc, guesser, clue;
    List<String> secret, board;
    final List<Bid> bids = new ArrayList<>();
    Echo(List<String> ps) { this.ps = ps; sc = zeros(ps); }
    void intro() {
      enc = ps.get(round % ps.size());
      guesser = ps.get((round + 1) % ps.size());
      ui.screen("📡 شفرة الصدى", Games.this::quit);
      ui.text("الجولة " + (round + 1) + "\nالمشفّر: " + enc + "\nالمخمّن: " + guesser);
      ui.card(table(sc));
      ui.wide("ابدأ", true, this::encode);
      if (round > 0) ui.wide("إنهاء اللعبة", false, () -> {
        List<String> winners = new ArrayList<>();
        int top = Collections.max(sc.values());
        for (String p : ps) if (top > 0 && sc.get(p) == top) winners.add(p);
        ui.champion(Games.this::quit, ps, winners, () -> ui.finish("خلصت اللعبة 🏆", table(sc), winners, () -> echo(ps)));
      });
    }
    void encode() {
      bids.clear();
      List<Store.Word> link = ui.store.words();
      link.removeIf(w -> !w.tags.contains("link"));
      secret = new ArrayList<>();
      for (Store.Word w : ui.store.pick(link, 2)) secret.add(w.text);
      Set<String> rest = new LinkedHashSet<>();
      for (Store.Word w : link) if (!secret.contains(w.text)) rest.add(w.text);
      List<String> b = new ArrayList<>(Logic.shuffled(rest).subList(0, 8));
      b.addAll(secret);
      board = Logic.shuffled(b);
      handoff(enc, () -> {
        ui.screen("📡 المشفّر", Games.this::quit);
        ui.muted("كلمتيك السريتين");
        ui.big(join(secret));
        ui.card("اللوحة: " + join(board));
        EditText in = ui.input("تلميح من كلمة وحدة", 1);
        ui.wide("ثبّت التلميح", true, () -> {
          String err = Logic.badClue(in.getText().toString(), secret);
          if (!err.isEmpty()) { ui.toast(err); return; }
          clue = in.getText().toString().trim();
          handoff(guesser, () -> choose(guesser, "🎯 التخمين", new ArrayList<>()));
        });
      });
    }
    void choose(String who, String title, List<Integer> sel) {
      ui.screen(title, Games.this::quit);
      ui.muted(who + " · التلميح");
      ui.big(clue);
      ui.grid(board, 2, sel, i -> {
        if (!sel.remove(Integer.valueOf(i))) sel.add(i);
        if (sel.size() > 2) sel.remove(0);
        choose(who, title, sel);
      });
      if (sel.size() == 2) ui.wide("ثبّت", true, () -> {
        List<String> words = Arrays.asList(board.get(sel.get(0)), board.get(sel.get(1)));
        for (Bid b : bids) if (b.words.containsAll(words)) { ui.toast("هذا الزوج مختار قبل، اختار غيره."); return; }
        bids.add(new Bid(who, words));
        challenge();
      });
      if (!bids.isEmpty()) ui.wide("رجوع", false, this::challenge);
    }
    void challenge() {
      ui.screen("⚡ قبل الكشف", Games.this::quit);
      ui.muted("التلميح");
      ui.big(clue);
      String[] kind = {"تخمين", "اعتراض", "تصعيد"};
      for (int i = 0; i < bids.size(); i++) ui.text(kind[i] + " " + bids.get(i).player + ": " + join(bids.get(i).words));
      List<String> who = new ArrayList<>(ps);
      who.remove(enc);
      for (Bid b : bids) who.remove(b.player);
      if (bids.size() < 3 && !who.isEmpty()) {
        String label = bids.size() == 1 ? "اعتراض (قيمته 2)" : "تصعيد (قيمته 3)";
        ui.text(label + ": منو يريد؟");
        ui.grid(who, 2, null, i -> choose(who.get(i), label, new ArrayList<>()));
      }
      ui.wide("اكشفوا 🔓", true, () -> Reveal.show(ui, Games.this::quit, "الكلمة السرية الأولى...", board, null, board.indexOf(secret.get(0)), secret.get(0), true,
          () -> Reveal.show(ui, Games.this::quit, "والثانية...", board, null, board.indexOf(secret.get(1)), secret.get(1), true, this::open)));
      ui.wide("🚫 تلميح مخالف", false, () -> ui.ask("متفقين التلميح مخالف؟ ينقص المشفّر نقطة.", () -> { add(sc, enc, -1); round++; intro(); }));
    }
    void open() {
      StringBuilder lines = new StringBuilder();
      for (int i = 0; i < bids.size(); i++) {
        Bid b = bids.get(i);
        int hit = 0;
        for (String w : b.words) if (secret.contains(w)) hit++;
        int d = i == 0 ? hit : hit == 2 ? i + 1 : -1;
        add(sc, b.player, d);
        if (i == 0) add(sc, enc, hit);
        lines.append(b.player).append(": ").append(hit).append("/2 (").append(d > 0 ? "+" : "").append(d).append(")\n");
      }
      round++;
      int top = Collections.max(sc.values());
      List<String> win = new ArrayList<>();
      for (String p : ps) if (sc.get(p) == top) win.add(p);
      boolean done = top >= 10 && win.size() == 1;
      if (done) { ui.sound.win(); ui.store.addWins(win); } else ui.sound.end();
      ui.screen("🔓 الكشف", Games.this::quit);
      ui.muted("الكلمتين");
      ui.big(join(secret));
      ui.card(lines.toString().trim());
      ui.card(table(sc));
      if (done) ui.big("فاز " + win.get(0) + " 🏆");
      ui.wide(done ? "لعبة جديدة" : "الجولة الجاية", true, done ? () -> echo(ps) : this::intro);
      ui.wide("الرئيسية", false, ui::home);
    }
  }
}
