package com.example.quiz_online;

import android.app.Dialog;
import android.graphics.ColorMatrixColorFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.example.quiz_online.ColorBlindHelper.ColorBlindMode;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.quiz_online.Adapters.SubCategoryAdapter;
import com.example.quiz_online.Models.SubCategoryModel;
import com.example.quiz_online.databinding.ActivitySubCategoryBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;

import java.util.ArrayList;

public class SubCategoryActivity extends AppCompatActivity {

    ActivitySubCategoryBinding binding;
    FirebaseDatabase database;
    FirebaseStorage storage;
    SubCategoryAdapter adapter;
    ArrayList<SubCategoryModel> list;
    Dialog loadingDialog;
    private String categoryId, categoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Aplica filtro global no decorView
        ColorBlindHelper.applyGlobalColorScheme(this, this);

        // Após a view estar pronta, aplica filtro recursivo no RecyclerView
        binding.getRoot().post(() -> {
            applyFilterRecursivelyOnRecyclerView();
        });

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.grey));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        database = FirebaseDatabase.getInstance();
        categoryId = getIntent().getStringExtra("catId");
        categoryName = getIntent().getStringExtra("name");

        binding.title.setText(categoryName);

        list = new ArrayList<>();
        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.setCancelable(false);
        loadingDialog.show();

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        binding.rvCategory.setLayoutManager(layoutManager);

        adapter = new SubCategoryAdapter(this, list, categoryId);
        binding.rvCategory.setAdapter(adapter);

        database.getReference().child("categories").child(categoryId).child("subCategories").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    list.clear();

                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        SubCategoryModel model = dataSnapshot.getValue(SubCategoryModel.class);
                        model.setKey(dataSnapshot.getKey());
                        list.add(model);
                    }
                    adapter.notifyDataSetChanged();
                    loadingDialog.dismiss();
                } else {
                    loadingDialog.dismiss();
                    Toast.makeText(SubCategoryActivity.this, "category not exists", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loadingDialog.dismiss();
                Toast.makeText(SubCategoryActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        binding.back.setOnClickListener(v -> onBackPressed());
    }

    private void applyFilterRecursivelyOnRecyclerView() {
        ColorBlindMode mode = ColorBlindHelper.getMode(this);
        if (mode != ColorBlindMode.NORMAL) {
            ColorMatrixColorFilter filter = new ColorMatrixColorFilter(ColorBlindHelper.getColorMatrixForMode(mode));
            ColorBlindHelper.applyColorFilterRecursively(binding.rvCategory, filter);
        } else {
            ColorBlindHelper.clearColorFilterRecursively(binding.rvCategory);
        }
    }
}
