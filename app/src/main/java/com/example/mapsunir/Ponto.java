package com.example.mapsunir;

public class Ponto {

    private String titulo;
    private String categoria;
    private String descricao;
    private double latitude;
    private double longitude;

    public Ponto(String titulo, String categoria, String descricao, double latitude, double longitude) {
        this.titulo = titulo;
        this.categoria = categoria;
        this.descricao = descricao;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
