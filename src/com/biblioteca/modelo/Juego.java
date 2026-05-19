package com.biblioteca.modelo;

import java.io.Serializable;


public class Juego implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String id;
    private String titulo;
    private String genero;
    private double precio;
    private String desarrollador;
    private int anioLanzamiento;
    private String descripcion;
    
    public Juego(String titulo, String genero, double precio, String desarrollador) {
        this.id = "GAME_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
        this.titulo = titulo;
        this.genero = genero;
        this.precio = precio;
        this.desarrollador = desarrollador;
        this.anioLanzamiento = 2024;
        this.descripcion = "";
    }
    
    public String getPrecioFormato() {
        if (precio == 0) {
            return "GRATIS";
        }
        return String.format("$%.2f", precio);
    }
    
    public String getId() {
        return id;
    }
    
    public String getTitulo() {
        return titulo;
    }
    
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
    
    public String getGenero() {
        return genero;
    }
    
    public void setGenero(String genero) {
        this.genero = genero;
    }
    
    public double getPrecio() {
        return precio;
    }
    
    public void setPrecio(double precio) {
        this.precio = precio;
    }
    
    public String getDesarrollador() {
        return desarrollador;
    }
    
    public void setDesarrollador(String desarrollador) {
        this.desarrollador = desarrollador;
    }
    
    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }
    
    public void setAnioLanzamiento(int anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    @Override
    public String toString() {
        return titulo + " - " + genero + " (" + getPrecioFormato() + ")";
    }
}