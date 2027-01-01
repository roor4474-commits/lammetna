package com.lammetna.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
import org.json.*;

/* everything is kept on the device */
final class Store {
  static final class Word { final String id, cat, text, tags; Word(String c, String t, String g) { id = c + ":" + Logic.norm(t); cat = c; text = t; tags = g; } }
  static final class Cat { final String id, name, icon, tags; Cat(String i, String n, String c, String t) { id = i; name = n; icon = c; tags = t; } }

  private final SharedPreferences p;
  final List<String> players = new ArrayList<>();
  private final Set<String> used = new HashSet<>();
  private JSONObject custom;
  private List<Cat> catCache;
  private List<Word> wordCache;

  Store(Context c) {
    p = c.getSharedPreferences("lammetna", Context.MODE_PRIVATE);
    try {
      JSONArray a = new JSONArray(p.getString("players", "[]"));
      for (int i = 0; i < a.length(); i++) players.add(a.getString(i));
      JSONArray u = new JSONArray(p.getString("used", "[]"));
      for (int i = 0; i < u.length(); i++) used.add(u.getString(i));
      custom = new JSONObject(p.getString("custom", "{\"cats\":[],\"words\":[]}"));
    } catch (JSONException e) { custom = new JSONObject(); }
    try {
      if (custom.optJSONArray("cats") == null) custom.put("cats", new JSONArray());
      if (custom.optJSONArray("words") == null) custom.put("words", new JSONArray());
    } catch (JSONException ignored) { }
  }
  private void put(String k, String v) {
    if (k.equals("custom")) { catCache = null; wordCache = null; }
    p.edit().putString(k, v).apply();
  }
  /* the last games played, newest first */
  List<String> recent() {
    List<String> l = new ArrayList<>();
    for (String s : p.getString("recent", "").split(",")) if (!s.isEmpty()) l.add(s);
    return l;
  }
  void played(String id) {
    List<String> l = recent();
    l.remove(id);
    l.add(0, id);
    put("recent", String.join(",", l.subList(0, Math.min(3, l.size()))));
  }
  String theme() { return p.getString("theme", "auto"); }
  void theme(String t) { put("theme", t); }
  boolean flag(String k) { return p.getBoolean(k, !k.equals("music")); }
  void toggle(String k) { p.edit().putBoolean(k, !flag(k)).apply(); }
  void savePlayers() { put("players", new JSONArray(players).toString()); }
  private void saveUsed() { put("used", new JSONArray(used).toString()); }
  int usedCount() { return used.size(); }
  void clearUsed() { used.clear(); saveUsed(); }

  /* guessed from the name until someone corrects it */
  boolean girl(String player) {
    int set = p.getInt("girl_" + player, -1);
    return set < 0 ? Names.girl(player) : set == 1;
  }
  void girl(String player, boolean yes) { p.edit().putInt("girl_" + player, yes ? 1 : 0).apply(); }
  /* the characters this player can have: only their own kind, plus what the journey unlocked */
  private List<Integer> looks(String player) {
    boolean girl = girl(player);
    List<Integer> looks = new ArrayList<>();
    for (int i : girl ? Face.GIRLS : Face.BOYS) looks.add(i);
    if (journey() >= 3) looks.add(Face.NINJA);
    if (journey() >= 6) looks.add(Face.ASTRONAUT);
    if (journey() >= 12) looks.add(girl ? Face.PRINCESS : Face.KING);
    return looks;
  }
  int face(String player) {
    int chosen = p.getInt("face_" + player, -1);
    List<Integer> looks = looks(player);
    if (looks.contains(chosen)) return chosen;
    /* players of one kind start with different characters */
    boolean girl = girl(player);
    int before = 0;
    for (String other : players) {
      if (other.equals(player)) break;
      if (girl(other) == girl) before++;
    }
    int[] own = girl ? Face.GIRLS : Face.BOYS;
    return own[before % own.length];
  }
  void nextFace(String player) {
    List<Integer> looks = looks(player);
    p.edit().putInt("face_" + player, looks.get((looks.indexOf(face(player)) + 1) % looks.size())).apply();
  }
  int number(String k) { return p.getInt(k, 0); }
  void number(String k, int v) { p.edit().putInt(k, v).apply(); }
  int journey() { return number("journey"); }
  /* counters behind the end of night titles */
  private static final String[] STATS = {"liar", "doctor", "firstdead", "detective", "luck"};
  Map<String, Integer> stat(String key) { return counts("stat_" + key); }
  void addStat(String key, List<String> names) { count("stat_" + key, names); }
  private Map<String, Integer> counts(String k) {
    Map<String, Integer> m = new LinkedHashMap<>();
    for (String line : p.getString(k, "").split("\n")) {
      int i = line.lastIndexOf('\t');
      if (i > 0) m.put(line.substring(0, i), Integer.parseInt(line.substring(i + 1)));
    }
    return m;
  }
  private void count(String k, List<String> names) {
    Map<String, Integer> m = counts(k);
    for (String n : names) m.merge(n, 1, Integer::sum);
    StringBuilder s = new StringBuilder();
    for (Map.Entry<String, Integer> e : m.entrySet()) s.append(e.getKey()).append('\t').append(e.getValue()).append('\n');
    put(k, s.toString());
  }
  /* night leaderboard */
  Map<String, Integer> wins() { return counts("wins"); }
  void addWins(List<String> names) { count("wins", names); }
  void clearWins() { put("wins", ""); for (String k : STATS) put("stat_" + k, ""); }

