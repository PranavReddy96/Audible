# Exception Handling and Logging Implementation Guide

## Overview
This document describes the exception handling and logging implementation in the **audible-backend** project, following the structure from **SpringREST_Validation_02** but using **SLF4J/Logback** (Spring Boot's default) instead of Log4j2.

---

## 1. Project Structure

### Exception Handling Components
```
audible-backend/
├── src/main/java/com/audible/
│   ├── exception/
│   │   └── AudibleException.java          # Custom exception class
│   └── utility/
│       ├── ErrorInfo.java                 # Error response model
│       ├── ExceptionControllerAdvice.java # Global exception handler
│       └── LoggingAspect.java            # AOP logging aspect
└── src/main/resources/
    └── application.properties             # Configuration including logging
```

---

## 2. Logging Framework: SLF4J with Logback

### Why Logback?
- **Default in Spring Boot**: No additional dependencies needed
- **Simple Configuration**: Uses application.properties
- **Better Performance**: Faster than Log4j2 for most use cases
- **Native Spring Integration**: Seamless integration with Spring Boot

### Dependencies (pom.xml)
```xml
<!-- Logging is included by default with spring-boot-starter-web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <!-- No exclusions needed - uses default Logback -->
</dependency>
```

**Note**: We removed the Log4j2 dependency and the exclusion of `spring-boot-starter-logging`.

---

## 3. Logging Configuration (application.properties)

### File-Based Logging Configuration
```properties
# ==========================================
# Logging Configuration
# ==========================================

# Log file location - logs will be stored in the 'logs' directory
logging.file.name=logs/application.log

# Log file rotation settings
logging.logback.rollingpolicy.max-file-size=10MB
logging.logback.rollingpolicy.max-history=30
logging.logback.rollingpolicy.total-size-cap=1GB

# Log levels for different packages
logging.level.root=INFO
logging.level.com.audible=DEBUG
logging.level.org.springframework.web=INFO
logging.level.org.hibernate=INFO
logging.level.org.springframework.security=DEBUG

# Log pattern for console
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n

# Log pattern for file
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

### What This Configuration Does:
1. **Log File**: Creates `logs/application.log` in the project root
2. **Rotation**: 
   - Max file size: 10MB per file
   - Keeps 30 days of history
   - Total cap: 1GB
3. **Log Levels**:
   - Root: INFO (general application logs)
   - com.audible: DEBUG (your application code)
   - Spring Web: INFO
   - Hibernate: INFO
   - Spring Security: DEBUG
4. **Patterns**:
   - Console: Simple timestamp + message
   - File: Detailed with thread, level, logger name, and message

---

## 4. Exception Handling Components

### 4.1 ErrorInfo.java
**Purpose**: Standard error response model

```java
package com.audible.utility;

import java.time.LocalDateTime;

public class ErrorInfo {
    private String errorMessage;
    private Integer errorCode;
    private LocalDateTime timestamp;
    
    // Getters and setters...
}
```

**Response Example**:
```json
{
    "errorMessage": "Customer not found",
    "errorCode": 404,
    "timestamp": "2025-12-02T11:30:00"
}
```

---

### 4.2 AudibleException.java
**Purpose**: Custom checked exception for business logic errors

```java
package com.audible.exception;

public class AudibleException extends Exception {
    private static final long serialVersionUID = 1L;

    public AudibleException(String message) {
        super(message);
    }
}
```

**Usage in Service Layer**:
```java
if (customer == null) {
    throw new AudibleException("error.customer.notfound");
}
```

---

### 4.3 ExceptionControllerAdvice.java
**Purpose**: Global exception handler using `@RestControllerAdvice`

**Key Features**:
- Uses **SLF4J Logger** (not Log4j2)
- Handles multiple exception types
- Logs all exceptions
- Returns standardized error responses

**Logger Declaration**:
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public static final Logger LOGGER = LoggerFactory.getLogger(ExceptionControllerAdvice.class);
```

**Exception Handlers**:

1. **Generic Exception Handler**
```java
@ExceptionHandler(Exception.class)
public ResponseEntity<ErrorInfo> exceptionHandler(Exception exception) {
    ErrorInfo error = new ErrorInfo();
    error.setErrorMessage(environment.getProperty("General.EXCEPTION_MESSAGE"));
    error.setErrorCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
    error.setTimestamp(LocalDateTime.now());
    LOGGER.error(exception.getMessage(), exception);
    return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
}
```

2. **AudibleException Handler**
```java
@ExceptionHandler(AudibleException.class)
public ResponseEntity<ErrorInfo> audibleExceptionHandler(AudibleException exception) {
    ErrorInfo error = new ErrorInfo();
    error.setErrorMessage(environment.getProperty(exception.getMessage()));
    error.setTimestamp(LocalDateTime.now());
    error.setErrorCode(HttpStatus.BAD_REQUEST.value());
    LOGGER.error(exception.getMessage(), exception);
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
}
```

3. **Validation Exception Handlers**
   - `MethodArgumentNotValidException` - for @Valid annotations
   - `ConstraintViolationException` - for path variable validations
   - `HandlerMethodValidationException` - for method-level validations

---

### 4.4 LoggingAspect.java
**Purpose**: AOP-based logging for service layer exceptions

**Key Features**:
- Uses **SLF4J Logger** (not Log4j2)
- Automatically logs exceptions from service layer
- Uses `@AfterThrowing` advice

**Implementation**:
```java
package com.audible.utility;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class LoggingAspect {
    public static final Logger LOGGER = LoggerFactory.getLogger(LoggingAspect.class);

    @AfterThrowing(pointcut = "execution(* com.audible.service.impl.*Impl.*(..))", throwing = "exception")
    public void logServiceException(Exception exception) throws Exception {
        LOGGER.error(exception.getMessage(), exception);
    }
}
```

**Pointcut Explanation**:
- Targets: All methods in classes ending with `Impl` in `com.audible.service.impl` package
- When: After an exception is thrown
- Action: Logs the exception with full stack trace

---

## 5. Error Messages Configuration

All error messages are externalized in `application.properties`:

```properties
# General Errors
General.EXCEPTION_MESSAGE=Request could not be processed due to some issue. Please try again!

# Resource Errors
error.customer.notfound=Customer not found
error.audiobook.notfound=Audiobook not found
error.cart.notfound=Cart not found

# Validation Errors
error.validation.failed=Validation failed for the request

# Authentication Errors
error.invalid.credentials=Invalid username or password
```

---

## 6. How It All Works Together

### Request Flow with Exception Handling:

```
1. Client Request
   ↓
2. Controller Layer
   ↓
3. Service Layer (LoggingAspect monitors here)
   ↓
4. Exception Thrown (e.g., AudibleException)
   ↓
5. LoggingAspect logs the exception
   ↓
6. ExceptionControllerAdvice catches the exception
   ↓
7. Logs the exception again (with full context)
   ↓
8. Creates ErrorInfo response
   ↓
9. Returns standardized JSON error to client
```

### Example Scenario:

**Service Method**:
```java
public CustomerDTO getCustomer(Integer id) throws AudibleException {
    Customer customer = customerRepository.findById(id)
        .orElseThrow(() -> new AudibleException("error.customer.notfound"));
    return modelMapper.map(customer, CustomerDTO.class);
}
```

**What Happens**:
1. Customer not found → `AudibleException` thrown
2. `LoggingAspect` logs: "error.customer.notfound"
3. `ExceptionControllerAdvice` catches it
4. Retrieves message from properties: "Customer not found"
5. Creates `ErrorInfo` with code 400
6. Logs again with full stack trace
7. Returns JSON response to client

**Client Receives**:
```json
{
    "errorMessage": "Customer not found",
    "errorCode": 400,
    "timestamp": "2025-12-02T11:30:00"
}
```

**Log File Contains**:
```
2025-12-02 11:30:00 [http-nio-4040-exec-1] ERROR c.a.utility.LoggingAspect - error.customer.notfound
2025-12-02 11:30:00 [http-nio-4040-exec-1] ERROR c.a.utility.ExceptionControllerAdvice - error.customer.notfound
com.audible.exception.AudibleException: error.customer.notfound
    at com.audible.service.impl.CustomerServiceImpl.getCustomer(CustomerServiceImpl.java:45)
    ...
```

---

## 7. Key Differences from SpringREST_Validation_02

| Aspect | SpringREST_Validation_02 | audible-backend |
|--------|--------------------------|-----------------|
| **Logging Framework** | Log4j2 | SLF4J/Logback |
| **Logger Import** | `org.apache.logging.log4j.*` | `org.slf4j.*` |
| **Logger Factory** | `LogManager.getLogger()` | `LoggerFactory.getLogger()` |
| **Configuration** | log4j2.properties | application.properties |
| **Dependencies** | Excludes default logging + adds Log4j2 | Uses default Spring Boot logging |
| **Custom Exception** | InfyBankException | AudibleException |
| **Package Structure** | com.infy | com.audible |

---

## 8. Testing the Implementation

### 8.1 Verify Logging Setup

**Run the application and check**:
```bash
# Check if logs directory is created
ls logs/

# View the log file
cat logs/application.log
```

### 8.2 Test Exception Handling

**Test with invalid customer ID**:
```bash
curl http://localhost:4040/api/customers/99999
```

**Expected Response**:
```json
{
    "errorMessage": "Customer not found",
    "errorCode": 400,
    "timestamp": "2025-12-02T11:30:00"
}
```

**Check logs**:
```bash
tail -f logs/application.log
```

### 8.3 Test Validation Errors

**Test with invalid data**:
```bash
curl -X POST http://localhost:4040/api/customers \
  -H "Content-Type: application/json" \
  -d '{"email": "invalid-email"}'
```

**Expected**: Validation error with combined messages

---

## 9. Best Practices Implemented

✅ **Centralized Exception Handling**: All exceptions handled in one place  
✅ **Consistent Error Responses**: Standard ErrorInfo model  
✅ **Comprehensive Logging**: Both AOP and controller-level logging  
✅ **Externalized Messages**: All messages in properties file  
✅ **File-Based Logging**: Persistent logs with rotation  
✅ **Appropriate Log Levels**: DEBUG for application, INFO for frameworks  
✅ **Stack Trace Logging**: Full exception details in log files  
✅ **Timestamp in Responses**: Helps with debugging  

---

## 10. Maintenance and Troubleshooting

### Adding New Error Messages
1. Add to `application.properties`:
   ```properties
   error.new.error=Your error message here
   ```

2. Throw in service:
   ```java
   throw new AudibleException("error.new.error");
   ```

### Changing Log Levels
Update in `application.properties`:
```properties
logging.level.com.audible=TRACE  # More verbose
logging.level.com.audible=WARN   # Less verbose
```

### Log File Location
- Default: `logs/application.log` (relative to project root)
- Archived: `logs/application.log.2025-12-01.0.gz`

### Common Issues

**Issue**: Logs not appearing in file  
**Solution**: Check write permissions on `logs/` directory

**Issue**: Too many log files  
**Solution**: Adjust `max-history` or `total-size-cap`

**Issue**: Exceptions not logged  
**Solution**: Verify `@Component` and `@Aspect` annotations on LoggingAspect

---

## Summary

The audible-backend project now has:
- ✅ **Robust exception handling** with global `@RestControllerAdvice`
- ✅ **Comprehensive logging** using SLF4J/Logback
- ✅ **File-based logging** with automatic rotation
- ✅ **AOP-based exception logging** for service layer
- ✅ **Standardized error responses** with ErrorInfo model
- ✅ **Externalized error messages** in application.properties
- ✅ **Same structure as SpringREST_Validation_02** but without Log4j2

All changes maintain the same code structure and follow Spring Boot best practices!
