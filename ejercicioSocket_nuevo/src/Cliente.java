import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * Cliente con interfaz gráfica Swing - Playlist de Música
 * @author Gabriel Hidalgo (GUI por Claude)
 */
public class Cliente extends JFrame {

    // ── Constantes de conexión ──────────────────────────────────────────────
    private static final String HOST   = "127.0.0.1";
    private static final int    PUERTO = 5000;

    // ── Red ─────────────────────────────────────────────────────────────────
    private Socket           socket;
    private DataInputStream  in;
    private DataOutputStream out;
    private String           nombreUsuario;

    // ── Colores ─────────────────────────────────────────────────────────────
    private static final Color COLOR_FONDO     = new Color(18, 18, 30);
    private static final Color COLOR_PANEL     = new Color(28, 28, 45);
    private static final Color COLOR_ACENTO    = new Color(138, 43, 226);
    private static final Color COLOR_ACENTO2   = new Color(100, 200, 255);
    private static final Color COLOR_TEXTO     = new Color(220, 220, 235);
    private static final Color COLOR_SERVIDOR  = new Color(150, 255, 150);
    private static final Color COLOR_USUARIO   = new Color(200, 180, 255);

    // ── Componentes ──────────────────────────────────────────────────────────
    private JTextArea  areaChat;
    private JTextField campoRuta;
    private JTextField campoEliminar;
    private JLabel     lblEstado;
    private JLabel     lblCancionActual;

    public Cliente(String usuario) {
        this.nombreUsuario = usuario;
        construirUI();
        conectar();
    }

    private void construirUI() {
        setTitle("♪ Playlist de Música — " + nombreUsuario);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 580);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(COLOR_FONDO);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        root.add(crearEncabezado(), BorderLayout.NORTH);

