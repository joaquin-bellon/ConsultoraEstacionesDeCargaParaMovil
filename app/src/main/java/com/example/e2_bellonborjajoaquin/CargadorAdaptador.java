package com.example.e2_bellonborjajoaquin;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class CargadorAdaptador extends ArrayAdapter<Cargador> {
    public CargadorAdaptador(@NonNull Context context, @NonNull ArrayList<Cargador> cargadores) {
        super(context, 0, cargadores);
    }

    @NonNull
    @Override
    public View getView(int position, @NonNull View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = View.inflate(getContext(), R.layout.item_cargador, null);
        }

        TextView nombre = convertView.findViewById(R.id.nombre);
        TextView tvOperador = convertView.findViewById(R.id.tvOperador);
        TextView tvPotencia = convertView.findViewById(R.id.tvPotencia);
        Cargador cargador = getItem(position);
        if (cargador != null) {
            nombre.setText(cargador.getNombre());
            tvOperador.setText(cargador.getOperador());
            if (cargador.getPotenciaKw() != null) {
                tvPotencia.setText(String.format("%.0f kW", cargador.getPotenciaKw()));
            } else {
                tvPotencia.setText("?? kW");
            }
        }
        return convertView;
    }

}
