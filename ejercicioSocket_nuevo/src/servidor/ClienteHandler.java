package servidor;



import servidor.Servidor;
import modelo.PlaylistModel;
import vista.PlaylistView;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import modelo.PlaylistModel;
import vista.PlaylistView;

/**
 * CONTROLLER - Recibe comandos del cliente y coordina Model + View
 * @author Gabriel Hidalgo
 */
public class ClienteHandler implements Runnable {

    private Socket sc;

    public ClienteHandler(Socket sc) {
        this.sc = sc;
    }

    @Override
    public void run() {
        try {
            DataInputStream  in  = new DataInputStream(sc.getInputStream());
            DataOutputStream out = new DataOutputStream(sc.getOutputStream());

            // Instancias de View (por cliente) y Model (compartido entre todos)
            PlaylistView  view  = new PlaylistView(out);
            PlaylistModel model = Servidor.playlistModel; // modelo estático compartido

            System.out.println("[LOG] ---- Inicio de sesión: " + sc.getInetAddress() + " ----");
            view.enviarBienvenida();

            boolean sesionActiva = true;

            while (sesionActiva) {
                String comando = in.readUTF().trim();
                System.out.println("[LOG] " + sc.getInetAddress() + " envió: " + comando);

                String upper = comando.toUpperCase();

                // ── EXIT ──────────────────────────────────────────────────────
                if (upper.equals("EXIT")) {
                    view.enviar("¡Hasta luego! La playlist tiene "
                              + model.total() + " canción(es).");
                    sesionActiva = false;

                // ── AGREGAR <ruta> ────────────────────────────────────────────
                } else if (upper.startsWith("AGREGAR")) {
                    String ruta = comando.trim().substring(7).trim();
                    if (ruta.isEmpty()) {
                        view.enviar("Formato incorrecto. Usá: AGREGAR <ruta/cancion.mp3>");
                    } else {
                        view.enviar(model.agregar(ruta));
                    }

                // ── VER ───────────────────────────────────────────────────────
                } else if (upper.equals("VER")) {
                    view.enviarPlaylist(model.getPlaylist(), model.getIndice());

                // ── REPRODUCIR ────────────────────────────────────────────────
                } else if (upper.equals("REPRODUCIR")) {
                    view.enviar(model.reproducir());

                // ── SIGUIENTE ─────────────────────────────────────────────────
                } else if (upper.equals("SIGUIENTE")) {
                    view.enviar(model.siguiente());

                // ── ANTERIOR ──────────────────────────────────────────────────
                } else if (upper.equals("ANTERIOR")) {
                    view.enviar(model.anterior());

                // ── PAUSAR ────────────────────────────────────────────────────
                } else if (upper.equals("PAUSAR")) {
                    view.enviar(model.pausar());

                // ── ELIMINAR <número> ─────────────────────────────────────────
                } else if (upper.startsWith("ELIMINAR")) {
                    String[] partes = comando.trim().split("\\s+");
                    if (partes.length < 2) {
                        view.enviar("Formato incorrecto. Usá: ELIMINAR <número>  Ej: ELIMINAR 2");
                    } else {
                        try {
                            int num = Integer.parseInt(partes[1]);
                            view.enviar(model.eliminar(num));
                        } catch (NumberFormatException e) {
                            view.enviar("'" + partes[1] + "' no es un número válido.");
                        }
                    }

                // ── TOTAL ─────────────────────────────────────────────────────
                } else if (upper.equals("TOTAL")) {
                    view.enviar("La playlist tiene " + model.total() + " canción(es).");

                // ── COMANDO DESCONOCIDO ───────────────────────────────────────
                } else {
                    view.enviar("Comando no reconocido. Usá VER para ver los comandos disponibles.");
                }
            }

            System.out.println("[LOG] ---- Fin de sesión: " + sc.getInetAddress() + " ----");
            sc.close();

        } catch (IOException ex) {
            System.out.println("[LOG] Conexión cerrada: " + ex.getMessage());
        }
    }
}