        JSplitPane centro = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                crearPanelChat(), crearPanelControles());
        centro.setDividerLocation(460);
        centro.setDividerSize(5);
        centro.setBackground(COLOR_FONDO);
        root.add(centro, BorderLayout.CENTER);

        root.add(crearPie(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                enviarComando("EXIT");
                cerrarConexion();
            }
        });
    }

    private JPanel crearEncabezado() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_PANEL);
        p.setBorder(new CompoundBorder(
                new LineBorder(COLOR_ACENTO, 1, true),
                new EmptyBorder(10, 15, 10, 15)));

        JLabel titulo = new JLabel("♪  PLAYLIST DE MÚSICA");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(COLOR_ACENTO2);
        p.add(titulo, BorderLayout.WEST);

        lblCancionActual = new JLabel("Sin reproducción");
        lblCancionActual.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblCancionActual.setForeground(new Color(180, 180, 200));
        p.add(lblCancionActual, BorderLayout.EAST);

        return p;
    }

    private JPanel crearPanelChat() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(COLOR_FONDO);

        JLabel lbl = new JLabel("  📋 Respuestas del servidor");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(COLOR_TEXTO);
        p.add(lbl, BorderLayout.NORTH);

        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setBackground(COLOR_PANEL);
        areaChat.setForeground(COLOR_SERVIDOR);
        areaChat.setFont(new Font("Consolas", Font.PLAIN, 13));
        areaChat.setLineWrap(true);
        areaChat.setWrapStyleWord(true);
        areaChat.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(areaChat);
        scroll.setBorder(new LineBorder(COLOR_ACENTO, 1, true));
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }

    private JPanel crearPanelControles() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COLOR_FONDO);
        p.setBorder(new EmptyBorder(0, 8, 0, 0));

        p.add(crearSeccion("➕ AGREGAR CANCIÓN"));
        campoRuta = crearCampo("Ruta del archivo .mp3");
        p.add(campoRuta);
        p.add(Box.createVerticalStrut(5));
        p.add(crearBoton("Agregar", e -> {
            String ruta = campoRuta.getText().trim();
            if (!ruta.isEmpty() && !ruta.equals("Ruta del archivo .mp3")) {
                enviarComando("AGREGAR " + ruta);
                campoRuta.setText("");
            } else {
                mostrarMensaje("[!] Ingresá una ruta de archivo.");
            }
        }));

        p.add(Box.createVerticalStrut(14));

        p.add(crearSeccion("🗑 ELIMINAR CANCIÓN"));
        campoEliminar = crearCampo("Número (Ej: 2)");
        p.add(campoEliminar);
        p.add(Box.createVerticalStrut(5));
        p.add(crearBoton("Eliminar", e -> {
            String num = campoEliminar.getText().trim();
            if (!num.isEmpty() && !num.equals("Número (Ej: 2)")) {
                enviarComando("ELIMINAR " + num);
                campoEliminar.setText("");
            } else {
                mostrarMensaje("[!] Ingresá el número de la canción.");
            }
        }));

        p.add(Box.createVerticalStrut(14));

        p.add(crearSeccion("🎵 REPRODUCCIÓN"));
        p.add(crearBoton("▶  Reproducir",  e -> enviarComando("REPRODUCIR")));
        p.add(Box.createVerticalStrut(5));
        p.add(crearBoton("⏸  Pausar",      e -> enviarComando("PAUSAR")));
        p.add(Box.createVerticalStrut(5));
        p.add(crearBoton("⏭  Siguiente",   e -> enviarComando("SIGUIENTE")));
        p.add(Box.createVerticalStrut(5));
        p.add(crearBoton("⏮  Anterior",    e -> enviarComando("ANTERIOR")));

        p.add(Box.createVerticalStrut(14));

        p.add(crearSeccion("🔍 CONSULTAS"));
        p.add(crearBoton("📄 Ver Playlist",    e -> enviarComandoVER()));
        p.add(Box.createVerticalStrut(5));
        p.add(crearBoton("🔢 Total canciones", e -> enviarComando("TOTAL")));

        p.add(Box.createVerticalGlue());

        JButton btnExit = crearBoton("🔌 Desconectar", e -> {
            enviarComando("EXIT");
            cerrarConexion();
            System.exit(0);
        });
        btnExit.setBackground(new Color(140, 30, 30));
        p.add(btnExit);

        return p;
    }

    private JLabel crearSeccion(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(COLOR_ACENTO2);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));
        return lbl;
    }

    private JTextField crearCampo(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        tf.setBackground(new Color(40, 40, 60));
        tf.setForeground(new Color(140, 140, 160));
        tf.setCaretColor(COLOR_TEXTO);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 100), 1, true),
                new EmptyBorder(4, 8, 4, 8)));
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText("");
                    tf.setForeground(COLOR_TEXTO);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder);
                    tf.setForeground(new Color(140, 140, 160));
                }
            }
        });
        return tf;
    }

    private JButton crearBoton(String texto, ActionListener accion) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBackground(COLOR_ACENTO);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.addActionListener(accion);
        return btn;
    }

    private JPanel crearPie() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_PANEL);
        p.setBorder(new EmptyBorder(6, 10, 6, 10));

        lblEstado = new JLabel("⚫ Desconectado");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEstado.setForeground(new Color(200, 80, 80));
        p.add(lblEstado, BorderLayout.WEST);

        JLabel lblUsuario = new JLabel("Usuario: " + nombreUsuario + "  ");
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUsuario.setForeground(COLOR_USUARIO);
        p.add(lblUsuario, BorderLayout.EAST);

        return p;
    }

    // ── Conexión ────────────────────────────────────────────────────────────
    private void conectar() {
        new Thread(() -> {
            try {
                mostrarMensaje("Conectando a " + HOST + ":" + PUERTO + "...");
                socket = new Socket(HOST, PUERTO);
                in  = new DataInputStream(socket.getInputStream());
                out = new DataOutputStream(socket.getOutputStream());

                SwingUtilities.invokeLater(() -> {
                    lblEstado.setText("🟢 Conectado a " + HOST + ":" + PUERTO);
                    lblEstado.setForeground(new Color(80, 220, 80));
                });

                for (int i = 0; i < 10; i++) {
                    mostrarMensaje("[Servidor]: " + in.readUTF());
                }
            } catch (IOException ex) {
                mostrarMensaje("[Error]: No se pudo conectar — " + ex.getMessage());
                SwingUtilities.invokeLater(() -> {
                    lblEstado.setText("🔴 Sin conexión — iniciá el servidor primero");
                    lblEstado.setForeground(new Color(220, 60, 60));
                });
            }
        }).start();
    }

    private void enviarComando(String comando) {
        if (out == null) { mostrarMensaje("[!] No conectado."); return; }
        new Thread(() -> {
            try {
                mostrarMensaje("\n[" + nombreUsuario + "]: " + comando);
                out.writeUTF(comando);
                String respuesta = in.readUTF();
                mostrarMensaje("[Servidor]: " + respuesta);

                if (respuesta.startsWith("♪ Reproduciendo")) {
                    SwingUtilities.invokeLater(() -> lblCancionActual.setText(respuesta));
                } else if (respuesta.contains("pausada")) {
                    SwingUtilities.invokeLater(() -> lblCancionActual.setText("⏸ Pausado"));
                }
            } catch (IOException ex) {
                mostrarMensaje("[Error]: " + ex.getMessage());
            }
        }).start();
    }

    private void enviarComandoVER() {
        if (out == null) { mostrarMensaje("[!] No conectado."); return; }
        new Thread(() -> {
            try {
                mostrarMensaje("\n[" + nombreUsuario + "]: VER");
                out.writeUTF("VER");
                String linea;
                while (!(linea = in.readUTF()).equals("-------------------------------")) {
                    mostrarMensaje("[Servidor]: " + linea);
                }
                mostrarMensaje("[Servidor]: -------------------------------");
            } catch (IOException ex) {
                mostrarMensaje("[Error]: " + ex.getMessage());
            }
        }).start();
    }

    private void mostrarMensaje(String msg) {
        SwingUtilities.invokeLater(() -> {
            areaChat.append(msg + "\n");
            areaChat.setCaretPosition(areaChat.getDocument().getLength());
        });
    }

    private void cerrarConexion() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        JPanel panelLogin = new JPanel(new BorderLayout(0, 8));
        panelLogin.setBorder(new EmptyBorder(10, 10, 10, 10));
        panelLogin.add(new JLabel("Ingresá tu nombre de usuario:"), BorderLayout.NORTH);
        JTextField campNombre = new JTextField(20);
        panelLogin.add(campNombre, BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(null, panelLogin,
                "♪ Playlist — Iniciar sesión",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        String usuario = campNombre.getText().trim();
        if (res != JOptionPane.OK_OPTION || usuario.isEmpty()) System.exit(0);

        SwingUtilities.invokeLater(() -> new Cliente(usuario).setVisible(true));
    }
}
