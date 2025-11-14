package com.example.agenda_silarac.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;

public class TaskRepository {

    private TaskDao mTaskDao;
    private LiveData<List<Estado>> mAllEstados;

    public TaskRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        mTaskDao = db.taskDao();
        mAllEstados = mTaskDao.getAllEstados();
    }

    // LiveData de todos los estados
    public LiveData<List<Estado>> getAllEstados() {
        return mAllEstados;
    }

    // Obtener Tareas por ID de estado
    public LiveData<List<TareaConEstado>> getTareasPorEstado(int statusId) {
        return mTaskDao.getTareasPorEstado(statusId);
    }

    // Insertar Tarea (Requisito a)
    public void insertTarea(Tarea tarea) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mTaskDao.insertTarea(tarea);
        });
    }

    // Actualizar Tarea (Requisito b)
    public void updateTarea(Tarea tarea) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mTaskDao.updateTarea(tarea);
        });
    }

    // ==============================================
    // NUEVO: Método para borrar una tarea
    // ==============================================
    public void deleteTarea(Tarea tarea) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mTaskDao.deleteTarea(tarea);
        });
    }

    // Obtener un estado por nombre (para el diálogo de añadir tarea)
    public void getEstadoPorNombre(String nombre, final OnEstadoFoundListener listener) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Estado estado = mTaskDao.getEstadoPorNombre(nombre);
            // Devolvemos el resultado
            listener.onEstadoFound(estado);
        });
    }

    // Interfaz de Callback para el método asíncrono
    public interface OnEstadoFoundListener {
        void onEstadoFound(Estado estado);
    }
}