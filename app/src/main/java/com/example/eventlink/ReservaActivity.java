package com.example.eventlink;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventlink.databinding.ActivityReservaBinding;
import com.example.eventlink.listeners.TiposEventoListener;
import com.example.eventlink.models.Local;
import com.example.eventlink.models.SingletonGestorEventLink;
import com.example.eventlink.models.TipoEvento;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ReservaActivity extends AppCompatActivity implements TiposEventoListener {

    private ActivityReservaBinding binding;
    private int localId = -1;
    private String nomeLocal = "";
    private double precoBase = 0.0;
    private int capacidadeMaxima = 0;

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

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reservar Espaço");
        }
        localId = getIntent().getIntExtra(DetalhesLocalActivity.EXTRA_ID_LOCAL, -1);
        if (localId == -1) {
            localId = getIntent().getIntExtra("LOCAL_ID", -1);
        }

        nomeLocal = getIntent().getStringExtra("LOCAL_NOME");
        precoBase = getIntent().getDoubleExtra("LOCAL_PRECO", 0.0);
        capacidadeMaxima = getIntent().getIntExtra("LOCAL_CAPACIDADE", 0);

        if (localId != -1) {
            Local local = SingletonGestorEventLink.getInstance(this).getLocal(localId);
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

        if (nomeLocal != null && !nomeLocal.isEmpty()) {
            binding.tvTituloEspaco.setText("Reservar " + nomeLocal);
        }
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String token = prefs.getString(LoginActivity.KEY_TOKEN, "");

        SingletonGestorEventLink.getInstance(this).setTiposEventoListener(this);
        SingletonGestorEventLink.getInstance(this).getAllTiposEventoAPI(this, token);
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
        configurarRadioGroupDesmarcavel(binding.rgCatering);
        configurarRadioGroupDesmarcavel(binding.rgFotografia);
        configurarRadioGroupDesmarcavel(binding.rgAnimacao);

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
    }

    @SuppressLint("SetTextI18n")
    private void atualizarOrcamento() {
        int convidados = getNumeroConvidadosAtual();
        double precoPorPessoa = 0.0;

        if (binding.spTipoEvento.getSelectedItem() instanceof TipoEvento) {
            TipoEvento tipo = (TipoEvento) binding.spTipoEvento.getSelectedItem();
            precoPorPessoa = tipo.getPrecoBasePessoa();
        }

        double total = precoBase + (precoPorPessoa * convidados);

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

    private void configurarRadioGroupDesmarcavel(RadioGroup radioGroup) {
        for (int i = 0; i < radioGroup.getChildCount(); i++) {
            View child = radioGroup.getChildAt(i);
            if (child instanceof RadioButton) {
                RadioButton rb = (RadioButton) child;
                rb.setOnClickListener(v -> {
                    if (rb.getTag() != null && (boolean) rb.getTag()) {
                        radioGroup.clearCheck();
                        rb.setTag(false);
                    } else {
                        for (int j = 0; j < radioGroup.getChildCount(); j++) {
                            radioGroup.getChildAt(j).setTag(false);
                        }
                        rb.setTag(true);
                    }
                });
            }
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
        Toast.makeText(this, "Reserva preparada: " + tipoSelecionado.getNome() + " em " + diaEvento + " (" + convidados + " convidados).", Toast.LENGTH_LONG).show();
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