package com.example.mapsunir;

import android.app.Activity;
import android.location.Address;
import android.location.Geocoder;

import java.util.List;
import java.util.Locale;

public class EnderecoHelper {

    public interface OnEnderecoListener {
        void onResultado(String endereco);
    }

    @SuppressWarnings("deprecation")
    public static void buscarEndereco(Activity activity, double latitude, double longitude, OnEnderecoListener listener) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String endereco = "Endereço indisponível";
                try {
                    Geocoder geocoder = new Geocoder(activity, Locale.getDefault());
                    List<Address> lista = geocoder.getFromLocation(latitude, longitude, 1);
                    if (lista != null && !lista.isEmpty()) {
                        String linha = lista.get(0).getAddressLine(0);
                        if (linha != null && !linha.isEmpty()) {
                            endereco = linha;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                String resultado = endereco;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        listener.onResultado(resultado);
                    }
                });
            }
        }).start();
    }
}
