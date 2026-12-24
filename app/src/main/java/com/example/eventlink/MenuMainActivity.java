package com.example.eventlink;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.eventlink.databinding.ActivityMenuMainBinding;
import com.example.eventlink.databinding.NavHeaderMainBinding;
import com.example.eventlink.fragments.ListaLocaisFragment;
import com.example.eventlink.fragments.ListaReservasFragment;
import com.example.eventlink.fragments.FaqFragment;
import com.example.eventlink.listeners.LogoutListener;
import com.example.eventlink.models.SingletonGestorEventLink;
import com.google.android.material.navigation.NavigationView;



public class MenuMainActivity extends AppCompatActivity implements LogoutListener {

    private ActivityMenuMainBinding binding;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMenuMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.drawerLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SingletonGestorEventLink.getInstance(this).setLogoutListener(this);

        carregarToolbar();
        atualizarCabecalho();
        carregarFragmentoInicial();

        binding.btnTerminarSessao.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
            String token = prefs.getString(LoginActivity.KEY_TOKEN, "");
            SingletonGestorEventLink.getInstance(this).logoutAPI(token, this);
        });

        binding.navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.navEspacos) {
                    binding.toolbar.setTitle(menuItem.getTitle());
                    carregarFragmento(new ListaLocaisFragment());
                } else if (id == R.id.navPedidos) {
                    binding.toolbar.setTitle(menuItem.getTitle());
                    carregarFragmento(new ListaReservasFragment());
                } else if (id == R.id.navFaq) {
                    binding.toolbar.setTitle(menuItem.getTitle());
                    carregarFragmento(new FaqFragment());
                }
                menuItem.setChecked(true);
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }

            private void enviaremail() {
            }
        });
    }

    @Override
    public void onLogoutSuccess() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(LoginActivity.KEY_TOKEN);
        editor.remove(LoginActivity.KEY_EMAIL);
        editor.remove(LoginActivity.KEY_NOME);
        editor.remove(LoginActivity.KEY_USER_ID);
        editor.apply();

        Toast.makeText(this, "Sessão terminada", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(MenuMainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void carregarFragmentoInicial() {
        carregarFragmento(new ListaLocaisFragment());
        binding.navigationView.setCheckedItem(R.id.navEspacos);
        MenuItem item = binding.navigationView.getMenu().findItem(R.id.navEspacos);
        if (item != null) {
            binding.toolbar.setTitle(item.getTitle());
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(item.getTitle());
            }
        }
    }

    private void atualizarCabecalho() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        email = getIntent().getStringExtra("Email");
        if (email == null || email.isEmpty()) {
            email = prefs.getString(LoginActivity.KEY_EMAIL, "");
        }
        String nome = prefs.getString(LoginActivity.KEY_NOME, "");

        if (binding.navigationView.getHeaderCount() > 0) {
            View headerView = binding.navigationView.getHeaderView(0);
            NavHeaderMainBinding headerBinding = NavHeaderMainBinding.bind(headerView);
            if (email != null && !email.isEmpty()) {
                headerBinding.tvEmail.setText(email);
            }
            if (nome != null && !nome.trim().isEmpty()) {
                headerBinding.tvNomeUser.setText(nome);
            }
        }
    }

    private void carregarToolbar() {
        setSupportActionBar(binding.toolbar);
        ActionBarDrawerToggle drawerToggle = new ActionBarDrawerToggle(this,
                binding.drawerLayout, binding.toolbar, R.string.menu_abrir,
                R.string.menu_fechar);
        binding.drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this,
                android.R.color.white));
    }

    private void carregarFragmento(Fragment fragmento) {
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, fragmento)
                .commit();
    }
}
