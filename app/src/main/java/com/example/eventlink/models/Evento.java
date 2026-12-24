package com.example.eventlink.models;

import java.util.ArrayList;

public class Evento {
    private int id;
    private int clienteId;
    private int localId;
    private int tipoEventoId;
    private String titulo;
    private String descricao;
    private int numEstimadoPessoas;
    private String dataInicio;
    private String dataFim;
    private String estado;
    private ArrayList<String> nomesProdutos;
    private ArrayList<Integer> idsProdutos;
    private double totalProdutos;
    private double taxaFixaOrganizacao;
    private double taxaPlataformaPercentual;

    public Evento(int id, int clienteId, int localId, int tipoEventoId, String titulo,
                  String descricao, int numEstimadoPessoas, String dataInicio,
                  String dataFim, String estado) {
        this.id = id;
        this.clienteId = clienteId;
        this.localId = localId;
        this.tipoEventoId = tipoEventoId;
        this.titulo = titulo;
        this.descricao = descricao;
        this.numEstimadoPessoas = numEstimadoPessoas;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.estado = estado;
        this.nomesProdutos = new ArrayList<>();
        this.idsProdutos = new ArrayList<>();
        this.totalProdutos = 0.0;
        this.taxaFixaOrganizacao = 100.0;
        this.taxaPlataformaPercentual = 5.0;
    }

    public int getId() {
        return id;
    }

    public int getClienteId() {
        return clienteId;
    }

    public int getLocalId() {
        return localId;
    }

    public int getTipoEventoId() {
        return tipoEventoId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getNumEstimadoPessoas() {
        return numEstimadoPessoas;
    }

    public String getDataInicio() {
        return dataInicio;
    }

    public String getDataFim() {
        return dataFim;
    }

    public String getEstado() {
        return estado;
    }

    public ArrayList<String> getNomesProdutos() {
        return nomesProdutos;
    }

    public void setNomesProdutos(ArrayList<String> nomesProdutos) {
        this.nomesProdutos = nomesProdutos;
    }

    public ArrayList<Integer> getIdsProdutos() {
        return idsProdutos;
    }

    public void setIdsProdutos(ArrayList<Integer> idsProdutos) {
        this.idsProdutos = idsProdutos;
    }

    public double getTotalProdutos() {
        return totalProdutos;
    }

    public void setTotalProdutos(double totalProdutos) {
        this.totalProdutos = totalProdutos;
    }

    public double getTaxaFixaOrganizacao() {
        return taxaFixaOrganizacao;
    }

    public void setTaxaFixaOrganizacao(double taxaFixaOrganizacao) {
        this.taxaFixaOrganizacao = taxaFixaOrganizacao;
    }

    public double getTaxaPlataformaPercentual() {
        return taxaPlataformaPercentual;
    }

    public void setTaxaPlataformaPercentual(double taxaPlataformaPercentual) {
        this.taxaPlataformaPercentual = taxaPlataformaPercentual;
    }
}
