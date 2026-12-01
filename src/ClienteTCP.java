import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;


public class ClienteTCP {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int puerto = args.length > 1 ? Integer.parseInt(args[1]) : 5000;

        try (Socket socket = new Socket(host, puerto);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner teclado = new Scanner(System.in)) {

            System.out.println(mensaje(in.readLine()));

            while (true) {
                System.out.print("Tu número: ");
                if (!teclado.hasNextLine()) break;
                out.println(teclado.nextLine());

                String respuesta = in.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }
                System.out.println(mensaje(respuesta));
                if (respuesta.startsWith("ACIERTO")) break;
            }
        } catch (IOException e) {
            System.out.println("No se pudo conectar con el servidor: " + e.getMessage());
        }
    }


    private static String mensaje(String linea) {
        int espacio = linea.indexOf(' ');
        return espacio >= 0 ? linea.substring(espacio + 1) : linea;
    }
}
