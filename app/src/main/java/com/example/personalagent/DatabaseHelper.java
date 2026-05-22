package com.example.personalagent;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME =
            "personal_agent.db";

    // 🔥 SUBIMOS VERSIÓN
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {

        super(
                context,
                DATABASE_NAME,
                null,
                DATABASE_VERSION
        );
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {

        super.onConfigure(db);

        // 🔥 ACTIVAR CLAVES FORÁNEAS
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // =========================
        // 🔥 TABLA USUARIOS
        // =========================

        db.execSQL(
                "CREATE TABLE usuarios (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nombre TEXT NOT NULL, " +
                        "email TEXT NOT NULL UNIQUE, " +
                        "password TEXT NOT NULL)"
        );

        // =========================
        // 🔥 TABLA TAREAS
        // =========================

        db.execSQL(
                "CREATE TABLE tareas (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "usuario_id INTEGER NOT NULL, " +
                        "titulo TEXT NOT NULL, " +
                        "descripcion TEXT, " +
                        "fecha TEXT NOT NULL, " +
                        "completada INTEGER DEFAULT 0, " +
                        "FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE)"
        );

        // =========================
        // 🔥 TABLA ENTRENAMIENTOS
        // =========================

        db.execSQL(
                "CREATE TABLE entrenamientos (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "usuario_id INTEGER NOT NULL, " +
                        "tipo TEXT NOT NULL, " +
                        "duracion INTEGER, " +
                        "fecha TEXT NOT NULL, " +
                        "FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE)"
        );

        // =========================
        // 🔥 TABLA SUEÑO
        // =========================

        db.execSQL(
                "CREATE TABLE sueno (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "usuario_id INTEGER NOT NULL, " +
                        "horas REAL NOT NULL, " +
                        "calidad TEXT NOT NULL, " +
                        "fecha TEXT NOT NULL, " +
                        "FOREIGN KEY(usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS sueno");

        db.execSQL("DROP TABLE IF EXISTS entrenamientos");

        db.execSQL("DROP TABLE IF EXISTS tareas");

        db.execSQL("DROP TABLE IF EXISTS usuarios");

        onCreate(db);
    }

    // =========================
    // 🔥 REGISTRAR USUARIO
    // =========================

    public boolean registrarUsuario(String nombre,
                                    String email,
                                    String password) {

        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("nombre", nombre);

        values.put("email", email);

        values.put("password", password);

        long result =
                db.insert(
                        "usuarios",
                        null,
                        values
                );

        return result != -1;
    }

    // =========================
    // 🔥 LOGIN USUARIO
    // =========================

    public boolean loginUsuario(String email,
                                String password) {

        SQLiteDatabase db =
                this.getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT * FROM usuarios WHERE email=? AND password=?",
                        new String[]{
                                email,
                                password
                        }
                );

        boolean existe =
                cursor.getCount() > 0;

        cursor.close();

        return existe;
    }

    // =========================
    // 🔥 OBTENER ID USUARIO
    // =========================

    public int obtenerIdUsuario(String email) {

        SQLiteDatabase db =
                this.getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT id FROM usuarios WHERE email=?",
                        new String[]{email}
                );

        if (cursor.moveToFirst()) {

            int id = cursor.getInt(0);

            cursor.close();

            return id;
        }

        cursor.close();

        return -1;
    }

    // =========================
    // 🔥 INSERTAR TAREA
    // =========================

    public boolean insertarTarea(int usuarioId,
                                 String titulo,
                                 String descripcion,
                                 String fecha) {

        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("usuario_id", usuarioId);

        values.put("titulo", titulo);

        values.put("descripcion", descripcion);

        values.put("fecha", fecha);

        values.put("completada", 0);

        long result =
                db.insert(
                        "tareas",
                        null,
                        values
                );

        return result != -1;
    }

    // =========================
    // 🔥 OBTENER TAREAS
    // =========================

    public Cursor obtenerTareasUsuario(int usuarioId) {

        SQLiteDatabase db =
                this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM tareas WHERE usuario_id=?",
                new String[]{
                        String.valueOf(usuarioId)
                }
        );
    }

    // =========================
    // 🔥 ACTUALIZAR TAREA
    // =========================

    public void actualizarEstadoTarea(int tareaId,
                                      boolean completada) {

        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                "completada",
                completada ? 1 : 0
        );

        db.update(
                "tareas",
                values,
                "id=?",
                new String[]{
                        String.valueOf(tareaId)
                }
        );
    }

    // =========================
    // 🔥 ELIMINAR TAREA
    // =========================

    public void eliminarTarea(int tareaId) {

        SQLiteDatabase db =
                this.getWritableDatabase();

        db.delete(
                "tareas",
                "id=?",
                new String[]{
                        String.valueOf(tareaId)
                }
        );
    }

    // =========================
    // 🔥 GUARDAR SUEÑO
    // =========================

    public boolean insertarSueno(int usuarioId,
                                 double horas,
                                 String calidad,
                                 String fecha) {

        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("usuario_id", usuarioId);

        values.put("horas", horas);

        values.put("calidad", calidad);

        values.put("fecha", fecha);

        long result =
                db.insert(
                        "sueno",
                        null,
                        values
                );

        return result != -1;
    }

    // =========================
    // 🔥 OBTENER ÚLTIMO SUEÑO
    // =========================

    public Cursor obtenerUltimoSueno(int usuarioId) {

        SQLiteDatabase db =
                this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM sueno " +
                        "WHERE usuario_id=? " +
                        "ORDER BY id DESC LIMIT 1",
                new String[]{
                        String.valueOf(usuarioId)
                }
        );
    }
}