import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Servidor TCP del juego "Adivina el número".
 * Piensa un número secreto entre 1 y 100 para cada cliente y le responde
 * con pistas (MAYOR / MENOR) hasta que lo acierte.
 * Atiende a varios clientes a la vez (un hilo por cliente).
 */
public class ServidorTCP {

    public static final int PUERTO = 5000;
    public static final int MIN = 1;
    public static final int MAX = 100;

    public static void main(String[] args) throws IOException {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : PUERTO;
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor escuchando en el puerto " + puerto);
            while (true) {
                Socket cliente = servidor.accept();
                new Thread(new AtenderCliente(cliente)).start();
            }
        }
    }

    static class AtenderCliente implements Runnable {
        private final Socket socket;

        AtenderCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            String quien = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
            int secreto = new Random().nextInt(MAX - MIN + 1) + MIN;
            int intentos = 0;
            System.out.println("[" + quien + "] conectado. Número secreto: " + secreto);

            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                out.println("BIENVENIDO He pensado un número entre " + MIN + " y " + MAX + ". ¡Adivínalo!");

                String linea;
                while ((linea = in.readLine()) != null) {
                    linea = linea.trim();
                    int numero;
                    try {
                        numero = Integer.parseInt(linea);
                    } catch (NumberFormatException e) {
                        out.println("ERROR Eso no es un número válido");
                        continue;
                    }
                    if (numero < MIN || numero > MAX) {
                        out.println("ERROR El número debe estar entre " + MIN + " y " + MAX);
                        continue;
                    }

                    intentos++;
                    if (numero < secreto) {
                        out.println("MAYOR El número secreto es mayor que " + numero);
                    } else if (numero > secreto) {
                        out.println("MENOR El número secreto es menor que " + numero);
                    } else {
                        out.println("ACIERTO ¡Correcto! El número era " + secreto + ". Lo has adivinado en " + intentos + " intentos.");
                        System.out.println("[" + quien + "] acertó en " + intentos + " intentos.");
                        break;
                    }
                }
            } catch (IOException e) {
                System.out.println("[" + quien + "] error: " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                System.out.println("[" + quien + "] desconectado.");
            }
        }
    }
}
