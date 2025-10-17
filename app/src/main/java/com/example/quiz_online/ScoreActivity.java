package com.example.quiz_online;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.quiz_online.databinding.ActivityScoreBinding;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

public class ScoreActivity extends AppCompatActivity {

    ActivityScoreBinding binding;
    private long timeTaken;
    private int totalQuestion, correctAnsw, wrongAnsw, skipQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScoreBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.grey));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        // Aplica o tema daltonismo no root
        ColorBlindHelper.applyGlobalColorScheme(this, this);



        totalQuestion = getIntent().getIntExtra("total_questions", 0);
        correctAnsw = getIntent().getIntExtra("correct", 0);
        wrongAnsw = getIntent().getIntExtra("wrong", 0);
        timeTaken = getIntent().getLongExtra("time_taken", 0);

        String remainingTime = String.format("%02d:%02d min",
                TimeUnit.MILLISECONDS.toMinutes(timeTaken),
                TimeUnit.MILLISECONDS.toSeconds(timeTaken) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeTaken))
        );

        binding.timeTaken.setText(remainingTime);

        int sk = correctAnsw + wrongAnsw;
        skipQuestion = totalQuestion - sk;

        binding.question.setText(String.valueOf(totalQuestion));
        binding.txtCorrect.setText(String.valueOf(correctAnsw));
        binding.textWrong.setText(String.valueOf(wrongAnsw));
        binding.textSkip.setText(String.valueOf(skipQuestion));
        binding.score.setText(String.valueOf(correctAnsw));

        // SALVAR NO FIREBASE
        saveScoreToFirebase();

        binding.btnReAttempt.setOnClickListener(v -> {
            Intent intent = new Intent(ScoreActivity.this, QuestionsActivity.class);
            intent.putExtra("catId", getIntent().getStringExtra("catId"));
            intent.putExtra("subCatId", getIntent().getStringExtra("subCatId"));
            startActivity(intent);
            finish();
        });

        binding.btnExit.setOnClickListener(v -> {
            Intent intent = new Intent(ScoreActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }

    private void saveScoreToFirebase() {
        String username = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getString("username", "Desconhecido");

        HashMap<String, Object> scoreData = new HashMap<>();
        scoreData.put("username", username);
        scoreData.put("score", correctAnsw);
        scoreData.put("totalQuestions", totalQuestion);
        scoreData.put("timeTaken", timeTaken);
        scoreData.put("timestamp", System.currentTimeMillis());

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference()
                .child("userScores")
                .child(username); // Caminho fixo, sobrescreve mesmo usuário

        userRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                Integer oldScoreObj = snapshot.child("score").getValue(Integer.class);
                Long oldTimeObj = snapshot.child("timeTaken").getValue(Long.class);

                int oldScore = (oldScoreObj != null) ? oldScoreObj : 0;
                long oldTime = (oldTimeObj != null) ? oldTimeObj : Long.MAX_VALUE;

                if (correctAnsw > oldScore || (correctAnsw == oldScore && timeTaken < oldTime)) {
                    userRef.setValue(scoreData)
                            .addOnSuccessListener(unused -> Toast.makeText(this, "Pontuação atualizada!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Erro ao atualizar pontuação: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                } else {
                    Toast.makeText(this, "Pontuação anterior é melhor. Nada foi salvo.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Primeiro resultado do usuário
                userRef.setValue(scoreData)
                        .addOnSuccessListener(unused -> Toast.makeText(this, "Pontuação salva com sucesso!", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Erro ao salvar pontuação: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Erro ao acessar o Firebase: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}