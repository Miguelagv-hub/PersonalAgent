package com.example.personalagent;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.ArrayList;

public class TareaAdapter extends ArrayAdapter<Tarea> {

    public interface OnTareaChangeListener {

        void onTareaActualizada(
                Tarea tarea,
                boolean completada
        );

        void onTareaEliminada(Tarea tarea);
    }

    private OnTareaChangeListener listener;

    public TareaAdapter(Context context,
                        ArrayList<Tarea> tareas,
                        OnTareaChangeListener listener) {

        super(context, 0, tareas);

        this.listener = listener;
    }

    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        if (convertView == null) {

            convertView =
                    LayoutInflater.from(getContext())
                            .inflate(
                                    R.layout.item_tarea,
                                    parent,
                                    false
                            );
        }

        Tarea tarea = getItem(position);

        TextView texto =
                convertView.findViewById(R.id.textTarea);

        TextView textDescripcion =
                convertView.findViewById(R.id.textDescripcion);

        CheckBox check =
                convertView.findViewById(R.id.checkTarea);

        ImageView btnEliminar =
                convertView.findViewById(R.id.btnEliminar);

        ImageView imgExpandir =
                convertView.findViewById(R.id.imgExpandir);

        texto.setText(tarea.getTexto());

        // =====================================
        // 🔥 DESCRIPCIÓN DESPLEGABLE
        // =====================================

        String descripcion =
                tarea.getDescripcion();

        if (descripcion != null
                && !descripcion.isEmpty()) {

            imgExpandir.setVisibility(View.VISIBLE);

            textDescripcion.setText(descripcion);

            textDescripcion.setVisibility(View.GONE);

            imgExpandir.setRotation(0);

            imgExpandir.setOnClickListener(v -> {

                if (textDescripcion.getVisibility()
                        == View.GONE) {

                    textDescripcion.setVisibility(
                            View.VISIBLE
                    );

                    imgExpandir.animate()
                            .rotation(180)
                            .setDuration(200);

                } else {

                    textDescripcion.setVisibility(
                            View.GONE
                    );

                    imgExpandir.animate()
                            .rotation(0)
                            .setDuration(200);
                }
            });

        } else {

            imgExpandir.setVisibility(View.GONE);

            textDescripcion.setVisibility(View.GONE);
        }

        check.setOnCheckedChangeListener(null);

        check.setChecked(tarea.isCompletada());

        // =====================================
        // 🔥 TEXTO TACHADO
        // =====================================

        if (tarea.isCompletada()) {

            texto.setPaintFlags(
                    texto.getPaintFlags()
                            | Paint.STRIKE_THRU_TEXT_FLAG
            );

        } else {

            texto.setPaintFlags(
                    texto.getPaintFlags()
                            & ~Paint.STRIKE_THRU_TEXT_FLAG
            );
        }

        // =====================================
        // 🔥 CHECKBOX
        // =====================================

        check.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    tarea.setCompletada(isChecked);

                    notifyDataSetChanged();

                    if (listener != null) {

                        listener.onTareaActualizada(
                                tarea,
                                isChecked
                        );
                    }
                }
        );

        // =====================================
        // 🔥 ELIMINAR
        // =====================================

        btnEliminar.setOnClickListener(v -> {

            if (listener != null) {

                listener.onTareaEliminada(tarea);
            }
        });

        return convertView;
    }
}