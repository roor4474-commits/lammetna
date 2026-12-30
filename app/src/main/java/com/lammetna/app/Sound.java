package com.lammetna.app;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;

/* all sounds are synthesised, the app ships no audio files */
final class Sound {
  private static final int RATE = 22050;
  private final Store store;
  private final Handler h = new Handler(Looper.getMainLooper());
  private AudioTrack music;
  Sound(Store s) { store = s; }

  private static short[] render(int[] notes, int msEach, double vol) {
    int n = RATE * msEach / 1000;
    short[] out = new short[n * notes.length];
    for (int k = 0; k < notes.length; k++)
      for (int i = 0; i < n; i++) {
        double env = Math.min(1, i / 200.0) * (1 - (double) i / n);
        out[k * n + i] = (short) (Math.sin(2 * Math.PI * notes[k] * i / RATE) * env * vol * Short.MAX_VALUE);
      }
    return out;
  }
  private static AudioTrack track(short[] pcm, int usage) {
    AudioTrack t = new AudioTrack(
        new AudioAttributes.Builder().setUsage(usage).build(),
        new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build(),
        pcm.length * 2, AudioTrack.MODE_STATIC, 0);
    t.write(pcm, 0, pcm.length);
    return t;
  }
  private void play(String flag, int msEach, double vol, int... notes) {
    if (!store.flag(flag)) return;
    try {
      final AudioTrack t = track(render(notes, msEach, vol), AudioAttributes.USAGE_GAME);
      t.play();
      h.postDelayed(t::release, (long) msEach * notes.length + 200);
    } catch (RuntimeException ignored) { }
  }
  void click() { play("clicks", 45, .15, 520); }
  void tick() { play("alerts", 70, .12, 880); }
  void end() { play("alerts", 230, .3, 660, 520, 390); }
  void win() { play("alerts", 140, .3, 523, 659, 784, 1047); }
  void bad() { play("alerts", 250, .3, 220, 165); }

