package android.app;
import android.content.*; import android.os.Bundle; import android.view.*;
public class Activity extends Context {
  protected void onCreate(Bundle b) {}
  protected void onNewIntent(Intent i) {}
  protected void onPause() {}
  protected void onResume() {}
  public Window getWindow() { return null; }
  public void setContentView(View v) {}
  public Intent getIntent() { return null; }
  public void finish() {}
  public boolean dispatchKeyEvent(KeyEvent e) { return false; }
  public android.content.pm.PackageManager getPackageManager() { return null; }
  public String getPackageName() { return null; }
  public void startActivity(Intent intent) {}
}
