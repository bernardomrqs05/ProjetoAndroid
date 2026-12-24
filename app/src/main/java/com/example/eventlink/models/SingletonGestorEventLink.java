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
import com.example.eventlink.listeners.FaturasListener;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SingletonGestorEventLink {

    private static SingletonGestorEventLink instance = null;
    private static RequestQueue volleyQueue = null;

    private ArrayList<Local> locais;
    private ArrayList<Produto> produtos;
    private ArrayList<TipoEvento> tiposEvento = new ArrayList<>();
    private final HashMap<Integer, Double> totaisFaturas = new HashMap<>();
    private final LocalBDHelper localBD;
    private LocaisListener locaisListener;
    private LoginListener loginListener;
    private TiposEventoListener tiposEventoListener;
    private ProdutosListener produtosListener;
    private LogoutListener logoutListener;
    private ReservaListener reservaListener;
    private ListaEventosListener listaEventosListener;
    private FaturasListener faturasListener;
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

    public TipoEvento getTipoEvento(int id) {
        for (TipoEvento t : tiposEvento) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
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
                    tiposEvento = EventLinkJsonParser.parserJsonTiposEvento(response);
                    if (tiposEventoListener != null) {
                        tiposEventoListener.onRefreshListaTiposEvento(tiposEvento);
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

    public void setReservaListener(ReservaListener reservaListener) {
        this.reservaListener = reservaListener;
    }

    private String getUrlApiCriarEvento(String token) {
        return getBaseUrlApi() + "evento?access-token=" + token;
    }

    private String getUrlApiEditarEvento(int eventoId, String token) {
        return getBaseUrlApi() + "evento/" + eventoId + "?access-token=" + token;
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
            if (idsProdutos != null) {
                for (Integer idProduto : idsProdutos) {
                    produtosArray.put(idProduto);
                }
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

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        android.util.Log.d("API_RESERVA", "JSON enviado: " + body.toString());
        volleyQueue.add(req);
    }

    public void editarReservaAPI(Context context, String token, int eventoId, int localId,
                                 int tipoEventoId, String titulo, String descricao,
                                 int numEstimadoPessoas, String dataInicio, String dataFim,
                                 ArrayList<Integer> idsProdutos) {
        JSONObject body = new JSONObject();
        try {
            body.put("local_id", localId);
            body.put("tipo_evento_id", tipoEventoId);
            body.put("titulo", titulo);
            body.put("descricao", descricao);
            body.put("num_estimado_pessoas", numEstimadoPessoas);
            body.put("data_inicio", dataInicio);
            body.put("data_fim", dataFim);
            JSONArray produtosArray = new JSONArray();
            if (idsProdutos != null) {
                for (Integer idProduto : idsProdutos) {
                    produtosArray.put(idProduto);
                }
            }
            body.put("produtos", produtosArray);
        } catch (JSONException e) {
            if (reservaListener != null) {
                reservaListener.onReservaErro("Erro ao preparar os dados da reserva.");
            }
            return;
        }

        JsonObjectRequest req = new JsonObjectRequest(
                Request.Method.PUT,
                getUrlApiEditarEvento(eventoId, token),
                body,
                response -> {
                    if (reservaListener != null) {
                        reservaListener.onReservaSucesso("Reserva atualizada com sucesso!");
                    }
                },
                error -> {
                    String msg = "Erro ao atualizar a reserva.";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        msg = "Erro (" + error.networkResponse.statusCode + "): " + new String(error.networkResponse.data);
                    }
                    if (reservaListener != null) {
                        reservaListener.onReservaErro(msg);
                    }
                }
        );

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        android.util.Log.d("API_RESERVA_EDITAR", "JSON enviado: " + body.toString());
        volleyQueue.add(req);
    }

    public void setFaturasListener(FaturasListener listener) {
        this.faturasListener = listener;
    }

    private String getUrlApiFaturas(String token) {
        return getBaseUrlApi() + "fatura?access-token=" + token;
    }

    public Double getTotalFaturaEvento(int eventoId) {
        return totaisFaturas.get(eventoId);
    }

    private double arredondar(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public double[] calcularValoresEvento(Evento evento) {
        if (evento == null) {
            return new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
        }
        double precoBase = 0.0;
        Local local = getLocal(evento.getLocalId());
        if (local != null) {
            precoBase = local.getPrecoAluguerBase();
        }
        double precoPorPessoa = 0.0;
        TipoEvento tipoEvento = getTipoEvento(evento.getTipoEventoId());
        if (tipoEvento != null) {
            precoPorPessoa = tipoEvento.getPrecoBasePessoa();
        }
        double subtotalConvidados = arredondar(precoPorPessoa * evento.getNumEstimadoPessoas());
        double totalProdutos = arredondar(evento.getTotalProdutos());
        double taxaFixa = arredondar(evento.getTaxaFixaOrganizacao());
        double baseSemPlataforma = arredondar(precoBase + subtotalConvidados + totalProdutos + taxaFixa);
        double taxaPlataforma = BigDecimal.valueOf(baseSemPlataforma)
                .multiply(BigDecimal.valueOf(evento.getTaxaPlataformaPercentual()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .doubleValue();
        double valorLiquido = arredondar(baseSemPlataforma + taxaPlataforma);
        double valorIva = BigDecimal.valueOf(valorLiquido)
                .multiply(new BigDecimal("0.23"))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
        double valorTotal = arredondar(valorLiquido + valorIva);
        return new double[]{precoBase, subtotalConvidados, totalProdutos, taxaFixa, taxaPlataforma, valorIva, valorTotal};
    }

    public double calcularTotalEvento(Evento evento) {
        if (evento == null) {
            return 0.0;
        }
        Double totalFatura = totaisFaturas.get(evento.getId());
        if (totalFatura != null) {
            return totalFatura;
        }
        return calcularValoresEvento(evento)[6];
    }

    public void getAllFaturasAPI(Context context, String token, int clienteId) {
        if ("offline_token".equals(token) || !EventLinkJsonParser.isConnectionInternet(context)) {
            return;
        }
        JsonArrayRequest req = new JsonArrayRequest(
                Request.Method.GET,
                getUrlApiFaturas(token),
                null,
                response -> {
                    totaisFaturas.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            int cId = obj.optInt("cliente_id", -1);
                            if (clienteId != -1 && cId != clienteId) {
                                continue;
                            }
                            if ("anulada".equalsIgnoreCase(obj.optString("estado", ""))) {
                                continue;
                            }
                            int eventoId = obj.optInt("evento_id", -1);
                            if (eventoId == -1) {
                                continue;
                            }
                            try {
                                double valorTotal = Double.parseDouble(obj.optString("valor_total", "0"));
                                totaisFaturas.put(eventoId, valorTotal);
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    } catch (JSONException ex) {
                        ex.printStackTrace();
                    }
                    if (faturasListener != null) {
                        faturasListener.onRefreshFaturas();
                    }
                },
                error -> {
                }
        );

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        volleyQueue.add(req);
    }

    public void setListaEventosListener(ListaEventosListener listener) {
        this.listaEventosListener = listener;
    }

    private String getUrlApiEventos(String token) {
        return getBaseUrlApi() + "evento?access-token=" + token;
    }

    public Evento getEvento(int id) {
        for (Evento e : eventos) {
            if (e.getId() == id) {
                return e;
            }
        }
        return null;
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
                            int numPessoas = obj.optInt("num_estimado_pessoas", 0);
                            Evento e = new Evento(
                                    obj.getInt("id"),
                                    cId,
                                    obj.getInt("local_id"),
                                    obj.getInt("tipo_evento_id"),
                                    obj.optString("titulo", ""),
                                    obj.optString("descricao", ""),
                                    numPessoas,
                                    obj.optString("data_inicio", ""),
                                    obj.optString("data_fim", ""),
                                    obj.optString("estado", "pendente")
                            );

                            double taxaFixa = 100.0;
                            double taxaPlataforma = 5.0;
                            try {
                                taxaFixa = Double.parseDouble(obj.optString("taxa_fixa_organizacao", "100.00"));
                            } catch (NumberFormatException ignored) {
                            }
                            try {
                                taxaPlataforma = Double.parseDouble(obj.optString("taxa_plataforma_percentual", "5.00"));
                            } catch (NumberFormatException ignored) {
                            }
                            e.setTaxaFixaOrganizacao(taxaFixa);
                            e.setTaxaPlataformaPercentual(taxaPlataforma);

                            double totalProdutos = 0.0;
                            ArrayList<String> nomesProdutos = new ArrayList<>();
                            ArrayList<Integer> idsProdutos = new ArrayList<>();
                            JSONArray arrProdutos = obj.optJSONArray("produtos");
                            if (arrProdutos != null) {
                                for (int j = 0; j < arrProdutos.length(); j++) {
                                    Object item = arrProdutos.opt(j);
                                    if (item instanceof JSONObject) {
                                        JSONObject pObj = (JSONObject) item;
                                        int prodId = pObj.optInt("id", -1);
                                        if (prodId != -1) {
                                            idsProdutos.add(prodId);
                                        }
                                        String nome = pObj.optString("nome", "");
                                        if (!nome.isEmpty()) {
                                            nomesProdutos.add(nome);
                                        }
                                        double precoProd = 0.0;
                                        try {
                                            precoProd = Double.parseDouble(pObj.optString("preco", "0"));
                                        } catch (NumberFormatException ignored) {
                                        }
                                        String tipoCobranca = pObj.optString("tipo_cobranca", "fixo");
                                        if ("por_pessoa".equalsIgnoreCase(tipoCobranca)) {
                                            totalProdutos += precoProd * numPessoas;
                                        } else {
                                            totalProdutos += precoProd;
                                        }
                                    } else if (item instanceof String) {
                                        nomesProdutos.add((String) item);
                                    } else if (item instanceof Integer) {
                                        int prodId = (Integer) item;
                                        idsProdutos.add(prodId);
                                        Produto p = getProduto(prodId);
                                        if (p != null) {
                                            nomesProdutos.add(p.getNome());
                                            if ("por_pessoa".equalsIgnoreCase(p.getTipoCobranca())) {
                                                totalProdutos += p.getPreco() * numPessoas;
                                            } else {
                                                totalProdutos += p.getPreco();
                                            }
                                        }
                                    }
                                }
                            }
                            e.setNomesProdutos(nomesProdutos);
                            e.setIdsProdutos(idsProdutos);
                            e.setTotalProdutos(totalProdutos);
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

        req.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        volleyQueue.add(req);
    }
}
