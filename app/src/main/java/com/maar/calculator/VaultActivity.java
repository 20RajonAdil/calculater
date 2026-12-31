package com.maar.calculator;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.*;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.util.*;

public class VaultActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setFitsSystemWindows(true);
    box.setBackgroundColor(0xfff6eedc);
    button(box, "Turn on app locking", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    button(box, "Change passcode", () -> Store.askCode(this));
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
  private void button(LinearLayout box, String text, Runnable run) {
    Button x = new Button(this);
    x.setText(text);
    x.setOnClickListener(v -> run.run());
    box.addView(x);
  }
  @Override protected void onStop() { super.onStop(); finish(); }
}
