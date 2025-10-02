import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class HttpResponse {

    private final HttpResponseCode responseCode;
    private Map<String, String> headers;
    private String content;

    public HttpResponse(HttpResponseCode responseCode, Map<String, String> headers, String content) {

        this.responseCode = responseCode;
        this.headers = headers;
        this.content = content;
    }

    public HttpResponse(HttpResponseCode responseCode) {
        this(responseCode, new HashMap<>(), null);
    }

    public Map<String, String> getHeaders() {

        return headers;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(responseCode.responseCodeText)
                .append(HttpUtils.HTTP_NEWLINE);
        if (headers.isEmpty()) {
            sb.append(HttpUtils.HTTP_NEWLINE);
            return sb.toString();
        }

        for (Entry<String, String> header: headers.entrySet()) {
            sb.append(header.getKey()).append(": ").append(header.getValue());
            sb.append(HttpUtils.HTTP_NEWLINE);
        }
        sb.append(HttpUtils.HTTP_NEWLINE);
        if (content != null) {
            sb.append(content);
        }
        return sb.toString();
    }
}
