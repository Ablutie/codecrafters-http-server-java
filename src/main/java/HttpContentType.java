public enum HttpContentType {
    TEXT("Content-Type: text/plain\r\n"),
    OCTET("Content-Type: application/octet-stream\r\n");

    public final String text;

    HttpContentType(String contentType) {
        this.text = contentType;
    }
}
