package com.example.personalagent;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.database.Cursor;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;

public class TareasActivity extends AppCompatActivity {

    private TextView txtProgreso, txtRacha;

    private ArrayList<Tarea> todasLasTareas;

    private SharedPreferences prefs;
    private Gson gson;

    private MaterialCalendarView calendar;

    // 🔥 NUEVO
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tareas);

        txtProgreso = findViewById(R.id.txtProgreso);
        txtRacha = findViewById(R.id.txtRacha);
        calendar = findViewById(R.id.calendarView);

        gson = new Gson();
        prefs = getSharedPreferences("tareas", MODE_PRIVATE);

        // 🔥 INICIALIZAR SQLITE
        databaseHelper = new DatabaseHelper(this);

        todasLasTareas = cargarTareas();

        actualizarProgresoHoy();
        actualizarRacha();
        pintarDias();

        calendar.setOnDateChangedListener((widget, date, selected) -> {

            String fecha = String.format(
                    Locale.getDefault(),
                    "%04d-%02d-%02d",
                    date.getYear(),
                    date.getMonth(),
                    date.getDay()
            );

            Intent intent = new Intent(
                    TareasActivity.this,
                    DiaActivity.class
            );

            intent.putExtra("fecha", fecha);

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        todasLasTareas = cargarTareas();

        actualizarProgresoHoy();
        actualizarRacha();
        pintarDias();
    }

    private void actualizarProgresoHoy() {

        String hoy = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        int total = 0;
        int hechas = 0;

        for (Tarea t : todasLasTareas) {

            if (t.getFecha() != null &&
                    t.getFecha().equals(hoy)) {

                total++;

                if (t.isCompletada()) {
                    hechas++;
                }
            }
        }

        if (total == 0) {

            txtProgreso.setText("Hoy: 0%");

        } else {

            int porcentaje =
                    (int) ((hechas * 100.0f) / total);

            txtProgreso.setText(
                    "Hoy: " + porcentaje + "%"
            );
        }
    }

    private void actualizarRacha() {

        HashMap<String, Boolean> dias =
                new HashMap<>();

        for (Tarea t : todasLasTareas) {

            if (t.getFecha() == null) continue;

            if (!dias.containsKey(t.getFecha())) {

                dias.put(t.getFecha(), true);
            }

            if (!t.isCompletada()) {

                dias.put(t.getFecha(), false);
            }
        }

        int racha = 0;

        Calendar cal = Calendar.getInstance();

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

            cal.add(Calendar.DAY_OF_YEAR, -1);
        }

        txtRacha.setText("🔥 Racha: " + racha);
    }

    private void pintarDias() {

        HashSet<CalendarDay> verde =
                new HashSet<>();

        HashSet<CalendarDay> rojo =
                new HashSet<>();

        HashSet<CalendarDay> amarillo =
                new HashSet<>();

        HashMap<String, ArrayList<Tarea>> mapa =
                new HashMap<>();

        for (Tarea t : todasLasTareas) {

            if (t.getFecha() == null) continue;

            if (!mapa.containsKey(t.getFecha())) {

                mapa.put(
                        t.getFecha(),
                        new ArrayList<>()
                );
            }

            mapa.get(t.getFecha()).add(t);
        }

        for (String fecha : mapa.keySet()) {

            ArrayList<Tarea> lista =
                    mapa.get(fecha);

            if (lista == null ||
                    lista.size() == 0) {

                continue;
            }

            int hechas = 0;

            for (Tarea t : lista) {

                if (t.isCompletada()) {
                    hechas++;
                }
            }

            int total = lista.size();

            String[] partes = fecha.split("-");

            int y = Integer.parseInt(partes[0]);
            int m = Integer.parseInt(partes[1]);
            int d = Integer.parseInt(partes[2]);

            CalendarDay dia =
                    CalendarDay.from(y, m, d);

            if (hechas == 0) {

                rojo.add(dia);

            } else if (hechas == total) {

                verde.add(dia);

            } else {

                amarillo.add(dia);
            }
        }

        calendar.removeDecorators();

        calendar.addDecorator(
                new DiaDecorator(
                        verde,
                        0xFF4CAF50
                )
        );

        calendar.addDecorator(
                new DiaDecorator(
                        rojo,
                        0xFFF44336
                )
        );

        calendar.addDecorator(
                new DiaDecorator(
                        amarillo,
                        0xFFFFC107
                )
        );
    }

    // 🔥 TODAVÍA USA GSON
    // NO LO QUITAMOS AÚN
    // SOLO PREPARAMOS SQLITE

    private ArrayList<Tarea> cargarTareas() {

        ArrayList<Tarea> lista = new ArrayList<>();

        SharedPreferences userPrefs =
                getSharedPreferences("UserPrefs", MODE_PRIVATE);

        String email =
                userPrefs.getString("email", null);

        if (email == null) {
            return lista;
        }

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        Cursor cursor =
                databaseHelper.obtenerTareasUsuario(usuarioId);

        if (cursor.moveToFirst()) {

            do {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String titulo = cursor.getString(
                        cursor.getColumnIndexOrThrow("titulo"));
                String descripcion =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("descripcion")
                        );

                String fecha = cursor.getString(
                        cursor.getColumnIndexOrThrow("fecha"));

                int completadaInt = cursor.getInt(
                        cursor.getColumnIndexOrThrow("completada"));

                boolean completada =
                        completadaInt == 1;

                Tarea tarea = new Tarea(
                        id,
                        titulo,
                        descripcion,
                        completada,
                        fecha
                );

                lista.add(tarea);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return lista;
    }
}
