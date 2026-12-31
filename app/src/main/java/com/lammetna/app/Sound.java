package com.lammetna.app;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

/* all sounds are synthesised, the app ships no audio files */
final class Sound {
  private static final int RATE = 22050;
  private final Store store;
  /* one background thread owns every track, so the screen never waits for audio */
  private final ExecutorService io = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "sound"); t.setDaemon(true); return t; });
  private final Map<String, short[]> samples = new HashMap<>();
  /* only a handful of tracks stay alive: Android limits them */
  private final LinkedHashMap<String, AudioTrack> ready = new LinkedHashMap<>(16, .75f, true);
  private static final int KEEP = 12;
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
  private void effect(String key, String flag, Supplier<short[]> make) {
    if (!store.flag(flag)) return;
    io.execute(() -> {
      try {
        AudioTrack t = ready.get(key);
        if (t == null) {
          short[] pcm = samples.get(key);
          if (pcm == null) samples.put(key, pcm = make.get());
          t = track(pcm, AudioAttributes.USAGE_GAME);
          ready.put(key, t);
          Iterator<AudioTrack> oldest = ready.values().iterator();
          while (ready.size() > KEEP) { oldest.next().release(); oldest.remove(); }
        } else {
          t.stop();
          t.reloadStaticData();
        }
        t.play();
      } catch (RuntimeException ignored) { }
    });
  }
  private void play(String key, String flag, int msEach, double vol, int... notes) { effect(key, flag, () -> render(notes, msEach, vol)); }
  void click() { play("click", "clicks", 35, .12, 520); }
  void tick() { play("tick", "alerts", 70, .12, 880); }
  void end() { play("end", "alerts", 230, .3, 660, 520, 390); }
  void win() { play("win", "alerts", 140, .3, 523, 659, 784, 1047); }
  void timerStart() { play("tstart", "timer", 110, .45, 660, 990); }
  void timerStop() { play("tstop", "timer", 110, .45, 990, 495); }
  void bad() { play("bad", "alerts", 250, .3, 220, 165); }

  private static void put(short[] out, int at, double v) { if (at < out.length) out[at] = (short) Math.max(-32000, Math.min(32000, out[at] + v * Short.MAX_VALUE)); }
  /* a roll that speeds up and ends with one deep hit */
  void drum() { effect("drum", "ambient", Sound::drumRoll); }
  private static short[] drumRoll() {
    short[] out = new short[RATE * 8 / 10];
    java.util.Random r = new java.util.Random(1);
    double at = 0, gap = .09;
    while (at < .45) {
      for (int i = 0; i < 900; i++) put(out, (int) (at * RATE) + i, ((r.nextDouble() * 2 - 1) * .5 + Math.sin(2 * Math.PI * 150 * i / RATE)) * (1 - i / 900.0) * (.08 + at * .3));
      at += gap;
      gap = Math.max(.035, gap * .82);
    }
    for (int i = 0; i < RATE / 4; i++) put(out, (int) (.5 * RATE) + i, Math.sin(2 * Math.PI * 70 * i / RATE) * Math.exp(-i / 1500.0) * .8);
    return out;
  }
  /* a die rattling across the table: sharp knocks that slow down, then one thud */
  void dice() {
    int k = Logic.R.nextInt(3);
    effect("dice" + k, "alerts", () -> rattle(k));
  }
  private static short[] rattle(int seed) {
    short[] out = new short[RATE * 11 / 10];
    java.util.Random r = new java.util.Random(10 + seed);
    double at = 0, gap = .045;
    while (at < .9) {
      double pitch = 1400 + r.nextInt(1500), loud = .32 * (1 - at * .5);
      for (int i = 0; i < 420; i++) put(out, (int) (at * RATE) + i, (Math.sin(2 * Math.PI * pitch * i / RATE) * .5 + (r.nextDouble() - .5)) * Math.exp(-i / 70.0) * loud);
      at += gap + r.nextDouble() * .02;
      gap *= 1.11;
    }
    for (int i = 0; i < 2000; i++) put(out, (int) (.98 * RATE) + i, Math.sin(2 * Math.PI * 240 * i / RATE) * Math.exp(-i / 320.0) * .5);
    return out;
  }
  /* soft wooden tap, rising a little with every square */
  void step(int n) {
    int k = Math.min(n, 12);
    effect("step" + k, "alerts", () -> tap(k));
  }
  private static short[] tap(int n) {
    short[] out = new short[RATE / 10];
    double pitch = 420 * Math.pow(1.06, Math.min(n, 12));
    for (int i = 0; i < out.length; i++) put(out, i, Math.sin(2 * Math.PI * pitch * i / RATE) * Math.exp(-i / 260.0) * .3);
    return out;
  }
  private static short[] sweep(double from, double to, double seconds, double buzz) {
    short[] out = new short[(int) (RATE * seconds)];
    double phase = 0;
    for (int i = 0; i < out.length; i++) {
      double t = i / (double) out.length;
      phase += 2 * Math.PI * (from + (to - from) * t) / RATE;
      put(out, i, Math.sin(phase) * Math.sin(Math.PI * t) * .2 * (1 - buzz + buzz * Math.abs(Math.sin(i / 260.0))));
    }
    return out;
  }
  void climb() { effect("climb", "alerts", () -> sweep(330, 1320, .9, .8)); }
  void slide() { effect("slide", "alerts", () -> sweep(900, 140, 1.0, .25)); }
  void applause() { effect("applause", "ambient", Sound::clapping); }
  private static short[] clapping() {
    short[] out = new short[RATE * 3];
    java.util.Random r = new java.util.Random(2);
    for (int k = 0; k < 520; k++) {
      int at = r.nextInt(out.length - 400);
      double loud = .14 * Math.min(1, Math.min(at / (RATE * .4), (out.length - at) / (RATE * 1.0)));
      for (int i = 0; i < 260; i++) put(out, at + i, (r.nextDouble() * 2 - 1) * Math.exp(-i / 55.0) * loud);
    }
    return out;
  }
  /* looping background of a place: crickets at night, tea glasses in the coffee house */
  private AudioTrack ambient;
  private String place;
  void ambient(String name) { io.execute(() -> setPlace(name)); }
  void pauseAmbient() { io.execute(this::stopAmbient); }
  void resumeAmbient() { io.execute(this::startAmbient); }
  private void setPlace(String name) {
    if (name == null ? place == null : name.equals(place)) return;
    place = name;
    startAmbient();
  }
  private void stopAmbient() { if (ambient != null) { ambient.release(); ambient = null; } }
  private void startAmbient() {
    stopAmbient();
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
  private String asked = "home";
  void scene(String s) {
    if (s.equals(asked)) return;
    asked = s;
    io.execute(() -> scene = s);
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
  void music(boolean on) { io.execute(() -> loop(on)); }
  private void loop(boolean on) {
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
