package com.sprint.mopl.global.exception;

import com.sprint.mopl.global.storage.ImageErrorCode;
import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MoplException.class)
    public ResponseEntity<ErrorResponse> handleMoplException(MoplException e) {
        ErrorCode errorCode = e.getErrorCode();
        var logEvent = log.atLevel(errorCode.getLevel());
        if (errorCode.getStatus().is5xxServerError()) {
            logEvent.setCause(e);
        }
        logEvent.log("요청 처리 실패 - code: {}, details: {}", errorCode, e.getDetails());

        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), e.getDetails()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException e) {
        ErrorCode errorCode = CommonErrorCode.UNAUTHORIZED;
        log.atLevel(errorCode.getLevel())
                .log("인증 실패 - exceptionType: {}", e.getClass().getSimpleName());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), Map.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e) {
        ErrorCode errorCode = CommonErrorCode.FORBIDDEN;
        log.atLevel(errorCode.getLevel())
                .log("인가 실패 - exceptionType: {}", e.getClass().getSimpleName());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), Map.of()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception e) {
        ErrorCode errorCode = CommonErrorCode.INVALID_REQUEST;
        log.atLevel(errorCode.getLevel())
                .log("잘못된 요청 - exceptionType: {}", e.getClass().getSimpleName());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), Map.of()));
    }

    // 서버 업로드 한도(10MB)를 넘으면 컨트롤러 전에 막혀 기본 응답이 413이 되므로, 5MB 초과와 같은 400으로 맞춘다.
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e) {
        ErrorCode errorCode = ImageErrorCode.IMAGE_TOO_LARGE;
        log.atLevel(errorCode.getLevel())
                .log("업로드 한도 초과 - exceptionType: {}", e.getClass().getSimpleName());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        ErrorCode errorCode = CommonErrorCode.INVALID_REQUEST;
        Map<String, String> details = new LinkedHashMap<>();
        e.getBindingResult()
                .getFieldErrors()
                .forEach(fieldError -> details.put(
                        fieldError.getField(),
                        fieldError.getDefaultMessage() == null ? "invalid" : fieldError.getDefaultMessage()));
        e.getBindingResult()
                .getGlobalErrors()
                .forEach(globalError -> details.put(
                        globalError.getObjectName(),
                        globalError.getDefaultMessage() == null ? "invalid" : globalError.getDefaultMessage()));
        log.atLevel(errorCode.getLevel())
                .log(
                        "유효성 검사 실패 - code: {}, errorCount: {}",
                        errorCode,
                        e.getBindingResult().getErrorCount());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), details));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException e) {
        ErrorCode errorCode = CommonErrorCode.INVALID_REQUEST;
        Map<String, String> details = new LinkedHashMap<>();
        e.getConstraintViolations()
                .forEach(violation -> details.put(
                        violation.getPropertyPath().toString(),
                        violation.getMessage() == null ? "invalid" : violation.getMessage()));
        log.atLevel(errorCode.getLevel()).log("제약 조건 위반 - violationCount: {}", details.size());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), details));
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrencyFailure(ConcurrencyFailureException e) {
        ErrorCode errorCode = CommonErrorCode.CONCURRENCY_CONFLICT;
        log.atLevel(errorCode.getLevel())
                .log("동시성 충돌 발생 - exceptionType: {}", e.getClass().getSimpleName());
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), Map.of()));
    }

    // SSE 정상 타임아웃 및 클라이언트 연결 종료 시 text/event-stream에 JSON 직렬화를 시도하지 않도록 빈 응답으로 종료한다.
    @ExceptionHandler({AsyncRequestTimeoutException.class, AsyncRequestNotUsableException.class})
    public ResponseEntity<Void> handleAsyncDisconnect(Exception e) {
        log.debug("비동기 스트림 종료 - type: {}", e.getClass().getSimpleName());
        if (e instanceof AsyncRequestTimeoutException) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        if (e instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            CommonErrorCode errorCode = switch (status.value()) {
                case 401 -> CommonErrorCode.UNAUTHORIZED;
                case 403 -> CommonErrorCode.FORBIDDEN;
                case 404 -> CommonErrorCode.RESOURCE_NOT_FOUND;
                case 405 -> CommonErrorCode.METHOD_NOT_ALLOWED;
                default ->
                    status.is4xxClientError() ? CommonErrorCode.INVALID_REQUEST : CommonErrorCode.INTERNAL_SERVER_ERROR;
            };
            if (status.is4xxClientError()) {
                log.warn(
                        "요청 처리 실패 - status: {}, type: {}",
                        status.value(),
                        e.getClass().getSimpleName());
            } else {
                log.error(
                        "요청 처리 실패 - status: {}, type: {}",
                        status.value(),
                        e.getClass().getSimpleName(),
                        e);
            }
            return ResponseEntity.status(status)
                    .headers(springError.getHeaders())
                    .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), Map.of()));
        }

        log.error("예상하지 못한 내부 오류", e);
        ErrorCode errorCode = CommonErrorCode.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(e.getClass().getSimpleName(), errorCode.getMessage(), Map.of()));
    }
}
