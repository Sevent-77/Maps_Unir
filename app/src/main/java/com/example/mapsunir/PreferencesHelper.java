package com.example.mapsunir;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class PreferencesHelper {

    private static final String SHARED_PREFS = "sharedPrefs";
    private static final String KEY_PONTOS = "pontos";
    private SharedPreferences sharedPreferences;

    public PreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(SHARED_PREFS, Context.MODE_PRIVATE);
    }

    public void salvarPontos(ArrayList<Ponto> listaPontos) {
        JSONArray jsonArray = new JSONArray();
        try {
            for (Ponto ponto : listaPontos) {
                JSONObject obj = new JSONObject();
                obj.put("titulo", ponto.getTitulo());
                obj.put("categoria", ponto.getCategoria());
                obj.put("descricao", ponto.getDescricao());
                obj.put("latitude", ponto.getLatitude());
                obj.put("longitude", ponto.getLongitude());
                jsonArray.put(obj);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PONTOS, jsonArray.toString());
        editor.apply();
    }

    public ArrayList<Ponto> carregarPontos() {
        ArrayList<Ponto> lista = new ArrayList<>();
        String json = sharedPreferences.getString(KEY_PONTOS, "[]");

        try {
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Ponto ponto = new Ponto(
                        obj.getString("titulo"),
                        obj.getString("categoria"),
                        obj.getString("descricao"),
                        obj.getDouble("latitude"),
                        obj.getDouble("longitude")
                );
                lista.add(ponto);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return lista;
    }
}
