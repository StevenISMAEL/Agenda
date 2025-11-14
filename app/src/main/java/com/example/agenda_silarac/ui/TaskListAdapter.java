package com.example.agenda_silarac.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agenda_silarac.R;
import com.example.agenda_silarac.data.Estado;
import com.example.agenda_silarac.data.TareaConEstado;

import java.util.ArrayList;
import java.util.List;

public class TaskListAdapter extends RecyclerView.Adapter<TaskListAdapter.TaskViewHolder> {

    // --- Interfaces de Listeners ---
    public interface OnStatusChangedListener {
        void onStatusChange(TareaConEstado tareaConEstado, int newStatusId);
    }

    public interface OnDetailsClickListener {
        void onDetailsClick(TareaConEstado tareaConEstado);
    }

    // ==============================================
    // NUEVO: Interfaz para el botón de borrar
    // ==============================================
    public interface OnDeleteClickListener {
        void onDeleteClick(TareaConEstado tareaConEstado);
    }

    private final LayoutInflater mInflater;
    private final Context mContext;
    private final OnStatusChangedListener mStatusListener;
    private final OnDetailsClickListener mDetailsListener;
    private final OnDeleteClickListener mDeleteListener; // NUEVO: Listener para borrar

    private List<TareaConEstado> mTasks = new ArrayList<>();
    private List<Estado> mEstados = new ArrayList<>();
    private List<String> mEstadoNombres = new ArrayList<>();
    private final ArrayAdapter<String> mSpinnerAdapter;

    private boolean mIsBinding = false;

    // ==============================================
    // CONSTRUCTOR MODIFICADO: Ahora recibe los tres listeners
    // ==============================================
    public TaskListAdapter(Context context,
                           OnStatusChangedListener statusListener,
                           OnDetailsClickListener detailsListener,
                           OnDeleteClickListener deleteListener) { // Añadido
        mInflater = LayoutInflater.from(context);
        mContext = context;
        mStatusListener = statusListener;
        mDetailsListener = detailsListener;
        mDeleteListener = deleteListener; // Inicializar nuevo listener

        mSpinnerAdapter = new ArrayAdapter<>(mContext, android.R.layout.simple_spinner_item, mEstadoNombres);
        mSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = mInflater.inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        if (mTasks != null) {
            TareaConEstado current = mTasks.get(position);
            holder.bind(current);
        }
    }

    @Override
    public int getItemCount() {
        return mTasks.size();
    }

    public void setTasks(List<TareaConEstado> tasks) {
        mTasks = tasks;
        notifyDataSetChanged();
    }

    public void setEstados(List<Estado> estados) {
        mEstados = estados;
        mEstadoNombres.clear();
        for (Estado e : estados) {
            mEstadoNombres.add(e.nombre);
        }
        mSpinnerAdapter.notifyDataSetChanged();
        notifyDataSetChanged();
    }

    // --- ViewHolder ---
    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final TextView itemTitulo;
        private final TextView itemDesc;
        private final TextView itemLugar;
        private final TextView itemFecha;
        private final Spinner itemSpinnerEstado;
        private final Button itemBtnDetails;
        private final Button itemBtnDelete; // NUEVO: Botón de borrar

        public TaskViewHolder(View itemView) {
            super(itemView);
            itemTitulo = itemView.findViewById(R.id.text_view_title);
            itemDesc = itemView.findViewById(R.id.text_view_description);
            itemLugar = itemView.findViewById(R.id.text_view_lugar);
            itemFecha = itemView.findViewById(R.id.text_view_fecha);
            itemSpinnerEstado = itemView.findViewById(R.id.spinner_change_status);
            itemBtnDetails = itemView.findViewById(R.id.button_view_details);
            itemBtnDelete = itemView.findViewById(R.id.button_delete_task); // NUEVO: Inicializar el botón

            itemSpinnerEstado.setAdapter(mSpinnerAdapter);
        }

        public void bind(final TareaConEstado tareaConEstado) {
            // Asigna datos a los TextViews
            itemTitulo.setText(tareaConEstado.tarea.titulo);
            itemDesc.setText(tareaConEstado.tarea.descripcion);
            itemLugar.setText("Lugar: " + tareaConEstado.tarea.lugar);
            itemFecha.setText("Fecha: " + tareaConEstado.tarea.fecha);

            // --- Lógica del Spinner (Requisito b) ---
            int currentStatusPos = -1;
            for (int i = 0; i < mEstados.size(); i++) {
                if (mEstados.get(i).estadoId == tareaConEstado.estado.estadoId) {
                    currentStatusPos = i;
                    break;
                }
            }

            mIsBinding = true;
            if (currentStatusPos != -1) {
                itemSpinnerEstado.setSelection(currentStatusPos);
            }
            mIsBinding = false;

            itemSpinnerEstado.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    if (mIsBinding) {
                        return;
                    }
                    Estado estadoSeleccionado = mEstados.get(pos);
                    if (estadoSeleccionado.estadoId != tareaConEstado.estado.estadoId) {
                        mStatusListener.onStatusChange(tareaConEstado, estadoSeleccionado.estadoId);
                    }
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });

            // --- Listener para "Ver Detalles" ---
            itemBtnDetails.setOnClickListener(v -> {
                if (mDetailsListener != null) {
                    mDetailsListener.onDetailsClick(tareaConEstado);
                }
            });

            // ==============================================
            // NUEVO: Listener para el botón de "Borrar"
            // ==============================================
            itemBtnDelete.setOnClickListener(v -> {
                if (mDeleteListener != null) {
                    mDeleteListener.onDeleteClick(tareaConEstado);
                }
            });
        }
    }
}