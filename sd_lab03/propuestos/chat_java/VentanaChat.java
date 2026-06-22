// VentanaChat.java

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * Ventana principal del chat Multicast.
 * Diseño tipo mensajería moderna con burbujas de mensaje.
 */
public class VentanaChat extends JFrame {

    // ── Conexión y hilo ──────────────────────────────────────────────────────
    public Conex   conexion;
    Thread         threadLector;
    int            puerto;
    String         nombreUsuario;

    // ── Paleta de colores ────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(18,  18,  24);
    private static final Color BG_PANEL      = new Color(26,  26,  36);
    private static final Color BG_INPUT      = new Color(36,  36,  50);
    private static final Color BUBBLE_SELF   = new Color(99,  87, 255);
    private static final Color BUBBLE_OTHER  = new Color(42,  42,  58);
    private static final Color TEXT_PRIMARY  = new Color(240, 240, 250);
    private static final Color TEXT_MUTED    = new Color(130, 130, 160);
    private static final Color ACCENT        = new Color(99,  87, 255);
    private static final Color ACCENT_HOVER  = new Color(120, 110, 255);
    private static final Color STATUS_GREEN  = new Color(72, 199, 142);
    private static final Color STATUS_RED    = new Color(240, 80,  80);

    // ── Componentes UI ───────────────────────────────────────────────────────
    private JPanel      panelMensajes;
    private JScrollPane scrollMensajes;
    private JTextField  campoTexto;
    private JButton     botonEnviar;
    private JLabel      etiquetaEstado;
    private JLabel      etiquetaNombre;
    private JPanel      indicadorEstado;

    // ── Constructor ──────────────────────────────────────────────────────────
    public VentanaChat(int puerto) {
        this.puerto = puerto;
        this.nombreUsuario = pedirNombre();
        construirUI();
        conectar();
    }

