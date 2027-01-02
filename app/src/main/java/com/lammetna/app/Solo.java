package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;
import java.util.function.IntConsumer;

/* everything one person can enjoy alone */
final class Solo {
  private static final String[] LEVELS = {"😌 سهل", "🙂 وسط", "😈 صعب"};
  private final MainActivity ui;
  private final Snake snake;
  private final Ludo ludo;
  private final Boards boards;
  /* journey stage being played, or -1 */
  private int stage = -1;
  Solo(MainActivity ui, Snake snake, Ludo ludo, Boards boards) { this.ui = ui; this.snake = snake; this.ludo = ludo; this.boards = boards; }

  private String me() { return ui.store.players.isEmpty() ? "البطل" : ui.store.players.get(0); }
  private void quit() { ui.ask("تطلع؟", this::menu); }
  void leave() { stage = -1; }

  void menu() {
    stage = -1;
    ui.scene("home");
    ui.screen("🧍 العب وحدك", ui::home);
    ui.face(me(), 90, 1);
    ui.muted("هلا " + me() + " 👋");
    ui.wide("🗺️ رحلة الأبطال  ·  " + ui.store.journey() + "/" + STAGES.length, true, this::journey);
    String[] names = {"🤖\nضد الكمبيوتر", "👑\nمن سيربح اللقب", "🔤\nخمّن الكلمة", "⏱️\nتحدي 60 ثانية", "🕵️\nلغز المحقق", "📅\nتحدي اليوم"};
    String[] tint = {"#d9e6fb", "#f9ecc2", "#d3ece2", "#fbdcd5", "#e4ddf3", "#fde8c4"};
    int i = 0;
    for (Button b : ui.grid(Arrays.asList(names), 2, null, k -> {
      if (k == 0) versus(); else if (k == 1) title(); else if (k == 2) word(5, 0, null); else if (k == 3) sprint(); else if (k == 4) cases(); else daily();
    })) {
      b.setMinimumHeight(ui.dp(104));
      if (ui.theme().equals("pastel")) b.setBackground(ui.shape(Color.parseColor(tint[i])));
      i++;
    }
  }

  /* ---------- against the computer ---------- */
  private void versus() {
    ui.screen("🤖 ضد الكمبيوتر", this::menu);
    ui.face(Ui.BOT, 100, 0);
    ui.text("شگد تريده قوي؟");
    ui.grid(Arrays.asList(LEVELS), 3, Collections.singletonList(ui.level), i -> { ui.level = i; versus(); });
    ui.text("اختار اللعبة");
    ui.grid(Arrays.asList("🎲\nلودو", "🐍\nالسلم والحية", "🔴\nأربعة على خط", "🔳\nالمربعات"), 2, null, this::play);
    ui.muted("بالحية والدرج الحظ هو الحكم، فالمستوى ما يأثر.");
  }
  private void play(int game) {
    List<String> two = new ArrayList<>(Arrays.asList(me(), Ui.BOT));
    String[] ids = {"ludo", "snake", "four", "dots"};
    ui.scene(ids[game]);
    if (game == 0) ludo.start(two); else if (game == 1) snake.start(two); else if (game == 2) boards.four(two); else boards.dots(two);
  }

