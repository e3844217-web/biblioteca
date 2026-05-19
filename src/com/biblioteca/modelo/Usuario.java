package com.biblioteca.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String id;
    private String nombre;
    private String email;
    private final List<String> juegosIds; 
    private double saldo;
    private int nivel;
    
    public Usuario(String nombre, String email) {
        this.id = "USER_" + System.currentTimeMillis();
        this.nombre = nombre;
        this.email = email;
        this.juegosIds = new ArrayList<>();
        this.saldo = 100.0; 
        this.nivel = 1;
    }
    
    // Agregar juego al usuario
    public boolean agregarJuego(String juegoId) {
        if (!juegosIds.contains(juegoId)) {
            juegosIds.add(juegoId);
            return true;
        }
        return false;
    }
    
    // Eliminar juego del usuario
    public boolean eliminarJuego(String juegoId) {
        return juegosIds.remove(juegoId);
    }
    
    // Verificar si tiene un juego
    public boolean tieneJuego(String juegoId) {
        return juegosIds.contains(juegoId);
    }
    
    // Comprar juego
    public boolean comprarJuego(double precio) {
        if (saldo >= precio) {
            saldo -= precio;
            return true;
        }
        return false;
    }
    
    public void agregarSaldo(double cantidad) {
        if (cantidad > 0) {
            saldo += cantidad;
        }
    }
    
    public void subirNivel() {
        nivel++;
    }
    
    public String getId() {
        return id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public List<String> getJuegosIds() {
        return new ArrayList<>(juegosIds);
    }
    
    public double getSaldo() {
        return saldo;
    }
    
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
    
    public int getNivel() {
        return nivel;
    }
    
    public void setNivel(int nivel) {
        this.nivel = nivel;
    }
    
    public int getCantidadJuegos() {
        return juegosIds.size();
    }
    
    @Override
    public String toString() {
        return nombre + " (Nivel " + nivel + ") - " + juegosIds.size() + " juegos";
    }
}