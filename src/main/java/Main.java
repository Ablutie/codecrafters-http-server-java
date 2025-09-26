import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {

    public static void main(String[] args) {

        try {
            ServerSocket serverSocket = new ServerSocket(4221);

            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);

            Socket clientSocket = serverSocket.accept(); // Wait for connection from client.
            System.out.println("accepted new connection");
            Writer writer = new OutputStreamWriter(clientSocket.getOutputStream());
            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            HttpRequest request = HttpUtils.parseRequest(reader.readLine());
            HttpResponse response = buildResponse(request.url());
            writer.write(response.toString());
            writer.close();
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    private static HttpResponse buildResponse(String url) {
        String content = null;
        if (url.isBlank()) {
            return new HttpResponse(HttpResponseCode.HTTP_OK_200, content);
        }
        String[] urlElements = url.split("/");
        if (!urlElements[0].equals("echo")) {
            return new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404, content);
        }
        int firstSlashIndex = url.indexOf("/");
        if (firstSlashIndex != -1) {
            content = url.substring(firstSlashIndex + 1);
        }

        return new HttpResponse(HttpResponseCode.HTTP_OK_200, content);
    }
}
