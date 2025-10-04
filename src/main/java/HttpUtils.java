import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

public class HttpUtils {

    public static final String CONTENT_LENGTH_HEADER = "Content-Length";
    public static final String CONTENT_TYPE_HEADER = "Content-Type";
    public static final String CONNECTION_HEADER = "Connection";
    public static final String ACCEPT_ENCODING_HEADER = "Accept-Encoding";
    public static final String CONTENT_ENCODING_HEADER = "Content-Encoding";
    public static final String HTTP_NEWLINE = "\r\n";

    public static HttpRequest parseRequest(String firstLine, BufferedReader reader) throws IOException {

        String[] requestLines = firstLine.split(HTTP_NEWLINE);

        String requestLine = requestLines[0];
        String[] requestLineElements = requestLine.split(" ");
        HttpVerb verb = HttpVerb.valueOf(requestLineElements[0]);
        String url = parseUrl(requestLineElements[1]);
        String protocol = requestLineElements[2].replace(HTTP_NEWLINE, "");

        Map<String, String> headers = parseHeaders(reader);
        StringBuilder content = new StringBuilder();
        if (verb.equals(HttpVerb.POST) && headers.containsKey(CONTENT_LENGTH_HEADER)) {
            int contentLength = Integer.parseInt(headers.get(CONTENT_LENGTH_HEADER));
            for (int i = 0; i < contentLength; i++) {
                char nextCharacter = (char) reader.read();
                content.append(nextCharacter);
            }
        }
        return new HttpRequest(verb, url, protocol, headers, content.toString());
    }

    public static String parseUrl(String url) {
        return url.substring(1);
    }

    private static Map<String, String> parseHeaders(BufferedReader reader) throws IOException {
        Map<String, String> headers = new HashMap<>();
        String nextLine = reader.readLine();
        while (!nextLine.isBlank()) {
            String[] headerElements = nextLine.split(": ");
            headers.put(headerElements[0], headerElements[1]);
            nextLine = reader.readLine();
        }
        return headers;
    }

   public static byte[] gzip(String content) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(content.getBytes());
        try (GZIPOutputStream out = new GZIPOutputStream(outputStream)) {
            byte[] buffer = new byte[512];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) > -1) {
                out.write(buffer, 0, bytesRead);
            }
            return outputStream.toByteArray();
        } catch (IOException e) {
            System.out.println("An error occurred while compressing content: " + e);
            return new byte[0];
        }
    }
}
