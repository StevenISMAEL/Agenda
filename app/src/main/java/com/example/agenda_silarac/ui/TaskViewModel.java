package com.example.agenda_silarac.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.agenda_silarac.data.Estado;
import com.example.agenda_silarac.data.TaskRepository;
import com.example.agenda_silarac.data.Tarea;
import com.example.agenda_silarac.data.TareaConEstado;

import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private TaskRepository mRepository;
    private LiveData<List<Estado>> mAllEstados;

    // (Requisito c) Filtro para las tareas
    private MutableLiveData<Integer> mStatusFilterId = new MutableLiveData<>();

    // Usamos Transformations.switchMap para que mFilteredTasks reaccione
    private LiveData<List<TareaConEstado>> mFilteredTasks;


    public TaskViewModel(@NonNull Application application) {
        super(application);
        mRepository = new TaskRepository(application);
        mAllEstados = mRepository.getAllEstados();

        // Cuando mStatusFilterId cambia, se llama a getTareasPorEstado
        mFilteredTasks = Transformations.switchMap(mStatusFilterId, statusId -> {
            return mRepository.getTareasPorEstado(statusId);
        });
    }

    // --- GETTERS (La UI observa estos) ---

    public LiveData<List<Estado>> getAllEstados() {
        return mAllEstados;
    }

    public LiveData<List<TareaConEstado>> getFilteredTasks() {
        return mFilteredTasks;
    }

    // --- ACCIONES (La UI llama a estos) ---

    /**
     * (Requisito c) Actualiza el filtro.
     */
    public void setStatusFilter(int statusId) {
        mStatusFilterId.setValue(statusId);
    }

    /**
     * (Requisito a) Registra una nueva tarea
     */
    public void addTarea(String titulo, String desc, String fecha, String lugar, int estadoId) {
        Tarea newTarea = new Tarea(fecha, titulo, desc, lugar, estadoId);
        mRepository.insertTarea(newTarea);
    }

    /**
     * (Requisito b) Cambia el estado de una tarea existente
     */
    public void changeTaskStatus(Tarea tarea, int newStatusId) {
        tarea.estadoFkId = newStatusId; // Modifica el objeto
        mRepository.updateTarea(tarea); // Lo manda a actualizar
    }

    // ==============================================
    // NUEVO: Método para borrar una tarea
    // ==============================================
    public void deleteTarea(Tarea tarea) {
        mRepository.deleteTarea(tarea);
    }

    /**
     * Busca el estado "Pendiente" para asignarlo a nuevas tareas.
     */
    public void getEstadoPendiente(TaskRepository.OnEstadoFoundListener listener) {
        mRepository.getEstadoPorNombre("Pendiente", listener);
    }
}