  List<Cat> cats() {
    if (catCache != null) return new ArrayList<>(catCache);
    List<Cat> out = new ArrayList<>();
    for (String[] c : Data.CATS) out.add(new Cat(c[0], c[1], c[2], c[3]));
    JSONArray a = custom.optJSONArray("cats");
    for (int i = 0; i < a.length(); i++) { JSONObject o = a.optJSONObject(i); out.add(new Cat(o.optString("id"), o.optString("name"), "⭐", "mime,link")); }
    catCache = new ArrayList<>(out);
    return out;
  }
  Cat cat(String id) { for (Cat c : cats()) if (c.id.equals(id)) return c; return null; }
  List<Word> words() {
    if (wordCache != null) return new ArrayList<>(wordCache);
    Map<String, Word> out = new LinkedHashMap<>();
    for (String[] c : Data.CATS) for (String t : c[4].split("،")) { Word w = new Word(c[0], t, c[3]); out.put(w.id, w); }
    JSONArray a = custom.optJSONArray("words");
    for (int i = 0; i < a.length(); i++) {
      JSONObject o = a.optJSONObject(i);
      Cat c = cat(o.optString("c"));
      if (c == null) continue;
      Word w = new Word(c.id, o.optString("t"), c.tags);
      if (!out.containsKey(w.id)) out.put(w.id, w);
    }
    wordCache = new ArrayList<>(out.values());
    return new ArrayList<>(wordCache);
  }
  /* n unused words; only the exhausted pool is recycled */
  List<Word> pick(List<Word> pool, int n) {
    List<Word> free = new ArrayList<>();
    for (Word w : pool) if (!used.contains(w.id)) free.add(w);
    List<Word> out = Logic.shuffled(free);
    if (out.size() > n) out = new ArrayList<>(out.subList(0, n));
    if (out.size() < n) {
      for (Word w : pool) used.remove(w.id);
      for (Word w : Logic.shuffled(pool)) if (out.size() < n && !out.contains(w)) out.add(w);
    }
    for (Word w : out) used.add(w.id);
    saveUsed();
    return out;
  }
  private static List<String> split(String raw) {
    Map<String, String> m = new LinkedHashMap<>();
    for (String s : raw.split("[\n،,]+")) { String t = s.trim(); if (!t.isEmpty()) m.put(Logic.norm(t), t); }
    return new ArrayList<>(m.values());
  }
  private int addWords(String cat, List<String> list) {
    Set<String> have = new HashSet<>();
    for (Word w : words()) have.add(w.id);
    int n = 0;
    try {
      for (String t : list) if (have.add(new Word(cat, t, "").id)) { custom.optJSONArray("words").put(new JSONObject().put("c", cat).put("t", t)); n++; }
    } catch (JSONException ignored) { }
    put("custom", custom.toString());
    return n;
  }
  int addWords(String cat, String raw) { return addWords(cat, split(raw)); }
  String addCat(String name, String raw) {
    String n = name.trim();
    if (n.isEmpty()) return "اكتب اسم التصنيف.";
    for (Cat c : cats()) if (Logic.norm(c.name).equals(Logic.norm(n))) return "هذا التصنيف موجود.";
    List<String> l = split(raw);
    if (l.size() < 8) return "لازم 8 كلمات مختلفة على الأقل.";
    String id = "u" + Long.toString(System.currentTimeMillis(), 36);
    try { custom.optJSONArray("cats").put(new JSONObject().put("id", id).put("name", n)); } catch (JSONException ignored) { }
    catCache = null;
    addWords(id, l);
    return "";
  }
  void deleteCat(String id) {
    try {
      JSONArray cats = new JSONArray(), words = new JSONArray(), a = custom.optJSONArray("cats"), w = custom.optJSONArray("words");
      for (int i = 0; i < a.length(); i++) if (!a.optJSONObject(i).optString("id").equals(id)) cats.put(a.optJSONObject(i));
      for (int i = 0; i < w.length(); i++) if (!w.optJSONObject(i).optString("c").equals(id)) words.put(w.optJSONObject(i));
      custom.put("cats", cats).put("words", words);
    } catch (JSONException ignored) { }
    put("custom", custom.toString());
  }
  String exportPack() {
    try { return new JSONObject(custom.toString()).put("type", "party-pack").put("version", Data.VERSION).toString(); }
    catch (JSONException e) { return ""; }
  }
  /* returns words added, or -1 for an invalid pack; same format as the web version */
  int importPack(String text) {
    try {
      JSONObject o = new JSONObject(text);
      if (!o.getString("type").equals("party-pack")) return -1;
      JSONArray cats = o.optJSONArray("cats"), words = o.getJSONArray("words");
      for (int i = 0; cats != null && i < cats.length(); i++) {
        JSONObject c = cats.getJSONObject(i);
        String id = c.getString("id");
        if (id.matches("u[a-z0-9]+") && cat(id) == null) custom.optJSONArray("cats").put(new JSONObject().put("id", id).put("name", c.getString("name")));
        catCache = null;
      }
      int n = 0;
      for (int i = 0; i < words.length(); i++) {
        JSONObject w = words.getJSONObject(i);
        if (cat(w.getString("c")) != null && !w.getString("t").trim().isEmpty()) n += addWords(w.getString("c"), Collections.singletonList(w.getString("t").trim()));
      }
      put("custom", custom.toString());
      return n;
    } catch (JSONException e) { return -1; }
  }
}
