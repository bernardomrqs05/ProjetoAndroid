package com.example.eventlink.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.eventlink.DetalhesLocalActivity;
import com.example.eventlink.LoginActivity;
import com.example.eventlink.adapters.ListaLocaisAdapter;
import com.example.eventlink.databinding.FragmentListaLocaisBinding;
import com.example.eventlink.listeners.LocaisListener;
import com.example.eventlink.models.Local;
import com.example.eventlink.models.SingletonGestorEventLink;

import java.util.ArrayList;

public class ListaLocaisFragment extends Fragment implements LocaisListener {

    private FragmentListaLocaisBinding binding;
    private ArrayList<Local> locais;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentListaLocaisBinding.inflate(inflater, container, false);

        locais = new ArrayList<>();

        SharedPreferences prefs = requireActivity().getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.KEY_TOKEN, "");

        SingletonGestorEventLink.getInstance(requireContext()).setLocaisListener(this);
        SingletonGestorEventLink.getInstance(requireContext()).getAllLocaisAPI(requireContext(), token);

        binding.lvLocais.setOnItemClickListener((parent, view, position, id) -> {
            Local localSelecionado = (Local) parent.getItemAtPosition(position);
            if (localSelecionado != null) {
                Intent intent = new Intent(getContext(), DetalhesLocalActivity.class);
                intent.putExtra(DetalhesLocalActivity.EXTRA_ID_LOCAL, localSelecionado.getId());
                startActivity(intent);
            }
        });

        return binding.getRoot();
    }

    @Override
    public void onRefreshListaLocais(ArrayList<Local> listaLocais) {
        if (listaLocais != null && getContext() != null) {
            this.locais = listaLocais;
            ListaLocaisAdapter adapter = new ListaLocaisAdapter(getContext(), this.locais);
            binding.lvLocais.setAdapter(adapter);
        }
    }
}
