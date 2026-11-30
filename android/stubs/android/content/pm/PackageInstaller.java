package android.content.pm;
import java.io.*;
public class PackageInstaller {
  public int createSession(SessionParams p) throws IOException { return 0; }
  public Session openSession(int id) throws IOException { return null; }
  public static class SessionParams { public SessionParams(int mode) {} }
  public static class Session implements Closeable {
    public OutputStream openWrite(String name, long offset, long length) throws IOException { return null; }
    public void fsync(OutputStream out) throws IOException {}
    public void commit(android.content.IntentSender s) {}
    public void close() {}
    public void abandon() {}
  }
}
