package com.lammetna.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.util.*;

/* face to face: each of the two holds the card the other one has to work out by asking */
final class Duel {
  /* name | country | position | clubs played for */
  static final String[] CARDS = {
    "ميسي|🇦🇷 الأرجنتين|جناح|برشلونة، باريس سان جيرمان، إنتر ميامي",
    "كريستيانو رونالدو|🇵🇹 البرتغال|مهاجم|سبورتنغ، مانشستر يونايتد، ريال مدريد، يوفنتوس، النصر",
    "نيمار|🇧🇷 البرازيل|جناح|سانتوس، برشلونة، باريس سان جيرمان، الهلال",
    "مبابي|🇫🇷 فرنسا|مهاجم|موناكو، باريس سان جيرمان، ريال مدريد",
    "هالاند|🇳🇴 النرويج|مهاجم|سالزبورغ، دورتموند، مانشستر سيتي",
    "محمد صلاح|🇪🇬 مصر|جناح|بازل، تشيلسي، روما، ليفربول",
    "بنزيما|🇫🇷 فرنسا|مهاجم|ليون، ريال مدريد، الاتحاد",
    "مودريتش|🇭🇷 كرواتيا|وسط|دينامو زغرب، توتنهام، ريال مدريد، ميلان",
    "ليفاندوفسكي|🇵🇱 بولندا|مهاجم|دورتموند، بايرن ميونخ، برشلونة",
    "دي بروين|🇧🇪 بلجيكا|وسط|خنك، فولفسبورغ، مانشستر سيتي، نابولي",
    "زيدان|🇫🇷 فرنسا|وسط|بوردو، يوفنتوس، ريال مدريد",
    "رونالدينيو|🇧🇷 البرازيل|وسط|باريس سان جيرمان، برشلونة، ميلان",
    "رونالدو نازاريو|🇧🇷 البرازيل|مهاجم|برشلونة، إنتر، ريال مدريد، ميلان",
    "بيليه|🇧🇷 البرازيل|مهاجم|سانتوس، نيويورك كوزموس",
    "مارادونا|🇦🇷 الأرجنتين|وسط|بوكا جونيورز، برشلونة، نابولي",
    "كرويف|🇳🇱 هولندا|مهاجم|أياكس، برشلونة",
    "بيكنباور|🇩🇪 ألمانيا|مدافع|بايرن ميونخ، نيويورك كوزموس، هامبورغ",
    "إنييستا|🇪🇸 إسبانيا|وسط|برشلونة، فيسيل كوبي",
    "تشافي|🇪🇸 إسبانيا|وسط|برشلونة، السد",
    "كاسياس|🇪🇸 إسبانيا|حارس مرمى|ريال مدريد، بورتو",
    "بوفون|🇮🇹 إيطاليا|حارس مرمى|بارما، يوفنتوس، باريس سان جيرمان",
    "راموس|🇪🇸 إسبانيا|مدافع|إشبيلية، ريال مدريد، باريس سان جيرمان",
    "بويول|🇪🇸 إسبانيا|مدافع|برشلونة",
    "مالديني|🇮🇹 إيطاليا|مدافع|ميلان",
    "توتي|🇮🇹 إيطاليا|مهاجم|روما",
    "كاكا|🇧🇷 البرازيل|وسط|ساو باولو، ميلان، ريال مدريد",
    "تييري هنري|🇫🇷 فرنسا|مهاجم|موناكو، يوفنتوس، آرسنال، برشلونة",
    "بيكهام|🏴󠁧󠁢󠁥󠁮󠁧󠁿 إنجلترا|وسط|مانشستر يونايتد، ريال مدريد، ميلان، باريس سان جيرمان",
    "جيرارد|🏴󠁧󠁢󠁥󠁮󠁧󠁿 إنجلترا|وسط|ليفربول، لوس أنجلوس غالاكسي",
    "لامبارد|🏴󠁧󠁢󠁥󠁮󠁧󠁿 إنجلترا|وسط|وست هام، تشيلسي، مانشستر سيتي",
    "روني|🏴󠁧󠁢󠁥󠁮󠁧󠁿 إنجلترا|مهاجم|إيفرتون، مانشستر يونايتد",
    "دروغبا|🇨🇮 ساحل العاج|مهاجم|مرسيليا، تشيلسي، غلطة سراي",
    "إيتو|🇨🇲 الكاميرون|مهاجم|مايوركا، برشلونة، إنتر",
    "إبراهيموفيتش|🇸🇪 السويد|مهاجم|أياكس، يوفنتوس، إنتر، برشلونة، ميلان، باريس سان جيرمان، مانشستر يونايتد",
    "سواريز|🇺🇾 أوروغواي|مهاجم|أياكس، ليفربول، برشلونة، أتلتيكو مدريد",
    "بيل|🏴󠁧󠁢󠁷󠁬󠁳󠁿 ويلز|جناح|ساوثهامبتون، توتنهام، ريال مدريد",
    "نوير|🇩🇪 ألمانيا|حارس مرمى|شالكه، بايرن ميونخ",
    "فان دايك|🇳🇱 هولندا|مدافع|سيلتيك، ساوثهامبتون، ليفربول",
    "كروس|🇩🇪 ألمانيا|وسط|بايرن ميونخ، ليفركوزن، ريال مدريد",
    "بيرلو|🇮🇹 إيطاليا|وسط|إنتر، ميلان، يوفنتوس",
    "ياشين|الاتحاد السوفيتي|حارس مرمى|دينامو موسكو",
    "راؤول|🇪🇸 إسبانيا|مهاجم|ريال مدريد، شالكه",
    "فيغو|🇵🇹 البرتغال|جناح|سبورتنغ، برشلونة، ريال مدريد، إنتر",
    "شيفتشينكو|🇺🇦 أوكرانيا|مهاجم|دينامو كييف، ميلان، تشيلسي",
    "كانافارو|🇮🇹 إيطاليا|مدافع|نابولي، بارما، إنتر، يوفنتوس، ريال مدريد",
    "محرز|🇩🇿 الجزائر|جناح|لوهافر، ليستر، مانشستر سيتي، الأهلي السعودي",
    "حكيمي|🇲🇦 المغرب|مدافع|ريال مدريد، دورتموند، إنتر، باريس سان جيرمان",
    "ياسين بونو|🇲🇦 المغرب|حارس مرمى|جيرونا، إشبيلية، الهلال",
    "فينيسيوس جونيور|🇧🇷 البرازيل|جناح|فلامنغو، ريال مدريد",
    "بيلينغهام|🏴󠁧󠁢󠁥󠁮󠁧󠁿 إنجلترا|وسط|برمنغهام، دورتموند، ريال مدريد",
    "لامين يامال|🇪🇸 إسبانيا|جناح|برشلونة",
    "يونس محمود|🇮🇶 العراق|مهاجم|الطلبة، الغرافة",
    "أحمد راضي|🇮🇶 العراق|مهاجم|الزوراء، الرشيد",
    "نشأت أكرم|🇮🇶 العراق|وسط|الشرطة، تفينتي، العين",
    "علي عدنان|🇮🇶 العراق|مدافع|ريزا سبور، أودينيزي، فانكوفر"};
  private static final int WIN = 3;
  private final MainActivity ui;
  private final Games games;
  private List<String> ps;
  private final int[] score = new int[2];
  private String table() { return ps.get(0) + "  " + score[0] + "   —   " + score[1] + "  " + ps.get(1); }
  /* secret[i] is the card player i has to guess */
  private final String[][] secret = new String[2][];
  private int round, turn;
  /* the players type the cards for each other instead of drawing from the app */
  private boolean own;

