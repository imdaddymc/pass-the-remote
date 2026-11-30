package android.content;
public class Intent implements android.os.Parcelable {
  public Intent(Context c, Class<?> cls) {}
  public String getAction() { return null; }
  public Intent setAction(String a) { return this; }
  public Intent addFlags(int f) { return this; }
  public int getIntExtra(String n, int d) { return d; }
  public String getStringExtra(String n) { return null; }
  public <T extends android.os.Parcelable> T getParcelableExtra(String n) { return null; }
}
