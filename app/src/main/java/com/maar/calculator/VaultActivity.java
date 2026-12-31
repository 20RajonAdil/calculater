package com.maar.calculator;
import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.*;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.util.*;

public class VaultActivity extends Activity {
  private boolean asking;
  private Button guard;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setFitsSystemWindows(true);
    box.setBackgroundColor(0xfff6eedc);
    button(box, "Turn on app locking", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    button(box, "Change passcode", () -> Store.askCode(this));
    guard = button(box, "", this::toggleGuard);
    label();
    PackageManager pm = getPackageManager();
    TreeMap<String, String> apps = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
      String pkg = r.activityInfo.packageName;
      if (!pkg.equals(getPackageName())) apps.put(r.loadLabel(pm) + "\n" + pkg, pkg);
    }
    List<String> names = new ArrayList<>(apps.keySet());
    Set<String> locked = new HashSet<>(Store.p(this).getStringSet("locked", new HashSet<>()));
    ListView list = new ListView(this);
    list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
    list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, names));
    for (int i = 0; i < names.size(); i++) list.setItemChecked(i, locked.contains(apps.get(names.get(i))));
    list.setOnItemClickListener((a, v, i, id) -> {
      String pkg = apps.get(names.get(i));
      if (list.isItemChecked(i)) locked.add(pkg); else locked.remove(pkg);
      Store.p(this).edit().putStringSet("locked", new HashSet<>(locked)).apply();
    });
    box.addView(list);
    setContentView(box);
  }
  private Button button(LinearLayout box, String text, Runnable run) {
    Button x = new Button(this);
    x.setText(text);
    x.setOnClickListener(v -> run.run());
    box.addView(x);
    return x;
  }
  private ComponentName admin() { return new ComponentName(this, Admin.class); }
  private boolean guarded() { return getSystemService(DevicePolicyManager.class).isAdminActive(admin()); }
  private void label() { guard.setText(guarded() ? "Turn off uninstall protection" : "Turn on uninstall protection"); }
  private void toggleGuard() {
    if (guarded()) {
      getSystemService(DevicePolicyManager.class).removeActiveAdmin(admin());
      guard.setText("Turn on uninstall protection");
      return;
    }
    asking = true;
    LockService.open = "com.android.settings";
    startActivityForResult(new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
      .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin())
      .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Stops MAAR Calculator being uninstalled until you turn this off."), 1);
  }
  @Override protected void onActivityResult(int req, int res, Intent data) { asking = false; label(); }
  @Override protected void onStop() { super.onStop(); if (!asking) finish(); }
}
