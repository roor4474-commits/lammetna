package com.lammetna.app;

import java.util.*;

/* pure game rules, no Android imports, so they can be tested on any JVM */
final class Logic {
  static final Random R = new Random();
  static String norm(String s) {
    return s.trim().replaceAll("[\u064B-\u0652\u0640]", "").replaceAll("[أإآ]", "ا").replace('ة', 'ه').replace('ى', 'ي').replaceAll("\\s+", " ");
  }
  static <T> List<T> shuffled(Collection<T> c) { List<T> l = new ArrayList<>(c); Collections.shuffle(l, R); return l; }
  static <T> T any(List<T> l) { return l.get(R.nextInt(l.size())); }
  private static String bare(String s) { return s.startsWith("ال") ? s.substring(2) : s; }
  /* "" when the clue is legal, otherwise the reason */
  static String badClue(String clue, List<String> secret) {
    String c = clue.trim();
    if (c.isEmpty()) return "اكتب تلميح.";
    if (c.split("\\s+").length > 1) return "كلمة وحدة بس.";
    String k = bare(norm(c));
    if (k.length() < 2) return "التلميح قصير.";
    for (String w : secret)
      for (String part : norm(w).split(" ")) {
        String x = bare(part);
        if (x.equals(k) || (x.length() > 2 && k.contains(x)) || (k.length() > 2 && x.contains(k))) return "التلميح يشبه وحدة من الكلمتين.";
      }
    return "";
  }
  /* null while the mafia game goes on */
  static String mafiaWinner(int mafia, int alive) { return mafia == 0 ? "المواطنين" : mafia >= alive - mafia ? "المافيا" : null; }

  static final int[][] JUMPS = {{4,25},{13,46},{27,53},{33,49},{42,63},{50,69},{62,81},{74,92},{98,79},{95,75},{87,36},{64,19},{56,40},{47,26},{39,3},{16,6}};
  static int jump(int p) { for (int[] j : JUMPS) if (j[0] == p) return j[1]; return p; }

  /* dots and boxes: h[r][c] and v[r][c] are drawn lines, box holds owner or -1 */
  static int claim(boolean[][] h, boolean[][] v, int[][] box, int player) {
    int made = 0;
    for (int r = 0; r < box.length; r++)
      for (int c = 0; c < box.length; c++)
        if (box[r][c] < 0 && h[r][c] && h[r + 1][c] && v[r][c] && v[r][c + 1]) { box[r][c] = player; made++; }
    return made;
  }
  static boolean four(int[][] g, int r, int c) {
    int who = g[r][c];
    int[][] dirs = {{0,1},{1,0},{1,1},{1,-1}};
    for (int[] d : dirs) {
      int n = 1;
      for (int s = -1; s <= 1; s += 2) {
        int y = r + d[0] * s, x = c + d[1] * s;
        while (y >= 0 && y < g.length && x >= 0 && x < g[0].length && g[y][x] == who) { n++; y += d[0] * s; x += d[1] * s; }
      }
      if (n >= 4) return true;
    }
    return false;
  }
}
