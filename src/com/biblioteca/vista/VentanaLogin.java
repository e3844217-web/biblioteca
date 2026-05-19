package com.biblioteca.vista;

import com.biblioteca.modelo.Biblioteca;
import javax.swing.*;
import java.awt.*;

public class VentanaLogin extends JFrame {

    private final Biblioteca biblioteca = Biblioteca.getInstancia();

    // Componentes
    private JTextField txtNombre;
    private JTextField txtEmail;       // solo para registro
    private JButton btnLogin;
    private JButton btnRegistrar;
    private JLabel lblEstado;

    public VentanaLogin() {
        setTitle("Biblioteca de Juegos - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);   // centra en pantalla
        setResizable(false);

        initComponentes();
    }

    private void initComponentes() {
        // Panel principal con padding
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Título
        JLabel titulo = new JLabel("🎮 Biblioteca de Juegos", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        // Nombre
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        panel.add(new JLabel("Nombre:"), gbc);
        txtNombre = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtNombre, gbc);

        // Email (solo registro)
        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Email (registro):"), gbc);
        txtEmail = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtEmail, gbc);

        // Botones
        btnLogin     = new JButton("Iniciar Sesión");
        btnRegistrar = new JButton("Registrarse");

        gbc.gridy = 3; gbc.gridx = 0;
        panel.add(btnLogin, gbc);
        gbc.gridx = 1;
        panel.add(btnRegistrar, gbc);

        // Etiqueta de estado/error
        lblEstado = new JLabel("", SwingConstants.CENTER);
        lblEstado.setForeground(Color.RED);
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(lblEstado, gbc);

        add(panel);

        // ── Acciones ──────────────────────────────────────────
        btnLogin.addActionListener(e -> accionLogin());
        btnRegistrar.addActionListener(e -> accionRegistrar());
    }

    private void accionLogin() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            lblEstado.setText("Escribe tu nombre.");
            return;
        }
        if (biblioteca.iniciarSesion(nombre)) {
            // Abrir ventana principal y cerrar login
            new VentanaPrincipal().setVisible(true);
            dispose();
        } else {
            lblEstado.setText("Usuario no encontrado. Regístrate primero.");
        }
    }

    private void accionRegistrar() {
        String nombre = txtNombre.getText().trim();
        String email  = txtEmail.getText().trim();
        if (nombre.isEmpty() || email.isEmpty()) {
            lblEstado.setText("Completa nombre y email.");
            return;
        }
        if (biblioteca.registrarUsuario(nombre, email)) {
            lblEstado.setForeground(new Color(0, 150, 0));
            lblEstado.setText("¡Registrado! Ahora inicia sesión.");
        } else {
            lblEstado.setForeground(Color.RED);
            lblEstado.setText("El nombre ya existe.");
        }
    }

    // ── Main de arranque ─────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaLogin().setVisible(true));
    }
}