  Duel(MainActivity ui, Games games) { this.ui = ui; this.games = games; }

  private void quit() { ui.ask("تطلع من اللعبة؟", ui::home); }

  void start(List<String> two) {
    ps = new ArrayList<>(two);
    score[0] = score[1] = 0;
    round = 0;
    ui.screen("🆚 وجه لوجه", this::quit);
    ui.text("كل واحد يشوف كارت اللاعب اللي خصمه لازم يعرفه.");
    ui.card("• بالدور، اسأل سؤال جوابه «إي» أو «لا».\n• خصمك يجاوب من الكارت اللي عنده.\n• إذا عرفت لاعبك خمّن: صح تاخذ نقطة، غلط النقطة إله.\n• أول واحد يوصل " + WIN + " يفوز.");
    ui.text("منين اللاعبين؟");
    ui.wide("🎲 من لاعبين التطبيق (" + CARDS.length + ")", true, () -> { own = false; deal(); });
    ui.wide("✍️ كل واحد يكتب لاعب للثاني", false, () -> { own = true; deal(); });
  }
  private void deal() {
    if (own) {
      turn = round++ % 2;
      write(0, () -> write(1, this::play));
      return;
    }
    List<Store.Word> pool = new ArrayList<>();
    for (String s : CARDS) pool.add(new Store.Word("duel", s.substring(0, s.indexOf('|')), s));
    List<Store.Word> two = ui.store.pick(pool, 2);
    for (int i = 0; i < 2; i++) secret[i] = two.get(i).tags.split("\\|");
    turn = round++ % 2;
    show(0, () -> show(1, this::play));
  }
  /* player i types the player that the other one has to guess */
  private void write(int i, Runnable then) {
    games.handoff(ps.get(i), () -> {
      ui.screen("✍️ " + ps.get(i), this::quit);
      ui.text("اكتب اسم لاعب حتى " + ps.get(1 - i) + " يحزره. لا تخليه يشوف!");
      EditText in = ui.input("اسم اللاعب", 1);
      ui.wide("ثبّت واخفيه", true, () -> {
        String name = in.getText().toString().trim();
        if (name.length() < 2 || name.length() > 30) { ui.toast("اكتب اسم من حرفين لـ30 حرف."); return; }
        secret[1 - i] = find(name);
        then.run();
      });
    });
  }
  /* a typed name that the app knows gets the full card */
  private static String[] find(String name) {
    for (String s : CARDS) {
      String[] c = s.split("\\|");
      if (Logic.norm(c[0]).equals(Logic.norm(name))) return c;
    }
    return new String[]{name, "", "", ""};
  }
  /* player i looks at the card the other one is after */
  private void show(int i, Runnable then) {
    games.handoff(ps.get(i), () -> {
      ui.screen("🤫 " + ps.get(i), this::quit);
      ui.text("هذا لاعب " + ps.get(1 - i) + ". لا تخليه يشوف!");
      card(secret[1 - i]);
      ui.wide("حفظته، اخفيه", true, then);
    });
  }
  private void play() {
    ui.screen("🆚 وجه لوجه", this::quit);
    ui.page.addView(new ScoreBar(ui, ps, score), new LinearLayout.LayoutParams(-1, -2));
    ui.face(ps.get(turn), 120);
    ui.big("دور " + ps.get(turn) + " يسأل");
    ui.muted("مثلاً: معتزل؟ مهاجم؟ أوروبي؟ لعب بريال مدريد؟");
    ui.wide("✔️ سألت، دور " + ps.get(1 - turn), true, () -> { turn = 1 - turn; ui.sound.tick(); play(); });
    ui.wide("🎯 عرفته! أريد أخمّن", false, this::guess);
    ui.wide("👀 " + ps.get(1 - turn) + " يريد يشوف الكارت مرة ثانية", false, () -> show(1 - turn, this::play));
  }
  private void guess() {
    ui.screen("🎯 التخمين", this::quit);
    ui.big(ps.get(turn));
    ui.text("گول اسم لاعبك بصوت عالي، وبعدها نكشفه.\nخمّنة وحدة بس!");
    ui.wide("گلته، اكشفوا 🥁", true, () -> {
      List<String> names = new ArrayList<>();
      for (String s : CARDS) names.add(s.substring(0, s.indexOf('|')));
      if (!names.contains(secret[turn][0])) names.add(secret[turn][0]);
      Reveal.show(ui, this::quit, "لاعب " + ps.get(turn) + " چان...", names, null, names.indexOf(secret[turn][0]), secret[turn][0], true, this::judge);
    });
    ui.wide("رجوع", false, this::play);
  }
  private void judge() {
    ui.screen("⚖️ صح لو غلط؟", this::quit);
    card(secret[turn]);
    ui.wide("✅ خمّنه صح", true, () -> point(turn));
    ui.wide("❌ غلط", false, () -> point(1 - turn));
  }
  private void point(int who) {
    score[who]++;
    ui.sound.win();
    if (score[who] >= WIN) {
      List<String> winners = Collections.singletonList(ps.get(who));
      final String body = table();
      ui.champion(this::quit, ps, winners, () -> ui.finish("فاز " + ps.get(who) + " 🏆", body, winners, () -> start(ps)));
      return;
    }
    ui.screen("🆚 وجه لوجه", this::quit);
    ui.big("نقطة إلى " + ps.get(who));
    ui.page.addView(new ScoreBar(ui, ps, score), new LinearLayout.LayoutParams(-1, -2));
    ui.text("لاعب " + ps.get(1 - turn) + " چان: " + secret[1 - turn][0]);
    ui.wide("الجولة الجاية", true, this::deal);
  }

