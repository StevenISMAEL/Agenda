package com.example.agenda_silarac.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete; // Importar Delete
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao { // Nota: Esta es una INTERFAZ, no una clase

    // --- Operaciones de Tarea ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTarea(Tarea tarea);

    @Update
    void updateTarea(Tarea tarea);

    // ==============================================
    // NUEVO: Método para borrar una tarea
    // ==============================================
    @Delete
    void deleteTarea(Tarea tarea);

    // --- Operaciones de Estado ---
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertEstado(Estado estado);

    @Query("SELECT * FROM estados ORDER BY estadoId ASC")
    LiveData<List<Estado>> getAllEstados();

    @Query("SELECT * FROM estados WHERE nombre = :nombre LIMIT 1")
    Estado getEstadoPorNombre(String nombre); // Versión síncrona para el callback de la BD

    // --- Consultas Combinadas (Requisito c) ---
    @Transaction
    @Query("SELECT * FROM tareas WHERE estadoFkId = :statusId")
    LiveData<List<TareaConEstado>> getTareasPorEstado(int statusId);
}