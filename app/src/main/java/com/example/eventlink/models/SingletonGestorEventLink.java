package com.example.eventlink.models;

import android.content.Context;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.eventlink.listeners.ListaEventosListener;
import com.example.eventlink.listeners.LocaisListener;
import com.example.eventlink.listeners.LoginListener;
import com.example.eventlink.listeners.LogoutListener;
import com.example.eventlink.listeners.ProdutosListener;
import com.example.eventlink.listeners.ReservaListener;
import com.example.eventlink.listeners.TiposEventoListener;
import com.example.eventlink.utils.EventLinkJsonParser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SingletonGestorEventLink {

    private static SingletonGestorEventLink instance = null;
    private static RequestQueue volleyQueue = null;

    private ArrayList<Local> locais;
    private ArrayList<Produto> produtos;
    private final LocalBDHelper localBD;
    private LocaisListener locaisListener;
    private LoginListener loginListener;
    private TiposEventoListener tiposEventoListener;
    private ProdutosListener produtosListener;
    private LogoutListener logoutListener;
    private ReservaListener reservaListener;
    private ListaEventosListener listaEventosListener;
    private ArrayList<Evento> eventos = new ArrayList<>();
    private String ipServidor = "10.0.2.2";

    public static synchronized SingletonGestorEventLink getInstance(Context context) {
        if (instance == null) {
            instance = new SingletonGestorEventLink(context);
            volleyQueue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return instance;
    }

    private SingletonGestorEventLink(Context context) {
        locais = new ArrayList<>();
        produtos = new ArrayList<>();
        localBD = new LocalBDHelper(context.getApplicationContext());
    }

    public void setIpServidor(String newIp) {
        if (newIp != null && !newIp.trim().isEmpty()) {
            this.ipServidor = newIp.trim();
        }
    }

    public String getIpServidor() {
        return ipServidor;
    }

    public String getBaseUrlApi() {
        String ipLimpo = ipServidor.replaceFirst("^https?://", "").replaceAll("/+$", "");
        return "http://" + ipLimpo + "/Projeto-web/backend/web/api/";
    }

    private String getUrlApiLogin() {
        return getBaseUrlApi() + "user/login";
    }

    private String getUrlApiLocais(String token) {
        return getBaseUrlApi() + "local?access-token=" + token;
    }

    public void setLocaisListener(LocaisListener locaisListener) {
        this.locaisListener = locaisListener;
    }

    public void setLoginListener(LoginListener loginListener) {
        this.loginListener = loginListener;
    }

    public void loginAPI(final String email, final String password, final Context context) {
        if (!EventLinkJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação à internet", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest req = new StringRequest(
                Request.Method.POST,
                getUrlApiLogin(),
                response -> {
                    String[] dadosLogin = EventLinkJsonParser.parserJsonLogin(response);
                    if (dadosLogin != null && loginListener != null) {
                        String token = dadosLogin[0];
                        String emailResp = dadosLogin[1];
                        String nomeCompleto = dadosLogin[2];
                        int userId = Integer.parseInt(dadosLogin[3]);
                        loginListener.onValidateLogin(token, emailResp, nomeCompleto, userId);
                    } else {
                        Toast.makeText(context, "Erro ao processar resposta do login", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    android.util.Log.e("API_LOGIN", "URL: " + getUrlApiLogin());
                    if (error.networkResponse != null) {
                        android.util.Log.e("API_LOGIN", "Status Code: " + error.networkResponse.statusCode);
                        android.util.Log.e("API_LOGIN", "Body: " + new String(error.networkResponse.data));
                    } else {
                        android.util.Log.e("API_LOGIN", "Erro de rede: " + error.toString());
                    }

                    if (error.networkResponse != null && error.networkResponse.statusCode == 401) {
                        Toast.makeText(context, "Email ou password inválidos", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Erro de ligação ao servidor", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password", password);
                return params;
            }
        };

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        volleyQueue.add(req);
    }

    public ArrayList<Local> getLocaisBD() {
        locais = localBD.getAllLocaisBD();
        return new ArrayList<>(locais);
    }

    public void adicionarLocaisBD(ArrayList<Local> locais) {
        localBD.removerAllLocaisBD();
        for (Local l : locais) {
            localBD.adicionarLocalBD(l);
        }
    }

    public Local getLocal(int id) {
        for (Local l : locais) {
            if (l.getId() == id) {
                return l;
            }
        }
        for (Local l : localBD.getAllLocaisBD()) {
            if (l.getId() == id) {
                return l;
            }
        }
        return null;
    }

    public void getAllLocaisAPI(final Context context, final String token) {
        if ("offline_token".equals(token) || !EventLinkJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Modo Offline", Toast.LENGTH_SHORT).show();
            if (locaisListener != null) {
                locaisListener.onRefreshListaLocais(getLocaisBD());
            }
            return;
        }

        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                getUrlApiLocais(token),
                null,
                response -> {
                    locais = EventLinkJsonParser.parserJsonLocais(response);
                    adicionarLocaisBD(locais);

                    if (locaisListener != null) {
                        locaisListener.onRefreshListaLocais(locais);
                    }
                },
                error -> {
                    Toast.makeText(context, "Erro ao obter espaços da API", Toast.LENGTH_SHORT).show();
                    if (locaisListener != null) {
                        locaisListener.onRefreshListaLocais(getLocaisBD());
                    }
                }
        );

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        volleyQueue.add(req);
    }

    public ArrayList<String> getServicosExtraFicticios() {
        ArrayList<String> extras = new ArrayList<>();
        extras.add("Catering Completo");
        extras.add("Fotografia & Vídeo");
        extras.add("Animação / DJ");
        extras.add("Decoração Temática");
        return extras;
    }

    public void setLogoutListener(LogoutListener logoutListener) {
        this.logoutListener = logoutListener;
    }

    private String getUrlApiLogout(String token) {
        return getBaseUrlApi() + "user/logout?access-token=" + token;
    }

    public void logoutAPI(final String token, final Context context) {
        if ("offline_token".equals(token) || !EventLinkJsonParser.isConnectionInternet(context) || token == null || token.isEmpty()) {
            if (logoutListener != null) {
                logoutListener.onLogoutSuccess();
            }
            return;
        }

        StringRequest req = new StringRequest(
                Request.Method.POST,
                getUrlApiLogout(token),
                response -> {
                    if (logoutListener != null) {
                        logoutListener.onLogoutSuccess();
                    }
                },
                error -> {
                    if (logoutListener != null) {
                        logoutListener.onLogoutSuccess();
                    }
                }
        );

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        volleyQueue.add(req);
    }

    public void setTiposEventoListener(TiposEventoListener tiposEventoListener) {
        this.tiposEventoListener = tiposEventoListener;
    }

    private String getUrlApiTiposEvento(String token) {
        return getBaseUrlApi() + "tipo-evento?access-token=" + token;
    }

    public void getAllTiposEventoAPI(final Context context, final String token) {
        if (!EventLinkJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação à internet", Toast.LENGTH_SHORT).show();
            return;
        }
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                getUrlApiTiposEvento(token),
                null,
                response -> {
                    ArrayList<TipoEvento> tipos = EventLinkJsonParser.parserJsonTiposEvento(response);
                    if (tiposEventoListener != null) {
                        tiposEventoListener.onRefreshListaTiposEvento(tipos);
                    }
                },
                error -> {
                    android.util.Log.e("API_TIPO_EVENTO", "URL: " + getUrlApiTiposEvento(token));
                    if (error.networkResponse != null) {
                        android.util.Log.e("API_TIPO_EVENTO", "Status: " + error.networkResponse.statusCode);
                        android.util.Log.e("API_TIPO_EVENTO", "Body: " + new String(error.networkResponse.data));
                    } else {
                        android.util.Log.e("API_TIPO_EVENTO", "Erro: " + error.toString());
                    }
                    Toast.makeText(context, "Erro ao obter tipos de evento da API", Toast.LENGTH_SHORT).show();
                }
        );

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        volleyQueue.add(req);
    }

    public void setProdutosListener(ProdutosListener produtosListener) {
        this.produtosListener = produtosListener;
    }

    private String getUrlApiProdutos(String token) {
        return getBaseUrlApi() + "produto?access-token=" + token;
    }

    public ArrayList<Produto> getProdutos() {
        return new ArrayList<>(produtos);
    }

    public void getAllProdutosAPI(final Context context, final String token) {
        if ("offline_token".equals(token) || !EventLinkJsonParser.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação à internet", Toast.LENGTH_SHORT).show();
            if (produtosListener != null) {
                produtosListener.onRefreshListaProdutos(new ArrayList<>());
            }
            return;
        }
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                getUrlApiProdutos(token),
                null,
                response -> {
                    produtos = EventLinkJsonParser.parserJsonProdutos(response);
                    if (produtosListener != null) {
                        produtosListener.onRefreshListaProdutos(produtos);
                    }
                },
                error -> {
                    android.util.Log.e("API_PRODUTO", "URL: " + getUrlApiProdutos(token));
                    if (error.networkResponse != null) {
                        android.util.Log.e("API_PRODUTO", "Status: " + error.networkResponse.statusCode);
                        if (error.networkResponse.data != null) {
                            android.util.Log.e("API_PRODUTO", "Body: " + new String(error.networkResponse.data));
                        }
                    } else {
                        android.util.Log.e("API_PRODUTO", "Erro: " + error.toString());
                    }
                    Toast.makeText(context, "Erro ao obter produtos da API", Toast.LENGTH_SHORT).show();
                    if (produtosListener != null) {
                        produtosListener.onRefreshListaProdutos(new ArrayList<>());
                    }
                }
        );

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        volleyQueue.add(req);
    }

    //Fazer reserva
    public void setReservaListener(ReservaListener reservaListener) {
        this.reservaListener = reservaListener;
    }

    private String getUrlApiCriarEvento(String token) {
        return getBaseUrlApi() + "evento?access-token=" + token;
    }

    public void adicionarReservaAPI(Context context, String token, int clienteId, int localId,
                                    int tipoEventoId, String titulo, String descricao,
                                    int numEstimadoPessoas, String dataInicio, String dataFim,
                                    ArrayList<Integer> idsProdutos) {
        JSONObject body = new JSONObject();
        try {
            body.put("cliente_id", clienteId);
            body.put("local_id", localId);
            body.put("tipo_evento_id", tipoEventoId);
            body.put("titulo", titulo);
            body.put("descricao", descricao);
            body.put("num_estimado_pessoas", numEstimadoPessoas);
            body.put("data_inicio", dataInicio);
            body.put("data_fim", dataFim);
            body.put("estado", "pendente");
            JSONArray produtosArray = new JSONArray();
            for (Integer idProduto : idsProdutos) {
                produtosArray.put(idProduto);
            }
            body.put("produtos", produtosArray);
        } catch (JSONException e) {
            if (reservaListener != null) {
                reservaListener.onReservaErro("Erro ao preparar os dados da reserva.");
            }
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.POST,
                getUrlApiCriarEvento(token),
                body,
                response -> {
                    if (reservaListener != null) {
                        reservaListener.onReservaSucesso("Reserva efetuada com sucesso!");
                    }
                },
                error -> {
                    String msg = "Erro ao submeter a reserva.";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        msg = "Erro (" + error.networkResponse.statusCode + "): " + new String(error.networkResponse.data);
                    }
                    if (reservaListener != null) {
                        reservaListener.onReservaErro(msg);
                    }
                }
        );
        android.util.Log.d("API_RESERVA", "JSON enviado: " + body.toString());
        volleyQueue.add(req);
    }

    //Produtos Extras
    public Produto getProduto(int id) {
        if (produtos == null) {
            return null;
        }
        for (Produto p : produtos) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    //Eventos
    public void setListaEventosListener(ListaEventosListener listener) {
        this.listaEventosListener = listener;
    }

    private String getUrlApiEventos(String token) {
        return getBaseUrlApi() + "evento?access-token=" + token;
    }

    public void getAllEventosAPI(Context context, String token, int clienteId) {
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                getUrlApiEventos(token),
                null,
                response -> {
                    eventos.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            int cId = obj.optInt("cliente_id", -1);
                            if (clienteId != -1 && cId != clienteId) {
                                continue;
                            }
                            Evento e = new Evento(
                                    obj.getInt("id"),
                                    cId,
                                    obj.getInt("local_id"),
                                    obj.getInt("tipo_evento_id"),
                                    obj.optString("titulo", ""),
                                    obj.optString("descricao", ""),
                                    obj.optInt("num_estimado_pessoas", 0),
                                    obj.optString("data_inicio", ""),
                                    obj.optString("data_fim", ""),
                                    obj.optString("estado", "pendente")
                            );

                            ArrayList<String> nomesProdutos = new ArrayList<>();
                            JSONArray arrProdutos = obj.optJSONArray("produtos");
                            if (arrProdutos != null) {
                                for (int j = 0; j < arrProdutos.length(); j++) {
                                    Object item = arrProdutos.opt(j);
                                    if (item instanceof JSONObject) {
                                        String nome = ((JSONObject) item).optString("nome", "");
                                        if (!nome.isEmpty()) nomesProdutos.add(nome);
                                    } else if (item instanceof String) {
                                        nomesProdutos.add((String) item);
                                    } else if (item instanceof Integer) {
                                        Produto p = getProduto((Integer) item);
                                        if (p != null) nomesProdutos.add(p.getNome());
                                    }
                                }
                            }
                            e.setNomesProdutos(nomesProdutos);
                            eventos.add(e);
                        }
                    } catch (JSONException ex) {
                        ex.printStackTrace();
                    }

                    if (listaEventosListener != null) {
                        listaEventosListener.onRefreshListaEventos(new ArrayList<>(eventos));
                    }
                },
                error -> Toast.makeText(context, "Erro ao carregar reservas.", Toast.LENGTH_SHORT).show()
        );

        volleyQueue.add(req);
    }
}
