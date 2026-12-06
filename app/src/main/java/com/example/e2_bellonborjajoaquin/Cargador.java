package com.example.e2_bellonborjajoaquin;

import java.util.ArrayList;

public class Cargador {
    private int id;
    private String nombre;
    private String operador;
    private double latitud;
    private double longitud;
    private Double potenciaKw;
    private ArrayList<String> conectores;

    public Cargador(int id, String nombre, String operador, double latitud, double longitud, Double potenciaKw, ArrayList<String> conectores) {
        this.id = id;
        this.nombre = nombre;
        this.operador = operador;
        this.latitud = latitud;
        this.longitud = longitud;
        this.potenciaKw = potenciaKw;
        this.conectores = conectores;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getOperador() {
        return operador;
    }

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public Double getPotenciaKw() {
        return potenciaKw;
    }

    public ArrayList<String> getConectores() {
        return conectores;
    }
}