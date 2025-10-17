package com.example.quiz_online;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import com.example.quiz_online.ColorBlindHelper.ColorBlindMode;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.quiz_online.Adapters.CategoryAdapter;
import com.example.quiz_online.Models.CategoryModel;
import com.example.quiz_online.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;
    FirebaseDatabase database;
    CategoryAdapter adapter;

    ArrayList<CategoryModel> list = new ArrayList<>();
    ArrayList<CategoryModel> filteredList = new ArrayList<>();

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    BottomNavigationView bottomNavigationView;

    ImageView menu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Aplica esquema global de daltonismo no app inteiro
        ColorBlindHelper.applyGlobalColorScheme(this, this);

        // Ajuste da barra de status
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.grey));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        // Views principais
        drawerLayout = findViewById(R.id.main);
        navigationView = findViewById(R.id.navigationView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        menu = findViewById(R.id.menu);

        // Configuração RecyclerView
        binding.rvCategory.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new CategoryAdapter(this, filteredList);
        binding.rvCategory.setAdapter(adapter);

        // Firebase
        database = FirebaseDatabase.getInstance();

        // Mensagem de boas-vindas
        setWelcomeMessage();

        // Carregar categorias
        loadCategories();

        // Pesquisa
        binding.searchEt.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCategories(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        // Menu lateral
        menu.setOnClickListener(v -> toggleDrawer());
        navigationView.setNavigationItemSelectedListener(item -> handleNavigationItem(item.getItemId()));

        // Navegação inferior
        bottomNavigationView.setOnItemSelectedListener(item -> handleBottomNav(item.getItemId()));
    }

    private void setWelcomeMessage() {
        TextView textViewWelcome = findViewById(R.id.textViewWelcome);
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String name = prefs.getString("name", null);
        String username = prefs.getString("username", null);

        if (name != null) {
            textViewWelcome.setText("Seja bem-vindo, " + name + "!");
        } else if (username != null) {
            textViewWelcome.setText("Seja bem-vindo, " + username + "!");
        } else {
            textViewWelcome.setText("Seja bem-vindo ao app!");
        }
    }

    private void loadCategories() {
        binding.shimmerDialog.startShimmer();
        binding.shimmerDialog.setVisibility(View.VISIBLE);
        binding.rvCategory.setVisibility(View.GONE);

        database.getReference().child("categories").addValueEventListener(new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        CategoryModel model = dataSnapshot.getValue(CategoryModel.class);
                        if (model != null) {
                            model.setKey(dataSnapshot.getKey());
                            list.add(model);
                        }
                    }
                    filteredList.clear();
                    filteredList.addAll(list);
                    adapter.notifyDataSetChanged();


                    applyFilterRecursivelyOnRecyclerView();

                    binding.shimmerDialog.stopShimmer();
                    binding.shimmerDialog.setVisibility(View.GONE);
                    binding.rvCategory.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(MainActivity.this, "Nenhuma categoria encontrada", Toast.LENGTH_SHORT).show();
                    binding.shimmerDialog.stopShimmer();
                    binding.shimmerDialog.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                binding.shimmerDialog.stopShimmer();
                binding.shimmerDialog.setVisibility(View.GONE);
            }
        });
    }

    private void toggleDrawer() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            drawerLayout.openDrawer(GravityCompat.START);
        }
    }

    private boolean handleNavigationItem(int id) {
        if (id == R.id.nav_logout) {
            logoutUser();
        } else if (id == R.id.nav_ranking) {
            startActivity(new Intent(this, RankingActivity.class));
        } else if (id == R.id.nav_study_tips) {
            startActivity(new Intent(this, StudyTipsActivity.class));
        } else if (id == R.id.nav_colorblind) {
            showColorBlindModeDialog();
        } else if (id == R.id.nav_colorblind_demo) {
            startActivity(new Intent(this, ColorBlindDemoActivity.class));
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private boolean handleBottomNav(int id) {
        if (id == R.id.nav_home) return true;
        if (id == R.id.nav_ranking) startActivity(new Intent(this, RankingActivity.class));
        if (id == R.id.nav_study_tips) startActivity(new Intent(this, StudyTipsActivity.class));
        if (id == R.id.nav_logout) logoutUser();
        return true;
    }

    private void applyFilterRecursivelyOnRecyclerView() {
        ColorBlindMode mode = ColorBlindHelper.getMode(this);
        if (mode != ColorBlindMode.NORMAL) {
            ColorMatrix matrix = ColorBlindHelper.getColorMatrixForMode(mode);
            ColorMatrixColorFilter filter = new ColorMatrixColorFilter(matrix);
            ColorBlindHelper.applyColorFilterRecursively(binding.rvCategory, filter);
        } else {
            ColorBlindHelper.clearColorFilterRecursively(binding.rvCategory);
        }
    }

    private void logoutUser() {
        getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
        Toast.makeText(this, "Logout efetuado com sucesso!", Toast.LENGTH_SHORT).show();
        Intent logoutIntent = new Intent(this, LoginActivity.class);
        logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(logoutIntent);
        finish();
    }

    private void filterCategories(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(list);
        } else {
            String lowerText = text.toLowerCase();
            for (CategoryModel item : list) {
                if (item.getCategoryName().toLowerCase().contains(lowerText)) {
                    filteredList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    void showColorBlindModeDialog() {
        final String[] options = {
                "Normal", "Protanopia", "Protanomalia", "Deuteranopia",
                "Deuteranomalia", "Tritanopia", "Tritanomalia", "Acromatopsia", "Acromatomia"
        };

        final ColorBlindMode[] modes = {
                ColorBlindMode.NORMAL, ColorBlindMode.PROTANOPIA, ColorBlindMode.PROTANOMALIA,
                ColorBlindMode.DEUTERANOPIA, ColorBlindMode.DEUTERANOMALIA,
                ColorBlindMode.TRITANOPIA, ColorBlindMode.TRITANOMALIA,
                ColorBlindMode.ACROMATOPSIA, ColorBlindMode.ACROMATOMIA
        };

        new AlertDialog.Builder(this)
                .setTitle("Escolha o modo de daltonismo")
                .setItems(options, (dialog, which) -> {
                    ColorBlindMode selectedMode = modes[which];

                    // Salva localmente
                    ColorBlindHelper.saveMode(this, selectedMode);

                    // Salva no Firebase
                    SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
                    String username = prefs.getString("username", null);
                    if (username != null) {
                        FirebaseDatabase.getInstance()
                                .getReference("users")
                                .child(username)
                                .child("colorBlindMode")
                                .setValue(selectedMode.name());
                    }

                    // Aplica imediatamente
                    ColorBlindHelper.applyGlobalColorScheme(this, this);
                    applyFilterRecursivelyOnRecyclerView();

                    Toast.makeText(this, "Modo aplicado: " + options[which], Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
