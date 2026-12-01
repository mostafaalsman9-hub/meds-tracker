package com.mano.meds;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#160808"), CARD = Color.parseColor("#2B1414"), ACC = Color.parseColor("#F87171"),
            TXT = Color.parseColor("#FFF1F1"), SUB = Color.parseColor("#BF9A9A"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), DEEP = Color.parseColor("#4A1414");
    SharedPreferences sp; JSONArray ms; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String day(int back) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -back); return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime()); }
    void save() { sp.edit().putString("m", ms.toString()).apply(); render(); }
    boolean taken(JSONObject o, String d) { JSONArray a = o.optJSONArray("log"); if (a == null) return false; for (int i = 0; i < a.length(); i++) if (d.equals(a.optString(i))) return true; return false; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { ms = new JSONArray(sp.getString("m", "[]")); } catch (Exception e) { ms = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("💊 دوائي", 30, ACC, true));
        c.addView(tv("علّم الدوا اللي أخدته النهارده وتابع التزامك", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    @Override protected void onResume() { super.onResume(); if (body != null) render(); }

    void render() {
        body.removeAllViews(); String today = day(0); int n = ms.length(), done = 0;
        for (int i = 0; i < n; i++) if (taken(ms.optJSONObject(i), today)) done++;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv(n == 0 ? "أضف أول دوا" : done + " من " + n + " النهارده", 22, TXT, true));
        if (n > 0) { ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(n); pb.setProgress(done); s.addView(pb, lp(6)); s.addView(tv(done == n ? "✅ خلصت دواك النهارده" : "باقي " + (n - done), 14, done == n ? GRN : AMB, true), lp(4)); }
        body.addView(s);
        TextView add = tv("＋ دوا جديد", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> addMed()); body.addView(add, lp(12));
        for (int i = 0; i < n; i++) { final int k = i; final JSONObject o = ms.optJSONObject(i); boolean t = taken(o, today);
            int streak = 0; for (int d = t ? 0 : 1; d < 365 && taken(o, day(d)); d++) streak++;
            LinearLayout c = new LinearLayout(this); c.setGravity(Gravity.CENTER_VERTICAL); c.setPadding(dp(14), dp(13), dp(14), dp(13)); c.setBackground(bg(t ? Color.parseColor("#143A22") : CARD, 14));
            LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            l.addView(tv("💊 " + o.optString("n"), 16, TXT, true)); String info = o.optString("t"); l.addView(tv((info.isEmpty() ? "" : "⏰ " + info + "   •   ") + "🔥 " + streak + " يوم متتالي", 12, SUB, false), lp(2));
            c.addView(l); TextView b = tv(t ? "✔ أخدته" : "أخدته", 14, t ? GRN : Color.BLACK, true); b.setPadding(dp(14), dp(9), dp(14), dp(9)); b.setBackground(bg(t ? Color.parseColor("#0F2A18") : ACC, 12)); c.addView(b);
            b.setOnClickListener(v -> { try { JSONArray a = o.optJSONArray("log"); if (a == null) { a = new JSONArray(); o.put("log", a); } if (taken(o, today)) { JSONArray nw = new JSONArray(); for (int j = 0; j < a.length(); j++) if (!today.equals(a.optString(j))) nw.put(a.optString(j)); o.put("log", nw); } else a.put(today); } catch (Exception e) {} save(); });
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف الدوا وسجله؟").setPositiveButton("حذف", (y, w) -> { ms.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            body.addView(c, lp(8)); }
        body.addView(tv("التطبيق مش بيصدر تنبيهات ولا بيحل محل نصيحة الدكتور: الجرعات والمواعيد اللي تكتبها هي من عندك. دوس على الزر مرة تانية لإلغاء العلامة. ضغطة طويلة تحذف.", 12, SUB, false), lp(14));
    }

    void addMed() {
        final EditText n = new EditText(this); n.setHint("اسم الدوا (مثال: ميتفورمين)"); n.setSingleLine(true);
        final EditText t = new EditText(this); t.setHint("الجرعة والمواعيد (مثال: ٥٠٠ مجم بعد الفطار)"); t.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); f.addView(n); f.addView(t);
        new AlertDialog.Builder(this).setTitle("دوا جديد").setView(f).setPositiveButton("حفظ", (x, w) -> { String s = n.getText().toString().trim(); if (s.isEmpty()) { Toast.makeText(this, "اكتب اسم الدوا", Toast.LENGTH_SHORT).show(); return; } try { JSONObject o = new JSONObject(); o.put("n", s); o.put("t", t.getText().toString().trim()); o.put("log", new JSONArray()); ms.put(o); save(); } catch (Exception e) {} }).setNegativeButton("إلغاء", null).show();
    }
}
