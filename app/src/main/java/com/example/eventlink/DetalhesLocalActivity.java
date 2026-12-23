package com.example.eventlink;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.eventlink.databinding.ActivityDetalhesLocalBinding;
import com.example.eventlink.listeners.ProdutosListener;
import com.example.eventlink.models.Local;
import com.example.eventlink.models.Produto;
import com.example.eventlink.models.SingletonGestorEventLink;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.Locale;

public class DetalhesLocalActivity extends AppCompatActivity implements ProdutosListener {

    public static final String EXTRA_ID_LOCAL = "ID_LOCAL";
    private ActivityDetalhesLocalBinding binding;
    private Local local;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityDetalhesLocalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        carregarDadosLocal();
    }

    @SuppressLint("SetTextI18n")
    private void carregarDadosLocal() {
        int idLocal = getIntent().getIntExtra(EXTRA_ID_LOCAL, -1);
        local = SingletonGestorEventLink.getInstance(this).getLocal(idLocal);

        if (local == null) {
            Toast.makeText(this, "Erro ao carregar o espaço", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Glide.with(this)
                .load(local.getFotoCapaUrl())
                .placeholder(R.drawable.eventlink)
                .error(R.drawable.eventlink)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(binding.ivDetalheCapa);

        binding.tvDetalheNome.setText(local.getNome());

        String cp = (local.getCodigoPostal() != null && !local.getCodigoPostal().isEmpty())
                ? " (" + local.getCodigoPostal() + ")" : "";
        binding.tvDetalheLocalizacao.setText(local.getCidade() + " - " + local.getMorada() + cp);

        binding.tvDetalheAvaliacao.setText(local.getAtivo() == 1 ? "Disponível" : "Indisponível");
        binding.tvDetalheCapacidade.setText("Capacidade máxima: " + local.getCapacidadeTotal());

        if (local.getPrecoAluguerBase() > 0) {
            binding.tvDetalhePrecoDia.setText(String.format(Locale.getDefault(), "Desde %.2f€ / Dia +", local.getPrecoAluguerBase()));
        } else {
            binding.tvDetalhePrecoDia.setText("Preço base: Sob consulta");
        }
        binding.tvDetalhePrecoPessoa.setText("Valor por pessoa conforme tipo de evento");

        binding.tvDetalheDescricao.setText(
                (local.getDescricao() != null && !local.getDescricao().isEmpty())
                        ? local.getDescricao()
                        : "Sem descrição disponível."
        );

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.KEY_TOKEN, "");

        SingletonGestorEventLink.getInstance(this).setProdutosListener(this);
        SingletonGestorEventLink.getInstance(this).getAllProdutosAPI(this, token);
    }

    @Override
    public void onRefreshListaProdutos(ArrayList<Produto> listaProdutos) {
        binding.cgServicosExtra.removeAllViews();
        for (Produto produto : listaProdutos) {
            if (produto.getAtivo() == 1) {
                Chip chip = new Chip(this);
                chip.setText(produto.getNome());
                chip.setClickable(false);
                chip.setCheckable(false);
                chip.setEnsureMinTouchTargetSize(false);
                chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#EEEEEE")));
                chip.setChipStrokeWidth(0f);
                binding.cgServicosExtra.addView(chip);
            }
        }
    }

    public void onClickReservar(View view) {
        Intent intent = new Intent(this, ReservaActivity.class);
        intent.putExtra(EXTRA_ID_LOCAL, local.getId());
        intent.putExtra("LOCAL_NOME", local.getNome());
        intent.putExtra("LOCAL_PRECO", local.getPrecoAluguerBase());
        startActivity(intent);
    }
}
