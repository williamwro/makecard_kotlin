package br.com.makecard.convenio;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.Locale;

import br.com.makecard.MainActivityFotoCupom;
import br.com.makecard.R;

public class ActivityConfirmaLancamento extends AppCompatActivity {

    private TextView tvValorTotalConfirma;
    private TextView tvParcelasConfirma;
    private TextView tvNomeClienteConfirma;
    private TextView tvCartaoConfirma;
    private TextView tvMesConfirma;
    private TextView tvEstabelecimentoConfirma;
    private TextView tvCnpjConfirma;
    private MaterialButton btnConfirmarTransacao;
    private MaterialButton btnCorrigirTransacao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirma_lancamento);

        Toolbar toolbar = findViewById(R.id.toolbar_confirma);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Conferência do Lançamento");
        }

        tvValorTotalConfirma = findViewById(R.id.tvValorTotalConfirma);
        tvParcelasConfirma = findViewById(R.id.tvParcelasConfirma);
        tvNomeClienteConfirma = findViewById(R.id.tvNomeClienteConfirma);
        tvCartaoConfirma = findViewById(R.id.tvCartaoConfirma);
        tvMesConfirma = findViewById(R.id.tvMesConfirma);
        tvEstabelecimentoConfirma = findViewById(R.id.tvEstabelecimentoConfirma);
        tvCnpjConfirma = findViewById(R.id.tvCnpjConfirma);
        btnConfirmarTransacao = findViewById(R.id.btnConfirmarTransacao);
        btnCorrigirTransacao = findViewById(R.id.btnCorrigirTransacao);

        final Intent intent = getIntent();
        if (intent != null) {
            String nomeCliente = intent.getStringExtra("nome");
            String valorPedidoStr = intent.getStringExtra("valor_pedido");
            String parcelasSel = intent.getStringExtra("nparcelas_selecionada");
            String valorParcelaStr = intent.getStringExtra("Val_parcela_float");
            String cartaoNum = intent.getStringExtra("codcarteira");
            String mesCorrente = intent.getStringExtra("mes_corrente");
            String nomeFantasia = intent.getStringExtra("nome_fantasia");
            String cnpjStr = intent.getStringExtra("cnpj");

            tvNomeClienteConfirma.setText(nomeCliente != null ? nomeCliente : "");
            tvCartaoConfirma.setText(formatCardNumber(cartaoNum));
            tvMesConfirma.setText(mesCorrente != null ? mesCorrente : "");
            tvEstabelecimentoConfirma.setText(nomeFantasia != null ? nomeFantasia : "");
            tvCnpjConfirma.setText(cnpjStr != null ? cnpjStr : "");

            double valorTotal = 0.0;
            try {
                if (valorPedidoStr != null && !valorPedidoStr.isEmpty()) {
                    valorTotal = Double.parseDouble(valorPedidoStr.replace(",", "."));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
            tvValorTotalConfirma.setText(currencyFormat.format(valorTotal));

            int qParc = 1;
            try {
                if (parcelasSel != null && !parcelasSel.isEmpty()) {
                    qParc = Integer.parseInt(parcelasSel);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (qParc > 1 && valorParcelaStr != null && !valorParcelaStr.isEmpty()) {
                double valParc = 0.0;
                try {
                    valParc = Double.parseDouble(valorParcelaStr.replace(",", "."));
                } catch (Exception e) {
                    valParc = valorTotal / qParc;
                }
                tvParcelasConfirma.setText(qParc + "x de " + currencyFormat.format(valParc));
            } else {
                tvParcelasConfirma.setText("À vista (1x de " + currencyFormat.format(valorTotal) + ")");
            }
        }

        // Action: Voltar e Corrigir (Retorna à tela de lançamento mantendo os dados preenchidos)
        btnCorrigirTransacao.setOnClickListener(v -> finish());

        // Action: Confirmar e Efetivar Lançamento
        btnConfirmarTransacao.setOnClickListener(v -> {
            Intent nextIntent = new Intent(ActivityConfirmaLancamento.this, MainActivityFotoCupom.class);
            if (intent != null && intent.getExtras() != null) {
                nextIntent.putExtras(intent.getExtras());
            }
            startActivity(nextIntent);
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private String formatCardNumber(String number) {
        if (number == null || number.isEmpty()) return "";
        String cleanNumber = number.replace(" ", "");
        StringBuilder formatted = new StringBuilder();
        int len = cleanNumber.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(" ");
            }
            formatted.append(cleanNumber.charAt(i));
        }
        return formatted.toString();
    }
}
