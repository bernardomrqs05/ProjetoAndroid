package com.example.eventlink.models;

public class Reserva {
    private String nomeEspaco;
    private String localizacao;
    private String diaEvento;
    private int convidados;
    private String servicosExtra;
    private String estado;

    public Reserva(String nomeEspaco, String localizacao, String diaEvento, int convidados, String servicosExtra, String estado) {
        this.nomeEspaco = nomeEspaco;
        this.localizacao = localizacao;
        this.diaEvento = diaEvento;
        this.convidados = convidados;
        this.servicosExtra = servicosExtra;
        this.estado = estado;
    }

    public String getNomeEspaco() { return nomeEspaco; }
    public String getLocalizacao() { return localizacao; }
    public String getDiaEvento() { return diaEvento; }
    public int getConvidados() { return convidados; }
    public String getServicosExtra() { return servicosExtra; }
    public String getEstado() { return estado; }
}
