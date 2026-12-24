package com.example.eventlink.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.eventlink.DetalhesReservaActivity;
import com.example.eventlink.LoginActivity;
import com.example.eventlink.R;
import com.example.eventlink.adapters.ListaReservasAdapter;
import com.example.eventlink.listeners.FaturasListener;
import com.example.eventlink.listeners.ListaEventosListener;
import com.example.eventlink.listeners.TiposEventoListener;
import com.example.eventlink.models.Evento;
import com.example.eventlink.models.SingletonGestorEventLink;
import com.example.eventlink.models.TipoEvento;

import java.util.ArrayList;

public class ListaReservasFragment extends Fragment implements ListaEventosListener, TiposEventoListener, FaturasListener, ListaReservasAdapter.OnEventoClickListener {

    private ListView lvReservas;
    private ListaReservasAdapter adapter;

    public ListaReservasFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lista_reservas, container, false);
        lvReservas = view.findViewById(R.id.lvReservas);
        return view;
    }

    private void carregarDados() {
        if (getContext() == null) {
            return;
        }
        SharedPreferences prefs = requireContext().getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.KEY_TOKEN, "");
        int clienteId = prefs.getInt("USER_ID", -1);

        SingletonGestorEventLink gestor = SingletonGestorEventLink.getInstance(requireContext());
        gestor.setTiposEventoListener(this);
        gestor.getAllTiposEventoAPI(requireContext(), token);
        gestor.setFaturasListener(this);
        gestor.getAllFaturasAPI(requireContext(), token, clienteId);
        gestor.setListaEventosListener(this);
        gestor.getAllEventosAPI(requireContext(), token, clienteId);
    }

    @Override
    public void onRefreshListaEventos(ArrayList<Evento> listaEventos) {
        if (!isAdded() || getContext() == null) {
            return;
        }
        adapter = new ListaReservasAdapter(requireContext(), listaEventos, this);
        lvReservas.setAdapter(adapter);
    }

    @Override
    public void onRefreshListaTiposEvento(ArrayList<TipoEvento> listaTipos) {
        if (!isAdded() || adapter == null) {
            return;
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onRefreshFaturas() {
        if (!isAdded() || adapter == null) {
            return;
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEventoClick(Evento evento) {
        Intent intent = new Intent(requireContext(), DetalhesReservaActivity.class);
        intent.putExtra(DetalhesReservaActivity.EXTRA_EVENTO_ID, evento.getId());
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        carregarDados();
    }
}
