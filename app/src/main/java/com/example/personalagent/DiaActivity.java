package com.example.personalagent;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class DiaActivity extends AppCompatActivity {

    private ArrayList<Tarea> todasLasTareas;

    private ArrayList<Tarea> tareasDelDia;

    private TareaAdapter adapter;

    private SharedPreferences prefs;

    private Gson gson;

    // 🔥 SQLITE
    private DatabaseHelper databaseHelper;

    private String fecha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dia);

        TextView txtFecha =
                findViewById(R.id.txtFecha);

        EditText input =
                findViewById(R.id.inputTarea);

        Button btn =
                findViewById(R.id.btnAgregar);

        ListView lista =
                findViewById(R.id.listaTareas);

        gson = new Gson();

        prefs =
                getSharedPreferences(
                        "tareas",
                        MODE_PRIVATE
                );

        // 🔥 SQLITE
        databaseHelper =
                new DatabaseHelper(this);

        fecha =
                getIntent().getStringExtra("fecha");

        if (fecha == null) {

            fecha = "Sin fecha";
        }

        txtFecha.setText("Día: " + fecha);

        todasLasTareas =
                cargarTareas();

        tareasDelDia =
                filtrarPorFecha(fecha);

        adapter = new TareaAdapter(
                this,
                tareasDelDia,
                new TareaAdapter.OnTareaChangeListener() {

                    @Override
                    public void onTareaActualizada(
                            Tarea tarea,
                            boolean completada
                    ) {

                        // 🔥 SQLITE
                        databaseHelper.actualizarEstadoTarea(
                                tarea.getId(),
                                completada
                        );

                        Toast.makeText(
                                DiaActivity.this,
                                "Estado actualizado",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onTareaEliminada(Tarea tarea) {

                        confirmarEliminacion(tarea);
                    }
                }
        );

        lista.setAdapter(adapter);

        // 🔥 AÑADIR TAREA
        btn.setOnClickListener(v -> {

            String texto =
                    input.getText()
                            .toString()
                            .trim();

            // 🔥 VALIDACIÓN
            if (texto.length() < 3) {

                Toast.makeText(
                        this,
                        "La tarea es demasiado corta",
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

            if (email != null) {

                int usuarioId =
                        databaseHelper.obtenerIdUsuario(email);

                boolean insertada =
                        databaseHelper.insertarTarea(
                                usuarioId,
                                texto,
                                "",
                                fecha
                        );

                if (insertada) {

                    todasLasTareas =
                            cargarTareas();

                    tareasDelDia =
                            filtrarPorFecha(fecha);

                    adapter.clear();

                    adapter.addAll(tareasDelDia);

                    adapter.notifyDataSetChanged();

                    input.setText("");

                    Toast.makeText(
                            this,
                            "Tarea añadida",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });
    }

    // 🔥 CONFIRMAR ELIMINACIÓN
    private void confirmarEliminacion(Tarea tarea) {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar tarea")
                .setMessage("¿Seguro que quieres eliminarla?")
                .setPositiveButton(
                        "Sí",
                        (dialog, which) ->
                                eliminarTarea(tarea)
                )
                .setNegativeButton("No", null)
                .show();
    }

    // 🔥 ELIMINAR TAREA
    private void eliminarTarea(Tarea tarea) {

        int idEliminar = tarea.getId();

        // 🔥 SQLITE
        databaseHelper.eliminarTarea(idEliminar);

        for (int i = todasLasTareas.size() - 1; i >= 0; i--) {

            if (todasLasTareas.get(i).getId() == idEliminar) {

                todasLasTareas.remove(i);

                break;
            }
        }

        for (int i = tareasDelDia.size() - 1; i >= 0; i--) {

            if (tareasDelDia.get(i).getId() == idEliminar) {

                tareasDelDia.remove(i);

                break;
            }
        }

        adapter.notifyDataSetChanged();

        Toast.makeText(
                this,
                "Tarea eliminada",
                Toast.LENGTH_SHORT
        ).show();
    }

    // 🔥 FILTRAR POR FECHA
    private ArrayList<Tarea> filtrarPorFecha(String fecha) {

        ArrayList<Tarea> lista =
                new ArrayList<>();

        for (Tarea t : todasLasTareas) {

            if (t.getFecha() != null
                    && t.getFecha().equals(fecha)) {

                lista.add(t);
            }
        }

        return lista;
    }

    // 🔥 GUARDAR TAREAS
    // YA CASI NO SE USA
    private void guardarTareas() {

        SharedPreferences.Editor editor =
                prefs.edit();

        editor.putString(
                "lista",
                gson.toJson(todasLasTareas)
        );

        editor.apply();
    }

    // 🔥 CARGAR DESDE SQLITE
    private ArrayList<Tarea> cargarTareas() {

        ArrayList<Tarea> lista =
                new ArrayList<>();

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

            return lista;
        }

        int usuarioId =
                databaseHelper.obtenerIdUsuario(email);

        Cursor cursor =
                databaseHelper.obtenerTareasUsuario(usuarioId);

        if (cursor.moveToFirst()) {

            do {

                int id =
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")
                        );

                String titulo =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("titulo")
                        );
                String descripcion =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("descripcion")
                        );

                String fecha =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("fecha")
                        );

                int completadaInt =
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("completada")
                        );

                boolean completada =
                        completadaInt == 1;

                Tarea tarea =
                        new Tarea(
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