package com.example.personalagent;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnEntrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        boolean isLogged = prefs.getBoolean("isLogged", false);

        // 👉 Si ya está logueado → ir al menú
        if (isLogged) {
            Intent intent = new Intent(MainActivity.this, MenuActivity.class);
            startActivity(intent);
            finish(); // 🔥 evita volver atrás
            return;
        }

        setContentView(R.layout.activity_main);

        btnEntrar = findViewById(R.id.btnEntrar);

        if (btnEntrar != null) {
            btnEntrar.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            });
        }
    }
}