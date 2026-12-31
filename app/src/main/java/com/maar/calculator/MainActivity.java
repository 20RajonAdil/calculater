package com.maar.calculator;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.*;

public class MainActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    WebView w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.setOnLongClickListener(v -> true);
    w.addJavascriptInterface(this, "Android");
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
  }
  @JavascriptInterface public boolean check(String code) {
    if (!Store.hash(code).equals(Store.p(this).getString("code", ""))) return false;
    runOnUiThread(this::unlocked);
    return true;
  }
  @JavascriptInterface public void setup() {
    runOnUiThread(() -> { if (!(this instanceof LockActivity) && !Store.p(this).contains("code")) Store.askCode(this); });
  }
  void unlocked() { startActivity(new Intent(this, VaultActivity.class)); }
}