  private static void put(short[] out, int at, double v) { if (at < out.length) out[at] = (short) Math.max(-32000, Math.min(32000, out[at] + v * Short.MAX_VALUE)); }
  private void once(short[] pcm) {
    try {
      final AudioTrack t = track(pcm, AudioAttributes.USAGE_GAME);
      t.play();
      h.postDelayed(t::release, pcm.length * 1000L / RATE + 200);
    } catch (RuntimeException ignored) { }
  }
  /* a roll that speeds up and ends with one deep hit */
  void drum() {
    if (!store.flag("ambient")) return;
    short[] out = new short[RATE * 12 / 10];
    java.util.Random r = new java.util.Random(1);
    double at = 0, gap = .11;
    while (at < .8) {
      for (int i = 0; i < 900; i++) put(out, (int) (at * RATE) + i, ((r.nextDouble() * 2 - 1) * .5 + Math.sin(2 * Math.PI * 150 * i / RATE)) * (1 - i / 900.0) * (.08 + at * .18));
      at += gap;
      gap = Math.max(.035, gap * .84);
    }
    for (int i = 0; i < RATE / 3; i++) put(out, (int) (.85 * RATE) + i, Math.sin(2 * Math.PI * 70 * i / RATE) * Math.exp(-i / 1800.0) * .8);
    once(out);
  }
  /* a die rattling across the table: sharp knocks that slow down, then one thud */
  void dice() {
    if (!store.flag("alerts")) return;
    short[] out = new short[RATE * 11 / 10];
    java.util.Random r = new java.util.Random();
    double at = 0, gap = .045;
    while (at < .9) {
      double pitch = 1400 + r.nextInt(1500), loud = .32 * (1 - at * .5);
      for (int i = 0; i < 420; i++) put(out, (int) (at * RATE) + i, (Math.sin(2 * Math.PI * pitch * i / RATE) * .5 + (r.nextDouble() - .5)) * Math.exp(-i / 70.0) * loud);
      at += gap + r.nextDouble() * .02;
      gap *= 1.11;
    }
    for (int i = 0; i < 2000; i++) put(out, (int) (.98 * RATE) + i, Math.sin(2 * Math.PI * 240 * i / RATE) * Math.exp(-i / 320.0) * .5);
    once(out);
  }
  /* soft wooden tap, rising a little with every square */
  void step(int n) {
    if (!store.flag("alerts")) return;
    short[] out = new short[RATE / 10];
    double pitch = 420 * Math.pow(1.06, Math.min(n, 12));
    for (int i = 0; i < out.length; i++) put(out, i, Math.sin(2 * Math.PI * pitch * i / RATE) * Math.exp(-i / 260.0) * .3);
    once(out);
  }
  private void sweep(double from, double to, double seconds, double buzz) {
    if (!store.flag("alerts")) return;
    short[] out = new short[(int) (RATE * seconds)];
    double phase = 0;
    for (int i = 0; i < out.length; i++) {
      double t = i / (double) out.length;
      phase += 2 * Math.PI * (from + (to - from) * t) / RATE;
      put(out, i, Math.sin(phase) * Math.sin(Math.PI * t) * .2 * (1 - buzz + buzz * Math.abs(Math.sin(i / 260.0))));
    }
    once(out);
  }
  void climb() { sweep(330, 1320, .9, .8); }
  void slide() { sweep(900, 140, 1.0, .25); }
  void applause() {
    if (!store.flag("ambient")) return;
    short[] out = new short[RATE * 3];
    java.util.Random r = new java.util.Random(2);
    for (int k = 0; k < 520; k++) {
      int at = r.nextInt(out.length - 400);
      double loud = .14 * Math.min(1, Math.min(at / (RATE * .4), (out.length - at) / (RATE * 1.0)));
      for (int i = 0; i < 260; i++) put(out, at + i, (r.nextDouble() * 2 - 1) * Math.exp(-i / 55.0) * loud);
    }
    once(out);
  }
  /* looping background of a place: crickets at night, tea glasses in the coffee house */
  private AudioTrack ambient;
  private String place;
  void ambient(String name) {
    if (name == null ? place == null : name.equals(place)) return;
    place = name;
    resumeAmbient();
  }
  void pauseAmbient() { if (ambient != null) { ambient.release(); ambient = null; } }
  void resumeAmbient() {
    pauseAmbient();
    if (place == null || !store.flag("ambient")) return;
    boolean night = place.equals("crickets");
    short[] out = new short[RATE * (night ? 3 : 7)];
    if (night)
      for (double start : new double[]{.1, .55, 1.6, 2.05})
        for (int pulse = 0; pulse < 4; pulse++)
          for (int i = 0; i < 500; i++) put(out, (int) ((start + pulse * .05) * RATE) + i, Math.sin(2 * Math.PI * 4300 * i / RATE) * Math.sin(Math.PI * i / 500) * .035);
    else
      for (double start : new double[]{.4, .62, 3.9})
        for (int i = 0; i < RATE / 4; i++) put(out, (int) (start * RATE) + i, (Math.sin(2 * Math.PI * 2637 * i / RATE) + .6 * Math.sin(2 * Math.PI * 4186 * i / RATE)) * Math.exp(-i / 900.0) * .06);
    try {
      ambient = track(out, AudioAttributes.USAGE_MEDIA);
      ambient.setLoopPoints(0, out.length, -1);
      ambient.play();
    } catch (RuntimeException ignored) { }
  }

  private String scene = "home";
  void scene(String s) {
    if (s.equals(scene)) return;
    scene = s;
    ambient(s.equals("mhaibes") ? "tea" : null);
    music(true);
  }
  /* note list and tempo in ms: mysterious, playful or driving depending on the game */
  private int[] tune() {
    switch (scene) {
      case "mafia": return new int[]{900, 147,175,196,175,147,139,147,110};
      case "spy": return new int[]{420, 220,262,247,262,330,311,330,262,220,208,220,247};
      case "out": case "likely": return new int[]{330, 392,330,440,392,523,440,392,330,294,330,392,262};
      case "thirty": return new int[]{300, 262,262,392,262,294,294,440,294,330,330,494,392};
      case "act": case "truth": case "artist": return new int[]{280, 330,392,494,392,349,440,523,440,392,494,587,494};
      case "mhaibes": return new int[]{360, 294,311,370,392,440,392,370,311,294,262,294,294};
      case "snake": case "ludo": case "dots": case "four": return new int[]{380, 523,392,440,330,349,262,349,392,523,440,392,330};
      default: return new int[]{600, 262,330,392,440,392,330,294,330,220,262,330,392,330,294,262,196};
    }
  }
  void music(boolean on) {
    if (music != null) { music.release(); music = null; }
    if (!on || !store.flag("music")) return;
    try {
      int[] t = tune();
      short[] pcm = render(java.util.Arrays.copyOfRange(t, 1, t.length), t[0], .07);
      music = track(pcm, AudioAttributes.USAGE_MEDIA);
      music.setLoopPoints(0, pcm.length, -1);
      music.play();
    } catch (RuntimeException ignored) { }
  }
}
