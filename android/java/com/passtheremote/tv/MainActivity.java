package com.passtheremote.tv;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;

/** Full-screen WebView that runs the bundled game, forwards the remote's Back key to it, and finishes in-app updates. */
public class MainActivity extends Activity implements ValueCallback<String> {
  static final String ACTION_INSTALL_STATUS = "com.passtheremote.tv.INSTALL_STATUS";
  private WebView web;
  private Bridge bridge;

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().addFlags(0x80); // FLAG_KEEP_SCREEN_ON
    web = new WebView(this);
    web.setBackgroundColor(0xff17142e);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setTextZoom(100); // the page sizes its own text to the screen; a large system font would push it off-screen
    bridge = new Bridge(this);
    web.addJavascriptInterface(bridge, "PTRNative");
    setContentView(web);
    web.loadUrl("file:///android_asset/index.html");
    web.requestFocus();
    handleInstallStatus(getIntent());
  }

  @Override protected void onNewIntent(Intent intent) {
    super.onNewIntent(intent);
    handleInstallStatus(intent);
  }

  /** PackageInstaller reports back here; when it needs the user's OK we show the system's update screen. */
  private void handleInstallStatus(Intent i) {
    if (i == null || !ACTION_INSTALL_STATUS.equals(i.getAction())) return;
    int status = i.getIntExtra("android.content.pm.extra.STATUS", 1);
    if (status == -1) { // STATUS_PENDING_USER_ACTION
      Intent confirm = i.getParcelableExtra("android.intent.extra.INTENT");
      if (confirm == null) { bridge.status = "error:The installer did not open."; return; }
      confirm.addFlags(0x10000000); // FLAG_ACTIVITY_NEW_TASK
      try { startActivity(confirm); bridge.status = "confirm"; }
      catch (Throwable t) { bridge.status = "error:" + t.getMessage(); }
    } else if (status == 0) {
      bridge.status = "done";
    } else {
      String msg = i.getStringExtra("android.content.pm.extra.STATUS_MESSAGE");
      bridge.status = "error:" + (msg == null ? "Install failed (" + status + ")." : msg);
    }
  }

  @Override public boolean dispatchKeyEvent(KeyEvent e) {
    if (e.getKeyCode() != 4) return super.dispatchKeyEvent(e); // KEYCODE_BACK
    if (e.getAction() == 0 && e.getRepeatCount() == 0) {
      web.evaluateJavascript("(window.__tvBack?window.__tvBack():false)", this);
    }
    return true;
  }

  @Override public void onReceiveValue(String value) {
    if ("false".equals(value)) finish();
  }

  @Override protected void onPause() { super.onPause(); if (web != null) web.onPause(); }
  @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); }
}
