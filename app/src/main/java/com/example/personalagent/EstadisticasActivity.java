package com.example.personalagent;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class EstadisticasActivity extends AppCompatActivity {

    private TextView txtCompletadas;
    private TextView txtPendientes;
    private TextView txtPorcentaje;
    private TextView txtRacha;

    private TextView txtNivel;
    private TextView txtXP;

    private TextView txtNivelRacha;
    private TextView txtMensajeRacha;

    // 🔥 GIF
    private ImageView imgRacha;

    private ProgressBar progresoProductividad;
    private ProgressBar progresoXP;

    private BarChart barChart;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_estadisticas);

        txtCompletadas =
                findViewById(R.id.txtCompletadas);

        txtPendientes =
                findViewById(R.id.txtPendientes);

        txtPorcentaje =
                findViewById(R.id.txtPorcentaje);

        txtRacha =
                findViewById(R.id.txtRacha);

        txtNivel =
                findViewById(R.id.txtNivel);

        txtXP =
                findViewById(R.id.txtXP);

        txtNivelRacha =
                findViewById(R.id.txtNivelRacha);

        txtMensajeRacha =
                findViewById(R.id.txtMensajeRacha);

        imgRacha =
                findViewById(R.id.imgRacha);

        progresoXP =
                findViewById(R.id.progresoXP);

        progresoProductividad =
                findViewById(R.id.progresoProductividad);

        barChart =
                findViewById(R.id.barChart);

        databaseHelper =
                new DatabaseHelper(this);

        cargarEstadisticas();

        iniciarGifRacha();
    }

    // ====================================
    // 🔥 GIF RACHA
    // ====================================

    private void iniciarGifRacha() {

        Glide.with(this)
                .asGif()
                .load(R.drawable.racha_novato)
                .into(imgRacha);
    }

    private void cargarEstadisticas() {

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
            return;
        }

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        Cursor cursor =
                databaseHelper.obtenerTareasUsuario(usuarioId);

        int completadas = 0;
        int pendientes = 0;

        HashMap<String, Boolean> dias =
                new HashMap<>();

        int[] semana =
                new int[7];
        if (cursor.moveToFirst()) {

            do {

                int completada =
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("completada")
                        );

                String fecha =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("fecha")
                        );

                if (completada == 1) {

                    completadas++;

                    try {

                        Calendar cal =
                                Calendar.getInstance();

                        SimpleDateFormat sdf =
                                new SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.getDefault()
                                );

                        cal.setTime(
                                sdf.parse(fecha)
                        );

                        int diaSemana =
                                cal.get(Calendar.DAY_OF_WEEK);

                        semana[diaSemana - 1]++;

                    } catch (Exception e) {

                        e.printStackTrace();
                    }

                } else {

                    pendientes++;
                }

                if (!dias.containsKey(fecha)) {

                    dias.put(fecha, true);
                }

                if (completada == 0) {

                    dias.put(fecha, false);
                }

            } while (cursor.moveToNext());
        }

        int total =
                completadas + pendientes;

        int porcentaje = 0;

        if (total > 0) {

            porcentaje =
                    (int) (
                            (completadas * 100.0f)
                                    / total
                    );
        }

        int xp =
                completadas * 10;

        int nivel =
                (xp / 100) + 1;

        int xpActual =
                xp % 100;

        String rango;

        if (nivel < 3) {

            rango = "Novato";

        } else if (nivel < 5) {

            rango = "Disciplinado";

        } else if (nivel < 8) {

            rango = "Constante";

        } else if (nivel < 12) {

            rango = "Imparable";

        } else {

            rango = "Leyenda";
        }

        txtNivel.setText(
                "Nivel " + nivel + " - " + rango
        );

        txtXP.setText(
                xpActual + " / 100 XP"
        );

        progresoXP.setProgress(
                xpActual
        );

        int racha = 0;

        Calendar cal =
                Calendar.getInstance();

        while (true) {

            String fecha =
                    new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                    ).format(cal.getTime());

            if (dias.containsKey(fecha)
                    && dias.get(fecha)) {

                racha++;

            } else {

                break;
            }

            cal.add(
                    Calendar.DAY_OF_YEAR,
                    -1
            );
        }

        txtNivelRacha.setText(
                "Novato"
        );

        txtMensajeRacha.setText(
                "Empieza tu evolución."
        );

        txtCompletadas.setText(
                String.valueOf(completadas)
        );

        txtPendientes.setText(
                String.valueOf(pendientes)
        );

        txtPorcentaje.setText(
                porcentaje + "%"
        );

        txtRacha.setText(
                racha + " días"
        );

        progresoProductividad.setProgress(
                porcentaje
        );

        // ====================================
        // 🔥 DATOS GRÁFICA
        // ====================================

        ArrayList<BarEntry> entries =
                new ArrayList<>();

        for (int i = 0; i < semana.length; i++) {

            entries.add(
                    new BarEntry(i, semana[i])
            );
        }

        // ====================================
        // 🔥 ESTILO PRO
        // ====================================

        BarDataSet dataSet =
                new BarDataSet(
                        entries,
                        ""
                );

        dataSet.setColor(
                Color.parseColor("#7C5CFF")
        );

        dataSet.setValueTextColor(
                Color.parseColor("#111827")
        );

        dataSet.setValueTextSize(12f);

        dataSet.setHighLightAlpha(0);

        dataSet.setDrawValues(false);

        BarData data =
                new BarData(dataSet);

        data.setBarWidth(0.75f);

        barChart.setData(data);

        String[] diasSemana = {
                "D",
                "L",
                "M",
                "X",
                "J",
                "V",
                "S"
        };

        XAxis xAxis =
                barChart.getXAxis();

        xAxis.setValueFormatter(
                new IndexAxisValueFormatter(
                        diasSemana
                )
        );

        xAxis.setGranularity(1f);

        xAxis.setPosition(
                XAxis.XAxisPosition.BOTTOM
        );

        xAxis.setDrawGridLines(false);

        // ====================================
        // 🔥 LIMPIEZA VISUAL
        // ====================================

        barChart.getDescription().setEnabled(false);

        barChart.getLegend().setEnabled(false);

        barChart.setDrawGridBackground(false);

        barChart.setBackgroundColor(
                Color.TRANSPARENT
        );

        // 🔥 QUITAR EJE DERECHO

        barChart.getAxisRight().setEnabled(false);

        // 🔥 EJE IZQUIERDO

        barChart.getAxisLeft().setDrawGridLines(false);

        barChart.getAxisLeft().setTextColor(
                Color.parseColor("#374151")
        );

        barChart.getAxisLeft().setTextSize(10f);

        barChart.getAxisLeft().setGranularity(1f);

        // 🔥 EJE X

        barChart.getXAxis().setTextColor(
                Color.parseColor("#374151")
        );

        barChart.getXAxis().setTextSize(12f);

        // 🔥 INTERACCIONES

        barChart.setScaleEnabled(false);

        barChart.setPinchZoom(false);

        // 🔥 ESPACIO EXTRA

        barChart.setExtraBottomOffset(10f);

        // 🔥 ANIMACIÓN

        barChart.animateY(1800);

        barChart.invalidate();
    }
}