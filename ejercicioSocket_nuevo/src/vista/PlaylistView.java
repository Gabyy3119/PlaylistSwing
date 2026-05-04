package vista;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;

/**
 * VIEW - Envía mensajes/respuestas al cliente via socket
 * @author Gabriel Hidalgo
 */
public class PlaylistView {

    private DataOutputStream out;

    public PlaylistView(DataOutputStream out) {
        this.out = out;
    }

    // ─── Mensaje simple ───────────────────────────────────────────────────────
    public void enviar(String mensaje) throws IOException {
        out.writeUTF(mensaje);
    }

    // ─── Bienvenida con todos los comandos ───────────────────────────────────
    public void enviarBienvenida() throws IOException {
        out.writeUTF("=== Bienvenido a tu Playlist de Música ===");
        out.writeUTF("Comandos disponibles:");
        out.writeUTF("  AGREGAR <ruta/cancion.mp3>  → agrega una canción");
        out.writeUTF("  VER                         → muestra toda la playlist");
        out.writeUTF("  REPRODUCIR                  → reproduce desde la primera canción");
        out.writeUTF("  SIGUIENTE                   → pasa a la siguiente canción");
        out.writeUTF("  ANTERIOR                    → vuelve a la canción anterior");
        out.writeUTF("  PAUSAR                      → detiene la reproducción");
        out.writeUTF("  ELIMINAR <número>           → elimina canción por número");
        out.writeUTF("  TOTAL                       → cantidad de canciones");
        out.writeUTF("  EXIT                        → salir");
        out.writeUTF("------------------------------------------");
    }

    // ─── Playlist completa con marcador de canción actual ────────────────────
    public void enviarPlaylist(ArrayList<String> playlist, int indiceActual) throws IOException {
        if (playlist.isEmpty()) {
            out.writeUTF("La playlist está vacía. Usá AGREGAR para añadir canciones.");
            return;
        }
        out.writeUTF("--- Playlist compartida (" + playlist.size() + " canciones) ---");
        for (int i = 0; i < playlist.size(); i++) {
            String marca = (i == indiceActual) ? " ♪ (actual)" : "";
            out.writeUTF((i + 1) + ". " + playlist.get(i) + marca);
        }
        out.writeUTF("-------------------------------");
    }
}
