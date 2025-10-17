package com.example.quiz_online;

import android.graphics.ColorMatrixColorFilter;
import android.os.Bundle;
import android.widget.LinearLayout;
import com.example.quiz_online.ColorBlindHelper.ColorBlindMode;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class ColorBlindDemoActivity extends AppCompatActivity {

    private LinearLayout layoutNormal, layoutProtanopia, layoutProtanomalia,
            layoutDeuteranopia, layoutDeuteranomalia,
            layoutTritanopia, layoutTritanomalia,
            layoutAcromatopsia, layoutAcromatomia;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_color_blind_demo);

        layoutNormal = findViewById(R.id.layoutNormal);
        layoutProtanopia = findViewById(R.id.layoutProtanopia);
        layoutProtanomalia = findViewById(R.id.layoutProtanomalia);
        layoutDeuteranopia = findViewById(R.id.layoutDeuteranopia);
        layoutDeuteranomalia = findViewById(R.id.layoutDeuteranomalia);
        layoutTritanopia = findViewById(R.id.layoutTritanopia);
        layoutTritanomalia = findViewById(R.id.layoutTritanomalia);
        layoutAcromatopsia = findViewById(R.id.layoutAcromatopsia);
        layoutAcromatomia = findViewById(R.id.layoutAcromatomia);

        // Normal: limpa filtro
        ColorBlindHelper.clearColorFilterRecursively(layoutNormal);

        // Aplica os filtros nos layouts correspondentes
        applyFilterToLayout(layoutProtanopia, ColorBlindMode.PROTANOPIA);
        applyFilterToLayout(layoutProtanomalia, ColorBlindMode.PROTANOMALIA);
        applyFilterToLayout(layoutDeuteranopia, ColorBlindMode.DEUTERANOPIA);
        applyFilterToLayout(layoutDeuteranomalia, ColorBlindMode.DEUTERANOMALIA);
        applyFilterToLayout(layoutTritanopia, ColorBlindMode.TRITANOPIA);
        applyFilterToLayout(layoutTritanomalia, ColorBlindMode.TRITANOMALIA);
        applyFilterToLayout(layoutAcromatopsia, ColorBlindMode.ACROMATOPSIA);
        applyFilterToLayout(layoutAcromatomia, ColorBlindMode.ACROMATOMIA);
    }

    private void applyFilterToLayout(LinearLayout layout, ColorBlindMode mode) {
        ColorMatrixColorFilter filter = new ColorMatrixColorFilter(ColorBlindHelper.getColorMatrixForMode(mode));
        ColorBlindHelper.applyColorFilterRecursively(layout, filter);
    }
}
