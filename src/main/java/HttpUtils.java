import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpUtils {

    public static HttpRequest parseRequest(BufferedReader reader) throws IOException {
        String request = reader.readLine();
        String[] requestLines = request.split("\r\n");

        String requestLine = requestLines[0];
        String[] requestLineElements = requestLine.split(" ");
        HttpVerb verb = HttpVerb.valueOf(requestLineElements[0]);
        String url = parseUrl(requestLineElements[1]);
        String protocol = requestLineElements[2].replace("\r\n", "");

        Map<String, String> headers = parseHeaders(reader);
        StringBuilder content = new StringBuilder();
        if (verb.equals(HttpVerb.POST) && headers.containsKey("Content-Length")) {
            int contentLength = Integer.parseInt(headers.get("Content-Length"));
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
}
