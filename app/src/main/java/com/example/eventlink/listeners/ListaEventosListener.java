package com.example.eventlink.listeners;

import com.example.eventlink.models.Evento;

import java.util.ArrayList;

public interface ListaEventosListener {
    void onRefreshListaEventos(ArrayList<Evento> listaEventos);
}