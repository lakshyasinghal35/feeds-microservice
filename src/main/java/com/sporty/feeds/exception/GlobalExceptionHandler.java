package com.sporty.feeds.exception;

import com.sporty.feeds.config.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler
    ResponseEntity<Object> handleInvalidMessage(InvalidFeedMessageException ex, WebRequest request) {
        ProblemDetail body = rejectedMessage(HttpStatus.BAD_REQUEST, ex.getErrorCode(), ex.getMessage());
        return handleExceptionInternal(ex, body, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    /** The API key is missing or unknown. */
    @ExceptionHandler
    ResponseEntity<Object> handleUnauthenticated(AuthenticationException ex, WebRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.WWW_AUTHENTICATE, "ApiKey");
        return refuseAccess(ex, headers, HttpStatus.UNAUTHORIZED, "A valid X-API-Key header is required", request);
    }

    /** The API key is valid, but not for this path. */
    @ExceptionHandler
    ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        return refuseAccess(
                ex, new HttpHeaders(), HttpStatus.FORBIDDEN, "This API key does not allow access to this path", request);
    }

    @ExceptionHandler
    ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        log.error("Unexpected error while handling a request", ex);
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
        return handleExceptionInternal(ex, body, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String detail = ex.getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .sorted()
                .collect(Collectors.joining("; "));
        ProblemDetail body = rejectedMessage(status, ErrorCode.INVALID_FEED_MESSAGE, detail);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = rejectedMessage(status, ErrorCode.INVALID_FEED_MESSAGE, describeUnreadableBody(ex));
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    /** Every error response passes through here, so each error body gets the request id. */
    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ProblemDetail problem) {
            problem.setProperty("requestId", MDC.get(RequestIdFilter.MDC_KEY));
        }
        return super.createResponseEntity(body, headers, status, request);
    }

    private ResponseEntity<Object> refuseAccess(
            Exception ex, HttpHeaders headers, HttpStatus status, String detail, WebRequest request) {
        HttpServletRequest httpRequest = ((ServletWebRequest) request).getRequest();
        log.warn("Refused access for {} {} : {}", httpRequest.getMethod(), httpRequest.getRequestURI(), detail);
        return handleExceptionInternal(ex, ProblemDetail.forStatusAndDetail(status, detail), headers, status, request);
    }

    private static ProblemDetail rejectedMessage(HttpStatusCode status, ErrorCode errorCode, String detail) {
        log.warn("Rejected feed message: {}", detail);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("errorCode", errorCode);
        return problem;
    }

    private static String describeUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof DatabindException cause && !cause.getPath().isEmpty()) {
            String field = cause.getPath().stream()
                    .map(JacksonException.Reference::getPropertyName)
                    .collect(Collectors.joining("."));
            return "%s has a value of the wrong type".formatted(field);
        }
        return "Request body must be a single valid JSON object";
    }
}
