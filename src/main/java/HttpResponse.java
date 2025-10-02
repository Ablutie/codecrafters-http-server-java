import java.util.Map;
import java.util.Map.Entry;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HttpResponse {

    private HttpResponseCode responseCode;
    private Map<String, String> headers;
    private String content;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(responseCode.responseCodeText);
        for (Entry<String, String> header: headers.entrySet()) {
            sb.append(header.getKey()).append(": ").append(header.getValue());
            sb.append("\r\n");
        }
        sb.append("\r\n");
        sb.append(content);
        return sb.toString();
    }
}
