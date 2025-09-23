public class HttpUtils {

    public static HttpRequest parseRequest(String request) {
        String[] requestElements = request.split(" ");
        HttpVerb verb = HttpVerb.valueOf(requestElements[0]);
        Url url = parseUrl(requestElements[1]);
        String protocol = requestElements[2].replace("\r\n", "");
        return new HttpRequest(verb, url, protocol);
    }

    public static Url parseUrl(String url) {
        int protocolIndex = url.indexOf("://");
        String protocol = url.substring(0, protocolIndex);
        int addressIndex = url.indexOf("/", protocolIndex + 3);
        String address = url.substring(protocolIndex + 3, addressIndex);
        String resource = url.substring(addressIndex + 1);
        return new Url(protocol, address, resource);
    }

}
