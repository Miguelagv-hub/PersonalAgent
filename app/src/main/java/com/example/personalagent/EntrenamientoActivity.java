package com.example.personalagent;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class EntrenamientoActivity extends AppCompatActivity {

    private Spinner spinnerCategoria;
    private Spinner spinnerNivel;

    private TextView txtRecomendacion;

    private Button btnAñadir;

    private EditText inputDistancia;
    private EditText inputTiempo;

    private SharedPreferences prefs;

    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_entrenamiento);

        spinnerCategoria =
                findViewById(R.id.spinnerCategoria);

        spinnerNivel =
                findViewById(R.id.spinnerNivel);

        txtRecomendacion =
                findViewById(R.id.txtRecomendacion);

        btnAñadir =
                findViewById(R.id.btnAñadir);

        inputDistancia =
                findViewById(R.id.inputDistancia);

        inputTiempo =
                findViewById(R.id.inputTiempo);

        gson = new Gson();

        prefs =
                getSharedPreferences(
                        "tareas",
                        MODE_PRIVATE
                );

        // =====================================
        // 🔥 CATEGORÍAS
        // =====================================

        String[] categorias = {
                "Hipertrofia",
                "Calistenia",
                "Carrera",
                "Natación"
        };

        // =====================================
        // 🔥 NIVELES
        // =====================================

        String[] niveles = {
                "Básico",
                "Intermedio",
                "Avanzado"
        };

        // =====================================
        // 🔥 ADAPTER CATEGORÍA
        // =====================================

        ArrayAdapter<String> categoriaAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        categorias
                );

        spinnerCategoria.setAdapter(
                categoriaAdapter
        );

        // =====================================
        // 🔥 ADAPTER NIVEL
        // =====================================

        ArrayAdapter<String> nivelAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        niveles
                );

        spinnerNivel.setAdapter(
                nivelAdapter
        );

        // =====================================
        // 🔥 LISTENERS
        // =====================================

        AdapterView.OnItemSelectedListener listener =
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {

                        actualizarRecomendacion(
                                spinnerCategoria
                                        .getSelectedItem()
                                        .toString(),

                                spinnerNivel
                                        .getSelectedItem()
                                        .toString()
                        );
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {
                    }
                };

        spinnerCategoria.setOnItemSelectedListener(
                listener
        );

        spinnerNivel.setOnItemSelectedListener(
                listener
        );

        // =====================================
        // 🔥 BOTÓN AÑADIR
        // =====================================

        btnAñadir.setOnClickListener(v -> {

            String categoria =
                    spinnerCategoria
                            .getSelectedItem()
                            .toString();

            String nivel =
                    spinnerNivel
                            .getSelectedItem()
                            .toString();

            String recomendacion =
                    txtRecomendacion
                            .getText()
                            .toString();

            new AlertDialog.Builder(this)

                    .setTitle(
                            "Confirmar entrenamiento"
                    )

                    .setMessage(
                            categoria +
                                    " - " +
                                    nivel +
                                    "\n\n" +
                                    recomendacion
                    )

                    .setPositiveButton(
                            "Añadir",
                            (dialog, which) ->
                                    guardarEntrenamiento(
                                            categoria,
                                            nivel,
                                            recomendacion
                                    )
                    )

                    .setNegativeButton(
                            "Cancelar",
                            null
                    )

                    .show();
        });
    }

    // =====================================
    // 🔥 GUARDAR ENTRENAMIENTO
    // =====================================

    private void guardarEntrenamiento(
            String categoria,
            String nivel,
            String recomendacion
    ) {

        String fechaHoy =
                LocalDate.now().toString();

        DatabaseHelper databaseHelper =
                new DatabaseHelper(this);

        SharedPreferences userPrefs =
                getSharedPreferences(
                        "UserPrefs",
                        MODE_PRIVATE
                );

        String email =
                userPrefs.getString(
                        "email",
                        null
                );

        if (email == null) {

            Toast.makeText(
                    this,
                    "Error usuario",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        String descripcionFinal =
                recomendacion;

        // 🔥 EXTRA CARRERA / NATACIÓN

        if (categoria.equals("Carrera")
                || categoria.equals("Natación")) {

            String distancia =
                    inputDistancia
                            .getText()
                            .toString()
                            .trim();

            String tiempo =
                    inputTiempo
                            .getText()
                            .toString()
                            .trim();

            descripcionFinal +=
                    "\n\n📏 Distancia: " +
                            distancia +
                            "\n⏱ Tiempo: " +
                            tiempo;
        }

        boolean insertada =
                databaseHelper.insertarTarea(
                        usuarioId,
                        categoria + " " + nivel,
                        descripcionFinal,
                        fechaHoy
                );

        if (insertada) {

            Toast.makeText(
                    this,
                    "Entrenamiento añadido al calendario",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Error al guardar",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // =====================================
    // 🔥 RECOMENDACIÓN
    // =====================================

    private void actualizarRecomendacion(
            String categoria,
            String nivel
    ) {

        String recomendacion;

        // =====================================
        // 🔥 INPUTS VISIBLES
        // =====================================

        if (categoria.equals("Carrera")
                || categoria.equals("Natación")) {

            inputDistancia.setVisibility(
                    View.VISIBLE
            );

            inputTiempo.setVisibility(
                    View.VISIBLE
            );

        } else {

            inputDistancia.setVisibility(
                    View.GONE
            );

            inputTiempo.setVisibility(
                    View.GONE
            );
        }

        // =====================================
        // 🔥 CALISTENIA
        // =====================================

        if (categoria.equals("Calistenia")) {

            switch (nivel) {

                case "Básico":

                    recomendacion =
                            "🤸 Calistenia básica:\n\n" +
                                    "• Dominadas con goma\n" +
                                    "• Flexiones inclinadas\n" +
                                    "• Core";
                    break;

                case "Intermedio":

                    recomendacion =
                            "🤸 Calistenia intermedia:\n\n" +
                                    "• Dominadas libres\n" +
                                    "• Fondos\n" +
                                    "• Flexiones explosivas";
                    break;

                default:

                    recomendacion =
                            "🤸 Calistenia avanzada:\n\n" +
                                    "• Muscle Up\n" +
                                    "• Front Lever\n" +
                                    "• Dominadas lastradas";
                    break;
            }
        }

        // =====================================
        // 🔥 HIPERTROFIA
        // =====================================

        else if (categoria.equals("Hipertrofia")) {

            switch (nivel) {

                case "Básico":

                    recomendacion =
                            "💪 Hipertrofia básica:\n\n" +
                                    "• Press banca\n" +
                                    "• Jalón al pecho\n" +
                                    "• Sentadilla";
                    break;

                case "Intermedio":

                    recomendacion =
                            "💪 Push Pull Legs:\n\n" +
                                    "• Press inclinado\n" +
                                    "• Remo\n" +
                                    "• Peso muerto";
                    break;

                default:

                    recomendacion =
                            "💪 Hipertrofia avanzada:\n\n" +
                                    "• Volumen alto\n" +
                                    "• Dropsets\n" +
                                    "• Técnicas avanzadas";
                    break;
            }
        }

        // =====================================
        // 🔥 CARRERA
        // =====================================

        else if (categoria.equals("Carrera")) {

            recomendacion =
                    "🏃 Carrera:\n\n" +
                            "• Trabajo aeróbico\n" +
                            "• Ritmo controlado";
        }

        // =====================================
        // 🔥 NATACIÓN
        // =====================================

        else {

            recomendacion =
                    "🏊 Natación:\n\n" +
                            "• Técnica\n" +
                            "• Resistencia";
        }

        txtRecomendacion.setText(
                recomendacion
        );
    }

    // =====================================
    // 🔥 CONTAR DÍAS ENTRENANDO
    // =====================================

    private int contarDiasEntreno() {

        ArrayList<Tarea> lista =
                cargarTareas();

        int contador = 0;

        Calendar cal =
                Calendar.getInstance();

        for (int i = 0; i < 5; i++) {

            String fecha =
                    String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH) + 1,
                            cal.get(Calendar.DAY_OF_MONTH)
                    );

            boolean hayEntreno = false;

            for (Tarea t : lista) {

                if (t.getFecha() != null
                        && t.getFecha().equals(fecha)) {

                    hayEntreno = true;

                    break;
                }
            }

            if (hayEntreno) {

                contador++;

            } else {

                break;
            }

            cal.add(
                    Calendar.DAY_OF_YEAR,
                    -1
            );
        }

        return contador;
    }

    // =====================================
    // 🔥 CARGAR TAREAS
    // =====================================

    private ArrayList<Tarea> cargarTareas() {

        String json =
                prefs.getString(
                        "lista",
                        null
                );

        if (json != null) {

            Type type =
                    new TypeToken<ArrayList<Tarea>>() {
                    }.getType();

            return gson.fromJson(
                    json,
                    type
            );

        } else {

            return new ArrayList<>();
        }
    }
}