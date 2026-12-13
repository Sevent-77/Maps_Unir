package com.example.mapsunir;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class BussolaHelper {

    private Sensor bussola;
    private Sensor acelerometro;
    private SensorManager sensorManager;
    private SensorEventListener sensorEventListener;

    private float ultimoGrau = 0f;
    private float valoresBussola[] = new float[3];
    private float valoresGravidade[] = new float[3];
    private float angulosDeOrientacao[] = new float[3];
    private float matrizDeRotacao[] = new float[9];

    private boolean temBussola = false;
    private boolean temGravidade = false;
    private boolean sensoresDisponiveis = false;

    public BussolaHelper(Context context, ImageView imageView, TextView textBussola) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            bussola = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        if (bussola != null && acelerometro != null) {
            sensoresDisponiveis = true;
            Log.d("Sensor", "Sensores encontrados");
        } else {
            Log.d("Sensor", "Sensores não encontrados");
            textBussola.setText("Sensor indisponível");
            Toast.makeText(context, "Sensor de bússola indisponível!", Toast.LENGTH_LONG).show();
            return;
        }

        sensorEventListener = new SensorEventListener() {
            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {

            }

            @Override
            public void onSensorChanged(SensorEvent event) {
                switch (event.sensor.getType()) {
                    case Sensor.TYPE_MAGNETIC_FIELD:
                        valoresBussola = event.values.clone();
                        temBussola = true;
                        break;
                    case Sensor.TYPE_ACCELEROMETER:
                        valoresGravidade = event.values.clone();
                        temGravidade = true;
                        break;
                }

                if (!temBussola || !temGravidade) {
                    return;
                }

                if (SensorManager.getRotationMatrix(matrizDeRotacao, null, valoresGravidade, valoresBussola)) {
                    SensorManager.getOrientation(matrizDeRotacao, angulosDeOrientacao);
                    double radiano = angulosDeOrientacao[0];
                    float grauAtual = (float) (Math.toDegrees(radiano) + 360) % 360;
                    int grau = Math.round(grauAtual) % 360;

                    textBussola.setText(grau + "° · " + getDirecao(grau));

                    RotateAnimation rotateAnimation = new RotateAnimation(ultimoGrau, -grauAtual,
                            RotateAnimation.RELATIVE_TO_SELF, 0.5f, RotateAnimation.RELATIVE_TO_SELF, 0.5f);
                    rotateAnimation.setDuration(50);
                    rotateAnimation.setFillAfter(true);
                    imageView.startAnimation(rotateAnimation);
                    ultimoGrau = -grauAtual;
                }
            }
        };
    }

    public void registrar() {
        if (sensoresDisponiveis) {
            sensorManager.registerListener(sensorEventListener, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
            sensorManager.registerListener(sensorEventListener, bussola, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    public void desregistrar() {
        if (sensoresDisponiveis) {
            sensorManager.unregisterListener(sensorEventListener);
        }
    }

    private String getDirecao(int grau) {
        if (grau >= 338 || grau < 23) return "Norte";
        if (grau < 68) return "Nordeste";
        if (grau < 113) return "Leste";
        if (grau < 158) return "Sudeste";
        if (grau < 203) return "Sul";
        if (grau < 248) return "Sudoeste";
        if (grau < 293) return "Oeste";
        return "Noroeste";
    }
}
