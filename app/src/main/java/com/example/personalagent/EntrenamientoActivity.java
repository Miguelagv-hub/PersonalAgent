package com.example.personalagent;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.time.LocalDate; // 🔥 IMPORTANTE
import java.util.*;

public class EntrenamientoActivity extends AppCompatActivity {

    private Spinner spinnerNivel;
    private TextView txtRecomendacion;
    private Button btnAñadir;

    private SharedPreferences prefs;
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entrenamiento);

        spinnerNivel = findViewById(R.id.spinnerNivel);
        txtRecomendacion = findViewById(R.id.txtRecomendacion);
        btnAñadir = findViewById(R.id.btnAñadir);

        gson = new Gson();
        prefs = getSharedPreferences("tareas", MODE_PRIVATE);

        String[] niveles = {"Básico", "Intermedio", "Avanzado"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                niveles
        );

        spinnerNivel.setAdapter(adapter);

        spinnerNivel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                actualizarRecomendacion(niveles[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAñadir.setOnClickListener(v -> {

            String nivel = spinnerNivel.getSelectedItem().toString();
            String recomendacion = txtRecomendacion.getText().toString();

            new AlertDialog.Builder(this)
                    .setTitle("Confirmar entrenamiento")
                    .setMessage("Nivel: " + nivel + "\n\n" + recomendacion)
                    .setPositiveButton("Añadir", (dialog, which) -> guardarEntrenamiento(nivel, recomendacion))
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    // 🔥 MÉTODO LIMPIO Y CORRECTO
    private void guardarEntrenamiento(String nivel, String recomendacion) {

        String fechaHoy = LocalDate.now().toString(); // 🔥 FECHA REAL

        ArrayList<Tarea> lista = cargarTareas();

        Tarea nueva = new Tarea(
                "🏋️ [" + nivel + "] " + recomendacion,
                false,
                fechaHoy
        );

        lista.add(nueva);

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("lista", gson.toJson(lista));
        editor.apply();

        Toast.makeText(this, "Guardado en: " + fechaHoy, Toast.LENGTH_SHORT).show();

        finish();
    }

    private void actualizarRecomendacion(String nivel) {

        int diasSeguidos = contarDiasEntreno();

        String recomendacion;

        if (diasSeguidos >= 3) {
            recomendacion =
                    "Descanso activo:\n\n" +
                            "- Caminar 20-30 min\n" +
                            "- Movilidad\n" +
                            "- Estiramientos";
        } else {
            switch (nivel) {

                case "Básico":
                    recomendacion =
                            "Rutina básica:\n\n" +
                                    "- Caminar 20-30 min\n" +
                                    "- Movilidad\n" +
                                    "- Respiración";
                    break;

                case "Intermedio":
                    recomendacion =
                            "Rutina intermedia:\n\n" +
                                    "- Correr 20 min\n" +
                                    "- Sentadillas\n" +
                                    "- Flexiones\n" +
                                    "- Core";
                    break;

                case "Avanzado":
                    recomendacion =
                            "Gym completo:\n\n" +
                                    "- Press banca 4x8\n" +
                                    "- Dominadas 4x8\n" +
                                    "- Sentadilla 4x8\n" +
                                    "- Peso muerto 3x10\n" +
                                    "- Core";
                    break;

                default:
                    recomendacion = "Moverse un poco";
            }
        }

        txtRecomendacion.setText(recomendacion);
    }

    private int contarDiasEntreno() {

        ArrayList<Tarea> lista = cargarTareas();

        int contador = 0;
        Calendar cal = Calendar.getInstance();

        for (int i = 0; i < 5; i++) {

            String fecha = String.format(Locale.getDefault(),
                    "%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH));

            boolean hayEntreno = false;

            for (Tarea t : lista) {
                if (t.getFecha() != null &&
                        t.getFecha().equals(fecha) &&
                        t.getTexto().contains("🏋️")) {

                    hayEntreno = true;
                    break;
                }
            }

            if (hayEntreno) {
                contador++;
            } else {
                break;
            }

            cal.add(Calendar.DAY_OF_YEAR, -1);
        }

        return contador;
    }

    private ArrayList<Tarea> cargarTareas() {
        String json = prefs.getString("lista", null);

        if (json != null) {
            Type type = new TypeToken<ArrayList<Tarea>>() {}.getType();
            return gson.fromJson(json, type);
        } else {
            return new ArrayList<>();
        }
    }
}