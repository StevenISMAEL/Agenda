package com.example.agenda_silarac.data;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// Requisito d) Tabla de estados
@Entity(
        tableName = "estados",
        indices = {@Index(value = {"nombre"}, unique = true)} // Asegura que "Pendiente" etc. sean únicos
)
public class Estado {

    @PrimaryKey(autoGenerate = true)
    public int estadoId;

    public String nombre; // "Pendiente", "En Ejecución", "Realizado"

    // Constructor
    public Estado(String nombre) {
        this.nombre = nombre;
    }
}