package com.example.agenda_silarac.data;

import androidx.room.Embedded;
import androidx.room.Relation;

/**
 * POJO (Plain Old Java Object) para vincular Tareas con su Estado.
 * Room usará esto para las consultas que unen las dos tablas.
 */
public class TareaConEstado {

    @Embedded
    public Tarea tarea;

    @Relation(
            parentColumn = "estadoFkId",
            entityColumn = "estadoId"
    )
    public Estado estado;
}