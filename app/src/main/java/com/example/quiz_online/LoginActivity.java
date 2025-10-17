
package com.example.quiz_online;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.example.quiz_online.ColorBlindHelper.ColorBlindMode;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.Objects;
public class LoginActivity extends AppCompatActivity {
    EditText loginUsername, loginPassword;
    Button loginButton;
    ProgressBar loginProgressBar;
    TextView signupRedirectText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.grey));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);

        if (sharedPreferences.contains("username")) {
            String username = sharedPreferences.getString("username", null);
            if (username != null) {
                FirebaseDatabase.getInstance()
                        .getReference("users")
                        .child(username)
                        .child("colorBlindMode")
                        .get()
                        .addOnSuccessListener(snapshot -> {
                            String savedMode = snapshot.getValue(String.class);
                            if (savedMode != null) {
                                try {
                                    ColorBlindMode mode = ColorBlindMode.valueOf(savedMode);
                                    ColorBlindHelper.saveMode(LoginActivity.this, mode);
                                } catch (IllegalArgumentException e) {
                                    e.printStackTrace();
                                }
                            }
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        });
            } else {
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }
            return;
        }



        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        loginProgressBar = findViewById(R.id.loginProgressBar);
        loginUsername = findViewById(R.id.login_username);
        loginPassword = findViewById(R.id.login_password);
        loginButton = findViewById(R.id.login_button);
        signupRedirectText = findViewById(R.id.signupRedirectText);


        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!validateUsername() | !validatePassword()) {
                } else {
                    checkUser();
                }
            }
        });
        signupRedirectText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });
    }

    public Boolean validateUsername() {
        String val = loginUsername.getText().toString();
        if (val.isEmpty()) {
            loginUsername.setError("O nome de usuário não pode estar vazio");
            return false;
        } else {
            loginUsername.setError(null);
            return true;
        }
    }

    public Boolean validatePassword() {
        String val = loginPassword.getText().toString();
        if (val.isEmpty()) {
            loginPassword.setError("A senha não pode ficar vazia");
            return false;
        } else {
            loginPassword.setError(null);
            return true;
        }
    }

    public void checkUser() {
        loginProgressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        String userUsername = loginUsername.getText().toString().trim();
        String userPassword = loginPassword.getText().toString().trim();

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userUsername);

        userRef.get().addOnCompleteListener(task -> {
            loginProgressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);

            if (task.isSuccessful() && task.getResult().exists()) {
                DataSnapshot snapshot = task.getResult();

                String passwordFromDB = snapshot.child("password").getValue(String.class);
                if (userPassword.equals(passwordFromDB)) {
                    String nameFromDB = snapshot.child("name").getValue(String.class);
                    String emailFromDB = snapshot.child("email").getValue(String.class);
                    String usernameFromDB = snapshot.child("username").getValue(String.class);

                    // Armazena sessão
                    SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("name", nameFromDB);
                    editor.putString("email", emailFromDB);
                    editor.putString("username", usernameFromDB); // 🔒 SALVA O MESMO QUE USOU COMO CHAVE
                    editor.putString("password", passwordFromDB);
                    editor.apply();

                    String colorBlindModeFromDB = snapshot.child("colorBlindMode").getValue(String.class);
                    if (colorBlindModeFromDB != null) {
                        try {
                            ColorBlindMode mode = ColorBlindMode.valueOf(colorBlindModeFromDB);
                            ColorBlindHelper.saveMode(LoginActivity.this, mode); // Salva localmente
                        } catch (IllegalArgumentException e) {
                            e.printStackTrace(); // Se tiver valor inválido no banco
                        }
                    }

                    Toast.makeText(LoginActivity.this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                } else {
                    loginPassword.setError("Senha inválida");
                    loginPassword.requestFocus();
                }
            } else {
                loginUsername.setError("Usuário não encontrado");
                loginUsername.requestFocus();
            }
        }).addOnFailureListener(e -> {
            loginProgressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
            Toast.makeText(LoginActivity.this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}