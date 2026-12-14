package cn.paperfly.workbench;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 工作台右侧中部与功耗块完全对称的半透明黑块，点击等同菜单里的「关闭当前窗口」。
 */
@SuppressLint("ViewConstructor")
final class StageCloseHandle extends LinearLayout {
    StageCloseHandle(Context context, Runnable onClose) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setFocusable(true);
        setClickable(true);
        int padH = WorkbenchUi.dp(context, 4);
        int padV = WorkbenchUi.dp(context, 6);
        setPadding(padH, padV, padH, padV);
        setBackground(PowerOverlayView.edgeBackground(context, false));

        TextView glyph = WorkbenchUi.text(context, "✕", 15, 0xf2f5f6f8);
        glyph.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        glyph.setGravity(Gravity.CENTER);
        glyph.setMaxLines(1);
        addView(glyph);

        TextView label = WorkbenchUi.text(context, "关闭", 10, 0xb3f2f5f6);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);
        LayoutParams labelLp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        labelLp.topMargin = WorkbenchUi.dp(context, 1);
        addView(label, labelLp);

        setContentDescription("关闭当前窗口");
        setTooltipText("关闭当前窗口");
        setOnClickListener(v -> {
            if (onClose != null) onClose.run();
        });
    }
}
