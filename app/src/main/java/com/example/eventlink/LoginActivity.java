package com.example.eventlink;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eventlink.databinding.ActivityLoginBinding;
import com.example.eventlink.listeners.LoginListener;
import com.example.eventlink.models.SingletonGestorEventLink;

public class LoginActivity extends AppCompatActivity implements LoginListener {

    private ActivityLoginBinding binding;

    private static final int PASS_MIN = 4;
    public static final String PREFS_NAME = "EventLinkPrefs";
    public static final String KEY_IP_SERVIDOR = "IP_SERVIDOR";
    public static final String KEY_TOKEN = "TOKEN";
    public static final String KEY_EMAIL = "EMAIL";
    public static final String KEY_NOME = "NOME_COMPLETO";
    public static final String KEY_USER_ID = "USER_ID";
    private static final String IP_DEFAULT = "10.0.2.2";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String ipGuardado = prefs.getString(KEY_IP_SERVIDOR, IP_DEFAULT);

        SingletonGestorEventLink.getInstance(this).setIpServidor(ipGuardado);
        SingletonGestorEventLink.getInstance(this).setLoginListener(this);
    }
    public void onClickModoOffline(View view) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, "offline_token");
        editor.putString(KEY_EMAIL, "offline@eventlink.pt");
        editor.putString(KEY_NOME, "Utilizador Offline");
        editor.putInt(KEY_USER_ID, 0);
        editor.apply();
        Intent intent = new Intent(LoginActivity.this, MenuMainActivity.class);
        intent.putExtra("Email", "offline@eventlink.pt");
        startActivity(intent);
        finish();
    }

    public void onClickLogin(View view) {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();

        if (!isEmailValido(email)) {
            binding.etEmail.setError("Email inválido");
            return;
        }
        if (!isPasswordValida(password)) {
            binding.etPassword.setError("Password inválida");
            return;
        }

        SingletonGestorEventLink.getInstance(this).loginAPI(email, password, this);
    }

    @Override
    public void onValidateLogin(String token, String email, String nomeCompleto, int userId) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_NOME, nomeCompleto);
        editor.putInt(KEY_USER_ID, userId);
        editor.apply();

        Toast.makeText(this, "Login efetuado com sucesso", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, MenuMainActivity.class);
        intent.putExtra("Email", email);
        intent.putExtra("Nome", nomeCompleto);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void onClickRegister(View view) {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }

    public void onClickConfigurarIp(View view) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String ipAtual = prefs.getString(KEY_IP_SERVIDOR, IP_DEFAULT);

        EditText inputIp = new EditText(this);
        inputIp.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        inputIp.setHint("Ip do servidor");
        inputIp.setText(ipAtual);
        inputIp.setSelection(ipAtual.length());

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 2, padding, 0);
        container.addView(inputIp);

        new AlertDialog.Builder(this)
                .setTitle("IP do Servidor")
                .setMessage("Indicar IP do Servidor")
                .setView(container)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String novoIp = inputIp.getText().toString().trim();
                    if (novoIp.isEmpty()) {
                        Toast.makeText(this, "O IP não pode estar vazio", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString(KEY_IP_SERVIDOR, novoIp);
                    editor.apply();

                    SingletonGestorEventLink.getInstance(this).setIpServidor(novoIp);
                    Toast.makeText(this, "Servidor definido: " + novoIp, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    public boolean isEmailValido(String email) {
        if (email == null)
            return false;
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public boolean isPasswordValida(String password) {
        if (password == null)
            return false;
        return password.length() >= PASS_MIN;
    }
}