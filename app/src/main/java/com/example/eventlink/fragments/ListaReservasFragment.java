package com.example.eventlink.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.eventlink.LoginActivity;
import com.example.eventlink.R;
import com.example.eventlink.adapters.ListaReservasAdapter;
import com.example.eventlink.listeners.ListaEventosListener;
import com.example.eventlink.models.Evento;
import com.example.eventlink.models.SingletonGestorEventLink;

import java.util.ArrayList;

public class ListaReservasFragment extends Fragment implements ListaEventosListener {

    private ListView lvReservas;
    private ListaReservasAdapter adapter;

    public ListaReservasFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lista_reservas, container, false);

        lvReservas = view.findViewById(R.id.lvReservas);

        if (getContext() != null) {
            SharedPreferences prefs = requireContext().getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
            String token = prefs.getString(LoginActivity.KEY_TOKEN, "");
            int clienteId = prefs.getInt("USER_ID", -1);

            SingletonGestorEventLink.getInstance(requireContext()).setListaEventosListener(this);
            SingletonGestorEventLink.getInstance(requireContext()).getAllEventosAPI(requireContext(), token, clienteId);
        }

        return view;
    }

    @Override
    public void onRefreshListaEventos(ArrayList<Evento> listaEventos) {
        if (!isAdded() || getContext() == null) {
            return;
        }
        adapter = new ListaReservasAdapter(requireContext(), listaEventos);
        lvReservas.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            SharedPreferences prefs = requireContext().getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
            String token = prefs.getString(LoginActivity.KEY_TOKEN, "");
            int clienteId = prefs.getInt("USER_ID", -1);

            SingletonGestorEventLink.getInstance(requireContext()).setListaEventosListener(this);
            SingletonGestorEventLink.getInstance(requireContext()).getAllEventosAPI(requireContext(), token, clienteId);
        }
    }
}