// 简化版无障碍服务 - 核心操作引擎
// 通过 dispatchGesture 模拟点击/滑动操作王者荣耀

package com.honorai.bot;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

public class BotService extends AccessibilityService {

    private static final String TAG = "HonorBot";
    private static final String GAME_PKG = "com.tencent.tmgp.sgame";

    // 屏幕坐标 (基准 1080x2400, 实际运行时自动适配)
    private static final float BTN_ATK_X = 970, BTN_ATK_Y = 1900;
    private static final float BTN_S1_X = 730, BTN_S1_Y = 2000;
    private static final float BTN_S2_X = 850, BTN_S2_Y = 1800;
    private static final float BTN_S3_X = 970, BTN_S3_Y = 1600;
    private static final float BTN_RECALL_X = 540, BTN_RECALL_Y = 1550;
    private static final float JOY_CX = 300, JOY_CY = 1900;
    private static final float JOY_R = 120;

    private Handler mainHandler;
    private Runnable decisionTask;
    private volatile boolean running = false;
    private int heroType = 0; // 0=狂铁 1=曹操 2=哪吒
    private float scaleX = 1f, scaleY = 1f;

    @Override
    public void onCreate() {
        super.onCreate();
        mainHandler = new Handler(Looper.getMainLooper());

        // 读取英雄选择
        heroType = getSharedPreferences("config", MODE_PRIVATE).getInt("hero", 0);

        // 计算屏幕缩放
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        scaleX = dm.widthPixels / 1080f;
        scaleY = dm.heightPixels / 2400f;

        Log.i(TAG, "BotService created, hero=" + heroType + " scale=" + scaleX + "x" + scaleY);
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.i(TAG, "Service connected - ready to operate");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        String pkg = event.getPackageName() != null ? event.getPackageName().toString() : "";
        if (!GAME_PKG.equals(pkg)) return;

        // 检测到进入游戏，启动决策循环
        if (!running) {
            startDecisionLoop();
        }
    }

    @Override
    public void onInterrupt() {
        stopDecisionLoop();
    }

    @Override
    public void onDestroy() {
        stopDecisionLoop();
        super.onDestroy();
    }

    // ========== 决策循环 ==========

    private void startDecisionLoop() {
        running = true;
        Log.i(TAG, "Decision loop STARTED");

        decisionTask = new Runnable() {
            int tick = 0;
            @Override
            public void run() {
                if (!running) return;

                tick++;
                // 根据英雄执行不同策略
                switch (heroType) {
                    case 0: doKuangtieAction(tick); break;
                    case 1: doCaocaoAction(tick); break;
                    case 2: doNezhaAction(tick); break;
                }

                // 200ms 循环
                mainHandler.postDelayed(this, 200);
            }
        };
        mainHandler.post(decisionTask);
    }

    private void stopDecisionLoop() {
        running = false;
        if (decisionTask != null) {
            mainHandler.removeCallbacks(decisionTask);
        }
        Log.i(TAG, "Decision loop STOPPED");
    }

    // ========== 英雄策略 ==========

    /**
     * 狂铁策略:
     * - 奇数tick: 普攻
     * - 偶数tick: 1技能(充能后强化爆发)
     * - 每10tick: 2技能冲锋
     * - 每20tick: 大招护盾
     * - 模拟低血量撤退(随机)
     */
    private void doKuangtieAction(int tick) {
        int action = tick % 8;
        switch (action) {
            case 0: case 2: case 4:
                tap(BTN_ATK_X, BTN_ATK_Y, 50); // 普攻
                break;
            case 1: case 5:
                tap(BTN_S1_X, BTN_S1_Y, 80); // 1技能
                break;
            case 3:
                tap(BTN_S2_X, BTN_S2_Y, 100); // 2技能冲锋
                // 冲锋后方向微调
                moveJoystick(0.3f, 0.0f, 300);
                break;
            case 6:
                tap(BTN_S3_X, BTN_S3_Y, 100); // 大招护盾
                break;
            case 7:
                // 走位调整
                moveJoystick(0.5f, 0.2f, 200);
                break;
        }
    }

    /**
     * 曹操策略:
     * - 技能穿插普攻(卡被动)
     * - 1技能突进+击飞
     * - 大招反杀
     */
    private void doCaocaoAction(int tick) {
        int action = tick % 6;
        switch (action) {
            case 0:
                tap(BTN_S1_X, BTN_S1_Y, 80); // 1技能突进
                break;
            case 1: case 3:
                tap(BTN_ATK_X, BTN_ATK_Y, 50); // 普攻(强化剑气)
                break;
            case 2:
                tap(BTN_S1_X, BTN_S1_Y, 80); // 1技能二段
                break;
            case 4:
                tap(BTN_S2_X, BTN_S2_Y, 80); // 2技能减速
                break;
            case 5:
                // 走位绕后
                moveJoystick(0.4f, 0.3f, 250);
                break;
        }
        // 每15tick开大招
        if (tick % 15 == 0) {
            tap(BTN_S3_X, BTN_S3_Y, 100);
        }
    }

    /**
     * 哪吒策略:
     * - 大招全图支援(开局即用)
     * - 1技能贴脸灼烧
     * - 2技能翻滚追击
     */
    private void doNezhaAction(int tick) {
        int action = tick % 6;
        switch (action) {
            case 0:
                tap(BTN_S3_X, BTN_S3_Y, 150); // 大招! 飞!
                break;
            case 1: case 4:
                tap(BTN_S1_X, BTN_S1_Y, 80); // 1技能旋转
                break;
            case 2:
                tap(BTN_S2_X, BTN_S2_Y, 100); // 2技能翻滚
                break;
            case 3: case 5:
                tap(BTN_ATK_X, BTN_ATK_Y, 50); // 普攻叠盾
                break;
        }
        // 走位贴脸
        if (tick % 4 == 0) {
            moveJoystick(0.6f, 0.1f, 200);
        }
    }

    // ========== 手势操作 ==========

    private void tap(float x, float y, long duration) {
        float px = x * scaleX;
        float py = y * scaleY;
        Path path = new Path();
        path.moveTo(px, py);
        path.lineTo(px, py);
        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, duration))
            .build();
        dispatchGesture(gesture, null, null);
    }

    private void moveJoystick(float dx, float dy, long duration) {
        float sx = JOY_CX * scaleX;
        float sy = JOY_CY * scaleY;
        float ex = sx + dx * JOY_R * scaleX;
        float ey = sy + dy * JOY_R * scaleY;
        Path path = new Path();
        path.moveTo(sx, sy);
        path.lineTo(ex, ey);
        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, duration))
            .build();
        dispatchGesture(gesture, null, null);
    }
}