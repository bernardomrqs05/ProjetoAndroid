package com.example.eventlink.models;

public class Produto {
    private int id;
    private String nome;
    private String categoria;
    private String tipoCobranca;
    private double preco;
    private int ativo;

    public Produto(int id, String nome, String categoria, String tipoCobranca, double preco, int ativo) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.tipoCobranca = tipoCobranca;
        this.preco = preco;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getTipoCobranca() {
        return tipoCobranca;
    }

    public double getPreco() {
        return preco;
    }

    public int getAtivo() {
        return ativo;
    }
}
