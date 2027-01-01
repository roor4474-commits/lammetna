package com.lammetna.app;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/* a first guess whether a name is a girl's, so the character matches. The players screen can always correct it. */
final class Names {
  private static Set<String> set(String words) {
    Set<String> s = new HashSet<>();
    for (String w : words.split(" ")) s.add(Logic.norm(w));
    return s;
  }
  private static final Set<String> GIRLS = set(
      "زينب زينه زهراء زهرا زهره فاطمة فطومه بتول نور نوره نورا هدى هبة مريم مريومه سارة ساره سارا رقية رقيه رغد رند رنا رنين ريم ريام ريهام رهف رؤى رويده "
    + "تبارك طيبة تقى يقين ايمان اية آيه ايات ايلاف انوار اسيل اصيل اسماء اسراء ازهار افنان الاء امل اماني امنة امينه اميرة انسام "
    + "بنين بشرى بان براء بيداء بلسم بسمة بسمله تمارا جنة جنات جمانة جيهان جود حنين حوراء حورية حلا حلى حنان حياة "
    + "دعاء دينا دنيا دانيه دانه ديما ذكرى رحمة رحاب رسل رفل رشا رانيا راوية رباب "
    + "سجى سرى سرور سلوى سلمى سماح سمر سمية سندس سوسن سهى سهاد سهام سيماء شهد شهلاء شيماء شمس شذى شروق شيرين "
    + "صبا ضحى ضفاف طيف عبير عذراء عهود علياء غدير غفران غسق غصون فاتن فرح فرات فدك فيحاء قمر كوثر "
    + "لبنى لجين لمى لينا لانا لارا ليلى ليان ليال لقاء مها منى مروة مينا ميس ميساء ملاك منار ميار ميرنا مآب "
    + "نبأ ندى نرجس نسرين نجلاء نجاة نغم نهى نوال نادية هاجر هالة هند هيفاء هناء ود وداد وسن وفاء ولاء وئام يسرى ياسمين يمام "
    + "انتصار اعتدال ابتهال ابتسام اقبال انعام ازل جوري جواهر رزان رتاج روان روعة ريماس سيدرا شهرزاد عبله غزل فدوه لمياء مياده هديل ورود وجدان");
  /* names of men that look like girls' names by their ending */
  private static final Set<String> MEN = set(
      "حمزة اسامة طلحة قتيبة عبيدة معاوية حذيفة عكرمة عروة ربيعة سلامة عطية خليفة جمعة طه وجيه نزيه نبيه فقيه عبدالله الله علاء ضياء بهاء صفاء رضاء اباء لواء فداء "
    + "عبدة قدامة ميسرة شحاده حمادة حماده فته كاكه");
  private static final Set<String> LATIN = set(
      "sara sarah sura zainab zaineb zeinab zahra zahraa zeina zina fatima fatimah fatma noor nour nora noura huda hiba heba mariam maryam miriam ruqaya rokaya "
    + "raghad rand rana raneen reem riyam rahaf tabarak taiba tuqa yaqeen iman eman aya ayat aseel asmaa israa alaa amal amani amna amira baneen bushra ban baraa "
    + "jana janat jumana hanin haneen hawraa hala hana hanan duaa dina donia dima rahma rusul rasha rania rabab saja sura salwa salma samar sandos sawsan suha siham "
    + "shahad shaimaa shams shatha shorouq shireen saba duha dhuha abeer ghadeer ghufran faten farah fadak qamar kawthar lubna lama lina lana lara layla laila leila "
    + "layan maha mona muna marwa mina mais malak manar mayar mirna nada narjes nasreen najlaa nagham nawal nadia hajar hind haifa wasan wafaa walaa yusra yasmin yasmine "
    + "jouri rawan rimas razan ghazal hadeel wurood emma lily lilly maria mary nadine lamar lamis tala talia joud celine yara");

  static boolean girl(String name) {
    String n = Logic.norm(name).toLowerCase(Locale.ROOT).replaceAll("[^\\p{L} ]", "").trim();
    if (n.isEmpty()) return false;
    String[] w = n.split(" ");
    String first = w[0];
    if (w.length > 1 && (first.equals("ام") || first.equals("ست") || first.equals("خاله") || first.equals("عمه") || first.equals("بيبي") || first.equals("ماما"))) return true;
    if (w.length > 1 && (first.equals("ابو") || first.equals("عمو") || first.equals("خالو"))) return false;
    if (first.startsWith("عبد")) return false;
    if (GIRLS.contains(first) || LATIN.contains(first)) return true;
    if (MEN.contains(first) || first.endsWith("الله")) return false;
    /* ة is already written ه here */
    return first.length() > 2 && (first.endsWith("ه") || first.endsWith("اء"));
  }
}
