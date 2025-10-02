public enum HttpContentType {
    TEXT("text/plain"),
    OCTET("application/octet-stream");

    public final String text;

    HttpContentType(String contentType) {
        this.text = contentType;
    }
}
