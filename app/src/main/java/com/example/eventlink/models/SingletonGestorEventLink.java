package com.example.eventlink.models;

import android.content.Context;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.eventlink.listeners.LocaisListener;
import com.example.eventlink.listeners.LoginListener;
import com.example.eventlink.listeners.LogoutListener;
import com.example.eventlink.listeners.TiposEventoListener;
import com.example.eventlink.utils.EventLinkJsonParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SingletonGestorEventLink {

    private static SingletonGestorEventLink instance = null;
    private static RequestQueue volleyQueue = null;

    private ArrayList<Local> locais;
    private final LocalBDHelper localBD;
    private LocaisListener locaisListener;
    private LoginListener loginListener;
    private TiposEventoListener tiposEventoListener;
    private LogoutListener logoutListener;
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
        localBD = new LocalBDHelper(context.getApplicationContext());
    }

    // --- Configuração do IP e URLs ---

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

    // --- Listeners ---

    public void setLocaisListener(LocaisListener locaisListener) {
        this.locaisListener = locaisListener;
    }

    public void setLoginListener(LoginListener loginListener) {
        this.loginListener = loginListener;
    }

    // --- Login API ---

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

    // --- Base de Dados Local (SQLite) ---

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

    // --- Locais API ---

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

    // Logout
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

    //Tipo Evento API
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
}