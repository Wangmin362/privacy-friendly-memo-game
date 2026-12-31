package cn.simple;

import android.app.Activity;
import android.content.res.AssetFileDescriptor;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

abstract class Base extends Activity {
  final int ink = 0xff173f3b, teal = 0xff116655, cream = 0xfffff9ec, gold = 0xffffdf92;
  LinearLayout page;
  TextView message;
  private MediaPlayer player;
  private final ArrayDeque<String> clips = new ArrayDeque<>();
  abstract void draw();
  abstract void open();
  abstract void act(int action);
  public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setStatusBarColor(teal);
    page = bar(false);
    page.setBackgroundColor(cream);
    page.setPadding(dp(10), dp(8), dp(10), dp(8));
    setContentView(page);
    open();
  }
  public void onConfigurationChanged(Configuration c) {
    super.onConfigurationChanged(c);
    draw();
  }
  int dp(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }
  boolean wide() {
    return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
  }
  LinearLayout bar(boolean row) {
    LinearLayout v = new LinearLayout(this);
    v.setOrientation(row ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
    v.setGravity(Gravity.CENTER);
    return v;
  }
  void put(LinearLayout p, View v, float weight) {
    boolean row = p.getOrientation() == 0;
    LinearLayout.LayoutParams lp =
        new LinearLayout.LayoutParams(row ? 0 : -1, row ? -1 : 0, weight);
    lp.setMargins(dp(4), dp(4), dp(4), dp(4));
    p.addView(v, lp);
  }
  TextView label(String text, int size, int bg) {
    TextView v = new TextView(this);
    v.setGravity(Gravity.CENTER);
    v.setText(text);
    v.setTypeface(Typeface.DEFAULT_BOLD);
    v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, size);
    v.setTextColor(bg == teal ? Color.WHITE : ink);
    GradientDrawable shape = new GradientDrawable();
    shape.setColor(bg);
    shape.setCornerRadius(dp(17));
    v.setBackground(shape);
    return v;
  }
  void key(LinearLayout p, String text, int size, int bg, final int id) {
    TextView v = label(text, size, bg);
    v.setFocusable(true);
    v.setOnClickListener(new View.OnClickListener() {
      public void onClick(View button) {
        act(id);
      }
    });
    put(p, v, 1);
  }
  void status(String text) {
    message = label(text, wide() ? 23 : 24, cream);
    put(page, message, 1);
    message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  }
  void say(String... names) {
    stop();
    Collections.addAll(clips, names);
    next();
  }
  private void next() {
    if (clips.isEmpty())
      return;
    try (AssetFileDescriptor fd = getAssets().openFd(clips.remove() + ".mp3")) {
      player = new MediaPlayer();
      player.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
      player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
        public void onCompletion(MediaPlayer m) {
          if (player != m)
            return;
          player = null;
          m.release();
          next();
        }
      });
      player.prepare();
      player.start();
    } catch (Exception e) {
      stop();
      message.setText("请点「再听」重试");
    }
  }
  void stop() {
    clips.clear();
    if (player != null) {
      player.release();
      player = null;
    }
  }
  protected void onPause() {
    stop();
    super.onPause();
  }
}
