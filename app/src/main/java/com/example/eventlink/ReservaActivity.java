package com.example.eventlink;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventlink.databinding.ActivityReservaBinding;
import com.example.eventlink.listeners.ProdutosListener;
import com.example.eventlink.listeners.ReservaListener;
import com.example.eventlink.listeners.TiposEventoListener;
import com.example.eventlink.models.Evento;
import com.example.eventlink.models.Local;
import com.example.eventlink.models.Produto;
import com.example.eventlink.models.SingletonGestorEventLink;
import com.example.eventlink.models.TipoEvento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ReservaActivity extends AppCompatActivity implements TiposEventoListener, ProdutosListener, ReservaListener {

    public static final String EXTRA_EVENTO_ID = "EVENTO_ID";

    private ActivityReservaBinding binding;
    private int eventoId = -1;
    private Evento eventoEditar = null;
    private int localId = -1;
    private String nomeLocal = "";
    private double precoBase = 0.0;
    private int capacidadeMaxima = 0;
    private double taxaFixaOrganizacao = 100.0;
    private double taxaPlataformaPercentual = 5.0;
    private final Map<Integer, Produto> produtosPorBotao = new HashMap<>();
    private final Map<RadioGroup, Integer> selecionadoPorGrupo = new HashMap<>();

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityReservaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        eventoId = getIntent().getIntExtra(EXTRA_EVENTO_ID, -1);
        SingletonGestorEventLink gestor = SingletonGestorEventLink.getInstance(this);

        if (eventoId != -1) {
            eventoEditar = gestor.getEvento(eventoId);
            if (eventoEditar == null) {
                Toast.makeText(this, "Erro ao carregar a reserva para edição.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            localId = eventoEditar.getLocalId();
            taxaFixaOrganizacao = eventoEditar.getTaxaFixaOrganizacao();
            taxaPlataformaPercentual = eventoEditar.getTaxaPlataformaPercentual();
        } else {
            localId = getIntent().getIntExtra(DetalhesLocalActivity.EXTRA_ID_LOCAL, -1);
            if (localId == -1) {
                localId = getIntent().getIntExtra("LOCAL_ID", -1);
            }
            nomeLocal = getIntent().getStringExtra("LOCAL_NOME");
            precoBase = getIntent().getDoubleExtra("LOCAL_PRECO", 0.0);
            capacidadeMaxima = getIntent().getIntExtra("LOCAL_CAPACIDADE", 0);
        }

        if (localId != -1) {
            Local local = gestor.getLocal(localId);
            if (local != null) {
                if (nomeLocal == null || nomeLocal.isEmpty()) {
                    nomeLocal = local.getNome();
                }
                if (precoBase <= 0) {
                    precoBase = local.getPrecoAluguerBase();
                }
                if (capacidadeMaxima <= 0) {
                    capacidadeMaxima = local.getCapacidadeTotal();
                }
            }
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(eventoEditar != null ? "Editar Reserva" : "Reservar Espaço");
        }

        if (nomeLocal != null && !nomeLocal.isEmpty()) {
            binding.tvTituloEspaco.setText((eventoEditar != null ? "Editar " : "Reservar ") + nomeLocal);
        }

        if (eventoEditar != null) {
            binding.btnReservar.setText("Guardar alterações");
        }

        binding.rgCatering.removeAllViews();
        binding.rgFotografia.removeAllViews();
        binding.rgAnimacao.removeAllViews();

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.KEY_TOKEN, "");

        gestor.setTiposEventoListener(this);
        gestor.getAllTiposEventoAPI(this, token);

        gestor.setProdutosListener(this);
        gestor.getAllProdutosAPI(this, token);
        gestor.setReservaListener(this);

        binding.spTipoEvento.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                atualizarOrcamento();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        binding.etDiaEvento.setFocusable(false);
        binding.etDiaEvento.setClickable(true);
        binding.etDiaEvento.setOnClickListener(v -> abrirDatePicker());

        binding.btnAumentarConvidados.setOnClickListener(v -> {
            int atual = getNumeroConvidadosAtual();
            if (capacidadeMaxima > 0 && atual >= capacidadeMaxima) {
                binding.etNumeroConvidados.setError("Lotação máxima: " + capacidadeMaxima + " pessoas");
                binding.etNumeroConvidados.requestFocus();
                return;
            }
            binding.etNumeroConvidados.setError(null);
            atual++;
            binding.etNumeroConvidados.setText(String.valueOf(atual));
            binding.etNumeroConvidados.setSelection(binding.etNumeroConvidados.getText().length());
        });

        binding.btnDiminuirConvidados.setOnClickListener(v -> {
            int atual = getNumeroConvidadosAtual();
            if (atual > 0) {
                binding.etNumeroConvidados.setError(null);
                atual--;
                binding.etNumeroConvidados.setText(String.valueOf(atual));
                binding.etNumeroConvidados.setSelection(binding.etNumeroConvidados.getText().length());
            }
        });

        binding.etNumeroConvidados.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                atualizarOrcamento();
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (capacidadeMaxima > 0 && s.length() > 0) {
                    try {
                        int valorDigitado = Integer.parseInt(s.toString());
                        if (valorDigitado > capacidadeMaxima) {
                            String limiteStr = String.valueOf(capacidadeMaxima);
                            binding.etNumeroConvidados.setText(limiteStr);
                            binding.etNumeroConvidados.setSelection(limiteStr.length());
                            binding.etNumeroConvidados.setError("Lotação máxima: " + capacidadeMaxima + " pessoas");
                        } else {
                            binding.etNumeroConvidados.setError(null);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        });

        if (eventoEditar != null) {
            binding.etDiaEvento.setText(formatarDataParaExibir(eventoEditar.getDataInicio()));
            String convidadosStr = String.valueOf(eventoEditar.getNumEstimadoPessoas());
            binding.etNumeroConvidados.setText(convidadosStr);
            binding.etNumeroConvidados.setSelection(binding.etNumeroConvidados.getText().length());
        }

        binding.btnReservar.setOnClickListener(v -> validarESubmeterReserva());
        atualizarOrcamento();
    }

    @Override
    public void onRefreshListaTiposEvento(ArrayList<TipoEvento> listaTipos) {
        ArrayList<TipoEvento> opcoesSpinner = new ArrayList<>();
        opcoesSpinner.add(new TipoEvento(0, "Selecione um Evento", "", 0.0, 1));
        opcoesSpinner.addAll(listaTipos);

        ArrayAdapter<TipoEvento> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                opcoesSpinner
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spTipoEvento.setAdapter(adapter);

        if (eventoEditar != null) {
            for (int i = 0; i < opcoesSpinner.size(); i++) {
                if (opcoesSpinner.get(i).getId() == eventoEditar.getTipoEventoId()) {
                    binding.spTipoEvento.setSelection(i);
                    break;
                }
            }
        }
        atualizarOrcamento();
    }

    @Override
    public void onRefreshListaProdutos(ArrayList<Produto> listaProdutos) {
        produtosPorBotao.clear();
        preencherGrupo(binding.rgCatering, listaProdutos, "catering");
        preencherGrupo(binding.rgFotografia, listaProdutos, "fotografia");
        preencherGrupo(binding.rgAnimacao, listaProdutos, "animacao");
        atualizarOrcamento();
    }

    private void preencherGrupo(RadioGroup grupo, ArrayList<Produto> produtos, String categoriaAlvo) {
        grupo.removeAllViews();
        grupo.clearCheck();
        selecionadoPorGrupo.put(grupo, -1);

        int paddingHorizontal = (int) (8 * getResources().getDisplayMetrics().density);
        int paddingVertical = (int) (6 * getResources().getDisplayMetrics().density);
        ColorStateList tint = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.color_eventlink));

        for (Produto p : produtos) {
            if (p.getAtivo() == 1 && p.getCategoria() != null && p.getCategoria().equalsIgnoreCase(categoriaAlvo)) {
                RadioButton rb = new RadioButton(this);
                int id = View.generateViewId();
                rb.setId(id);
                rb.setText(formatarTextoProduto(p));
                rb.setTextColor(Color.BLACK);
                rb.setTextSize(14);
                rb.setButtonTintList(tint);
                rb.setPadding(paddingHorizontal, paddingVertical, 0, paddingVertical);
                rb.setLayoutParams(new RadioGroup.LayoutParams(
                        RadioGroup.LayoutParams.MATCH_PARENT,
                        RadioGroup.LayoutParams.WRAP_CONTENT
                ));

                produtosPorBotao.put(id, p);

                rb.setOnClickListener(v -> {
                    Integer idAnterior = selecionadoPorGrupo.get(grupo);
                    if (idAnterior != null && idAnterior == id) {
                        grupo.clearCheck();
                        selecionadoPorGrupo.put(grupo, -1);
                    } else {
                        selecionadoPorGrupo.put(grupo, id);
                    }
                    atualizarOrcamento();
                });

                grupo.addView(rb);

                if (eventoEditar != null
                        && eventoEditar.getIdsProdutos() != null
                        && eventoEditar.getIdsProdutos().contains(p.getId())) {
                    grupo.check(id);
                    selecionadoPorGrupo.put(grupo, id);
                }
            }
        }
    }

    private String formatarTextoProduto(Produto p) {
        String sufixo = "";
        if ("por_pessoa".equalsIgnoreCase(p.getTipoCobranca())) {
            sufixo = " / pessoa";
        } else if ("por_hora".equalsIgnoreCase(p.getTipoCobranca())) {
            sufixo = " / hora";
        } else if ("por_unidade".equalsIgnoreCase(p.getTipoCobranca())) {
            sufixo = " / unidade";
        }
        return String.format(Locale.getDefault(), "%s (+%.2f €%s)", p.getNome(), p.getPreco(), sufixo);
    }

    private Produto getProdutoSelecionado(RadioGroup grupo) {
        int checkedId = grupo.getCheckedRadioButtonId();
        if (checkedId == -1) {
            return null;
        }
        return produtosPorBotao.get(checkedId);
    }

    private double calcularCustoGrupo(RadioGroup grupo, int convidados) {
        Produto p = getProdutoSelecionado(grupo);
        if (p == null) {
            return 0.0;
        }
        if ("por_pessoa".equalsIgnoreCase(p.getTipoCobranca())) {
            return p.getPreco() * convidados;
        }
        return p.getPreco();
    }

    private double arredondar(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    @SuppressLint("SetTextI18n")
    private void atualizarOrcamento() {
        int convidados = getNumeroConvidadosAtual();
        double precoPorPessoa = 0.0;

        if (binding.spTipoEvento.getSelectedItem() instanceof TipoEvento) {
            TipoEvento tipo = (TipoEvento) binding.spTipoEvento.getSelectedItem();
            precoPorPessoa = tipo.getPrecoBasePessoa();
        }

        double subtotalConvidados = arredondar(precoPorPessoa * convidados);
        double totalServicos = arredondar(calcularCustoGrupo(binding.rgCatering, convidados)
                + calcularCustoGrupo(binding.rgFotografia, convidados)
                + calcularCustoGrupo(binding.rgAnimacao, convidados));

        double total = 0.0;
        if (precoBase > 0 || subtotalConvidados > 0 || totalServicos > 0) {
            double baseSemPlataforma = arredondar(precoBase + subtotalConvidados + totalServicos + taxaFixaOrganizacao);
            double taxaPlataforma = BigDecimal.valueOf(baseSemPlataforma)
                    .multiply(BigDecimal.valueOf(taxaPlataformaPercentual))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    .doubleValue();
            double valorLiquido = arredondar(baseSemPlataforma + taxaPlataforma);
            double valorIva = BigDecimal.valueOf(valorLiquido)
                    .multiply(new BigDecimal("0.23"))
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
            total = arredondar(valorLiquido + valorIva);
        }

        if (total > 0) {
            binding.tvOrcamento.setText(String.format(Locale.getDefault(), "Orçamento: %.2f €", total));
        } else {
            binding.tvOrcamento.setText("Orçamento: 0,00 €");
        }
    }

    private void abrirDatePicker() {
        Calendar calendario = Calendar.getInstance();
        int ano = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        String dataAtual = binding.etDiaEvento.getText().toString().trim();
        if (!dataAtual.isEmpty()) {
            String[] partes = dataAtual.split("/");
            if (partes.length == 3) {
                try {
                    dia = Integer.parseInt(partes[0]);
                    mes = Integer.parseInt(partes[1]) - 1;
                    ano = Integer.parseInt(partes[2]);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String dataFormatada = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    binding.etDiaEvento.setText(dataFormatada);
                    binding.etDiaEvento.setError(null);
                },
                ano, mes, dia
        );
        datePicker.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePicker.show();
    }

    private String formatarDataParaExibir(String dataApi) {
        if (dataApi == null || dataApi.length() < 10) {
            return "";
        }
        String apenasData = dataApi.substring(0, 10);
        String[] p = apenasData.split("-");
        if (p.length == 3) {
            return p[2] + "/" + p[1] + "/" + p[0];
        }
        return apenasData;
    }

    private int getNumeroConvidadosAtual() {
        String texto = binding.etNumeroConvidados.getText().toString().trim();
        if (texto.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void validarESubmeterReserva() {
        String diaEvento = binding.etDiaEvento.getText().toString().trim();
        int convidados = getNumeroConvidadosAtual();

        if (diaEvento.isEmpty()) {
            binding.etDiaEvento.setError("Selecione o dia do evento");
            binding.etDiaEvento.requestFocus();
            return;
        }

        if (binding.spTipoEvento.getSelectedItemPosition() <= 0) {
            Toast.makeText(this, "Selecione o tipo de evento.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (convidados <= 0) {
            binding.etNumeroConvidados.setError("Indique o número de convidados");
            binding.etNumeroConvidados.requestFocus();
            return;
        }

        if (capacidadeMaxima > 0 && convidados > capacidadeMaxima) {
            binding.etNumeroConvidados.setError("Lotação máxima: " + capacidadeMaxima + " pessoas");
            binding.etNumeroConvidados.requestFocus();
            return;
        }

        TipoEvento tipoSelecionado = (TipoEvento) binding.spTipoEvento.getSelectedItem();

        ArrayList<Integer> idsProdutos = new ArrayList<>();
        Produto catering = getProdutoSelecionado(binding.rgCatering);
        Produto fotografia = getProdutoSelecionado(binding.rgFotografia);
        Produto animacao = getProdutoSelecionado(binding.rgAnimacao);
        if (catering != null) idsProdutos.add(catering.getId());
        if (fotografia != null) idsProdutos.add(fotografia.getId());
        if (animacao != null) idsProdutos.add(animacao.getId());

        String[] partes = diaEvento.split("/");
        String dataIso = (partes.length == 3)
                ? partes[2] + "-" + partes[1] + "-" + partes[0]
                : diaEvento;

        String dataInicio = dataIso + " 00:00:00";
        String dataFim = dataIso + " 23:59:59";

        String tituloPadrao = tipoSelecionado.getNome() + " - " + (nomeLocal != null && !nomeLocal.isEmpty() ? nomeLocal : "EventLink");

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.KEY_TOKEN, "");
        int clienteId = prefs.getInt("USER_ID", -1);

        binding.btnReservar.setEnabled(false);

        if (eventoEditar != null) {
            String titulo = (eventoEditar.getTitulo() != null && !eventoEditar.getTitulo().trim().isEmpty())
                    ? eventoEditar.getTitulo()
                    : tituloPadrao;
            String descricao = eventoEditar.getDescricao() != null ? eventoEditar.getDescricao() : "";

            SingletonGestorEventLink.getInstance(this).editarReservaAPI(
                    this,
                    token,
                    eventoEditar.getId(),
                    localId,
                    tipoSelecionado.getId(),
                    titulo,
                    descricao,
                    convidados,
                    dataInicio,
                    dataFim,
                    idsProdutos
            );
        } else {
            String descricao = "Reserva feita através da aplicação Android";
            SingletonGestorEventLink.getInstance(this).adicionarReservaAPI(
                    this,
                    token,
                    clienteId,
                    localId,
                    tipoSelecionado.getId(),
                    tituloPadrao,
                    descricao,
                    convidados,
                    dataInicio,
                    dataFim,
                    idsProdutos
            );
        }
    }

    @Override
    public void onReservaSucesso(String mensagem) {
        binding.btnReservar.setEnabled(true);
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
        setResult(RESULT_OK);
        finish();
    }

    @Override
    public void onReservaErro(String erro) {
        binding.btnReservar.setEnabled(true);
        Toast.makeText(this, erro, Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
