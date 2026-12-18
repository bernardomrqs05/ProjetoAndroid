package com.example.eventlink.listeners;

import com.example.eventlink.models.Produto;

import java.util.ArrayList;

public interface ProdutosListener {
    void onRefreshListaProdutos(ArrayList<Produto> listaProdutos);
}
