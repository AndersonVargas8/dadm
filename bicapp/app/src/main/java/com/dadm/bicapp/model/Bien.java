package com.dadm.bicapp.model;

public class Bien {
    private String tipoLugar;
    private String departamento;
    private String municipio;
    private String nombreLugar;
    private String descripcion;
    private String direccionFisica;
    private double latitud;
    private double longitud;
    private String fuente;

    public Bien(String tipoLugar, String departamento, String municipio,
                String nombreLugar, String descripcion, String direccionFisica,
                double latitud, double longitud, String fuente) {
        this.tipoLugar = tipoLugar;
        this.departamento = departamento;
        this.municipio = municipio;
        this.nombreLugar = nombreLugar;
        this.descripcion = descripcion;
        this.direccionFisica = direccionFisica;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fuente = fuente;
    }

    public String getTipoLugar() { return tipoLugar; }
    public String getDepartamento() { return departamento; }
    public String getMunicipio() { return municipio; }
    public String getNombreLugar() { return nombreLugar; }
    public String getDescripcion() { return descripcion; }
    public String getDireccionFisica() { return direccionFisica; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public String getFuente() { return fuente; }
}
