package com.example.quiz_online;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.view.View;

public class StudyTipsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_tips);

        // Aplica filtro global
        ColorBlindHelper.applyGlobalColorScheme(this, this);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.grey));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        findViewById(R.id.accessButton1).setOnClickListener(v -> openUrl("https://www.freecodecamp.org/"));
        findViewById(R.id.accessButton2).setOnClickListener(v -> openUrl("https://www.youtube.com/user/cursosemvideo"));
        findViewById(R.id.accessButton3).setOnClickListener(v -> openUrl("https://pll.harvard.edu/catalog/free"));
        findViewById(R.id.accessButton4).setOnClickListener(v -> openUrl("https://pt.khanacademy.org"));
        findViewById(R.id.accessButton5).setOnClickListener(v -> openUrl("https://www.escolavirtual.gov.br/catalogo"));
        findViewById(R.id.accessButton6).setOnClickListener(v -> openUrl("https://sebrae.com.br/sites/PortalSebrae/cursosonline"));
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }
}
