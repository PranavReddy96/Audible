# Audible Exception Handling Framework

## Overview
This document explains the custom exception handling framework for the Audible backend application.

## Components

### 1. **AudibleException.java**
A single, flexible custom exception class that can handle all types of errors in the application.

**Features:**
- Supports custom error messages
- Includes HTTP status code
- Optional error code for categorization
- Can wrap underlying exceptions

**Usage Example:**
```java
// Simple exception
throw new AudibleException("Audiobook not found");

// With HTTP status
throw new AudibleException("Unauthorized access", HttpStatus.UNAUTHORIZED);

// With cause
throw new AudibleException("Database error", HttpStatus.INTERNAL_SERVER_ERROR, ex);
```

### 2. **GlobalExceptionHandler.java**
A centralized exception handler that catches all exceptions and returns consistent error responses.

**Handles:**
- `AudibleException` - Custom application exceptions
- `MethodArgumentNotValidException` - Bean validation errors
- `HandlerMethodValidationException` - Method parameter validation
- `Exception` - All other uncaught exceptions

**Error Response Format:**
```json
{
  "timestamp": "2025-12-02T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Audiobook not found with id: 123",
  "path": "/audiobook/view-audio/123",
  "fieldErrors": {
    "email": "Email must be valid",
    "password": "Password must be at least 8 characters"
  }
}
```

### 3. **application.properties**
Contains all error messages for easy maintenance and internationalization.

**Categories:**
- General Errors
- Resource Errors
- Duplicate Resource Errors
- Authentication Errors
- Cart Errors
- Payment Errors
- Library Errors
- Business Logic Errors
- Success Messages

## Usage in Services

### Example 1: Resource Not Found
```java
@Service
public class AudiobookService {
    
    public AudiobookDto findById(Long id) {
        return audiobookRepository.findById(id)
            .map(audiobookMapper::toDto)
            .orElseThrow(() -> new AudibleException(
                "Audiobook not found with id: " + id,
                HttpStatus.NOT_FOUND
            ));
    }
}
```

### Example 2: Duplicate Resource
```java
@Service
public class CustomerService {
    
    public CustomerDto register(RegisterRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new AudibleException(
                "Email address already registered: " + request.getEmail(),
                HttpStatus.CONFLICT
            );
        }
        // Registration logic...
    }
}
```

### Example 3: Validation Error
```java
@Service
public class CartService {
    
    public CartDto addToCart(Long customerId, Long audiobookId) {
        if (customerId == null || audiobookId == null) {
            throw new AudibleException(
                "Customer ID and Audiobook ID are required",
                HttpStatus.BAD_REQUEST
            );
        }
        // Add to cart logic...
    }
}
```

### Example 4: Using Messages from Properties
```java
@Service
public class PaymentService {
    
    @Autowired
    private MessageSource messageSource;
    
    public void processPayment(PaymentRequestDto request) {
        if (balance < amount) {
            String message = messageSource.getMessage(
                "error.payment.insufficient.funds",
                null,
                LocaleContextHolder.getLocale()
            );
            throw new AudibleException(message, HttpStatus.PAYMENT_REQUIRED);
        }
    }
}
```

## Benefits

1. **Consistency**: All errors follow the same response format
2. **Simplicity**: Single exception class for all scenarios
3. **Flexibility**: Can specify different HTTP status codes
4. **Maintainability**: Error messages centralized in properties file
5. **Internationalization Ready**: Easy to add multiple language support
6. **Clean Code**: No need for multiple exception classes
7. **Better Testing**: Easier to test with a single exception type

## HTTP Status Codes Used

| Status Code | Usage |
|------------|-------|
| 400 BAD_REQUEST | Validation errors, invalid input |
| 401 UNAUTHORIZED | Authentication failures |
| 403 FORBIDDEN | Authorization failures |
| 404 NOT_FOUND | Resource not found |
| 409 CONFLICT | Duplicate resources |
| 402 PAYMENT_REQUIRED | Payment failures |
| 500 INTERNAL_SERVER_ERROR | Unexpected errors |

## Testing

The exception handler automatically provides clean error responses for all tests. No need to mock exception handling in unit tests!

## Future Enhancements

- Add support for multiple languages (i18n)
- Add error logging with correlation IDs
- Add error monitoring/alerting integration
- Add custom error codes for client-side handling
