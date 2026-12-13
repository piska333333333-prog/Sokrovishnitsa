package com.example.sokrovishchnitsa;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREF = "treasury";
    private static final int GOLD = Color.rgb(207, 165, 95);
    private static final int BG = Color.rgb(16, 21, 27);
    private static final int PANEL = Color.rgb(29, 37, 46);
    private static final int MUTED = Color.rgb(165, 176, 187);
    private SharedPreferences prefs;
    private LinearLayout root, content;
    private int balance, todayCoins, todayMinutes;
    private String dayKey;
    private TextView balanceView, todayView, historyView;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREF, MODE_PRIVATE);
        refreshDay();
        balance = prefs.getInt("balance", 0);
        todayCoins = prefs.getInt("todayCoins", 0);
        todayMinutes = prefs.getInt("todayMinutes", 0);
        buildUi();
    }

    private void refreshDay() {
        String now = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String saved = prefs == null ? null : prefs.getString("day", "");
        if (saved == null || !saved.equals(now)) {
            if (prefs != null) prefs.edit().putString("day", now).putInt("todayCoins", 0).putInt("todayMinutes", 0).apply();
            todayCoins = 0; todayMinutes = 0;
        }
        dayKey = now;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(20), dp(26), dp(20), dp(28)); root.setBackgroundColor(BG);
        scroll.addView(root); setContentView(scroll);

        TextView title = text("СОКРОВИЩНИЦА", 13, GOLD, true); title.setLetterSpacing(.18f); root.addView(title);
        TextView subtitle = text("Твой прогресс по старым долгам", 14, MUTED, false); subtitle.setPadding(0, dp(5), 0, dp(20)); root.addView(subtitle);

        LinearLayout wallet = panel(); wallet.setPadding(dp(18), dp(18), dp(18), dp(18)); root.addView(wallet, params(-1, -2, 0, 0, 0, 16));
        wallet.addView(text("ТЕКУЩИЙ БАЛАНС", 11, MUTED, true));
        balanceView = text("", 38, Color.WHITE, true); balanceView.setPadding(0, dp(5), 0, dp(4)); wallet.addView(balanceView);
        todayView = text("", 13, MUTED, false); wallet.addView(todayView);

        section("Начислить монеты");
        TextView hint = text("30 минут работы над старыми долгами = 1 🪙. Максимум — 4 монеты в день. Учитывается фактическое время.", 13, MUTED, false);
        hint.setLineSpacing(dp(3), 1f); root.addView(hint, params(-1, -2, 0, 0, 0, 12));
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); root.addView(row, params(-1, -2, 0, 0, 0, 8));
        addAction(row, "+30 мин", 30); addAction(row, "+60 мин", 60); addAction(row, "+120 мин", 120);
        Button custom = button("Другая длительность"); root.addView(custom, params(-1, dp(48), 0, 0, 0, 18));
        custom.setOnClickListener(v -> customMinutes());

        section("Сегодня");
        LinearLayout stats = panel(); stats.setPadding(dp(16), dp(15), dp(16), dp(15)); root.addView(stats, params(-1, -2, 0, 0, 0, 18));
        TextView statsText = text("", 14, Color.WHITE, false); statsText.setTag("stats"); stats.addView(statsText);

        section("Достижения");
        historyView = text("", 14, Color.WHITE, false); historyView.setLineSpacing(dp(7), 1f); root.addView(historyView, params(-1, -2, 0, 0, 0, 18));

        section("Правила");
        TextView rules = text("• Основные 4 часа учёбы не покупаются и не зависят от монет.\n• Свободное время после основного плана остаётся свободным.\n• За пропуски монеты не отнимаются.\n• Баланс хранится на этом телефоне.", 13, MUTED, false);
        rules.setLineSpacing(dp(5), 1f); root.addView(rules);
        refreshViews();
    }

    private void addAction(LinearLayout row, String label, int mins) {
        Button b = button(label); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1); lp.setMargins(0, 0, dp(7), 0); row.addView(b, lp);
        b.setOnClickListener(v -> addMinutes(mins));
    }
    private void customMinutes() {
        EditText input = new EditText(this); input.setSingleLine(true); input.setInputType(2); input.setHint("Например, 45"); input.setTextColor(Color.WHITE); input.setHintTextColor(MUTED);
        LinearLayout box = new LinearLayout(this); box.setPadding(dp(20), dp(5), dp(20), 0); box.addView(input);
        new AlertDialog.Builder(this).setTitle("Сколько минут работал?").setView(box)
            .setNegativeButton("Отмена", null).setPositiveButton("Начислить", (d,w) -> {
                try { int m = Integer.parseInt(input.getText().toString().trim()); if (m > 0 && m <= 1440) addMinutes(m); else message("Введи число от 1 до 1440."); }
                catch (Exception e) { message("Введи длительность в минутах."); }
            }).show();
    }
    private void addMinutes(int mins) {
        refreshDay();
        int before = todayCoins;
        todayMinutes += mins;
        int earned = Math.min(4, todayMinutes / 30);
        int delta = Math.max(0, earned - before);
        todayCoins = earned; balance += delta;
        int allMinutes = prefs.getInt("allMinutes", 0) + mins;
        prefs.edit().putInt("balance", balance).putInt("todayCoins", todayCoins).putInt("todayMinutes", todayMinutes).putInt("allMinutes", allMinutes).putString("day", dayKey).apply();
        refreshViews();
        message(delta > 0 ? "Начислено " + delta + " 🪙" : "Время записано. Дневной лимит уже достигнут или до следующей монеты ещё не хватает времени.");
    }
    private void refreshViews() {
        if (balanceView == null) return;
        balanceView.setText(balance + " 🪙");
        todayView.setText("Сегодня: " + todayCoins + "/4 монет · " + todayMinutes + " минут записано");
        TextView stats = (TextView) root.findViewWithTag("stats");
        if (stats != null) stats.setText("Работа над долгами: " + todayMinutes + " мин\nМонеты сегодня: " + todayCoins + " из 4\nДо следующей монеты: " + (todayCoins >= 4 ? "дневной лимит достигнут" : (30 - (todayMinutes % 30)) + " мин"));
        int h = prefs.getInt("allMinutes", 0);
        int[] milestones = {300, 900, 1800, 3000};
        String[] names = {"Первый шаг", "Разбор завалов", "Хозяин положения", "Новая глава"};
        StringBuilder sb = new StringBuilder("Накопленные достижения считаются по общему времени.\n\n");
        for (int i=0;i<milestones.length;i++) sb.append(h >= milestones[i] ? "✓ " : "○ ").append(names[i]).append(" — ").append(milestones[i]/60).append(" ч\n");
        historyView.setText(sb.toString());
    }
    private void message(String s) { new AlertDialog.Builder(this).setMessage(s).setPositiveButton("ОК", null).show(); }
    private void section(String s) { TextView t = text(s, 18, Color.WHITE, true); t.setPadding(0, dp(3), 0, dp(9)); root.addView(t); }
    private LinearLayout panel() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setBackground(round(PANEL, 18)); return l; }
    private TextView text(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t; }
    private Button button(String s) { Button b = new Button(this); b.setText(s); b.setTextSize(12); b.setAllCaps(false); b.setTextColor(Color.rgb(20,24,29)); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setBackground(round(GOLD, 13)); return b; }
    private GradientDrawable round(int color, int radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private LinearLayout.LayoutParams params(int w, int h, int l, int t, int r, int b) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h); p.setMargins(l, t, r, b); return p; }
    private int dp(int x) { return (int)(x * getResources().getDisplayMetrics().density + .5f); }
}
