package com.biblioteca.vista;

import com.biblioteca.modelo.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private Biblioteca biblioteca = Biblioteca.getInstancia();

    private JTable tablaJuegos;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JComboBox<String> cmbGenero;
    private JLabel lblUsuario;
    private JLabel lblSaldo;

    public VentanaPrincipal() {
        setTitle("Catálogo de Juegos");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponentes();
        cargarJuegos(biblioteca.obtenerTodosLosJuegos());
    }

    private void initComponentes() {
        // ── Barra superior (info usuario) ───────────────────
        JPanel barraTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barraTop.setBackground(new Color(30, 30, 60));

        lblUsuario = new JLabel("👤 " + biblioteca.getUsuarioActual().getNombre()
                + "  |  Nivel " + biblioteca.getUsuarioActual().getNivel());
        lblUsuario.setForeground(Color.WHITE);

        lblSaldo = new JLabel("💰 $" + String.format("%.2f", biblioteca.getUsuarioActual().getSaldo()));
        lblSaldo.setForeground(Color.GREEN);

        JButton btnMiBiblioteca = new JButton("Mi Biblioteca");
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");

        barraTop.add(lblUsuario);
        barraTop.add(Box.createHorizontalStrut(20));
        barraTop.add(lblSaldo);
        barraTop.add(Box.createHorizontalStrut(20));
        barraTop.add(btnMiBiblioteca);
        barraTop.add(btnCerrarSesion);

        // ── Panel de filtros ────────────────────────────────
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtBuscar = new JTextField(15);
        cmbGenero = new JComboBox<>(new String[]{
            "Todos","Acción","Aventura","RPG","Deportes","Puzzle"
        });
        JButton btnBuscar = new JButton("Buscar");
        JButton btnFiltrar = new JButton("Filtrar");

        panelFiltros.add(new JLabel("Buscar:"));
        panelFiltros.add(txtBuscar);
        panelFiltros.add(btnBuscar);
        panelFiltros.add(new JLabel("  Género:"));
        panelFiltros.add(cmbGenero);
        panelFiltros.add(btnFiltrar);

        // ── Tabla de juegos ─────────────────────────────────
        String[] columnas = {"Título","Género","Precio","Desarrollador","Descripción"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaJuegos = new JTable(modeloTabla);
        tablaJuegos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaJuegos.setRowHeight(24);

        JScrollPane scroll = new JScrollPane(tablaJuegos);

        // ── Panel de acciones ────────────────────────────────
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnComprar = new JButton("🛒 Comprar / Agregar");
        panelAcciones.add(btnComprar);

        // ── Ensamblaje ───────────────────────────────────────
        add(barraTop,      BorderLayout.NORTH);
        add(panelFiltros,  BorderLayout.BEFORE_FIRST_LINE); // encima del centro
        // Para que queden apilados usamos un panel central:
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(panelFiltros, BorderLayout.NORTH);
        centro.add(scroll,       BorderLayout.CENTER);
        centro.add(panelAcciones,BorderLayout.SOUTH);
        add(barraTop, BorderLayout.NORTH);
        add(centro,   BorderLayout.CENTER);

        // ── Listeners ────────────────────────────────────────
        btnBuscar.addActionListener(e ->
            cargarJuegos(biblioteca.buscarJuegos(txtBuscar.getText().trim())));

        btnFiltrar.addActionListener(e ->
            cargarJuegos(biblioteca.filtrarPorGenero((String) cmbGenero.getSelectedItem())));

        btnComprar.addActionListener(e -> accionComprar());

        btnMiBiblioteca.addActionListener(e -> {
            new VentanaMiBiblioteca().setVisible(true);
            dispose();
        });

        btnCerrarSesion.addActionListener(e -> {
            biblioteca.cerrarSesion();
            new VentanaLogin().setVisible(true);
            dispose();
        });
    }

    private void cargarJuegos(List<Juego> lista) {
        modeloTabla.setRowCount(0);   // limpiar
        for (Juego j : lista) {
            modeloTabla.addRow(new Object[]{
                j.getTitulo(),
                j.getGenero(),
                j.getPrecioFormato(),
                j.getDesarrollador(),
                j.getDescripcion()
            });
        }
    }

    private void accionComprar() {
        int fila = tablaJuegos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un juego primero.");
            return;
        }

        // Obtener el juego según el título mostrado
        String titulo = (String) modeloTabla.getValueAt(fila, 0);
        Juego juego = biblioteca.obtenerTodosLosJuegos().stream()
                .filter(j -> j.getTitulo().equals(titulo))
                .findFirst().orElse(null);

        if (juego == null) return;

        if (biblioteca.getUsuarioActual().tieneJuego(juego.getId())) {
            JOptionPane.showMessageDialog(this, "Ya tienes este juego.");
            return;
        }

        boolean ok = biblioteca.comprarJuego(juego.getId());
        if (ok) {
            JOptionPane.showMessageDialog(this,
                "✅ ¡" + juego.getTitulo() + " añadido a tu biblioteca!");
            // Actualizar saldo en pantalla
            lblSaldo.setText("💰 $" + String.format("%.2f",
                biblioteca.getUsuarioActual().getSaldo()));
        } else {
            JOptionPane.showMessageDialog(this,
                "❌ Saldo insuficiente ($" +
                String.format("%.2f", biblioteca.getUsuarioActual().getSaldo()) + ")");
        }
    }
}