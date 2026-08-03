# DTO Field Reference for Tests

## Quick Reference Guide for Test Case Development

### AudiobookDto
- `id` (Long) - NOT `audioId`
- `title` (String)
- `author` (String)
- `price` (Double) - NOT BigDecimal

### CartDto
- `cartId` (Long)
- `items` (List<CartItemDto>)
- `total` (Double) - NOT `totalPrice`
- NO `customerId` field

### CartItemDto
- `id` (Long)
- `audiobook` (AudiobookDto) - NOT individual fields
- `priceSnapshot` (Double)

### CustomerDto
- `id` (Long) - NOT `customerId`
- `fullName` (String) - NOT firstName/lastName
- `email` (String)
- `username` (String)

### RegisterRequest
- `fullName` (String) - NOT firstName/lastName
- `email` (String)
- `username` (String)
- `password` (String)
- `confirmPassword` (String)

### LoginRequest
- `username` (String) - NOT email
- `password` (String)

### AuthResponseDto
- `token` (String)
- `customer` (CustomerDto) - NOT individual fields
- `circuitBreakerOpen` (boolean)
- `cooldownSecondsLeft` (long)

### ChangePasswordRequest
- `email` (String)
- `username` (String)
- `oldPassword` (String)
- `newPassword` (String)
- `confirmPassword` (String)
- NO `customerId` field

### PaymentRequestDto
- `customerId` (Long)
- `amount` (BigDecimal)
- `cardToken` (String) - NOT cardNumber/expiryDate
- `cvv` (Integer)

### PaymentCardDto
- `id` (Long) - NOT cardId
- `maskedPan` (String) - NOT cardNumber
- `cardType` (String)
- `expiresOn` (LocalDate)
- `holderName` (String)
