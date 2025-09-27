import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public class HttpRequestHandler implements Runnable {

    private final Socket clientSocket;
    private final String rootFolder;

    public HttpRequestHandler(Socket clientSocket, String rootFolder) {

        this.clientSocket = clientSocket;
        this.rootFolder = rootFolder;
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
        String url = request.url();
        if (url.isBlank()) {
            return new HttpResponse(HttpResponseCode.HTTP_OK_200, null, null);
        }

        String[] urlElements = url.split("/");
        String command = urlElements[0];

        return switch(command) {
            case "echo" -> echoResponse(request);
            case "user-agent" -> userAgentResponse(request);
            case "files" -> fileResponse(request);
            default -> new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404, null, null);
        };
    }

    private HttpResponse fileResponse(HttpRequest request) {
        String url = request.url();
        String filePath;
        int firstSlashIndex = url.indexOf("/");
        if (firstSlashIndex == -1) {
            return new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404, null, null);
        }
        filePath = rootFolder + url.substring(firstSlashIndex + 1);
        try {
            String fileContent = Files.readString(Path.of(filePath));
            return new HttpResponse(HttpResponseCode.HTTP_OK_200, HttpContentType.OCTET, fileContent);
        } catch (IOException e) {
            return new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404, null, null);
        }
    }

    private HttpResponse echoResponse(HttpRequest request) {
        String url = request.url();
        String content = null;
        int firstSlashIndex = url.indexOf("/");
        if (firstSlashIndex != -1) {
            content = url.substring(firstSlashIndex + 1);
        }
        return new HttpResponse(HttpResponseCode.HTTP_OK_200, HttpContentType.TEXT, content);
    }

    private HttpResponse userAgentResponse(HttpRequest request) {
        String content = request.headers().getOrDefault("User-Agent", null);
        return new HttpResponse(HttpResponseCode.HTTP_OK_200, HttpContentType.TEXT, content);
    }
}
