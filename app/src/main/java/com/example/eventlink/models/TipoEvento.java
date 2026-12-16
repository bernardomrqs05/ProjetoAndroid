package com.example.eventlink.models;

import androidx.annotation.NonNull;

public class TipoEvento {
    private final int id;
    private final String nome;
    private final String descricao;
    private final double precoBasePessoa;
    private final int ativo;

    public TipoEvento(int id, String nome, String descricao, double precoBasePessoa, int ativo) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.precoBasePessoa = precoBasePessoa;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getPrecoBasePessoa() {
        return precoBasePessoa;
    }

    public int getAtivo() {
        return ativo;
    }

    @NonNull
    @Override
    public String toString() {
        return nome;
    }
}
