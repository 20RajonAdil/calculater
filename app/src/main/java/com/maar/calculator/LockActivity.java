package com.maar.calculator;
import android.content.Intent;

public class LockActivity extends MainActivity {
  @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); }
  @Override void unlocked() {
    String pkg = getIntent().getStringExtra("pkg");
    LockService.open = pkg;
    finish();
    Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
    if (i != null) startActivity(i);
  }
  @Override public void onBackPressed() {
    startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  }
}
