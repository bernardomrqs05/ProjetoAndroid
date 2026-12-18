package com.example.eventlink.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.example.eventlink.models.Local;
import com.example.eventlink.models.Produto;
import com.example.eventlink.models.TipoEvento;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class EventLinkJsonParser {

    public static ArrayList<Local> parserJsonLocais(JSONArray response) {
        ArrayList<Local> locais = new ArrayList<>();
        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject localJson = (JSONObject) response.get(i);
                Local local = parserJsonLocal(localJson);
                if (local != null && local.getAtivo() == 1) {
                    locais.add(local);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return locais;
    }

    //Locais
    public static Local parserJsonLocal(JSONObject response) {
        try {
            int id = response.getInt("id");
            String nome = response.optString("nome", "Sem nome");
            String descricao = response.isNull("descricao") ? "" : response.optString("descricao", "");
            String fotoCapaUrl = response.isNull("foto_capa_url") ? "" : response.optString("foto_capa_url", "");
            String morada = response.optString("morada", "");
            String cidade = response.optString("cidade", "");
            String codigoPostal = response.isNull("codigo_postal") ? "" : response.optString("codigo_postal", "");
            int capacidadeTotal = response.optInt("capacidade_total", 0);

            double precoAluguerBase = 0.0;
            if (!response.isNull("preco_aluguer_base")) {
                precoAluguerBase = Double.parseDouble(response.optString("preco_aluguer_base", "0.0"));
            }

            int ativo = response.optInt("ativo", 1);

            return new Local(id, nome, descricao, fotoCapaUrl, morada, cidade,
                    codigoPostal, capacidadeTotal, precoAluguerBase, ativo);
        } catch (JSONException | NumberFormatException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean isConnectionInternet(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo ni = cm.getActiveNetworkInfo();
            return ni != null && ni.isConnected();
        }
        return false;
    }

    // Login
    public static String[] parserJsonLogin(String response) {
        try {
            JSONObject loginJson = new JSONObject(response);
            if (loginJson.has("token")) {
                String token = loginJson.getString("token");
                String email = loginJson.optString("email", "");
                String nomeCompleto = loginJson.optString("nome_completo", "");
                String id = String.valueOf(loginJson.optInt("id", -1));
                return new String[]{token, email, nomeCompleto, id};
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    //Tipo Evento
    public static ArrayList<TipoEvento> parserJsonTiposEvento(JSONArray response) {
        ArrayList<TipoEvento> lista = new ArrayList<>();
        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject obj = response.getJSONObject(i);
                int id = obj.getInt("id");
                String nome = obj.optString("nome", "Sem nome");
                String descricao = obj.isNull("descricao") ? "" : obj.optString("descricao", "");

                double precoBasePessoa = 0.0;
                if (!obj.isNull("preco_base_pessoa")) {
                    precoBasePessoa = Double.parseDouble(obj.optString("preco_base_pessoa", "0.0"));
                }

                int ativo = obj.optInt("ativo", 1);

                if (ativo == 1) {
                    lista.add(new TipoEvento(id, nome, descricao, precoBasePessoa, ativo));
                }
            }
        } catch (JSONException | NumberFormatException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public static ArrayList<Produto> parserJsonProdutos(JSONArray response) {
        ArrayList<Produto> tempLista = new ArrayList<>();
        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject json = response.getJSONObject(i);
                int id = json.getInt("id");
                String nome = json.getString("nome");
                String categoria = json.getString("categoria");
                String tipoCobranca = json.getString("tipo_cobranca");
                double preco = Double.parseDouble(json.optString("preco", "0"));
                int ativo = json.optInt("ativo", 1);
                tempLista.add(new Produto(id, nome, categoria, tipoCobranca, preco, ativo));
            }
        } catch (JSONException | NumberFormatException e) {
            e.printStackTrace();
        }
        return tempLista;
    }

}