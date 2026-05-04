package servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import modelo.PlaylistModel;
import modelo.PlaylistModel;
import servidor.Servidor;

/**
 * Servidor - Acepta conexiones y crea un hilo por cliente
 * El PlaylistModel es compartido (static) entre todos los clientes
 * @author Gabriel Hidalgo
 */
public class Servidor {

    // Modelo compartido por todos los hilos/clientes
    static PlaylistModel playlistModel = new PlaylistModel();

    public static void main(String[] args) {

        final int PUERTO = 5000;

        System.out.println("=== SERVIDOR - Playlist de Música (MVC + VLC) ===");
        System.out.println("[LOG] Esperando conexión en el puerto " + PUERTO + "...");

        try {
            ServerSocket ss = new ServerSocket(PUERTO);

            while (true) {
                Socket sc = ss.accept();
                System.out.println("[LOG] Cliente conectado: " + sc.getInetAddress());

                Thread hilo = new Thread(new ClienteHandler(sc));
                hilo.start();

                System.out.println("[LOG] Hilo iniciado para: " + sc.getInetAddress());
            }

        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}