package gr.reporting.aosd.reporting.error.handling;

import static java.lang.String.join;

import java.util.List;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
class ApiError {

    private static final String DELIMITER_FOR_ERROR_MESSAGES = ", ";

    private int httpStatus;
    private String errorMessage;

    private ApiError(final String errorMessage) {
        this.errorMessage = errorMessage;
    }

    ApiError(final HttpStatus status, final List<String> errors) {
        this(join(DELIMITER_FOR_ERROR_MESSAGES, errors));
        this.httpStatus = status.value();
    }
}