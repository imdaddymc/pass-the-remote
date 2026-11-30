package com.passtheremote.tv;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.os.Build;
import android.webkit.JavascriptInterface;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Exposed to the page as window.PTRNative: downloads a release APK and hands it to the system installer. */
public class Bridge implements Runnable {
  private final Activity activity;
  private volatile String url;
  volatile String status = "idle";

  Bridge(Activity activity) { this.activity = activity; }

  @JavascriptInterface public String getStatus() { return status; }

  @JavascriptInterface public void install(String apkUrl) {
    String s = status;
    if (s.startsWith("download") || "installing".equals(s)) return;
    if (apkUrl == null || !apkUrl.startsWith("https://github.com/imdaddymc/pass-the-remote/releases/")) {
      status = "error:That download link isn't from this app's GitHub releases.";
      return;
    }
    url = apkUrl;
    status = "download:0";
    new Thread(this, "update-download").start();
  }

  @Override public void run() {
    HttpURLConnection conn = null;
    PackageInstaller.Session session = null;
    try {
      conn = (HttpURLConnection) new URL(url).openConnection();
      conn.setInstanceFollowRedirects(true);
      conn.setConnectTimeout(15000);
      conn.setReadTimeout(30000);
      int code = conn.getResponseCode();
      if (code != 200) throw new IOException("GitHub answered " + code + ".");
      long total = conn.getContentLength();
      PackageInstaller installer = activity.getPackageManager().getPackageInstaller();
      int id = installer.createSession(new PackageInstaller.SessionParams(1)); // MODE_FULL_INSTALL
      session = installer.openSession(id);
      InputStream in = conn.getInputStream();
      OutputStream out = session.openWrite("base.apk", 0, total > 0 ? total : -1);
      byte[] buf = new byte[65536];
      long done = 0;
      int n;
      while ((n = in.read(buf)) > 0) {
        out.write(buf, 0, n);
        done += n;
        if (total > 0) status = "download:" + (done * 100 / total);
      }
      session.fsync(out);
      out.close();
      in.close();
      status = "installing";
      Intent cb = new Intent(activity, MainActivity.class).setAction(MainActivity.ACTION_INSTALL_STATUS);
      int flags = 0x08000000; // FLAG_UPDATE_CURRENT
      if (Build.VERSION.SDK_INT >= 31) flags |= 0x02000000; // FLAG_MUTABLE: the installer adds its result
      session.commit(PendingIntent.getActivity(activity, 1, cb, flags).getIntentSender());
      session.close();
      session = null;
    } catch (Throwable t) {
      status = "error:" + (t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage());
      if (session != null) { try { session.abandon(); } catch (Throwable ignored) {} }
    } finally {
      if (conn != null) conn.disconnect();
    }
  }
}
