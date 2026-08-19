package com.Payment_Gateway.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
 
@ControllerAdvice
public class GlobalExceptionHandler {

    // =========================================================
    // Helper Method
    // =========================================================

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message
        );

        return new ResponseEntity<>(error, status);
    }

    // =========================================================
    // Merchant Exceptions
    // =========================================================

    @ExceptionHandler(MerchantNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMerchantNotFound(
            MerchantNotFoundException ex) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmail(
            DuplicateEmailException ex) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicatePhoneException.class)
    public ResponseEntity<ErrorResponse> handleDuplicatePhone(
            DuplicatePhoneException ex) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateBusinessNameException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateBusinessName(
            DuplicateBusinessNameException ex) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(MerchantAlreadyActiveException.class)
    public ResponseEntity<ErrorResponse> handleMerchantAlreadyActive(
            MerchantAlreadyActiveException ex) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    @ExceptionHandler(MerchantAlreadyInactiveException.class)
    public ResponseEntity<ErrorResponse> handleMerchantAlreadyInactive(
            MerchantAlreadyInactiveException ex) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    @ExceptionHandler(MerchantInactiveException.class)
    public ResponseEntity<ErrorResponse> handleMerchantInactive(
            MerchantInactiveException ex) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    // =========================================================
    // API Key Exceptions
    // =========================================================

    @ExceptionHandler(ApiKeyNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleApiKeyNotFound(
            ApiKeyNotFoundException ex) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    @ExceptionHandler(ApiKeyAlreadyActiveException.class)
    public ResponseEntity<ErrorResponse> handleApiKeyAlreadyActive(
            ApiKeyAlreadyActiveException ex) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    @ExceptionHandler(ApiKeyAlreadyRevokedException.class)
    public ResponseEntity<ErrorResponse> handleApiKeyAlreadyRevoked(
            ApiKeyAlreadyRevokedException ex) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateTestKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateTestKey(
            DuplicateTestKeyException ex) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicateProductionKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateProductionKey(
            DuplicateProductionKeyException ex) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidApiKeyException.class)
    public ResponseEntity<ErrorResponse> handleInvalidApiKey(
            InvalidApiKeyException ex) {

        return buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage()
        );
    }
        // =========================================================
    // Payment Exceptions
    // =========================================================

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePaymentNotFound(
            PaymentNotFoundException ex) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }
    @ExceptionHandler(InvalidPaymentAmountException.class)
public ResponseEntity<ErrorResponse> handleInvalidPaymentAmount(
        InvalidPaymentAmountException ex) {

    return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
    );
}

@ExceptionHandler(UnsupportedCurrencyException.class)
public ResponseEntity<ErrorResponse> handleUnsupportedCurrency(
        UnsupportedCurrencyException ex) {

    return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
    );
}

@ExceptionHandler(InvalidPaymentStatusException.class)
public ResponseEntity<ErrorResponse> handleInvalidPaymentStatus(
        InvalidPaymentStatusException ex) {

    return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
    );
}

@ExceptionHandler(PaymentAlreadyCancelledException.class)
public ResponseEntity<ErrorResponse> handlePaymentAlreadyCancelled(
        PaymentAlreadyCancelledException ex) {

    return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
    );
}

@ExceptionHandler(DuplicatePaymentReferenceException.class)
public ResponseEntity<ErrorResponse> handleDuplicatePaymentReference(
        DuplicatePaymentReferenceException ex) {

    return buildErrorResponse(
            HttpStatus.CONFLICT,
            ex.getMessage()
    );
}

@ExceptionHandler(DuplicateOrderIdException.class)
public ResponseEntity<ErrorResponse> handleDuplicateOrderId(
        DuplicateOrderIdException ex) {

    return buildErrorResponse(
            HttpStatus.CONFLICT,
            ex.getMessage()
    );
}

    @ExceptionHandler(RefundNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRefundNotFound(
            RefundNotFoundException ex) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }
        @ExceptionHandler(InvalidRefundAmountException.class)
public ResponseEntity<ErrorResponse> handleInvalidRefundAmountException(
        InvalidRefundAmountException ex) {

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage()
    );

    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
}
      @ExceptionHandler(InvalidRefundStatusException.class)
public ResponseEntity<ErrorResponse> handleInvalidRefundStatusException(
        InvalidRefundStatusException ex) {

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage()
    );

    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
}
     
        @ExceptionHandler(RefundLimitExceededException.class)
public ResponseEntity<ErrorResponse> handleRefundLimitExceededException(
        RefundLimitExceededException ex) {

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.CONFLICT.value(),
            HttpStatus.CONFLICT.getReasonPhrase(),
            ex.getMessage()
    );

    return new ResponseEntity<>(error, HttpStatus.CONFLICT);
}
      @ExceptionHandler(PaymentNotRefundableException.class)
public ResponseEntity<ErrorResponse> handlePaymentNotRefundableException(
        PaymentNotRefundableException ex) {

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage()
    );

    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
}
    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTransactionNotFound(
            TransactionNotFoundException ex) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }
    @ExceptionHandler(InvalidTransactionStatusException.class)
public ResponseEntity<ErrorResponse> handleInvalidTransactionStatus(
        InvalidTransactionStatusException ex) {

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage()
    );

    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
}

@ExceptionHandler(InvalidTransactionAmountException.class)
public ResponseEntity<ErrorResponse> handleInvalidTransactionAmount(
        InvalidTransactionAmountException ex) {

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            ex.getMessage()
    );

    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
}
@ExceptionHandler(DuplicateGatewayTransactionException.class)
public ResponseEntity<ErrorResponse> handleDuplicateGatewayTransaction(
        DuplicateGatewayTransactionException ex) {

    ErrorResponse error = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.CONFLICT.value(),
            HttpStatus.CONFLICT.getReasonPhrase(),
            ex.getMessage()
    );

    return new ResponseEntity<>(error, HttpStatus.CONFLICT);
}


    // =========================================================
    // Validation Exceptions
    // =========================================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {

            errors.put(
                    error.getField(),
                    error.getDefaultMessage()
            );
        }

        return new ResponseEntity<>(
                errors,
                HttpStatus.BAD_REQUEST
        );
    }
    // =========================================================
// Authentication & JWT Exceptions
// =========================================================

@ExceptionHandler(AuthenticationFailedException.class)
public ResponseEntity<ErrorResponse> handleAuthenticationFailed(
        AuthenticationFailedException ex) {

    return buildErrorResponse(
            HttpStatus.UNAUTHORIZED,
            ex.getMessage()
    );
}

@ExceptionHandler(InvalidJwtException.class)
public ResponseEntity<ErrorResponse> handleInvalidJwt(
        InvalidJwtException ex) {

    return buildErrorResponse(
            HttpStatus.UNAUTHORIZED,
            ex.getMessage()
    );
}

@ExceptionHandler(UnauthorizedAccessException.class)
public ResponseEntity<ErrorResponse> handleUnauthorizedAccess(
        UnauthorizedAccessException ex) {

    return buildErrorResponse(
            HttpStatus.UNAUTHORIZED,
            ex.getMessage()
    );
}

@ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<ErrorResponse> handleIllegalArgument(
        IllegalArgumentException ex) {

    return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
    );
}

    // =========================================================
    // Generic Exception
    // =========================================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception ex) {

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage()
        );
    }

}
