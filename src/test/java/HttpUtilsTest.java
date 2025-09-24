import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class HttpUtilsTest {

    @Test
    void parseRequest() {

    }

    @ParameterizedTest
    @MethodSource("parseUrlFixtures")
    void parseUrl(String url, String expected) {
        assertThat(HttpUtils.parseUrl(url)).isEqualTo(expected);
    }

    private static Stream<Arguments> parseUrlFixtures() {
        return Stream.of(
                arguments("/abcdefg", "abcdefg"),
                arguments("/", "")
        );
    }
}