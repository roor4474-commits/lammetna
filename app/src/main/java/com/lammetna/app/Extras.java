package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;

/* mhaibes, truth or dare, who among us, punishment wheel, leaderboard */
final class Extras {
  private final MainActivity ui;
  Extras(MainActivity ui) { this.ui = ui; }

  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }
  private String draw(String kind, String[] pool) {
    List<Store.Word> l = new ArrayList<>();
    for (String s : pool) l.add(new Store.Word(kind, s, ""));
    return ui.store.pick(l, 1).get(0).text;
  }

  /* ---------- mhaibes ---------- */
  void mhaibes(List<String> ps) {
    List<String> mix = Logic.shuffled(ps);
    List<List<String>> teams = new ArrayList<>();
    teams.add(new ArrayList<>());
    teams.add(new ArrayList<>());
    for (int i = 0; i < mix.size(); i++) teams.get(i % 2).add(mix.get(i));
    hide(ps, teams, new int[2], 0);
  }
  private static List<String> hands(List<String> team) {
    List<String> l = new ArrayList<>();
    for (String p : team) { l.add("✊ " + p + " يمين"); l.add("✊ " + p + " يسار"); }
    return l;
  }
  private void board(List<List<String>> t, int[] sc) {
    ui.card("الفريق الأول (" + sc[0] + "): " + String.join("، ", t.get(0)) + "\nالفريق الثاني (" + sc[1] + "): " + String.join("، ", t.get(1)));
  }
  private void hide(List<String> ps, List<List<String>> t, int[] sc, int side) {
    ui.announce("ring");
    String keeper = Logic.any(t.get(side));
    ui.screen("💍 محيبس", this::quit);
    ui.big("الفريق " + (side == 0 ? "الأول" : "الثاني") + " يضم");
    board(t, sc);
    ui.text("سلّم الموبايل لـ " + keeper + " والفريق الثاني يغمّض 👀");
    ui.wide("آني " + keeper + "، أضم المحبس", true, () -> {
      ui.screen("وين تضمه؟", this::quit);
      List<String> h = hands(t.get(side));
      ui.grid(h, 2, null, i -> {
        ui.screen(null, this::quit);
        ui.pop(ui.big("💍 انضم"));
        ui.text("سلّم الموبايل للفريق الثاني.");
        ui.wide("يلا دوّروا", true, () -> seek(ps, t, sc, side, i, new HashSet<>()));
      });
    });
  }
  private void seek(List<String> ps, List<List<String>> t, int[] sc, int side, int ring, Set<Integer> open) {
    List<String> h = hands(t.get(side));
    ui.screen("💍 وين المحبس؟", this::quit);
    ui.muted("«طَك» تفتح إيد فارغة. «جيب» يعني المحبس هنا.");
    for (int i = 0; i < h.size(); i++) {
      if (open.contains(i)) continue;
      final int k = i;
      LinearLayout r = ui.row();
      r.addView(ui.label(h.get(i), 17, ui.color(Ui.TEXT)), new LinearLayout.LayoutParams(0, -2, 1));
      r.addView(ui.button("طَك", false, () -> {
        if (k == ring) { over(ps, t, sc, side, side, "طكّيتوا على المحبس! 😂", h.get(ring)); return; }
        open.add(k);
        ui.sound.tick(); ui.buzz(40);
        seek(ps, t, sc, side, ring, open);
      }), new LinearLayout.LayoutParams(ui.dp(80), -2));
      r.addView(ui.button("جيب", true, () -> over(ps, t, sc, side, k == ring ? 1 - side : side, k == ring ? "جبتوه! 🎉" : "مو هنا 😅", h.get(ring))), new LinearLayout.LayoutParams(ui.dp(80), -2));
      ui.page.addView(r, new LinearLayout.LayoutParams(-1, -2));
    }
  }
  private void over(List<String> ps, List<List<String>> t, int[] sc, int side, int winner, String what, String where) {
    sc[winner]++;
    List<String> h = hands(t.get(side));
    int[] looks = new int[h.size()];
    for (int i = 0; i < looks.length; i++) looks[i] = ui.faceOf(t.get(side).get(i / 2));
    int ring = h.indexOf(where);
    String owner = t.get(side).get(ring / 2), hand = ring % 2 == 0 ? "اليمين" : "اليسار";
    Reveal.show(ui, this::quit, "المحبس چان وين؟", h, looks, ring, what + "\nالمحبس چان بإيد " + owner + " " + hand, winner != side, () -> {
      if (sc[winner] >= 5) { ui.finish("فاز الفريق " + (winner == 0 ? "الأول" : "الثاني") + " 🏆", sc[0] + " — " + sc[1], t.get(winner), () -> mhaibes(ps)); return; }
      ui.screen("💍 محيبس", this::quit);
      ui.big(what);
      ui.text("المحبس كان: " + where);
      board(t, sc);
      /* the team that finds the ring hides it next */
      ui.wide("الجولة الجاية", true, () -> hide(ps, t, sc, winner));
    });
  }

  /* ---------- truth or dare ---------- */
  void truth(List<String> ps) {
    ui.screen("🔥 صراحة لو تحدي", this::quit);
    ui.text("اختاروا الدرجة");
    ui.wide("👨‍👩‍👧 للأهل", true, () -> truthTurn(ps, false, 0));
    ui.wide("🧢 للشباب", false, () -> truthTurn(ps, true, 0));
  }
  private void truthTurn(List<String> ps, boolean youth, int n) {
    String p = ps.get(n % ps.size());
    ui.screen("🔥 صراحة لو تحدي", this::quit);
    ui.face(p, 130);
    ui.big(p);
    ui.wide("💬 صراحة", true, () -> truthCard(ps, youth, n, draw("tr", youth ? Bank.TRUTH_YOUTH : Bank.TRUTH_FAMILY)));
    ui.wide("⚡ تحدي", false, () -> truthCard(ps, youth, n, draw("dr", youth ? Bank.DARE_YOUTH : Bank.DARE_FAMILY)));
  }
  private void truthCard(List<String> ps, boolean youth, int n, String text) {
    ui.screen("🔥 " + ps.get(n % ps.size()), this::quit);
    ui.pop(ui.question(text));
    ui.wide("✅ سوّاها، التالي", true, () -> truthTurn(ps, youth, n + 1));
    ui.wide("🎡 رفض؟ عجلة العقوبات", false, () -> wheel(() -> truthTurn(ps, youth, n + 1)));
  }

  /* ---------- who among us ---------- */
  void likely(List<String> ps) { likelyRound(ps); }
  private void likelyRound(List<String> ps) {
    String q = "منو بينا أكثر واحد " + draw("lk", Bank.LIKELY);
    ui.screen("👀 منو بينا؟", this::quit);
    ui.question(q);
    ui.muted("كل واحد يصوت بالسر");
    ui.wide("ابدأوا التصويت", true, () -> vote(ps, q, 0, new HashMap<>()));
    ui.wide("🔄 سؤال ثاني", false, () -> likelyRound(ps));
  }
  private void vote(List<String> ps, String q, int i, Map<String, Integer> tally) {
    if (i < ps.size()) {
      ui.screen("👀 دور " + ps.get(i), this::quit);
      ui.text(q);
      ui.grid(ps, 2, null, k -> { tally.merge(ps.get(k), 1, Integer::sum); cover(ps, q, i + 1, tally); });
      return;
    }
    int top = Collections.max(tally.values());
    List<String> most = new ArrayList<>();
    for (String p : ps) if (tally.getOrDefault(p, 0) == top) most.add(p);
    int[] looks = new int[ps.size()];
    for (int k = 0; k < looks.length; k++) looks[k] = ui.faceOf(ps.get(k));
    Reveal.show(ui, this::quit, q, ps, looks, ps.indexOf(most.get(0)), String.join("، ", most) + " 😂", true, () -> likelyResult(ps, q, most, top));
  }
  private void likelyResult(List<String> ps, String q, List<String> most, int top) {
    ui.screen("👀 النتيجة", this::quit);
    ui.muted(q);
    ui.pop(ui.big(String.join("، ", most) + " 😂"));
    ui.text(top + " أصوات");
    ui.wide("سؤال جديد", true, () -> likelyRound(ps));
    ui.wide("الرئيسية", false, ui::home);
  }
  private void cover(List<String> ps, String q, int next, Map<String, Integer> tally) {
    if (next >= ps.size()) { vote(ps, q, next, tally); return; }
    ui.screen(null, this::quit);
    ui.big("📱");
    ui.text("سلّم الموبايل لـ " + ps.get(next));
    ui.wide("استلمت", true, () -> vote(ps, q, next, tally));
  }

  /* ---------- punishment wheel ---------- */
  void wheel(Runnable back) {
    ui.screen("🎡 عجلة العقوبات", back);
    final float[] angle = {0};
    final boolean[] spinning = {false};
    final String[] colors = {"#e8786b", "#e9a23b", "#3fa796", "#8a79bd"};
    int n = Bank.PENALTY.length;
    View v = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s); }
      @Override protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f, r = cx * .9f, step = 360f / n;
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < n; i++) {
          p.setColor(Color.parseColor(colors[i % 4]));
          c.drawArc(cx - r, cx - r, cx + r, cx + r, angle[0] + i * step, step, true, p);
          double a = Math.toRadians(angle[0] + (i + .5f) * step);
          p.setColor(Color.WHITE);
          p.setTextSize(r * .11f);
          c.drawText(String.valueOf(i + 1), cx + (float) Math.cos(a) * r * .75f - r * .04f, cx + (float) Math.sin(a) * r * .75f + r * .04f, p);
        }
        p.setColor(Color.parseColor("#4a3142"));
        c.drawCircle(cx, cx, r * .12f, p);
        /* pointer at the top */
        c.drawCircle(cx, cx - r, r * .07f, p);
      }
    };
    ui.page.addView(v, new LinearLayout.LayoutParams(-1, -2));
    TextView out = ui.big("");
    ui.wide("فر العجلة", true, () -> {
      if (spinning[0]) return;
      spinning[0] = true;
      out.setText("");
      final float from = angle[0] % 360, total = 1440 + Logic.R.nextInt(360);
      final int[] frame = {0};
      new Runnable() {
        @Override public void run() {
          float t = ++frame[0] / 90f, ease = 1 - (1 - t) * (1 - t) * (1 - t);
          angle[0] = from + total * ease;
          v.invalidate();
          if (frame[0] % 6 == 0) ui.sound.click();
          if (frame[0] < 90) { v.postDelayed(this, 30); return; }
          spinning[0] = false;
          float top = ((270 - angle[0]) % 360 + 360) % 360;
          int i = (int) (top / (360f / n)) % n;
          out.setText((i + 1) + ". " + Bank.PENALTY[i]);
          ui.pop(out);
          ui.sound.win(); ui.buzz(200);
        }
      }.run();
    });
  }

  /* ---------- leaderboard ---------- */
  void leaderboard() {
    ui.screen("🏆 بطل اللمة", ui::home);
    Map<String, Integer> sc = ui.store.wins();
    if (sc.isEmpty()) { ui.text("بعد محد فاز. العبوا أول!"); return; }
    List<String> names = new ArrayList<>(sc.keySet());
    names.sort((a, b) -> sc.get(b) - sc.get(a));
    List<String> best3 = new ArrayList<>(names.subList(0, Math.min(3, names.size())));
    int[] looks = new int[best3.size()];
    for (int i = 0; i < looks.length; i++) looks[i] = ui.store.face(best3.get(i));
    ui.page.addView(new Podium(ui, best3, looks), new android.widget.LinearLayout.LayoutParams(-1, -2));
    String[] medal = {"🥇", "🥈", "🥉"};
    for (int i = 0; i < names.size(); i++) {
      String n = names.get(i);
      ui.card((i < 3 ? medal[i] : (i + 1) + ".") + "  " + n + "   —   " + sc.get(n) + " فوز");
    }
    String[][] titles = {{"wins", "👑 بطل اللمة"}, {"liar", "🤥 أكبر چذاب"}, {"doctor", "💉 دكتور الحارة"}, {"detective", "🔎 المحقق"}, {"firstdead", "⚰️ أول واحد يموت"}, {"luck", "🍀 أبو الحظ"}};
    StringBuilder all = new StringBuilder();
    List<String> champions = new ArrayList<>();
    for (String[] t : titles) {
      Map<String, Integer> m = t[0].equals("wins") ? sc : ui.store.stat(t[0]);
      if (m.isEmpty()) continue;
      String best = Collections.max(m.entrySet(), Map.Entry.comparingByValue()).getKey();
      if (t[0].equals("wins")) champions.add(best);
      all.append(t[1]).append(": ").append(best).append('\n');
    }
    ui.text("ألقاب السهرة");
    ui.card(all.toString().trim());
    ui.confetti();
    ui.wide("📤 شارك ألقاب السهرة", true, () -> Share.result(ui, "ألقاب السهرة", all.toString(), champions));
    ui.wide("تصفير للسهرة الجاية", false, () -> ui.ask("تصفّر النقاط؟", () -> { ui.store.clearWins(); leaderboard(); }));
  }
}
