public class HttpRequest {
    private HttpVerb verb;
    private Url address;
    private String protocol;

    public HttpRequest(HttpVerb verb, Url url, String protocol) {

        this.verb = verb;
        this.address = url;
        this.protocol = protocol;
    }

    public HttpVerb getVerb() {

        return verb;
    }

    public void setVerb(HttpVerb verb) {

        this.verb = verb;
    }

    public Url getAddress() {

        return address;
    }

    public void setAddress(Url address) {

        this.address = address;
    }

    public String getProtocol() {

        return protocol;
    }

    public void setProtocol(String protocol) {

        this.protocol = protocol;
    }
}
