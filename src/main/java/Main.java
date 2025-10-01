import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {

    public static void main(String[] args) throws IOException {

        for (String s : args) {
            System.out.println(s);
        }
        String rootFolder = "/";
        if (!(args.length == 0) && args[0].equals("--directory")) {
            rootFolder = args[1];
        }

        ServerSocket serverSocket = new ServerSocket(4221);

        // Since the tester restarts your program quite often, setting SO_REUSEADDR
        // ensures that we don't run into 'Address already in use' errors
        serverSocket.setReuseAddress(true);

        while (true) {
            Socket clientSocket = serverSocket.accept(); // Wait for connection from client.
            System.out.println("accepted new connection");
            Runnable requestHandler = new HttpRequestHandler(clientSocket, rootFolder);
            new Thread(requestHandler).start();
        }
    }
}
