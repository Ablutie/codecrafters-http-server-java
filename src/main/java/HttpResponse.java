public record HttpResponse (
        HttpResponseCode responseCode,
        String content
){
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(responseCode.responseCodeText);
        if (content != null) {
            sb.append("Content-Type: text/plain\r\nContent-Length: ")
                    .append(content.length())
                    .append("\r\n\r\n")
                    .append(content);
        } else {
            sb.append("\r\n");
        }
        return sb.toString();
    }
}
