package com.example.personalagent;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;

    SharedPreferences prefs;
    DatabaseHelper db; // 🔥 Base de datos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        db = new DatabaseHelper(this); // 🔥 inicializamos BD

        btnLogin.setOnClickListener(v -> login());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void login() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 🔍 Validación básica
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 CONSULTA A SQLITE
        boolean correcto = db.loginUsuario(email, password);

        if (correcto) {

            // 🔥 Guardar sesión
            prefs.edit()
                    .putBoolean("isLogged", true)
                    .putString("email", email)
                    .apply();

            Toast.makeText(this, "Login correcto", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MenuActivity.class);

            // 🔒 Evita volver atrás
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

        } else {
            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
        }
    }
}