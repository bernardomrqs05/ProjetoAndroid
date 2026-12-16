package com.example.eventlink.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.eventlink.R;
import com.example.eventlink.databinding.ItemListaLocalBinding;
import com.example.eventlink.models.Local;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class ListaLocaisAdapter extends BaseAdapter {

    private Context context;
    private LayoutInflater inflater;
    private ArrayList<Local> locais;

    public ListaLocaisAdapter(Context context, ArrayList<Local> locais) {
        this.context = context;
        this.locais = filtrarLocaisSugeridos(locais);
    }

    private ArrayList<Local> filtrarLocaisSugeridos(ArrayList<Local> listaOriginal) {
        ArrayList<Local> disponiveis = new ArrayList<>();
        if (listaOriginal != null) {
            for (Local local : listaOriginal) {
                if (local.getAtivo() == 1) {
                    disponiveis.add(local);
                }
            }
        }
        Collections.shuffle(disponiveis);
        if (disponiveis.size() > 4) {
            return new ArrayList<>(disponiveis.subList(0, 4));
        }
        return disponiveis;
    }

    @Override
    public int getCount() {
        return locais.size();
    }

    @Override
    public Object getItem(int position) {
        return locais.get(position);
    }

    @Override
    public long getItemId(int position) {
        return locais.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemListaLocalBinding binding;
        if (convertView == null) {
            if (inflater == null) {
                inflater = LayoutInflater.from(context);
            }
            binding = ItemListaLocalBinding.inflate(inflater, parent, false);
            convertView = binding.getRoot();
            convertView.setTag(binding);
        } else {
            binding = (ItemListaLocalBinding) convertView.getTag();
        }

        Local local = locais.get(position);

        Glide.with(context)
                .load(local.getFotoCapaUrl())
                .placeholder(R.drawable.eventlink)
                .error(R.drawable.eventlink)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(binding.ivCapaLocal);

        binding.tvNomeLocal.setText(local.getNome());
        if (local.getDescricao() != null && !local.getDescricao().trim().isEmpty()) {
            binding.tvDescricaoLocal.setText(local.getDescricao());
            binding.tvDescricaoLocal.setVisibility(View.VISIBLE);
        } else {
            binding.tvDescricaoLocal.setVisibility(View.GONE);
        }

        binding.tvCidadeLocal.setText(local.getCidade() + " • " + local.getMorada());
        binding.tvCapacidadeLocal.setText("Até " + local.getCapacidadeTotal() + " pessoas");

        if (local.getPrecoAluguerBase() > 0) {
            binding.tvPrecoLocal.setText(String.format(Locale.getDefault(), "%.2f €", local.getPrecoAluguerBase()));
        } else {
            binding.tvPrecoLocal.setText("Sob consulta");
        }
        return convertView;
    }
}
