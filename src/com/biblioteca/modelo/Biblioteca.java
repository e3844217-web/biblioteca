package com.biblioteca.modelo;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class Biblioteca implements Serializable {
    private static final long serialVersionUID = 1L;
    private static Biblioteca instancia;
    
    private Map<String, Usuario> usuarios;
    private Map<String, Juego> juegos;
    private Usuario usuarioActual;
    
    private static final String ARCHIVO_DATOS = "biblioteca_datos.dat";
    
    private Biblioteca() {
        usuarios = new HashMap<>();
        juegos = new HashMap<>();
        usuarioActual = null;
        cargarDatos();
        

        if (juegos.isEmpty()) {
            inicializarJuegosEjemplo();
        }
    }
    public static Biblioteca getInstancia() {
        if (instancia == null) {
            instancia = new Biblioteca();
        }
        return instancia;
    }
    
    
    public boolean registrarUsuario(String nombre, String email) {
        for (Usuario u : usuarios.values()) {
            if (u.getNombre().equalsIgnoreCase(nombre)) {
                return false;
            }
        }
        
        Usuario nuevoUsuario = new Usuario(nombre, email);
        usuarios.put(nuevoUsuario.getId(), nuevoUsuario);
        guardarDatos();
        return true;
    }
    
    public boolean iniciarSesion(String nombre) {
        for (Usuario u : usuarios.values()) {
            if (u.getNombre().equalsIgnoreCase(nombre)) {
                usuarioActual = u;
                return true;
            }
        }
        return false;
    }
    
    public void cerrarSesion() {
        usuarioActual = null;
    }
    
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
    
    public boolean hayUsuarioActivo() {
        return usuarioActual != null;
    }
    
    public boolean agregarJuego(Juego juego) {
        if (juego != null && !juegos.containsKey(juego.getId())) {
            juegos.put(juego.getId(), juego);
            guardarDatos();
            return true;
        }
        return false;
    }
    
    public boolean eliminarJuego(String juegoId) {
        if (juegos.containsKey(juegoId)) {
            juegos.remove(juegoId);
            
            for (Usuario u : usuarios.values()) {
                u.eliminarJuego(juegoId);
            }
            
            guardarDatos();
            return true;
        }
        return false;
    }
    
    public boolean agregarJuegoAUsuario(String juegoId) {
        if (usuarioActual != null && juegos.containsKey(juegoId)) {
            boolean agregado = usuarioActual.agregarJuego(juegoId);
            if (agregado) {
                if (usuarioActual.getCantidadJuegos() % 5 == 0) {
                    usuarioActual.subirNivel();
                }
                guardarDatos();
            }
            return agregado;
        }
        return false;
    }
    
    public boolean eliminarJuegoDeUsuario(String juegoId) {
        if (usuarioActual != null) {
            boolean eliminado = usuarioActual.eliminarJuego(juegoId);
            if (eliminado) {
                guardarDatos();
            }
            return eliminado;
        }
        return false;
    }
    
    // Obtener juego por ID
    public Juego obtenerJuego(String juegoId) {
        return juegos.get(juegoId);
    }
    
    // Obtener todos los juegos disponibles
    public List<Juego> obtenerTodosLosJuegos() {
        return new ArrayList<>(juegos.values());
    }
    
    // Obtener juegos del usuario actual
    public List<Juego> obtenerJuegosDelUsuario() {
        if (usuarioActual == null) {
            return new ArrayList<>();
        }
        
        return usuarioActual.getJuegosIds().stream()
                .map(id -> juegos.get(id))
                .filter(juego -> juego != null)
                .collect(Collectors.toList());
    }
    
    // ==================== COMPRA DE JUEGOS ====================
    
    public boolean comprarJuego(String juegoId) {
        if (usuarioActual == null) {
            return false;
        }
        
        Juego juego = juegos.get(juegoId);
        if (juego == null || usuarioActual.tieneJuego(juegoId)) {
            return false;
        }
        
        // Intentar comprar
        if (juego.getPrecio() == 0 || usuarioActual.comprarJuego(juego.getPrecio())) {
            usuarioActual.agregarJuego(juegoId);
            
            // Subir nivel cada 5 juegos
            if (usuarioActual.getCantidadJuegos() % 5 == 0) {
                usuarioActual.subirNivel();
            }
            
            guardarDatos();
            return true;
        }
        
        return false;
    }
    
    // ==================== BÚSQUEDA Y FILTROS ====================
    
    public List<Juego> buscarJuegos(String termino) {
        String terminoLower = termino.toLowerCase();
        return juegos.values().stream()
                .filter(j -> j.getTitulo().toLowerCase().contains(terminoLower) ||
                           j.getDesarrollador().toLowerCase().contains(terminoLower) ||
                           j.getGenero().toLowerCase().contains(terminoLower))
                .collect(Collectors.toList());
    }
    
    public List<Juego> filtrarPorGenero(String genero) {
        if (genero.equals("Todos")) {
            return obtenerTodosLosJuegos();
        }
        return juegos.values().stream()
                .filter(j -> j.getGenero().equals(genero))
                .collect(Collectors.toList());
    }
    
    // ==================== ESTADÍSTICAS ====================
    
    public int getTotalJuegosDisponibles() {
        return juegos.size();
    }
    
    public int getTotalJuegosUsuario() {
        return usuarioActual != null ? usuarioActual.getCantidadJuegos() : 0;
    }
    
    public double getValorTotalBibliotecaUsuario() {
        if (usuarioActual == null) {
            return 0;
        }
        
        return usuarioActual.getJuegosIds().stream()
                .map(id -> juegos.get(id))
                .filter(juego -> juego != null)
                .mapToDouble(Juego::getPrecio)
                .sum();
    }
    
    // ==================== PERSISTENCIA ====================
    
    private void guardarDatos() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ARCHIVO_DATOS))) {
            oos.writeObject(usuarios);
            oos.writeObject(juegos);
        } catch (IOException e) {
            System.err.println("Error al guardar: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("unchecked")
    private void cargarDatos() {
        File archivo = new File(ARCHIVO_DATOS);
        if (archivo.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(ARCHIVO_DATOS))) {
                usuarios = (Map<String, Usuario>) ois.readObject();
                juegos = (Map<String, Juego>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error al cargar: " + e.getMessage());
                usuarios = new HashMap<>();
                juegos = new HashMap<>();
            }
        }
    }
    
    // ==================== DATOS DE EJEMPLO ====================
    
    private void inicializarJuegosEjemplo() {
        Juego j1 = new Juego("Minecraft", "Aventura", 29.99, "Mojang");
        j1.setDescripcion("Juego de construcción y aventuras");
        
        Juego j2 = new Juego("Fortnite", "Acción", 0.0, "Epic Games");
        j2.setDescripcion("Battle Royale gratuito");
        
        Juego j3 = new Juego("The Witcher 3", "RPG", 39.99, "CD Projekt Red");
        j3.setDescripcion("RPG de mundo abierto épico");
        
        Juego j4 = new Juego("FIFA 24", "Deportes", 59.99, "EA Sports");
        j4.setDescripcion("Simulador de fútbol");
        
        Juego j5 = new Juego("Among Us", "Puzzle", 5.99, "InnerSloth");
        j5.setDescripcion("Juego de deducción social");
        
        agregarJuego(j1);
        agregarJuego(j2);
        agregarJuego(j3);
        agregarJuego(j4);
        agregarJuego(j5);
    }
}