package com.lammetna.app;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.EditText;
import android.widget.TextView;
import java.util.*;
import java.util.function.Consumer;

public class MainActivity extends Ui {
  static final class Game {
    final String id, name, icon, kind, about, rules; final int min, max; final Consumer<List<String>> start;
    Game(String id, String name, String icon, int min, int max, String kind, String about, String rules, Consumer<List<String>> start) {
      this.id = id; this.name = name; this.icon = icon; this.min = min; this.max = max; this.kind = kind; this.about = about; this.rules = rules; this.start = start;
    }
  }
  private final List<Game> games = new ArrayList<>();
  private Extras extras;
  private Solo solo;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    Games g = new Games(this);
    Boards bd = new Boards(this);
    Snake snake = new Snake(this);
    Ludo ludo = new Ludo(this);
    Thirty thirty = new Thirty(this);
    Artist artist = new Artist(this, g);
    extras = new Extras(this);
    games.add(new Game("mafia", "المافيا", "🕵️", 5, 12, "خداع", "مافيا ضد مواطنين، وياهم دكتور ومحقق.",
        "• كل واحد يشوف دوره بالسر.\n• بالليل الموبايل يدور على الأحياء: المافيا تختار ضحية، الدكتور ينقذ، المحقق يفحص، والمواطن يكتب شكه للتمويه.\n• الدكتور ما ينقذ نفس الشخص ليلتين ورا بعض.\n• بالنهار نقاش وتصويت على الطرد.\n• المواطنين يفوزون إذا خلصت المافيا، والمافيا تفوز إذا صارت قد الباقين أو أكثر.", g::mafia));
    games.add(new Game("artist", "الرسام المزيف", "🎨", 3, 12, "خداع", "كلكم ترسمون نفس الشي، وواحد بيناتكم ما يعرفه.",
        "• الكل يشوف الكلمة إلا المزيف، يشوف التصنيف بس.\n• بالدور، كل واحد يرسم خط واحد (بدون ما يرفع إصبعه)، جولتين.\n• لا ترسم واضح حيل حتى لا يعرفها المزيف، ولا غامض حتى لا يشكون بيك.\n• بعدها تصويت سري.\n• إذا انكشف المزيف عنده فرصة يخمن الكلمة، وإذا خمنها يفوز.", artist::start));
    games.add(new Game("spy", "الجاسوس", "🥷", 3, 12, "خداع", "الكل يعرف المكان إلا الجاسوس.",
        "• كل لاعب يشوف المكان ودوره، إلا الجاسوس.\n• تتساءلون بالدور بدون ما تفضحون المكان.\n• بعد الوقت تصوتون.\n• الجاسوس يكدر يخمن المكان بأي وقت: صح يفوز، غلط يخسر.\n• طرد بريء = فوز الجاسوس. من 7 لاعبين يصير جاسوسين.", g::spy));
    games.add(new Game("out", "برة السالفة", "🤷", 3, 12, "خداع", "واحد ما يعرف السالفة ويحاول يطمطمها.",
        "• الكل يشوف نفس الكلمة إلا واحد.\n• جولة أسئلة بالترتيب وبعدها أسئلة حرة.\n• تصويت سري.\n• اللي برة يخمن السالفة من 8 خيارات (نقطة).\n• المصوت الصح ياخذ نقطة، وإذا ما انكشف اللي برة ياخذ نقطتين.", g::outsider));
    games.add(new Game("act", "تمثيل الكلمات", "🎭", 2, 12, "حركة", "مثّل الكلمة بدون ولا صوت.",
        "• الممثل وحده يشوف الكلمة.\n• بلا كلام ولا أصوات.\n• كل كلمة تنعرف = نقطة، والتبديل 3 مرات.\n• فردي أو فريقين.", g::charades));
    games.add(new Game("echo", "شفرة الصدى", "📡", 3, 12, "كلمات", "تلميح من كلمة وحدة يربط كلمتين.",
        "• المشفّر يشوف كلمتين سريتين ويكتب تلميح من كلمة وحدة.\n• المخمّن يختار كلمتين من 10.\n• لاعب ثاني يكدر يعترض بزوج مختلف (قيمته 2)، وثالث يصعّد (قيمته 3).\n• المخمّن: كل كلمة صح نقطة إله ونقطة للمشفّر.\n• المعترض: الثنتين صح ياخذ قيمته، غير هيچ ينقص نقطة.\n• التلميح المخالف تنلغي جولته وينقص المشفّر نقطة.\n• أول واحد يوصل 10 يفوز.", g::echo));
    games.add(new Game("snake", "السلم والحية", "🐍", 2, 12, "طاولة", "ارمِ الزار واصعد لـ 100.",
        "• السلّم يصعّدك والحية تنزّلك.\n• الـ6 تنطيك رمية ثانية.\n• لازم توصل 100 بالضبط.", snake::start));
    games.add(new Game("dots", "المربعات والنقاط", "🔳", 2, 6, "طاولة", "سد المربعات قبل غيرك.",
        "• بدورك ارسم خط بين نقطتين.\n• اللي يسد مربع ياخذه ويلعب مرة ثانية.\n• الأكثر مربعات يفوز.", bd::dots));
    games.add(new Game("four", "أربعة على خط", "🔴", 2, 5, "طاولة", "صف أربع أقراص ورا بعض.",
        "• بدورك نزّل قرص بعمود.\n• أول 4 على خط أفقي أو عمودي أو مائل يفوز.", bd::four));
    games.add(new Game("thirty", "تحدي 30", "⏱️", 2, 2, "تحديات", "متسابقين وحكم. خمس جولات.",
        "• الموبايل عند الحكم، وهو يقرر الصح والغلط.\n• اختاروا الأقسام: جغرافيا، تاريخ، كرة، دوري الأبطال، الريال وبرشلونة، أشياء منزلية، منوعات.\n• ماذا تعرف (3 أسئلة): بالدور، 3 سترايكات تخسر السؤال، وباص واحد بكل سؤال.\n• المزاد (3): تزايدون، ومن يگول الخصم «اشتغل» عندك 30 ثانية.\n• الجرس (10 أسئلة سريعة).\n• المستحيل (5 أسئلة صعبة).\n• التعويض (3 ألغاز، كل واحد بنقطتين).\n• السؤال = نقطة، والتعادل يحسمه سؤال.", thirty::start));
    Guess guess = new Guess(this);
    games.add(new Game("guess", "كشّاف النجوم", "⚽", 2, 12, "تحديات", "معلومات تنكشف وحدة وحدة، منو يعرف اللاعب أول؟",
        "• تطلع معلومة عن لاعب كرة، والقيمة 4 نقاط.\n• كل معلومة زيادة تنقص نقطة.\n• اللي يعرفه يضغط اسمه ويختار من 8 أسماء.\n• الغلط يطلعك من هاي الجولة.\n• الأكثر نقاط يفوز.", guess::start));
    Duel duel = new Duel(this, g);
    games.add(new Game("duel", "وجه لوجه", "🆚", 2, 2, "تحديات", "كل واحد عنده كارت، والثاني لازم يحزره.",
        "• اللاعبين من التطبيق، أو كل واحد يكتب لاعب للثاني.\n• كل واحد يشوف كارت اللاعب اللي خصمه لازم يعرفه.\n• بالدور، سؤال جوابه إي أو لا.\n• خمّنة وحدة: صح تاخذ نقطة، غلط النقطة لخصمك.\n• أول واحد يوصل 3 يفوز.", duel::start));
    Timing timing = new Timing(this, g);
    games.add(new Game("timer", "لعبة التوقيت", "⌛", 2, 12, "تحديات", "إمبوستر الوقت، أو خمّن كم ثانية.",
        "• إمبوستر الوقت (3 لاعبين أو أكثر): الكل يعرف الوقت إلا الإمبوستر. كل واحد يوقف تايمر مخفي، وبعدها تصوتون. الإمبوستر يفوز إذا ما عبر الوقت وما انكشف.\n• خمّن الوقت: حكم يشغل ويطفي، والمتسابقين يخمنون من الصوت. المضبوط نقطتين، وإذا محد ضبط فالأقرب نقطة. أول واحد يوصل 10 يفوز.", timing::start));
    games.add(new Game("truth", "صراحة لو تحدي", "🔥", 2, 12, "تحديات", "بدرجتين: للأهل وللشباب.",
        "• بالدور، اختار صراحة أو تحدي.\n• اللي يرفض يفر عجلة العقوبات.", extras::truth));
    games.add(new Game("likely", "منو بينا؟", "👀", 3, 12, "تحديات", "الكل يصوت: منو أكثر واحد...؟",
        "• يطلع سؤال.\n• كل واحد يصوت بالسر.\n• ينكشف صاحب أكثر أصوات.", extras::likely));
    games.add(new Game("mhaibes", "المحيبس", "💍", 4, 12, "حركة", "فريق يضم والثاني يدور.",
        "• فريقين.\n• واحد يضم المحبس بإيد لاعب من فريقه.\n• الفريق الثاني: «طَك» يفتح إيد فارغة، و«جيب» يعني المحبس هنا.\n• جيب صح = نقطة إلكم وتضمون. جيب غلط أو طَك على المحبس = نقطة للضامين.\n• أول فريق يوصل 5 يفوز.", extras::mhaibes));
    games.add(new Game("ludo", "لودو", "🎲", 2, 4, "طاولة", "وصّل حجارك الأربعة قبل غيرك.",
        "• تحتاج 6 حتى تطلع حجرة.\n• الـ6 تنطيك رمية ثانية، وثلاث مرات ورا بعض يروح دورك.\n• إذا وگفت على حجرة خصم ترجعها للبيت، إلا بالمربعات الآمنة.\n• لازم رقم مضبوط حتى توصل.", ludo::start));
    solo = new Solo(this, snake, ludo, bd);
    splash();
  }

  /* builds up to the winner before the end screen; nothing to wait for when nobody won */
  void champion(Runnable back, List<String> players, List<String> winners, Runnable then) {
    if (winners.isEmpty()) { then.run(); return; }
    int[] looks = new int[players.size()];
    for (int i = 0; i < looks.length; i++) looks[i] = faceOf(players.get(i));
    String caption = winners.size() == 1 ? "الفايز " + winners.get(0) + " 🏆" : "تعادل بالصدارة: " + String.join("، ", winners) + " 🤝";
    Reveal.show(this, back, "منو الفايز؟", players, looks, players.indexOf(winners.get(0)), caption, true, then);
  }
  /* reveals hidden roles one after another: the mafia, the spies, the outsider */
  void unmask(Runnable back, String question, String verdict, List<String> players, List<String> hidden, Runnable then) {
    unmask(back, question, verdict, players, hidden, 0, then);
  }
  private void unmask(Runnable back, String question, String verdict, List<String> players, List<String> hidden, int k, Runnable then) {
    if (k >= hidden.size()) { then.run(); return; }
    List<String> suspects = new ArrayList<>(players);
    suspects.removeAll(hidden.subList(0, k));
    int[] looks = new int[suspects.size()];
    for (int i = 0; i < looks.length; i++) looks[i] = faceOf(suspects.get(i));
    Reveal.show(this, back, question, suspects, looks, suspects.indexOf(hidden.get(k)), hidden.get(k) + " " + verdict, false,
        () -> unmask(back, question, verdict, players, hidden, k + 1, then));
  }

  @Override void finish(String title, String text, List<String> winners, Runnable again) {
    String body = text;
    List<String> humans = new ArrayList<>(winners);
    humans.remove(BOT);
    store.addWins(humans);
    if (scene.equals("snake") || scene.equals("ludo")) store.addStat("luck", humans);
    String prize = solo.won(humans);
    if (!prize.isEmpty()) body = body.isEmpty() ? prize : body + "\n" + prize;
    final String shared = body;
    screen("النتيجة", this::home);
    if (!winners.isEmpty() && winners.size() <= 3) {
      int[] looks = new int[winners.size()];
      for (int i = 0; i < looks.length; i++) looks[i] = faceOf(winners.get(i));
      page.addView(new Podium(this, winners, looks), new LinearLayout.LayoutParams(-1, -2));
    }
    pop(big(title));
    confetti();
    overlay("fireworks", "", "");
    sound.ambient(null);
    sound.applause();
    announce("win");
    if (!body.isEmpty()) card(body);
    sound.win();
    buzz(300);
    wide("جولة ثانية", true, again);
    wide("📤 شارك صورة النتيجة", false, () -> Share.result(this, title, shared, winners));
    wide("🎡 عجلة العقوبات للخسران", false, () -> extras.wheel(this::home));
    wide("🏆 بطل اللمة", false, extras::leaderboard);
    wide("الرئيسية", false, this::home);
  }

  private void splash() {
    scene("home");
    screen(null, null);
    page.setGravity(Gravity.CENTER_HORIZONTAL);
    page.addView(new Logo(this), new LinearLayout.LayoutParams(-1, -2));
    TextView about = text("ألعاب لمّة الأهل والأصدقاء\nعلى موبايل واحد وبلا نت");
    about.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
    Button go = wide("▶  يلا نبلش", true, () -> { if (store.number("tour") == 0) tour(0); else if (!store.players.isEmpty()) home(); else players(null); });
    go.setText("يلا نبلش");
    go.setTextSize(22);
    go.setMinHeight(dp(68));
    wide("🧍 العب وحدك", false, () -> solo.menu());
    grid(Arrays.asList("⚙️\nالإعدادات", "❓\nكيف تلعب؟"), 2, null, i -> { if (i == 0) settings(); else rules(); });
  }

  void home() {
    scene("home");
    sound.ambient(theme().equals("gahwa") ? "tea" : null);
    screen("جمعتنا", this::splash);
    String[][] sections = {{"تحديات", "✨ تحديات وسوالف"}, {"خداع", "🎩 ألعاب الخدع"}, {"حركة", "🏃 ألعاب الحركة"}, {"كلمات", "📡 ألعاب الكلمات"}, {"طاولة", "🎲 ألعاب الطاولة"}};
    solo.leave();
    Button solos = wide("🧍 العب وحدك · ضد الكمبيوتر", false, solo::menu);
    solos.setBackground(shape(Draw.mix(color(CARD), 0xffd45c, .35f)));
    List<Game> last = new ArrayList<>();
    for (String id : store.recent()) for (Game g : games) if (g.id.equals(id)) last.add(g);
    if (!last.isEmpty()) cards(panel("🕘 لعبتوها آخر مرة"), last, 3, true);
    for (String[] section : sections) {
      List<Game> shown = new ArrayList<>();
      for (Game g : games) if (g.kind.equals(section[0])) shown.add(g);
      cards(panel(section[1]), shown, 3, false);
    }
    /* room for the bar fixed at the bottom */
    page.setPadding(dp(16), dp(14), dp(16), dp(96));
    String[] items = {"👥 اللاعبين (" + store.players.size() + ")", "🗂️ الكلمات", "📖 القواعد", "⚙️ الإعدادات", "🏆 بطل اللمة", "🎡 عجلة العقوبات"};
    Runnable[] go = {() -> players(null), this::words, this::rules, this::settings, extras::leaderboard, () -> extras.wheel(this::home)};
    bottomBar(items, go);
  }

  /* a boxed section with its title */
  private LinearLayout panel(String title) {
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setBackground(shape(Draw.mix(color(CARD), color(BG), .5f)));
    box.setPadding(dp(6), dp(8), dp(6), dp(10));
    TextView h = label(title, 17, color(TEXT));
    h.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
    h.setGravity(Gravity.CENTER);
    box.addView(h, new LinearLayout.LayoutParams(-1, -2));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.topMargin = dp(10);
    page.addView(box, p);
    return box;
  }

  private void cards(LinearLayout box, List<Game> list, int columns, boolean small) {
    LinearLayout r = null;
    /* a section with only one or two games keeps the same tile size, centred */
    int spare = columns - list.size();
    for (int i = 0; i < list.size(); i++) {
      if (i % columns == 0) { r = row(); r.setBaselineAligned(false); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(8); box.addView(r, lp); if (spare > 0) gap(r, spare); }
      Game g = list.get(i);
      Button b = dress(new Card(this, g.id, g.name, g.min == g.max ? g.min + " لاعبين" : "من " + g.min + " إلى " + g.max, small), g.name, false, () -> intro(g, null));
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(dp(4));
      p.setMarginEnd(dp(4));
      r.addView(b, p);
    }
    if (spare > 0 && r != null) gap(r, spare);
    else for (int i = list.size(); r != null && i % columns != 0; i++) r.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
  }
  /* half of the empty places, margins included so the tiles keep exactly the width of a full row */
  private void gap(LinearLayout row, int spare) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 1, spare / 2f);
    p.setMarginStart(dp(2 * spare));
    p.setMarginEnd(dp(2 * spare));
    row.addView(new View(this), p);
  }
  /* three pictures that explain the app, shown the first time only */
  private void tour(int n) {
    String[][] pages = {
      {"mafia", "موبايل واحد يكفي", "دوّروه بيناتكم. كل شي سري يطلع لصاحبه بس."},
      {"thirty", "اختاروا لعبتكم", "كل لعبة بيها شرحها، وتختارون منو يلعب قبل ما تبدون."},
      {"timer", "بلا نت ولا تسجيل", "اضيفوا أسماءكم مرة وحدة، وابدوا اللمة."}};
    screen(null, n == 0 ? this::splash : () -> tour(n - 1));
    View art = new View(this) {
      final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, Math.round(s * .7f)); }
      @Override protected void onDraw(android.graphics.Canvas c) { float side = getWidth() * .5f; Art.tile(c, p, pages[n][0], (getWidth() - side) / 2, getWidth() * .1f, side); }
    };
    page.addView(art, new LinearLayout.LayoutParams(-1, -2));
    big(pages[n][1]);
    text(pages[n][2]);
    muted((n + 1) + " من " + pages.length);
    Runnable done = () -> { store.number("tour", 1); if (!store.players.isEmpty()) home(); else players(null); };
    wide(n < pages.length - 1 ? "التالي" : "يلا", true, n < pages.length - 1 ? () -> tour(n + 1) : done);
    if (n < pages.length - 1) wide("تخطي", false, done);
  }

  private void players(Runnable next) {
    screen("👥 اللاعبين", !store.players.isEmpty() ? this::home : this::splash);
    EditText name = input("اكتب اسم اللاعب", 1);
    name.setImeOptions(EditorInfo.IME_ACTION_DONE);
    Button add = wide("➕ ضيف لاعب", true, () -> { });
    TextView count = muted("");
    LinearLayout list = new LinearLayout(this);
    list.setOrientation(LinearLayout.VERTICAL);
    page.addView(list, new LinearLayout.LayoutParams(-1, -2));
    wide("تم", true, () -> {
      if (store.players.isEmpty()) toast("اكتب اسم واحد على الأقل.");
      else if (next != null) next.run();
      else home();
    });
    /* only the list is redrawn, so the keyboard and the input stay put */
    Runnable refresh = new Runnable() {
      @Override public void run() {
        count.setText(store.players.size() + " من 12 لاعب · اضغط الوجه حتى تغيره، وإذا طلع غلط اضغط «ولد/بنت»");
        list.removeAllViews();
        for (int i = 0; i < store.players.size(); i++) {
          final String p = store.players.get(i);
          LinearLayout r = row();
          Face face = new Face(MainActivity.this, store.face(p));
          face.setOnClickListener(v -> { sound.click(); store.nextFace(p); run(); });
          r.addView(face, new LinearLayout.LayoutParams(dp(56), dp(50)));
          TextView t = label(p, 18, color(TEXT));
          t.setBackground(shape(color(CARD)));
          t.setPadding(dp(16), dp(12), dp(16), dp(12));
          r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
          boolean girl = store.girl(p);
          Button kind = button(girl ? "بنت" : "ولد", false, () -> { store.girl(p, !girl); run(); });
          kind.setTextColor(girl ? 0xffc2407a : 0xff1f66c9);
          LinearLayout.LayoutParams k = new LinearLayout.LayoutParams(dp(62), dp(50));
          k.setMarginStart(dp(8));
          r.addView(kind, k);
          Button del = button("✕", false, () -> { store.players.remove(p); store.savePlayers(); run(); });
          LinearLayout.LayoutParams d = new LinearLayout.LayoutParams(dp(56), dp(50));
          d.setMarginStart(dp(8));
          r.addView(del, d);
          LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
          lp.topMargin = dp(8);
          list.addView(r, lp);
        }
      }
    };
    Runnable addName = () -> {
      String n = name.getText().toString().trim();
      if (n.isEmpty()) return;
      if (n.length() > 18) n = n.substring(0, 18);
      if (store.players.size() >= 12) { toast("الحد الأقصى 12 لاعب."); return; }
      for (String p : store.players) if (Logic.norm(p).equals(Logic.norm(n))) { toast("هذا الاسم موجود."); return; }
      store.players.add(n);
      store.savePlayers();
      name.setText("");
      name.requestFocus();
      refresh.run();
    };
    add.setOnClickListener(v -> { sound.click(); addName.run(); });
    name.setOnEditorActionListener((v, action, event) -> {
      if (event == null || event.getAction() == KeyEvent.ACTION_DOWN) addName.run();
      return true;
    });
    refresh.run();
  }
  private void intro(Game g, List<String> chosen) {
    final List<String> sel = chosen != null ? chosen : new ArrayList<>(store.players.subList(0, Math.min(g.max, store.players.size())));
    scene = g.id;
    screen(g.name, this::home);
    muted(g.about);
    card(g.rules);
    text("منو يلعب؟ (" + g.min + " إلى " + g.max + ")");
    List<Integer> on = new ArrayList<>();
    for (int i = 0; i < store.players.size(); i++) if (sel.contains(store.players.get(i))) on.add(i);
    grid(store.players, 3, on, i -> {
      String p = store.players.get(i);
      if (!sel.remove(p)) sel.add(p);
      List<String> ordered = new ArrayList<>(store.players);
      ordered.retainAll(sel);
      intro(g, ordered);
    });
    wide("➕ تعديل الأسماء", false, () -> players(() -> intro(g, null)));
    boolean ok = sel.size() >= g.min && sel.size() <= g.max;
    if (ok) wide("يلا", true, () -> { store.played(g.id); scene(g.id); g.start.accept(new ArrayList<>(sel)); overlay("curtain", g.id, g.name); });
    else muted("مختارين " + sel.size() + "، والمطلوب " + g.min + " إلى " + g.max);
  }
  private void rules() {
    screen("📖 القواعد", this::home);
    card("• موبايل واحد، بلا نت ولا تسجيل.\n• من 2 إلى 12 لاعب.\n• لا تباوعون على أسرار غيركم.\n• الكلمات ما تتكرر إلى أن تخلص كلمات التصنيف.");
    for (Game g : games) card(g.icon + " " + g.name + " (" + g.min + " - " + g.max + ")\n\n" + g.rules);
  }
  private void settings() {
    screen("⚙️ الإعدادات", this::home);
    text("الثيم");
    List<String> l = new ArrayList<>();
    int on = 0;
    wide("🌗 تلقائي: فاتح بالنهار وغامق بالليل", store.theme().equals("auto"), () -> { store.theme("auto"); settings(); });
    if (store.theme().equals("auto")) on = -1;
    for (int i = 0; i < THEMES.length; i++) { if (THEMES[i][0].equals("royal") && store.journey() < 9) continue; l.add(THEMES[i][1]); if (THEMES[i][0].equals(store.theme())) on = i; }
    LinearLayout r = null;
    for (int i = 0; i < l.size(); i++) {
      if (i % 3 == 0) { r = row(); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(8); page.addView(r, lp); }
      final int k = i;
      Button b = dress(new ThemeTile(this, THEMES[i], i == on), THEMES[i][1], false, () -> { store.theme(THEMES[k][0]); settings(); });
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
      p.setMarginStart(dp(4));
      p.setMarginEnd(dp(4));
      r.addView(b, p);
    }
    for (int i = l.size(); r != null && i % 3 != 0; i++) r.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    text("الصوت");
    String[][] flags = {{"music", "🎵 الموسيقى"}, {"alerts", "🔔 التنبيهات"}, {"clicks", "👆 صوت النقر"}, {"buzz", "📳 الاهتزاز"}, {"voice", "🎙️ صوت المذيع"}, {"ambient", "🏮 أصوات الأجواء"}};
    for (String[] f : flags) wide(f[1] + ": " + (store.flag(f[0]) ? "شغّال" : "طافي"), store.flag(f[0]), () -> { store.toggle(f[0]); sound.music(true); sound.resumeAmbient(); settings(); });
    wide("🎙️ سجّل صوت المذيع", true, this::voices);
    text("البيانات");
    wide("تصفير سجل الكلمات المستعملة (" + store.usedCount() + ")", false, () -> ask("تصفّر السجل؟", () -> { store.clearUsed(); settings(); }));
  }
  private void voices() {
    screen("🎙️ صوت المذيع", () -> { voice.stop(); settings(); });
    card("سجّلوا الجمل بأصواتكم العراقية، وتشتغل وقتها باللعبة. التسجيل يبقى على الموبايل بس.\nاضغط «سجّل»، احچي، وبعدين «وگف».");
    for (String[] line : Voice.LINES) {
      final String key = line[0];
      card("«" + line[1] + "»" + (voice.has(key) ? "  ✅" : ""));
      wide("⏺️ سجّل", false, () -> {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) { requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1); return; }
        if (!voice.record(key)) { toast("ما گدرت أسجل."); return; }
        new AlertDialog.Builder(this).setMessage("🔴 احچي هسه:\n" + line[1]).setCancelable(false).setPositiveButton("وگف", (d, w) -> { voice.stop(); voices(); }).show();
      });
      if (voice.has(key)) grid(Arrays.asList("▶️ اسمع", "🗑️ امسح"), 2, null, i -> { if (i == 0) voice.play(key); else { voice.delete(key); voices(); } });
    }
  }
  private void words() {
    screen("🗂️ الكلمات", this::home);
    List<Store.Cat> cats = store.cats();
    List<Store.Word> all = store.words();
    muted("إصدار القاعدة " + Data.VERSION + " · " + all.size() + " كلمة");
    List<String> l = new ArrayList<>();
    for (Store.Cat c : cats) { int n = 0; for (Store.Word w : all) if (w.cat.equals(c.id)) n++; l.add(c.icon + " " + c.name + " (" + n + ")"); }
    grid(l, 2, null, i -> category(cats.get(i)));
    text("تصنيف جديد");
    EditText name = input("اسم التصنيف", 1);
    EditText list = input("الكلمات، بينها فارزة أو كل وحدة بسطر", 3);
    wide("ضيف التصنيف", true, () -> {
      String err = store.addCat(name.getText().toString(), list.getText().toString());
      if (err.isEmpty()) words(); else toast(err);
    });
    text("حزم التحديث");
    wide("نسخ إضافاتي", false, () -> {
      ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("pack", store.exportPack()));
      toast("انتسخت الحزمة.");
    });
    EditText pack = input("الصق حزمة كلمات هنا", 3);
    wide("استيراد", false, () -> {
      int n = store.importPack(pack.getText().toString());
      if (n < 0) toast("الحزمة مو صحيحة."); else { words(); toast("انضافت " + n + " كلمة."); }
    });
  }
  private void category(Store.Cat c) {
    screen(c.icon + " " + c.name, this::words);
    StringBuilder s = new StringBuilder();
    for (Store.Word w : store.words()) if (w.cat.equals(c.id)) s.append(s.length() > 0 ? "، " : "").append(w.text);
    card(s.toString());
    EditText more = input("ضيف كلمات", 2);
    wide("إضافة", true, () -> { store.addWords(c.id, more.getText().toString()); category(c); });
    if (c.id.startsWith("u") && c.icon.equals("⭐")) wide("🗑️ حذف التصنيف", false, () -> ask("تحذف التصنيف وكلماته؟", () -> { store.deleteCat(c.id); words(); }));
  }
}
