// 简化版主Activity - 用于AI代码生成工具快速出包
// 这个版本只保留核心功能：无障碍服务控制 + 英雄选择 + 启停

package com.honorai.bot;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String GAME_PKG = "com.tencent.tmgp.sgame";

    private TextView tvStatus;
    private Button btnStart;
    private Button btnStop;
    private Button btnHeroSelect;
    private Button btnSettings;
    private Button btnOpenGame;

    private int selectedHero = 0; // 0=狂铁 1=曹操 2=哪吒
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupListeners();
        checkAccessibility();
    }

    private void initViews() {
        tvStatus = findViewById(R.id.tv_status);
        btnStart = findViewById(R.id.btn_start);
        btnStop = findViewById(R.id.btn_stop);
        btnHeroSelect = findViewById(R.id.btn_select_hero);
        btnSettings = findViewById(R.id.btn_settings);
        btnOpenGame = findViewById(R.id.btn_open_game);
        updateUI();
    }

    private void setupListeners() {
        btnStart.setOnClickListener(v -> {
            if (!isAccessibilityEnabled()) {
                Toast.makeText(this, "请先开启无障碍服务", Toast.LENGTH_LONG).show();
                openAccessibilitySettings();
                return;
            }
            isRunning = true;
            updateUI();
            Toast.makeText(this, "AI已启动 - " + getHeroName(), Toast.LENGTH_SHORT).show();
            // 启动前台服务
            startService(new Intent(this, BotService.class));
        });

        btnStop.setOnClickListener(v -> {
            isRunning = false;
            updateUI();
            Toast.makeText(this, "AI已停止", Toast.LENGTH_SHORT).show();
            stopService(new Intent(this, BotService.class));
        });

        btnHeroSelect.setOnClickListener(v -> {
            String[] heroes = {"⚡ 狂铁", "🗡️ 曹操", "🔥 哪吒"};
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("选择英雄")
                .setSingleChoiceItems(heroes, selectedHero, (dialog, which) -> {
                    selectedHero = which;
                    getSharedPreferences("config", MODE_PRIVATE)
                        .edit().putInt("hero", which).apply();
                    Toast.makeText(this, "已选择: " + getHeroName(), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .show();
        });

        btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });

        btnOpenGame.setOnClickListener(v -> {
            Intent launchIntent = getPackageManager().getLaunchIntentForPackage(GAME_PKG);
            if (launchIntent != null) {
                startActivity(launchIntent);
            } else {
                Toast.makeText(this, "未检测到王者荣耀,请先安装", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        if (isRunning) {
            tvStatus.setText("● 运行中 - " + getHeroName());
            tvStatus.setTextColor(0xFF4CAF50);
            btnStart.setEnabled(false);
            btnStop.setEnabled(true);
        } else {
            tvStatus.setText("○ 待机 - " + getHeroName());
            tvStatus.setTextColor(0xFF888888);
            btnStart.setEnabled(true);
            btnStop.setEnabled(false);
        }
    }

    private String getHeroName() {
        switch (selectedHero) {
            case 0: return "狂铁";
            case 1: return "曹操";
            case 2: return "哪吒";
            default: return "未知";
        }
    }

    private void checkAccessibility() {
        if (!isAccessibilityEnabled()) {
            Toast.makeText(this, "请开启无障碍服务以使用AI功能", Toast.LENGTH_LONG).show();
        }
    }

    private boolean isAccessibilityEnabled() {
        AccessibilityManager am = (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        if (am == null) return false;
        List<AccessibilityServiceInfo> services = am.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
        for (AccessibilityServiceInfo info : services) {
            if (info.getId() != null && info.getId().contains("com.honorai.bot")) {
                return true;
            }
        }
        // 也检查系统设置
        String enabled = Settings.Secure.getString(getContentResolver(),
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return enabled != null && enabled.contains("com.honorai.bot");
    }

    private void openAccessibilitySettings() {
        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 从配置读取英雄选择
        selectedHero = getSharedPreferences("config", MODE_PRIVATE)
            .getInt("hero", 0);
        updateUI();
    }
}