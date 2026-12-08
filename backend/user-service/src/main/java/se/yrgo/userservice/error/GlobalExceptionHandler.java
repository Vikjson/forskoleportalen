package se.yrgo.userservice.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusiness(BusinessException ex) {
        log.info("Business error: {} - {}", ex.getErrorCode(), ex.getMessage());
        return problem(ex.getStatus(), ex.getTitle(), ex.getMessage(), ex.getErrorCode());
    }
//
//    @ExceptionHandler(ConstraintViolationException.class)
//    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
//        return problem(HttpStatus.BAD_REQUEST, "Invalid request", ex.getMessage(), "VALIDATION_FAILED");
//    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgEx(IllegalArgumentException ex) {
        log.info("Invalid argument encountered: {}", ex.getMessage());
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid request parameters",
                "Encountered error in request parameter(s): " + ex.getMessage(),
                "ILLEGAL_ARG");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        String correlationId = UUID.randomUUID().toString();
        log.error("Unhandled exception, correlationId={}", correlationId, ex);
        ProblemDetail pd = problem(HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred. Quote the correlation ID when contacting support.",
                "INTERNAL_ERROR");
        pd.setProperty("correlationId", correlationId);
        return pd;
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {

        if (body instanceof ProblemDetail pd) {
            pd.setProperty("timestamp", Instant.now());
            pd.setProperty("errorCode", "HTTP_" + statusCode.value());
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    private ProblemDetail problem(HttpStatusCode status, String title, String detail, String errorCode) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setProperty("errorCode", errorCode);
        pd.setProperty("timestamp", Instant.now());
        return pd;
    }
}
