package cn.paperfly.workbench;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 固定在工作台左侧中部的功耗/温度块：两行、半透明黑底、无边框，点击打开内存与功耗详情。
 * 位置由 {@link StageActivity} 的布局参数固定为垂直居中贴左，不再支持拖动。
 */
@SuppressLint("ViewConstructor")
final class PowerOverlayView extends LinearLayout {
    static final int COLOR_CHARGING = 0xff7ab8ff;
    static final int COLOR_WARM = 0xffffca64;
    static final int COLOR_HOT = WorkbenchUi.DANGER;

    /** 左右两块共用，保证两侧完全对称。 */
    static final int EDGE_WIDTH_DP = 58;
    static final int EDGE_HEIGHT_DP = 56;
    static final int EDGE_BG_COLOR = 0xb3000000;
    static final int EDGE_RADIUS_DP = 12;

    private final TextView powerLine;
    private final TextView tempLine;
    private final Runnable onTap;
    private String lastPower = "";
    private String lastTemp = "";
    private int lastTextColor;

    static GradientDrawable edgeBackground(Context context) {
        // 只有底色，不描边
        return WorkbenchUi.shape(context, EDGE_BG_COLOR, EDGE_RADIUS_DP);
    }

    PowerOverlayView(Context context, Runnable onTap) {
        super(context);
        this.onTap = onTap;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setFocusable(true);
        setClickable(true);
        int padH = WorkbenchUi.dp(context, 4);
        int padV = WorkbenchUi.dp(context, 8);
        setPadding(padH, padV, padH, padV);
        setBackground(edgeBackground(context));

        powerLine = WorkbenchUi.text(context, "采样中", 12, 0xf2f5f6f8);
        powerLine.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        powerLine.setFontFeatureSettings("tnum");
        powerLine.setMaxLines(1);
        powerLine.setGravity(Gravity.CENTER);
        addView(powerLine);

        tempLine = WorkbenchUi.text(context, "—", 11, 0xccf2f5f6);
        tempLine.setFontFeatureSettings("tnum");
        tempLine.setMaxLines(1);
        tempLine.setGravity(Gravity.CENTER);
        LayoutParams tempLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        tempLp.topMargin = WorkbenchUi.dp(context, 2);
        addView(tempLine, tempLp);

        lastPower = "采样中";
        lastTemp = "—";
        lastTextColor = 0xf2f5f6f8;
        setContentDescription("实时功耗与温度，点击查看详情");
        setTooltipText("查看内存与功耗详情");
        setOnClickListener(v -> {
            if (this.onTap != null) this.onTap.run();
        });
    }

    static int dotColorFor(PowerMonitorPolicy.Snapshot snapshot) {
        if (snapshot == null || !snapshot.hasAnyMetric()) return WorkbenchUi.MUTED;
        if (snapshot.thermalLevel == PowerMonitorPolicy.ThermalLevel.HOT) return COLOR_HOT;
        if (snapshot.thermalLevel == PowerMonitorPolicy.ThermalLevel.WARM) return COLOR_WARM;
        if (snapshot.powerState == PowerMonitorPolicy.PowerState.CHARGING) return COLOR_CHARGING;
        return WorkbenchUi.SUCCESS;
    }

    static int textColorFor(PowerMonitorPolicy.Snapshot snapshot) {
        if (snapshot == null || !snapshot.hasAnyMetric()) return 0xe6eef2f7;
        if (snapshot.thermalLevel == PowerMonitorPolicy.ThermalLevel.HOT) return COLOR_HOT;
        if (snapshot.thermalLevel == PowerMonitorPolicy.ThermalLevel.WARM) return COLOR_WARM;
        return 0xf2f5f6f8;
    }

    void render(PowerMonitorPolicy.Snapshot snapshot) {
        String power = PowerMonitorPolicy.formatWattsCompact(snapshot);
        String temp = PowerMonitorPolicy.formatTempCompact(snapshot);
        String powerText = power != null ? power : (snapshot != null && snapshot.hasAnyMetric() ? "—" : "采样中");
        String tempText = temp != null ? temp : "—";
        int textColor = textColorFor(snapshot);
        boolean changed = false;
        if (!powerText.equals(lastPower)) {
            lastPower = powerText;
            powerLine.setText(powerText);
            changed = true;
        }
        if (!tempText.equals(lastTemp)) {
            lastTemp = tempText;
            tempLine.setText(tempText);
            changed = true;
        }
        if (textColor != lastTextColor) {
            lastTextColor = textColor;
            powerLine.setTextColor(textColor);
            tempLine.setTextColor((textColor & 0x00ffffff) | 0xcc000000);
            changed = true;
        }
        if (changed) {
            setContentDescription("实时功耗与温度，" + powerText + "，" + tempText + "，点击查看详情");
        }
    }
}
