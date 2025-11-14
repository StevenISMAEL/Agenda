package com.example.agenda_silarac.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// Requisito a) y d) Tabla de tareas
@Entity(
        tableName = "tareas",
        indices = {@Index(value = {"estadoFkId"})}, // Índice para la llave foránea
        foreignKeys = @ForeignKey(
                entity = Estado.class,
                parentColumns = "estadoId",
                childColumns = "estadoFkId",
                onDelete = ForeignKey.CASCADE
        )
)
public class Tarea {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String fecha;
    public String titulo;
    public String descripcion;
    public String lugar;
    public int estadoFkId; // Llave foránea que apunta a Estado.estadoId

    // Constructor
    public Tarea(String fecha, String titulo, String descripcion, String lugar, int estadoFkId) {
        this.fecha = fecha;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.estadoFkId = estadoFkId;
    }
}