package com.example.quiz_online;

import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.example.quiz_online.ColorBlindHelper.ColorBlindMode;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.quiz_online.Adapters.UserScoreAdapter;
import com.example.quiz_online.Models.UserScoreModel;
import com.example.quiz_online.databinding.ActivityRankingBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class RankingActivity extends AppCompatActivity {

    ActivityRankingBinding binding;
    ArrayList<UserScoreModel> rankingList = new ArrayList<>();
    UserScoreAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRankingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Aplica filtro global no decorView, garantindo que a view está carregada com post()
        binding.getRoot().post(() -> {
            ColorBlindHelper.applyGlobalColorScheme(this, this);
            applyFilterRecursivelyOnRecyclerView();
        });

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.grey));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        adapter = new UserScoreAdapter(this, rankingList);
        binding.recyclerViewRanking.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewRanking.setAdapter(adapter);

        FirebaseDatabase.getInstance().getReference()
                .child("userScores")
                .orderByChild("score")
                .limitToLast(50)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        rankingList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            UserScoreModel model = data.getValue(UserScoreModel.class);
                            if (model != null && model.getUsername() != null) {
                                rankingList.add(model);
                            }
                        }

                        Collections.sort(rankingList, (a, b) -> {
                            if (b.getScore() != a.getScore()) {
                                return b.getScore() - a.getScore();
                            } else {
                                return Long.compare(a.getTimeTaken(), b.getTimeTaken());
                            }
                        });

                        updatePodium(rankingList);

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(RankingActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void applyFilterRecursivelyOnRecyclerView() {
        ColorBlindMode mode = ColorBlindHelper.getMode(this);
        if (mode != ColorBlindMode.NORMAL) {
            ColorMatrix matrix = ColorBlindHelper.getColorMatrixForMode(mode);
            ColorMatrixColorFilter filter = new ColorMatrixColorFilter(matrix);
            ColorBlindHelper.applyColorFilterRecursively(binding.recyclerViewRanking, filter);
        } else {
            ColorBlindHelper.clearColorFilterRecursively(binding.recyclerViewRanking);
        }
    }

    private void updatePodium(ArrayList<UserScoreModel> list) {
        if (list.size() > 0) {
            binding.tvFirstPlaceName.setText(list.get(0).getUsername());
        } else {
            binding.tvFirstPlaceName.setText("N/A");
        }

        if (list.size() > 1) {
            binding.tvSecondPlaceName.setText(list.get(1).getUsername());
        } else {
            binding.tvSecondPlaceName.setText("N/A");
        }

        if (list.size() > 2) {
            binding.tvThirdPlaceName.setText(list.get(2).getUsername());
        } else {
            binding.tvThirdPlaceName.setText("N/A");
        }
    }
}
