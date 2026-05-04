package modelo;

import java.io.IOException;
import java.util.ArrayList;

/**
 * MODEL - Lógica de la playlist y reproducción con VLC
 * @author Gabriel Hidalgo
 */
public class PlaylistModel {

    private ArrayList<String> playlist  = new ArrayList<>();
    private int               indice    = 0;
    private Process           vlcProcess = null;

    // ─── Detecta automáticamente la ruta de VLC según el SO ──────────────────
    private String rutaVLC() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return "C:\\Program Files\\VideoLAN\\VLC\\vlc.exe";
        } else if (os.contains("mac")) {
            return "/Applications/VLC.app/Contents/MacOS/VLC";
        } else {
            return "vlc"; // Linux: asume que está en el PATH
        }
    }

    // ─── AGREGAR ──────────────────────────────────────────────────────────────
    public synchronized String agregar(String cancion) {
        playlist.add(cancion);
        return "♪ '" + cancion + "' agregada. Total: " + playlist.size();
    }

    // ─── REPRODUCIR (desde el inicio) ────────────────────────────────────────
    public synchronized String reproducir() {
        if (playlist.isEmpty()) return "La playlist está vacía. Agregá canciones primero.";
        indice = 0;
        return lanzarVLC();
    }

    // ─── SIGUIENTE ────────────────────────────────────────────────────────────
    public synchronized String siguiente() {
        if (playlist.isEmpty()) return "La playlist está vacía.";
        if (indice < playlist.size() - 1) {
            indice++;
            return lanzarVLC();
        }
        return "Ya estás en la última canción. Usá REPRODUCIR para volver al inicio.";
    }

    // ─── ANTERIOR ────────────────────────────────────────────────────────────
    public synchronized String anterior() {
        if (playlist.isEmpty()) return "La playlist está vacía.";
        if (indice > 0) {
            indice--;
            return lanzarVLC();
        }
        return "Ya estás en la primera canción.";
    }

    // ─── PAUSAR ───────────────────────────────────────────────────────────────
    public synchronized String pausar() {
        if (vlcProcess != null && vlcProcess.isAlive()) {
            vlcProcess.destroy();
            vlcProcess = null;
            return "⏸ Reproducción pausada (VLC cerrado).";
        }
        return "No hay nada reproduciéndose ahora mismo.";
    }

    // ─── ELIMINAR ────────────────────────────────────────────────────────────
    public synchronized String eliminar(int numero) {
        if (numero < 1 || numero > playlist.size())
            return "Número inválido. Tenés " + playlist.size() + " canción(es).";
        String eliminada = playlist.remove(numero - 1);
        if (indice >= playlist.size() && indice > 0) indice--;
        return "🗑 '" + eliminada + "' eliminada de la playlist.";
    }

    // ─── TOTAL ────────────────────────────────────────────────────────────────
    public synchronized int total() {
        return playlist.size();
    }

    // ─── Getters para la View ─────────────────────────────────────────────────
    public synchronized ArrayList<String> getPlaylist() { return new ArrayList<>(playlist); }
    public synchronized int getIndice()                 { return indice; }

    // ─── Lanza VLC en modo headless (sin ventana/GUI) ────────────────────────
    private String lanzarVLC() {
        try {
            // Cerrar VLC anterior si sigue corriendo
            if (vlcProcess != null && vlcProcess.isAlive()) {
                vlcProcess.destroy();
            }

            String archivo = playlist.get(indice);
            String vlc     = rutaVLC();

            // --intf dummy  → sin interfaz gráfica ni de consola
            // --no-video    → solo audio
            // --play-and-exit → cierra VLC al terminar la canción
            ProcessBuilder pb = new ProcessBuilder(
                vlc,
                "--intf", "dummy",
                "--no-video",
                "--play-and-exit",
                archivo
            );
            pb.redirectErrorStream(true); // silencia los logs de VLC

            vlcProcess = pb.start();

            return "♪ Reproduciendo: " + archivo
                 + " [" + (indice + 1) + "/" + playlist.size() + "]";

        } catch (IOException e) {
            return "Error al lanzar VLC: " + e.getMessage()
                 + " — ¿Está VLC instalado?";
        }
    }
}
