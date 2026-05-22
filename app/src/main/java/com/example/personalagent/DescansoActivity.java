package com.example.personalagent;

import android.content.ContentValues;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DescansoActivity extends AppCompatActivity {

    private EditText inputHoras;

    private Button btnGuardar;

    private ProgressBar progresoDescanso;

    private TextView txtEstadoDescanso;
    private TextView txtPorcentajeDescanso;

    private View dayLunes;
    private View dayMartes;
    private View dayMiercoles;
    private View dayJueves;
    private View dayViernes;
    private View daySabado;
    private View dayDomingo;

    private DatabaseHelper databaseHelper;

    private String fechaSeleccionada;

    private View diaSeleccionadoActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_descanso);

        inputHoras = findViewById(R.id.inputHoras);

        btnGuardar = findViewById(R.id.btnGuardarDescanso);

        progresoDescanso = findViewById(R.id.progresoDescanso);

        txtEstadoDescanso = findViewById(R.id.txtEstadoDescanso);

        txtPorcentajeDescanso = findViewById(R.id.txtPorcentajeDescanso);

        dayLunes = findViewById(R.id.dayLunes);
        dayMartes = findViewById(R.id.dayMartes);
        dayMiercoles = findViewById(R.id.dayMiercoles);
        dayJueves = findViewById(R.id.dayJueves);
        dayViernes = findViewById(R.id.dayViernes);
        daySabado = findViewById(R.id.daySabado);
        dayDomingo = findViewById(R.id.dayDomingo);

        databaseHelper = new DatabaseHelper(this);

        fechaSeleccionada = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        aplicarOrbitron();

        aplicarEstiloModerno();

        configurarClicksDias();

        cargarRecuperacionSemanal();

        actualizarDiasSemana();

        seleccionarDiaSemana(
                Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        );

        btnGuardar.setOnClickListener(v -> guardarDescanso());
    }

    private void aplicarOrbitron() {

        Typeface orbitron =
                ResourcesCompat.getFont(
                        this,
                        R.font.orbitron_black
                );

        if (orbitron == null) return;

        inputHoras.setTypeface(orbitron);

        txtEstadoDescanso.setTypeface(orbitron);

        txtPorcentajeDescanso.setTypeface(orbitron);

        btnGuardar.setTypeface(orbitron);
    }

    private void aplicarEstiloModerno() {

        inputHoras.setTextColor(
                Color.parseColor("#0F172A")
        );

        inputHoras.setHintTextColor(
                Color.parseColor("#94A3B8")
        );

        inputHoras.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.parseColor("#A78BFA")
                )
        );

        txtEstadoDescanso.setTextColor(
                Color.parseColor("#0F172A")
        );

        txtPorcentajeDescanso.setTextColor(
                Color.parseColor("#475569")
        );

        btnGuardar.setBackgroundTintList(
                ColorStateList.valueOf(
                        Color.parseColor("#7C3AED")
                )
        );

        btnGuardar.setTextColor(Color.WHITE);
    }

    private void guardarDescanso() {

        String horasTexto =
                inputHoras.getText()
                        .toString()
                        .trim();

        if (horasTexto.isEmpty()) {

            Toast.makeText(
                    this,
                    "INTRODUCE LAS HORAS",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        double horas;

        try {

            horas = Double.parseDouble(horasTexto);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "VALOR INVÁLIDO",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String calidad;

        if (horas >= 8) {

            calidad = "RECUPERACIÓN ÓPTIMA";

        } else if (horas >= 6) {

            calidad = "RECUPERACIÓN MEDIA";

        } else {

            calidad = "RECUPERACIÓN BAJA";
        }

        SharedPreferences prefs =
                getSharedPreferences(
                        "UserPrefs",
                        MODE_PRIVATE
                );

        String email =
                prefs.getString(
                        "email",
                        null
                );

        if (email == null) {

            Toast.makeText(
                    this,
                    "ERROR USUARIO",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT id FROM sueno WHERE usuario_id=? AND fecha=?",
                        new String[]{
                                String.valueOf(usuarioId),
                                fechaSeleccionada
                        }
                );

        ContentValues values =
                new ContentValues();

        values.put("horas", horas);

        values.put("calidad", calidad);

        long result;

        if (cursor.moveToFirst()) {

            result =
                    db.update(
                            "sueno",
                            values,
                            "usuario_id=? AND fecha=?",
                            new String[]{
                                    String.valueOf(usuarioId),
                                    fechaSeleccionada
                            }
                    );

        } else {

            values.put("usuario_id", usuarioId);

            values.put("fecha", fechaSeleccionada);

            result =
                    db.insert(
                            "sueno",
                            null,
                            values
                    );
        }

        cursor.close();

        if (result != -1) {

            Toast.makeText(
                    this,
                    "DESCANSO GUARDADO",
                    Toast.LENGTH_SHORT
            ).show();

            cargarRecuperacionSemanal();

            actualizarDiasSemana();

            mostrarDialogoIA(horas, calidad);

        } else {

            Toast.makeText(
                    this,
                    "ERROR AL GUARDAR",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void cargarRecuperacionSemanal() {

        SharedPreferences prefs =
                getSharedPreferences(
                        "UserPrefs",
                        MODE_PRIVATE
                );

        String email =
                prefs.getString(
                        "email",
                        null
                );

        if (email == null) return;

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT AVG(horas) FROM sueno WHERE usuario_id=?",
                        new String[]{
                                String.valueOf(usuarioId)
                        }
                );

        double media = 0;

        if (cursor.moveToFirst()) {

            media = cursor.getDouble(0);
        }

        cursor.close();

        int porcentaje =
                (int) ((media / 9.0) * 100);

        if (porcentaje > 100) porcentaje = 100;

        if (porcentaje < 0) porcentaje = 0;

        progresoDescanso.setProgress(porcentaje);

        txtPorcentajeDescanso.setText(
                porcentaje + "%"
        );

        if (porcentaje >= 85) {

            txtEstadoDescanso.setText(
                    "RECUPERACIÓN ÓPTIMA"
            );

            txtEstadoDescanso.setTextColor(
                    Color.parseColor("#22C55E")
            );

            progresoDescanso.setProgressTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#22C55E")
                    )
            );

        } else if (porcentaje >= 70) {

            txtEstadoDescanso.setText(
                    "RECUPERACIÓN ESTABLE"
            );

            txtEstadoDescanso.setTextColor(
                    Color.parseColor("#F59E0B")
            );

            progresoDescanso.setProgressTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#F59E0B")
                    )
            );

        } else {

            txtEstadoDescanso.setText(
                    "RECUPERACIÓN BAJA"
            );

            txtEstadoDescanso.setTextColor(
                    Color.parseColor("#EF4444")
            );

            progresoDescanso.setProgressTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#EF4444")
                    )
            );
        }
    }

    private void actualizarDiasSemana() {

        resetearDias();

        SharedPreferences prefs =
                getSharedPreferences(
                        "UserPrefs",
                        MODE_PRIVATE
                );

        String email =
                prefs.getString(
                        "email",
                        null
                );

        if (email == null) return;

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        View[] dias = {
                dayDomingo,
                dayLunes,
                dayMartes,
                dayMiercoles,
                dayJueves,
                dayViernes,
                daySabado
        };

        Calendar calendar =
                Calendar.getInstance();

        for (int i = 0; i < 7; i++) {

            String fecha =
                    new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                    ).format(calendar.getTime());

            Cursor cursor =
                    db.rawQuery(
                            "SELECT horas FROM sueno WHERE usuario_id=? AND fecha=?",
                            new String[]{
                                    String.valueOf(usuarioId),
                                    fecha
                            }
                    );

            if (cursor.moveToFirst()) {

                double horas =
                        cursor.getDouble(0);

                int color;

                if (horas >= 8) {

                    color =
                            Color.parseColor("#22C55E");

                } else if (horas >= 6) {

                    color =
                            Color.parseColor("#F59E0B");

                } else {

                    color =
                            Color.parseColor("#EF4444");
                }

                int dayOfWeek =
                        calendar.get(Calendar.DAY_OF_WEEK);

                dias[dayOfWeek - 1]
                        .setBackgroundTintList(
                                ColorStateList.valueOf(color)
                        );
            }

            cursor.close();

            calendar.add(
                    Calendar.DAY_OF_MONTH,
                    -1
            );
        }
    }

    private void resetearDias() {

        View[] dias = {
                dayLunes,
                dayMartes,
                dayMiercoles,
                dayJueves,
                dayViernes,
                daySabado,
                dayDomingo
        };

        for (View dia : dias) {

            dia.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#CBD5E1")
                    )
            );

            dia.setScaleX(1f);

            dia.setScaleY(1f);

            dia.setAlpha(1f);
        }
    }

    private void configurarClicksDias() {

        dayLunes.setOnClickListener(
                v -> seleccionarDiaSemana(Calendar.MONDAY)
        );

        dayMartes.setOnClickListener(
                v -> seleccionarDiaSemana(Calendar.TUESDAY)
        );

        dayMiercoles.setOnClickListener(
                v -> seleccionarDiaSemana(Calendar.WEDNESDAY)
        );

        dayJueves.setOnClickListener(
                v -> seleccionarDiaSemana(Calendar.THURSDAY)
        );

        dayViernes.setOnClickListener(
                v -> seleccionarDiaSemana(Calendar.FRIDAY)
        );

        daySabado.setOnClickListener(
                v -> seleccionarDiaSemana(Calendar.SATURDAY)
        );

        dayDomingo.setOnClickListener(
                v -> seleccionarDiaSemana(Calendar.SUNDAY)
        );
    }

    private void seleccionarDiaSemana(int diaSemana) {

        Calendar calendar =
                Calendar.getInstance();

        int hoy =
                calendar.get(Calendar.DAY_OF_WEEK);

        int diferencia =
                diaSemana - hoy;

        calendar.add(
                Calendar.DAY_OF_MONTH,
                diferencia
        );

        fechaSeleccionada =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.getDefault()
                ).format(calendar.getTime());

        if (diaSeleccionadoActual != null) {

            diaSeleccionadoActual.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#CBD5E1")
                    )
            );

            diaSeleccionadoActual.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(120)
                    .start();
        }

        View diaView = null;

        switch (diaSemana) {

            case Calendar.MONDAY:
                diaView = dayLunes;
                break;

            case Calendar.TUESDAY:
                diaView = dayMartes;
                break;

            case Calendar.WEDNESDAY:
                diaView = dayMiercoles;
                break;

            case Calendar.THURSDAY:
                diaView = dayJueves;
                break;

            case Calendar.FRIDAY:
                diaView = dayViernes;
                break;

            case Calendar.SATURDAY:
                diaView = daySabado;
                break;

            case Calendar.SUNDAY:
                diaView = dayDomingo;
                break;
        }

        diaSeleccionadoActual = diaView;

        if (diaSeleccionadoActual != null) {

            diaSeleccionadoActual.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#8B5CF6")
                    )
            );

            diaSeleccionadoActual.animate()
                    .scaleX(1.20f)
                    .scaleY(1.20f)
                    .alpha(1f)
                    .setDuration(120)
                    .start();
        }

        cargarDatosDia();
    }

    private void cargarDatosDia() {

        SharedPreferences prefs =
                getSharedPreferences(
                        "UserPrefs",
                        MODE_PRIVATE
                );

        String email =
                prefs.getString(
                        "email",
                        null
                );

        if (email == null) return;

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT horas FROM sueno " +
                                "WHERE usuario_id=? AND fecha=?",
                        new String[]{
                                String.valueOf(usuarioId),
                                fechaSeleccionada
                        }
                );

        if (cursor.moveToFirst()) {

            double horas =
                    cursor.getDouble(0);

            inputHoras.setText(
                    String.valueOf(horas)
            );

        } else {

            inputHoras.setText("");
        }

        cursor.close();
    }

    private void mostrarDialogoIA(
            double horas,
            String calidad
    ) {

        String recomendacion;

        String emoji;

        if (horas < 6) {

            emoji = "⚠️";

            recomendacion =
                    "SE RECOMIENDA REDUCIR INTENSIDAD.";

        } else if (horas < 8) {

            emoji = "🙂";

            recomendacion =
                    "ENTRENAMIENTO MODERADO.";

        } else {

            emoji = "🔥";

            recomendacion =
                    "LISTO PARA ENTRENAR FUERTE.";
        }

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("IA DE RECUPERACIÓN")
                        .setMessage(
                                "HORAS: " + horas + "h\n\n" +
                                        emoji + " " + calidad + "\n\n" +
                                        recomendacion
                        )
                        .setPositiveButton(
                                "CONTINUAR",
                                null
                        )
                        .create();

        dialog.show();

        TextView title =
                dialog.findViewById(
                        androidx.appcompat.R.id.alertTitle
                );

        TextView message =
                dialog.findViewById(
                        android.R.id.message
                );

        Typeface orbitron =
                ResourcesCompat.getFont(
                        this,
                        R.font.orbitron_black
                );

        if (title != null && orbitron != null) {

            title.setTypeface(orbitron);

            title.setTextColor(
                    Color.parseColor("#7C3AED")
            );

            title.setTextSize(22);
        }

        if (message != null && orbitron != null) {

            message.setTypeface(orbitron);

            message.setTextColor(
                    Color.parseColor("#334155")
            );

            message.setTextSize(15);
        }

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.WHITE)
            );
        }
    }
}