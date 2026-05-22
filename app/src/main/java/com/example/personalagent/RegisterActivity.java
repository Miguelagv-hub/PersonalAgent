package com.example.personalagent;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etNombre, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;

    DatabaseHelper db; // 🔥 usamos SQLite

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        db = new DatabaseHelper(this); // 🔥 inicializar BD

        btnRegister.setOnClickListener(v -> register());
    }

    private void register() {

        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        // 🔍 Validaciones
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 GUARDAR EN SQLITE
        boolean registrado = db.registrarUsuario(nombre, email, password);

        if (registrado) {
            Toast.makeText(this, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show();

            // 👉 Volver al login
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();

        } else {
            Toast.makeText(this, "Error o usuario ya existe", Toast.LENGTH_SHORT).show();
        }
    }
}