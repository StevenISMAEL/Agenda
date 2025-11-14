package com.example.agenda_silarac.data;

import androidx.room.Embedded;
import androidx.room.Relation;


public class TareaConEstado {

    @Embedded
    public Tarea tarea;

    @Relation(
            parentColumn = "estadoFkId",
            entityColumn = "estadoId"
    )
    public Estado estado;
}