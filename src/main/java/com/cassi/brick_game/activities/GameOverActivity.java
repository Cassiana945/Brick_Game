package com.cassi.brick_game.activities;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cassi.brick_game.R;
import com.cassi.brick_game.hash.PontuacaoManager;

import java.util.List;


public class GameOverActivity extends AppCompatActivity {

    ImageView btnJogar, btnSair, btnHistorico;
    ImageView imgTrofeu;
    TextView textPontos, textRecorde;
    LinearLayout layoutHistorico;
    ScrollView scrollHistorico;
    Button btnFecharHistorico, btnLimparHistorico;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.game_over_activity);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        btnJogar = findViewById(R.id.jogar);
        btnSair = findViewById(R.id.sair);
        imgTrofeu = findViewById(R.id.trofeu);
        textPontos = findViewById(R.id.pontos);
        textRecorde = findViewById(R.id.recorde);
        btnHistorico = findViewById(R.id.btnHistorico);
        layoutHistorico = findViewById(R.id.layoutHistorico);
        scrollHistorico = findViewById(R.id.scrollHistorico);
        btnFecharHistorico = findViewById(R.id.btnFecharHistorico);
        btnLimparHistorico = findViewById(R.id.btnLimparHistorico);

        Intent i = getIntent();
        int pontos = i.getIntExtra("pontos", 0);

        if (pontos >= 240) { // Mudei para >= caso tenha mais pontos
            imgTrofeu.setVisibility(View.VISIBLE);
        } else {
            imgTrofeu.setVisibility(View.GONE);
        }

        textPontos.setText(String.valueOf(pontos));

        // Obter e mostrar pontuação mais alta
        PontuacaoManager pontuacaoManager = PontuacaoManager.getInstance(this);
        int recorde = pontuacaoManager.getPontuacaoMaisAlta();
        textRecorde.setText("Recorde: " + recorde);

        // Configurar botão do histórico
        btnHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarHistorico();
            }
        });

        // Configurar botão fechar histórico
        btnFecharHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scrollHistorico.setVisibility(View.GONE);
            }
        });

        // Configurar botão limpar histórico
        btnLimparHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limparHistorico();
            }
        });

        btnJogar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GameOverActivity.this, GameActivity.class);
                startActivity(intent);
                finish();
            }
        });

        btnSair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishAffinity();
            }
        });
    }

    private void mostrarHistorico() {
        layoutHistorico.removeAllViews();

        PontuacaoManager pontuacaoManager = PontuacaoManager.getInstance(this);

        // Usando o método ordenado que já formata as strings
        List<String> historico = pontuacaoManager.getPontuacoesOrdenadas();

        if (historico.isEmpty()) {
            TextView tvVazio = new TextView(this);
            tvVazio.setText("Nenhuma pontuação registrada");
            tvVazio.setTextColor(Color.WHITE);
            tvVazio.setTextSize(16);
            tvVazio.setGravity(Gravity.CENTER);
            tvVazio.setPadding(0, 20, 0, 20);
            layoutHistorico.addView(tvVazio);
        } else {
            for (String registro : historico) {
                TextView tvPontuacao = new TextView(this);
                tvPontuacao.setText(registro);
                tvPontuacao.setTextColor(Color.WHITE);
                tvPontuacao.setTextSize(18);
                tvPontuacao.setPadding(20, 15, 20, 15);
                tvPontuacao.setBackgroundResource(R.drawable.border_item_historico);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(20, 10, 20, 10);
                tvPontuacao.setLayoutParams(params);

                layoutHistorico.addView(tvPontuacao);
            }
        }

        scrollHistorico.setVisibility(View.VISIBLE);
    }

    private void limparHistorico() {
        new AlertDialog.Builder(this)
                .setTitle("Limpar Histórico")
                .setMessage("Tem certeza que deseja limpar todo o histórico de pontuações?")
                .setPositiveButton("Sim", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        PontuacaoManager pontuacaoManager = PontuacaoManager.getInstance(GameOverActivity.this);
                        pontuacaoManager.limparPontuacoes();
                        scrollHistorico.setVisibility(View.GONE);
                        // Atualizar recorde
                        int recorde = pontuacaoManager.getPontuacaoMaisAlta();
                        textRecorde.setText("Recorde: " + recorde);
                        Toast.makeText(GameOverActivity.this, "Histórico limpo!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Não", null)
                .show();
    }
}