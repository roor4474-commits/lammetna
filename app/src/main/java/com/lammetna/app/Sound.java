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

  void music(boolean on) {
    if (music != null) { music.release(); music = null; }
    if (!on || !store.flag("music")) return;
    try {
      short[] pcm = render(new int[]{262,330,392,440,392,330,294,330,220,262,330,392,330,294,262,196}, 600, .07);
      music = track(pcm, AudioAttributes.USAGE_MEDIA);
      music.setLoopPoints(0, pcm.length, -1);
      music.play();
    } catch (RuntimeException ignored) { }
  }
}
