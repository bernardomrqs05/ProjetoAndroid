package com.example.eventlink.listeners;

public interface ReservaListener {
    void onReservaSucesso(String mensagem);
    void onReservaErro(String erro);
}