  /* a collector's card: shirt, name, country, position and clubs */
  private void card(String[] c) {
    View v = new View(ui) {
      final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
      @Override protected void onMeasure(int w, int h) { int s = MeasureSpec.getSize(w); setMeasuredDimension(s, Math.round(s * .9f)); }
      @Override protected void onDraw(Canvas canvas) {
        float u = getWidth() / 100f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xffd9a441);
        canvas.drawRoundRect(0, 0, 100 * u, 90 * u, 7 * u, 7 * u, p);
        p.setColor(0xff1d1833);
        canvas.drawRoundRect(2 * u, 2 * u, 98 * u, 88 * u, 6 * u, 6 * u, p);
        float[][] shirt = {{40, 8}, {26, 13}, {18, 26}, {28, 31}, {32, 26}, {32, 52}, {68, 52}, {68, 26}, {72, 31}, {82, 26}, {74, 13}, {60, 8}, {55, 13}, {45, 13}};
        Path path = new Path();
        for (int i = 0; i < shirt.length; i++) if (i == 0) path.moveTo(shirt[i][0] * u, shirt[i][1] * u); else path.lineTo(shirt[i][0] * u, shirt[i][1] * u);
        path.close();
        p.setColor(Color.parseColor(Snake.COL[(c[0].hashCode() & 0x7fffffff) % 8]));
        canvas.drawPath(path, p);
        p.setTextAlign(Paint.Align.CENTER);
        p.setColor(Color.WHITE);
        line(canvas, p, "⚽", 37 * u, 15 * u, u);
        line(canvas, p, c[0], 64 * u, 10 * u, u);
        line(canvas, p, c[1].isEmpty() ? "لاعب من اختياركم" : c[1] + "  ·  " + c[2], 73 * u, 5.5f * u, u);
        p.setColor(0xffffd54f);
        line(canvas, p, c[3], 82 * u, 4.6f * u, u);
      }
      private void line(Canvas canvas, Paint paint, String text, float y, float size, float u) {
        paint.setTextSize(size);
        while (paint.measureText(text) > 92 * u && size > 2.5f * u) paint.setTextSize(size -= u * .25f);
        canvas.drawText(text, 50 * u, y, paint);
      }
    };
    ui.page.addView(v, new LinearLayout.LayoutParams(-1, -2));
  }
}
