package com.example.eventlink.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import com.example.eventlink.databinding.ItemListaReservaBinding;
import com.example.eventlink.models.Reserva;

import java.util.ArrayList;

public class ReservaAdapter extends BaseAdapter {

    private Context context;
    private LayoutInflater inflater;
    private ArrayList<Reserva> reservas;

    public ReservaAdapter(Context context, ArrayList<Reserva> reservas) {
        this.context = context;
        this.reservas = reservas;
    }

    @Override
    public int getCount() {
        return reservas.size();
    }

    @Override
    public Object getItem(int position) {
        return reservas.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ItemListaReservaBinding binding;
        if (convertView == null) {
            if (inflater == null) {
                inflater = LayoutInflater.from(context);
            }
            binding = ItemListaReservaBinding.inflate(inflater, parent, false);
            convertView = binding.getRoot();
            convertView.setTag(binding);
        } else {
            binding = (ItemListaReservaBinding) convertView.getTag();
        }

        Reserva reserva = reservas.get(position);
        binding.tvEstadoReserva.setText(reserva.getEstado());
        binding.tvNomeEspacoReserva.setText(reserva.getNomeEspaco());
        binding.tvLocalizacaoReserva.setText(reserva.getLocalizacao());
        binding.tvDiaEventoReserva.setText(reserva.getDiaEvento());
        binding.tvConvidadosReserva.setText("Convidados: " + reserva.getConvidados());
        binding.tvServicosExtraReserva.setText("Serviços Extra: " + reserva.getServicosExtra());

        if (reserva.getEstado().equalsIgnoreCase("Aguardando")) {
            binding.btnAcaoReserva.setVisibility(View.GONE);
            binding.tvAguardarResposta.setVisibility(View.VISIBLE);
        } else if (reserva.getEstado().equalsIgnoreCase("Concluída")) {
            binding.tvAguardarResposta.setVisibility(View.GONE);
            binding.btnAcaoReserva.setVisibility(View.VISIBLE);
            binding.btnAcaoReserva.setText("Emitir Fatura");
        } else {
            binding.tvAguardarResposta.setVisibility(View.GONE);
            binding.btnAcaoReserva.setVisibility(View.VISIBLE);
            binding.btnAcaoReserva.setText("Pagar reserva");
        }

        return convertView;
    }
}
