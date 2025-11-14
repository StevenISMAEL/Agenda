package com.example.agenda_silarac.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Estado.class, Tarea.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract TaskDao taskDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "task_database")
                            .addCallback(sRoomDatabaseCallback) // Pre-carga estados
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * --- CALLBACK PARA PRE-CARGAR ESTADOS ---
     * Inserta los 3 estados la primera vez que se crea la BD.
     */
    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);

            databaseWriteExecutor.execute(() -> {
                // Pre-cargamos los estados en un hilo de fondo
                TaskDao dao = INSTANCE.taskDao();
                dao.insertEstado(new Estado("Pendiente"));
                dao.insertEstado(new Estado("En Ejecución"));
                dao.insertEstado(new Estado("Realizado"));
            });
        }
    };
}