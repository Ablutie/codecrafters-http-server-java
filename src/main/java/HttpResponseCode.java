public enum HttpResponseCode {
    HTTP_OK_200("HTTP/1.1 200 OK\r\n\r\n"),
    HTTP_NOT_FOUND_404("HTTP/1.1 404 Not Found\r\n\r\n");

    public final String responseCodeText;

    HttpResponseCode(String responseCodeText) {
        this.responseCodeText = responseCodeText;
    }
}
