package com.example.quiz_online;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewGroup;

public class ColorBlindHelper {

    private static final String PREF_NAME = "ColorBlindPrefs";
    private static final String KEY_MODE = "colorBlindMode";

    public enum ColorBlindMode {
        NORMAL,
        ACROMATOMIA,       // achromatomaly
        ACROMATOPSIA,      // achromatopsia
        DEUTERANOMALIA,
        DEUTERANOPIA,
        PROTANOMALIA,
        PROTANOPIA,
        TRITANOMALIA,
        TRITANOPIA
    }

    public static void saveMode(Context context, ColorBlindMode mode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_MODE, mode.name()).apply();
    }

    public static ColorBlindMode getMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String modeName = prefs.getString(KEY_MODE, ColorBlindMode.NORMAL.name());
        return ColorBlindMode.valueOf(modeName);
    }

    public static void applyGlobalColorScheme(Activity activity, Context context) {
        ColorBlindMode mode = getMode(context);
        View decorView = activity.getWindow().getDecorView();

        if (mode == ColorBlindMode.NORMAL) {
            clearColorFilterRecursively(decorView);
            return;
        }

        ColorMatrix matrix = getColorMatrixForMode(mode);
        ColorMatrixColorFilter filter = new ColorMatrixColorFilter(matrix);
        applyColorFilterRecursively(decorView, filter);
    }

    public static void applyColorFilterRecursively(View view, ColorMatrixColorFilter filter) {
        if (view == null) return;

        applyColorFilter(view, filter);

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyColorFilterRecursively(vg.getChildAt(i), filter);
            }
        }
    }

    private static void applyColorFilter(View view, ColorMatrixColorFilter filter) {
        Paint paint = new Paint();
        paint.setColorFilter(filter);
        view.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
    }

    public static void clearColorFilterRecursively(View view) {
        if (view == null) return;

        view.setLayerType(View.LAYER_TYPE_NONE, null);

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                clearColorFilterRecursively(vg.getChildAt(i));
            }
        }
    }

    static ColorMatrix getColorMatrixForMode(ColorBlindMode mode) {
        switch (mode) {
            case PROTANOPIA:
                return new ColorMatrix(new float[]{
                        0.567f, 0.433f, 0f,     0, 0,
                        0.558f, 0.442f, 0f,     0, 0,
                        0f,     0.242f, 0.758f, 0, 0,
                        0,      0,      0,      1, 0
                });
            case PROTANOMALIA:
                return new ColorMatrix(new float[]{
                        0.817f, 0.183f, 0f,     0, 0,
                        0.333f, 0.667f, 0f,     0, 0,
                        0f,     0.125f, 0.875f, 0, 0,
                        0,      0,      0,      1, 0
                });
            case DEUTERANOPIA:
                return new ColorMatrix(new float[]{
                        0.625f, 0.375f, 0f,   0, 0,
                        0.7f,   0.3f,   0f,   0, 0,
                        0f,     0.3f,   0.7f, 0, 0,
                        0,      0,      0,    1, 0
                });
            case DEUTERANOMALIA:
                return new ColorMatrix(new float[]{
                        0.8f,   0.2f,   0f,     0, 0,
                        0.258f, 0.742f, 0f,     0, 0,
                        0f,     0.142f, 0.858f, 0, 0,
                        0,      0,      0,      1, 0
                });
            case TRITANOPIA:
                return new ColorMatrix(new float[]{
                        0.95f, 0.05f,  0f,     0, 0,
                        0f,    0.433f, 0.567f, 0, 0,
                        0f,    0.475f, 0.525f, 0, 0,
                        0,     0,      0,      1, 0
                });
            case TRITANOMALIA:
                return new ColorMatrix(new float[]{
                        0.967f, 0.033f, 0f,     0, 0,
                        0f,     0.733f, 0.267f, 0, 0,
                        0f,     0.183f, 0.817f, 0, 0,
                        0,      0,      0,      1, 0
                });
            case ACROMATOPSIA:
                return new ColorMatrix(new float[]{
                        0.299f, 0.587f, 0.114f, 0, 0,
                        0.299f, 0.587f, 0.114f, 0, 0,
                        0.299f, 0.587f, 0.114f, 0, 0,
                        0,      0,      0,      1, 0
                });
            case ACROMATOMIA:
                return new ColorMatrix(new float[]{
                        0.618f, 0.320f, 0.062f, 0, 0,
                        0.163f, 0.775f, 0.062f, 0, 0,
                        0.163f, 0.320f, 0.516f, 0, 0,
                        0,      0,      0,      1, 0
                });
            default:
                return new ColorMatrix();
        }
    }
}
