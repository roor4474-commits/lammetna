package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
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
  private static final String[] PACK_ICON = {"globe", "history", "ball", "cup", "swords", "house", "die"};
  private void versus() {
    ui.screen(null, this::quit);
    ui.announce("thirty");
    ui.buzz(200);
    final long begin = System.currentTimeMillis();
    View vs = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, Math.round(s * 1.5f)); }
      @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), u = w / 100f, t = Math.min(1f, (System.currentTimeMillis() - begin) / 700f), slide = (1 - t) * (1 - t) * w;
        p.setTypeface(Pic.bold(ui));
        p.setTextAlign(Paint.Align.CENTER);
        Glossy.paint(c, p, 0xff1d3b4a, 0, 0, w, h, 7 * u, 2 * u);
        Pic.draw(ui, c, "trophy", 50 * u, 22 * u, 34 * u);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xffffc83d);
        p.setTextSize(15 * u);
        c.drawText("تحدي 30", 50 * u, 56 * u, p);
        for (int i = 0; i < 2; i++) {
          float x = (i == 0 ? 76 : 24) * u + (i == 0 ? slide : -slide);
          Glossy.paint(c, p, ScoreBar.SIDE[i], x - 20 * u, 85 * u, x + 20 * u, 125 * u, 5 * u, 2 * u);
          p.setColor(0xffffc83d);
          c.drawCircle(x, 83 * u, 18 * u, p);
          Face.draw(c, p, x, 83 * u, 16 * u, ui.store.face(ps.get(i)));
          p.setStyle(Paint.Style.FILL);
          p.setColor(0xffffffff);
          float size = 8 * u;
          p.setTextSize(size);
          while (p.measureText(ps.get(i)) > 36 * u && size > 4 * u) p.setTextSize(size -= u * .5f);
          c.drawText(ps.get(i), x, 115 * u, p);
        }
        p.setColor(0xffffffff);
        c.drawCircle(50 * u, 98 * u, 7.5f * u, p);
        p.setColor(0xffe0463c);
        p.setTextSize(7 * u);
        c.drawText("VS", 50 * u, 100.5f * u, p);
        p.setColor(0xccffffff);
        p.setTextSize(4.5f * u);
        c.drawText("الموبايل عند الحكم", 50 * u, 140 * u, p);
        if (t < 1) postInvalidateDelayed(16);
      }
    };
    ui.page.addView(vs, new LinearLayout.LayoutParams(-1, -2));
    ui.wide("اختاروا الأقسام", true, this::choose);
  }
  /* the round being played, for the trail at the top */
  private int stage;
  private ScoreBar header(String title) {
    ui.screen(title, this::quit);
    ui.page.addView(new Rounds(ui, stage), space(10));
    ScoreBar v = new ScoreBar(ui, ps, score);
    ui.page.addView(v, space(4));
    return v;
  }
  private LinearLayout.LayoutParams space(int top) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = ui.dp(top);
    return p;
  }
  private GradientDrawable box(int fill, int edge, int radius) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(fill);
    g.setCornerRadius(ui.dp(radius));
    if (edge != 0) g.setStroke(ui.dp(3), edge);
    return g;
  }
  private Tile tile(int kind, String icon, String label, int colour, int number, Runnable r) {
    Tile t = new Tile(ui, kind, icon, label.replaceFirst("^[^\\p{L}\\p{N}−]+", ""), colour, number);
    ui.dress(t, label, false, r);
    t.setBackgroundColor(0);
    t.setElevation(0);
    return t;
  }
  private Tile action(String icon, String label, int role, Runnable r) {
    Tile t = tile(Tile.ACTION, icon, label, ui.color(role), 0, r);
    ui.page.addView(t, space(10));
    return t;
  }
  /* equal columns, right to left */
  private List<Tile> columns(LinearLayout into, List<Tile> tiles, int n) {
    LinearLayout r = null;
    for (int i = 0; i < tiles.size(); i++) {
      if (i % n == 0) { r = ui.row(); r.setBaselineAligned(false); into.addView(r, space(8)); }
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(ui.dp(4));
      p.setMarginEnd(ui.dp(4));
      r.addView(tiles.get(i), p);
    }
    for (int i = tiles.size(); r != null && i % n != 0; i++) r.addView(new View(ui), new LinearLayout.LayoutParams(0, 1, 1));
    return tiles;
  }
  /* a gold ribbon sitting on top of a framed card */
  private void question(String ribbon, String text) {
    TextView tag = ui.label(ribbon, 14, 0xff3a2a10);
    tag.setTypeface(Pic.bold(ui));
    tag.setBackground(box(0xffffc83d, 0, 14));
    tag.setPadding(ui.dp(18), ui.dp(2), ui.dp(18), ui.dp(4));
    tag.setElevation(ui.dp(6));
    LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
    tp.gravity = Gravity.CENTER_HORIZONTAL;
    tp.topMargin = ui.dp(12);
    ui.page.addView(tag, tp);
    TextView q = ui.label(text, 22, ui.color(Ui.TEXT));
    q.setTypeface(Pic.bold(ui));
    q.setGravity(Gravity.CENTER);
    q.setBackground(box(ui.color(Ui.CARD), 0xffffc83d, 24));
    q.setPadding(ui.dp(16), ui.dp(22), ui.dp(16), ui.dp(16));
    q.setElevation(ui.dp(4));
    ui.page.addView(q, space(-14));
  }
  /* the tray that holds what only the judge reads */
  private LinearLayout tray(String title) {
    LinearLayout box = new LinearLayout(ui);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setBackground(box(0xff1d3b4a, 0, 24));
    box.setPadding(ui.dp(6), ui.dp(8), ui.dp(6), ui.dp(14));
    TextView h = ui.label(title, 15, 0xffffd978);
    h.setTypeface(Pic.bold(ui));
    h.setGravity(Gravity.CENTER);
    box.addView(h, new LinearLayout.LayoutParams(-1, -2));
    ui.page.addView(box, space(14));
    return box;
  }
  private List<Tile> answers(Lists.Topic t, List<String> items, java.util.function.IntConsumer tap) {
    LinearLayout box = tray("🔒 الأجوبة للحكم · " + t.items.length + (t.complete ? " جواب" : " مثال"));
    if (!t.note.isEmpty()) {
      TextView note = ui.label(t.note, 12, 0xccffffff);
      note.setGravity(Gravity.CENTER);
      box.addView(note, new LinearLayout.LayoutParams(-1, -2));
    }
    List<Tile> made = new ArrayList<>();
    for (int i = 0; i < items.size(); i++) {
      final int k = i;
      made.add(tile(Tile.ANSWER, null, items.get(i), ui.color(Ui.CARD), i + 1, () -> tap.accept(k)));
    }
    return columns(box, made, 2);
  }
  /* a card for one round: big picture, name, how it goes */
  private void intro(String title, String body, Runnable go) {
    ui.screen("تحدي 30", this::quit);
    ui.page.addView(new Rounds(ui, stage), space(10));
    ui.page.addView(new ScoreBar(ui, ps, score), space(4));
    String icon = title.startsWith("الجولة") ? Rounds.ICON[stage] : title.startsWith("خلص") ? "watch" : title.startsWith("تعادل") ? "swords" : "party";
    LinearLayout hero = new LinearLayout(ui);
    hero.setOrientation(LinearLayout.VERTICAL);
    hero.setBackground(box(ui.color(Ui.CARD), 0xffffc83d, 28));
    hero.setElevation(ui.dp(5));
    hero.setPadding(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(14));
    View art = new View(ui) {
      @Override protected void onMeasure(int w, int h) { setMeasuredDimension(MeasureSpec.getSize(w), ui.dp(84)); }
      @Override protected void onDraw(Canvas c) { Pic.draw(ui, c, icon, getWidth() / 2f, getHeight() / 2f, getHeight()); }
    };
    hero.addView(art, new LinearLayout.LayoutParams(-1, -2));
    TextView h = ui.label(title.replaceFirst("\\s*[^\\p{L}\\p{N}!]+$", ""), 26, ui.color(Ui.TEXT));
    h.setTypeface(Pic.bold(ui));
    h.setGravity(Gravity.CENTER);
    hero.addView(h, space(6));
    TextView b = ui.label(body, 15, ui.color(Ui.MUTED));
    b.setGravity(Gravity.CENTER);
    hero.addView(b, space(4));
    ui.page.addView(hero, space(12));
    ui.pop(hero);
    action(null, "يلا", Ui.ACCENT, go);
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
    List<Tile> picks = new ArrayList<>();
    List<Integer> on = new ArrayList<>();
    for (int i = 0; i < Packs.ALL.length; i++) {
      boolean yes = (mask & 1 << i) != 0;
      final int k = i;
      String name = Packs.ALL[i][1].replaceFirst("^[^\\p{L}]+", "");
      picks.add(tile(Tile.PICK, PACK_ICON[i % PACK_ICON.length], name, ui.color(Ui.CARD), 0, () -> { ui.store.number("t30packs", mask ^ 1 << k); choose(); }).on(yes));
      if (yes) on.add(i);
    }
    columns(ui.page, picks, 2);
    int all = (1 << Packs.ALL.length) - 1;
    ui.wide(mask == all ? "شيل الكل" : "اختار الكل", false, () -> { ui.store.number("t30packs", mask == all ? 0 : all); choose(); });
    if (on.isEmpty()) { ui.muted("اختاروا قسم واحد على الأقل."); return; }
    ui.wide("يلا نبدي (" + on.size() + ")", true, () -> {
      packs.clear();
      for (int i : on) packs.add(Packs.ALL[i][0]);
      Collections.shuffle(packs, Logic.R);
      asked = 0;
      stage = 0;
      round1(0);
    });
  }
  /* ---------- 1: what do you know ---------- */
  private void round1(int q) {
    if (q >= 3) { stage = 1; intro("الجولة 2: المزاد 💰", "كل واحد يگول شكد يگدر يعدد، ويتزايدون لحد ما واحد يگول للثاني «اشتغل».\nوقدامه 30 ثانية يعددهن.", () -> round2(0)); return; }
    if (q == 0) { intro("الجولة 1: ماذا تعرف 🧠", "بالدور، كل واحد يعطي شغلة. ثلاث سترايكات يخسر السؤال.\nولكل واحد باص واحد بكل سؤال. ثلاث أسئلة.\nإذا خلصتوا كل الأجوبة، كل واحد ياخذ نقطة.\n\nالحكم يضغط على الجواب اللي ينگال.", () -> ask1(0)); return; }
    ask1(q);
  }
  private void ask1(int q) { by.clear(); list(q, q % 2, topic("t1"), new int[2], new boolean[]{true, true}, new ArrayList<>()); }
  /* said holds the accepted answers, "" for one that was not on the list */
  private void list(int q, int turn, Lists.Topic topic, int[] strikes, boolean[] pass, List<String> said) {
    stage = 0;
    header("ماذا تعرف " + (q + 1) + " من 3").round(turn, strikes, pass);
    question("السؤال " + (q + 1) + " · انعدّت " + said.size(), "عدّد: " + topic.title);
    Tile miss = tile(Tile.ACTION, "cross", "❌ سترايك", ui.color(Ui.DANGER), 0, () -> {
      strikes[turn]++;
      ui.sound.bad(); ui.buzz(150);
      if (strikes[turn] >= 3) {
        point(1 - turn, 1);
        intro(ps.get(1 - turn) + " أخذ السؤال 👏", ps.get(turn) + " صارله ثلاث سترايكات.", () -> round1(q + 1));
      } else list(q, 1 - turn, topic, strikes, pass, said);
    });
    List<Tile> controls = new ArrayList<>();
    if (pass[turn]) controls.add(tile(Tile.ACTION, "next", "⏭️ باص", ui.color(Ui.ALT), 0, () -> { pass[turn] = false; list(q, 1 - turn, topic, strikes, pass, said); }));
    controls.add(miss);
    columns(ui.page, controls, controls.size());
    List<String> left = new ArrayList<>(Arrays.asList(topic.items));
    left.removeAll(said);
    if (left.isEmpty()) action("party", "🤝 خلصت الأجوبة: نقطة لكل واحد", Ui.ACCENT, () -> split(q));
    answers(topic, left, i -> {
      said.add(left.get(i)); by.add(turn); ui.sound.tick();
      /* every answer of a full list is taken: nobody can lose the question any more */
      if (topic.complete && left.size() == 1) allSaid(q, 1 - turn, topic, strikes, pass, said);
      else list(q, 1 - turn, topic, strikes, pass, said);
    });
    action("check", "✅ صح (مو بالقائمة)", Ui.ACCENT, () -> { said.add(""); by.add(turn); ui.sound.tick(); list(q, 1 - turn, topic, strikes, pass, said); });
    if (!said.isEmpty()) action("undo", "↩️ رجّع آخر جواب", Ui.SLATE, () -> { said.remove(said.size() - 1); list(q, by.remove(by.size() - 1), topic, strikes, pass, said); });
    else action("undo", "🔄 غيّر السؤال", Ui.SLATE, () -> list(q, turn, topic("t1"), strikes, pass, said));
  }
  private void allSaid(int q, int turn, Lists.Topic topic, int[] strikes, boolean[] pass, List<String> said) {
    header("ماذا تعرف " + (q + 1) + " من 3");
    question("برافو 👏", "خلصتوا كل الأجوبة، كل واحد ياخذ نقطة.");
    action("check", "✅ تمام، نقطة لكل واحد", Ui.ACCENT, () -> split(q));
    action("undo", "↩️ رجّع آخر جواب", Ui.SLATE, () -> { said.remove(said.size() - 1); list(q, by.remove(by.size() - 1), topic, strikes, pass, said); });
  }
  private void split(int q) {
    point(0, 1);
    point(1, 1);
    round1(q + 1);
  }

  /* ---------- 2: auction ---------- */
  private void round2(int q) {
    if (q >= 3) { stage = 2; intro("الجولة 3: الجرس 🔔", "10 أسئلة سريعة. أسرع واحد يجاوب صح ياخذ النقطة.", () -> quiz(false, 0)); return; }
    bid(q, topic("t2"), 0, -1);
  }
  private void bid(int q, Lists.Topic topic, int amount, int leader) {
    stage = 1;
    header("المزاد " + (q + 1) + " من 3").bid(leader, amount);
    question(leader < 0 ? "منو يبدي المزايدة؟" : ps.get(leader) + " يگول: أعدد " + amount, topic.title);
    List<Tile> plus = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      final int who = i;
      plus.add(tile(Tile.ACTION, "hammer", ps.get(i) + "  +1", ScoreBar.SIDE[i], 0, () -> {
        if (topic.complete && amount >= topic.items.length) { ui.toast("الأجوبة كلها " + topic.items.length + " بس."); return; }
        bid(q, topic, amount + 1, who);
      }));
    }
    columns(ui.page, plus, 2);
    if (leader >= 0) {
      action("fire", "🗣️ " + ps.get(1 - leader) + " گال: اشتغل!", Ui.WARN, () -> ready(q, topic, amount, leader));
      if (amount > 1) action("undo", "−1 تصحيح", Ui.SLATE, () -> bid(q, topic, amount - 1, leader));
    } else action("undo", "🔄 غيّر السؤال", Ui.SLATE, () -> bid(q, topic("t2"), 0, -1));
    answers(topic, Arrays.asList(topic.items), i -> { });
  }
  private void ready(int q, Lists.Topic topic, int need, int who) {
    header("جاهز؟").bid(who, need);
    question(ps.get(who) + "، جاهز؟", "عدّد " + need + " من: " + topic.title + "\nخلال 30 ثانية");
    action("watch", "⏱️ ابدأ الوقت", Ui.ACCENT, () -> counting(q, topic, need, who));
  }
  private void counting(int q, Lists.Topic topic, int need, int who) {
    header("المزاد").bid(who, need);
    question(ps.get(who) + " يعدد", "عدّد: " + topic.title);
    TextView clock = ui.timer();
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
    List<Tile> tiles = new ArrayList<>();
    tiles.addAll(answers(topic, Arrays.asList(topic.items), i -> {
      if (over[0]) return;
      boolean on = !marked.remove(i);
      if (on) { marked.add(i); ui.sound.tick(); }
      tiles.get(i).on(on);
      update.run();
    }));
    action("check", "✅ صح (مو بالقائمة)", Ui.ACCENT, () -> { if (over[0]) return; extra[0]++; ui.sound.tick(); update.run(); });
    action("undo", "↩️ شيل واحد من برة القائمة", Ui.SLATE, () -> { if (!over[0] && extra[0] > 0) { extra[0]--; update.run(); } });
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
      stage = hard ? 4 : 3;
      if (!hard) intro("الجولة 4: المستحيل 🤯", "5 أسئلة أصعب، وأسرع جواب صح ياخذ النقطة.", () -> quiz(true, 0));
      else intro("الجولة 5: التعويض 🔁", "3 ألغاز، تنكشف المعلومات وحدة وحدة. كل لغز بنقطتين.", () -> riddle(0));
      return;
    }
    ask(hard, (hard ? "المستحيل " : "الجرس ") + (q + 1) + " من " + total, () -> quiz(hard, q + 1));
  }
  private void ask(boolean hard, String title, Runnable after) {
    String[] parts = draw(hard ? "t4" : "t3", Packs.bank(nextPack(), hard ? 1 : 0)).split("\\|");
    stage = hard ? 3 : 2;
    header(title);
    question(title, parts[0]);
    secret(parts[1]);
    action("bell", "🔔 وضع الجرس: حطوا الموبايل بالنص", Ui.WARN, () -> buzzer(parts, after));
    ui.muted("أو اختار بإيدك منو جاوب صح أول:");
    List<Tile> who = new ArrayList<>();
    for (int i = 0; i < 2; i++) { final int k = i; who.add(tile(Tile.ACTION, "check", "🔔 " + ps.get(i), ScoreBar.SIDE[i], 0, () -> { point(k, 1); after.run(); })); }
    columns(ui.page, who, 2);
    action("cross", "محد عرف", Ui.SLATE, after);
  }
  private void secret(String answer) {
    LinearLayout box = tray("🔒 الجواب للحكم فقط");
    TextView a = ui.label(answer, 21, 0xffffffff);
    a.setTypeface(Pic.bold(ui));
    a.setGravity(Gravity.CENTER);
    box.addView(a, space(2));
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
          Glossy.paint(c, p, ScoreBar.SIDE[i], 0, top, w, bottom, 48, 14);
          p.setTypeface(Pic.bold(ui));
          c.save();
          if (i == 1) c.rotate(180, w / 2, y);
          p.setColor(Color.WHITE);
          p.setTextSize(w * .1f);
          Pic.draw(ui, c, "bell", w / 2, y - w * .09f, w * .24f);
          c.drawText(ps.get(i), w / 2, y + w * .14f, p);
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
    question("الجواب عند " + ps.get(who), parts[0]);
    secret(parts[1]);
    action("check", "✅ صح", Ui.ACCENT, () -> { point(who, 1); after.run(); });
    action("cross", secondChance ? "❌ غلط، الفرصة للثاني" : "❌ غلط، محد ياخذها", Ui.DANGER, () -> {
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
    stage = 4;
    header("التعويض " + (q + 1) + " من 3");
    ui.muted("الحكم يقرا المعلومات وما يقرا الجواب");
    for (int i = 1; i <= shown; i++) question("المعلومة " + i, parts[i]);
    if (shown < parts.length - 1) action("bulb", "➕ معلومة ثانية", Ui.ALT, () -> clues(q, parts, shown + 1));
    secret(parts[0]);
    List<Tile> who = new ArrayList<>();
    for (int i = 0; i < 2; i++) { final int k = i; who.add(tile(Tile.ACTION, "check", ps.get(i) + " عرفه", ScoreBar.SIDE[i], 0, () -> { point(k, 2); riddle(q + 1); })); }
    columns(ui.page, who, 2);
    action("cross", "محد عرف", Ui.SLATE, () -> riddle(q + 1));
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
