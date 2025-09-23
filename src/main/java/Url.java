public class Url {
    private String protocol;
    private String address;
    private String resource;


    public Url(String protocol, String address, String resource) {

        this.protocol = protocol;
        this.address = address;
        this.resource = resource;
    }

    public String getProtocol() {

        return protocol;
    }

    public void setProtocol(String protocol) {

        this.protocol = protocol;
    }

    public String getAddress() {

        return address;
    }

    public void setAddress(String address) {

        this.address = address;
    }

    public String getResource() {

        return resource;
    }

    public void setResource(String resource) {

        this.resource = resource;
    }
}