  /* ---------- one multiple choice question ---------- */
  private void ask(String head, String line, int seconds, boolean[] helps, IntConsumer answered) {
    String[] q = line.split("\\|");
    List<String> options = Logic.shuffled(Arrays.asList(q).subList(1, 5));
    question(head, q, options, seconds, helps, answered);
  }
  /* answered gets 1 right, 0 wrong or out of time, 2 swap the question */
  private void question(String head, String[] q, List<String> options, int seconds, boolean[] helps, IntConsumer answered) {
    ui.screen(head, this::quit);
    TextView clock = seconds > 0 ? ui.big("") : null;
    TextView text = ui.card(q[0]);
    text.setTextSize(20);
    final boolean[] done = {false};
    final List<Button> made = new ArrayList<>();
    made.addAll(ui.grid(options, 1, null, i -> {
      if (done[0]) return;
      done[0] = true;
      ui.stopClock();
      boolean right = options.get(i).equals(q[1]);
      made.get(i).setBackground(ui.shape(Color.parseColor("#f2b84b")));
      /* a breath of suspense before the colour shows */
      made.get(i).postDelayed(() -> {
        for (int k = 0; k < options.size(); k++) if (options.get(k).equals(q[1])) { made.get(k).setBackground(ui.shape(Color.parseColor("#2f9e66"))); made.get(k).setTextColor(Color.WHITE); }
        if (right) ui.sound.win(); else { made.get(i).setBackground(ui.shape(Color.parseColor("#d9534f"))); made.get(i).setTextColor(Color.WHITE); ui.sound.bad(); ui.shake(); }
        made.get(i).postDelayed(() -> { if (made.get(i).isAttachedToWindow()) answered.accept(right ? 1 : 0); }, 1100);
      }, 600);
    }));
    if (helps != null) {
      List<String> names = Arrays.asList(helps[0] ? "✂️ حذف جوابين" : "✖", helps[1] ? "🔄 بدّل السؤال" : "✖", helps[2] ? "⏳ وقت إضافي" : "✖");
      ui.grid(names, 3, null, h -> {
        if (done[0] || !helps[h]) return;
        helps[h] = false;
        if (h == 1) { done[0] = true; answered.accept(2); return; }
        List<String> next = new ArrayList<>(options);
        if (h == 0) {
          List<String> wrong = new ArrayList<>(next);
          wrong.remove(q[1]);
          next.removeAll(Logic.shuffled(wrong).subList(0, 2));
        }
        done[0] = true;
        question(head, q, next, h == 2 ? seconds + 30 : seconds, helps, answered);
      });
    }
    if (seconds > 0) ui.countdown(seconds, clock, () -> { if (!done[0]) { done[0] = true; ui.shake(); answered.accept(0); } });
  }

  /* ---------- win the title ---------- */
  private static final String[] RANKS = {"مبتدئ", "تلميذ", "شاطر", "فاهم", "أبو العُرّيف", "مثقف", "أستاذ", "دكتور", "علّامة", "فيلسوف", "عبقري", "أسطورة"};
  private void title() {
    List<String> qs = new ArrayList<>();
    for (String[] level : new String[][]{Quiz.EASY, Quiz.MEDIUM, Quiz.HARD}) qs.addAll(Logic.shuffled(Arrays.asList(level)).subList(0, 5));
    ui.scene("thirty");
    titleStep(qs, new int[]{0, 0}, new boolean[]{true, true, true});
  }
  /* at[0] is the rung reached, at[1] the spare questions used in this stage of four */
  private void titleStep(List<String> qs, int[] at, boolean[] helps) {
    int rung = at[0], group = rung / 4, spare = at[1];
    ask("👑 السؤال " + (rung + 1) + " من 12 · " + RANKS[rung], qs.get(group * 5 + rung % 4 + (spare > 0 && rung % 4 >= spare - 1 ? 1 : 0)), 30, helps, r -> {
      if (r == 2) { at[1] = rung % 4 + 1; titleStep(qs, at, helps); return; }
      if (r == 0) { end("وگفت هنا", rung == 0 ? "حاول مرة ثانية، تگدر عليها." : "لقبك: " + RANKS[rung - 1] + " 🎖️", false, this::title); return; }
      if (rung == 11) { end("لقبك: أسطورة 👑", "جاوبت 12 سؤال ورا بعض!", true, this::title); return; }
      at[0]++;
      if (at[0] % 4 == 0) at[1] = 0;
      titleStep(qs, at, helps);
    });
  }
  private void end(String head, String body, boolean won, Runnable again) {
    if (won) { ui.finish(head, body, new ArrayList<>(Collections.singletonList(me())), again); return; }
    stage = -1;
    ui.screen("النتيجة", this::menu);
    ui.face(me(), 110, -1);
    ui.big(head);
    ui.card(body);
    ui.wide("مرة ثانية", true, again);
    ui.wide("رجوع", false, this::menu);
  }

