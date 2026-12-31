package com.maar.calculator;
import android.app.*;
import android.content.*;
import android.text.InputType;
import android.widget.*;
import java.security.MessageDigest;
import java.util.*;

class Store {
  static SharedPreferences p(Context c) { return c.getSharedPreferences("p", 0); }
  static String hash(String s) {
    try { return Arrays.toString(MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"))); }
    catch (Exception e) { throw new RuntimeException(e); }
  }
  static EditText field(Context c, String hint) {
    EditText e = new EditText(c);
    e.setHint(hint);
    e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    return e;
  }
  static void askCode(Activity a) {
    LinearLayout box = new LinearLayout(a);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setPadding(48, 16, 48, 0);
    EditText one = field(a, "11 digits"), two = field(a, "Repeat");
    box.addView(one); box.addView(two);
    new AlertDialog.Builder(a).setTitle("Set passcode").setView(box).setNegativeButton("Cancel", null)
      .setPositiveButton("Save", (d, w) -> {
        String s = one.getText().toString();
        boolean ok = s.matches("\\d{11}") && s.equals(two.getText().toString());
        if (ok) p(a).edit().putString("code", hash(s)).apply();
        Toast.makeText(a, ok ? "Saved. Type it, then =" : "Not saved: enter the same 11 digits twice", Toast.LENGTH_LONG).show();
      }).show();
  }
}
