public record HttpRequest (
    HttpVerb verb,
    String url,
    String protocol) { }
