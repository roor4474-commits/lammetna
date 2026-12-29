package com.lammetna.app;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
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

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    Games g = new Games(this);
    Boards bd = new Boards(this);
    games.add(new Game("mafia", "المافيا", "🕵️", 5, 12, "خداع", "مافيا ضد مواطنين، وياهم دكتور ومحقق.",
        "• كل واحد يشوف دوره بالسر.\n• بالليل الموبايل يدور على الأحياء: المافيا تختار ضحية، الدكتور ينقذ، المحقق يفحص، والمواطن يكتب شكه للتمويه.\n• الدكتور ما ينقذ نفس الشخص ليلتين ورا بعض.\n• بالنهار نقاش وتصويت على الطرد.\n• المواطنين يفوزون إذا خلصت المافيا، والمافيا تفوز إذا صارت قد الباقين أو أكثر.", g::mafia));
    games.add(new Game("spy", "الجاسوس", "🥷", 3, 12, "خداع", "الكل يعرف المكان إلا الجاسوس.",
        "• كل لاعب يشوف المكان ودوره، إلا الجاسوس.\n• تتساءلون بالدور بدون ما تفضحون المكان.\n• بعد الوقت تصوتون.\n• الجاسوس يكدر يخمن المكان بأي وقت: صح يفوز، غلط يخسر.\n• طرد بريء = فوز الجاسوس. من 7 لاعبين يصير جاسوسين.", g::spy));
    games.add(new Game("out", "برة السالفة", "🤷", 3, 12, "خداع", "واحد ما يعرف السالفة ويحاول يطمطمها.",
        "• الكل يشوف نفس الكلمة إلا واحد.\n• جولة أسئلة بالترتيب وبعدها أسئلة حرة.\n• تصويت سري.\n• اللي برة يخمن السالفة من 8 خيارات (نقطة).\n• المصوت الصح ياخذ نقطة، وإذا ما انكشف اللي برة ياخذ نقطتين.", g::outsider));
    games.add(new Game("act", "تمثيل الكلمات", "🎭", 2, 12, "حركة", "مثّل الكلمة بدون ولا صوت.",
        "• الممثل وحده يشوف الكلمة.\n• بلا كلام ولا أصوات.\n• كل كلمة تنعرف = نقطة، والتبديل 3 مرات.\n• فردي أو فريقين.", g::charades));
    games.add(new Game("echo", "شفرة الصدى", "📡", 3, 12, "كلمات", "تلميح من كلمة وحدة يربط كلمتين.",
        "• المشفّر يشوف كلمتين سريتين ويكتب تلميح من كلمة وحدة.\n• المخمّن يختار كلمتين من 10.\n• لاعب ثاني يكدر يعترض بزوج مختلف (قيمته 2)، وثالث يصعّد (قيمته 3).\n• المخمّن: كل كلمة صح نقطة إله ونقطة للمشفّر.\n• المعترض: الثنتين صح ياخذ قيمته، غير هيچ ينقص نقطة.\n• التلميح المخالف تنلغي جولته وينقص المشفّر نقطة.\n• أول واحد يوصل 10 يفوز.", g::echo));
    games.add(new Game("snake", "السلم والحية", "🐍", 2, 12, "طاولة", "ارمِ الزار واصعد لـ 100.",
        "• السلّم يصعّدك والحية تنزّلك.\n• الـ6 تنطيك رمية ثانية.\n• لازم توصل 100 بالضبط.", bd::snake));
    games.add(new Game("dots", "المربعات والنقاط", "🔳", 2, 6, "طاولة", "سد المربعات قبل غيرك.",
        "• بدورك ارسم خط بين نقطتين.\n• اللي يسد مربع ياخذه ويلعب مرة ثانية.\n• الأكثر مربعات يفوز.", bd::dots));
    games.add(new Game("four", "أربعة على خط", "🔴", 2, 5, "طاولة", "صف أربع أقراص ورا بعض.",
        "• بدورك نزّل قرص بعمود.\n• أول 4 على خط أفقي أو عمودي أو مائل يفوز.", bd::four));
    if (store.players.size() >= 2) home("الكل"); else splash();
  }

  private void splash() {
    screen(null, null);
    big("🎉\nلمّتنا");
    muted("ألعاب تجمعات على موبايل واحد، بلا نت");
    wide("يلا نبلش", true, () -> players(null));
  }
  void home() { home("الكل"); }
  private void home(String filter) {
    screen("🎉 لمّتنا", null);
    List<String> kinds = Arrays.asList("الكل", "خداع", "حركة", "كلمات", "طاولة");
    grid(kinds, 5, Collections.singletonList(kinds.indexOf(filter)), i -> home(kinds.get(i)));
    List<Game> shown = new ArrayList<>();
    List<String> names = new ArrayList<>();
    for (Game g : games) if (filter.equals("الكل") || g.kind.equals(filter)) { shown.add(g); names.add(g.icon + "\n" + g.name + "\n" + g.min + " - " + g.max + " لاعب"); }
    grid(names, 2, null, i -> intro(shown.get(i), null));
    grid(Arrays.asList("👥 اللاعبين (" + store.players.size() + ")", "🗂️ الكلمات", "📖 القواعد", "⚙️ الإعدادات"), 2, null, i -> {
      if (i == 0) players(null); else if (i == 1) words(); else if (i == 2) rules(); else settings();
    });
  }
  private void players(Runnable next) {
    screen("👥 اللاعبين", store.players.size() >= 2 ? this::home : null);
    EditText name = input("اسم اللاعب", 1);
    wide("ضيف", true, () -> {
      String n = name.getText().toString().trim();
      if (n.isEmpty()) return;
      if (n.length() > 18) n = n.substring(0, 18);
      if (store.players.size() >= 12) { toast("الحد الأقصى 12 لاعب."); return; }
      for (String p : store.players) if (Logic.norm(p).equals(Logic.norm(n))) { toast("هذا الاسم موجود."); return; }
      store.players.add(n);
      store.savePlayers();
      players(next);
    });
    muted(store.players.size() + " من 12 · اضغط الاسم حتى تحذفه");
    List<String> l = new ArrayList<>();
    for (String p : store.players) l.add(p + "  ✕");
    grid(l, 2, null, i -> ask("تحذف " + store.players.get(i) + "؟", () -> { store.players.remove(i); store.savePlayers(); players(next); }));
    if (store.players.size() >= 2) wide("تم", true, next != null ? next : this::home);
  }
  private void intro(Game g, List<String> chosen) {
    final List<String> sel = chosen != null ? chosen : new ArrayList<>(store.players.subList(0, Math.min(g.max, store.players.size())));
    screen(g.icon + " " + g.name, this::home);
    card(g.about + "\n\n" + g.rules);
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
    if (ok) wide("يلا", true, () -> g.start.accept(new ArrayList<>(sel)));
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
    for (int i = 0; i < THEMES.length; i++) { l.add(THEMES[i][1]); if (THEMES[i][0].equals(store.theme())) on = i; }
    grid(l, 2, Collections.singletonList(on), i -> { store.theme(THEMES[i][0]); settings(); });
    text("الصوت");
    String[][] flags = {{"music", "🎵 الموسيقى"}, {"alerts", "🔔 التنبيهات"}, {"clicks", "👆 صوت النقر"}};
    for (String[] f : flags) wide(f[1] + ": " + (store.flag(f[0]) ? "شغّال" : "طافي"), store.flag(f[0]), () -> { store.toggle(f[0]); sound.music(true); settings(); });
    text("البيانات");
    wide("تصفير سجل الكلمات المستعملة (" + store.usedCount() + ")", false, () -> ask("تصفّر السجل؟", () -> { store.clearUsed(); settings(); }));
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
