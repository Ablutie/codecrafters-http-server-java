import java.util.Map;

public record HttpRequest (
        HttpVerb verb,
        String url,
        String protocol,
        Map<String, String> headers,
        String content) {

}
