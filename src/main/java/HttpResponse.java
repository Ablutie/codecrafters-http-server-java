import java.nio.charset.StandardCharsets;
import java.util.Arrays;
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

    public String getContent() {

        return content;
    }

    public boolean shouldCloseConnection() {

        return headers.containsKey(HttpUtils.CONNECTION_HEADER)
                && headers.get(HttpUtils.CONNECTION_HEADER).equals("close");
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

    public byte[] getBytes() {
        StringBuilder sb = new StringBuilder(responseCode.responseCodeText)
                .append(HttpUtils.HTTP_NEWLINE);
        if (headers.isEmpty()) {
            sb.append(HttpUtils.HTTP_NEWLINE);
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }

        for (Entry<String, String> header: headers.entrySet()) {
            sb.append(header.getKey()).append(": ").append(header.getValue());
            sb.append(HttpUtils.HTTP_NEWLINE);
        }
        sb.append(HttpUtils.HTTP_NEWLINE);

        if (content == null) {
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }

        if (!headers.containsKey(HttpUtils.CONTENT_ENCODING_HEADER)) {
            sb.append(content);
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }

        byte[] response = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] compressedContent = HttpUtils.gzip(content);

        byte[] result = Arrays.copyOf(response, response.length + compressedContent.length);
        System.arraycopy(compressedContent, 0, result, response.length, compressedContent.length);
        return result;
    }
}
