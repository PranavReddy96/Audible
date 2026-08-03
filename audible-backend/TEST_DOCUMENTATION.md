# Audible Backend API Test Cases Documentation

## Overview
This document provides comprehensive test cases for all API endpoints in the Audible Backend application. The tests are organized by controller and cover both positive and negative scenarios.

---

## Table of Contents
1. [Audiobook API Tests](#audiobook-api-tests)
2. [Cart API Tests](#cart-api-tests)
3. [Customer API Tests](#customer-api-tests)
4. [Library API Tests](#library-api-tests)
5. [Payment API Tests](#payment-api-tests)
6. [Integration Tests](#integration-tests)
7. [Running Tests](#running-tests)

---

## Audiobook API Tests

### Endpoint: `GET /audiobook/all-audiobooks`
**Description:** Retrieve all audiobooks

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| AB-001 | Get all audiobooks successfully | Returns list of audiobooks | 200 OK |
| AB-002 | Get all audiobooks when empty | Returns empty list | 200 OK |

### Endpoint: `GET /audiobook/view-audio/{audioId}`
**Description:** Retrieve a specific audiobook by ID

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| AB-003 | Get audiobook with valid ID | Returns audiobook details | 200 OK |
| AB-004 | Get audiobook with invalid ID | Returns error message | 500 Error |

### Endpoint: `GET /audiobook/search?query={query}`
**Description:** Search audiobooks by query string

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| AB-005 | Search with valid query (results found) | Returns matching audiobooks | 200 OK |
| AB-006 | Search with valid query (no results) | Returns empty list | 200 OK |
| AB-007 | Search with empty query | Returns validation error | 400 Bad Request |
| AB-008 | Search returning multiple results | Returns all matching audiobooks | 200 OK |

---

## Cart API Tests

### Endpoint: `POST /cart/addtocart/{customerId}/{audioId}`
**Description:** Add an audiobook to customer's cart

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CART-001 | Add audiobook to cart successfully | Returns updated cart | 200 OK |
| CART-002 | Add audiobook with invalid customer ID | Returns error message | 500 Error |

### Endpoint: `GET /cart/viewcart/{customerId}`
**Description:** View customer's cart

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CART-003 | View cart with items | Returns cart with items and total | 200 OK |
| CART-004 | View empty cart | Returns cart with empty items list | 200 OK |

### Endpoint: `DELETE /cart/delete/{customerId}/{audioId}`
**Description:** Remove an item from cart

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CART-005 | Remove item from cart successfully | Returns updated cart | 200 OK |
| CART-006 | Remove non-existent item from cart | Returns error message | 500 Error |

### Endpoint: `DELETE /cart/clear/{customerId}`
**Description:** Clear all items from cart

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CART-007 | Clear cart successfully | Returns no content | 204 No Content |
| CART-008 | Clear cart for non-existent customer | Returns error message | 500 Error |

---

## Customer API Tests

### Endpoint: `POST /customer/register`
**Description:** Register a new customer

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CUST-001 | Register with valid details | Returns customer details | 200 OK |
| CUST-002 | Register with duplicate email | Returns error message | 500 Error |
| CUST-003 | Register with missing required fields | Returns validation error | 400 Bad Request |

### Endpoint: `POST /customer/login`
**Description:** Login existing customer

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CUST-004 | Login with valid credentials | Returns auth token and customer info | 200 OK |
| CUST-005 | Login with invalid credentials | Returns error message | 500 Error |
| CUST-006 | Login with locked account | Returns account locked message | 500 Error |

### Endpoint: `GET /customer/view-profile/{customerId}`
**Description:** View customer profile

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CUST-007 | View profile with valid customer ID | Returns customer profile | 200 OK |
| CUST-008 | View profile with invalid customer ID | Returns error message | 500 Error |

### Endpoint: `PUT /customer/change-password`
**Description:** Change customer password

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CUST-009 | Change password with correct old password | Password changed successfully | 200 OK |
| CUST-010 | Change password with incorrect old password | Returns error message | 500 Error |

### Endpoint: `PUT /customer/forgot-password`
**Description:** Reset forgotten password

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| CUST-011 | Reset password with valid email | Password reset successfully | 200 OK |
| CUST-012 | Reset password with non-existent email | Returns error message | 500 Error |

---

## Library API Tests

### Endpoint: `GET /library/{customerId}`
**Description:** View customer's library

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| LIB-001 | View library with audiobooks | Returns list of owned audiobooks | 200 OK |
| LIB-002 | View empty library | Returns empty list | 200 OK |
| LIB-003 | View library for non-existent customer | Returns error message | 500 Error |

### Endpoint: `POST /library/add/{customerId}/{audioId}`
**Description:** Add audiobook to library

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| LIB-004 | Add audiobook to library successfully | Audiobook added | 200 OK |
| LIB-005 | Add duplicate audiobook to library | Returns error message | 500 Error |
| LIB-006 | Add non-existent audiobook | Returns error message | 500 Error |

### Endpoint: `POST /library/add-cart/{customerId}`
**Description:** Add all cart items to library

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| LIB-007 | Add cart items to library successfully | All items added | 200 OK |
| LIB-008 | Add from empty cart | Returns error message | 500 Error |
| LIB-009 | Add for non-existent customer | Returns error message | 500 Error |

### Endpoint: `DELETE /library/delete/{customerId}/{audioId}`
**Description:** Remove audiobook from library

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| LIB-010 | Remove audiobook successfully | Returns no content | 204 No Content |
| LIB-011 | Remove non-existent audiobook | Returns error message | 500 Error |
| LIB-012 | Remove for non-existent customer | Returns error message | 500 Error |

---

## Payment API Tests

### Endpoint: `POST /payment/pay/{customerId}/{amount}`
**Description:** Process payment

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| PAY-001 | Process payment successfully | Returns transaction ID | 200 OK |
| PAY-002 | Process payment with insufficient funds | Returns error message | 500 Error |
| PAY-003 | Process payment with invalid card | Returns error message | 500 Error |

### Endpoint: `GET /payment/viewcards/{customerId}`
**Description:** View saved payment cards

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| PAY-004 | View cards successfully | Returns list of cards | 200 OK |
| PAY-005 | View cards when no cards saved | Returns empty list | 200 OK |
| PAY-006 | View cards for non-existent customer | Returns error message | 500 Error |

### Endpoint: `POST /payment/addcard/{customerId}`
**Description:** Add payment card

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| PAY-007 | Add card successfully | Returns card details | 200 OK |
| PAY-008 | Add duplicate card | Returns error message | 500 Error |

### Endpoint: `GET /payment/ordered-audiobooks/{customerId}`
**Description:** Get ordered audiobooks

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| PAY-009 | Get ordered audiobooks with orders | Returns list of audiobooks | 200 OK |
| PAY-010 | Get ordered audiobooks with no orders | Returns empty list | 200 OK |

### Endpoint: `POST /payment/discounted-price/{customerId}`
**Description:** Calculate discounted price

| Test Case ID | Scenario | Expected Result | Status Code |
|--------------|----------|----------------|-------------|
| PAY-011 | Calculate discount successfully | Returns discounted price | 200 OK |
| PAY-012 | Calculate with no applicable discount | Returns original price | 200 OK |

---

## Integration Tests

### Complete User Journey
**Test ID:** INT-001
**Description:** Tests the complete flow from registration to purchase

**Steps:**
1. Register new user
2. Login with credentials
3. Browse audiobooks
4. Add audiobook to cart
5. View cart
6. View library

**Expected Result:** All steps complete successfully

### Search and Filter
**Test ID:** INT-002
**Description:** Tests audiobook search and filtering functionality

**Steps:**
1. Search with query
2. Get all audiobooks

**Expected Result:** Search returns relevant results

### Cart Operations
**Test ID:** INT-003
**Description:** Tests complete cart workflow

**Steps:**
1. Register user
2. Add to cart
3. View cart
4. Remove from cart
5. Clear cart

**Expected Result:** All cart operations work correctly

### Authentication Flow
**Test ID:** INT-004
**Description:** Tests authentication and authorization

**Steps:**
1. Register new user
2. Login with correct credentials
3. Login with wrong credentials

**Expected Result:** 
- Successful login with correct credentials
- Failed login with wrong credentials

### Library Operations
**Test ID:** INT-005
**Description:** Tests library management

**Steps:**
1. Register user
2. Add audiobook to library
3. View library
4. Remove from library

**Expected Result:** All library operations work correctly

### Payment Card Management
**Test ID:** INT-006
**Description:** Tests payment card operations

**Steps:**
1. Register user
2. View cards (empty)
3. View ordered audiobooks

**Expected Result:** Card and order operations work correctly

---

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AudiobookControllerTest
mvn test -Dtest=CartControllerTest
mvn test -Dtest=CustomerControllerTest
mvn test -Dtest=LibraryControllerTest
mvn test -Dtest=PaymentControllerTest
```

### Run Integration Tests Only
```bash
mvn test -Dtest=AudibleBackendIntegrationTest
```

### Run Tests with Coverage
```bash
mvn clean test jacoco:report
```

### Run Specific Test Method
```bash
mvn test -Dtest=AudiobookControllerTest#testFindAll_Success
```

---

## Test Configuration

### Test Profile
The tests use the `test` profile which should be configured in `application-test.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

### Test Dependencies
Required dependencies in `pom.xml`:
- spring-boot-starter-test
- spring-security-test
- h2 (for in-memory database)
- junit-jupiter
- mockito

---

## Test Coverage Summary

| Controller | Test Cases | Coverage |
|------------|-----------|----------|
| AudiobookController | 7 tests | All endpoints covered |
| CartController | 7 tests | All endpoints covered |
| CustomerController | 12 tests | All endpoints covered |
| LibraryController | 11 tests | All endpoints covered |
| PaymentController | 12 tests | All endpoints covered |
| Integration Tests | 6 scenarios | Critical paths covered |

**Total Test Cases:** 55+

---

## Notes

1. All tests use MockMvc for API testing
2. Tests are isolated and don't depend on each other
3. Each test has a descriptive @DisplayName
4. Tests follow AAA pattern (Arrange, Act, Assert)
5. Both positive and negative scenarios are covered
6. Integration tests use @Transactional for automatic rollback
7. Tests use H2 in-memory database for fast execution

---

## Maintenance

- Update tests when API contracts change
- Add new tests for new features
- Maintain high code coverage (>80%)
- Run tests before every commit
- Include tests in CI/CD pipeline

---

**Last Updated:** 2025-12-02
**Version:** 1.0
