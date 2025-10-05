package com.employee.general.exception;

import com.employee.general.exception.CustomException;
import com.employee.general.exception.DeviceChangedException;
import com.employee.general.exception.RefreshTokenException;
import com.employee.general.exception.UserBlockedException;
import com.employee.general.response.ApiResponse;
import com.employee.general.response.ValidationErrorResponse;
import io.jsonwebtoken.ClaimJwtException;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

import static com.employee.general.utils.PublicFunctions.camelToSnake;
import static com.employee.general.utils.PublicFunctions.getMessage;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ApiResponse<?>> handleCustomException(CustomException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(RefreshTokenException.class)
    public ResponseEntity<ApiResponse<?>> handleRefreshTokenException(RefreshTokenException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(ex.getMessage()));
    }


    @ExceptionHandler(AttemptLimitExceededException.class)
    public ResponseEntity<ApiResponse<?>> handleAttemptLimitExceededException(AttemptLimitExceededException ex) {

        Map<String, Object> data = new HashMap<>();
        data.put("attemptsLeft", ex.getAttemptsLeft());
        data.put("blocked", ex.isBlocked());

        return ResponseEntity.badRequest().body(new ApiResponse<>(false, ex.getMessage(), data));
    }


    @ExceptionHandler(DeviceChangedException.class)
    public ResponseEntity<ApiResponse<?>> handleDeviceChanged(DeviceChangedException ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("deviceChanged", true);

        return ResponseEntity.status(HttpStatus.TEMPORARY_REDIRECT).body(new ApiResponse<>(false, ex.getMessage(), data));
    }



    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ValidationErrorResponse> handleConstraintValidationExceptions(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();

        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String fieldPath = violation.getPropertyPath().toString();
            String snakeCaseField = camelToSnake(fieldPath);
            errors.put(snakeCaseField, violation.getMessage());
        }

        return ResponseEntity.unprocessableEntity().body(ValidationErrorResponse.of(getMessage("validation_error"), errors));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            String snakeCaseField = camelToSnake(fieldName);
            errors.put(snakeCaseField, errorMessage);
        });

        return ResponseEntity.unprocessableEntity().body(ValidationErrorResponse.of(getMessage("validation_error"), errors));

    }


    // Unauthorized (401)
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(Exception ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage()));
    }

    // Authentication Failure (401)
    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(Exception ex) {
        ex.printStackTrace();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(getMessage("credentials.incorrect")));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorizedException(UnauthorizedException ex) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleUsernameNotFoundException(Exception ex) {
        ex.printStackTrace();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(getMessage("credentials.incorrect")));
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiResponse<Void>> handleExpiredJwtException(Exception ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("انتهت صلاحية الجلسة, أعد تسجيل الدخول من فضلك"));
    }

    @ExceptionHandler(ClaimJwtException.class)
    public ResponseEntity<ApiResponse<Void>> handleClaimJwtException(Exception ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(org.springframework.security.authentication.AuthenticationCredentialsNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthRequired(Exception ex) {
        ex.printStackTrace();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(getMessage("unauthorized")));
    }

    // Method Not Allowed (405)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiResponse.error("HTTP Method does not supported"));
    }


    // Unsupported Media Type (415)
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        ex.printStackTrace(); // Or use a logger

        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ApiResponse.error(getMessage("content_type_not_supported")));
    }

    // Not Found (typically handled by Spring, but can be caught)
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoHandlerFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleEntityNotFoundException(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<String>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        ex.printStackTrace(); // Or use a logger

        return ResponseEntity
                .badRequest()
                .body(new ApiResponse<>(false, getMessage("manipulated_data_error"), null));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<String>> handleIllegalStateException(IllegalStateException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>(false, ex.getMessage(), null));
    }


    @ExceptionHandler(UserBlockedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<ApiResponse<?>> handleUserBlockedException(Exception ex) {

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage()));

    }


    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<?>> handleBadRequestException(BadRequestException ex) {
        ex.printStackTrace(); // Or use a logger

        return ResponseEntity.badRequest().body(new ApiResponse<>(false, ex.getMessage(), null));


    }

    @ExceptionHandler(com.employee.general.exception.BadRequestException.class)
    public ResponseEntity<ApiResponse<?>> handleBadRequestException(com.employee.general.exception.BadRequestException ex) {
        ex.printStackTrace(); // Or use a logger

        return ResponseEntity.badRequest().body(new ApiResponse<>(false, ex.getMessage(), null));


    }
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ApiResponse<?>> handleOtherExceptions(Exception ex) {

        ex.printStackTrace(); // Or use a logger


        return ResponseEntity.internalServerError()
                .body(new ApiResponse<>(false,getMessage("server_error"),ex.getMessage()));

    }


}
