package com.dadm.bicapp.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.dadm.bicapp.R;
import com.dadm.bicapp.model.Bien;

import java.util.List;

public class BienAdapter extends RecyclerView.Adapter<BienAdapter.ViewHolder> {

    private List<Bien> lista;

    public BienAdapter(List<Bien> lista) {
        this.lista = lista;
    }

    public void setLista(List<Bien> lista) {
        this.lista = lista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bien, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Bien bien = lista.get(position);
        holder.tvNombre.setText(bien.getNombreLugar());
        holder.tvMunicipio.setText(bien.getMunicipio() + ", " + bien.getDepartamento());
        holder.tvDireccion.setText(bien.getDireccionFisica());
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvMunicipio, tvDireccion;
        ViewHolder(View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvMunicipio = itemView.findViewById(R.id.tvMunicipio);
            tvDireccion = itemView.findViewById(R.id.tvDireccion);
        }
    }
}
