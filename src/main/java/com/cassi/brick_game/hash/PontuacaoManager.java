package com.cassi.brick_game.hash;


import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PontuacaoManager {
    private static PontuacaoManager instance;
    private HashMap<Integer, String> pontuacoes;
    private SharedPreferences prefs;
    private static final String PREF_NAME = "pontuacoes_game";
    private static final String PONTUACOES_COUNT = "pontuacoes_count";

    private PontuacaoManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        pontuacoes = new HashMap<>();
        carregarPontuacoes();
    }

    public static synchronized PontuacaoManager getInstance(Context context) {
        if (instance == null) {
            instance = new PontuacaoManager(context);
        }
        return instance;
    }

    // Adicionar nova pontuação
    public void adicionarPontuacaoAtual(int pontos) {
        // Usar timestamp como chave única
        long timestamp = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String dataAtual = sdf.format(new Date());
        String registro = pontos + "|" + dataAtual;

        // Salvar no HashMap
        pontuacoes.put((int) (timestamp % Integer.MAX_VALUE), registro);

        // Salvar no SharedPreferences
        salvarPontuacoes();
    }

    // Obter todas as pontuações
    public HashMap<Integer, String> getTodasPontuacoes() {
        return new HashMap<>(pontuacoes);
    }

    // Obter pontuação mais alta
    public int getPontuacaoMaisAlta() {
        int maisAlta = 0;
        for (String registro : pontuacoes.values()) {
            String[] partes = registro.split("\\|");
            if (partes.length > 0) {
                try {
                    int pontos = Integer.parseInt(partes[0]);
                    if (pontos > maisAlta) {
                        maisAlta = pontos;
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }
        return maisAlta;
    }

    // Obter pontuações ordenadas (maior para menor)
    public List<String> getPontuacoesOrdenadas() {
        List<PontuacaoEntry> entries = new ArrayList<>();

        // Converter HashMap para lista de objetos
        for (String registro : pontuacoes.values()) {
            String[] partes = registro.split("\\|");
            if (partes.length >= 2) {
                try {
                    int pontos = Integer.parseInt(partes[0]);
                    String data = partes[1];
                    entries.add(new PontuacaoEntry(pontos, data));
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }

        // Ordenar por pontos (decrescente)
        Collections.sort(entries, (o1, o2) -> Integer.compare(o2.pontos, o1.pontos));

        // Converter para lista de strings formatadas
        List<String> resultado = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            PontuacaoEntry entry = entries.get(i);
            resultado.add(String.format("%dº - %d pontos (%s)",
                    i + 1, entry.pontos, entry.data));
        }

        return resultado;
    }

    // Classe auxiliar para armazenar pontuações
    private static class PontuacaoEntry {
        int pontos;
        String data;

        PontuacaoEntry(int pontos, String data) {
            this.pontos = pontos;
            this.data = data;
        }
    }

    // Salvar no SharedPreferences SEM Gson
    private void salvarPontuacoes() {
        SharedPreferences.Editor editor = prefs.edit();

        // Primeiro, salvar o número total de pontuações
        editor.putInt(PONTUACOES_COUNT, pontuacoes.size());

        // Salvar cada pontuação individualmente
        int index = 0;
        for (Map.Entry<Integer, String> entry : pontuacoes.entrySet()) {
            String key = "pontuacao_" + index;
            String value = entry.getKey() + ":" + entry.getValue();
            editor.putString(key, value);
            index++;
        }

        editor.apply();
    }

    // Carregar do SharedPreferences SEM Gson
    private void carregarPontuacoes() {
        pontuacoes.clear();

        int count = prefs.getInt(PONTUACOES_COUNT, 0);

        for (int i = 0; i < count; i++) {
            String key = "pontuacao_" + i;
            String value = prefs.getString(key, "");

            if (!value.isEmpty()) {
                // Formato: chave:valor
                int separatorIndex = value.indexOf(':');
                if (separatorIndex > 0) {
                    try {
                        int hashKey = Integer.parseInt(value.substring(0, separatorIndex));
                        String registro = value.substring(separatorIndex + 1);
                        pontuacoes.put(hashKey, registro);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // Método alternativo mais simples usando apenas strings
    public void adicionarPontuacaoSimples(int pontos) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String dataAtual = sdf.format(new Date());
        String registro = dataAtual + "=" + pontos;

        // Salvar como string única
        String pontuacoesAnteriores = prefs.getString("pontuacoes_simples", "");
        if (pontuacoesAnteriores.isEmpty()) {
            pontuacoesAnteriores = registro;
        } else {
            pontuacoesAnteriores += ";" + registro;
        }

        prefs.edit().putString("pontuacoes_simples", pontuacoesAnteriores).apply();
    }

    // Obter pontuações do método simples
    public List<String> getPontuacoesSimples() {
        String pontuacoesString = prefs.getString("pontuacoes_simples", "");
        List<String> resultado = new ArrayList<>();

        if (!pontuacoesString.isEmpty()) {
            String[] registros = pontuacoesString.split(";");

            // Converter para lista de objetos para ordenar
            List<PontuacaoEntry> entries = new ArrayList<>();
            for (String registro : registros) {
                String[] partes = registro.split("=");
                if (partes.length == 2) {
                    try {
                        int pontos = Integer.parseInt(partes[1]);
                        entries.add(new PontuacaoEntry(pontos, partes[0]));
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }

            // Ordenar
            Collections.sort(entries, (o1, o2) -> Integer.compare(o2.pontos, o1.pontos));

            // Format
            for (int i = 0; i < Math.min(entries.size(), 10); i++) {
                PontuacaoEntry entry = entries.get(i);
                resultado.add(String.format("%dº - %d pontos (%s)",
                        i + 1, entry.pontos, entry.data));
            }
        }

        return resultado;
    }

    // Limpar todas as pontuações
    public void limparPontuacoes() {
        pontuacoes.clear();
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }
}