public class HttpUtils {
    public static final String HTTP_OK_200 = "HTTP/1.1 200 OK\r\n\r\n";
    public static final String HTTP_NOT_FOUND_404 = "HTTP/1.1 404 Not Found\r\n\r\n";

    public static HttpRequest parseRequest(String request) {
        String[] requestElements = request.split(" ");
        HttpVerb verb = HttpVerb.valueOf(requestElements[0]);
        String url = parseUrl(requestElements[1]);
        String protocol = requestElements[2].replace("\r\n", "");
        return new HttpRequest(verb, url, protocol);
    }

    public static String parseUrl(String url) {
        return url.substring(1);
    }

}
