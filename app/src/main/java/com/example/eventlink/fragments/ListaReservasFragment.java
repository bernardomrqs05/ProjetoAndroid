package com.example.eventlink.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.eventlink.R;
import com.example.eventlink.adapters.ReservaAdapter;
import com.example.eventlink.models.Reserva;
import java.util.ArrayList;

public class ListaReservasFragment extends Fragment {

    private ListView lvReservas;
    private ReservaAdapter adapter;
    private ArrayList<Reserva> listaReservas;

    public ListaReservasFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lista_reservas, container, false);

        lvReservas = view.findViewById(R.id.lvReservas);

        listaReservas = new ArrayList<>();
        listaReservas.add(new Reserva("Quinta do Vale Encantado", "Leiria", "15/08/2026", 150, "Catering, Animação", "Pendente"));
        listaReservas.add(new Reserva("Auditório Oceano Atlântico", "Nazaré", "22/09/2026", 80, "Fotografia", "Aguardando"));
        listaReservas.add(new Reserva("Solar da Serra", "Batalha", "10/05/2026", 200, "Catering, Fotografia", "Concluída"));

        adapter = new ReservaAdapter(getContext(), listaReservas);
        lvReservas.setAdapter(adapter);

        return view;
    }
}
