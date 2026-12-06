package gr.reporting.aosd.reporting.error.handling;

import static java.lang.String.join;
import static java.util.Collections.singletonList;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;

@Getter
public class ReportingException extends RuntimeException {

    public static final String LIST_SEPARATOR = ", ";
    private static final String EMPTY_ERROR_LIST_MESSAGE = "Cannot create a Reporting exception without a message";
    private final HttpStatus status;
    @JsonIgnore
    private final List<String> errors;

    public ReportingException(HttpStatus status, ErrorMessage error, Object... errorParams) {
        super(message(singletonList(error.getError(errorParams))));
        this.errors = singletonList(error.getError(errorParams));
        this.status = status;
    }

    public ReportingException(HttpStatus status, ErrorMessage error, Throwable throwable,
            Object... errorParams) {
        super(message(singletonList(error.getError(errorParams))), throwable);
        this.errors = singletonList(error.getError(errorParams));
        this.status = status;
    }

    public ReportingException(final HttpStatus status, final List<String> errors) {
        super(message(errors));
        this.errors = errors;
        this.status = status;
    }

    private static String message(List<String> errors) {
        Assert.notEmpty(errors, EMPTY_ERROR_LIST_MESSAGE);
        return join(LIST_SEPARATOR, errors);
    }

    public final ApiError apiError() {
        return new ApiError(status, errors);
    }
}
