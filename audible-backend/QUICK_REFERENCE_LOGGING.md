# Quick Reference: Exception Handling & Logging

## 📋 What Was Done

### ✅ Implemented in audible-backend:
1. **Global Exception Handler** (`ExceptionControllerAdvice.java`)
2. **AOP Logging Aspect** (`LoggingAspect.java`)
3. **File-based Logging** (logs/application.log)
4. **Error Response Model** (`ErrorInfo.java`)
5. **Custom Exception** (`AudibleException.java`)

### ✅ Using SLF4J/Logback (NOT Log4j2)
- Simpler configuration
- Spring Boot's default
- No extra dependencies needed

---

## 🔧 How to Use

### Throwing Exceptions in Service Layer
```java
// In your service implementation
if (customer == null) {
    throw new AudibleException("error.customer.notfound");
}
```

### Adding New Error Messages
```properties
# In application.properties
error.your.new.error=Your error message here
```

### Checking Logs
```bash
# View real-time logs
tail -f logs/application.log

# Search for errors
grep ERROR logs/application.log
```

---

## 📁 Log File Details

**Location**: `logs/application.log`  
**Max Size**: 10MB per file  
**History**: 30 days  
**Total Cap**: 1GB  
**Format**: `2025-12-02 11:30:00 [thread] ERROR logger.name - message`

---

## 🎯 What Gets Logged

1. **Service Layer Exceptions** (via LoggingAspect)
2. **All Controller Exceptions** (via ExceptionControllerAdvice)
3. **Full Stack Traces** (in log file)
4. **Validation Errors** (combined messages)

---

## 📊 Error Response Format

```json
{
    "errorMessage": "Customer not found",
    "errorCode": 400,
    "timestamp": "2025-12-02T11:30:00"
}
```

---

## 🔍 Testing

```bash
# Start application
mvn spring-boot:run

# Test exception handling
curl http://localhost:4040/api/customers/99999

# Check logs
cat logs/application.log
```

---

## 📚 Documentation

- **Full Guide**: `EXCEPTION_LOGGING_GUIDE.md`
- **Changes Summary**: `LOGGING_CHANGES_SUMMARY.md`
- **This File**: Quick reference

---

## ⚙️ Configuration Summary

### pom.xml
- ✅ Uses default Spring Boot logging (Logback)
- ❌ No Log4j2 dependencies

### application.properties
- ✅ Logging configuration added (lines 27-51)
- ✅ Error messages externalized (lines 53+)

### Java Files
- ✅ ExceptionControllerAdvice.java - Uses SLF4J
- ✅ LoggingAspect.java - Uses SLF4J
- ✅ ErrorInfo.java - Response model
- ✅ AudibleException.java - Custom exception

---

## 🎉 All Done!

Same structure as **SpringREST_Validation_02** but using **SLF4J/Logback** instead of Log4j2.
