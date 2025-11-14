package com.example.agenda_silarac.ui;

import android.content.DialogInterface; // Importar
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agenda_silarac.R;
import com.example.agenda_silarac.data.Estado;
import com.example.agenda_silarac.data.Tarea;
import com.example.agenda_silarac.data.TareaConEstado;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

// ==============================================
// MODIFICADO: Ahora implementa OnDeleteClickListener también
// ==============================================
public class MainActivity extends AppCompatActivity implements
        TaskListAdapter.OnStatusChangedListener,
        TaskListAdapter.OnDetailsClickListener,
        TaskListAdapter.OnDeleteClickListener { // Añadido

    private TaskViewModel mTaskViewModel;
    private TaskListAdapter mAdapter;
    private TabLayout mTabLayout;
    private List<Estado> mEstadosList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("Gestor de Tareas");

        // 2. Configurar RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recycler_view_tasks);
        // ==============================================
        // MODIFICADO: Pasar 'this' para los tres listeners
        // ==============================================
        mAdapter = new TaskListAdapter(this, this, this, this);
        recyclerView.setAdapter(mAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 3. Configurar ViewModel
        mTaskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        // 4. Configurar Tabs
        mTabLayout = findViewById(R.id.tabs);
        setupTabs();

        // 5. Configurar Observadores
        mTaskViewModel.getAllEstados().observe(this, estados -> {
            mEstadosList = estados;
            mAdapter.setEstados(estados);
            updateTabs();
        });

        mTaskViewModel.getFilteredTasks().observe(this, tareas -> {
            mAdapter.setTasks(tareas);
        });

        // 6. Configurar Floating Action Button (FAB)
        FloatingActionButton fab = findViewById(R.id.fab_add_task);
        fab.setOnClickListener(view -> {
            showAddTaskDialog();
        });
    }

    // --- Configuración de Pestañas (Tabs) ---
    private void setupTabs() {
        mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Estado estadoSeleccionado = (Estado) tab.getTag();
                if (estadoSeleccionado != null) {
                    mTaskViewModel.setStatusFilter(estadoSeleccionado.estadoId);
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // --- Actualiza las pestañas ---
    private void updateTabs() {
        mTabLayout.removeAllTabs();
        if (mEstadosList == null || mEstadosList.isEmpty()) return;

        for (Estado estado : mEstadosList) {
            TabLayout.Tab tab = mTabLayout.newTab().setText(estado.nombre);
            tab.setTag(estado);
            mTabLayout.addTab(tab);
        }

        if (mTabLayout.getTabCount() > 0 && mTabLayout.getSelectedTabPosition() == -1) {
            mTabLayout.getTabAt(0).select();
        }
    }

    // --- (Requisito a) Diálogo para Añadir Tarea ---
    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Registrar Nueva Tarea");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        builder.setView(view);

        final EditText inputTitulo = view.findViewById(R.id.edit_text_titulo);
        final EditText inputDesc = view.findViewById(R.id.edit_text_descripcion);
        final EditText inputFecha = view.findViewById(R.id.edit_text_fecha);
        final EditText inputLugar = view.findViewById(R.id.edit_text_lugar);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String titulo = inputTitulo.getText().toString();
            String desc = inputDesc.getText().toString();
            String fecha = inputFecha.getText().toString();
            String lugar = inputLugar.getText().toString();

            if (TextUtils.isEmpty(titulo) || TextUtils.isEmpty(desc)) {
                Toast.makeText(this, "Título y descripción son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            mTaskViewModel.getEstadoPendiente(estado -> {
                if (estado != null) {
                    runOnUiThread(() -> {
                        mTaskViewModel.addTarea(titulo, desc, fecha, lugar, estado.estadoId);
                        Toast.makeText(this, "Tarea guardada", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Error: No se encontró estado 'Pendiente'", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // --- (Requisito b) Implementación del listener del Adapter para cambio de estado ---
    @Override
    public void onStatusChange(TareaConEstado tareaConEstado, int newStatusId) {
        Tarea tarea = tareaConEstado.tarea;
        mTaskViewModel.changeTaskStatus(tarea, newStatusId);
    }

    // --- Implementación del listener del Adapter para ver detalles ---
    @Override
    public void onDetailsClick(TareaConEstado tareaConEstado) {
        showTaskDetailsDialog(tareaConEstado);
    }

    // --- Diálogo para Mostrar Detalles de Tarea ---
    private void showTaskDetailsDialog(TareaConEstado tareaConEstado) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Detalles de la Tarea");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_task_details, null);
        builder.setView(view);

        TextView detailTitle = view.findViewById(R.id.text_detail_title);
        TextView detailDescription = view.findViewById(R.id.text_detail_description);
        TextView detailDate = view.findViewById(R.id.text_detail_date);
        TextView detailPlace = view.findViewById(R.id.text_detail_place);
        TextView detailStatus = view.findViewById(R.id.text_detail_status);

        detailTitle.setText(tareaConEstado.tarea.titulo);
        detailDescription.setText(tareaConEstado.tarea.descripcion);
        detailDate.setText("Fecha: " + tareaConEstado.tarea.fecha);
        detailPlace.setText("Lugar: " + tareaConEstado.tarea.lugar);
        detailStatus.setText("Estado: " + tareaConEstado.estado.nombre);

        builder.setPositiveButton("Cerrar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // ==============================================
    // NUEVO: Implementación del listener del Adapter para borrar
    // ==============================================
    @Override
    public void onDeleteClick(TareaConEstado tareaConEstado) {
        showConfirmDeleteDialog(tareaConEstado);
    }

    // ==============================================
    // NUEVO: Diálogo de Confirmación de Borrado
    // ==============================================
    private void showConfirmDeleteDialog(TareaConEstado tareaConEstado) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmar Borrado");
        builder.setMessage("¿Estás seguro de que quieres borrar esta tarea?\n\n\"" + tareaConEstado.tarea.titulo + "\"");

        // Botón "Borrar" (Positivo)
        builder.setPositiveButton("Borrar", (dialog, which) -> {
            // Llama al ViewModel para borrar la tarea
            mTaskViewModel.deleteTarea(tareaConEstado.tarea);
            Toast.makeText(this, "Tarea borrada", Toast.LENGTH_SHORT).show();
        });

        // Botón "Cancelar" (Negativo)
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());

        builder.show();
    }
}