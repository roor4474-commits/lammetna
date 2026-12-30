package com.lammetna.app;

import java.util.*;

/* the computer opponent; level 0 easy, 1 medium, 2 hard. Pure rules, no Android */
final class AI {
  static int ludo(int[][] pos, int[] colors, int me, int die, int level) {
    List<Integer> can = new ArrayList<>();
    for (int t = 0; t < 4; t++) if (Logic.canMove(pos[me][t], die)) can.add(t);
    if (can.isEmpty()) return 0;
    if (level == 0) return Logic.any(can);
    int best = can.get(0);
    double top = -1e9;
    for (int t : can) {
      int[][] copy = new int[pos.length][];
      for (int i = 0; i < pos.length; i++) copy[i] = pos[i].clone();
      int from = copy[me][t], hit = Logic.move(copy, colors, me, t, die), to = copy[me][t];
      double v = hit * 60 + (to == Logic.LUDO_HOME ? 50 : 0) + (from < 0 ? 30 : 0) + to * .4;
      if (level == 2) v += (danger(pos, colors, me, from) - danger(copy, colors, me, to)) * 35 + (to > 50 && from <= 50 ? 20 : 0);
      if (v > top) { top = v; best = t; }
    }
    return best;
  }
  /* 1 when an opponent sits one to six squares behind this spot */
  private static int danger(int[][] pos, int[] colors, int me, int progress) {
    if (progress < 0 || progress > 50) return 0;
    int cell = Logic.cellOf(colors[me], progress);
    if (Logic.safe(cell)) return 0;
    for (int p = 0; p < pos.length; p++)
      for (int q : pos[p])
        if (p != me && q >= 0 && q <= 50) {
          int gap = (cell - Logic.cellOf(colors[p], q) + 52) % 52;
          if (gap >= 1 && gap <= 6) return 1;
        }
    return 0;
  }

  /* four in a row: the column to drop into for player me */
  static int four(int[][] g, int me, int level) {
    int cols = g[0].length, best = -1;
    int depth = level == 0 ? 1 : level == 1 ? 3 : 5;
    double top = -1e18;
    List<Integer> order = new ArrayList<>();
    for (int c = 0; c < cols; c++) if (g[0][c] < 0) order.add(c);
    if (level == 0 && Logic.R.nextInt(3) == 0) return Logic.any(order);
    Collections.shuffle(order, Logic.R);
    for (int c : order) {
      int r = drop(g, c, me);
      double v = Logic.four(g, r, c) ? 1e9 : -search(g, 1 - me, depth - 1, -1e18, 1e18);
      g[r][c] = -1;
      v -= Math.abs(c - cols / 2) * .5;
      if (v > top) { top = v; best = c; }
    }
    return best;
  }
  private static int drop(int[][] g, int c, int who) {
    int r = g.length - 1;
    while (g[r][c] >= 0) r--;
    g[r][c] = who;
    return r;
  }
  private static double search(int[][] g, int who, int depth, double alpha, double beta) {
    if (depth <= 0) return value(g, who);
    boolean any = false;
    for (int c = 0; c < g[0].length; c++) {
      if (g[0][c] >= 0) continue;
      any = true;
      int r = drop(g, c, who);
      double v = Logic.four(g, r, c) ? 1e8 + depth : -search(g, 1 - who, depth - 1, -beta, -alpha);
      g[r][c] = -1;
      if (v > alpha) alpha = v;
      if (alpha >= beta) break;
    }
    return any ? alpha : 0;
  }
  private static double value(int[][] g, int who) {
    int h = g.length, w = g[0].length;
    double score = 0;
    int[][] dirs = {{0,1},{1,0},{1,1},{1,-1}};
    for (int r = 0; r < h; r++)
      for (int c = 0; c < w; c++)
        for (int[] d : dirs) {
          int er = r + d[0] * 3, ec = c + d[1] * 3;
          if (er < 0 || er >= h || ec < 0 || ec >= w) continue;
          int mine = 0, theirs = 0;
          for (int i = 0; i < 4; i++) { int v = g[r + d[0] * i][c + d[1] * i]; if (v == who) mine++; else if (v >= 0) theirs++; }
          if (theirs == 0) score += mine == 3 ? 12 : mine == 2 ? 3 : 0;
          if (mine == 0) score -= theirs == 3 ? 14 : theirs == 2 ? 3 : 0;
        }
    return score;
  }

  /* dots and boxes: returns {0 horizontal or 1 vertical, row, column} */
  static int[] dots(boolean[][] h, boolean[][] v, int level) {
    List<int[]> free = new ArrayList<>(), takes = new ArrayList<>(), safe = new ArrayList<>();
    for (int r = 0; r < h.length; r++) for (int c = 0; c < h[0].length; c++) if (!h[r][c]) free.add(new int[]{0, r, c});
    for (int r = 0; r < v.length; r++) for (int c = 0; c < v[0].length; c++) if (!v[r][c]) free.add(new int[]{1, r, c});
    Collections.shuffle(free, Logic.R);
    if (level == 0 && Logic.R.nextInt(3) > 0) return free.get(0);
    for (int[] m : free) {
      int sides = most(h, v, m);
      if (sides == 3) takes.add(m); else if (sides < 2) safe.add(m);
    }
    if (!takes.isEmpty()) return takes.get(0);
    if (!safe.isEmpty()) return safe.get(0);
    if (level < 2) return free.get(0);
    /* forced to give something away: give the shortest chain */
    int[] best = free.get(0);
    int least = 999;
    for (int[] m : free) {
      int given = chain(copy(h), copy(v), m);
      if (given < least) { least = given; best = m; }
    }
    return best;
  }
  private static boolean[][] copy(boolean[][] a) { boolean[][] o = new boolean[a.length][]; for (int i = 0; i < a.length; i++) o[i] = a[i].clone(); return o; }
  private static int sides(boolean[][] h, boolean[][] v, int r, int c) { return (h[r][c] ? 1 : 0) + (h[r + 1][c] ? 1 : 0) + (v[r][c] ? 1 : 0) + (v[r][c + 1] ? 1 : 0); }
  /* the fullest box touching this line, before drawing it */
  private static int most(boolean[][] h, boolean[][] v, int[] m) {
    int n = v.length, out = 0, r = m[1], c = m[2];
    if (m[0] == 0) { if (r > 0) out = sides(h, v, r - 1, c); if (r < n) out = Math.max(out, sides(h, v, r, c)); }
    else { if (c > 0) out = sides(h, v, r, c - 1); if (c < n) out = Math.max(out, sides(h, v, r, c)); }
    return out;
  }
  /* boxes the opponent could take in a row after this move */
  private static int chain(boolean[][] h, boolean[][] v, int[] first) {
    (first[0] == 0 ? h : v)[first[1]][first[2]] = true;
    int n = v.length, taken = 0;
    boolean again = true;
    while (again) {
      again = false;
      for (int r = 0; r < n; r++)
        for (int c = 0; c < n; c++)
          if (sides(h, v, r, c) == 3) { h[r][c] = h[r + 1][c] = v[r][c] = v[r][c + 1] = true; taken++; again = true; }
    }
    return taken;
  }
}