  /* ---------- sixty seconds ---------- */
  private void sprint() {
    ui.scene("truth");
    sprintRun(0, ok -> {
      int best = ui.store.number("best60");
      if (ok > best) ui.store.number("best60", ok);
      if (ok > best) end("رقم جديد: " + ok + " 🔥", "كسرت رقمك السابق (" + best + ").", true, this::sprint);
      else end("جاوبت " + ok + " صح", "أحسن رقم إلك: " + best, false, this::sprint);
    });
  }
  private void sprintRun(int target, IntConsumer done) {
    List<String> qs = new ArrayList<>(Arrays.asList(Quiz.EASY));
    qs.addAll(Arrays.asList(Quiz.MEDIUM));
    List<String> mixed = Logic.shuffled(qs);
    final int[] state = {0, 0};   /* asked, right */
    final long end = System.currentTimeMillis() + 60000;
    Runnable next = new Runnable() {
      @Override public void run() {
        int left = (int) ((end - System.currentTimeMillis()) / 1000);
        if (left <= 0 || state[0] >= mixed.size() || (target > 0 && state[1] >= target)) { done.accept(state[1]); return; }
        Runnable self = this;
        ask("⏱️ صح: " + state[1] + (target > 0 ? " من " + target : ""), mixed.get(state[0]++), left, null, r -> { if (r == 1) state[1]++; self.run(); });
      }
    };
    next.run();
  }

  /* ---------- guess the word ---------- */
  private void word(int count, int need, IntConsumer done) {
    List<Store.Word> pool = ui.store.words();
    pool.removeIf(w -> w.cat.equals("actions") || w.text.contains(" ") || w.text.length() < 3 || w.text.length() > 8);
    ui.scene("echo");
    wordStep(ui.store.pick(pool, count), 0, 0, need, done);
  }
  private void wordStep(List<Store.Word> list, int i, int score, int need, IntConsumer done) {
    if (i >= list.size()) {
      if (done != null) done.accept(score);
      else end("حزرت " + score + " من " + list.size(), score == list.size() ? "ولا غلطة! 👏" : "جرب تكسر رقمك.", score * 2 > list.size(), () -> word(5, 0, null));
      return;
    }
    Store.Word w = list.get(i);
    List<Integer> order = new ArrayList<>();
    for (int k = 0; k < w.text.length(); k++) order.add(k);
    order = Logic.shuffled(order);
    wordShow(list, i, score, need, done, order, new ArrayList<>(), new int[]{3}, "");
  }
  private void wordShow(List<Store.Word> list, int i, int score, int need, IntConsumer done, List<Integer> order, List<Integer> typed, int[] tries, String msg) {
    Store.Word w = list.get(i);
    Store.Cat cat = ui.store.cat(w.cat);
    ui.screen("🔤 كلمة " + (i + 1) + " من " + list.size(), this::quit);
    ui.text("التصنيف: " + (cat == null ? "" : cat.icon + " " + cat.name));
    StringBuilder shown = new StringBuilder();
    for (int k = 0; k < w.text.length(); k++) shown.append(k < typed.size() ? String.valueOf(w.text.charAt(typed.get(k))) : "＿").append("  ");
    ui.big(shown.toString().trim());
    ui.muted("محاولاتك: " + "❤️".repeat(tries[0]) + (msg.isEmpty() ? "" : "\n" + msg));
    List<Integer> left = new ArrayList<>(order);
    left.removeAll(typed);
    List<String> letters = new ArrayList<>();
    for (int k : left) letters.add(String.valueOf(w.text.charAt(k)));
    ui.grid(letters, 4, null, k -> {
      typed.add(left.get(k));
      ui.sound.step(typed.size());
      if (typed.size() < w.text.length()) { wordShow(list, i, score, need, done, order, typed, tries, ""); return; }
      StringBuilder built = new StringBuilder();
      for (int x : typed) built.append(w.text.charAt(x));
      if (built.toString().equals(w.text)) { ui.sound.win(); wordStep(list, i + 1, score + 1, need, done); ui.confetti(); return; }
      typed.clear();
      ui.sound.bad();
      if (--tries[0] <= 0) { wordStep(list, i + 1, score, need, done); ui.toast("الكلمة چانت: " + w.text); return; }
      wordShow(list, i, score, need, done, order, typed, tries, "مو هاي، جرب ترتيب ثاني");
    });
    ui.wide("⌫ امسح", false, () -> { if (!typed.isEmpty()) typed.remove(typed.size() - 1); wordShow(list, i, score, need, done, order, typed, tries, ""); });
    ui.wide("💡 أول حرف", false, () -> { typed.clear(); typed.add(0); wordShow(list, i, score, need, done, order, typed, tries, ""); });
    ui.wide("تخطي", false, () -> wordStep(list, i + 1, score, need, done));
  }

