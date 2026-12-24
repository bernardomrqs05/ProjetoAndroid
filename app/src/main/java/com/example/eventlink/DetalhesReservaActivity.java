package com.example.eventlink;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.eventlink.databinding.ActivityDetalhesReservaBinding;
import com.example.eventlink.models.Evento;
import com.example.eventlink.models.Local;
import com.example.eventlink.models.SingletonGestorEventLink;
import com.example.eventlink.models.TipoEvento;

import java.util.Locale;

public class DetalhesReservaActivity extends AppCompatActivity {

    public static final String EXTRA_EVENTO_ID = "EVENTO_ID";
    private ActivityDetalhesReservaBinding binding;
    private Evento evento;

    private final ActivityResultLauncher<Intent> editarReservaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityDetalhesReservaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbarDetalhesReserva.setNavigationOnClickListener(v -> finish());

        carregarDadosReserva();
    }

    @SuppressLint("SetTextI18n")
    private void carregarDadosReserva() {
        int eventoId = getIntent().getIntExtra(EXTRA_EVENTO_ID, -1);
        SingletonGestorEventLink gestor = SingletonGestorEventLink.getInstance(this);
        evento = gestor.getEvento(eventoId);

        if (evento == null) {
            Toast.makeText(this, "Erro ao carregar a reserva", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Local local = gestor.getLocal(evento.getLocalId());
        if (local != null) {
            binding.tvDetalheReservaEspaco.setText(local.getNome());
            binding.tvDetalheReservaLocalizacao.setText(local.getCidade() + " - " + local.getMorada());
            Glide.with(this)
                    .load(local.getFotoCapaUrl())
                    .placeholder(R.drawable.eventlink)
                    .error(R.drawable.eventlink)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(binding.ivDetalheReservaCapa);
        } else {
            binding.tvDetalheReservaEspaco.setText(evento.getTitulo());
            binding.tvDetalheReservaLocalizacao.setText("Local #" + evento.getLocalId());
        }

        TipoEvento tipoEvento = gestor.getTipoEvento(evento.getTipoEventoId());
        String nomeTipo = tipoEvento != null ? tipoEvento.getNome() : "Tipo #" + evento.getTipoEventoId();
        double precoPorPessoa = tipoEvento != null ? tipoEvento.getPrecoBasePessoa() : 0.0;

        binding.tvDetalheReservaTitulo.setText("Título: " + evento.getTitulo());
        binding.tvDetalheReservaTipoEvento.setText("Tipo de Evento: " + nomeTipo);
        binding.tvDetalheReservaData.setText("Dia: " + formatarData(evento.getDataInicio()));
        binding.tvDetalheReservaConvidados.setText("Convidados: " + evento.getNumEstimadoPessoas());

        String descricao = evento.getDescricao();
        binding.tvDetalheReservaDescricao.setText(
                (descricao != null && !descricao.trim().isEmpty())
                        ? "Notas: " + descricao
                        : "Notas: Sem observações."
        );

        if (evento.getNomesProdutos() != null && !evento.getNomesProdutos().isEmpty()) {
            binding.tvDetalheReservaExtras.setText(TextUtils.join(", ", evento.getNomesProdutos()));
        } else {
            binding.tvDetalheReservaExtras.setText("Sem extras");
        }

        double[] valores = gestor.calcularValoresEvento(evento);
        double totalFinal = gestor.calcularTotalEvento(evento);

        binding.tvDetalheReservaPrecoBase.setText(String.format(Locale.getDefault(), "Aluguer base: %.2f €", valores[0]));
        binding.tvDetalheReservaPrecoTipo.setText(String.format(Locale.getDefault(), "Convidados (%s, %d x %.2f €): %.2f €", nomeTipo, evento.getNumEstimadoPessoas(), precoPorPessoa, valores[1]));
        binding.tvDetalheReservaPrecoExtras.setText(String.format(Locale.getDefault(), "Serviços extra: %.2f €", valores[2]));
        binding.tvDetalheReservaTaxaFixa.setText(String.format(Locale.getDefault(), "Taxa fixa de organização: %.2f €", valores[3]));
        binding.tvDetalheReservaTaxaPlataforma.setText(String.format(Locale.getDefault(), "Taxa de plataforma (%.2f%%): %.2f €", evento.getTaxaPlataformaPercentual(), valores[4]));
        binding.tvDetalheReservaIva.setText(String.format(Locale.getDefault(), "IVA (23%%): %.2f €", valores[5]));
        binding.tvDetalheReservaTotal.setText(String.format(Locale.getDefault(), "Total: %.2f €", totalFinal));

        String estado = evento.getEstado() != null ? evento.getEstado().toLowerCase() : "pendente";
        switch (estado) {
            case "pendente":
                binding.tvDetalheReservaEstado.setText("Pendente");
                binding.tvDetalheReservaEstado.setBackgroundColor(Color.parseColor("#FFA000"));
                break;
            case "agendado":
                binding.tvDetalheReservaEstado.setText("Aceite");
                binding.tvDetalheReservaEstado.setBackgroundColor(Color.parseColor("#2E7D32"));
                break;
            case "em_execucao":
                binding.tvDetalheReservaEstado.setText("Em execução");
                binding.tvDetalheReservaEstado.setBackgroundColor(Color.parseColor("#EF6C00"));
                break;
            case "concluido":
                binding.tvDetalheReservaEstado.setText("Concluído");
                binding.tvDetalheReservaEstado.setBackgroundColor(Color.parseColor("#1976D2"));
                break;
            case "recusado":
                binding.tvDetalheReservaEstado.setText("Recusado");
                binding.tvDetalheReservaEstado.setBackgroundColor(Color.parseColor("#C62828"));
                break;
            case "cancelado":
                binding.tvDetalheReservaEstado.setText("Cancelado");
                binding.tvDetalheReservaEstado.setBackgroundColor(Color.parseColor("#757575"));
                break;
            default:
                binding.tvDetalheReservaEstado.setText(estado);
                binding.tvDetalheReservaEstado.setBackgroundColor(Color.parseColor("#BDBDBD"));
                break;
        }

        if ("pendente".equals(estado)) {
            binding.btnEditarReserva.setVisibility(View.VISIBLE);
            binding.btnEditarReserva.setOnClickListener(v -> {
                Intent intent = new Intent(this, ReservaActivity.class);
                intent.putExtra(ReservaActivity.EXTRA_EVENTO_ID, evento.getId());
                editarReservaLauncher.launch(intent);
            });
        } else {
            binding.btnEditarReserva.setVisibility(View.GONE);
        }
    }

    private String formatarData(String dataApi) {
        if (dataApi == null || dataApi.length() < 10) return dataApi;
        String apenasData = dataApi.substring(0, 10);
        String[] p = apenasData.split("-");
        if (p.length == 3) {
            return p[2] + "/" + p[1] + "/" + p[0];
        }
        return apenasData;
    }
}
