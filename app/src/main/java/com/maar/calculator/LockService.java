package com.maar.calculator;
import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;
import java.util.HashSet;

public class LockService extends AccessibilityService {
  static String open;
  private final BroadcastReceiver off = new BroadcastReceiver() {
    @Override public void onReceive(Context c, Intent i) { open = null; }
  };
  @Override protected void onServiceConnected() { registerReceiver(off, new IntentFilter(Intent.ACTION_SCREEN_OFF)); }
  @Override public void onAccessibilityEvent(AccessibilityEvent e) {
    if (e.getPackageName() == null) return;
    String pkg = e.getPackageName().toString();
    String ime = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
    if (pkg.equals(getPackageName()) || pkg.equals("com.android.systemui") || (ime != null && ime.startsWith(pkg + "/"))) return;
    if (!pkg.equals(open)) open = null;
    if (open == null && Store.p(this).getStringSet("locked", new HashSet<>()).contains(pkg))
      startActivity(new Intent(this, LockActivity.class).putExtra("pkg", pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  }
  @Override public void onInterrupt() {}
}
