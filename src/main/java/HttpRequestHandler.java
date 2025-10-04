import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpRequestHandler implements Runnable {

    private final Socket clientSocket;
    private final String rootFolder;

    private final static List<String> SUPPORTED_COMPRESSION_SCHEMES = List.of("gzip");

    public HttpRequestHandler(Socket clientSocket, String rootFolder) {

        this.clientSocket = clientSocket;
        this.rootFolder = rootFolder;
    }

    public void run() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
            String nextLine;
            while ((nextLine = reader.readLine()) != null) {
                HttpRequest request = HttpUtils.parseRequest(nextLine, reader);
                HttpResponse response = buildResponse(request);

                OutputStream out = clientSocket.getOutputStream();
                out.write(response.getBytes());

                if (response.shouldCloseConnection()) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Exception while processing socket streams: " + e);
        }
    }

    private HttpResponse buildResponse(HttpRequest request) {
        String url = request.url();
        if (url.isBlank()) {
            return new HttpResponse(HttpResponseCode.HTTP_OK_200);
        }

        String[] urlElements = url.split("/");
        String command = urlElements[0];

        HttpResponse response = switch(command) {
            case "echo" -> echoResponse(request);
            case "user-agent" -> userAgentResponse(request);
            case "files" -> fileResponse(request);
            default -> new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404);
        };

        addCompressionIfNeeded(request, response);
        addCloseConnectionHeaderIfNeeded(request, response);

        return response;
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
            return new HttpResponse(HttpResponseCode.HTTP_NOT_FOUND_404);
        }
    }

    private HttpResponse postFile(HttpRequest request, String filePath) throws IOException {
        PrintWriter writer = new PrintWriter(filePath, StandardCharsets.UTF_8);
        writer.write(request.content());
        writer.close();
        return new HttpResponse(HttpResponseCode.HTTP_CREATED_201);
    }

    private HttpResponse getFile(String filePath) throws IOException {
        String fileContent = Files.readString(Path.of(filePath));
        return new HttpResponse(HttpResponseCode.HTTP_OK_200,
                Map.of(HttpUtils.CONTENT_TYPE_HEADER, HttpContentType.OCTET.text,
                        HttpUtils.CONTENT_LENGTH_HEADER, Integer.toString(fileContent.length())),
                fileContent);
    }

    private HttpResponse echoResponse(HttpRequest request) {
        String url = request.url();
        String content = null;
        int firstSlashIndex = url.indexOf("/");
        if (firstSlashIndex != -1) {
            content = url.substring(firstSlashIndex + 1);
        }
        Map<String, String> headers = new HashMap<>();
        if (content != null) {
            headers.put(HttpUtils.CONTENT_LENGTH_HEADER, Integer.toString(content.length()));
            headers.put(HttpUtils.CONTENT_TYPE_HEADER, HttpContentType.TEXT.text);
        }

        return new HttpResponse(HttpResponseCode.HTTP_OK_200, headers, content);
    }

    private HttpResponse userAgentResponse(HttpRequest request) {
        String content = request.headers().getOrDefault("User-Agent", null);

        Map<String, String> headers = new HashMap<>();
        headers.put(HttpUtils.CONTENT_TYPE_HEADER, HttpContentType.TEXT.text);
        if (content != null) {
            headers.put(HttpUtils.CONTENT_LENGTH_HEADER, Integer.toString(content.length()));
        }

        return new HttpResponse(HttpResponseCode.HTTP_OK_200, headers, content);
    }

    private String getFilePath(String url) {
        int firstSlashIndex = url.indexOf("/");
        if (firstSlashIndex == -1) {
            throw new IllegalArgumentException("Incorrect filepath in URL");
        }
        return rootFolder + url.substring(firstSlashIndex + 1);
    }

    private void addCloseConnectionHeaderIfNeeded(HttpRequest request, HttpResponse response) {
        String connectionHeader = request.headers().get(HttpUtils.CONNECTION_HEADER);
        if (connectionHeader == null || !connectionHeader.equals("close")) {
            return;
        }
        Map<String, String> responseHeaders = response.getHeaders();
        responseHeaders.put(HttpUtils.CONNECTION_HEADER, "close");
    }

    private void addCompressionIfNeeded(HttpRequest request, HttpResponse response) {
        if (!request.headers().containsKey(HttpUtils.ACCEPT_ENCODING_HEADER)) {
            return;
        }
        String[] clientEncodings = request.headers().get(HttpUtils.ACCEPT_ENCODING_HEADER).split(", ");
        String supportedEncoding = null;
        for (String clientEncoding : clientEncodings) {
            if (SUPPORTED_COMPRESSION_SCHEMES.contains(clientEncoding)) {
                supportedEncoding = clientEncoding;
                break;
            }
        }
        if (supportedEncoding == null) {
            return;
        }

        Map<String, String> headers = response.getHeaders();
        headers.put(HttpUtils.CONTENT_ENCODING_HEADER, supportedEncoding);

        int compressedContentLength = HttpUtils.gzip(response.getContent()).length;
        headers.put(HttpUtils.CONTENT_LENGTH_HEADER, Integer.toString(compressedContentLength));

    }

}
