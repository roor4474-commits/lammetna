package com.lammetna.app;

import android.content.Context;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import java.io.File;

/* the announcer speaks with lines the players record themselves, kept on the phone */
final class Voice {
  static final String[][] LINES = {
    {"night", "المدينة نامت... الكل يغمّض"}, {"morning", "طلع الصبح يا أهل المدينة"}, {"killed", "انقتل واحد!"}, {"saved", "محد مات الليلة"},
    {"vote", "يلا صوّتوا"}, {"time", "خلص الوقت!"}, {"thirty", "أهلاً بيكم بتحدي ثلاثين"}, {"ring", "وين المحبس؟"}, {"win", "مبروك للفايز!"}};
  private final Context context;
  private MediaRecorder recorder;
  private MediaPlayer player;
  Voice(Context c) { context = c; }
  private File file(String key) { return new File(context.getFilesDir(), "voice_" + key + ".m4a"); }
  boolean has(String key) { return file(key).exists(); }
  boolean recording() { return recorder != null; }
  void delete(String key) { file(key).delete(); }

  boolean record(String key) {
    stop();
    try {
      recorder = new MediaRecorder();
      recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
      recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
      recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
      recorder.setAudioSamplingRate(44100);
      recorder.setAudioEncodingBitRate(96000);
      recorder.setMaxDuration(6000);
      recorder.setOutputFile(file(key).getAbsolutePath());
      recorder.prepare();
      recorder.start();
      return true;
    } catch (Exception e) { release(); delete(key); return false; }
  }
  void stop() {
    if (recorder == null) return;
    try { recorder.stop(); } catch (RuntimeException ignored) { }
    release();
  }
  private void release() { if (recorder != null) recorder.release(); recorder = null; }
  void play(String key) {
    if (!has(key)) return;
    try {
      if (player != null) player.release();
      player = new MediaPlayer();
      player.setDataSource(file(key).getAbsolutePath());
      player.prepare();
      player.start();
    } catch (Exception ignored) { }
  }
}
