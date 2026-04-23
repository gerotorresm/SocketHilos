package chat.servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorChat {

    // Puerto donde el servidor escucha conexiones
    private static final int PUERTO = 6000;

    // Mapa de clientes conectados: nombreUsuario -> ClientHandler
    private static Map<String, ClientHandler> clientesConectados = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        log("Servidor iniciado...");
        log("Escuchando en el puerto " + PUERTO);

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {

            // Loop infinito: el servidor siempre está esperando clientes
            while (true) {
                Socket socket = serverSocket.accept(); // espera conexión
                log("Cliente conectado desde: " + socket.getInetAddress());

                // Se crea un handler para ese cliente
                ClientHandler handler = new ClientHandler(socket);

                // Se crea un hilo para atenderlo
                Thread hilo = new Thread(handler);
                hilo.start();
            }

        } catch (IOException e) {
            log("Error en el servidor: " + e.getMessage());
        }
    }

    // Registra un nombre único para el cliente
    public static synchronized String registrarNombre(String nombreDeseado, ClientHandler handler) {

        // Si el cliente no manda nombre, se asigna uno por defecto
        if (nombreDeseado == null || nombreDeseado.trim().isEmpty()) {
            nombreDeseado = "Cliente";
        }

        nombreDeseado = nombreDeseado.trim();
        String nombreFinal = nombreDeseado;
        int contador = 1;

        // Si el nombre ya existe, agrega un número
        while (clientesConectados.containsKey(nombreFinal)) {
            nombreFinal = nombreDeseado + contador;
            contador++;
        }

        // Guarda el cliente en el mapa
        clientesConectados.put(nombreFinal, handler);

        return nombreFinal;
    }

    // Elimina un cliente cuando se desconecta
    public static void eliminarCliente(String nombreUsuario) {
        if (nombreUsuario != null) {
            clientesConectados.remove(nombreUsuario);
            log("Cliente eliminado: " + nombreUsuario);
        }
    }

    // Devuelve lista de clientes conectados
    public static String listarClientes() {
        if (clientesConectados.isEmpty()) {
            return "No hay clientes conectados.";
        }
        return "Clientes conectados: " + String.join(", ", clientesConectados.keySet());
    }

    // Devuelve fecha y hora actual
    public static String obtenerFechaHora() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    // Envía mensaje a todos los clientes
    public static void enviarATodos(String remitente, String mensaje) {
        for (Map.Entry<String, ClientHandler> entry : clientesConectados.entrySet()) {

            String nombreDestino = entry.getKey();
            ClientHandler cliente = entry.getValue();

            // Evita que se mande a sí mismo
            if (!nombreDestino.equals(remitente)) {
                cliente.enviarMensaje("[GLOBAL de " + remitente + "]: " + mensaje);
            }
        }

        log("GLOBAL " + remitente + " -> ALL: " + mensaje);
    }

    // Envía mensaje a uno o varios clientes
    public static List<String> enviarAMultiples(String remitente, List<String> destinos, String mensaje) {

        List<String> noEncontrados = new ArrayList<>();

        for (String destino : destinos) {

            String nombre = destino.trim();

            ClientHandler cliente = clientesConectados.get(nombre);

            if (cliente != null) {
                cliente.enviarMensaje("[PRIVADO de " + remitente + "]: " + mensaje);
                log("PRIVADO " + remitente + " -> " + nombre);
            } else {
                noEncontrados.add(nombre);
            }
        }

        return noEncontrados;
    }

    // Método para imprimir logs en consola
    public static void log(String mensaje) {
        System.out.println("[" + obtenerFechaHora() + "] " + mensaje);
    }
}