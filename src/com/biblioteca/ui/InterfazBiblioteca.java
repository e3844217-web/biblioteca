    package com.biblioteca.ui;

import com.biblioteca.modelo.Biblioteca;
import com.biblioteca.modelo.Juego;
import com.biblioteca.modelo.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Interfaz gráfica de la biblioteca de juegos
 */
public class InterfazBiblioteca extends JFrame {
    
    private final Biblioteca biblioteca;
    
    // Componentes de la interfaz
    private JLabel lblUsuario;
    private JLabel lblSaldo;
    private JLabel lblCantidadJuegos;
    
    private JTable tablaTodosJuegos;
    private JTable tablaMisJuegos;
    private DefaultTableModel modeloTodosJuegos;
    private DefaultTableModel modeloMisJuegos;
    
    private JTextField txtBuscar;
    private JComboBox<String> cmbGenero;
    
    public InterfazBiblioteca() {
        biblioteca = Biblioteca.getInstancia();
        
        // Verificar usuario
        if (!biblioteca.hayUsuarioActivo()) {
            mostrarDialogoLogin();
        }
        
        configurarVentana();
        crearInterfaz();
        actualizarTablas();
    }
    
    private void configurarVentana() {
        setTitle("📚 Biblioteca de Juegos");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 240, 240));
    }
    
    private void crearInterfaz() {
        setLayout(new BorderLayout(10, 10));
        
        // Panel superior
        add(crearPanelSuperior(), BorderLayout.NORTH);
        
        // Panel central con pestañas
        add(crearPanelCentral(), BorderLayout.CENTER);
    }
    
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(52, 73, 94));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Título
        JLabel lblTitulo = new JLabel("📚 BIBLIOTECA DE JUEGOS");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(Color.WHITE);
        
        // Panel de información del usuario
        JPanel panelUsuario = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelUsuario.setOpaque(false);
        
        Usuario usuario = biblioteca.getUsuarioActual();
        
        lblUsuario = new JLabel("👤 " + usuario.getNombre() + " (Nv." + usuario.getNivel() + ")");
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 14));
        lblUsuario.setForeground(Color.WHITE);
        
        lblSaldo = new JLabel(String.format("💰 $%.2f", usuario.getSaldo()));
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 14));
        lblSaldo.setForeground(new Color(46, 204, 113));
        
        lblCantidadJuegos = new JLabel("🎮 " + usuario.getCantidadJuegos() + " juegos");
        lblCantidadJuegos.setFont(new Font("Arial", Font.BOLD, 14));
        lblCantidadJuegos.setForeground(new Color(52, 152, 219));
        
        JButton btnAgregarSaldo = crearBoton("➕ Agregar Saldo", new Color(46, 204, 113));
        btnAgregarSaldo.addActionListener(e -> agregarSaldo());
        
        JButton btnCerrarSesion = crearBoton("🚪 Salir", new Color(231, 76, 60));
        btnCerrarSesion.addActionListener(e -> System.exit(0));
        
        panelUsuario.add(lblUsuario);
        panelUsuario.add(lblSaldo);
        panelUsuario.add(lblCantidadJuegos);
        panelUsuario.add(btnAgregarSaldo);
        panelUsuario.add(btnCerrarSesion);
        
        panel.add(lblTitulo, BorderLayout.WEST);
        panel.add(panelUsuario, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel crearPanelCentral() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Pestaña: Todos los juegos
        tabbedPane.addTab("🏪 Todos los Juegos", crearPanelTodosJuegos());
        
        // Pestaña: Mis juegos
        tabbedPane.addTab("📚 Mis Juegos", crearPanelMisJuegos());
        
        // Pestaña: Agregar/Eliminar juegos
        tabbedPane.addTab("⚙️ Gestionar Juegos", crearPanelGestionJuegos());
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(tabbedPane);
        return panel;
    }
    
    private JPanel crearPanelTodosJuegos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel de búsqueda y filtros
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JLabel lblBuscar = new JLabel("🔍 Buscar:");
        txtBuscar = new JTextField(20);
        txtBuscar.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JButton btnBuscar = crearBoton("Buscar", new Color(52, 152, 219));
        btnBuscar.addActionListener(e -> buscarJuegos());
        
        JLabel lblFiltro = new JLabel("Género:");
        String[] generos = {"Todos", "Acción", "Aventura", "RPG", "Estrategia", 
                           "Deportes", "Simulación", "Puzzle", "Horror"};
        cmbGenero = new JComboBox<>(generos);
        cmbGenero.addActionListener(e -> filtrarPorGenero());
        
        panelBusqueda.add(lblBuscar);
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(Box.createHorizontalStrut(20));
        panelBusqueda.add(lblFiltro);
        panelBusqueda.add(cmbGenero);
        
        // Tabla de juegos
        String[] columnas = {"ID", "Título", "Género", "Precio", "Desarrollador"};
        modeloTodosJuegos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaTodosJuegos = new JTable(modeloTodosJuegos);
        tablaTodosJuegos.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaTodosJuegos.setRowHeight(25);
        tablaTodosJuegos.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaTodosJuegos.getColumnModel().getColumn(0).setPreferredWidth(50);
        
        JScrollPane scroll = new JScrollPane(tablaTodosJuegos);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnComprar = crearBoton("💰 Comprar Juego", new Color(46, 204, 113));
        btnComprar.addActionListener(e -> comprarJuego());
        
        JButton btnAgregar = crearBoton("➕ Agregar Gratis", new Color(52, 152, 219));
        btnAgregar.addActionListener(e -> agregarJuegoGratis());
        
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(149, 165, 166));
        btnActualizar.addActionListener(e -> actualizarTablas());
        
        panelBotones.add(btnComprar);
        panelBotones.add(btnAgregar);
        panelBotones.add(btnActualizar);
        
        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelMisJuegos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Información
        JLabel lblInfo = new JLabel("📚 Estos son los juegos en tu biblioteca personal");
        lblInfo.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Tabla de mis juegos
        String[] columnas = {"ID", "Título", "Género", "Precio", "Desarrollador"};
        modeloMisJuegos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaMisJuegos = new JTable(modeloMisJuegos);
        tablaMisJuegos.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaMisJuegos.setRowHeight(25);
        tablaMisJuegos.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablaMisJuegos.getColumnModel().getColumn(0).setPreferredWidth(50);
        
        JScrollPane scroll = new JScrollPane(tablaMisJuegos);
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnJugar = crearBoton("▶️ Jugar", new Color(52, 152, 219));
        btnJugar.addActionListener(e -> jugarJuego());
        
        JButton btnEliminar = crearBoton("🗑️ Eliminar de Mi Biblioteca", new Color(231, 76, 60));
        btnEliminar.addActionListener(e -> eliminarJuegoDeUsuario());
        
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(149, 165, 166));
        btnActualizar.addActionListener(e -> actualizarTablas());
        
        panelBotones.add(btnJugar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnActualizar);
        
        panel.add(lblInfo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelGestionJuegos() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel de agregar juego
        JPanel panelAgregar = new JPanel();
        panelAgregar.setLayout(new BoxLayout(panelAgregar, BoxLayout.Y_AXIS));
        panelAgregar.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
            "➕ Agregar Nuevo Juego a la Biblioteca",
            0, 0, new Font("Arial", Font.BOLD, 14), new Color(46, 204, 113)
        ));
        
        JTextField txtTitulo = crearCampoTexto("Título del juego:");
        JTextField txtGenero = crearCampoTexto("Género:");
        JTextField txtPrecio = crearCampoTexto("Precio:");
        JTextField txtDesarrollador = crearCampoTexto("Desarrollador:");
        
        panelAgregar.add(txtTitulo);
        panelAgregar.add(Box.createRigidArea(new Dimension(0, 10)));
        panelAgregar.add(txtGenero);
        panelAgregar.add(Box.createRigidArea(new Dimension(0, 10)));
        panelAgregar.add(txtPrecio);
        panelAgregar.add(Box.createRigidArea(new Dimension(0, 10)));
        panelAgregar.add(txtDesarrollador);
        panelAgregar.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JButton btnAgregarJuego = crearBoton("➕ Agregar Juego a la Biblioteca", new Color(46, 204, 113));
        btnAgregarJuego.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAgregarJuego.addActionListener(e -> {
            String titulo = txtTitulo.getText().trim();
            String genero = txtGenero.getText().trim();
            String precioStr = txtPrecio.getText().trim();
            String desarrollador = txtDesarrollador.getText().trim();
            
            if (titulo.isEmpty() || genero.isEmpty() || precioStr.isEmpty() || desarrollador.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Todos los campos son obligatorios", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                double precio = Double.parseDouble(precioStr);
                Juego nuevoJuego = new Juego(titulo, genero, precio, desarrollador);
                
                if (biblioteca.agregarJuego(nuevoJuego)) {
                    JOptionPane.showMessageDialog(this, 
                        "✅ Juego agregado exitosamente a la biblioteca", 
                        "Éxito", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    txtTitulo.setText("");
                    txtGenero.setText("");
                    txtPrecio.setText("");
                    txtDesarrollador.setText("");
                    
                    actualizarTablas();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Error al agregar el juego", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, 
                    "El precio debe ser un número válido", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panelAgregar.add(btnAgregarJuego);
        
        // Panel de eliminar juego
        JPanel panelEliminar = new JPanel(new BorderLayout(10, 10));
        panelEliminar.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(231, 76, 60), 2),
            "🗑️ Eliminar Juego de la Biblioteca",
            0, 0, new Font("Arial", Font.BOLD, 14), new Color(231, 76, 60)
        ));
        
        JLabel lblInfoEliminar = new JLabel(
            "<html>⚠️ <b>ADVERTENCIA:</b> Al eliminar un juego de la biblioteca, " +
            "se eliminará para TODOS los usuarios.<br>" +
            "Selecciona un juego de la tabla 'Todos los Juegos' y presiona el botón.</html>"
        );
        lblInfoEliminar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton btnEliminarJuego = crearBoton("🗑️ Eliminar Juego Seleccionado", new Color(231, 76, 60));
        btnEliminarJuego.addActionListener(e -> eliminarJuegoDeBiblioteca());
        
        panelEliminar.add(lblInfoEliminar, BorderLayout.CENTER);
        panelEliminar.add(btnEliminarJuego, BorderLayout.SOUTH);
        
        // Panel contenedor
        JPanel contenedor = new JPanel(new GridLayout(2, 1, 15, 15));
        contenedor.add(panelAgregar);
        contenedor.add(panelEliminar);
        
        panel.add(contenedor, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JTextField crearCampoTexto(String label) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        
        JTextField txt = new JTextField();
        txt.setFont(new Font("Arial", Font.PLAIN, 14));
        txt.setPreferredSize(new Dimension(0, 30));
        
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(txt, BorderLayout.CENTER);
        
        return txt;
    }
    
    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(180, 35));
        return btn;
    }
    
    private void actualizarTablas() {
        // Actualizar tabla de todos los juegos
        modeloTodosJuegos.setRowCount(0);
        for (Juego juego : biblioteca.obtenerTodosLosJuegos()) {
            modeloTodosJuegos.addRow(new Object[]{
                juego.getId(),
                juego.getTitulo(),
                juego.getGenero(),
                juego.getPrecioFormato(),
                juego.getDesarrollador()
            });
        }
        
        // Actualizar tabla de mis juegos
        modeloMisJuegos.setRowCount(0);
        for (Juego juego : biblioteca.obtenerJuegosDelUsuario()) {
            modeloMisJuegos.addRow(new Object[]{
                juego.getId(),
                juego.getTitulo(),
                juego.getGenero(),
                juego.getPrecioFormato(),
                juego.getDesarrollador()
            });
        }
        
        // Actualizar información del usuario
        Usuario usuario = biblioteca.getUsuarioActual();
        lblUsuario.setText("👤 " + usuario.getNombre() + " (Nv." + usuario.getNivel() + ")");
        lblSaldo.setText(String.format("💰 $%.2f", usuario.getSaldo()));
        lblCantidadJuegos.setText("🎮 " + usuario.getCantidadJuegos() + " juegos");
    }
    
    private void comprarJuego() {
        int filaSeleccionada = tablaTodosJuegos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Selecciona un juego de la tabla", 
                "Información", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String juegoId = (String) modeloTodosJuegos.getValueAt(filaSeleccionada, 0);
        Juego juego = biblioteca.obtenerJuego(juegoId);
        
        if (biblioteca.getUsuarioActual().tieneJuego(juegoId)) {
            JOptionPane.showMessageDialog(this, 
                "Ya tienes este juego en tu biblioteca", 
                "Información", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            String.format("¿Comprar '%s' por %s?", juego.getTitulo(), juego.getPrecioFormato()),
            "Confirmar Compra",
            JOptionPane.YES_NO_OPTION);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (biblioteca.comprarJuego(juegoId)) {
                JOptionPane.showMessageDialog(this,
                    "✅ ¡Compra exitosa!\nEl juego se agregó a tu biblioteca",
                    "Compra Realizada",
                    JOptionPane.INFORMATION_MESSAGE);
                actualizarTablas();
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Saldo insuficiente\nAgrega más saldo para comprar este juego",
                    "Saldo Insuficiente",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void agregarJuegoGratis() {
        int filaSeleccionada = tablaTodosJuegos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Selecciona un juego de la tabla", 
                "Información", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String juegoId = (String) modeloTodosJuegos.getValueAt(filaSeleccionada, 0);
        
        if (biblioteca.agregarJuegoAUsuario(juegoId)) {
            JOptionPane.showMessageDialog(this,
                "✅ Juego agregado a tu biblioteca",
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE);
            actualizarTablas();
        } else {
            JOptionPane.showMessageDialog(this,
                "Ya tienes este juego",
                "Información",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void eliminarJuegoDeUsuario() {
        int filaSeleccionada = tablaMisJuegos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Selecciona un juego de tu biblioteca", 
                "Información", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String juegoId = (String) modeloMisJuegos.getValueAt(filaSeleccionada, 0);
        String titulo = (String) modeloMisJuegos.getValueAt(filaSeleccionada, 1);
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Eliminar '" + titulo + "' de tu biblioteca?",
            "Confirmar Eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (biblioteca.eliminarJuegoDeUsuario(juegoId)) {
                JOptionPane.showMessageDialog(this,
                    "✅ Juego eliminado de tu biblioteca",
                    "Eliminado",
                    JOptionPane.INFORMATION_MESSAGE);
                actualizarTablas();
            }
        }
    }
    
    private void eliminarJuegoDeBiblioteca() {
        int filaSeleccionada = tablaTodosJuegos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Selecciona un juego de la tabla 'Todos los Juegos'", 
                "Información", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String juegoId = (String) modeloTodosJuegos.getValueAt(filaSeleccionada, 0);
        String titulo = (String) modeloTodosJuegos.getValueAt(filaSeleccionada, 1);
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "⚠️ ¿ELIMINAR '" + titulo + "' de la biblioteca?\n" +
            "Este juego se eliminará para TODOS los usuarios.",
            "⚠️ CONFIRMAR ELIMINACIÓN",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (biblioteca.eliminarJuego(juegoId)) {
                JOptionPane.showMessageDialog(this,
                    "✅ Juego eliminado de la biblioteca",
                    "Eliminado",
                    JOptionPane.INFORMATION_MESSAGE);
                actualizarTablas();
            }
        }
    }
    
    private void jugarJuego() {
        int filaSeleccionada = tablaMisJuegos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Selecciona un juego", 
                "Información", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        String titulo = (String) modeloMisJuegos.getValueAt(filaSeleccionada, 1);
        JOptionPane.showMessageDialog(this, 
            "🎮 Iniciando " + titulo + "...", 
            "Jugar", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void agregarSaldo() {
        String input = JOptionPane.showInputDialog(this,
            "Ingresa la cantidad a agregar:",
            "Agregar Saldo",
            JOptionPane.QUESTION_MESSAGE);
        
        if (input != null && !input.isEmpty()) {
            try {
                double cantidad = Double.parseDouble(input);
                if (cantidad > 0) {
                    biblioteca.getUsuarioActual().agregarSaldo(cantidad);
                    actualizarTablas();
                    JOptionPane.showMessageDialog(this,
                        String.format("✅ Se agregaron $%.2f a tu saldo", cantidad),
                        "Saldo Agregado",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "La cantidad debe ser mayor a 0",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Cantidad inválida",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void buscarJuegos() {
        String termino = txtBuscar.getText().trim();
        if (termino.isEmpty()) {
            actualizarTablas();
            return;
        }
        
        modeloTodosJuegos.setRowCount(0);
        for (Juego juego : biblioteca.buscarJuegos(termino)) {
            modeloTodosJuegos.addRow(new Object[]{
                juego.getId(),
                juego.getTitulo(),
                juego.getGenero(),
                juego.getPrecioFormato(),
                juego.getDesarrollador()
            });
        }
    }
    
    private void filtrarPorGenero() {
        String genero = (String) cmbGenero.getSelectedItem();
        
        modeloTodosJuegos.setRowCount(0);
        for (Juego juego : biblioteca.filtrarPorGenero(genero)) {
            modeloTodosJuegos.addRow(new Object[]{
                juego.getId(),
                juego.getTitulo(),
                juego.getGenero(),
                juego.getPrecioFormato(),
                juego.getDesarrollador()
            });
        }
    }
    
    private void mostrarDialogoLogin() {
        JDialog dialogo = new JDialog(this, "Iniciar Sesión", true);
        dialogo.setSize(400, 250);
        dialogo.setLocationRelativeTo(null);
        dialogo.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        JLabel lblTitulo = new JLabel("📚 BIBLIOTECA DE JUEGOS");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextField txtNombre = new JTextField();
        txtNombre.setMaximumSize(new Dimension(300, 30));
        txtNombre.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JButton btnLogin = crearBoton("Iniciar Sesión", new Color(46, 204, 113));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            if (!nombre.isEmpty()) {
                if (biblioteca.iniciarSesion(nombre)) {
                    dialogo.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialogo,
                        "Usuario no encontrado",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        JButton btnRegistrar = crearBoton("Registrar Nuevo Usuario", new Color(52, 152, 219));
        btnRegistrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegistrar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            if (!nombre.isEmpty()) {
                String email = JOptionPane.showInputDialog(dialogo, "Ingresa tu email:");
                if (email != null && !email.isEmpty()) {
                    if (biblioteca.registrarUsuario(nombre, email)) {
                        biblioteca.iniciarSesion(nombre);
                        dialogo.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialogo,
                            "El usuario ya existe",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        
        panel.add(lblTitulo);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(new JLabel("Nombre de usuario:"));
        panel.add(txtNombre);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(btnLogin);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(btnRegistrar);
        
        dialogo.add(panel);
        dialogo.setVisible(true);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            InterfazBiblioteca ventana = new InterfazBiblioteca();
            ventana.setVisible(true);
        });
    }
}