    // ── Pedir nombre al iniciar ──────────────────────────────────────────────
    private String pedirNombre() {
        JTextField campo = new JTextField(20);
        campo.setBackground(BG_INPUT);
        campo.setForeground(TEXT_PRIMARY);
        campo.setCaretColor(TEXT_PRIMARY);
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(BG_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel label = new JLabel("¿Cómo te llamas?");
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panel.add(label, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
            null, panel, "Sala Multicast",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        String nombre = campo.getText().trim();
        if (result != JOptionPane.OK_OPTION || nombre.isEmpty()) {
            nombre = "Usuario" + (int)(Math.random() * 1000);
        }
        return nombre;
    }

    // ── Construir la interfaz ─────────────────────────────────────────────────
    private void construirUI() {
        setTitle("Chat Multicast — " + nombreUsuario);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 700);
        setMinimumSize(new Dimension(380, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(construirHeader(),  BorderLayout.NORTH);
        add(construirCentro(),  BorderLayout.CENTER);
        add(construirInput(),   BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel construirHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(50, 50, 70)),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        // Avatar circular + nombre
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);

        JLabel avatar = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String inicial = "G";
                int x = (getWidth()  - fm.stringWidth(inicial)) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(inicial, x, y);
            }
        };
        avatar.setPreferredSize(new Dimension(40, 40));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel titulo = new JLabel("Sala Grupal");
        titulo.setForeground(TEXT_PRIMARY);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 15));

        etiquetaEstado = new JLabel("Conectando...");
        etiquetaEstado.setForeground(TEXT_MUTED);
        etiquetaEstado.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        infoPanel.add(titulo);
        infoPanel.add(etiquetaEstado);
        izq.add(avatar);
        izq.add(infoPanel);

        // Indicador de estado (círculo verde/rojo)
        indicadorEstado = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        indicadorEstado.setPreferredSize(new Dimension(10, 10));
        indicadorEstado.setBackground(STATUS_RED);
        indicadorEstado.setOpaque(false);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        der.setOpaque(false);
        der.add(indicadorEstado);

        // Nombre de usuario pequeño abajo a la derecha
        etiquetaNombre = new JLabel("Tú: " + nombreUsuario);
        etiquetaNombre.setForeground(TEXT_MUTED);
        etiquetaNombre.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        der.add(Box.createHorizontalStrut(8));
        der.add(etiquetaNombre);

        header.add(izq,  BorderLayout.WEST);
        header.add(der,  BorderLayout.EAST);
        return header;
    }

    // ── Panel central de mensajes ─────────────────────────────────────────────
    private JScrollPane construirCentro() {
        panelMensajes = new JPanel();
        panelMensajes.setLayout(new BoxLayout(panelMensajes, BoxLayout.Y_AXIS));
        panelMensajes.setBackground(BG_DARK);
        panelMensajes.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        scrollMensajes = new JScrollPane(panelMensajes);
        scrollMensajes.setBackground(BG_DARK);
        scrollMensajes.setBorder(null);
        scrollMensajes.getViewport().setBackground(BG_DARK);
        scrollMensajes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMensajes.getVerticalScrollBar().setUnitIncrement(16);
        scrollMensajes.getVerticalScrollBar().setBackground(BG_DARK);

        // Estilizar scrollbar
        scrollMensajes.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor     = new Color(70, 70, 100);
                trackColor     = BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int o) { return botonInvisible(); }
            @Override protected JButton createIncreaseButton(int o) { return botonInvisible(); }
            private JButton botonInvisible() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
            }
        });

        return scrollMensajes;
    }

    // ── Barra de entrada ──────────────────────────────────────────────────────
    private JPanel construirInput() {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(BG_PANEL);
        contenedor.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(50, 50, 70)),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        campoTexto = new JTextField();
        campoTexto.setBackground(BG_INPUT);
        campoTexto.setForeground(TEXT_PRIMARY);
        campoTexto.setCaretColor(TEXT_PRIMARY);
        campoTexto.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campoTexto.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        // Placeholder
        campoTexto.setText("Escribe un mensaje...");
        campoTexto.setForeground(TEXT_MUTED);
        campoTexto.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (campoTexto.getText().equals("Escribe un mensaje...")) {
                    campoTexto.setText("");
                    campoTexto.setForeground(TEXT_PRIMARY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (campoTexto.getText().isEmpty()) {
                    campoTexto.setText("Escribe un mensaje...");
                    campoTexto.setForeground(TEXT_MUTED);
                }
            }
        });
        campoTexto.addActionListener(e -> enviarMensaje());

        botonEnviar = new JButton("➤") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? ACCENT_HOVER : ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String txt = getText();
                int x = (getWidth()  - fm.stringWidth(txt)) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(txt, x, y);
            }
        };
        botonEnviar.setPreferredSize(new Dimension(44, 44));
        botonEnviar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        botonEnviar.setBorderPainted(false);
        botonEnviar.setContentAreaFilled(false);
        botonEnviar.setFocusPainted(false);
        botonEnviar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonEnviar.addActionListener(e -> enviarMensaje());

        contenedor.add(campoTexto,  BorderLayout.CENTER);
        contenedor.add(Box.createHorizontalStrut(8), BorderLayout.EAST);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setOpaque(false);
        derecha.add(Box.createHorizontalStrut(8));
        derecha.add(botonEnviar);
        contenedor.add(derecha, BorderLayout.EAST);

        return contenedor;
    }

    // ── Agregar burbuja de mensaje ────────────────────────────────────────────
    private void agregarBurbuja(String remitente, String texto, boolean esMio) {
        JPanel fila = new JPanel(new FlowLayout(
            esMio ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 3
        ));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel burbuja = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(esMio ? BUBBLE_SELF : BUBBLE_OTHER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            }
        };
        burbuja.setLayout(new BoxLayout(burbuja, BoxLayout.Y_AXIS));
        burbuja.setOpaque(false);
        burbuja.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        int maxAncho = (int)(scrollMensajes.getViewport().getWidth() * 0.72);
        if (maxAncho < 180) maxAncho = 260;

        if (!esMio) {
            JLabel lblNombre = new JLabel(remitente);
            lblNombre.setForeground(ACCENT_HOVER);
            lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
            burbuja.add(lblNombre);
            burbuja.add(Box.createVerticalStrut(3));
        }

        // Texto con wrap automático
        JTextArea lblTexto = new JTextArea(texto);
        lblTexto.setEditable(false);
        lblTexto.setOpaque(false);
        lblTexto.setForeground(TEXT_PRIMARY);
        lblTexto.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTexto.setLineWrap(true);
        lblTexto.setWrapStyleWord(true);
        lblTexto.setFocusable(false);
        lblTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTexto.setMaximumSize(new Dimension(maxAncho - 24, Integer.MAX_VALUE));
        lblTexto.setPreferredSize(null);
        lblTexto.setSize(new Dimension(maxAncho - 24, Short.MAX_VALUE));
        int alturaPreferida = lblTexto.getPreferredSize().height;
        lblTexto.setPreferredSize(new Dimension(maxAncho - 24, alturaPreferida));

        burbuja.add(lblTexto);
        burbuja.setMaximumSize(new Dimension(maxAncho, Integer.MAX_VALUE));

        fila.add(esMio ? Box.createHorizontalStrut(60) : new JLabel(""));
        fila.add(burbuja);
        if (esMio) fila.add(Box.createHorizontalStrut(4));

        panelMensajes.add(fila);
        panelMensajes.add(Box.createVerticalStrut(4));
        panelMensajes.revalidate();
        panelMensajes.repaint();

        // Scroll al fondo
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollMensajes.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    // ── Mensaje de sistema (conectado, desconectado, etc.) ────────────────────
    public void agregarMensajeSistema(String texto) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER));
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel label = new JLabel(texto);
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            BorderFactory.createEmptyBorder(3, 10, 3, 10)
        ));

        fila.add(label);
        panelMensajes.add(fila);
        panelMensajes.add(Box.createVerticalStrut(6));
        panelMensajes.revalidate();
    }

    // ── Mostrar mensaje recibido (llamado desde HiloLecturaStream) ────────────
    public void mostrarMensajeRecibido(String remitente, String texto) {
        SwingUtilities.invokeLater(() -> agregarBurbuja(remitente, texto, false));
    }

    // ── Enviar mensaje ────────────────────────────────────────────────────────
    private void enviarMensaje() {
        String texto = campoTexto.getText().trim();
        if (texto.isEmpty() || texto.equals("Escribe un mensaje...")) return;
        if (conexion == null) {
            agregarMensajeSistema("No estás conectado.");
            return;
        }

        conexion.enviaMensaje(new Mensj("Mensaje", nombreUsuario + "|" + texto));
        agregarBurbuja("Tú", texto, true);
        campoTexto.setText("");
        campoTexto.setForeground(TEXT_PRIMARY);
    }

    // ── Conectar al grupo Multicast ───────────────────────────────────────────
    public void conectar() {
        conexion = new Conex(puerto);
        if (conexion.correcto) {
            indicadorEstado.setBackground(STATUS_GREEN);
            etiquetaEstado.setText("Puerto " + puerto + " · Multicast activo");
            agregarMensajeSistema("✓ Conectado a la sala");

            threadLector = new Thread(new HiloLecturaStream(this));
            threadLector.setDaemon(true);
            threadLector.start();
        } else {
            indicadorEstado.setBackground(STATUS_RED);
            etiquetaEstado.setText("Error de conexión");
            agregarMensajeSistema("✗ No se pudo conectar");
        }
    }

    // ── Desconectar ───────────────────────────────────────────────────────────
    public void desconectar() {
        SwingUtilities.invokeLater(() -> {
            indicadorEstado.setBackground(STATUS_RED);
            etiquetaEstado.setText("Desconectado");
            agregarMensajeSistema("✗ Desconectado de la sala");
        });

        if (threadLector != null) {
            threadLector.interrupt();
            threadLector = null;
        }
        if (conexion != null) {
            conexion.cerrar();
            conexion = null;
        }
    }
}