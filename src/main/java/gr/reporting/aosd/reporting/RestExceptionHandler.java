package gr.reporting.aosd.reporting;

import gr.reporting.aosd.reporting.error.handling.ReportingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@ControllerAdvice(annotations = RestController.class)
class RestExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    private ResponseEntity<Object> handleExternalServiceException(final ReportingException ex,
            @NonNull final WebRequest request) {
        log.error("API Error happened!", ex);
        return handleExceptionInternal(ex, ex.apiError(), new HttpHeaders(),
            HttpStatusCode.valueOf(ex.getStatus().value()), request);
    }
}