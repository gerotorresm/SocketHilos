package chat.servidor;

import chat.util.ExpressionEvaluator;
import java.io.*;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;

public class ClientHandler implements Runnable {

    private Socket socket;
    private String nombreUsuario;

    private BufferedReader entrada;
    private PrintWriter salida;

    // Constructor: recibe el socket del cliente
    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    // Método para enviar mensajes a este cliente
    public void enviarMensaje(String mensaje) {
        salida.println(mensaje);
    }

    @Override
    public void run() {
        try {
            // Inicializa entrada y salida
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);

            // MENÚ INICIAL
            salida.println("=== Bienvenido al servidor ===");
            salida.println("Ingrese su nombre:");

            // Leer nombre
            String nombreDeseado = entrada.readLine();

            // Registrar nombre único
            nombreUsuario = ServidorChat.registrarNombre(nombreDeseado, this);

            salida.println("Tu nombre asignado es: " + nombreUsuario);

            mostrarAyuda();

            ServidorChat.log("Usuario registrado: " + nombreUsuario);

            String mensaje;

            // Loop principal de escucha
            while ((mensaje = entrada.readLine()) != null) {

                ServidorChat.log("Mensaje de " + nombreUsuario + ": " + mensaje);

                mensaje = mensaje.trim();

                if (mensaje.isEmpty()) {
                    salida.println("Error: mensaje vacío.");
                    continue;
                }

                // SALIR
                if (mensaje.equalsIgnoreCase("SALIR")) {
                    salida.println("Desconectando...");
                    break;
                }

                // HELP
                if (mensaje.equalsIgnoreCase("HELP")) {
                    mostrarAyuda();
                    continue;
                }

                // HORA
                if (mensaje.equalsIgnoreCase("HORA")) {
                    salida.println("Hora actual: " + ServidorChat.obtenerFechaHora());
                    continue;
                }

                // LISTAR
                if (mensaje.equalsIgnoreCase("LISTAR")) {
                    salida.println(ServidorChat.listarClientes());
                    continue;
                }

                // CALCULO
                if (mensaje.toUpperCase().startsWith("CALC ")) {
                    resolverCalculo(mensaje);
                    continue;
                }

                // MENSAJES A CLIENTES
                if (mensaje.startsWith("*")) {
                    procesarMensajeClientes(mensaje);
                    continue;
                }

                // ERROR GENERAL
                salida.println("Comando no reconocido. Escriba HELP.");
            }

        } catch (IOException e) {
            ServidorChat.log("Error con cliente " + nombreUsuario);
        } finally {
            cerrarConexion();
        }
    }

    // Muestra menú de comandos
    private void mostrarAyuda() {
        salida.println("=== AYUDA ===");
        salida.println("HELP -> ver comandos");
        salida.println("HORA -> ver hora");
        salida.println("CALC 2+3 -> calcular");
        salida.println("LISTAR -> usuarios conectados");
        salida.println("*ALL Hola -> mensaje global");
        salida.println("*juan Hola -> mensaje privado");
        salida.println("*juan,ana Hola -> varios");
        salida.println("SALIR -> desconectarse");
    }

    // Resuelve expresiones matemáticas
    private void resolverCalculo(String mensaje) {
        String expr = mensaje.substring(5).trim();

        try {
            double resultado = ExpressionEvaluator.evaluate(expr);
            salida.println("Resultado: " + resultado);
        } catch (Exception e) {
            salida.println("Error en cálculo: " + e.getMessage());
        }
    }

    // Maneja envío de mensajes a otros clientes
    private void procesarMensajeClientes(String mensaje) {

        int espacio = mensaje.indexOf(" ");

        if (espacio == -1) {
            salida.println("Formato inválido.");
            return;
        }

        String destinos = mensaje.substring(1, espacio);
        String texto = mensaje.substring(espacio + 1);

        // Mensaje global
        if (destinos.equalsIgnoreCase("ALL")) {
            ServidorChat.enviarATodos(nombreUsuario, texto);
            return;
        }

        // Mensaje múltiple
        List<String> lista = Arrays.asList(destinos.split(","));
        List<String> noEncontrados = ServidorChat.enviarAMultiples(nombreUsuario, lista, texto);

        // Manejo de error (usuarios inexistentes)
        if (!noEncontrados.isEmpty()) {
            salida.println("No existen: " + String.join(", ", noEncontrados));
        }
    }

    // Cierra conexión del cliente
    private void cerrarConexion() {
        try {
            ServidorChat.eliminarCliente(nombreUsuario);

            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null) socket.close();

        } catch (IOException e) {
            ServidorChat.log("Error cerrando conexión");
        }
    }
}