package com.example.eventlink.listeners;

import com.example.eventlink.models.TipoEvento;
import java.util.ArrayList;

public interface TiposEventoListener {
    void onRefreshListaTiposEvento(ArrayList<TipoEvento> listaTipos);
}