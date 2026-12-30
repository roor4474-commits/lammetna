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

  private String scene = "home";
  void scene(String s) {
    if (s.equals(scene)) return;
    scene = s;
    music(true);
  }
  /* note list and tempo in ms: mysterious, playful or driving depending on the game */
  private int[] tune() {
    switch (scene) {
      case "mafia": return new int[]{900, 147,175,196,175,147,139,147,110};
      case "spy": return new int[]{420, 220,262,247,262,330,311,330,262,220,208,220,247};
      case "out": case "likely": return new int[]{330, 392,330,440,392,523,440,392,330,294,330,392,262};
      case "thirty": return new int[]{300, 262,262,392,262,294,294,440,294,330,330,494,392};
      case "act": case "truth": return new int[]{280, 330,392,494,392,349,440,523,440,392,494,587,494};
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
