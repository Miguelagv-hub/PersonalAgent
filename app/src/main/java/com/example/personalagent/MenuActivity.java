package com.example.personalagent;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    ImageView imgPortada,
            iconTareas,
            iconEntrenamiento,
            iconDescanso;

    View btnTareas,
            btnEntrenamiento,
            btnIA,
            btnDescanso,
            btnEstadisticas;

    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_menu);

        // 🔹 VISTAS

        imgPortada =
                findViewById(R.id.imgPortada);

        iconTareas =
                findViewById(R.id.iconTareas);

        iconEntrenamiento =
                findViewById(R.id.iconEntrenamiento);

        iconDescanso =
                findViewById(R.id.iconDescanso);

        btnTareas =
                findViewById(R.id.btnTareas);

        btnEntrenamiento =
                findViewById(R.id.btnEntrenamiento);

        btnIA =
                findViewById(R.id.btnEntrenamientoIA);

        btnDescanso =
                findViewById(R.id.btnDescanso);

        btnEstadisticas =
                findViewById(R.id.btnEstadisticas);

        btnLogout =
                findViewById(R.id.btnLogout);

        // =====================================
        // 🔥 ANIMACIÓN PORTADA
        // =====================================

        if (imgPortada != null) {

            imgPortada.setAlpha(0f);

            imgPortada.setTranslationY(-80f);

            imgPortada.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(900)
                    .start();
        }

        // =====================================
        // 🔥 ANIMACIÓN TARJETAS
        // =====================================

        if (btnTareas != null)
            animarEntrada(btnTareas, 0);

        if (btnEntrenamiento != null)
            animarEntrada(btnEntrenamiento, 100);

        if (btnIA != null)
            animarEntrada(btnIA, 200);

        if (btnDescanso != null)
            animarEntrada(btnDescanso, 300);

        if (btnEstadisticas != null)
            animarEntrada(btnEstadisticas, 400);

        // =====================================
        // 🔥 ANIMACIÓN ICONOS SIN XML
        // =====================================

        animarIcono(iconTareas, 0);

        animarIcono(iconEntrenamiento, 150);

        animarIcono(iconDescanso, 300);

        // =====================================
        // 🔥 CLICK TARJETAS
        // =====================================

        if (btnTareas != null)
            configurarClick(
                    btnTareas,
                    TareasActivity.class
            );

        if (btnEntrenamiento != null)
            configurarClick(
                    btnEntrenamiento,
                    EntrenamientoActivity.class
            );

        if (btnIA != null)
            configurarClick(
                    btnIA,
                    EntrenamientoIAActivity.class
            );

        if (btnDescanso != null)
            configurarClick(
                    btnDescanso,
                    DescansoActivity.class
            );

        if (btnEstadisticas != null)
            configurarClick(
                    btnEstadisticas,
                    EstadisticasActivity.class
            );

        // =====================================
        // 🔴 LOGOUT
        // =====================================

        if (btnLogout != null) {

            btnLogout.setOnClickListener(v -> {

                SharedPreferences prefs =
                        getSharedPreferences(
                                "UserPrefs",
                                MODE_PRIVATE
                        );

                prefs.edit()
                        .putBoolean("isLogged", false)
                        .apply();

                Intent intent =
                        new Intent(
                                MenuActivity.this,
                                MainActivity.class
                        );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                startActivity(intent);
            });
        }
    }

    // =====================================
    // 🔥 ANIMACIÓN ENTRADA
    // =====================================

    private void animarEntrada(View view,
                               int delay) {

        view.setAlpha(0f);

        view.setTranslationY(100f);

        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(500)
                .start();
    }

    // =====================================
    // 🔥 ANIMACIÓN ICONOS
    // =====================================

    private void animarIcono(View view,
                             int delay) {

        if (view == null)
            return;

        view.animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(1200)
                .setStartDelay(delay)
                .withEndAction(() -> {

                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(1200)
                            .withEndAction(() ->
                                    animarIcono(view, delay)
                            );
                });
    }

    // =====================================
    // 🔥 CLICK + EFECTO
    // =====================================

    private void configurarClick(View view,
                                 Class<?> destino) {

        view.setOnClickListener(v -> {

            v.animate()
                    .scaleX(0.96f)
                    .scaleY(0.96f)
                    .setDuration(80)
                    .withEndAction(() -> {

                        v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(80);

                        try {

                            Intent intent =
                                    new Intent(
                                            MenuActivity.this,
                                            destino
                                    );

                            startActivity(intent);

                            overridePendingTransition(
                                    android.R.anim.slide_in_left,
                                    android.R.anim.slide_out_right
                            );

                        } catch (Exception e) {

                            e.printStackTrace();
                        }
                    });
        });
    }
}