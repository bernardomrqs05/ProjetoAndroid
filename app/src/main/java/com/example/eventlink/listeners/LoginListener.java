package com.example.eventlink.listeners;

public interface LoginListener {
    void onValidateLogin(final String token, final String email, final String nomeCompleto, final int userId);
}