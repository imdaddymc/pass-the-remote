package android.webkit;
public class WebView extends android.view.View {
  public WebView(android.content.Context c) { super(c); }
  public WebSettings getSettings() { return null; }
  public void addJavascriptInterface(Object o, String name) {}
  public void loadUrl(String url) {}
  public void evaluateJavascript(String script, ValueCallback<String> cb) {}
  public void onPause() {}
  public void onResume() {}
}
