package com.habittracker.app.utilities;

import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public final class EdgeToEdgeHelper {
    private EdgeToEdgeHelper() {
    }

    public static void apply(AppCompatActivity activity, View topInsetMarginTarget, View bottomInsetPaddingTarget) {
        apply(activity, topInsetMarginTarget, bottomInsetPaddingTarget, null, false);
    }

    public static void applyWithBottomMargin(AppCompatActivity activity, View topInsetMarginTarget, View bottomInsetMarginTarget) {
        apply(activity, topInsetMarginTarget, null, bottomInsetMarginTarget, false);
    }

    public static void applyScrollable(AppCompatActivity activity, View scrollContainer) {
        apply(activity, null, scrollContainer, null, true);
    }

    private static void apply(
            AppCompatActivity activity,
            View topInsetMarginTarget,
            View bottomInsetPaddingTarget,
            View bottomInsetMarginTarget,
            boolean applyTopPaddingToBottomTarget
    ) {
        Window window = activity.getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }

        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }

        final View root = activity.findViewById(android.R.id.content);
        if (root == null) return;

        final int baseTopMargin = topInsetMarginTarget != null
                && topInsetMarginTarget.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) topInsetMarginTarget.getLayoutParams()).topMargin
                : 0;

        final int baseBottomMargin = bottomInsetMarginTarget != null
                && bottomInsetMarginTarget.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) bottomInsetMarginTarget.getLayoutParams()).bottomMargin
                : 0;

        final int baseTopPad = bottomInsetPaddingTarget != null ? bottomInsetPaddingTarget.getPaddingTop() : 0;
        final int baseBottomPad = bottomInsetPaddingTarget != null ? bottomInsetPaddingTarget.getPaddingBottom() : 0;

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            if (topInsetMarginTarget != null
                    && topInsetMarginTarget.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) topInsetMarginTarget.getLayoutParams();
                mlp.topMargin = baseTopMargin + bars.top;
                topInsetMarginTarget.setLayoutParams(mlp);
            }

            if (bottomInsetMarginTarget != null
                    && bottomInsetMarginTarget.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) bottomInsetMarginTarget.getLayoutParams();
                mlp.bottomMargin = baseBottomMargin + bars.bottom;
                bottomInsetMarginTarget.setLayoutParams(mlp);
            }

            if (bottomInsetPaddingTarget != null) {
                bottomInsetPaddingTarget.setPadding(
                        bottomInsetPaddingTarget.getPaddingLeft(),
                        applyTopPaddingToBottomTarget ? baseTopPad + bars.top : baseTopPad,
                        bottomInsetPaddingTarget.getPaddingRight(),
                        baseBottomPad + bars.bottom
                );
            }

            return windowInsets;
        });

        ViewCompat.requestApplyInsets(root);
    }
}
