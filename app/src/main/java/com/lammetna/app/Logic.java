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

  /* ludo: progress -1 = in yard, 0..50 = shared track, 51..55 = home column, 56 = home */
  static final int LUDO_HOME = 56;
  static final int[] SAFE = {0, 8, 13, 21, 26, 34, 39, 47};
  static int cellOf(int color, int progress) { return (color * 13 + progress) % 52; }
  static boolean safe(int cell) { for (int s : SAFE) if (s == cell) return true; return false; }
  static boolean canMove(int progress, int die) { return progress < 0 ? die == 6 : progress + die <= LUDO_HOME; }
  /* moves a token, sends captured tokens back to their yard, returns how many were captured */
  static int move(int[][] pos, int[] colors, int player, int token, int die) {
    int from = pos[player][token], to = from < 0 ? 0 : from + die;
    pos[player][token] = to;
    int hit = 0;
    if (to <= 50) {
      int cell = cellOf(colors[player], to);
      if (!safe(cell))
        for (int p = 0; p < pos.length; p++)
          for (int t = 0; t < 4; t++)
            if (p != player && pos[p][t] >= 0 && pos[p][t] <= 50 && cellOf(colors[p], pos[p][t]) == cell) { pos[p][t] = -1; hit++; }
    }
    return hit;
  }
  static boolean allHome(int[] tokens) { for (int t : tokens) if (t != LUDO_HOME) return false; return true; }
}
