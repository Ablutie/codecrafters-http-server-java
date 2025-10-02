public enum HttpResponseCode {
    HTTP_OK_200("HTTP/1.1 200 OK"),
    HTTP_NOT_FOUND_404("HTTP/1.1 404 Not Found"),
    HTTP_CREATED_201("HTTP/1.1 201 Created");

    public final String responseCodeText;

    HttpResponseCode(String responseCodeText) {
        this.responseCodeText = responseCodeText;
    }
}
