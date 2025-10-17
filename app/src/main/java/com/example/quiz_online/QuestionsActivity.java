package com.example.quiz_online;

import android.animation.Animator;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.media.MediaPlayer;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.quiz_online.Models.QuestionsModel;
import com.example.quiz_online.databinding.ActivityQuestionsBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.quiz_online.ColorBlindHelper.ColorBlindMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class QuestionsActivity extends AppCompatActivity {

    ActivityQuestionsBinding binding;
    FirebaseDatabase database;
    ArrayList<QuestionsModel> list;
    private ArrayList<String> shuffledOptions;
    private int count = 0;
    private int position = 0;
    private int correctAnws = 0;
    private int wrongAnws = 0;
    private long questionTime = 10;
    private long timeLeft;
    private String catId, subCatId;
    CountDownTimer timer;
    private Dialog loadingDialog;

    private MediaPlayer correctPlayer, wrongPlayer;

    // Font size variables
    private float questionTextSize;
    private float optionTextSize;

    private float MAX_TEXT_SIZE;
    private float MIN_TEXT_SIZE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuestionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Aplica filtro global no decorView, garantindo que a view está carregada com post()
        binding.getRoot().post(() -> {
            ColorBlindHelper.applyGlobalColorScheme(this, this);
            applyFilterRecursivelyOnViews();
        });

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.grey));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        catId = getIntent().getStringExtra("catId");
        subCatId = getIntent().getStringExtra("subCatId");
        database = FirebaseDatabase.getInstance();
        list = new ArrayList<>();

        correctPlayer = MediaPlayer.create(this, R.raw.correct_sound);
        wrongPlayer = MediaPlayer.create(this, R.raw.wrong_sound);

        questionTextSize = binding.question.getTextSize();
        optionTextSize = ((Button) binding.optionContainer.getChildAt(0)).getTextSize();
        MAX_TEXT_SIZE = spToPx(32f);
        MIN_TEXT_SIZE = spToPx(14f);

        binding.btnIncreaseFont.setOnClickListener(v -> {
            if (questionTextSize < MAX_TEXT_SIZE) {
                questionTextSize += 2f;
                optionTextSize += 2f;
                applyFontSizes(questionTextSize, optionTextSize);
            }
        });

        binding.btnDecreaseFont.setOnClickListener(v -> {
            if (questionTextSize > MIN_TEXT_SIZE) {
                questionTextSize -= 2f;
                optionTextSize -= 2f;
                applyFontSizes(questionTextSize, optionTextSize);
            }
        });

        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.setCancelable(false);
        loadingDialog.show();

        database.getReference().child("categories").child(catId).child("subCategories").child(subCatId).child("questions")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        list.clear();

                        if (snapshot.exists()) {
                            for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                                QuestionsModel model = dataSnapshot.getValue(QuestionsModel.class);
                                model.setKey(dataSnapshot.getKey());
                                list.add(model);
                            }

                            Collections.shuffle(list);
                            loadingDialog.dismiss();

                            if (list.size() > 0) {
                                startTimer();

                                for (int i = 0; i < 4; i++) {
                                    binding.optionContainer.getChildAt(i).setOnClickListener(view -> checkAnswer((Button) view));
                                }

                                playAnimation(binding.question, 0, list.get(position).getQuestion());

                                binding.btnNext.setOnClickListener(view -> {
                                    enableOption(true);
                                    position++;

                                    if (position == list.size()) {
                                        timer.cancel();
                                        goToScoreScreen();
                                        return;
                                    }

                                    count = 0;
                                    playAnimation(binding.question, 0, list.get(position).getQuestion());
                                });

                                binding.btnSubmit.setOnClickListener(v -> {
                                    timer.cancel();
                                    goToScoreScreen();
                                });

                            } else {
                                Toast.makeText(QuestionsActivity.this, "Nenhuma pergunta encontrada", Toast.LENGTH_SHORT).show();
                            }

                        } else {
                            loadingDialog.dismiss();
                            Toast.makeText(QuestionsActivity.this, "Perguntas não existem", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        loadingDialog.dismiss();
                        Toast.makeText(QuestionsActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void goToScoreScreen() {
        long totalTime = questionTime * 60 * 1000;
        Intent intent = new Intent(QuestionsActivity.this, ScoreActivity.class);
        intent.putExtra("time_taken", totalTime - timeLeft);
        intent.putExtra("correct", correctAnws);
        intent.putExtra("wrong", wrongAnws);
        intent.putExtra("total_questions", list.size());
        intent.putExtra("catId", catId);
        intent.putExtra("subCatId", subCatId);
        startActivity(intent);
        finish();
    }

    private float spToPx(float sp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                sp,
                getResources().getDisplayMetrics()
        );
    }

    private void applyFontSizes(float questionSizePx, float optionSizePx) {
        binding.question.setTextSize(TypedValue.COMPLEX_UNIT_PX, questionSizePx);
        for (int i = 0; i < 4; i++) {
            Button btn = (Button) binding.optionContainer.getChildAt(i);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_PX, optionSizePx);
        }
    }

    private void startTimer() {
        long totalTime = questionTime * 60 * 1000;

        timer = new CountDownTimer(totalTime + 1000, 1000) {
            @Override
            public void onTick(long l) {
                timeLeft = l;
                String remainingTime = String.format("%02d:%02d min",
                        TimeUnit.MILLISECONDS.toMinutes(l),
                        TimeUnit.MILLISECONDS.toSeconds(l) % 60);
                binding.time.setText(remainingTime);
            }

            @Override
            public void onFinish() {
                goToScoreScreen();
            }
        };
        timer.start();
    }

    private void enableOption(boolean enable) {
        for (int i = 0; i < 4; i++) {
            binding.optionContainer.getChildAt(i).setEnabled(enable);
            if (enable) {
                binding.optionContainer.getChildAt(i).setBackgroundResource(R.drawable.btn_option_bg);
            }
        }
    }

    private void playAnimation(View view, int value, final String data) {
        view.animate().alpha(value).scaleX(value).scaleY(value).setDuration(500).setStartDelay(100)
                .setInterpolator(new DecelerateInterpolator())
                .setListener(new Animator.AnimatorListener() {
                    @Override public void onAnimationStart(@NonNull Animator animation) {
                        if (value == 0 && count == 0) {
                            shuffledOptions = new ArrayList<>();
                            shuffledOptions.add(list.get(position).getOptionA());
                            shuffledOptions.add(list.get(position).getOptionB());
                            shuffledOptions.add(list.get(position).getOptionC());
                            shuffledOptions.add(list.get(position).getOptionD());
                            Collections.shuffle(shuffledOptions);
                        }

                        if (value == 0 && count < 4) {
                            String option = shuffledOptions.get(count);
                            playAnimation(binding.optionContainer.getChildAt(count), 0, option);
                            count++;
                        }
                    }

                    @Override public void onAnimationEnd(@NonNull Animator animation) {
                        if (value == 0) {
                            try {
                                ((TextView) view).setText(data);
                                binding.questionCount.setText((position + 1) + "/" + list.size());
                            } catch (Exception e) {
                                ((Button) view).setText(data);
                            }
                            view.setTag(data);
                            playAnimation(view, 1, data);

                            // Aplique o filtro após atualizar o texto
                            applyFilterRecursivelyOnViews();
                        }
                    }

                    @Override public void onAnimationCancel(@NonNull Animator animation) {}
                    @Override public void onAnimationRepeat(@NonNull Animator animation) {}
                });
    }

    private void checkAnswer(Button selectedOption) {
        enableOption(false);
        String correctAnswer = list.get(position).getCorrectAnswer();

        if (selectedOption.getText().toString().equals(correctAnswer)) {
            correctAnws++;
            selectedOption.setBackgroundResource(R.drawable.correct_option_bg);
            if (correctPlayer != null) {
                correctPlayer.seekTo(0);
                correctPlayer.start();
            }
        } else {
            wrongAnws++;
            selectedOption.setBackgroundResource(R.drawable.wrong_option_bg);
            if (wrongPlayer != null) {
                wrongPlayer.seekTo(0);
                wrongPlayer.start();
            }
            for (int i = 0; i < 4; i++) {
                Button btn = (Button) binding.optionContainer.getChildAt(i);
                if (btn.getText().toString().equals(correctAnswer)) {
                    btn.setBackgroundResource(R.drawable.correct_option_bg);
                    break;
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (correctPlayer != null) {
            correctPlayer.release();
            correctPlayer = null;
        }
        if (wrongPlayer != null) {
            wrongPlayer.release();
            wrongPlayer = null;
        }
    }

    private void applyFilterRecursivelyOnViews() {
        ColorBlindMode mode = ColorBlindHelper.getMode(this);
        if (mode != ColorBlindMode.NORMAL) {
            ColorMatrix matrix = ColorBlindHelper.getColorMatrixForMode(mode);
            ColorMatrixColorFilter filter = new ColorMatrixColorFilter(matrix);
            // Aplica no TextView da pergunta
            ColorBlindHelper.applyColorFilterRecursively(binding.question, filter);
            // Aplica no container de opções (4 botões)
            ColorBlindHelper.applyColorFilterRecursively(binding.optionContainer, filter);
        } else {
            ColorBlindHelper.clearColorFilterRecursively(binding.question);
            ColorBlindHelper.clearColorFilterRecursively(binding.optionContainer);
        }
    }
}
