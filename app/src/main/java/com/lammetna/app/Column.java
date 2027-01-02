package com.lammetna.app;

import android.content.Context;
import android.widget.LinearLayout;

/* never wider than a comfortable column, so a tablet turned sideways doesn't stretch every button across it */
final class Column extends LinearLayout {
  private final int max;
  Column(Context c, int max) { super(c); this.max = max; }
  @Override protected void onMeasure(int w, int h) {
    if (MeasureSpec.getSize(w) > max) w = MeasureSpec.makeMeasureSpec(max, MeasureSpec.getMode(w));
    super.onMeasure(w, h);
  }
}
