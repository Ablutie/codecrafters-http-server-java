import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {

    final private static String HTTP_OK_200 = "HTTP/1.1 200 OK" + System.lineSeparator();

    public static void main(String[] args) {

        try {
            ServerSocket serverSocket = new ServerSocket(4221);

            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);

            Socket client = serverSocket.accept(); // Wait for connection from client.
            System.out.println("accepted new connection");
            Writer writer = new OutputStreamWriter(client.getOutputStream());
            writer.write(HTTP_OK_200);
            writer.close();
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }
}
