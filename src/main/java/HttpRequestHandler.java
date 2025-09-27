import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;

public class HttpRequestHandler implements Runnable {

    private final Socket clientSocket;

    public HttpRequestHandler(Socket clientSocket) {

        this.clientSocket = clientSocket;
    }

    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                Writer writer = new OutputStreamWriter(clientSocket.getOutputStream())) {
            HttpRequest request = HttpUtils.parseRequest(reader);
            HttpResponse response = buildResponse(request);
            writer.write(response.toString());
        } catch (IOException e) {
            System.out.println("Exception while processing socket streams: " + e);
        }
    }

    private HttpResponse buildResponse(HttpRequest request) {
        String content = null;
        String url = request.url();
        if (url.isBlank()) {
            return new HttpResponse(HttpResponseCode.HTTP_OK_200, content);
        }

        String[] urlElements = url.split("/");
        String command = urlElements[0];

        if (command.equals("echo")) {
            int firstSlashIndex = url.indexOf("/");
            if (firstSlashIndex != -1) {
                content = url.substring(firstSlashIndex + 1);
            }
            return new HttpResponse(HttpResponseCode.HTTP_OK_200, content);
        } else if (command.equals("user-agent")) {
            content = request.headers().getOrDefault("User-Agent", null);
            return new HttpResponse(HttpResponseCode.HTTP_OK_200, content);
        }

        return new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404, content);
    }
}