  /* ---------- detective ---------- */
  private void cases() {
    ui.scene("spy");
    ui.screen("🕵️ لغز المحقق", this::menu);
    ui.text("حلّيت " + Integer.bitCount(ui.store.number("cases")) + " من " + Quiz.CASES.length);
    List<String> names = new ArrayList<>();
    for (int i = 0; i < Quiz.CASES.length; i++) names.add(((ui.store.number("cases") >> i & 1) == 1 ? "✅ " : "📁 ") + "قضية " + (i + 1));
    ui.grid(names, 2, null, i -> openCase(i, won -> { if (won == 1) ui.store.number("cases", ui.store.number("cases") | 1 << i); }, this::cases));
  }
  private void openCase(int n, IntConsumer result, Runnable after) {
    String[] c = Quiz.CASES[n].split("\\|");
    ui.screen("🕵️ قضية " + (n + 1), this::quit);
    ui.card(c[0]).setTextSize(18);
    ui.text("منو اللي تشك بيه؟");
    ui.grid(Arrays.asList(c[1], c[2], c[3]), 1, null, i -> {
      boolean right = i == Integer.parseInt(c[4]);
      ui.screen("🔦 الحقيقة", after);
      ui.flipCard(right ? "r_cup" : "r_spy", c[1 + Integer.parseInt(c[4])], right ? "كشفته يا محقق!" : "لا، مو هذا اللي اخترته", right ? Stage.GREEN : Stage.RED);
      /* an answer, not a secret: shown at once */
      ui.secret.covered = false;
      ui.secret.flash();
      ui.card(c[5]);
      if (right) ui.sound.win(); else ui.sound.bad();
      result.accept(right ? 1 : 0);
      ui.wide("كمّل", true, after);
    });
  }

