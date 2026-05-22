package com.example.personalagent;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class EntrenamientoIAActivity extends AppCompatActivity {

    private Spinner spinnerNivel,
            spinnerObjetivo,
            spinnerFatiga,
            spinnerIntensidad;

    private TextView txtResultado;

    private Button btnGenerar, btnGuardar;

    private String entrenamientoGenerado = "";

    private Random random = new Random();

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_entrenamiento_ia);

        spinnerNivel =
                findViewById(R.id.spinnerNivelIA);

        spinnerObjetivo =
                findViewById(R.id.spinnerObjetivo);

        spinnerFatiga =
                findViewById(R.id.spinnerFatiga);

        spinnerIntensidad =
                findViewById(R.id.spinnerIntensidad);

        txtResultado =
                findViewById(R.id.txtResultadoIA);

        btnGenerar =
                findViewById(R.id.btnGenerarIA);

        btnGuardar =
                findViewById(R.id.btnGuardarIA);

        databaseHelper =
                new DatabaseHelper(this);

        // =====================================
        // 🔥 DATOS
        // =====================================

        String[] niveles = {
                "Básico",
                "Intermedio",
                "Avanzado"
        };

        String[] objetivos = {
                "Salud",
                "Perder grasa",
                "Fuerza",
                "Hipertrofia",
                "Resistencia"
        };

        String[] fatiga = {
                "Fresco",
                "Normal",
                "Muy cansado"
        };

        String[] intensidad = {
                "Baja",
                "Media",
                "Alta"
        };

        // =====================================
        // 🔥 ADAPTER NIVEL
        // =====================================

        ArrayAdapter<String> adapterNivel =
                new ArrayAdapter<>(
                        this,
                        R.layout.spinner_item,
                        niveles
                );

        adapterNivel.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        spinnerNivel.setAdapter(adapterNivel);

        // =====================================
        // 🔥 ADAPTER OBJETIVO
        // =====================================

        ArrayAdapter<String> adapterObjetivo =
                new ArrayAdapter<>(
                        this,
                        R.layout.spinner_item,
                        objetivos
                );

        adapterObjetivo.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        spinnerObjetivo.setAdapter(adapterObjetivo);

        // =====================================
        // 🔥 ADAPTER FATIGA
        // =====================================

        ArrayAdapter<String> adapterFatiga =
                new ArrayAdapter<>(
                        this,
                        R.layout.spinner_item,
                        fatiga
                );

        adapterFatiga.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        spinnerFatiga.setAdapter(adapterFatiga);

        // =====================================
        // 🔥 ADAPTER INTENSIDAD
        // =====================================

        ArrayAdapter<String> adapterIntensidad =
                new ArrayAdapter<>(
                        this,
                        R.layout.spinner_item,
                        intensidad
                );

        adapterIntensidad.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        spinnerIntensidad.setAdapter(adapterIntensidad);

        // =====================================
        // 🔥 BOTONES
        // =====================================

        btnGenerar.setOnClickListener(
                v -> generarEntrenamiento()
        );

        btnGuardar.setOnClickListener(
                v -> guardarEntrenamiento()
        );
    }

    // =====================================
    // 🔥 GENERAR IA
    // =====================================

    private void generarEntrenamiento() {

        String nivel =
                spinnerNivel.getSelectedItem().toString();

        String objetivo =
                spinnerObjetivo.getSelectedItem().toString();

        String fatiga =
                spinnerFatiga.getSelectedItem().toString();

        String intensidad =
                spinnerIntensidad.getSelectedItem().toString();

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

        double horasDormidas = 8;

        String calidadSueno = "Buena";

        if (email != null) {

            int usuarioId =
                    databaseHelper.obtenerIdUsuario(email);

            Cursor cursor =
                    databaseHelper.obtenerUltimoSueno(usuarioId);

            if (cursor != null && cursor.moveToFirst()) {

                horasDormidas =
                        cursor.getDouble(
                                cursor.getColumnIndexOrThrow("horas")
                        );

                calidadSueno =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("calidad")
                        );
            }

            if (cursor != null) {
                cursor.close();
            }
        }

        if (horasDormidas < 5
                || calidadSueno.equals("Mala")) {

            double finalHorasDormidas = horasDormidas;

            String finalCalidadSueno = calidadSueno;

            new AlertDialog.Builder(this)

                    .setTitle("⚠️ Recuperación recomendada")

                    .setMessage(
                            "La IA detectó mal descanso.\n\n" +
                                    "😴 Sueño: " + horasDormidas + "h\n" +
                                    "📉 Calidad: " + calidadSueno + "\n\n" +
                                    "Se recomienda reducir intensidad hoy.\n\n" +
                                    "¿Deseas continuar igualmente?"
                    )

                    .setPositiveButton(
                            "Recuperación",
                            (dialog, which) -> {

                                entrenamientoGenerado =
                                        "🧘 Recuperación recomendada\n\n" +
                                                "😴 Sueño: " + finalHorasDormidas + "h\n" +
                                                "📉 Calidad: " + finalCalidadSueno + "\n\n" +
                                                "• Caminata suave\n" +
                                                "• Movilidad\n" +
                                                "• Core ligero\n" +
                                                "• Estiramientos\n\n" +
                                                "💡 Prioriza recuperación hoy.";

                                txtResultado.setText(
                                        entrenamientoGenerado
                                );
                            }
                    )

                    .setNegativeButton(
                            "Continuar igualmente",
                            (dialog, which) -> {

                                generarEntrenamientoNormal(
                                        nivel,
                                        objetivo,
                                        fatiga,
                                        intensidad
                                );
                            }
                    )

                    .show();

            return;
        }

        generarEntrenamientoNormal(
                nivel,
                objetivo,
                fatiga,
                intensidad
        );
    }

    // =====================================
    // 🔥 ENTRENAMIENTO NORMAL
    // =====================================

    private void generarEntrenamientoNormal(
            String nivel,
            String objetivo,
            String fatiga,
            String intensidad
    ) {

        if (fatiga.equals("Muy cansado")) {

            String[] recuperacion = {

                    "🧘 Descanso activo\n\n" +
                            "• Caminar 30 min\n" +
                            "• Movilidad general\n" +
                            "• Estiramientos\n" +
                            "• Respiración diafragmática",

                    "🧘 Recuperación muscular\n\n" +
                            "• Bicicleta suave 20 min\n" +
                            "• Foam roller\n" +
                            "• Core ligero\n" +
                            "• Movilidad hombros",

                    "🧘 Regenerativo\n\n" +
                            "• Caminata rápida\n" +
                            "• Estiramientos piernas\n" +
                            "• Movilidad cadera\n" +
                            "• Descarga lumbar"
            };

            entrenamientoGenerado =
                    recuperacion[
                            random.nextInt(recuperacion.length)
                            ];

            txtResultado.setText(entrenamientoGenerado);

            return;
        }

        if (objetivo.equals("Fuerza")) {

            if (intensidad.equals("Alta")) {

                String[] fuerzaAlta = {

                        "🔥 Fuerza máxima\n\n" +
                                "• Press banca 5x5\n" +
                                "• Dominadas lastradas\n" +
                                "• Press militar 4x6\n" +
                                "• Fondos 3x12",

                        "🔥 Potencia explosiva\n\n" +
                                "• Sprint cuesta\n" +
                                "• Saltos al cajón\n" +
                                "• Peso muerto 5x5\n" +
                                "• Dominadas estrictas"
                };

                entrenamientoGenerado =
                        fuerzaAlta[
                                random.nextInt(fuerzaAlta.length)
                                ];

            } else {

                entrenamientoGenerado =
                        "🔥 Fuerza moderada\n\n" +
                                "• Press banca 4x8\n" +
                                "• Remo barra\n" +
                                "• Core\n" +
                                "• Cardio suave";
            }
        }

        else if (objetivo.equals("Hipertrofia")) {

            if (intensidad.equals("Alta")) {

                String[] hipertrofiaAlta = {

                        "💪 Hipertrofia avanzada\n\n" +
                                "• Press inclinado 4x12\n" +
                                "• Aperturas 4x15\n" +
                                "• Curl bíceps 4x12\n" +
                                "• Tríceps polea 4x15",

                        "💪 Espalda avanzada\n\n" +
                                "• Jalón 4x12\n" +
                                "• Remo barra 4x10\n" +
                                "• Dominadas al fallo\n" +
                                "• Facepull 4x15",

                        "💪 Pierna intensa\n\n" +
                                "• Sentadilla hack\n" +
                                "• Hip thrust\n" +
                                "• Femoral tumbado\n" +
                                "• Gemelos 4x20"
                };

                entrenamientoGenerado =
                        hipertrofiaAlta[
                                random.nextInt(hipertrofiaAlta.length)
                                ];

            } else {

                entrenamientoGenerado =
                        "💪 Hipertrofia moderada\n\n" +
                                "• Máquina pecho\n" +
                                "• Jalón polea\n" +
                                "• Curl mancuernas\n" +
                                "• Cardio ligero";
            }
        }

        else if (objetivo.equals("Perder grasa")) {

            entrenamientoGenerado =
                    "🏃 Quema grasa\n\n" +
                            "• HIIT 20 min\n" +
                            "• Burpees\n" +
                            "• Mountain climbers\n" +
                            "• Caminata inclinada";
        }

        else if (objetivo.equals("Resistencia")) {

            entrenamientoGenerado =
                    "🏃 Resistencia\n\n" +
                            "• Running 8 km\n" +
                            "• Core\n" +
                            "• Dominadas\n" +
                            "• Movilidad";
        }

        else {

            entrenamientoGenerado =
                    "🌿 Salud general\n\n" +
                            "• Caminata\n" +
                            "• Movilidad\n" +
                            "• Core básico\n" +
                            "• Respiración";
        }

        if (nivel.equals("Básico")) {

            entrenamientoGenerado +=
                    "\n\n📉 Nivel básico:\n" +
                            "Reduce peso y descansa más.";

        } else if (nivel.equals("Avanzado")) {

            entrenamientoGenerado +=
                    "\n\n📈 Nivel avanzado:\n" +
                            "Controla descansos y técnica.";
        }

        txtResultado.setText(
                entrenamientoGenerado
        );
    }

    // =====================================
    // 🔥 GUARDAR
    // =====================================

    private void guardarEntrenamiento() {

        if (entrenamientoGenerado.isEmpty()) {

            Toast.makeText(
                    this,
                    "Primero genera un entrenamiento",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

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

        if (usuarioId == -1) {

            Toast.makeText(
                    this,
                    "Usuario no encontrado",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String fechaHoy =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                ).format(new Date());

        boolean insertado =
                databaseHelper.insertarTarea(
                        usuarioId,
                        "🤖 Entrenamiento IA",
                        entrenamientoGenerado,
                        fechaHoy
                );

        if (insertado) {

            Toast.makeText(
                    this,
                    "Entrenamiento guardado en calendario",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Error al guardar entrenamiento",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}