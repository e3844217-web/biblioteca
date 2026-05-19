package com.biblioteca.vista;

import com.biblioteca.modelo.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaMiBiblioteca extends JFrame {

    private Biblioteca biblioteca = Biblioteca.getInstancia();
    private JTable tablaJuegos;
    private DefaultTableModel modeloTabla;
    private JLabel lblResumen;

    public VentanaMiBiblioteca() {
        setTitle("Mi Biblioteca");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarMisJuegos();
    }

    private void initComponentes() {
        // ── Encabezado ───────────────────────────────────────
        Usuario u = biblioteca.getUsuarioActual();
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(new Color(20, 80, 40));
        encabezado.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel titulo = new JLabel("📚 Biblioteca de " + u.getNombre());
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setForeground(Color.WHITE);

        lblResumen = new JLabel();
        lblResumen.setForeground(Color.LIGHT_GRAY);
        actualizarResumen();

        encabezado.add(titulo,    BorderLayout.WEST);
        encabezado.add(lblResumen,BorderLayout.EAST);

        // ── Tabla ────────────────────────────────────────────
        String[] cols = {"Título","Género","Precio","Desarrollador"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaJuegos = new JTable(modeloTabla);
        tablaJuegos.setRowHeight(24);

        // ── Botones inferiores ───────────────────────────────
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnEliminar  = new JButton("🗑 Eliminar de mi biblioteca");
        JButton btnVolver    = new JButton("← Volver al catálogo");
        JButton btnAgregarSaldo = new JButton("💳 Agregar saldo");

        panelBotones.add(btnAgregarSaldo);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVolver);

        // ── Ensamblaje ───────────────────────────────────────
        add(encabezado,               BorderLayout.NORTH);
        add(new JScrollPane(tablaJuegos), BorderLayout.CENTER);
        add(panelBotones,             BorderLayout.SOUTH);

        // ── Listeners ────────────────────────────────────────
        btnEliminar.addActionListener(e -> accionEliminar());

        btnVolver.addActionListener(e -> {
            new VentanaPrincipal().setVisible(true);
            dispose();
        });

        btnAgregarSaldo.addActionListener(e -> {
            String entrada = JOptionPane.showInputDialog(this,
                "¿Cuánto saldo deseas agregar?", "Agregar Saldo",
                JOptionPane.QUESTION_MESSAGE);
            try {
                double cantidad = Double.parseDouble(entrada);
                biblioteca.getUsuarioActual().agregarSaldo(cantidad);
                actualizarResumen();
                JOptionPane.showMessageDialog(this, "✅ Saldo agregado.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Cantidad inválida.");
            }
        });
    }

    private void cargarMisJuegos() {
        modeloTabla.setRowCount(0);
        List<Juego> misJuegos = biblioteca.obtenerJuegosDelUsuario();
        for (Juego j : misJuegos) {
            modeloTabla.addRow(new Object[]{
                j.getTitulo(), j.getGenero(),
                j.getPrecioFormato(), j.getDesarrollador()
            });
        }
    }

    private void accionEliminar() {
        int fila = tablaJuegos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un juego.");
            return;
        }
        String titulo = (String) modeloTabla.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar \"" + titulo + "\" de tu biblioteca?",
            "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Juego juego = biblioteca.obtenerTodosLosJuegos().stream()
                    .filter(j -> j.getTitulo().equals(titulo))
                    .findFirst().orElse(null);
            if (juego != null) {
                biblioteca.eliminarJuegoDeUsuario(juego.getId());
                cargarMisJuegos();
                actualizarResumen();
            }
        }
    }

    private void actualizarResumen() {
        Usuario u = biblioteca.getUsuarioActual();
        lblResumen.setText(
            "Nivel " + u.getNivel() +
            "  |  " + u.getCantidadJuegos() + " juegos  |  " +
            "Saldo: $" + String.format("%.2f", u.getSaldo())
        );
    }
}