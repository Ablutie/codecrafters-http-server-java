import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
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
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {
            String nextLine;
            while ((nextLine = reader.readLine()) != null) {
                HttpRequest request = HttpUtils.parseRequest(nextLine, reader);
                HttpResponse response = buildResponse(request);
                writer.write(response.toString());
                writer.flush();
                String connectionHeader = request.headers().get("Connection");
                if (!(connectionHeader == null) && connectionHeader.equals("close")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Exception while processing socket streams: " + e); }
//        } catch (InterruptedException e) {
//            System.out.println("Thread interrupted: " + e.getMessage());
//        }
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
        String filePath;
        try {
            filePath = getFilePath(request.url());
            if (request.verb().equals(HttpVerb.GET)) {
                return getFile(filePath);
            } else if (request.verb().equals(HttpVerb.POST)) {
                return postFile(request, filePath);
            } else {
                throw new IllegalArgumentException("Invalid verb");
            }
        } catch (IllegalArgumentException | IOException e) {
            return new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404, null, null);
        }
    }

    private HttpResponse postFile(HttpRequest request, String filePath) throws IOException {
        PrintWriter writer = new PrintWriter(filePath, StandardCharsets.UTF_8);
        writer.write(request.content());
        writer.close();
        return new HttpResponse(HttpResponseCode.HTTP_CREATED_201, null, null);
    }

    private HttpResponse getFile(String filePath) throws IOException {
        String fileContent = Files.readString(Path.of(filePath));
        return new HttpResponse(HttpResponseCode.HTTP_OK_200, HttpContentType.OCTET, fileContent);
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

    private String getFilePath(String url) {
        int firstSlashIndex = url.indexOf("/");
        if (firstSlashIndex == -1) {
            throw new IllegalArgumentException("Incorrect filepath in URL");
        }
        return rootFolder + url.substring(firstSlashIndex + 1);
    }
}