  /* ---------- daily challenge ---------- */
  private static int today() {
    Calendar c = Calendar.getInstance();
    return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR);
  }
  private static boolean wasYesterday(int day) {
    Calendar c = Calendar.getInstance();
    c.add(Calendar.DAY_OF_YEAR, -1);
    return day == c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR);
  }
  private void daily() {
    int last = ui.store.number("daily"), streak = last == today() || wasYesterday(last) ? ui.store.number("streak") : 0;
    ui.scene("likely");
    ui.screen("📅 تحدي اليوم", this::menu);
    ui.big("🔥 " + streak);
    ui.text("أيام متتالية");
    if (last == today()) { ui.card("خلصت تحدي اليوم. تعال باچر على لغز جديد."); return; }
    ui.card("5 أسئلة جديدة كل يوم. جاوب 3 صح على الأقل حتى تحافظ على السلسلة.");
    ui.wide("يلا", true, () -> {
      Random day = new Random(today());
      List<String> qs = new ArrayList<>();
      for (String[] level : new String[][]{Quiz.EASY, Quiz.EASY, Quiz.MEDIUM, Quiz.MEDIUM, Quiz.HARD}) {
        String q;
        do q = level[day.nextInt(level.length)]; while (qs.contains(q));
        qs.add(q);
      }
      /* the day counts as soon as it starts, so it cannot be replayed for a better score */
      ui.store.number("daily", today());
      ui.store.number("streak", 0);
      series("📅 تحدي اليوم", qs, 0, 0, ok -> {
        int now = ok >= 3 ? streak + 1 : 0;
        ui.store.number("streak", now);
        end("جاوبت " + ok + " من 5", ok >= 3 ? "سلسلتك صارت " + now + " 🔥" : "السلسلة انقطعت، باچر ابدي من جديد.", ok >= 3, this::daily);
      });
    });
  }
  private void series(String head, List<String> qs, int i, int ok, IntConsumer done) {
    if (i >= qs.size()) { done.accept(ok); return; }
    ask(head + " · " + (i + 1) + "/" + qs.size(), qs.get(i), 25, null, r -> series(head, qs, i + 1, ok + (r == 1 ? 1 : 0), done));
  }

  /* ---------- the journey ---------- */
  /* kind, goal, name. kinds: q quiz, w words, f four, s sprint, d dots, c case */
  private static final String[][] STAGES = {
    {"q", "3", "باب البيت"}, {"w", "2", "سوگ الكلمات"}, {"f", "0", "گهوة الأقراص"}, {"c", "0", "الملف الأول"}, {"q", "4", "المكتبة"}, {"d", "0", "ساحة المربعات"},
    {"s", "8", "سباق الدقيقة"}, {"w", "4", "برج الحروف"}, {"f", "1", "قلعة الأقراص"}, {"c", "4", "قضية القصر"}, {"f", "2", "عرين الآلة"}, {"q", "5", "عرش الأسطورة"}};
  private static final String[] PRIZE = {"", "", "انفتحت شخصية النينجا 🥷", "", "", "انفتحت شخصية رائد الفضاء 🚀", "", "", "انفتح الثيم الملكي 👑", "", "", "انفتحت شخصية الملك، وصرت أسطورة الرحلة!"};
  private void journey() {
    stage = -1;
    ui.scene("home");
    ui.screen("🗺️ رحلة الأبطال", this::menu);
    int reached = ui.store.journey();
    ui.muted(reached >= STAGES.length ? "خلصت الرحلة كلها 🏆 تگدر تعيد أي محطة." : "اضغط المحطة المضيئة.");
    View map = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, s * 2); }
      @Override protected void onDraw(Canvas c) { paintMap(c, p, getWidth() / 100f, reached); postInvalidateDelayed(50); }
      @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP)
          for (int i = 0; i < STAGES.length && i <= reached; i++) {
            float[] q = node(i);
            if (Math.hypot(e.getX() / getWidth() * 100 - q[0], e.getY() / getWidth() * 100 - q[1]) < 11) { brief(i); break; }
          }
        return true;
      }
    };
    map.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    ui.page.addView(map, new LinearLayout.LayoutParams(-1, -2));
    if (reached < STAGES.length) ui.wide("▶️ المحطة " + (reached + 1) + ": " + STAGES[reached][2], true, () -> brief(reached));
  }
  private static float[] node(int i) {
    float[] x = {22, 50, 78, 50};
    return new float[]{x[i % 4], 188 - i * 16f};
  }
  private void paintMap(Canvas c, Paint p, float u, int reached) {
    long now = System.currentTimeMillis();
    p.setShader(new LinearGradient(0, 0, 0, 200 * u, 0xff2b2258, 0xff8fcf9b, Shader.TileMode.CLAMP));
    p.setStyle(Paint.Style.FILL);
    c.drawRoundRect(0, 0, 100 * u, 200 * u, 5 * u, 5 * u, p);
    p.setShader(null);
    for (int i = 0; i < 30; i++) {
      p.setColor(((int) (90 + 80 * Math.sin(now / 400.0 + i)) << 24) | 0xffffff);
      c.drawCircle((i * 397 % 100) * u, (i * 131 % 60 + 3) * u, .5f * u, p);
    }
    p.setTextSize(9 * u);
    p.setColor(0xddffffff);
    String[] scenery = {"🌴", "🏠", "🌵", "⛰️", "🌳", "🏰", "🌴", "☁️"};
    for (int i = 0; i < scenery.length; i++) c.drawText(scenery[i], (i % 2 == 0 ? 82 : 8) * u, (185 - i * 23) * u, p);
    p.setTextAlign(Paint.Align.CENTER);
    for (int i = 0; i < STAGES.length - 1; i++) {
      float[] a = node(i), b = node(i + 1);
      for (int k = 1; k < 7; k++) {
        p.setColor(i < reached ? 0xffffd54f : 0x77ffffff);
        c.drawCircle((a[0] + (b[0] - a[0]) * k / 7) * u, (a[1] + (b[1] - a[1]) * k / 7) * u, 1.1f * u, p);
      }
    }
    for (int i = 0; i < STAGES.length; i++) {
      float[] q = node(i);
      float x = q[0] * u, y = q[1] * u;
      boolean done = i < reached, here = i == reached;
      if (here) { p.setColor(0x55ffd54f); c.drawCircle(x, y, (8.5f + (float) Math.sin(now / 250.0) * 1.3f) * u, p); }
      p.setColor(0x44000000); c.drawCircle(x, y + 1.2f * u, 6.6f * u, p);
      p.setColor(done ? 0xff2f9e66 : here ? 0xfff2b84b : 0xff6b6489); c.drawCircle(x, y, 6.6f * u, p);
      p.setColor(0xffffffff); p.setTextSize(5.5f * u);
      c.drawText(done ? "★" : here ? String.valueOf(i + 1) : "🔒", x, y + 2 * u, p);
      p.setTextSize(3.6f * u);
      c.drawText(STAGES[i][2], x, y + 10.6f * u, p);
    }
    if (reached < STAGES.length) {
      float[] q = node(reached);
      Face.draw(c, p, (q[0] + 11) * u, (q[1] - 3 + (float) Math.sin(now / 200.0)) * u, 5.5f * u, ui.faceOf(me()), 1, false);
    }
    p.setTextAlign(Paint.Align.CENTER);
  }
  private static String goal(String[] s) {
    switch (s[0]) {
      case "q": return "جاوب " + s[1] + " أسئلة من 5 صح.";
      case "w": return "احزر " + s[1] + " كلمات من 5.";
      case "f": return "فوز على الكمبيوتر بأربعة على خط (" + LEVELS[Integer.parseInt(s[1])] + ").";
      case "d": return "فوز على الكمبيوتر بالمربعات.";
      case "s": return "جاوب " + s[1] + " أسئلة صح خلال 60 ثانية.";
      default: return "حل القضية من أول محاولة.";
    }
  }
  private void brief(int i) {
    ui.screen("المحطة " + (i + 1) + " · " + STAGES[i][2], this::journey);
    ui.face(me(), 100, 0);
    ui.card(goal(STAGES[i]) + (PRIZE[i].isEmpty() ? "" : "\n\n🎁 بهاي المحطة جائزة!"));
    ui.wide("ابدأ", true, () -> run(i));
  }
  private void run(int i) {
    String[] s = STAGES[i];
    int goal = Integer.parseInt(s[1]);
    stage = i;
    Runnable retry = () -> brief(i);
    switch (s[0]) {
      case "q": {
        List<String> qs = new ArrayList<>(Logic.shuffled(Arrays.asList(i < 3 ? Quiz.EASY : i < 8 ? Quiz.MEDIUM : Quiz.HARD)).subList(0, 5));
        ui.scene("thirty");
        series("❓ " + s[2], qs, 0, 0, ok -> verdict(ok >= goal, "جاوبت " + ok + " من 5", retry));
        break;
      }
      case "w": word(5, goal, ok -> verdict(ok >= goal, "حزرت " + ok + " من 5", retry)); break;
      case "s": sprintRun(goal, ok -> verdict(ok >= goal, "جاوبت " + ok + " صح", retry)); break;
      case "c": openCase(goal, right -> { if (right == 1) { String prize = advance(); if (!prize.isEmpty()) ui.toast(prize); } else stage = -1; }, this::journey); break;
      /* the board games report back through finish() */
      case "f": ui.level = goal; play(2); break;
      default: ui.level = 1; play(3); break;
    }
  }
  private void verdict(boolean passed, String body, Runnable retry) {
    if (passed) { ui.finish("عبرت المحطة 🎉", body, new ArrayList<>(Collections.singletonList(me())), this::journey); return; }
    end("ما عبرت هالمرة", body, false, retry);
  }
  private String advance() {
    int i = stage;
    stage = -1;
    if (i < 0 || i != ui.store.journey()) return "";
    ui.store.number("journey", i + 1);
    return PRIZE[i].isEmpty() ? "تقدمت بالرحلة ⭐" : "🎁 " + PRIZE[i];
  }
  /* called by the end screen; returns the prize line when a journey stage was won */
  String won(List<String> winners) {
    if (stage < 0) return "";
    /* a lost round keeps the stage, so a rematch still counts */
    if (winners.size() != 1 || !winners.get(0).equals(me())) return "";
    return advance();
  }
}
