package chat.cliente;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClienteChat {

    public static void main(String[] args) {

        try {
            Socket socket = new Socket("localhost", 6000);

            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            Scanner teclado = new Scanner(System.in);

            // Hilo que escucha al servidor
            Thread lector = new Thread(() -> {
                try {
                    String mensaje;
                    while ((mensaje = entrada.readLine()) != null) {
                        System.out.println(mensaje);
                    }
                } catch (IOException e) {
                    System.out.println("Desconectado del servidor");
                }
            });

            lector.start();

            // Enviar mensajes
            while (true) {
                String texto = teclado.nextLine();
                salida.println(texto);

                if (texto.equalsIgnoreCase("SALIR")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Error al conectar");
        }
    }
}