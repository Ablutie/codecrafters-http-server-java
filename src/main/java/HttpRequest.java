public class HttpRequest {
    private HttpVerb verb;
    private String url;
    private String protocol;

    public HttpRequest(HttpVerb verb, String url, String protocol) {

        this.verb = verb;
        this.url = url;
        this.protocol = protocol;
    }

    public HttpVerb getVerb() {

        return verb;
    }

    public void setVerb(HttpVerb verb) {

        this.verb = verb;
    }

    public String getUrl() {

        return url;
    }

    public void setUrl(String url) {

        this.url = url;
    }

    public String getProtocol() {

        return protocol;
    }

    public void setProtocol(String protocol) {

        this.protocol = protocol;
    }
}
