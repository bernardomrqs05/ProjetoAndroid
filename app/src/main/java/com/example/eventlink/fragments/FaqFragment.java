package com.example.eventlink.fragments;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.eventlink.R;
import com.example.eventlink.databinding.FragmentFaqBinding;
import com.google.android.material.card.MaterialCardView;

public class FaqFragment extends Fragment {

    private FragmentFaqBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFaqBinding.inflate(inflater, container, false);

        carregarPerguntas();

        return binding.getRoot();
    }

    private void carregarPerguntas() {
        adicionarPergunta(
                "Como é calculado o orçamento da reserva?",
                "O total estimado soma o preço base por dia do espaço, o valor por pessoa do tipo de evento escolhido multiplicado pelo número de convidados e os serviços extra selecionados."
        );
        adicionarPergunta(
                "Como funciona o preço dos serviços extra?",
                "Os serviços podem ter preço fixo (como fotografia e animação) ou preço por pessoa (como catering), sendo o valor recalculado automaticamente conforme o número de convidados."
        );
        adicionarPergunta(
                "O que significam os estados dos meus pedidos?",
                "Em Aguardando o pedido ainda está em análise. Depois de aprovado surge a opção Pagar reserva. Quando fica Concluída passa a poder emitir a fatura."
        );
        adicionarPergunta(
                "Posso consultar as minhas reservas offline?",
                "Sim, pode consultar as suas reservas mesmo sem ligação à internet. Para submeter novas reservas ou atualizar dados é necessária ligação à internet."
        );
    }

    private void adicionarPergunta(String pergunta, String resposta) {
        Context context = requireContext();

        MaterialCardView card = new MaterialCardView(context);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.bottomMargin = dp(18);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(dp(12));
        card.setCardElevation(dp(2));
        card.setStrokeWidth(0);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(16), dp(22), dp(16), dp(22));

        LinearLayout linhaPergunta = new LinearLayout(context);
        linhaPergunta.setOrientation(LinearLayout.HORIZONTAL);
        linhaPergunta.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvPergunta = new TextView(context);
        LinearLayout.LayoutParams perguntaParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        perguntaParams.rightMargin = dp(8);
        tvPergunta.setLayoutParams(perguntaParams);
        tvPergunta.setText(pergunta);
        tvPergunta.setTextColor(Color.BLACK);
        tvPergunta.setTextSize(15);
        tvPergunta.setTypeface(null, Typeface.BOLD);

        TextView tvIndicador = new TextView(context);
        tvIndicador.setText("+");
        tvIndicador.setTextColor(ContextCompat.getColor(context, R.color.color_eventlink));
        tvIndicador.setTextSize(20);
        tvIndicador.setTypeface(null, Typeface.BOLD);

        linhaPergunta.addView(tvPergunta);
        linhaPergunta.addView(tvIndicador);

        TextView tvResposta = new TextView(context);
        LinearLayout.LayoutParams respostaParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        respostaParams.topMargin = dp(12);
        tvResposta.setLayoutParams(respostaParams);
        tvResposta.setText(resposta);
        tvResposta.setTextColor(Color.parseColor("#444444"));
        tvResposta.setTextSize(14);
        tvResposta.setLineSpacing(dp(2), 1f);
        tvResposta.setVisibility(View.GONE);

        container.addView(linhaPergunta);
        container.addView(tvResposta);
        card.addView(container);

        card.setOnClickListener(v -> {
            if (tvResposta.getVisibility() == View.GONE) {
                tvResposta.setVisibility(View.VISIBLE);
                tvIndicador.setText("−");
            } else {
                tvResposta.setVisibility(View.GONE);
                tvIndicador.setText("+");
            }
        });

        binding.llFaqContainer.addView(card);
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }
}
