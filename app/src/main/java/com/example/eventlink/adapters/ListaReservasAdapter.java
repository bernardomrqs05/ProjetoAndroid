package com.example.eventlink.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.eventlink.R;
import com.example.eventlink.models.Evento;
import com.example.eventlink.models.Local;
import com.example.eventlink.models.SingletonGestorEventLink;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class ListaReservasAdapter extends BaseAdapter {

    private final Context context;
    private final LayoutInflater inflater;
    private final ArrayList<Evento> listaEventos;

    public ListaReservasAdapter(Context context, ArrayList<Evento> listaEventos) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.listaEventos = listaEventos;
    }

    @Override
    public int getCount() {
        return listaEventos.size();
    }

    @Override
    public Object getItem(int position) {
        return listaEventos.get(position);
    }

    @Override
    public long getItemId(int position) {
        return listaEventos.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_lista_reserva, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Evento evento = listaEventos.get(position);
        Local local = SingletonGestorEventLink.getInstance(context).getLocal(evento.getLocalId());

        if (local != null) {
            holder.tvNomeEspaco.setText(local.getNome());
            holder.tvLocalizacao.setText(local.getCidade());
            if (local.getFotoCapaUrl() != null && !local.getFotoCapaUrl().isEmpty()) {
                Glide.with(context)
                        .load(local.getFotoCapaUrl())
                        .centerCrop()
                        .into(holder.ivEspaco);
            }
        } else {
            holder.tvNomeEspaco.setText(evento.getTitulo());
            holder.tvLocalizacao.setText("Local #" + evento.getLocalId());
        }

        // Formatar "2026-12-22 00:00:00" -> "22/12/2026"
        holder.tvDiaEvento.setText("Dia: " + formatarData(evento.getDataInicio()));
        holder.tvConvidados.setText("Convidados: " + evento.getNumEstimadoPessoas());

        if (evento.getNomesProdutos() != null && !evento.getNomesProdutos().isEmpty()) {
            holder.tvServicosExtra.setText("Serviços Extra: " + TextUtils.join(", ", evento.getNomesProdutos()));
        } else {
            holder.tvServicosExtra.setText("Serviços Extra: Sem extras");
        }

        // Estado + visibilidade do botão/texto
        String estado = evento.getEstado() != null ? evento.getEstado().toLowerCase() : "rascunho";
        switch (estado) {
            case "rascunho":
                holder.tvEstado.setText("Pendente");
                holder.tvEstado.setBackgroundColor(Color.parseColor("#FFA000"));
                holder.tvAguardarResposta.setVisibility(View.VISIBLE);
                holder.btnAcao.setVisibility(View.GONE);
                break;

            case "agendado":
                holder.tvEstado.setText("Aceite");
                holder.tvEstado.setBackgroundColor(Color.parseColor("#2E7D32"));
                holder.tvAguardarResposta.setVisibility(View.GONE);
                holder.btnAcao.setVisibility(View.VISIBLE);
                holder.btnAcao.setText("Pagar reserva");
                holder.btnAcao.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
                holder.btnAcao.setOnClickListener(v ->
                        Toast.makeText(context, "Abrir pagamento da reserva #" + evento.getId(), Toast.LENGTH_SHORT).show()
                );
                break;

            case "concluido":
                holder.tvEstado.setText("Concluído");
                holder.tvEstado.setBackgroundColor(Color.parseColor("#1976D2"));
                holder.tvAguardarResposta.setVisibility(View.GONE);
                holder.btnAcao.setVisibility(View.GONE);
                break;

            case "recusado":
                holder.tvEstado.setText("Recusado");
                holder.tvEstado.setBackgroundColor(Color.parseColor("#C62828"));
                holder.tvAguardarResposta.setVisibility(View.GONE);
                holder.btnAcao.setVisibility(View.GONE);
                break;

            case "cancelado":
                holder.tvEstado.setText("Cancelado");
                holder.tvEstado.setBackgroundColor(Color.parseColor("#757575"));
                holder.tvAguardarResposta.setVisibility(View.GONE);
                holder.btnAcao.setVisibility(View.GONE);
                break;

            default:
                holder.tvEstado.setText(estado);
                holder.tvEstado.setBackgroundColor(Color.parseColor("#BDBDBD"));
                holder.tvAguardarResposta.setVisibility(View.GONE);
                holder.btnAcao.setVisibility(View.GONE);
                break;
        }

        return convertView;
    }

    private String formatarData(String dataApi) {
        if (dataApi == null || dataApi.length() < 10) return dataApi;
        String apenasData = dataApi.substring(0, 10);
        String[] p = apenasData.split("-");
        if (p.length == 3) {
            return p[2] + "/" + p[1] + "/" + p[0];
        }
        return apenasData;
    }

    private static class ViewHolder {
        TextView tvEstado, tvNomeEspaco, tvLocalizacao, tvDiaEvento, tvConvidados, tvServicosExtra, tvAguardarResposta;
        ImageView ivEspaco;
        MaterialButton btnAcao;

        ViewHolder(View v) {
            tvEstado = v.findViewById(R.id.tvEstadoReserva);
            ivEspaco = v.findViewById(R.id.ivEspacoReserva);
            tvNomeEspaco = v.findViewById(R.id.tvNomeEspacoReserva);
            tvLocalizacao = v.findViewById(R.id.tvLocalizacaoReserva);
            tvDiaEvento = v.findViewById(R.id.tvDiaEventoReserva);
            tvConvidados = v.findViewById(R.id.tvConvidadosReserva);
            tvServicosExtra = v.findViewById(R.id.tvServicosExtraReserva);
            tvAguardarResposta = v.findViewById(R.id.tvAguardarResposta);
            btnAcao = v.findViewById(R.id.btnAcaoReserva);
        }
    }
}